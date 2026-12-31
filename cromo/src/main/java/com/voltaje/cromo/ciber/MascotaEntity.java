package com.voltaje.cromo.ciber;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Un virus que se ha pasado a tu bando y ha salido de la red contigo: flota a tu lado, alumbra y dispara a lo que te ataque. */
public class MascotaEntity extends TamableAnimal {

    private int espera = 0;

    public MascotaEntity(EntityType<? extends MascotaEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder atributos() {
        return createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void registerGoals() {
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
    }

    @Override
    public void travel(Vec3 v) {
        if (isControlledByLocalInstance()) {
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.85));
        }
        calculateEntityAnimation(false);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity d = getOwner();
        if (tickCount % 60 == 0 && getHealth() < getMaxHealth())
            heal(1);
        if (d == null || isOrderedToSit()) {
            setTarget(null);
            setDeltaMovement(getDeltaMovement().add(0, Math.sin(tickCount * 0.1) * 0.003, 0));
            return;
        }
        if (d.level() != level())
            return;
        if (distanceToSqr(d) > 20 * 20) {
            moveTo(d.getX(), d.getY() + 2, d.getZ(), getYRot(), 0);
            setTarget(null);
        }
        LivingEntity t = getTarget();
        if (t != null && (!t.isAlive() || t == d || t instanceof MascotaEntity || t.distanceToSqr(d) > 24 * 24)) {
            setTarget(null);
            t = null;
        }
        // al hombro derecho de su dueño, un poco por detrás
        Vec3 ir = d.position().add(new Vec3(-1.1, d.getBbHeight() + 0.1 + Math.sin(tickCount * 0.09) * 0.12, -0.7).yRot(-d.yBodyRot * Mth.DEG_TO_RAD)).subtract(position());
        double l = ir.length();
        if (l > 0.15)
            setDeltaMovement(getDeltaMovement().add(ir.scale(Math.min(0.09, l * 0.045) / l)));
        noPhysics = l > 6;
        Vec3 mira = t != null ? t.getEyePosition().subtract(getEyePosition()) : d.getLookAngle();
        setYRot(Mth.approachDegrees(getYRot(), (float) (Mth.atan2(mira.z, mira.x) * Mth.RAD_TO_DEG) - 90, 20));
        setXRot((float) -(Mth.atan2(mira.y, mira.horizontalDistance()) * Mth.RAD_TO_DEG));
        yHeadRot = yBodyRot = getYRot();
        if (t != null && --espera <= 0 && hasLineOfSight(t)) {
            espera = 22;
            PulsoEntity.disparar(this, t, (float) getAttributeValue(Attributes.ATTACK_DAMAGE), 0.01);
        }
    }

    @Override
    public InteractionResult mobInteract(Player p, InteractionHand mano) {
        if (!isOwnedBy(p) || mano != InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;
        if (level() instanceof ServerLevel server) {
            if (p.isShiftKeyDown()) {
                ItemStack s = CiberItems.MASCOTA.asStack();
                if (hasCustomName())
                    s.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, getCustomName());
                p.getInventory().placeItemBackInInventory(s);
                server.sendParticles(ProgramaMalo.polvo(0x38F0FF, 1), getX(), getY() + 0.3, getZ(), 16, 0.2, 0.2, 0.2, 0.1);
                discard();
            } else {
                setOrderedToSit(!isOrderedToSit());
                p.displayClientMessage(Component.literal(isOrderedToSit() ? "Se queda aquí" : "Te sigue").withStyle(ChatFormatting.AQUA), true);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource s, float dano) {
        return !(s.getEntity() instanceof Player p && isOwnedBy(p) && !p.isShiftKeyDown()) && super.hurt(s, dano);
    }

    /** Si lo rompen, deja caer su disco: se puede volver a sacar. */
    @Override
    protected void dropAllDeathLoot(ServerLevel level, DamageSource s) {
        spawnAtLocation(CiberItems.MASCOTA.asStack());
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource s) {
        return CromoRegistro.SON_VIRUS_GOLPE.get();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return CromoRegistro.SON_VIRUS_MUERE.get();
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    public boolean isFood(ItemStack s) {
        return false;
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otro) {
        return null;
    }
}
