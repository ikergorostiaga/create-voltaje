package com.voltaje.espacio.alien;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CapulloBlockEntity extends SmartBlockEntity {

    /** A cuántos bloques nota a alguien, y lo que tarda en abrirse. */
    public static final int CERCA = 12, TARDA = 90;

    /** Ticks que lleva despertándose, o -1 si duerme. */
    public int despierta = -1;
    /** El latido, para dibujarlo. */
    public float fase = 0, faseAntes = 0;

    public CapulloBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    public void despertar() {
        if (despierta >= 0 || !(level instanceof ServerLevel server))
            return;
        if (server.getDifficulty() == Difficulty.PEACEFUL) {
            for (ServerPlayer p : server.players())
                if (p.distanceToSqr(worldPosition.getCenter()) < 100)
                    p.displayClientMessage(Component.literal("En dificultad pacífica la reina no despierta").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        despierta = 0;
        for (ServerPlayer p : server.players())
            if (p.distanceToSqr(worldPosition.getCenter()) < 40 * 40)
                p.displayClientMessage(Component.literal("Algo se mueve dentro del capullo...").withStyle(ChatFormatting.GREEN), true);
        notifyUpdate();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            faseAntes = fase;
            fase += despierta < 0 ? 0.07f : 0.12f + 0.5f * despierta++ / TARDA;
            if (despierta > 0 && level.random.nextInt(3) == 0)
                level.addParticle(ParticleTypes.ITEM_SLIME, worldPosition.getX() + level.random.nextDouble(), worldPosition.getY() + 0.5 + level.random.nextDouble() * 2, worldPosition.getZ() + level.random.nextDouble(), 0, 0.1, 0);
            return;
        }
        if (despierta < 0) {
            if (level.getGameTime() % 10 == 0 && level.getDifficulty() != Difficulty.PEACEFUL) {
                Player p = level.getNearestPlayer(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, CERCA, false);
                if (p != null)
                    despertar();
            }
            return;
        }
        if (despierta % Math.max(5, 24 - despierta / 4) == 0)
            level.playSound(null, worldPosition, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2, 0.7f + despierta * 0.006f);
        if (++despierta >= TARDA)
            nacer((ServerLevel) level);
    }

    private void nacer(ServerLevel server) {
        BlockPos p = worldPosition;
        server.removeBlock(p, false);
        server.playSound(null, p, SoundEvents.SNIFFER_EGG_HATCH, SoundSource.HOSTILE, 3, 0.4f);
        server.sendParticles(ParticleTypes.ITEM_SLIME, p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 150, 1.2, 1.2, 1.2, 0.2);
        server.sendParticles(ParticleTypes.EXPLOSION, p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 5, 1, 1, 1, 0);
        ReinaEntity r = EspacioRegistro.REINA.get().create(server);
        if (r == null)
            return;
        Player cerca = server.getNearestPlayer(p.getX(), p.getY(), p.getZ(), 40, true);
        float giro = cerca == null ? 0 : (float) (Math.toDegrees(Math.atan2(cerca.getZ() - p.getZ(), cerca.getX() - p.getX())) - 90);
        r.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, giro, 0);
        r.yBodyRot = r.yHeadRot = giro;
        r.setPersistenceRequired();
        server.addFreshEntity(r);
        r.rugir();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Despierta", despierta);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        despierta = tag.contains("Despierta") ? tag.getInt("Despierta") : -1;
    }
}
