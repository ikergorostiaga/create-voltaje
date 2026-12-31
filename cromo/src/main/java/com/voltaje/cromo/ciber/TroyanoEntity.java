package com.voltaje.cromo.ciber;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Parece un nodo de datos, y lo es hasta que lo tocas: entonces le salen las patas. */
public class TroyanoEntity extends ProgramaMalo {

    private static final EntityDataAccessor<Integer> DESPIERTO = SynchedEntityData.defineId(TroyanoEntity.class, EntityDataSerializers.INT);

    public TroyanoEntity(EntityType<? extends TroyanoEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(DESPIERTO, 0);
    }

    /** Los ticks que lleva despierto (0: todavía finge), hasta 20. */
    public int despierto() {
        return entityData.get(DESPIERTO);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1, true));
    }

    @Override
    protected double[] vidas() {
        return new double[] { 36, 50, 66, 85 };
    }

    @Override
    protected double[] danos() {
        return new double[] { 6, 7.5, 9.5, 12 };
    }

    @Override
    public int color() {
        return despierto() > 0 ? 0xFF3A2A : 0xFFC03A;
    }

    public void despertar(LivingEntity quien) {
        if (despierto() > 0 || level().isClientSide)
            return;
        entityData.set(DESPIERTO, 1);
        setTarget(quien);
        level().playSound(null, blockPosition(), CromoRegistro.SON_TROYANO.get(), SoundSource.HOSTILE, 1.2f, 1);
        if (quien instanceof Player p)
            p.displayClientMessage(Component.literal("¡Es un troyano!").withStyle(ChatFormatting.RED), true);
    }

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mano) {
        if (despierto() > 0)
            return InteractionResult.PASS;
        if (!level().isClientSide)
            despertar(p);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource s, float dano) {
        boolean b = super.hurt(s, dano);
        if (b && s.getEntity() instanceof LivingEntity e)
            despertar(e);
        return b;
    }

    /** Mientras finge, ni se mueve ni busca a nadie. */
    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || despierto() < 14;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide) {
            int d = despierto();
            if (d > 0 && d < 20)
                entityData.set(DESPIERTO, d + 1);
            if (d == 0) {
                setTarget(null);
                setYRot(0);
                yBodyRot = yHeadRot = 0;
            }
        }
    }

    @Override
    public boolean isPushable() {
        return despierto() > 0;
    }

    @Override
    public void knockback(double f, double x, double z) {
        if (despierto() > 0)
            super.knockback(f * 0.4, x, z);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Despierto", despierto());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        entityData.set(DESPIERTO, t.getInt("Despierto"));
    }
}
