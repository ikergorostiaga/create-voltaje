package com.voltaje.dron;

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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

public class PlataformaDronesBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACIDAD = 50_000;
    /** Si un dron tarda más que esto en volver, se da por perdido y sale otro. */
    private static final int ESPERA_MAXIMA = 20 * 60 * 5;
    /** Receptoras que se apuntan cada tick: mundo → canal → posición → último tick visto. */
    private static final Map<Level, Map<Integer, Map<BlockPos, Long>>> RECEPTORAS = new WeakHashMap<>();

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACIDAD, 5_000);
    private final ItemStackHandler buffer = new ItemStackHandler(9) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private int canal = 1;
    private int turno = 0;
    private boolean dronFuera = false;
    private long salida = 0;
    private int timer = 0, syncTimer = 0;
    private String estado = "";

    private final IItemHandler vistaExterior = new IItemHandler() {
        public int getSlots() { return buffer.getSlots(); }
        public ItemStack getStackInSlot(int slot) { return buffer.getStackInSlot(slot); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean sim) { return esEmisora() ? buffer.insertItem(slot, stack, sim) : stack; }
        public ItemStack extractItem(int slot, int amount, boolean sim) { return esEmisora() ? ItemStack.EMPTY : buffer.extractItem(slot, amount, sim); }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return esEmisora(); }
    };

    public PlataformaDronesBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        return getBlockState().getValue(PlataformaDronesBlock.EMISORA);
    }

    public void siguienteCanal(Player player) {
        canal = canal % 16 + 1;
        player.displayClientMessage(Component.literal("Canal " + canal).withStyle(ChatFormatting.AQUA), true);
        setChanged();
        sendData();
    }

    public void avisar(Player player, boolean emisora) {
        player.displayClientMessage(Component.literal(emisora ? "Plataforma emisora (manda drones)" : "Plataforma receptora (recibe drones)")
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
        if (!esEmisora()) {
            RECEPTORAS.computeIfAbsent(level, l -> new HashMap<>()).computeIfAbsent(canal, c -> new HashMap<>())
                    .put(worldPosition.immutable(), level.getGameTime());
            if (++timer >= 10) {
                timer = 0;
                soltar();
            }
            return;
        }
        if (++timer < 20)
            return;
        timer = 0;
        if (dronFuera && level.getGameTime() - salida < ESPERA_MAXIMA) {
            estado = "Dron de viaje";
            return;
        }
        dronFuera = false;
        aspirar();
        enviar();
    }

    private void enviar() {
        int slot = -1;
        for (int i = 0; i < buffer.getSlots(); i++)
            if (!buffer.getStackInSlot(i).isEmpty()) {
                slot = i;
                break;
            }
        if (slot < 0) {
            estado = "Esperando objetos";
            return;
        }
        int alcance = VoltajeConfig.get(VoltajeConfig.DRON_ALCANCE);
        long now = level.getGameTime();
        Map<BlockPos, Long> lista = RECEPTORAS.getOrDefault(level, Map.of()).getOrDefault(canal, Map.of());
        lista.entrySet().removeIf(e -> now - e.getValue() > 5);
        List<BlockPos> destinos = new ArrayList<>();
        for (BlockPos p : lista.keySet())
            if (p.distSqr(worldPosition) <= (double) alcance * alcance && !p.equals(worldPosition))
                destinos.add(p);
        if (destinos.isEmpty()) {
            estado = "No hay plataformas receptoras en el canal " + canal;
            return;
        }
        destinos.sort(BlockPos::compareTo);
        BlockPos destino = destinos.get(turno++ % destinos.size());
        int distancia = (int) Math.sqrt(destino.distSqr(worldPosition));
        int coste = VoltajeConfig.get(VoltajeConfig.DRON_FE_BASE) + distancia * VoltajeConfig.get(VoltajeConfig.DRON_FE_POR_BLOQUE);
        if (energy.getEnergyStored() < coste) {
            estado = "Le falta energía: el viaje cuesta " + coste + " FE";
            return;
        }
        ItemStack carga = buffer.extractItem(slot, 64, false);
        energy.consume(coste);
        DronEntity dron = DronEntity.crear(level, worldPosition, destino, carga);
        level.addFreshEntity(dron);
        dronFuera = true;
        salida = now;
        estado = "Dron de viaje";
        level.playSound(null, worldPosition, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 0.8f, 1.4f);
        setChanged();
    }

    /** El dron llega a esta receptora: guarda lo que quepa y devuelve lo que sobre. */
    public ItemStack recibir(ItemStack carga) {
        ItemStack resto = ItemHandlerHelper.insertItemStacked(buffer, carga, false);
        setChanged();
        return resto;
    }

    /** Lo que el dron no pudo entregar vuelve a la emisora. */
    public ItemStack devolver(ItemStack carga) {
        if (carga.isEmpty())
            return carga;
        return ItemHandlerHelper.insertItemStacked(buffer, carga, false);
    }

    public void dronVuelto() {
        dronFuera = false;
        setChanged();
    }

    /** Emisora: coge objetos de los cofres e inventarios pegados (hasta un montón cada vez). */
    private void aspirar() {
        int cupo = 64;
        for (Direction d : Direction.values()) {
            if (cupo <= 0)
                return;
            BlockPos n = worldPosition.relative(d);
            if (level.getBlockEntity(n) instanceof PlataformaDronesBlockEntity)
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

    /** Receptora: mete lo recibido en los inventarios pegados. */
    private void soltar() {
        for (Direction d : Direction.values()) {
            BlockPos n = worldPosition.relative(d);
            if (level.getBlockEntity(n) instanceof PlataformaDronesBlockEntity)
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
        tooltip.add(Component.literal("    Plataforma de drones " + (emisora ? "emisora" : "receptora"))
                .withStyle(emisora ? ChatFormatting.RED : ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Canal: " + canal).withStyle(ChatFormatting.AQUA));
        if (emisora && !estado.isEmpty())
            tooltip.add(Component.literal("    " + estado).withStyle(ChatFormatting.GRAY));
        int n = 0;
        for (int i = 0; i < buffer.getSlots(); i++)
            n += buffer.getStackInSlot(i).getCount();
        tooltip.add(Component.literal("    Objetos dentro: " + n).withStyle(ChatFormatting.GRAY));
        if (emisora)
            tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE")
                    .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Canal", canal);
        tag.put("Buffer", buffer.serializeNBT(registries));
        tag.putString("Estado", estado);
        if (!clientPacket) {
            tag.putBoolean("DronFuera", dronFuera);
            tag.putLong("Salida", salida);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        canal = Math.max(1, tag.getInt("Canal"));
        if (tag.contains("Buffer"))
            buffer.deserializeNBT(registries, tag.getCompound("Buffer"));
        estado = tag.getString("Estado");
        if (!clientPacket) {
            dronFuera = tag.getBoolean("DronFuera");
            salida = tag.getLong("Salida");
        }
    }
}
