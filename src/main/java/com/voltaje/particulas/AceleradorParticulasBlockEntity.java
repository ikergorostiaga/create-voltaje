package com.voltaje.particulas;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;
import com.voltaje.particulas.ImanBlock.Forma;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Acelerador de partículas: un anillo cerrado de imanes con el inyector metido en el anillo. Con mucha energía
 * acelera partículas y fabrica antimateria. Cuanto más largo el anillo, más rápido.
 */
public class AceleradorParticulasBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BloqueConBE.Usable {

    private static final Direction[] HORIZ = { Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST };

    private final MotorEnergyStorage energy = new MotorEnergyStorage(2_000_000, 100_000);
    private final ItemStackHandler salida = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler vista = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return salida.getStackInSlot(slot); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return salida.extractItem(slot, amount, simulate); }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return false; }
    };

    /** El anillo, en orden, empezando por el inyector (se manda al cliente para dibujar las partículas). */
    private List<BlockPos> anillo = new ArrayList<>();
    private boolean formado = false, trabajando = false;
    private String fallo = "";
    private long progreso = 0;
    private int timer = 0;

    public AceleradorParticulasBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public IItemHandler getItemHandler() {
        return vista;
    }

    public List<BlockPos> getAnillo() {
        return anillo;
    }

    public boolean trabajando() {
        return trabajando;
    }

    private boolean esAnillo(BlockPos p) {
        BlockState st = level.getBlockState(p);
        return st.is(VoltajeBlocks.IMAN_ACELERADOR.get()) || p.equals(worldPosition);
    }

    /** Recorre el anillo desde el inyector. */
    public void comprobar() {
        if (level == null || level.isClientSide)
            return;
        List<BlockPos> nuevo = new ArrayList<>();
        String error = "";
        List<Direction> salidas = vecinos(worldPosition);
        if (salidas.size() != 2)
            error = "El inyector tiene que estar en el anillo, con un imán a cada lado";
        else {
            nuevo.add(worldPosition);
            BlockPos antes = worldPosition, actual = worldPosition.relative(salidas.get(0));
            int max = VoltajeConfig.get(VoltajeConfig.ACEL_MAX_ANILLO);
            while (!actual.equals(worldPosition)) {
                if (nuevo.size() > max) {
                    error = "El anillo es demasiado largo (como mucho " + max + " bloques)";
                    break;
                }
                List<Direction> v = vecinos(actual);
                if (v.size() != 2) {
                    error = "El anillo se rompe o se cruza en " + actual.getX() + " " + actual.getY() + " " + actual.getZ();
                    break;
                }
                nuevo.add(actual);
                BlockPos sig = actual.relative(v.get(0));
                if (sig.equals(antes))
                    sig = actual.relative(v.get(1));
                antes = actual;
                actual = sig;
            }
        }
        int min = VoltajeConfig.get(VoltajeConfig.ACEL_MIN_ANILLO);
        if (error.isEmpty() && nuevo.size() < min)
            error = "El anillo es muy corto: tiene " + nuevo.size() + " bloques y necesita " + min;
        boolean ok = error.isEmpty();
        fallo = error;
        if (ok && (!formado || !nuevo.equals(anillo))) {
            soltarImanes(anillo, nuevo);
            anillo = nuevo;
            for (int i = 1; i < anillo.size(); i++)
                forma(anillo.get(i), anillo.get(i - 1), anillo.get((i + 1) % anillo.size()));
        } else if (!ok && !anillo.isEmpty()) {
            soltarImanes(anillo, List.of());
            anillo = new ArrayList<>();
        }
        if (ok != formado) {
            formado = ok;
            sendData();
        }
    }

    private List<Direction> vecinos(BlockPos p) {
        List<Direction> l = new ArrayList<>();
        for (Direction d : HORIZ)
            if (esAnillo(p.relative(d)))
                l.add(d);
        return l;
    }

    private void forma(BlockPos p, BlockPos a, BlockPos b) {
        boolean n = a.equals(p.north()) || b.equals(p.north()), s = a.equals(p.south()) || b.equals(p.south());
        boolean e = a.equals(p.east()) || b.equals(p.east()), w = a.equals(p.west()) || b.equals(p.west());
        Forma f = n && s ? Forma.Z : e && w ? Forma.X : n && e ? Forma.NE : n && w ? Forma.NW : s && e ? Forma.SE : Forma.SW;
        BlockState st = level.getBlockState(p);
        if (st.hasProperty(ImanBlock.FORMA) && st.getValue(ImanBlock.FORMA) != f)
            level.setBlock(p, st.setValue(ImanBlock.FORMA, f), Block.UPDATE_CLIENTS);
    }

    private void soltarImanes(List<BlockPos> viejo, List<BlockPos> nuevo) {
        for (BlockPos p : viejo) {
            if (nuevo.contains(p) || !level.isLoaded(p))
                continue;
            BlockState st = level.getBlockState(p);
            if (st.hasProperty(ImanBlock.FORMA))
                level.setBlock(p, st.setValue(ImanBlock.FORMA, Forma.SUELTO).setValue(ImanBlock.ACTIVA, false), Block.UPDATE_CLIENTS);
        }
    }

    public void deshacer() {
        if (level == null || level.isClientSide)
            return;
        soltarImanes(anillo, List.of());
        anillo = new ArrayList<>();
        formado = false;
        ItemStack s = salida.getStackInSlot(0);
        if (!s.isEmpty())
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                    worldPosition.getZ() + 0.5, s);
    }

    private void encender(boolean si) {
        for (BlockPos p : anillo) {
            BlockState st = level.getBlockState(p);
            if (st.hasProperty(ImanBlock.ACTIVA) && st.getValue(ImanBlock.ACTIVA) != si)
                level.setBlock(p, st.setValue(ImanBlock.ACTIVA, si), Block.UPDATE_CLIENTS);
        }
        BloqueConBE.activa(level, worldPosition, si);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (++timer == 1 || timer % 40 == 0)
            comprobar();
        boolean antes = trabajando;
        int fe = VoltajeConfig.get(VoltajeConfig.ACEL_FE_PER_TICK);
        ItemStack hecho = salida.getStackInSlot(0);
        trabajando = formado && !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= fe
                && hecho.getCount() < 64;
        if (trabajando) {
            energy.consume(fe);
            progreso += anillo.size();
            if (progreso >= (long) VoltajeConfig.get(VoltajeConfig.ACEL_PROGRESO)) {
                progreso = 0;
                salida.insertItem(0, new ItemStack(VoltajeItems.ANTIMATERIA.get()), false);
                level.playSound(null, worldPosition, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1f, 1.8f);
            }
            if (timer % 80 == 0)
                level.playSound(null, worldPosition, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 0.6f, 1.9f);
        }
        if (antes != trabajando) {
            encender(trabajando);
            sendData();
        }
        // la antimateria sale sola a un cofre pegado al inyector
        if (timer % 20 == 0 && !salida.getStackInSlot(0).isEmpty())
            for (Direction d : Direction.values()) {
                if (anillo.contains(worldPosition.relative(d)))
                    continue;
                IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(d), d.getOpposite());
                if (h == null)
                    continue;
                ItemStack s = salida.extractItem(0, 64, true);
                ItemStack resto = ItemHandlerHelper.insertItemStacked(h, s, false);
                salida.extractItem(0, s.getCount() - resto.getCount(), false);
                break;
            }
        if (timer % 20 == 0)
            sendData();
        setChanged();
    }

    @Override
    public void usar(Player player, boolean agachado) {
        comprobar();
        if (!salida.getStackInSlot(0).isEmpty())
            recoger(player);
        else
            player.displayClientMessage(Component.literal(estadoTexto()), true);
    }

    public void recoger(Player player) {
        ItemStack s = salida.extractItem(0, 64, false);
        if (!s.isEmpty() && !player.getInventory().add(s))
            player.drop(s, false);
    }

    public String estadoTexto() {
        if (!formado)
            return "Acelerador sin montar: " + (fallo.isEmpty() ? "falta el anillo de imanes" : fallo);
        return "Acelerador: anillo de " + anillo.size() + " bloques, " + porcentaje() + "% de la siguiente antimateria";
    }

    private int porcentaje() {
        return (int) (progreso * 100 / Math.max(1, VoltajeConfig.get(VoltajeConfig.ACEL_PROGRESO)));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Acelerador de partículas").withStyle(ChatFormatting.WHITE));
        if (!formado) {
            tooltip.add(Component.literal("    Sin montar").withStyle(ChatFormatting.RED));
            if (!fallo.isEmpty())
                tooltip.add(Component.literal("    " + fallo).withStyle(ChatFormatting.DARK_GRAY));
        } else {
            tooltip.add(Component.literal("    Anillo: " + anillo.size() + " bloques").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.literal("    " + (trabajando ? "Acelerando: " + porcentaje() + "%" : "Parado (necesita "
                    + VoltajeConfig.get(VoltajeConfig.ACEL_FE_PER_TICK) + " FE/t)"))
                    .withStyle(trabajando ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.YELLOW));
        }
        tooltip.add(Component.literal("    Antimateria hecha: " + salida.getStackInSlot(0).getCount()).withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.put("Salida", salida.serializeNBT(registries));
        tag.putLong("Progreso", progreso);
        if (clientPacket) {
            long[] l = new long[anillo.size()];
            for (int i = 0; i < l.length; i++)
                l[i] = anillo.get(i).asLong();
            tag.put("Anillo", new LongArrayTag(l));
            tag.putBoolean("Formado", formado);
            tag.putBoolean("Trabajando", trabajando);
            tag.putString("Fallo", fallo);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        salida.deserializeNBT(registries, tag.getCompound("Salida"));
        progreso = tag.getLong("Progreso");
        if (clientPacket) {
            anillo = new ArrayList<>();
            for (long v : tag.getLongArray("Anillo"))
                anillo.add(BlockPos.of(v));
            formado = tag.getBoolean("Formado");
            trabajando = tag.getBoolean("Trabajando");
            fallo = tag.getString("Fallo");
        }
    }
}
