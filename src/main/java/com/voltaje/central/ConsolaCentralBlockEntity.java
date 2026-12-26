package com.voltaje.central;

import org.jetbrains.annotations.Nullable;

import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.network.PacketDistributor;

public class ConsolaCentralBlockEntity extends BlockEntity {

    /** Lo que dice la pantalla: sin Argos cerca; dormido; en marcha; destruido. */
    public static final int NADIE = 0, ESPERA = 1, EN_MARCHA = 2, VENCIDO = 3;
    private static final int ALCANCE = 48;

    private boolean vencido = false;

    public ConsolaCentralBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Nullable
    private ArgosEntity argos(ServerLevel s) {
        var l = s.getEntitiesOfClass(ArgosEntity.class, new AABB(worldPosition).inflate(ALCANCE, 24, ALCANCE), ArgosEntity::isAlive);
        return l.isEmpty() ? null : l.getFirst();
    }

    private int estado(ServerLevel s) {
        ArgosEntity a = argos(s);
        return a != null ? a.getEstado() == ArgosEntity.DORMIDO ? ESPERA : EN_MARCHA : vencido ? VENCIDO : NADIE;
    }

    void abrir(ServerPlayer p) {
        PacketDistributor.sendToPlayer(p, new ConsolaPayload.Abrir(worldPosition, estado(p.serverLevel())));
        p.serverLevel().playSound(null, worldPosition, VoltajeSonidos.SUPERORDENADOR.get(), SoundSource.BLOCKS, 0.5f, 1.2f);
    }

    /** El botón rojo: enciende el reactor, y con él a su guardián. */
    public boolean encender(ServerLevel s) {
        ArgosEntity a = argos(s);
        if (a == null || !a.despertar(worldPosition))
            return false;
        s.playSound(null, worldPosition, VoltajeSonidos.ALARMA.get(), SoundSource.BLOCKS, 3f, 0.9f);
        luces(s, true);
        for (ServerPlayer p : s.players())
            if (p.distanceToSqr(worldPosition.getCenter()) < ALCANCE * ALCANCE)
                p.displayClientMessage(Component.literal("REACTOR 3 EN MARCHA. ARGOS EN MARCHA.").withStyle(ChatFormatting.DARK_RED), true);
        return true;
    }

    /** Al caer Argos se apagan las alarmas. */
    void vencido() {
        vencido = true;
        setChanged();
        if (level instanceof ServerLevel s)
            luces(s, false);
    }

    private void luces(ServerLevel s, boolean si) {
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-34, -4, -34), worldPosition.offset(34, 16, 34))) {
            if (!s.isLoaded(p))
                continue;
            BlockState st = s.getBlockState(p);
            if (st.getBlock() instanceof LuzEmergenciaBlock && st.getValue(LuzEmergenciaBlock.ENCENDIDA) != si)
                s.setBlock(p, st.setValue(LuzEmergenciaBlock.ENCENDIDA, si), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Vencido", vencido);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        vencido = tag.getBoolean("Vencido");
    }
}
