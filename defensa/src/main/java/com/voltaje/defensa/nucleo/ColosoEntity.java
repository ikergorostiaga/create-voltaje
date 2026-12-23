package com.voltaje.defensa.nucleo;

import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.campo.PosteEnergiaBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

/** El Coloso de asedio: el jefe de cada quinta oleada. Muy duro, lento, y echa abajo los muros que le estorban. */
public class ColosoEntity extends Monster {

    /** Aviso al cliente para mover los brazos. */
    private static final byte GOLPE = 4;

    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_defensa.coloso_asedio"),
            BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
    private int ticksGolpe = 0, descanso = 0;

    public ColosoEntity(EntityType<? extends ColosoEntity> type, Level level) {
        super(type, level);
        xpReward = 80;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 250)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.ATTACK_DAMAGE, 14)
                .add(Attributes.ATTACK_KNOCKBACK, 1.5)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.MOVEMENT_SPEED, 0.22)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        // solo va a por los jugadores que tenga cerca; si no, al núcleo
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false,
                p -> p.distanceToSqr(this) < 14 * 14));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (ticksGolpe > 0)
            ticksGolpe--;
        if (level().isClientSide)
            return;
        if (descanso > 0)
            descanso--;
        // si persigue a alguien y choca con un muro, lo tira
        if (horizontalCollision && getTarget() != null)
            embestir(getTarget().position());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
    }

    /** Golpea los bloques que tiene delante, en esa dirección (como mucho una vez por segundo). */
    public void embestir(Vec3 hacia) {
        if (descanso > 0 || !(level() instanceof ServerLevel server) || !EventHooks.canEntityGrief(server, this))
            return;
        descanso = 20;
        Vec3 d = hacia.subtract(position()).multiply(1, 0, 1);
        if (d.lengthSqr() < 0.01)
            return;
        AABB zona = getBoundingBox().inflate(0.3, 0, 0.3).move(d.normalize().scale(1.1)).setMinY(getY() + 0.1);
        boolean algo = false, campo = false;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(zona.minX, zona.minY, zona.minZ),
                BlockPos.containing(zona.maxX, zona.maxY, zona.maxZ))) {
            BlockState st = server.getBlockState(p);
            // el campo de fuerza aguanta, pero cada golpe le quita energía
            if (st.is(DefensaBlocks.CAMPO_ENERGIA.get())) {
                if (!campo)
                    PosteEnergiaBlockEntity.golpeado(server, p.immutable(), st);
                campo = algo = true;
                continue;
            }
            if (st.isAir() || st.getCollisionShape(server, p).isEmpty())
                continue;
            if (st.getBlock() instanceof MuroBlindadoBlock) {
                MuroBlindadoBlock.agrietar(server, p.immutable());
                algo = true;
                continue;
            }
            float dureza = st.getDestroySpeed(server, p);
            // ni lo irrompible, ni la obsidiana, ni el propio núcleo; las puertas blindadas aguantan varios golpes
            if (dureza < 0 || dureza >= 40 || st.is(BlockTags.WITHER_IMMUNE) || st.getBlock() instanceof NucleoBlock)
                continue;
            algo = true;
            if (dureza < 10 || random.nextInt(6) == 0)
                server.destroyBlock(p, true, this);
        }
        if (algo) {
            animarGolpe();
            playSound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.2f, 0.6f);
        }
    }

    public void animarGolpe() {
        level().broadcastEntityEvent(this, GOLPE);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        animarGolpe();
        boolean ok = super.doHurtTarget(e);
        if (ok)
            e.setDeltaMovement(e.getDeltaMovement().add(0, 0.35, 0));
        playSound(SoundEvents.IRON_GOLEM_ATTACK, 1f, 0.7f);
        return ok;
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == GOLPE)
            ticksGolpe = 12;
        else
            super.handleEntityEvent(id);
    }

    /** Ticks que quedan del golpe con los brazos (para la animación). */
    public int getTicksGolpe() {
        return ticksGolpe;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.IRON_GOLEM_STEP, 1f, 0.7f);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.65f;
    }
}
