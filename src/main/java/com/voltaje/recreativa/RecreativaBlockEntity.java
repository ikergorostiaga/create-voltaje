package com.voltaje.recreativa;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.Logros;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * La máquina recreativa: sabe quién está jugando y guarda los cinco mejores de cada juego. Los juegos van en el ordenador del que
 * juega, que manda lo que se ve en la pantalla para que lo vean también los demás.
 */
public class RecreativaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, BloqueConBE.Usable {

    /** Cuántos juegos trae, y cuántos récords se guardan de cada uno. */
    public static final int JUEGOS = 5, RECORDS = 5;
    public static final int MAX_PUNTOS = 99_999_999;
    private static final double LEJOS = 8;

    public record Marca(String nombre, int puntos) {
    }

    private final MotorEnergyStorage energy = new MotorEnergyStorage(20_000, 500);
    private final List<List<Marca>> records = new ArrayList<>();
    @Nullable
    private UUID quien;
    private String jugador = "";
    private int fiesta = 0;

    /** Solo en el cliente: lo último que ha mandado el que juega y hace cuántos ticks, para dibujarlo en el mueble. */
    @Nullable
    public byte[] foto;
    public int edadFoto = 1000, reloj = 0;

    public RecreativaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        for (int i = 0; i < JUEGOS; i++)
            records.add(new ArrayList<>());
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public boolean encendida() {
        return getBlockState().getValue(BloqueConBE.ACTIVA);
    }

    /** El nombre del que juega, o vacío. */
    public String jugador() {
        return jugador;
    }

    public List<Marca> records(int juego) {
        return records.get(juego);
    }

    public boolean celebrando() {
        return fiesta > 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            reloj++;
            edadFoto++;
            return;
        }
        int gasto = VoltajeConfig.get(VoltajeConfig.RECREATIVA_FE);
        boolean on = energy.getEnergyStored() >= gasto;
        if (on)
            energy.consume(gasto);
        BloqueConBE.activa(level, worldPosition, on);
        if (quien != null && !(on && level.getPlayerByUUID(quien) instanceof ServerPlayer p && cerca(p)))
            soltar();
        if (fiesta > 0 && --fiesta == 0)
            avisarRedstone();
        if (level.getGameTime() % 20 == 0)
            setChanged();
    }

    private boolean cerca(Player p) {
        return p.isAlive() && p.level() == level && p.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5) < LEJOS * LEJOS;
    }

    /** Clic derecho: ponerse a jugar, si no hay nadie. */
    @Override
    public void usar(Player p, boolean agachado) {
        if (!(p instanceof ServerPlayer sp))
            return;
        if (!encendida()) {
            p.displayClientMessage(Component.literal("Está apagada: necesita energía").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (quien != null && !quien.equals(p.getUUID())) {
            p.displayClientMessage(Component.literal("Está jugando " + jugador + ": mira la pantalla, o espera tu turno").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        quien = p.getUUID();
        jugador = p.getGameProfile().getName();
        sendData();
        level.playSound(null, worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.5f, 1.6f);
        PacketDistributor.sendToPlayer(sp, new PartidaPayload(worldPosition, PartidaPayload.ABRIR, 0, 0, PartidaPayload.NADA));
        Logros.dar(sp, "recreativa");
    }

    public boolean juega(Player p) {
        return quien != null && quien.equals(p.getUUID());
    }

    void soltar() {
        quien = null;
        jugador = "";
        sendData();
        setChanged();
    }

    /** Se acabó una partida. Si entra entre los mejores, se apunta; si es la mejor de todas, lo celebra. */
    void acabar(ServerPlayer p, int juego, int puntos) {
        if (juego < 0 || juego >= JUEGOS || puntos <= 0)
            return;
        puntos = Math.min(puntos, MAX_PUNTOS);
        List<Marca> l = records.get(juego);
        int i = 0;
        while (i < l.size() && l.get(i).puntos >= puntos)
            i++;
        if (i >= RECORDS)
            return;
        l.add(i, new Marca(p.getGameProfile().getName(), puntos));
        while (l.size() > RECORDS)
            l.remove(l.size() - 1);
        setChanged();
        sendData();
        if (i > 0 || !(level instanceof ServerLevel server))
            return;
        // a partir del segundo, batir el récord ya tiene mérito
        if (l.size() > 1)
            Logros.dar(p, "recreativa_record");
        fiesta = 40;
        avisarRedstone();
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 2.1, z = worldPosition.getZ() + 0.5;
        server.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, 60, 0.3, 0.2, 0.3, 0.35);
        server.sendParticles(ParticleTypes.FIREWORK, x, y, z, 40, 0.2, 0.1, 0.2, 0.18);
        server.playSound(null, worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.8f, 1.2f);
        server.playSound(null, worldPosition, SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.BLOCKS, 0.8f, 1);
    }

    /** Lo que se ve en la pantalla, para los que miran. */
    void repartir(ServerPlayer de, PartidaPayload foto) {
        for (ServerPlayer p : ((ServerLevel) level).players())
            if (p != de && p.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5) < 24 * 24)
                PacketDistributor.sendToPlayer(p, foto);
    }

    private void avisarRedstone() {
        for (BlockPos p : new BlockPos[] { worldPosition, worldPosition.above() })
            level.updateNeighborsAt(p, getBlockState().getBlock());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Máquina recreativa").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(!encendida() ? "    Apagada: le falta energía" : jugador.isEmpty() ? "    Libre: clic derecho para jugar" : "    Está jugando " + jugador)
                .withStyle(!encendida() ? ChatFormatting.RED : jugador.isEmpty() ? ChatFormatting.GREEN : ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Gasta " + VoltajeConfig.get(VoltajeConfig.RECREATIVA_FE) + " FE/t").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        ListTag juegos = new ListTag();
        for (List<Marca> l : records) {
            ListTag t = new ListTag();
            for (Marca r : l) {
                CompoundTag c = new CompoundTag();
                c.putString("Nombre", r.nombre);
                c.putInt("Puntos", r.puntos);
                t.add(c);
            }
            juegos.add(t);
        }
        tag.put("Records", juegos);
        if (clientPacket)
            tag.putString("Jugador", jugador);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        ListTag juegos = tag.getList("Records", Tag.TAG_LIST);
        for (int i = 0; i < JUEGOS; i++) {
            List<Marca> l = records.get(i);
            l.clear();
            ListTag t = i < juegos.size() ? juegos.getList(i) : new ListTag();
            for (int k = 0; k < t.size() && k < RECORDS; k++)
                l.add(new Marca(t.getCompound(k).getString("Nombre"), t.getCompound(k).getInt("Puntos")));
        }
        if (clientPacket)
            jugador = tag.getString("Jugador");
    }
}
