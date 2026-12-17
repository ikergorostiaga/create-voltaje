package com.voltaje.antenaobj;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

public class AntenaObjetosBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACITY = 20_000;
    /** Receptoras que se apuntan cada tick: mundo → canal → posición → último tick visto. */
    private static final Map<Level, Map<Integer, Map<BlockPos, Long>>> RECEPTORAS = new WeakHashMap<>();

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACITY, 2_000);
    private final ItemStackHandler buffer = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private int canal = 1;
    private int turno = 0;
    private int timer = 0, syncTimer = 0;

    /** La emisora solo deja meter; la receptora solo deja sacar. */
    private final IItemHandler vistaExterior = new IItemHandler() {
        public int getSlots() { return buffer.getSlots(); }
        public ItemStack getStackInSlot(int slot) { return buffer.getStackInSlot(slot); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean sim) { return esEmisora() ? buffer.insertItem(slot, stack, sim) : stack; }
        public ItemStack extractItem(int slot, int amount, boolean sim) { return esEmisora() ? ItemStack.EMPTY : buffer.extractItem(slot, amount, sim); }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return esEmisora(); }
    };

    public AntenaObjetosBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public IItemHandler getItemHandler() {
        return vistaExterior;
    }

    public boolean esEmisora() {
        return getBlockState().getValue(AntenaObjetosBlock.EMISORA);
    }

    public void siguienteCanal(Player player) {
        canal = canal % 16 + 1;
        player.displayClientMessage(Component.literal("Canal " + canal).withStyle(ChatFormatting.AQUA), true);
        setChanged();
        sendData();
    }

    public void avisar(Player player, boolean emisora) {
        player.displayClientMessage(Component.literal(emisora ? "Antena emisora (manda objetos)" : "Antena receptora (recibe objetos)")
                .withStyle(emisora ? ChatFormatting.RED : ChatFormatting.GREEN), true);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
        if (esEmisora()) {
            if (++timer >= 5) {
                timer = 0;
                enviar();
            }
            return;
        }
        RECEPTORAS.computeIfAbsent(level, l -> new HashMap<>())
                .computeIfAbsent(canal, c -> new HashMap<>())
                .put(worldPosition.immutable(), level.getGameTime());
        if (++timer >= 10) {
            timer = 0;
            soltar();
        }
    }

    /** Emisora: reparte lo que tiene entre las receptoras de su canal. */
    private void enviar() {
        Map<BlockPos, Long> lista = RECEPTORAS.getOrDefault(level, Map.of()).getOrDefault(canal, Map.of());
        int range = VoltajeConfig.get(VoltajeConfig.ANTENA_OBJETOS_ALCANCE);
        long now = level.getGameTime();
        lista.entrySet().removeIf(e -> now - e.getValue() > 5);
        List<AntenaObjetosBlockEntity> destinos = new ArrayList<>();
        for (BlockPos p : lista.keySet()) {
            if (range > 0 && p.distSqr(worldPosition) > (double) range * range)
                continue;
            if (level.isLoaded(p) && level.getBlockEntity(p) instanceof AntenaObjetosBlockEntity a && !a.esEmisora() && a.canal == canal)
                destinos.add(a);
        }
        if (destinos.isEmpty())
            return;
        destinos.sort((a, b) -> a.worldPosition.compareTo(b.worldPosition));
        aspirar();
        int fe = VoltajeConfig.get(VoltajeConfig.ANTENA_OBJETOS_FE_POR_OBJETO);
        int cupo = 16;
        for (int slot = 0; slot < buffer.getSlots() && cupo > 0; slot++) {
            ItemStack sim = buffer.extractItem(slot, cupo, true);
            if (sim.isEmpty())
                continue;
            int pagable = fe <= 0 ? sim.getCount() : Math.min(sim.getCount(), energy.getEnergyStored() / fe);
            if (pagable <= 0)
                return;
            sim = sim.copyWithCount(pagable);
            for (int k = 0; k < destinos.size() && !sim.isEmpty(); k++) {
                AntenaObjetosBlockEntity d = destinos.get((turno + k) % destinos.size());
                ItemStack resto = ItemHandlerHelper.insertItemStacked(d.buffer, sim, false);
                int n = sim.getCount() - resto.getCount();
                if (n <= 0)
                    continue;
                buffer.extractItem(slot, n, false);
                energy.consume(n * fe);
                cupo -= n;
                turno = (turno + k + 1) % destinos.size();
                sim = resto;
            }
        }
    }

    /** Emisora: saca objetos de los cofres e inventarios que tenga pegados (hasta 16 cada vez). */
    private void aspirar() {
        int cupo = 16;
        for (Direction d : Direction.values()) {
            if (cupo <= 0)
                return;
            BlockPos n = worldPosition.relative(d);
            if (level.getBlockEntity(n) instanceof AntenaObjetosBlockEntity)
                continue;
            IItemHandler src = level.getCapability(Capabilities.ItemHandler.BLOCK, n, d.getOpposite());
            if (src == null)
                continue;
            for (int i = 0; i < src.getSlots() && cupo > 0; i++) {
                ItemStack sim = src.extractItem(i, cupo, true);
                if (sim.isEmpty())
                    continue;
                ItemStack resto = ItemHandlerHelper.insertItemStacked(buffer, sim, true);
                int n2 = sim.getCount() - resto.getCount();
                if (n2 <= 0)
                    continue;
                ItemStack real = src.extractItem(i, n2, false);
                ItemStack sobra = ItemHandlerHelper.insertItemStacked(buffer, real, false);
                if (!sobra.isEmpty())
                    src.insertItem(i, sobra, false);
                cupo -= real.getCount() - sobra.getCount();
            }
        }
    }

    /** Receptora: mete lo que ha recibido en los inventarios pegados. */
    private void soltar() {
        for (Direction d : Direction.values()) {
            BlockPos n = worldPosition.relative(d);
            if (level.getBlockEntity(n) instanceof AntenaObjetosBlockEntity)
                continue;
            IItemHandler dest = level.getCapability(Capabilities.ItemHandler.BLOCK, n, d.getOpposite());
            if (dest == null)
                continue;
            for (int i = 0; i < buffer.getSlots(); i++) {
                ItemStack s = buffer.getStackInSlot(i);
                if (!s.isEmpty())
                    buffer.setStackInSlot(i, ItemHandlerHelper.insertItemStacked(dest, s.copy(), false));
            }
        }
    }

    public void soltarContenido() {
        if (level == null)
            return;
        for (int i = 0; i < buffer.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), buffer.getStackInSlot(i));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean emisora = esEmisora();
        tooltip.add(Component.literal("    Antena de objetos " + (emisora ? "emisora" : "receptora"))
                .withStyle(emisora ? ChatFormatting.RED : ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Canal: " + canal).withStyle(ChatFormatting.AQUA));
        int n = 0;
        for (int i = 0; i < buffer.getSlots(); i++)
            n += buffer.getStackInSlot(i).getCount();
        tooltip.add(Component.literal("    Objetos dentro: " + n).withStyle(ChatFormatting.GRAY));
        if (emisora)
            tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                    .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Canal", canal);
        tag.put("Buffer", buffer.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        canal = Math.max(1, tag.getInt("Canal"));
        if (tag.contains("Buffer"))
            buffer.deserializeNBT(registries, tag.getCompound("Buffer"));
    }
}
