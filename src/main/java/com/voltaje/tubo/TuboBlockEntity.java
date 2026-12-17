package com.voltaje.tubo;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.gui.MaquinaConGui;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Lo que guarda cada tubo: qué caras cerró el jugador, el filtro (si es de filtro) y a quién le toca recibir. */
public class TuboBlockEntity extends SmartBlockEntity implements MaquinaConGui {

    private byte cerradas = 0;
    /** A qué destino le toca el siguiente objeto (reparto por turnos). */
    int turno = 0;
    private int timer = 0;
    @Nullable
    private FilterItemStack filtroCache;

    private final ItemStackHandler filtro = new ItemStackHandler(1) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            filtroCache = null;
            setChanged();
        }
    };

    private final Map<Direction, IItemHandler> entradas = new EnumMap<>(Direction.class);
    private final IItemHandler entradaSinLado = new Entrada(null);

    public TuboBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (Direction d : Direction.values())
            entradas.put(d, new Entrada(d));
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public NivelTubo nivel() {
        return getBlockState().getBlock() instanceof TuboBlock t ? t.nivel : NivelTubo.COBRE;
    }

    public boolean cerrada(Direction d) {
        return (cerradas >> d.ordinal() & 1) != 0;
    }

    public void cerrar(Direction d, boolean cerrar) {
        if (cerrar)
            cerradas |= (byte) (1 << d.ordinal());
        else
            cerradas &= (byte) ~(1 << d.ordinal());
        setChanged();
        sendData();
    }

    /** Si este tubo deja pasar ese objeto (solo el tubo con filtro pone pegas). */
    public boolean acepta(ItemStack stack) {
        if (nivel() != NivelTubo.FILTRO)
            return true;
        ItemStack f = filtro.getStackInSlot(0);
        if (f.isEmpty() || level == null)
            return true;
        if (filtroCache == null)
            filtroCache = FilterItemStack.of(f);
        return filtroCache.test(level, stack);
    }

    public IItemHandler getEntrada(@Nullable Direction lado) {
        return lado == null ? entradaSinLado : entradas.get(lado);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        NivelTubo nivel = nivel();
        if (++timer < nivel.ticks())
            return;
        timer = 0;
        BlockState st = getBlockState();
        if (!(st.getBlock() instanceof TuboBlock))
            return;
        for (Direction d : Direction.values()) {
            if (st.getValue(TuboBlock.PROPS.get(d)) != ModoTubo.SACA)
                continue;
            BlockPos fuente = worldPosition.relative(d);
            IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, fuente, d.getOpposite());
            if (h != null)
                TuboRed.mover(level, this, h, fuente, nivel.objetos());
        }
    }

    public void soltarFiltro() {
        if (level != null)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    filtro.getStackInSlot(0));
    }

    // Pantalla (solo la usa el tubo con filtro)
    @Override
    public int getEnergiaGui() {
        return 0;
    }

    @Override
    public int getCapacidadGui() {
        return 0;
    }

    @Override
    public IItemHandlerModifiable getItemsGui() {
        return filtro;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putByte("Cerradas", cerradas);
        if (!clientPacket) {
            tag.putInt("Turno", turno);
            tag.put("Filtro", filtro.serializeNBT(registries));
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        cerradas = tag.getByte("Cerradas");
        if (!clientPacket) {
            turno = tag.getInt("Turno");
            if (tag.contains("Filtro"))
                filtro.deserializeNBT(registries, tag.getCompound("Filtro"));
        }
    }

    /** Lo que ven las tolvas y embudos: lo que meten se reparte por la red. */
    private class Entrada implements IItemHandler {
        @Nullable
        private final Direction lado;

        Entrada(@Nullable Direction lado) {
            this.lado = lado;
        }

        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return ItemStack.EMPTY; }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (level == null || level.isClientSide || stack.isEmpty() || !acepta(stack))
                return stack;
            return TuboRed.meter(level, TuboBlockEntity.this, lado, stack, simulate);
        }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return true; }
    }
}
