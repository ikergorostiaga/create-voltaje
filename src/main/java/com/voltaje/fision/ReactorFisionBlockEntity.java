package com.voltaje.fision;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.multibloque.ControladorMultibloque;
import com.voltaje.multibloque.Cuboide;
import com.voltaje.multibloque.Enlaces;
import com.voltaje.multibloque.Parte;
import com.voltaje.solar.PanelSolarBlockEntity.SolarEnergy;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Reactor de fisión. Cada Barra de combustible de dentro da energía y calor (más si tiene otras barras pegadas).
 * El calor se quita con agua (entra por tuberías por cualquier pared). Si pasa de 1000 grados, se funde y explota.
 * Las Barras de control frenan la reacción según la señal de redstone que le llegue al controlador
 * (15 = metidas del todo). Cada barra de control frena a 4 de combustible.
 * Gasta lingotes de uranio y deja Residuos nucleares.
 */
public class ReactorFisionBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, ControladorMultibloque {

    public static final int AGUA_MAX = 16_000;
    public static final float FUNDE = 1000f, PELIGRO = 700f, AMBIENTE = 20f;

    private final SolarEnergy energy = new SolarEnergy(5_000_000);
    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 ? stack.is(VoltajeItems.LINGOTE_URANIO.get()) : stack.is(VoltajeItems.RESIDUO_NUCLEAR.get());
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Por fuera: se mete uranio y se sacan los residuos. */
    private final IItemHandler exterior = new IItemHandler() {
        public int getSlots() { return 2; }
        public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(slot); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? items.insertItem(0, stack, simulate) : stack;
        }
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 1 ? items.extractItem(1, amount, simulate) : ItemStack.EMPTY;
        }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return slot == 0 && items.isItemValid(0, stack); }
    };
    private final FluidTank agua = new FluidTank(AGUA_MAX, f -> f.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    /** Por fuera el agua solo entra. */
    private final IFluidHandler entradaAgua = new IFluidHandler() {
        public int getTanks() { return 1; }
        public FluidStack getFluidInTank(int tank) { return agua.getFluid(); }
        public int getTankCapacity(int tank) { return AGUA_MAX; }
        public boolean isFluidValid(int tank, FluidStack stack) { return agua.isFluidValid(stack); }
        public int fill(FluidStack resource, FluidAction action) { return agua.fill(resource, action); }
        public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
        public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
    };

    private boolean formado = false, encendido = false;
    private String fallo = "";
    private float temperatura = AMBIENTE;
    /** Ticks de barra que quedan del lingote que se está gastando. */
    private float combustible = 0;
    private int potencia = 0, timer = 0, barras = 0, control = 0, metidas = 0;
    private List<BlockPos> paredes = new ArrayList<>();
    private List<BlockPos> combustibles = new ArrayList<>();
    /** Para cada barra de combustible, cuántas barras de combustible tiene pegadas. */
    private List<Integer> vecinas = new ArrayList<>();
    private Cuboide caja;

    private record Salida(BlockPos pos, Direction cara) {}
    private final List<Salida> salidas = new ArrayList<>();

    public ReactorFisionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    // ------------------------------------------------------------ la estructura
    public static boolean esPared(BlockState st) {
        return st.is(VoltajeBlocks.CARCASA_FISION.get()) || st.is(VoltajeBlocks.CRISTAL_FISION.get());
    }

    private static boolean dentro(BlockState st) {
        return st.isAir() || st.is(VoltajeBlocks.BARRA_COMBUSTIBLE.get()) || st.is(VoltajeBlocks.BARRA_CONTROL.get());
    }

    public void comprobar() {
        if (level == null || level.isClientSide)
            return;
        Direction fuera = getBlockState().getValue(ReactorFisionBlock.FACING);
        Cuboide c = Cuboide.buscar(level, worldPosition, fuera, 3, 7, ReactorFisionBlockEntity::esPared, ReactorFisionBlockEntity::dentro);
        List<BlockPos> nuevasBarras = new ArrayList<>();
        int nControl = 0;
        if (c.ok())
            for (BlockPos p : c.interior) {
                BlockState st = level.getBlockState(p);
                if (st.is(VoltajeBlocks.BARRA_COMBUSTIBLE.get()))
                    nuevasBarras.add(p);
                else if (st.is(VoltajeBlocks.BARRA_CONTROL.get()))
                    nControl++;
            }
        boolean ok = c.ok() && !nuevasBarras.isEmpty();
        fallo = !c.ok() ? c.error : (nuevasBarras.isEmpty() ? "Pon Barras de combustible dentro" : "");
        if (ok) {
            if (!formado || !c.paredes.equals(paredes)) {
                List<BlockPos> sobran = new ArrayList<>(paredes);
                sobran.removeAll(c.paredes);
                Parte.soltar(level, sobran);
                Enlaces.quitar(level, sobran, worldPosition);
                paredes = new ArrayList<>(c.paredes);
                Parte.marcar(level, paredes, c.min, c.max);
                Enlaces.poner(level, paredes, worldPosition);
            }
            caja = c;
            if (!nuevasBarras.equals(combustibles))
                encenderBarras(combustibles, false);
            combustibles = nuevasBarras;
            vecinas = new ArrayList<>();
            for (BlockPos p : combustibles) {
                int n = 0;
                for (Direction d : Direction.values())
                    if (level.getBlockState(p.relative(d)).is(VoltajeBlocks.BARRA_COMBUSTIBLE.get()))
                        n++;
                vecinas.add(n);
            }
            barras = combustibles.size();
            control = nControl;
            buscarSalidas();
        } else if (formado || !paredes.isEmpty()) {
            Parte.soltar(level, paredes);
            Enlaces.quitar(level, paredes, worldPosition);
            encenderBarras(combustibles, false);
            paredes = new ArrayList<>();
            combustibles = new ArrayList<>();
            vecinas = new ArrayList<>();
            salidas.clear();
            caja = null;
            barras = control = 0;
        }
        if (ok != formado) {
            formado = ok;
            if (!ok)
                encendido = false;
            estado();
        }
        sendData();
    }

    /** Lo que está pegado por fuera a la estructura (para darle la energía). */
    private void buscarSalidas() {
        salidas.clear();
        if (caja == null)
            return;
        List<BlockPos> todas = new ArrayList<>(paredes);
        todas.add(worldPosition);
        for (BlockPos p : todas)
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (caja.contiene(n))
                    continue;
                salidas.add(new Salida(n.immutable(), d.getOpposite()));
            }
    }

    public void deshacer() {
        if (level == null || level.isClientSide)
            return;
        Parte.soltar(level, paredes);
        Enlaces.quitar(level, paredes, worldPosition);
        encenderBarras(combustibles, false);
        paredes = new ArrayList<>();
        combustibles = new ArrayList<>();
        formado = false;
        for (int i = 0; i < items.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    items.getStackInSlot(i));
    }

    private void encenderBarras(List<BlockPos> lista, boolean si) {
        if (level == null)
            return;
        for (BlockPos p : lista) {
            if (!level.isLoaded(p))
                continue;
            BlockState st = level.getBlockState(p);
            if (st.hasProperty(BarraCombustibleBlock.ACTIVA) && st.getValue(BarraCombustibleBlock.ACTIVA) != si)
                level.setBlock(p, st.setValue(BarraCombustibleBlock.ACTIVA, si), Block.UPDATE_CLIENTS);
        }
    }

    private void estado() {
        BlockState st = getBlockState();
        BlockState nuevo = st.setValue(ReactorFisionBlock.FORMADO, formado).setValue(BloqueConBE.ACTIVA, encendido);
        if (nuevo != st)
            level.setBlock(worldPosition, nuevo, Block.UPDATE_ALL);
    }

    /** Clic derecho con uranio o con un cubo de agua. */
    public void meter(Player player, InteractionHand hand, ItemStack stack) {
        if (stack.is(Items.WATER_BUCKET)) {
            if (agua.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.SIMULATE) == 1000) {
                agua.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
                if (!player.isCreative())
                    player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                level.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            }
            return;
        }
        ItemStack resto = items.insertItem(0, stack.copy(), false);
        int metido = stack.getCount() - resto.getCount();
        if (!player.isCreative())
            stack.shrink(metido);
        if (metido > 0)
            level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6f, 0.8f);
    }

    // ------------------------------------------------------------ funcionamiento
    /** Lo que frenan las barras de control: 0 = nada, 1 = paradas del todo. */
    private float freno() {
        if (barras == 0)
            return 1;
        int senal = level.getBestNeighborSignal(worldPosition);
        float cobertura = Math.min(1f, control * 4f / barras);
        return senal / 15f * cobertura;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        if (++timer == 1 || timer % 40 == 0)
            comprobar();
        boolean antes = encendido;
        float fuerza = formado ? 1 - freno() : 0;
        metidas = Math.round((1 - fuerza) * 100);
        // ¿Hay combustible?
        if (formado && fuerza > 0 && combustible <= 0 && !items.getStackInSlot(0).isEmpty()
                && items.getStackInSlot(1).getCount() < 64) {
            items.extractItem(0, 1, false);
            combustible = VoltajeConfig.get(VoltajeConfig.FISION_COMBUSTIBLE);
        }
        encendido = formado && fuerza > 0 && combustible > 0;
        float calor = 0;
        potencia = 0;
        if (encendido) {
            int base = VoltajeConfig.get(VoltajeConfig.FISION_FE_POR_BARRA);
            float bonus = VoltajeConfig.get(VoltajeConfig.FISION_BONUS_VECINA) / 100f;
            float total = 0;
            for (int v : vecinas)
                total += base * (1 + bonus * v);
            potencia = Math.round(total * fuerza);
            energy.generate(potencia);
            calor = potencia / 20f;
            combustible -= barras * fuerza;
            if (combustible <= 0) {
                // se acabó un lingote: queda un residuo
                items.insertItem(1, new ItemStack(VoltajeItems.RESIDUO_NUCLEAR.get()), false);
                combustible = 0;
            }
        }
        // Refrigeración: el agua quita calor (y se evapora), y un poco se va solo por las paredes
        float porMb = VoltajeConfig.get(VoltajeConfig.FISION_AGUA_ENFRIA);
        float enfriado = 0;
        if (calor > 0 && agua.getFluidAmount() > 0) {
            int mb = Math.min(agua.getFluidAmount(), (int) Math.ceil(calor / porMb));
            agua.drain(mb, IFluidHandler.FluidAction.EXECUTE);
            enfriado = Math.min(calor, mb * porMb);
        }
        float natural = (temperatura - AMBIENTE) * 0.05f;
        temperatura = Math.max(AMBIENTE, temperatura + (calor - enfriado - natural) * 0.02f);
        if (temperatura >= PELIGRO) {
            if (timer % 20 == 0)
                level.playSound(null, worldPosition, VoltajeSonidos.ALARMA.get(), SoundSource.BLOCKS, 1.5f, 1f);
            if (caja != null && timer % 5 == 0)
                server.sendParticles(ParticleTypes.LARGE_SMOKE, (caja.min.getX() + caja.max.getX() + 1) / 2.0, caja.max.getY() + 1.2,
                        (caja.min.getZ() + caja.max.getZ() + 1) / 2.0, 4, 0.8, 0.2, 0.8, 0.02);
        }
        if (temperatura >= FUNDE && caja != null) {
            fundirse(server);
            return;
        }
        if (encendido) {
            VoltajeSonidos.cada(level, worldPosition, VoltajeSonidos.REACTOR, 60, 1.0f, 0.75f);
            repartir(server);
        }
        if (antes != encendido) {
            encenderBarras(combustibles, encendido);
            estado();
        }
        if (timer % 10 == 0)
            sendData();
        setChanged();
    }

    private void repartir(ServerLevel server) {
        for (Salida s : salidas) {
            if (energy.getEnergyStored() <= 0)
                return;
            if (Enlaces.controlador(level, s.pos(), ReactorFisionBlockEntity.class) != null)
                continue;
            IEnergyStorage t = server.getCapability(Capabilities.EnergyStorage.BLOCK, s.pos(), s.cara());
            if (t != null && t.canReceive())
                energy.extractEnergy(t.receiveEnergy(energy.getEnergyStored(), false), false);
        }
    }

    /** ¡Se ha pasado de 1000 grados! Explota y deja residuos radiactivos alrededor. */
    private void fundirse(ServerLevel server) {
        Cuboide c = caja;
        double cx = (c.min.getX() + c.max.getX() + 1) / 2.0, cy = (c.min.getY() + c.max.getY() + 1) / 2.0,
                cz = (c.min.getZ() + c.max.getZ() + 1) / 2.0;
        int n = Math.max(1, barras);
        for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, new AABB(c.min).inflate(32)))
            com.voltaje.Logros.dar(p, "fusion_nucleo");
        Parte.soltar(level, paredes);
        Enlaces.quitar(level, paredes, worldPosition);
        paredes = new ArrayList<>();
        combustibles = new ArrayList<>();
        formado = false;
        encendido = false;
        temperatura = AMBIENTE;
        combustible = 0;
        caja = null;
        salidas.clear();
        boolean explota = VoltajeConfig.get(VoltajeConfig.FISION_EXPLOTA);
        server.explode(null, cx, cy, cz, Math.min(16f, 4f + n * 1.5f), false,
                explota ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE);
        // residuos por el suelo de alrededor
        BlockState residuo = VoltajeBlocks.BLOQUE_RESIDUOS.get().defaultBlockState();
        int r = 3 + n / 4;
        for (int i = 0; i < 4 + n * 2; i++) {
            BlockPos p = BlockPos.containing(cx + server.random.nextInt(2 * r + 1) - r, cy + 3, cz + server.random.nextInt(2 * r + 1) - r);
            for (int k = 0; k < 10 && p.getY() > server.getMinBuildHeight(); k++) {
                BlockState abajo = server.getBlockState(p.below());
                if (server.getBlockState(p).canBeReplaced() && !abajo.canBeReplaced()) {
                    server.setBlock(p, residuo, Block.UPDATE_ALL);
                    break;
                }
                p = p.below();
            }
        }
        if (level.getBlockState(worldPosition).is(getBlockState().getBlock()))
            estado();
    }

    public String estadoTexto() {
        if (!formado)
            return "Reactor de fisión sin montar: " + (fallo.isEmpty() ? "falta la estructura" : fallo);
        if (encendido)
            return "Reactor de fisión: " + potencia + " FE/t, " + Math.round(temperatura) + " °C";
        if (items.getStackInSlot(0).isEmpty() && combustible <= 0)
            return "Reactor de fisión parado: mete lingotes de uranio";
        if (items.getStackInSlot(1).getCount() >= 64)
            return "Reactor de fisión parado: saca los residuos nucleares";
        return "Reactor de fisión parado: las barras de control están metidas del todo (redstone)";
    }

    // ------------------------------------------------------------ lo que pasa por las paredes
    @Override
    public IItemHandler objetos() {
        return exterior;
    }

    @Override
    public IFluidHandler fluidos() {
        return entradaAgua;
    }

    @Override
    public IEnergyStorage energia() {
        return energy;
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public float getTemperatura() {
        return temperatura;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Reactor de fisión").withStyle(ChatFormatting.WHITE));
        if (!formado) {
            tooltip.add(Component.literal("    Sin montar").withStyle(ChatFormatting.RED));
            if (!fallo.isEmpty())
                tooltip.add(Component.literal("    " + fallo).withStyle(ChatFormatting.DARK_GRAY));
            return true;
        }
        ChatFormatting ct = temperatura >= PELIGRO ? ChatFormatting.RED : temperatura >= 400 ? ChatFormatting.GOLD : ChatFormatting.GREEN;
        tooltip.add(Component.literal("    Temperatura: " + Math.round(temperatura) + " °C" + (temperatura >= PELIGRO ? "  ¡PELIGRO!" : ""))
                .withStyle(ct));
        if (encendido)
            tooltip.add(Component.literal("    Generando: " + potencia + " FE/t").withStyle(ChatFormatting.AQUA));
        else
            tooltip.add(Component.literal("    Parado").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Barras: " + barras + " de combustible, " + control + " de control (metidas " + metidas + " %)")
                .withStyle(ChatFormatting.GRAY));
        int lingotes = items.getStackInSlot(0).getCount();
        int pct = Math.round(combustible * 100f / Math.max(1, VoltajeConfig.get(VoltajeConfig.FISION_COMBUSTIBLE)));
        tooltip.add(Component.literal("    Uranio: " + lingotes + " lingotes + " + pct + " % del que se gasta").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Agua: " + agua.getFluidAmount() + " / " + AGUA_MAX + " mB").withStyle(ChatFormatting.BLUE));
        int res = items.getStackInSlot(1).getCount();
        if (res > 0)
            tooltip.add(Component.literal("    Residuos: " + res + (res >= 64 ? " (¡sácalos!)" : "")).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.putBoolean("Formado", formado);
        tag.putBoolean("Encendido", encendido);
        tag.putFloat("Temperatura", temperatura);
        tag.putFloat("Combustible", combustible);
        tag.put("Agua", agua.writeToNBT(registries, new CompoundTag()));
        tag.put("Items", items.serializeNBT(registries));
        if (clientPacket) {
            tag.putString("Fallo", fallo);
            tag.putInt("Potencia", potencia);
            tag.putInt("Barras", barras);
            tag.putInt("Control", control);
            tag.putInt("Metidas", metidas);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        formado = tag.getBoolean("Formado");
        encendido = tag.getBoolean("Encendido");
        temperatura = tag.contains("Temperatura") ? tag.getFloat("Temperatura") : AMBIENTE;
        combustible = tag.getFloat("Combustible");
        agua.readFromNBT(registries, tag.getCompound("Agua"));
        items.deserializeNBT(registries, tag.getCompound("Items"));
        if (clientPacket) {
            fallo = tag.getString("Fallo");
            potencia = tag.getInt("Potencia");
            barras = tag.getInt("Barras");
            control = tag.getInt("Control");
            metidas = tag.getInt("Metidas");
        }
    }
}
