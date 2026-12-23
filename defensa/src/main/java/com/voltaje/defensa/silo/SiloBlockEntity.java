package com.voltaje.defensa.silo;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;
import com.voltaje.multibloque.ControladorMultibloque;
import com.voltaje.multibloque.Cuboide;
import com.voltaje.multibloque.Enlaces;
import com.voltaje.multibloque.Parte;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Silo de misiles: una caja hueca de 3x3 y de 4 a 6 de alto, de carcasa de silo, con la compuerta en el centro de arriba y
 * este controlador en el centro de una cara. Se elige el objetivo en un mapa y la cabeza del misil, y se lanza.
 */
public class SiloBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, ControladorMultibloque, TieneEnergia,
        BloqueDefensa.ConPantalla, BloqueDefensa.ConDueno, BloqueDefensa.AlRomper {

    /** Órdenes de la pantalla. La cabeza elegida es {@code CABEZA + tipo}. */
    public static final int LANZAR = 0, OBJETIVO = 1, ROMPER = 2, CABEZA = 10;
    public static final int ALCANCE = 512, FE_LANZAR = 100_000;
    /** En qué tick de la cuenta atrás se abre la compuerta, sale el misil, se empieza a cerrar y acaba. */
    public static final int ABRE = 20, SALE = 100, CIERRA = 170, FIN = 210;
    /** Lo que tarda en girar cada hoja de la compuerta. */
    public static final int GIRO = 30;
    private static final TicketType<ChunkPos> LLEGADA = TicketType.create("voltaje_defensa_misil", Comparator.comparingLong(ChunkPos::toLong), 600);

    private final MotorEnergyStorage energy = new MotorEnergyStorage(400_000, 20_000);
    private final ItemStackHandler items = new ItemStackHandler(TipoMisil.values().length) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return TipoMisil.de(stack) == TipoMisil.de(slot);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private boolean formado = false;
    private String fallo = "";
    private List<BlockPos> paredes = new ArrayList<>();
    /** Cuántos bloques hay desde el controlador hasta el suelo y hasta la compuerta. */
    private int abajo = 1, arriba = 2;

    private int cabeza = 0;
    @Nullable
    private BlockPos objetivo;
    private boolean rompe = false, redstone = false;
    @Nullable
    private UUID dueno;

    /** Por dónde va el lanzamiento (-1, nada). */
    private int cuenta = -1;
    /** Lo que le falta al misil para llegar (0, no hay ninguno volando), y qué lleva. */
    private int vuelo = 0, vueloCabeza = 0;
    private boolean vueloRompe = false;
    private BlockPos vueloA = BlockPos.ZERO;
    private int reloj = 0;

    public SiloBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    // ------------------------------------------------------------------ la estructura

    private static boolean esPared(BlockState st) {
        return st.is(DefensaBlocks.CARCASA_SILO.get()) || st.is(DefensaBlocks.COMPUERTA_SILO.get());
    }

    public void comprobar() {
        if (level == null || level.isClientSide || cuenta >= 0)
            return;
        Cuboide c = Cuboide.buscar(level, worldPosition, getBlockState().getValue(SiloBlock.FACING), 3, 6, SiloBlockEntity::esPared, BlockState::isAir);
        String mal = c.error;
        if (c.ok()) {
            BlockPos techo = new BlockPos(c.min.getX() + 1, c.max.getY(), c.min.getZ() + 1);
            if (c.ancho() != 3 || c.largo() != 3)
                mal = "El silo tiene que ser de 3x3 bloques de base";
            else if (c.alto() < 4)
                mal = "El silo tiene que medir de 4 a 6 bloques de alto";
            else if (!level.getBlockState(techo).is(DefensaBlocks.COMPUERTA_SILO.get()))
                mal = "Falta la compuerta en el centro de arriba, en " + techo.getX() + " " + techo.getY() + " " + techo.getZ();
            else if (c.paredes.stream().anyMatch(p -> !p.equals(techo) && level.getBlockState(p).is(DefensaBlocks.COMPUERTA_SILO.get())))
                mal = "Solo puede llevar una compuerta, la de arriba";
        }
        boolean ok = mal.isEmpty();
        if (ok && (!formado || !c.paredes.equals(paredes))) {
            List<BlockPos> sobran = new ArrayList<>(paredes);
            sobran.removeAll(c.paredes);
            soltar(sobran);
            paredes = new ArrayList<>(c.paredes);
            abajo = worldPosition.getY() - c.min.getY();
            arriba = c.max.getY() - worldPosition.getY();
            Parte.marcar(level, paredes, c.min, c.max);
            Enlaces.poner(level, paredes, worldPosition);
            compuerta(true, false);
        } else if (!ok && !paredes.isEmpty()) {
            soltar(paredes);
            paredes = new ArrayList<>();
        }
        if (ok != formado || !mal.equals(fallo)) {
            if (ok && !formado)
                level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.5f, 0.6f);
            formado = ok;
            fallo = mal;
            if (getBlockState().getValue(SiloBlock.FORMADO) != ok)
                level.setBlock(worldPosition, getBlockState().setValue(SiloBlock.FORMADO, ok), Block.UPDATE_ALL);
            sendData();
        }
    }

    private void soltar(List<BlockPos> piezas) {
        Parte.soltar(level, piezas);
        Enlaces.quitar(level, piezas, worldPosition);
        for (BlockPos p : piezas) {
            BlockState st = level.isLoaded(p) ? level.getBlockState(p) : null;
            if (st != null && st.is(DefensaBlocks.COMPUERTA_SILO.get()) && st.getValue(CompuertaSiloBlock.FORMADA))
                level.setBlock(p, DefensaBlocks.COMPUERTA_SILO.getDefaultState(), Block.UPDATE_ALL);
        }
    }

    /** El bloque de en medio de arriba. */
    public BlockPos techo() {
        return worldPosition.relative(getBlockState().getValue(SiloBlock.FACING).getOpposite()).above(arriba);
    }

    private void compuerta(boolean formada, boolean abierta) {
        BlockState st = level.getBlockState(techo());
        if (st.is(DefensaBlocks.COMPUERTA_SILO.get()))
            level.setBlock(techo(), st.setValue(CompuertaSiloBlock.FORMADA, formada).setValue(CompuertaSiloBlock.ABIERTA, abierta), Block.UPDATE_ALL);
    }

    @Override
    public void alRomper() {
        if (level == null || level.isClientSide)
            return;
        soltar(paredes);
        paredes = new ArrayList<>();
        formado = false;
        for (int i = 0; i < items.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, items.getStackInSlot(i));
    }

    @Override
    public IItemHandler objetos() {
        return items;
    }

    @Override
    public IEnergyStorage energia() {
        return energy;
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    // ------------------------------------------------------------------ órdenes

    @Override
    public void setDueno(Player p) {
        dueno = p.getUUID();
        setChanged();
    }

    public void cargar(Player player, ItemStack stack) {
        TipoMisil t = TipoMisil.de(stack);
        if (t == null || level == null)
            return;
        ItemStack resto = items.insertItem(t.ordinal(), stack.copy(), false);
        int metidos = stack.getCount() - resto.getCount();
        if (metidos <= 0)
            return;
        if (!player.isCreative())
            stack.shrink(metidos);
        level.playSound(null, worldPosition, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.7f, 0.6f);
        sendData();
    }

    /** Un botón de la pantalla. {@code donde} es el objetivo elegido en el mapa. */
    public void orden(ServerPlayer player, BlockPos donde, int accion) {
        if (accion == OBJETIVO)
            apuntar(donde);
        else if (accion == ROMPER)
            rompe = !rompe;
        else if (accion >= CABEZA && accion < CABEZA + TipoMisil.values().length)
            cabeza = accion - CABEZA;
        else if (accion == LANZAR) {
            String mal = lanzar();
            if (mal != null)
                player.displayClientMessage(Component.literal(mal).withStyle(ChatFormatting.RED), true);
            else
                DefensaLogros.dar(player, cabeza == TipoMisil.NUCLEAR.ordinal() ? "misil_nuclear" : "misil_silo");
        }
        setChanged();
        sendData();
    }

    public void apuntar(BlockPos donde) {
        int dx = Mth.clamp(donde.getX() - worldPosition.getX(), -ALCANCE, ALCANCE), dz = Mth.clamp(donde.getZ() - worldPosition.getZ(), -ALCANCE, ALCANCE);
        objetivo = new BlockPos(worldPosition.getX() + dx, donde.getY(), worldPosition.getZ() + dz);
    }

    public void redstone(boolean si) {
        if (si && !redstone)
            lanzar();
        redstone = si;
    }

    /** Lo que impide lanzar ahora mismo, o null. */
    @Nullable
    public String impide() {
        if (!formado)
            return fallo.isEmpty() ? "El silo no está montado" : fallo;
        if (cuenta >= 0)
            return "Lanzando";
        if (vuelo > 0)
            return "Ya hay un misil volando";
        if (objetivo == null)
            return "Elige un objetivo en el mapa";
        if (cuantos(cabeza) == 0)
            return "No queda ningún misil de cabeza " + TipoMisil.de(cabeza).nombre.toLowerCase();
        if (energy.getEnergyStored() < FE_LANZAR)
            return "Falta energía: hacen falta " + FE_LANZAR / 1000 + ".000 FE";
        if (level != null && !cieloLibre())
            return "Hay algo encima de la compuerta";
        return null;
    }

    private boolean cieloLibre() {
        BlockPos t = techo();
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, t.getX(), t.getZ()) <= t.getY() + 1;
    }

    /** Empieza la cuenta atrás. Devuelve por qué no puede, o null. */
    @Nullable
    public String lanzar() {
        String mal = impide();
        if (mal != null || level == null)
            return mal;
        energy.consume(FE_LANZAR);
        items.extractItem(cabeza, 1, false);
        vueloA = objetivo;
        vueloCabeza = cabeza;
        vueloRompe = rompe;
        cuenta = 0;
        level.playSound(null, worldPosition, DefensaRegistro.SON_ALARMA_SILO.get(), SoundSource.BLOCKS, 3f, 1f);
        setChanged();
        sendData();
        return null;
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        reloj++;
        if (level.isClientSide) {
            if (cuenta >= 0 && ++cuenta > FIN)
                cuenta = -1;
            return;
        }
        if (reloj == 1 || reloj % 40 == 0)
            comprobar();
        if (level instanceof ServerLevel server) {
            if (cuenta >= 0)
                contar(server);
            if (vuelo > 0 && --vuelo <= 0)
                llega(server);
        }
        BloqueConBE.activa(level, worldPosition, cuenta >= 0);
        if (reloj % 20 == 0)
            sendData();
        setChanged();
    }

    private void contar(ServerLevel server) {
        cuenta++;
        Vec3 boca = Vec3.atBottomCenterOf(techo());
        if (cuenta == ABRE) {
            compuerta(true, true);
            server.playSound(null, techo(), DefensaRegistro.SON_PORTON.get(), SoundSource.BLOCKS, 2f, 0.7f);
        }
        if (cuenta > ABRE + GIRO && cuenta < SALE)
            server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, boca.x, boca.y + 0.8, boca.z, 1, 0.25, 0.1, 0.25, 0.02);
        if (cuenta == SALE) {
            MisilSiloEntity m = new MisilSiloEntity(DefensaRegistro.MISIL_SILO.get(), server);
            m.preparar(vueloCabeza, false, vueloRompe, dueno);
            m.setPos(boca.x, worldPosition.getY() - abajo + 1, boca.z);
            server.addFreshEntity(m);
            server.playSound(null, techo(), DefensaRegistro.SON_LANZAMIENTO.get(), SoundSource.BLOCKS, 8f, 1f);
            double lejos = Math.hypot(vueloA.getX() - worldPosition.getX(), vueloA.getZ() - worldPosition.getZ());
            vuelo = 80 + (int) (lejos / 5);
        }
        if (cuenta >= SALE && cuenta < SALE + 25)
            for (int i = 0; i < 3; i++)
                server.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, boca.x, boca.y + 1, boca.z, 0, server.random.nextGaussian() * 0.3, 0.15, server.random.nextGaussian() * 0.3, 0.6);
        if (cuenta == CIERRA)
            server.playSound(null, techo(), DefensaRegistro.SON_PORTON.get(), SoundSource.BLOCKS, 2f, 0.7f);
        if (cuenta >= FIN) {
            cuenta = -1;
            compuerta(true, false);
            sendData();
        }
    }

    /** Aparece encima del objetivo. Si está lejos, primero se carga ese trozo del mundo. */
    private void llega(ServerLevel server) {
        ChunkPos c = new ChunkPos(vueloA);
        server.getChunkSource().addRegionTicket(LLEGADA, c, 5, c);
        if (!server.isPositionEntityTicking(vueloA)) {
            // todavía se está cargando
            vuelo = 5;
            return;
        }
        MisilSiloEntity m = new MisilSiloEntity(DefensaRegistro.MISIL_SILO.get(), server);
        m.preparar(vueloCabeza, true, vueloRompe, dueno);
        m.setPos(vueloA.getX() + 0.5, server.getHeight(Heightmap.Types.MOTION_BLOCKING, vueloA.getX(), vueloA.getZ()) + 150, vueloA.getZ() + 0.5);
        server.addFreshEntity(m);
        sendData();
    }

    // ------------------------------------------------------------------ para la pantalla y el dibujo

    @Override
    public void abrirPantalla() {
        com.voltaje.defensa.client.SiloScreen.abrir(this);
    }

    public boolean formado() {
        return formado;
    }

    public String fallo() {
        return fallo;
    }

    public int cuantos(int tipo) {
        return items.getStackInSlot(tipo).getCount();
    }

    public int getCabeza() {
        return cabeza;
    }

    @Nullable
    public BlockPos getObjetivo() {
        return objetivo;
    }

    public boolean rompe() {
        return rompe;
    }

    public int energiaGuardada() {
        return energy.getEnergyStored();
    }

    public int getCuenta() {
        return cuenta;
    }

    public int getVuelo() {
        return vuelo;
    }

    public int getVueloCabeza() {
        return vueloCabeza;
    }

    public int getAbajo() {
        return abajo;
    }

    public int getArriba() {
        return arriba;
    }

    /** Cuánto está abierta la compuerta, de 0 a 1. */
    public float apertura(float pt) {
        if (cuenta < 0)
            return 0;
        float t = cuenta + pt;
        float f = t < CIERRA ? (t - ABRE) / GIRO : 1 - (t - CIERRA) / GIRO;
        f = Mth.clamp(f, 0, 1);
        return f * f * (3 - 2 * f);
    }

    /** Para Ponder: empieza la cuenta atrás sin nada más. */
    public void demoLanzar() {
        cuenta = 0;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Silo de misiles").withStyle(ChatFormatting.WHITE));
        String mal = impide();
        tooltip.add(Component.literal("    " + (mal == null ? "Listo para lanzar" : mal)).withStyle(mal == null ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        if (formado)
            for (TipoMisil t : TipoMisil.values())
                if (cuantos(t.ordinal()) > 0)
                    tooltip.add(Component.literal("    Cabeza " + t.nombre.toLowerCase() + ": " + cuantos(t.ordinal())).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.put("Objetos", items.serializeNBT(registries));
        tag.putInt("Cabeza", cabeza);
        if (objetivo != null)
            tag.put("Objetivo", NbtUtils.writeBlockPos(objetivo));
        tag.putBoolean("Rompe", rompe);
        tag.putBoolean("Redstone", redstone);
        tag.putInt("Cuenta", cuenta);
        tag.putInt("Vuelo", vuelo);
        tag.putInt("VueloCabeza", vueloCabeza);
        tag.putBoolean("VueloRompe", vueloRompe);
        tag.put("VueloA", NbtUtils.writeBlockPos(vueloA));
        tag.putInt("Abajo", abajo);
        tag.putInt("Arriba", arriba);
        if (dueno != null)
            tag.putUUID("Dueno", dueno);
        if (clientPacket) {
            tag.putBoolean("Formado", formado);
            tag.putString("Fallo", fallo);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        items.deserializeNBT(registries, tag.getCompound("Objetos"));
        cabeza = Math.floorMod(tag.getInt("Cabeza"), TipoMisil.values().length);
        objetivo = NbtUtils.readBlockPos(tag, "Objetivo").orElse(null);
        rompe = tag.getBoolean("Rompe");
        redstone = tag.getBoolean("Redstone");
        int c = tag.contains("Cuenta") ? tag.getInt("Cuenta") : -1;
        // en el juego la lleva cada uno: solo se corrige si se ha descuadrado
        if (!clientPacket || c < 0 || cuenta < 0 || Math.abs(c - cuenta) > 5)
            cuenta = c;
        vuelo = tag.getInt("Vuelo");
        vueloCabeza = tag.getInt("VueloCabeza");
        vueloRompe = tag.getBoolean("VueloRompe");
        vueloA = NbtUtils.readBlockPos(tag, "VueloA").orElse(BlockPos.ZERO);
        if (tag.contains("Arriba")) {
            abajo = tag.getInt("Abajo");
            arriba = tag.getInt("Arriba");
        }
        dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
        if (clientPacket) {
            formado = tag.getBoolean("Formado");
            fallo = tag.getString("Fallo");
        }
    }
}
