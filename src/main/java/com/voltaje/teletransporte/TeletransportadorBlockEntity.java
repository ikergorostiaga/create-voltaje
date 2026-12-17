package com.voltaje.teletransporte;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Teletransportador: te lleva a otro teletransportador del mismo canal (incluso en otra dimensión). */
public class TeletransportadorBlockEntity extends MaquinaGranja {

    private int canal = 0;
    private int timer = 0;

    public TeletransportadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 1_000_000, 0, 0);
    }

    public int canal() {
        return canal;
    }

    private GlobalPos aqui() {
        return GlobalPos.of(level.dimension(), worldPosition);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = energy.getEnergyStored() >= VoltajeConfig.get(VoltajeConfig.TELE_FE_BASE);
        // Se apunta de vez en cuando (por si el mundo se guardó sin él)
        if (timer++ % 200 == 0)
            RedTeletransporte.get(level.getServer()).poner(canal, aqui());
    }

    public void siguienteCanal(ServerPlayer player) {
        canal = (canal + 1) % 16;
        RedTeletransporte.get(player.getServer()).poner(canal, aqui());
        setChanged();
        sendData();
        player.displayClientMessage(Component.literal("Teletransportador: canal " + canal).withStyle(ChatFormatting.AQUA), true);
    }

    public void quitar() {
        if (level instanceof ServerLevel sl)
            RedTeletransporte.get(sl.getServer()).quitar(aqui());
    }

    /** Lleva al jugador al siguiente teletransportador de su canal. */
    public void viajar(ServerPlayer player) {
        ServerLevel origen = (ServerLevel) level;
        RedTeletransporte red = RedTeletransporte.get(origen.getServer());
        red.poner(canal, aqui());
        List<GlobalPos> lista = red.canal(canal);
        int yo = lista.indexOf(aqui());
        for (int k = 1; k < lista.size(); k++) {
            GlobalPos destino = lista.get((yo + k) % lista.size());
            ServerLevel nivel = origen.getServer().getLevel(destino.dimension());
            if (nivel == null)
                continue;
            if (!(nivel.getBlockEntity(destino.pos()) instanceof TeletransportadorBlockEntity otro) || otro.canal != canal) {
                red.quitar(destino);
                continue;
            }
            int coste;
            if (nivel != origen)
                coste = VoltajeConfig.get(VoltajeConfig.TELE_FE_OTRA_DIMENSION);
            else
                coste = VoltajeConfig.get(VoltajeConfig.TELE_FE_BASE)
                        + (int) Math.min(Integer.MAX_VALUE / 2, Math.sqrt(destino.pos().distSqr(worldPosition)) * VoltajeConfig.get(VoltajeConfig.TELE_FE_POR_BLOQUE));
            if (!player.isCreative() && !gastar(coste)) {
                player.displayClientMessage(Component.literal("Falta energía: el viaje cuesta " + coste + " FE (tiene "
                        + energy.getEnergyStored() + ")").withStyle(ChatFormatting.RED), true);
                return;
            }
            origen.sendParticles(ParticleTypes.PORTAL, player.getX(), player.getY() + 1, player.getZ(), 40, 0.4, 0.8, 0.4, 0.3);
            origen.playSound(null, worldPosition, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.8f, 1f);
            BlockPos d = destino.pos();
            player.teleportTo(nivel, d.getX() + 0.5, d.getY() + 1, d.getZ() + 0.5, player.getYRot(), player.getXRot());
            nivel.sendParticles(ParticleTypes.PORTAL, d.getX() + 0.5, d.getY() + 1.5, d.getZ() + 0.5, 40, 0.4, 0.8, 0.4, 0.3);
            nivel.playSound(null, d, SoundEvents.ENDERMAN_TELEPORT, SoundSource.BLOCKS, 0.8f, 1.1f);
            return;
        }
        player.displayClientMessage(Component.literal("No hay otro teletransportador en el canal " + canal)
                .withStyle(ChatFormatting.RED), true);
    }

    @Override
    protected String nombre() {
        return "Teletransportador";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Canal: " + canal).withStyle(ChatFormatting.AQUA));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Canal", canal);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        canal = tag.getInt("Canal");
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return false;
    }
}
