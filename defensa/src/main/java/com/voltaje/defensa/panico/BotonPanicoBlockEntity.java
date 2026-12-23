package com.voltaje.defensa.panico;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.alarma.SirenaBlockEntity;
import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.porton.PortonBlockEntity;
import com.voltaje.defensa.puente.PuenteBlockEntity;
import com.voltaje.foco.FocoBlockEntity;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/**
 * El botón del pánico: al pulsarlo cierra todas las puertas, trampillas y portones de alrededor, sube los puentes levadizos,
 * enciende los focos en rojo y hace sonar las sirenas. Al pulsarlo otra vez deja todo como estaba.
 */
public class BotonPanicoBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BloqueConBE.Usable, BloqueDefensa.ConSenal {

    public static final int RADIO = 48, ALTO = 32;
    /** Lo que duran las sirenas y los focos. Lo que se ha cerrado sigue cerrado hasta que se pulse otra vez. */
    private static final int DURA = 20 * 90;

    private final List<BlockPos> cerradas = new ArrayList<>(), portones = new ArrayList<>(), puentes = new ArrayList<>();
    private boolean pulsado = false, conRedstone = false;
    private int resto = 0;
    /** Solo en el cliente: cuánto está hundido el botón. */
    public float hundido, hundidoAntes;

    public BotonPanicoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public boolean pulsado() {
        return pulsado;
    }

    @Override
    public int senal() {
        return pulsado ? 15 : 0;
    }

    @Override
    public void usar(Player p, boolean agachado) {
        if (pulsado)
            calmar();
        else
            panico(p);
    }

    /** Un pulso de redstone (de un radar, por ejemplo) también lo aprieta. */
    void mirarRedstone() {
        // mientras está pulsado, la señal que llega puede ser la suya
        boolean ahora = !pulsado && level.hasNeighborSignal(worldPosition);
        if (ahora && !conRedstone)
            panico(null);
        conRedstone = ahora || pulsado && conRedstone;
    }

    private void panico(Player quien) {
        if (!(level instanceof ServerLevel server))
            return;
        pulsado = true;
        resto = DURA;
        cerradas.clear();
        portones.clear();
        puentes.clear();
        cerrarTodo(server);
        BloqueConBE.activa(level, worldPosition, true);
        level.playSound(null, worldPosition, DefensaRegistro.SON_BOTON.get(), SoundSource.BLOCKS, 1.2f, 1f);
        level.playSound(null, worldPosition, DefensaRegistro.SON_ALARMA.get(), SoundSource.BLOCKS, 4f, 1f);
        String n = quien == null ? "La alarma ha saltado sola" : quien.getDisplayName().getString() + " ha pulsado el botón del pánico";
        for (ServerPlayer p : server.players())
            if (p.blockPosition().closerThan(worldPosition, RADIO + 16)) {
                p.connection.send(new ClientboundSetTitlesAnimationPacket(4, 40, 14));
                p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(n).withStyle(ChatFormatting.WHITE)));
                p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("¡ALARMA!").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)));
            }
        if (quien instanceof ServerPlayer sp) {
            int n2 = cerradas.size() + portones.size() + puentes.size();
            sp.displayClientMessage(Component.literal(n2 == 0 ? "No había nada abierto" : n2 == 1 ? "1 entrada cerrada" : n2 + " entradas cerradas").withStyle(ChatFormatting.YELLOW), true);
            DefensaLogros.dar(sp, "panico");
        }
        setChanged();
        sendData();
    }

    private void calmar() {
        if (!(level instanceof ServerLevel server))
            return;
        pulsado = false;
        resto = 0;
        level.playSound(null, worldPosition, DefensaRegistro.SON_BOTON.get(), SoundSource.BLOCKS, 1f, 0.7f);
        for (BlockPos p : cerradas) {
            BlockState st = level.getBlockState(p);
            if (st.getBlock() instanceof DoorBlock d && !st.getValue(DoorBlock.OPEN))
                d.setOpen(null, level, st, p, true);
            else if (st.getBlock() instanceof TrapDoorBlock && !st.getValue(TrapDoorBlock.OPEN))
                level.setBlock(p, st.setValue(TrapDoorBlock.OPEN, true), Block.UPDATE_ALL);
            else if (st.getBlock() instanceof FenceGateBlock && !st.getValue(FenceGateBlock.OPEN))
                level.setBlock(p, st.setValue(FenceGateBlock.OPEN, true), Block.UPDATE_ALL);
        }
        for (BlockPos p : portones)
            if (level.getBlockEntity(p) instanceof PortonBlockEntity b)
                b.abrir(true);
        for (BlockPos p : puentes)
            if (level.getBlockEntity(p) instanceof PuenteBlockEntity b)
                b.alzar(false);
        cerradas.clear();
        portones.clear();
        puentes.clear();
        alarmas(server, 0);
        BloqueConBE.activa(level, worldPosition, false);
        // si la señal sigue puesta no vuelve a saltar hasta que se quite y vuelva
        conRedstone = level.hasNeighborSignal(worldPosition);
        setChanged();
        sendData();
    }

    private void trozos(ServerLevel server, Consumer<LevelChunk> haz) {
        int x0 = SectionPos.blockToSectionCoord(worldPosition.getX() - RADIO), x1 = SectionPos.blockToSectionCoord(worldPosition.getX() + RADIO);
        int z0 = SectionPos.blockToSectionCoord(worldPosition.getZ() - RADIO), z1 = SectionPos.blockToSectionCoord(worldPosition.getZ() + RADIO);
        for (int x = x0; x <= x1; x++)
            for (int z = z0; z <= z1; z++) {
                LevelChunk c = server.getChunkSource().getChunkNow(x, z);
                if (c != null)
                    haz.accept(c);
            }
    }

    private boolean cerca(BlockPos p) {
        return Math.abs(p.getX() - worldPosition.getX()) <= RADIO && Math.abs(p.getZ() - worldPosition.getZ()) <= RADIO && Math.abs(p.getY() - worldPosition.getY()) <= ALTO;
    }

    private static boolean abierta(BlockState st) {
        return st.getBlock() instanceof DoorBlock && st.getValue(DoorBlock.OPEN) && st.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER
                || st.getBlock() instanceof TrapDoorBlock && st.getValue(TrapDoorBlock.OPEN) || st.getBlock() instanceof FenceGateBlock && st.getValue(FenceGateBlock.OPEN);
    }

    private void cerrarTodo(ServerLevel server) {
        List<BlockPos> puertas = new ArrayList<>();
        trozos(server, c -> {
            for (int i = 0; i < c.getSectionsCount(); i++) {
                LevelChunkSection s = c.getSection(i);
                int y0 = SectionPos.sectionToBlockCoord(c.getSectionYFromSectionIndex(i));
                // casi ningún trozo tiene puertas: con mirar qué bloques lleva se descarta
                if (y0 > worldPosition.getY() + ALTO || y0 + 15 < worldPosition.getY() - ALTO || s.hasOnlyAir() || !s.maybeHas(BotonPanicoBlockEntity::abierta))
                    continue;
                for (int x = 0; x < 16; x++)
                    for (int y = 0; y < 16; y++)
                        for (int z = 0; z < 16; z++)
                            if (abierta(s.getBlockState(x, y, z)))
                                puertas.add(new BlockPos(c.getPos().getMinBlockX() + x, y0 + y, c.getPos().getMinBlockZ() + z));
            }
            for (BlockEntity be : c.getBlockEntities().values()) {
                if (!cerca(be.getBlockPos()))
                    continue;
                if (be instanceof PortonBlockEntity p && p.abierto())
                    portones.add(p.getBlockPos());
                else if (be instanceof PuenteBlockEntity p && p.bajado())
                    puentes.add(p.getBlockPos());
            }
        });
        for (BlockPos p : puertas) {
            if (!cerca(p))
                continue;
            BlockState st = level.getBlockState(p);
            if (st.getBlock() instanceof DoorBlock d)
                d.setOpen(null, level, st, p, false);
            else if (st.getBlock() instanceof TrapDoorBlock)
                level.setBlock(p, st.setValue(TrapDoorBlock.OPEN, false), Block.UPDATE_ALL);
            else
                level.setBlock(p, st.setValue(FenceGateBlock.OPEN, false), Block.UPDATE_ALL);
            cerradas.add(p);
        }
        portones.removeIf(p -> !(level.getBlockEntity(p) instanceof PortonBlockEntity b && b.abrir(false)));
        puentes.removeIf(p -> !(level.getBlockEntity(p) instanceof PuenteBlockEntity b && b.alzar(true)));
    }

    private void alarmas(ServerLevel server, int ticks) {
        List<BlockEntity> l = new ArrayList<>();
        trozos(server, c -> l.addAll(c.getBlockEntities().values()));
        for (BlockEntity be : l)
            if (cerca(be.getBlockPos())) {
                if (be instanceof SirenaBlockEntity s)
                    s.alarma(ticks);
                else if (be instanceof FocoBlockEntity f)
                    f.alarma(ticks);
            }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            hundidoAntes = hundido;
            hundido += ((pulsado ? 1 : 0) - hundido) * 0.6f;
            return;
        }
        if (!pulsado || resto <= 0 || !(level instanceof ServerLevel server))
            return;
        if (resto % 20 == 0)
            alarmas(server, resto > 20 ? 30 : 0);
        // el propio botón también avisa, al principio
        if (DURA - resto > 0 && DURA - resto < 200 && (DURA - resto) % 50 == 0)
            level.playSound(null, worldPosition, DefensaRegistro.SON_ALARMA.get(), SoundSource.BLOCKS, 3f, 1f);
        resto--;
        setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Botón del pánico").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(pulsado ? "    ¡Alarma! Púlsalo para volver a abrir" : "    Todo en calma").withStyle(pulsado ? ChatFormatting.RED : ChatFormatting.GREEN));
        return true;
    }

    private static long[] posiciones(List<BlockPos> l) {
        return l.stream().mapToLong(BlockPos::asLong).toArray();
    }

    private static void leer(List<BlockPos> l, long[] de) {
        l.clear();
        for (long v : de)
            l.add(BlockPos.of(v));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Pulsado", pulsado);
        if (clientPacket)
            return;
        tag.putInt("Resto", resto);
        tag.putBoolean("Redstone", conRedstone);
        tag.putLongArray("Cerradas", posiciones(cerradas));
        tag.putLongArray("Portones", posiciones(portones));
        tag.putLongArray("Puentes", posiciones(puentes));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        pulsado = tag.getBoolean("Pulsado");
        if (clientPacket)
            return;
        resto = tag.getInt("Resto");
        conRedstone = tag.getBoolean("Redstone");
        leer(cerradas, tag.getLongArray("Cerradas"));
        leer(portones, tag.getLongArray("Portones"));
        leer(puentes, tag.getLongArray("Puentes"));
    }
}
