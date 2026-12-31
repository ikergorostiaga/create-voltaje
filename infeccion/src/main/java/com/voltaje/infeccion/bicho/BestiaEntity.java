package com.voltaje.infeccion.bicho;

import com.voltaje.infeccion.InfeccionRegistro;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Un animal infectado, del tamaño del que era: la cara se le abre en cuatro y salta encima. */
public class BestiaEntity extends MutadoEntity {

    private static final EntityDataAccessor<Integer> MUERDE = SynchedEntityData.defineId(BestiaEntity.class, EntityDataSerializers.INT);

    public BestiaEntity(EntityType<? extends BestiaEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 30).add(Attributes.ATTACK_DAMAGE, 6).add(Attributes.MOVEMENT_SPEED, 0.29).add(Attributes.FOLLOW_RANGE, 28).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(MUERDE, 0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.45f));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.35, true));
    }

    /** Se queda con el tamaño del animal que era: 0,6 un lobo y 1,3 un caballo. */
    void deQue(LivingEntity v) {
        float talla = Mth.clamp((v.getBbWidth() + v.getBbHeight()) / 2.3f, 0.5f, 1.5f);
        getAttribute(Attributes.SCALE).setBaseValue(talla);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(16 + 16 * talla);
        setHealth(getMaxHealth());
        // el pelo que le queda: marrón, rosa, blanco o gris
        EntityType<?> t = v.getType();
        ponerVariante(t == EntityType.PIG || t == EntityType.HOGLIN ? 1 : t == EntityType.SHEEP || t == EntityType.GOAT || t == EntityType.CHICKEN || t == EntityType.POLAR_BEAR ? 2 : t == EntityType.WOLF || t == EntityType.CAT || t == EntityType.DONKEY || t == EntityType.RABBIT ? 3 : 0);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        entityData.set(MUERDE, 10);
        playSound(net.minecraft.sounds.SoundEvents.RAVAGER_ATTACK, 0.8f, 1.5f);
        return super.doHurtTarget(e);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (muerde() > 0)
            entityData.set(MUERDE, muerde() - 1);
    }

    public int muerde() {
        return entityData.get(MUERDE);
    }

    /** Si tiene a alguien cerca: enseña los dientes. */
    public boolean furiosa() {
        return isAggressive() || muerde() > 0;
    }

    @Override
    protected int variantes() {
        return 4;
    }

    @Override
    protected float contagia() {
        return 8;
    }

    @Override
    protected EntityType<? extends Entity> sano() {
        return switch (variante()) {
            case 1 -> EntityType.PIG;
            case 2 -> EntityType.SHEEP;
            case 3 -> EntityType.WOLF;
            default -> EntityType.COW;
        };
    }

    @Override
    public Cepa cepa() {
        return Cepa.BESTIA;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return InfeccionRegistro.SON_BESTIA.get();
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
    }
}
