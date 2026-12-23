package com.voltaje.mueble;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.Logros;
import com.voltaje.TieneEnergia;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.gui.MaquinaConGui;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Guarda nueve discos y los va poniendo. La música sale de todos los altavoces que haya cerca (cada uno la oye del que
 * tiene más a mano); si no hay ninguno, del propio equipo. El servidor lleva la cuenta del tiempo y cada jugador pone el sonido.
 */
public class EquipoSonidoBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, MaquinaConGui {

    public static final int DISCOS = 9, ALCANCE = 48, MAX_VOLUMEN = 6;
    private static final int GASTO = 10, GASTO_ALTAVOZ = 2, MAX_ALTAVOCES = 64;
    /** Qué hace al acabar un disco. */
    public static final String[] MODOS = { "En orden", "Repetir", "Al azar" };

    private final MotorEnergyStorage energy = new MotorEnergyStorage(40_000, 1_000);
    private final ItemStackHandler items = new ItemStackHandler(DISCOS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return esDisco(stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            cambio = true;
            // se han llevado el que sonaba
            if (level != null && !level.isClientSide && sonando && slot == puesto)
                parar();
        }
    };
    private int puesto = 0, tiempo = 0, modo = 0, volumen = 3;
    /** Cambia cada vez que empieza un disco: así el juego de cada uno sabe que tiene que ponerlo desde el principio. */
    private int vez = 0;
    private boolean sonando = false, conRedstone = false, cambio = false;
    private final List<BlockPos> altavoces = new ArrayList<>();

    public EquipoSonidoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public static boolean esDisco(ItemStack s) {
        return s.has(DataComponents.JUKEBOX_PLAYABLE);
    }

    public ItemStackHandler items() {
        return items;
    }

    public boolean sonando() {
        return sonando;
    }

    public int getPuesto() {
        return puesto;
    }

    public int getVez() {
        return vez;
    }

    public int getVolumen() {
        return volumen;
    }

    public List<BlockPos> altavoces() {
        return altavoces;
    }

    /** La canción del disco que está puesto. */
    @Nullable
    public Holder<JukeboxSong> cancion() {
        return level == null ? null : cancion(items.getStackInSlot(puesto)).orElse(null);
    }

    private Optional<Holder<JukeboxSong>> cancion(ItemStack s) {
        return s.isEmpty() ? Optional.empty() : JukeboxSong.fromStack(level.registryAccess(), s);
    }

    private int gasto() {
        return GASTO + GASTO_ALTAVOZ * altavoces.size();
    }

    // ------------------------------------------------------------------ poner y quitar

    private void poner(int cual) {
        Optional<Holder<JukeboxSong>> c = cancion(items.getStackInSlot(cual));
        if (c.isEmpty() || energy.getEnergyStored() < gasto()) {
            parar();
            return;
        }
        puesto = cual;
        tiempo = 0;
        vez++;
        sonando = true;
        avisar();
    }

    private void parar() {
        if (!sonando)
            return;
        sonando = false;
        tiempo = 0;
        avisar();
    }

    private void avisar() {
        BloqueConBE.activa(level, worldPosition, sonando);
        buscarAltavoces();
        setChanged();
        sendData();
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    /** El siguiente disco que haya, hacia delante o hacia atrás. */
    private int siguiente(int paso) {
        for (int i = 1; i <= DISCOS; i++) {
            int j = Math.floorMod(puesto + paso * i, DISCOS);
            if (!items.getStackInSlot(j).isEmpty())
                return j;
        }
        return -1;
    }

    private int alAzar() {
        List<Integer> hay = new ArrayList<>();
        for (int i = 0; i < DISCOS; i++)
            if (!items.getStackInSlot(i).isEmpty() && i != puesto)
                hay.add(i);
        return hay.isEmpty() ? siguiente(1) : hay.get(level.random.nextInt(hay.size()));
    }

    private void saltar(int paso) {
        int j = modo == 2 && paso > 0 ? alAzar() : siguiente(paso);
        if (j < 0)
            parar();
        else
            poner(j);
    }

    boolean hayHueco() {
        for (int i = 0; i < DISCOS; i++)
            if (items.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    void meter(Player p, InteractionHand mano) {
        for (int i = 0; i < DISCOS; i++)
            if (items.getStackInSlot(i).isEmpty()) {
                items.setStackInSlot(i, p.getItemInHand(mano).split(1));
                if (!sonando) {
                    poner(i);
                    if (p instanceof ServerPlayer sp && sonando)
                        Logros.dar(sp, "equipo_sonido");
                }
                return;
            }
    }

    void soltar() {
        for (int i = 0; i < DISCOS; i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(i));
        for (BlockPos p : altavoces)
            if (level.getBlockEntity(p) instanceof AltavozBlockEntity a)
                a.callar(worldPosition);
    }

    /** Con señal suena, y al quitarla se para. */
    void mirarRedstone() {
        boolean r = level.hasNeighborSignal(worldPosition);
        if (r == conRedstone)
            return;
        conRedstone = r;
        if (!r)
            parar();
        else if (!sonando)
            poner(items.getStackInSlot(puesto).isEmpty() ? Math.max(0, siguiente(1)) : puesto);
    }

    // ------------------------------------------------------------------ altavoces

    private void buscarAltavoces() {
        List<BlockPos> antes = new ArrayList<>(altavoces);
        altavoces.clear();
        int x0 = SectionPos.blockToSectionCoord(worldPosition.getX() - ALCANCE), x1 = SectionPos.blockToSectionCoord(worldPosition.getX() + ALCANCE);
        int z0 = SectionPos.blockToSectionCoord(worldPosition.getZ() - ALCANCE), z1 = SectionPos.blockToSectionCoord(worldPosition.getZ() + ALCANCE);
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++) {
                LevelChunk c = level.getChunkSource().getChunkNow(x, z);
                if (c == null)
                    continue;
                for (BlockEntity be : c.getBlockEntities().values())
                    if (altavoces.size() < MAX_ALTAVOCES && be instanceof AltavozBlockEntity a && !a.isRemoved() && a.getBlockPos().closerThan(worldPosition, ALCANCE) && a.conectar(this))
                        altavoces.add(a.getBlockPos());
            }
        for (BlockPos p : antes)
            if (!altavoces.contains(p) && level.getBlockEntity(p) instanceof AltavozBlockEntity a)
                a.callar(worldPosition);
        if (!antes.equals(altavoces))
            cambio = true;
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            tiempo = sonando ? tiempo + 1 : 0;
            com.voltaje.client.MusicaCliente.mirar(this);
            return;
        }
        if (sonando) {
            Holder<JukeboxSong> c = cancion();
            if (c == null || energy.getEnergyStored() < gasto())
                parar();
            else {
                energy.consume(gasto());
                if (++tiempo >= c.value().lengthInTicks() + 20) {
                    if (modo == 1)
                        poner(puesto);
                    else
                        saltar(1);
                }
            }
        }
        if ((level.getGameTime() + worldPosition.asLong()) % 40 == 0)
            buscarAltavoces();
        if (cambio || level.getGameTime() % 40 == 0) {
            cambio = false;
            sendData();
        }
    }

    // ------------------------------------------------------------------ la pantalla

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    public int getEnergiaGui() {
        return energy.getEnergyStored();
    }

    @Override
    public int getCapacidadGui() {
        return energy.getMaxEnergyStored();
    }

    @Override
    public int getProgresoGui() {
        return tiempo / 20;
    }

    @Override
    public int getProgresoMaxGui() {
        Holder<JukeboxSong> c = sonando ? cancion() : null;
        return c == null ? 0 : c.value().lengthInTicks() / 20;
    }

    @Override
    public IItemHandlerModifiable getItemsGui() {
        return items;
    }

    /** 0: qué disco suena (o -1). 1: volumen + 10 * modo + 100 * altavoces. */
    @Override
    public int getExtraGui(int i) {
        return i == 0 ? sonando ? puesto : -1 : volumen + modo * 10 + altavoces.size() * 100;
    }

    @Override
    public void botonGui(Player player, int id) {
        switch (id) {
            case 0 -> saltar(-1);
            case 1 -> {
                if (sonando)
                    parar();
                else
                    poner(items.getStackInSlot(puesto).isEmpty() ? Math.max(0, siguiente(1)) : puesto);
            }
            case 2 -> saltar(1);
            case 3 -> modo = (modo + 1) % MODOS.length;
            case 4 -> volumen = Math.max(1, volumen - 1);
            case 5 -> volumen = Math.min(MAX_VOLUMEN, volumen + 1);
            default -> {
                return;
            }
        }
        if (id == 1 && !sonando && siguiente(1) >= 0 && energy.getEnergyStored() < gasto())
            player.displayClientMessage(Component.literal("El equipo no tiene energía").withStyle(ChatFormatting.RED), true);
        if (sonando && player instanceof ServerPlayer sp)
            Logros.dar(sp, "equipo_sonido");
        setChanged();
        sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Equipo de sonido").withStyle(ChatFormatting.WHITE));
        Holder<JukeboxSong> c = sonando ? cancion() : null;
        tooltip.add(c == null ? Component.literal("    Parado").withStyle(ChatFormatting.GRAY) : Component.literal("    ♪ ").append(c.value().description()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Altavoces: " + altavoces.size() + " (a " + ALCANCE + " bloques como mucho)").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.put("Items", items.serializeNBT(registries));
        tag.putInt("Puesto", puesto);
        tag.putInt("Tiempo", tiempo);
        tag.putInt("Modo", modo);
        tag.putInt("Volumen", volumen);
        tag.putInt("Vez", vez);
        tag.putBoolean("Sonando", sonando);
        tag.putBoolean("Redstone", conRedstone);
        if (clientPacket)
            tag.putLongArray("Altavoces", altavoces.stream().mapToLong(BlockPos::asLong).toArray());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        if (tag.contains("Items"))
            items.deserializeNBT(registries, tag.getCompound("Items"));
        puesto = Math.floorMod(tag.getInt("Puesto"), DISCOS);
        tiempo = tag.getInt("Tiempo");
        modo = Math.floorMod(tag.getInt("Modo"), MODOS.length);
        volumen = tag.contains("Volumen") ? Math.max(1, Math.min(MAX_VOLUMEN, tag.getInt("Volumen"))) : 3;
        vez = tag.getInt("Vez");
        sonando = tag.getBoolean("Sonando");
        conRedstone = tag.getBoolean("Redstone");
        if (clientPacket) {
            altavoces.clear();
            for (long l : tag.getLongArray("Altavoces"))
                altavoces.add(BlockPos.of(l));
        }
    }
}
