package com.voltaje.reactor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.hidrogeno.VoltajeFluidos;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Reactor de fusión. Se enciende con mucha energía (la "chispa"), y una vez encendido quema hidrógeno
 * y da muchísima energía, que suelta por todos los lados de la estructura. Si se queda sin hidrógeno, se apaga.
 * La carcasa hace de entrada de hidrógeno y de salida o entrada de energía.
 */
public class ReactorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int TANQUE = 16_000;
    public static final int CAPACIDAD = 5_000_000;

    /** carcasa -> controlador, para que la carcasa sepa a quién pasarle las cosas. */
    private static final Map<Level, Map<BlockPos, BlockPos>> CARCASAS = new WeakHashMap<>();

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACIDAD, 200_000);
    private final FluidTank hidrogeno = new FluidTank(TANQUE, f -> f.getFluid().isSame(VoltajeFluidos.HIDROGENO.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    /** Encendido no acepta energía de fuera (para no devolverse su propia energía). */
    private final IEnergyStorage vista = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) { return encendido ? 0 : energy.receiveEnergy(max, sim); }
        public int extractEnergy(int max, boolean sim) {
            int n = Math.min(max, energy.getEnergyStored());
            if (!sim)
                energy.consume(n);
            return n;
        }
        public int getEnergyStored() { return energy.getEnergyStored(); }
        public int getMaxEnergyStored() { return energy.getMaxEnergyStored(); }
        public boolean canExtract() { return true; }
        public boolean canReceive() { return !encendido; }
    };

    private boolean formado = false;
    private boolean encendido = false;
    private String fallo = "";
    private int generando = 0;
    private int timer = 0;
    private final List<BlockPos> carcasa = new ArrayList<>();
    /** Bloques de fuera pegados a la estructura, y la cara por la que tocan. */
    private record Salida(BlockPos pos, Direction cara) {}
    private final List<Salida> salidas = new ArrayList<>();

    public ReactorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return vista;
    }

    public IFluidHandler getFluidHandler() {
        return hidrogeno;
    }

    /** Para las capabilities de la carcasa. */
    @Nullable
    public static <T> T desdeCarcasa(Level level, BlockPos pos, Function<ReactorBlockEntity, T> que) {
        Map<BlockPos, BlockPos> m = CARCASAS.get(level);
        if (m == null)
            return null;
        BlockPos c = m.get(pos);
        if (c == null || !(level.getBlockEntity(c) instanceof ReactorBlockEntity r) || !r.formado)
            return null;
        return que.apply(r);
    }

    private BlockPos centro() {
        return worldPosition.relative(getBlockState().getValue(ReactorControladorBlock.FACING).getOpposite());
    }

    public static boolean esCarcasa(BlockState st) {
        return st.is(VoltajeBlocks.REACTOR_CARCASA.get()) || st.is(VoltajeBlocks.REACTOR_CRISTAL.get());
    }

    /** Mira si la estructura está bien hecha. */
    public void comprobar() {
        if (level == null || level.isClientSide)
            return;
        BlockPos c = centro();
        List<BlockPos> nuevas = new ArrayList<>();
        String error = "";
        for (int dx = -1; dx <= 1 && error.isEmpty(); dx++)
            for (int dy = -1; dy <= 1 && error.isEmpty(); dy++)
                for (int dz = -1; dz <= 1 && error.isEmpty(); dz++) {
                    BlockPos p = c.offset(dx, dy, dz);
                    if (p.equals(worldPosition))
                        continue;
                    BlockState st = level.getBlockState(p);
                    if (dx == 0 && dy == 0 && dz == 0) {
                        if (!st.isAir())
                            error = "El hueco del centro tiene que estar vacío";
                    } else if (esCarcasa(st))
                        nuevas.add(p.immutable());
                    else
                        error = "Falta carcasa en " + p.getX() + " " + p.getY() + " " + p.getZ();
                }
        boolean ok = error.isEmpty();
        fallo = error;
        if (ok != formado || (ok && !nuevas.equals(carcasa))) {
            List<BlockPos> antes = new ArrayList<>(carcasa);
            quitarCarcasas();
            formado = ok;
            if (ok) {
                carcasa.addAll(nuevas);
                Map<BlockPos, BlockPos> m = CARCASAS.computeIfAbsent(level, l -> new HashMap<>());
                for (BlockPos p : carcasa)
                    m.put(p, worldPosition);
                calcularSalidas();
                // textura unida: cada bloque dibuja su trozo del reactor
                com.voltaje.multibloque.Parte.marcar(level, nuevas, c.offset(-1, -1, -1), c.offset(1, 1, 1));
            } else
                apagar();
            antes.removeAll(nuevas);
            if (!ok)
                antes.addAll(nuevas);
            com.voltaje.multibloque.Parte.soltar(level, antes);
            for (BlockPos p : nuevas)
                level.invalidateCapabilities(p);
            level.invalidateCapabilities(worldPosition);
            actualizarEstado();
            sendData();
        }
    }

    private void calcularSalidas() {
        salidas.clear();
        BlockPos c = centro();
        List<BlockPos> todo = new ArrayList<>(carcasa);
        todo.add(worldPosition);
        for (BlockPos p : todo)
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (Math.abs(n.getX() - c.getX()) <= 1 && Math.abs(n.getY() - c.getY()) <= 1 && Math.abs(n.getZ() - c.getZ()) <= 1)
                    continue;
                salidas.add(new Salida(n.immutable(), d.getOpposite()));
            }
    }

    private void quitarCarcasas() {
        Map<BlockPos, BlockPos> m = CARCASAS.get(level);
        if (m != null)
            for (BlockPos p : carcasa)
                m.remove(p, worldPosition);
        carcasa.clear();
        salidas.clear();
    }

    /** El controlador se ha roto. */
    public void deshacer() {
        List<BlockPos> antes = new ArrayList<>(carcasa);
        quitarCarcasas();
        formado = false;
        encendido = false;
        if (level != null) {
            for (BlockPos p : antes)
                level.invalidateCapabilities(p);
            if (!level.isClientSide)
                com.voltaje.multibloque.Parte.soltar(level, antes);
        }
    }

    private void apagar() {
        if (encendido && level != null)
            level.playSound(null, worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1f, 0.6f);
        encendido = false;
        generando = 0;
    }

    private void actualizarEstado() {
        BlockState st = getBlockState();
        BlockState nuevo = st.setValue(ReactorControladorBlock.FORMADO, formado).setValue(ReactorControladorBlock.ACTIVA, encendido);
        if (nuevo != st)
            level.setBlock(worldPosition, nuevo, Block.UPDATE_ALL);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server))
            return;
        boolean antesEnc = encendido;
        if (++timer == 1 || timer % 20 == 0)
            comprobar();
        int mb = VoltajeConfig.get(VoltajeConfig.REACTOR_MB_PER_TICK);
        int fe = VoltajeConfig.get(VoltajeConfig.REACTOR_FE_PER_TICK);
        int chispa = VoltajeConfig.get(VoltajeConfig.REACTOR_FE_ENCENDIDO);
        boolean redstone = level.hasNeighborSignal(worldPosition);
        if (!formado || redstone) {
            apagar();
        } else if (!encendido) {
            // Encender: hace falta la chispa y algo de hidrógeno
            if (energy.getEnergyStored() >= chispa && hidrogeno.getFluidAmount() >= mb * 20) {
                energy.consume(chispa);
                encendido = true;
                level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.2f, 0.7f);
                level.playSound(null, worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.4f, 1.6f);
            }
        } else {
            if (hidrogeno.getFluidAmount() < mb)
                apagar();
            else {
                hidrogeno.drain(mb, IFluidHandler.FluidAction.EXECUTE);
                int cabe = energy.getMaxEnergyStored() - energy.getEnergyStored();
                generando = Math.min(fe, cabe);
                energy.setEnergy(energy.getEnergyStored() + generando);
                // Lo que se meta en la cámara se quema
                if (timer % 10 == 0)
                    for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(centro())))
                        e.hurt(level.damageSources().inFire(), 6);
                if (timer % 60 == 0)
                    level.playSound(null, centro(), com.voltaje.sonido.VoltajeSonidos.REACTOR.get(), SoundSource.BLOCKS, 1.0f, 1.1f);
            }
        }
        if (encendido)
            repartir(server);
        if (antesEnc != encendido) {
            actualizarEstado();
            sendData();
        } else if (timer % 10 == 0)
            sendData();
        setChanged();
    }

    /** Suelta la energía a lo que tenga pegado por fuera. */
    private void repartir(ServerLevel server) {
        Map<BlockPos, BlockPos> m = CARCASAS.get(level);
        for (Salida s : salidas) {
            if (energy.getEnergyStored() <= 0)
                return;
            if (m != null && m.containsKey(s.pos()))
                continue;
            IEnergyStorage t = server.getCapability(Capabilities.EnergyStorage.BLOCK, s.pos(), s.cara());
            if (t != null && t.canReceive())
                energy.consume(t.receiveEnergy(energy.getEnergyStored(), false));
        }
    }

    public String estadoTexto() {
        if (!formado)
            return "Reactor sin montar: " + (fallo.isEmpty() ? "falta la estructura de 3x3x3" : fallo);
        if (encendido)
            return "Reactor encendido: " + generando + " FE/t";
        int chispa = VoltajeConfig.get(VoltajeConfig.REACTOR_FE_ENCENDIDO);
        if (energy.getEnergyStored() < chispa)
            return "Reactor listo: necesita " + chispa + " FE para encenderse (tiene " + energy.getEnergyStored() + ")";
        return "Reactor listo: necesita hidrógeno para encenderse";
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Reactor de fusión").withStyle(ChatFormatting.WHITE));
        if (!formado) {
            tooltip.add(Component.literal("    Sin montar").withStyle(ChatFormatting.RED));
            if (!fallo.isEmpty())
                tooltip.add(Component.literal("    " + fallo).withStyle(ChatFormatting.DARK_GRAY));
        } else if (encendido)
            tooltip.add(Component.literal("    Encendido: " + generando + " FE/t").withStyle(ChatFormatting.GREEN));
        else
            tooltip.add(Component.literal("    Apagado (chispa: " + VoltajeConfig.get(VoltajeConfig.REACTOR_FE_ENCENDIDO) + " FE)")
                    .withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("    Hidrógeno: " + hidrogeno.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (level != null) {
            Map<BlockPos, BlockPos> m = CARCASAS.get(level);
            if (m != null)
                for (BlockPos p : carcasa)
                    m.remove(p, worldPosition);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.put("Hidrogeno", hidrogeno.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("Encendido", encendido);
        tag.putBoolean("Formado", formado);
        tag.putInt("Generando", generando);
        tag.putString("Fallo", fallo);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        hidrogeno.readFromNBT(registries, tag.getCompound("Hidrogeno"));
        encendido = tag.getBoolean("Encendido");
        generando = tag.getInt("Generando");
        fallo = tag.getString("Fallo");
        if (clientPacket)
            formado = tag.getBoolean("Formado");
    }
}
