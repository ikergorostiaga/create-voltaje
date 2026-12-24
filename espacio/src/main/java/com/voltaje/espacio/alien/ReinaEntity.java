package com.voltaje.espacio.alien;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * La reina de los selenitas, el jefe de la Luna. Da zarpazos con las cuatro guadañas, escupe ráfagas de ácido, pone larvas y salta
 * para caer encima. Con la mitad de la vida se enfurece: va más deprisa y las ráfagas son una lluvia.
 */
public class ReinaEntity extends Monster implements Bicho {

    private static final byte ZARPAZO = 60, RUGE = 61, PONE = 62;
    /** Lo que duran las animaciones, en ticks. */
    private static final int DURA_ZARPAZO = 14, DURA_RUGIDO = 40;

    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_espacio.reina_selenita"), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_10);
    private int zarpazo = 0, ruge = 0, pone = 0;
    /** Ticks hasta el siguiente ataque especial, lo que le queda a la ráfaga, y lo que lleva en el aire tras saltar (o -1). */
    private int espera = 60, rafaga = 0, salto = -1;
    private boolean furiosa = false;

    public ReinaEntity(EntityType<? extends ReinaEntity> type, Level level) {
        super(type, level);
        xpReward = 300;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 320).add(Attributes.ARMOR, 12).add(Attributes.ARMOR_TOUGHNESS, 4).add(Attributes.ATTACK_DAMAGE, 14)
                .add(Attributes.ATTACK_KNOCKBACK, 1.4).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.STEP_HEIGHT, 1.6).add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, true));
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.7));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Bicho.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    // ------------------------------------------------------------------ los ataques

    @Override
    public void aiStep() {
        super.aiStep();
        zarpazo = Math.max(0, zarpazo - 1);
        ruge = Math.max(0, ruge - 1);
        pone = Math.max(0, pone - 1);
        if (!(level() instanceof ServerLevel server) || isNoAi())
            return;
        if (!furiosa && getHealth() < getMaxHealth() / 2) {
            furiosa = true;
            getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.33);
            barra.setColor(BossEvent.BossBarColor.RED);
            rugir();
        }
        LivingEntity t = getTarget();
        if (salto >= 0)
            enElAire(server);
        if (rafaga > 0 && t != null) {
            if (--rafaga % (furiosa ? 3 : 5) == 0)
                SelenitaEntity.escupir(this, t, 1.25f, furiosa ? 11 : 6);
            return;
        }
        if (t == null || !t.isAlive() || salto >= 0 || --espera > 0)
            return;
        espera = (furiosa ? 50 : 85) + random.nextInt(40);
        double d = distanceTo(t);
        int suerte = random.nextInt(10);
        long crias = server.getEntitiesOfClass(LarvaEntity.class, getBoundingBox().inflate(30)).size();
        if (suerte < 3 && crias < 8)
            parir(server, furiosa ? 4 : 3);
        else if (d > 6 && suerte < 7)
            saltar(t);
        else {
            rafaga = furiosa ? 36 : 25;
            playSound(EspacioRegistro.SON_REINA.get(), 2, 1.3f);
        }
    }

    public void rugir() {
        ruge = DURA_RUGIDO;
        level().broadcastEntityEvent(this, RUGE);
        playSound(EspacioRegistro.SON_REINA.get(), 4, 0.8f);
    }

    private void parir(ServerLevel server, int cuantas) {
        server.broadcastEntityEvent(this, PONE);
        playSound(SoundEvents.SLIME_BLOCK_BREAK, 2, 0.6f);
        Vec3 atras = Vec3.directionFromRotation(0, yBodyRot).scale(-2.4);
        for (int i = 0; i < cuantas; i++) {
            LarvaEntity l = EspacioRegistro.LARVA.get().create(server);
            if (l == null)
                return;
            l.moveTo(getX() + atras.x, getY() + 1, getZ() + atras.z, random.nextFloat() * 360, 0);
            l.setDeltaMovement(atras.x * 0.08 + random.nextGaussian() * 0.12, 0.25, atras.z * 0.08 + random.nextGaussian() * 0.12);
            l.setTarget(getTarget());
            server.addFreshEntity(l);
        }
        server.sendParticles(ParticleTypes.ITEM_SLIME, getX() + atras.x, getY() + 1, getZ() + atras.z, 40, 0.6, 0.5, 0.6, 0.1);
    }

    /** Salta para caer justo donde está. */
    private void saltar(LivingEntity a) {
        Vec3 d = a.position().subtract(position()).multiply(1, 0, 1);
        double g = Math.max(0.01, getAttributeValue(Attributes.GRAVITY)), arriba = Math.min(1.2, 0.5 + d.length() * 0.012), vuelo = 2 * arriba / g;
        // en la Luna el salto dura mucho más, así que se va más despacio; hacia abajo se tira ella (mirar enElAire)
        vuelo = Math.min(vuelo, 38);
        setDeltaMovement(d.x / vuelo * 1.05, arriba, d.z / vuelo * 1.05);
        hasImpulse = true;
        salto = 0;
        playSound(EspacioRegistro.SON_REINA.get(), 2, 1.1f);
    }

    private void enElAire(ServerLevel server) {
        salto++;
        if (salto > 16)
            setDeltaMovement(getDeltaMovement().add(0, -0.09, 0));
        if (salto < 6 || !onGround()) {
            if (salto > 140)
                salto = -1;
            return;
        }
        salto = -1;
        playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.6f, 0.7f);
        BlockState st = server.getBlockState(BlockPos.containing(getX(), getY() - 0.2, getZ()));
        for (int i = 0; i < 70; i++) {
            double a = i * Math.PI / 35, r = 1.5 + i % 3 * 1.4;
            if (st.getRenderShape() != RenderShape.INVISIBLE)
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), getX() + Math.cos(a) * r, getY() + 0.2, getZ() + Math.sin(a) * r, 0, Math.cos(a), 0.7, Math.sin(a), 1);
        }
        for (LivingEntity v : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(4.5, 1, 4.5), v -> !Bicho.es(v) && v.onGround())) {
            Vec3 d = v.position().subtract(position()).multiply(1, 0, 1).normalize();
            v.hurt(damageSources().mobAttack(this), 11);
            v.push(d.x * 0.8, 0.45, d.z * 0.8);
            v.hurtMarked = true;
        }
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        level().broadcastEntityEvent(this, ZARPAZO);
        playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4f, 0.6f);
        boolean ok = super.doHurtTarget(e);
        // las guadañas barren todo lo que tiene delante
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(1.6, 0.5, 1.6), v -> v != e && v != this && !Bicho.es(v) && !(v instanceof Player p && p.isCreative())))
            v.hurt(damageSources().mobAttack(this), 7);
        return ok;
    }

    @Override
    public boolean hurt(DamageSource fuente, float n) {
        // ni el ácido de los suyos ni las caídas le hacen nada
        return !Bicho.es(fuente.getEntity()) && super.hurt(fuente, n);
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    public void die(DamageSource fuente) {
        super.die(fuente);
        if (level() instanceof ServerLevel server)
            for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(48)))
                Logro.dar(p, "reina");
    }

    // ------------------------------------------------------------------ para dibujarla

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case ZARPAZO -> zarpazo = DURA_ZARPAZO;
            case RUGE -> ruge = DURA_RUGIDO;
            case PONE -> pone = 16;
            default -> super.handleEntityEvent(id);
        }
    }

    public float zarpazo(float pt) {
        return Mth.clamp((zarpazo - pt) / DURA_ZARPAZO, 0, 1);
    }

    public float ruge(float pt) {
        return Mth.clamp((ruge - pt) / DURA_RUGIDO, 0, 1);
    }

    public float pone(float pt) {
        return Mth.clamp((pone - pt) / 16f, 0, 1);
    }

    // ------------------------------------------------------------------ la barra y lo demás

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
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
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    public boolean canChangeDimensions(Level de, Level a) {
        return false;
    }

    @Override
    protected boolean canRide(Entity e) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Furiosa", furiosa);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        furiosa = tag.getBoolean("Furiosa");
        if (furiosa)
            barra.setColor(BossEvent.BossBarColor.RED);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return EspacioRegistro.SON_SELENITA.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return EspacioRegistro.SON_SELENITA_DANO.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return EspacioRegistro.SON_REINA.get();
    }

    @Override
    protected float getSoundVolume() {
        return 2;
    }

    @Override
    public float getVoicePitch() {
        return 0.55f + random.nextFloat() * 0.1f;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState st) {
        playSound(SoundEvents.RAVAGER_STEP, 0.5f, 1.2f);
    }
}
