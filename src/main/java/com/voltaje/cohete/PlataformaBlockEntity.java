package com.voltaje.cohete;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.Logros;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.hidrogeno.VoltajeFluidos;
import com.voltaje.multibloque.ControladorMultibloque;
import com.voltaje.multibloque.Enlaces;
import com.voltaje.multibloque.Parte;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Plataforma de lanzamiento: el cohete se llena de gasolina por tuberías (por cualquier bloque de la plataforma),
 * se le carga un satélite y despega tras una cuenta atrás de 10 segundos. El satélite queda en órbita y manda
 * energía a una Antena de satélite.
 */
public class PlataformaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, ControladorMultibloque {

    public static final int GASOLINA_MAX = 16_000;
    public static final int CUENTA = 200, VUELO = 160;

    private final FluidTank gasolina = new FluidTank(GASOLINA_MAX,
            f -> f.getFluid().isSame(VoltajeFluidos.GASOLINA.quieto().get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final IFluidHandler entrada = new IFluidHandler() {
        public int getTanks() { return 1; }
        public FluidStack getFluidInTank(int tank) { return gasolina.getFluid(); }
        public int getTankCapacity(int tank) { return GASOLINA_MAX; }
        public boolean isFluidValid(int tank, FluidStack stack) { return gasolina.isFluidValid(stack); }
        public int fill(FluidStack resource, FluidAction action) { return gasolina.fill(resource, action); }
        public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
        public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
    };

    private boolean formado = false, cohete = false, satelite = false, senalAntes = false;
    /** Ticks que quedan de cuenta atrás (-1 = no hay), y ticks desde que despegó (-1 = no está volando). */
    private int cuenta = -1, vuelo = -1, timer = 0;
    private List<BlockPos> suelos = new ArrayList<>();

    public PlataformaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    // ------------------------------------------------------------ estructura
    public void comprobar() {
        if (level == null || level.isClientSide)
            return;
        List<BlockPos> nuevos = new ArrayList<>();
        for (int dx = -1; dx <= 1; dx++)
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0)
                    continue;
                BlockPos p = worldPosition.offset(dx, 0, dz);
                if (level.getBlockState(p).is(VoltajeBlocks.SUELO_PLATAFORMA.get()))
                    nuevos.add(p);
            }
        boolean ok = nuevos.size() == 8;
        if (ok && (!formado || !nuevos.equals(suelos))) {
            suelos = nuevos;
            Parte.marcar(level, suelos, worldPosition.offset(-1, 0, -1), worldPosition.offset(1, 0, 1));
            Enlaces.poner(level, suelos, worldPosition);
        } else if (!ok && !suelos.isEmpty()) {
            Parte.soltar(level, suelos);
            Enlaces.quitar(level, suelos, worldPosition);
            suelos = new ArrayList<>();
        }
        if (ok != formado) {
            formado = ok;
            BlockState st = getBlockState();
            if (st.getValue(PlataformaBlock.FORMADO) != ok)
                level.setBlock(worldPosition, st.setValue(PlataformaBlock.FORMADO, ok), Block.UPDATE_ALL);
            sendData();
        }
    }

    public void deshacer() {
        if (level == null || level.isClientSide)
            return;
        Parte.soltar(level, suelos);
        Enlaces.quitar(level, suelos, worldPosition);
        suelos = new ArrayList<>();
        formado = false;
        if (vuelo < 0) {
            double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 1, z = worldPosition.getZ() + 0.5;
            if (cohete)
                Containers.dropItemStack(level, x, y, z, new ItemStack(VoltajeItems.COHETE.get()));
            if (satelite)
                Containers.dropItemStack(level, x, y, z, new ItemStack(VoltajeItems.SATELITE.get()));
        }
        cohete = satelite = false;
    }

    // ------------------------------------------------------------ lo que hace el jugador
    private boolean ocupada() {
        return cuenta >= 0 || vuelo >= 0;
    }

    public void usar(Player player, ItemStack stack) {
        comprobar();
        if (stack.is(VoltajeItems.COHETE.get())) {
            if (!formado)
                decir(player, "La plataforma tiene que tener los 8 bloques de suelo alrededor", ChatFormatting.RED);
            else if (cohete || ocupada())
                decir(player, "Ya hay un cohete en la plataforma", ChatFormatting.RED);
            else {
                cohete = true;
                if (!player.isCreative())
                    stack.shrink(1);
                level.playSound(null, worldPosition, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.5f, 1.4f);
                decir(player, "Cohete listo. Ahora cárgale un satélite y llénalo de gasolina", ChatFormatting.GREEN);
                sendData();
            }
            return;
        }
        if (stack.is(VoltajeItems.SATELITE.get())) {
            if (!cohete)
                decir(player, "Primero pon un cohete en la plataforma", ChatFormatting.RED);
            else if (satelite || ocupada())
                decir(player, "El cohete ya lleva un satélite", ChatFormatting.RED);
            else {
                satelite = true;
                if (!player.isCreative())
                    stack.shrink(1);
                level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.8f, 1.2f);
                decir(player, "Satélite cargado", ChatFormatting.GREEN);
                sendData();
            }
            return;
        }
        if (!stack.isEmpty())
            return;
        if (player.isShiftKeyDown() && cohete && !ocupada()) {
            // bajar el cohete
            player.getInventory().placeItemBackInInventory(new ItemStack(VoltajeItems.COHETE.get()));
            if (satelite)
                player.getInventory().placeItemBackInInventory(new ItemStack(VoltajeItems.SATELITE.get()));
            cohete = satelite = false;
            sendData();
            return;
        }
        String falta = falta();
        if (falta.isEmpty())
            empezar();
        else
            decir(player, falta, ChatFormatting.YELLOW);
    }

    private static void decir(Player p, String s, ChatFormatting c) {
        p.displayClientMessage(Component.literal(s).withStyle(c), true);
    }

    /** Qué le falta para poder despegar ("" si nada). */
    private String falta() {
        int gas = VoltajeConfig.get(VoltajeConfig.COHETE_GASOLINA);
        if (!formado)
            return "La plataforma tiene que tener los 8 bloques de suelo alrededor";
        if (ocupada())
            return "";
        if (!cohete)
            return "Pon un cohete (clic derecho con él)";
        if (!satelite)
            return "Cárgale un satélite (clic derecho con él)";
        if (gasolina.getFluidAmount() < gas)
            return "Le falta gasolina: " + gasolina.getFluidAmount() + " / " + gas + " mB (por tuberías a la plataforma)";
        if (!level.canSeeSky(worldPosition.above(5)))
            return "Encima del cohete tiene que estar el cielo despejado";
        return "";
    }

    private void empezar() {
        if (ocupada())
            return;
        cuenta = CUENTA;
        sendData();
    }

    // ------------------------------------------------------------ cuenta atrás y vuelo
    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            if (vuelo >= 0)
                vuelo++;
            return;
        }
        ServerLevel server = (ServerLevel) level;
        if (++timer == 1 || timer % 40 == 0)
            comprobar();
        boolean senal = level.hasNeighborSignal(worldPosition);
        if (senal && !senalAntes && falta().isEmpty())
            empezar();
        senalAntes = senal;
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 1, z = worldPosition.getZ() + 0.5;
        if (cuenta >= 0) {
            if (!formado || !cohete) {
                cuenta = -1;
                sendData();
                return;
            }
            if (cuenta % 20 == 0 && cuenta > 0) {
                level.playSound(null, worldPosition, VoltajeSonidos.CUENTA_ATRAS.get(), SoundSource.BLOCKS, 2f, cuenta <= 60 ? 1.2f : 1f);
                for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, new AABB(worldPosition).inflate(48)))
                    p.displayClientMessage(Component.literal("Despegue en " + cuenta / 20 + "...").withStyle(ChatFormatting.GOLD), true);
            }
            if (cuenta <= 60)
                server.sendParticles(ParticleTypes.CLOUD, x, y + 0.2, z, 6, 1.2, 0.1, 1.2, 0.05);
            if (--cuenta < 0)
                despegar(server);
            return;
        }
        if (vuelo >= 0) {
            vuelo++;
            double h = altura(vuelo);
            particulas(server, ParticleTypes.FLAME, x, y + h, z, 12, 0.25);
            particulas(server, ParticleTypes.LARGE_SMOKE, x, y + h - 0.5, z, 6, 0.4);
            if (vuelo < 40)
                server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.3, z, 8, 1.5, 0.2, 1.5, 0.08);
            if (vuelo >= VUELO)
                enOrbita(server);
        }
    }

    /** Altura del cohete (en bloques) después de t ticks de vuelo. */
    public static double altura(float t) {
        return 0.012 * t * t;
    }

    private void particulas(ServerLevel server, ParticleOptions tipo, double x, double y, double z, int n, double r) {
        for (ServerPlayer p : server.players())
            if (p.distanceToSqr(x, y, z) < 256 * 256)
                server.sendParticles(p, tipo, true, x, y, z, n, r, 0.3, r, 0.02);
    }

    private void despegar(ServerLevel server) {
        int gas = VoltajeConfig.get(VoltajeConfig.COHETE_GASOLINA);
        if (!falta().isEmpty()) {
            cuenta = -1;
            sendData();
            return;
        }
        gasolina.drain(gas, IFluidHandler.FluidAction.EXECUTE);
        vuelo = 0;
        level.playSound(null, worldPosition, VoltajeSonidos.COHETE.get(), SoundSource.BLOCKS, 6f, 1f);
        sendData();
    }

    private void enOrbita(ServerLevel server) {
        SatelitesData d = SatelitesData.get(server.getServer());
        if (satelite)
            d.lanzar();
        for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, new AABB(worldPosition).inflate(96))) {
            p.displayClientMessage(Component.literal("¡Satélite en órbita! Ya hay " + d.lanzados() + " satélites")
                    .withStyle(ChatFormatting.AQUA), false);
            Logros.dar(p, "satelite");
        }
        cohete = satelite = false;
        vuelo = -1;
        sendData();
    }

    // ------------------------------------------------------------ para los cohetes de otros mods (Voltaje: Espacio)

    /** Si está montada y no tiene ya un cohete encima. */
    public boolean libre() {
        comprobar();
        return formado && !cohete && !ocupada();
    }

    /** Saca de su depósito hasta esa gasolina (en mB) y dice cuánta ha sacado. */
    public int sacarGasolina(int mb) {
        return cohete || ocupada() ? 0 : gasolina.drain(mb, IFluidHandler.FluidAction.EXECUTE).getAmount();
    }

    // ------------------------------------------------------------ para el dibujo
    public boolean tieneCohete() {
        return cohete;
    }

    public int vuelo() {
        return vuelo;
    }

    public int cuenta() {
        return cuenta;
    }

    @Override
    public IFluidHandler fluidos() {
        return entrada;
    }

    public IFluidHandler getFluidHandler() {
        return entrada;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Plataforma de lanzamiento").withStyle(ChatFormatting.WHITE));
        if (!formado) {
            tooltip.add(Component.literal("    Sin montar: rodéala con 8 bloques de Suelo de plataforma").withStyle(ChatFormatting.RED));
            return true;
        }
        int gas = VoltajeConfig.get(VoltajeConfig.COHETE_GASOLINA);
        tooltip.add(Component.literal("    Cohete: " + (cohete ? "sí" : "no") + "   Satélite: " + (satelite ? "sí" : "no"))
                .withStyle(cohete ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Gasolina: " + gasolina.getFluidAmount() + " / " + gas + " mB")
                .withStyle(gasolina.getFluidAmount() >= gas ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        if (cuenta >= 0)
            tooltip.add(Component.literal("    Despegue en " + (cuenta / 20 + 1) + " s").withStyle(ChatFormatting.RED));
        else if (vuelo >= 0)
            tooltip.add(Component.literal("    ¡Despegando!").withStyle(ChatFormatting.RED));
        else if (cohete && satelite && gasolina.getFluidAmount() >= gas)
            tooltip.add(Component.literal("    Listo: clic derecho o redstone para despegar").withStyle(ChatFormatting.AQUA));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Formado", formado);
        tag.putBoolean("Cohete", cohete);
        tag.putBoolean("Satelite", satelite);
        tag.putInt("Cuenta", cuenta);
        tag.putInt("Vuelo", vuelo);
        tag.put("Gasolina", gasolina.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        formado = tag.getBoolean("Formado");
        cohete = tag.getBoolean("Cohete");
        satelite = tag.getBoolean("Satelite");
        cuenta = tag.contains("Cuenta") ? tag.getInt("Cuenta") : -1;
        vuelo = tag.contains("Vuelo") ? tag.getInt("Vuelo") : -1;
        gasolina.readFromNBT(registries, tag.getCompound("Gasolina"));
    }
}
