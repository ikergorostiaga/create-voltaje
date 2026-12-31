package com.voltaje.planeta.centro;

import java.util.List;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El Escorpión de cristal, el jefe del Centro de la Tierra. Da con las pinzas, hace salir púas del suelo, se entierra para salir debajo de
 * quien lo ataca, y por el aguijón echa un rayo que rebota en los cristales de alrededor. Su coraza para casi todo y devuelve las flechas;
 * después del rayo se queda agotado, y entonces es cuando hay que darle.
 */
public class EscorpionEntity extends Monster {

    public static final int NACE = 0, ANDA = 1, PINZAS = 2, PUAS = 3, RAYO = 4, HUNDE = 5, SALE = 6, AGOTADO = 7;
    /** Los ticks de cada cosa. */
    public static final int NACER = 40, PINZA = 26, CARGA = 28, RAYA = 100, HUNDIR = 24, SALIR = 26, DESCANSO = 90;
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(EscorpionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FURIA = SynchedEntityData.defineId(EscorpionEntity.class, EntityDataSerializers.BOOLEAN);
    /** Hacia dónde apunta el rayo. */
    private static final EntityDataAccessor<Vector3f> APUNTA = SynchedEntityData.defineId(EscorpionEntity.class, EntityDataSerializers.VECTOR3);

    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_planeta.escorpion_cristal"), BossEvent.BossBarColor.PINK, BossEvent.BossBarOverlay.NOTCHED_10);
    private int tiempo = 0, espera = 40, solo = 0;
    private Vec3 linea = Vec3.ZERO, apuntaba = new Vec3(0, 0, 1);

    public EscorpionEntity(EntityType<? extends EscorpionEntity> type, Level level) {
        super(type, level);
        xpReward = 400;
        setPathfindingMalus(PathType.LAVA, 0);
        setPathfindingMalus(PathType.DANGER_FIRE, 0);
        setPathfindingMalus(PathType.DAMAGE_FIRE, 0);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 450).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 14).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 2.1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ESTADO, NACE);
        b.define(FURIA, false);
        b.define(APUNTA, new Vector3f(0, 0, 1));
    }

    public int estado() {
        return entityData.get(ESTADO);
    }

    public boolean furioso() {
        return entityData.get(FURIA);
    }

    public float tiempo(float pt) {
        return tiempo + pt;
    }

    public void pasarA(int e) {
        entityData.set(ESTADO, e);
        tiempo = 0;
        if (e != ANDA && !level().isClientSide)
            getNavigation().stop();
    }

    /** Para las escenas de ayuda: haciendo eso, con el rayo hacia ahí. */
    public void demo(int e, Vec3 hacia) {
        entityData.set(ESTADO, e);
        entityData.set(APUNTA, hacia.normalize().toVector3f());
        tiempo = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (ESTADO.equals(dato) && level().isClientSide)
            tiempo = 0;
    }

    /** Lo hundido que está en el suelo: 0 fuera, 1 dentro del todo. */
    public float hundido(float pt) {
        float t = tiempo + pt;
        return switch (estado()) {
            case NACE -> 1 - Mth.clamp((t - 6) / 20, 0, 1);
            case HUNDE -> Mth.clamp((t - 4) / 16, 0, 1);
            case SALE -> t < 14 ? 1 : 1 - Mth.clamp((t - 14) / 5, 0, 1);
            default -> 0;
        };
    }

    public boolean bajoTierra() {
        return hundido(0) > 0.9f;
    }

    /** La punta del aguijón, de donde sale el rayo. */
    public Vec3 aguijon(float pt) {
        float yaw = Mth.rotLerp(pt, yBodyRotO, yBodyRot);
        return getPosition(pt).add(new Vec3(0, 4.2, 0.7).yRot(-yaw * Mth.DEG_TO_RAD));
    }

    public Vec3 apunta() {
        return new Vec3(entityData.get(APUNTA));
    }

    /** Por dónde pasa el rayo ahora mismo; vacío si no lo está echando. */
    public List<Vec3> rayo(float pt) {
        if (estado() != RAYO || tiempo < CARGA || tiempo > RAYA)
            return List.of();
        return Rayo.camino(level(), this, aguijon(pt), apunta());
    }

    // ------------------------------------------------------------------ lo que hace

    @Override
    public void travel(Vec3 mueve) {
        super.travel(estado() == ANDA ? mueve : Vec3.ZERO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        tiempo++;
        if (level().isClientSide)
            dibujar();
    }

    private void dibujar() {
        int e = estado();
        float h = hundido(0);
        if (h > 0.02f && h < 0.98f || e == SALE && tiempo < 14 || e == NACE && tiempo < 8) {
            BlockState st = level().getBlockState(blockPosition().below());
            if (st.isAir())
                st = PlanetaBlocks.ROCA.getDefaultState();
            for (int i = 0; i < 14; i++) {
                double a = random.nextDouble() * Math.PI * 2, r = 0.6 + random.nextDouble() * 2.2;
                level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), getX() + Math.cos(a) * r, getY() + 0.2, getZ() + Math.sin(a) * r, Math.cos(a) * 0.1, 0.35, Math.sin(a) * 0.1);
            }
        }
        if (e == RAYO) {
            if (tiempo < CARGA) {
                Vec3 p = aguijon(1), d = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(1.8);
                level().addParticle(ParticleTypes.END_ROD, p.x + d.x, p.y + d.y, p.z + d.z, -d.x * 0.09, -d.y * 0.09, -d.z * 0.09);
            }
            List<Vec3> c = rayo(1);
            for (int i = 1; i < c.size(); i++)
                for (int k = 0; k < 2; k++)
                    level().addParticle(ParticleTypes.ELECTRIC_SPARK, c.get(i).x, c.get(i).y, c.get(i).z, random.nextGaussian() * 0.5, random.nextGaussian() * 0.5, random.nextGaussian() * 0.5);
        }
        if (e == AGOTADO && random.nextInt(3) == 0)
            level().addParticle(ParticleTypes.CLOUD, getX() + random.nextGaussian(), getY() + 1.6, getZ() + random.nextGaussian(), 0, 0.05, 0);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
        if (!(level() instanceof ServerLevel l) || !isAlive())
            return;
        Player t = presa(l);
        if (t == null) {
            if (++solo > 1200 && estado() == ANDA)
                setHealth(getMaxHealth());
        } else
            solo = 0;
        if (!furioso() && getHealth() < getMaxHealth() / 2 && estado() != HUNDE && estado() != SALE) {
            entityData.set(FURIA, true);
            barra.setColor(BossEvent.BossBarColor.RED);
            rugir(0.7f);
            pasarA(RAYO);
        }
        switch (estado()) {
            case NACE -> {
                if (tiempo == 8)
                    rugir(0.9f);
                if (tiempo > NACER)
                    pasarA(ANDA);
            }
            case PINZAS -> pinzar(l);
            case PUAS -> clavar(l, t);
            case RAYO -> rayar(l, t);
            case HUNDE -> {
                if (tiempo == 4)
                    playSound(PlanetaRegistro.SON_CRUJIDO.get(), 3, 1.2f);
                if (tiempo >= HUNDIR) {
                    if (t != null)
                        debajo(l, t);
                    pasarA(SALE);
                }
            }
            case SALE -> salir(l);
            case AGOTADO -> {
                if (tiempo > (furioso() ? DESCANSO * 2 / 3 : DESCANSO))
                    acabar();
            }
            default -> {
                if (t != null)
                    andar(t);
                else
                    getNavigation().stop();
            }
        }
    }

    private void rugir(float tono) {
        playSound(PlanetaRegistro.SON_ESCORPION.get(), 5, tono);
    }

    @Nullable
    private Player presa(ServerLevel l) {
        Player mejor = null;
        double cerca = 50 * 50;
        for (ServerPlayer p : l.players()) {
            double d = p.distanceToSqr(this);
            if (d < cerca && p.isAlive() && !p.isCreative() && !p.isSpectator()) {
                cerca = d;
                mejor = p;
            }
        }
        return mejor;
    }

    private void andar(Player t) {
        getLookControl().setLookAt(t, 25, 20);
        double d = distanceTo(t);
        if (d > 4) {
            if (tickCount % 8 == 0)
                getNavigation().moveTo(t, furioso() ? 1.5 : 1.2);
        } else {
            getNavigation().stop();
            mirar(t.position(), 0.25f);
        }
        if (tickCount % 7 == 0 && getDeltaMovement().horizontalDistanceSqr() > 0.002)
            playSound(SoundEvents.DEEPSLATE_BRICKS_STEP, 1.4f, 1.5f);
        if (d < 5 && espera < 30 && random.nextInt(8) == 0) {
            pasarA(PINZAS);
            return;
        }
        if (--espera > 0)
            return;
        int suerte = random.nextInt(10);
        boolean alto = t.getY() > getY() + 5;
        // si está subido a algo, el rayo; si está lejos, casi siempre se entierra o echa el rayo
        pasarA(alto ? suerte < 7 ? RAYO : HUNDE : d < 7 ? suerte < 4 ? PUAS : suerte < 7 ? RAYO : HUNDE : suerte < 3 ? PUAS : suerte < 7 ? RAYO : HUNDE);
        linea = t.position();
        if (estado() == RAYO)
            rugir(1.15f);
        else
            playSound(SoundEvents.SPIDER_AMBIENT, 3, 0.4f);
    }

    private void mirar(Vec3 a, float k) {
        yBodyRot = Mth.rotLerp(k, yBodyRot, (float) (Mth.atan2(-(a.x - getX()), a.z - getZ()) * Mth.RAD_TO_DEG));
        setYRot(yBodyRot);
    }

    private void acabar() {
        pasarA(ANDA);
        espera = (furioso() ? 22 : 48) + random.nextInt(25);
    }

    /** Dos pinzadas seguidas, una con cada pinza. */
    private void pinzar(ServerLevel l) {
        if (tiempo == 9 || tiempo == 17) {
            playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 2, 0.5f);
            Vec3 c = position().add(Vec3.directionFromRotation(0, yBodyRot).scale(3.2)).add(0, 1, 0);
            for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(2.1, 1.6, 2.1), v -> v != this && v.isAlive()))
                if (v.hurt(damageSources().mobAttack(this), 13)) {
                    Vec3 k = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                    v.push(k.x * 0.8, 0.35, k.z * 0.8);
                    v.hurtMarked = true;
                }
        }
        if (tiempo > PINZA)
            acabar();
    }

    /** Clava las pinzas y salen púas en línea hacia donde estaba; enfurecido, en tres líneas. */
    private void clavar(ServerLevel l, @Nullable Player t) {
        if (tiempo < 14 && t != null) {
            linea = t.position();
            mirar(linea, 0.3f);
        }
        if (tiempo == 16) {
            playSound(PlanetaRegistro.SON_CRUJIDO.get(), 3, 1.4f);
            Vec3 d = linea.subtract(position()).multiply(1, 0, 1).normalize();
            int color = CristalFeature.color(blockPosition().getX(), blockPosition().getZ());
            for (int g = furioso() ? -1 : 0; g <= (furioso() ? 1 : 0); g++) {
                Vec3 h = d.yRot(g * 0.42f);
                for (int i = 0; i < 15; i++) {
                    Vec3 q = position().add(h.scale(3.4 + i * 1.25));
                    PuaEntity.sacar(l, this, q.add(random.nextGaussian() * 0.25, 0, random.nextGaussian() * 0.25), color, 0.9f + i * 0.05f + random.nextFloat() * 0.3f, 10, 2 + i);
                }
            }
        }
        if (tiempo > 40)
            acabar();
    }

    /** El rayo: carga, y luego persigue al jugador un poco más despacio de lo que corre. */
    private void rayar(ServerLevel l, @Nullable Player t) {
        Vec3 sale = aguijon(1);
        if (t != null) {
            mirar(t.position(), tiempo < CARGA ? 0.2f : 0.05f);
            Vec3 quiere = t.getBoundingBox().getCenter().subtract(sale).normalize();
            if (tiempo < CARGA - 6)
                apuntaba = quiere;
            else if (tiempo >= CARGA) {
                double tope = furioso() ? 0.040 : 0.028;
                Vec3 falta = quiere.subtract(apuntaba);
                apuntaba = apuntaba.add(falta.length() > tope ? falta.normalize().scale(tope) : falta).normalize();
            }
        }
        entityData.set(APUNTA, apuntaba.toVector3f());
        // el sonido ya trae la carga
        if (tiempo == 1)
            playSound(PlanetaRegistro.SON_RAYO.get(), 5, 1);
        if (tiempo >= CARGA && tiempo <= RAYA) {
            List<Vec3> c = Rayo.camino(l, this, sale, apuntaba);
            for (int i = 1; i < c.size(); i++) {
                Vec3 a = c.get(i - 1), b = c.get(i);
                for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(0.6), v -> v != this && v.isAlive() && v.getBoundingBox().inflate(0.3).clip(a, b).isPresent()))
                    if (v.hurt(damageSources().indirectMagic(this, this), furioso() ? 9 : 7))
                        v.igniteForSeconds(2);
            }
        }
        if (tiempo > RAYA + 6) {
            pasarA(AGOTADO);
            playSound(SoundEvents.RAVAGER_STUNNED, 3, 0.7f);
        }
    }

    /** Se pone debajo del jugador, si allí hay un suelo donde quepa. */
    private void debajo(ServerLevel l, Player t) {
        BlockPos.MutableBlockPos p = t.blockPosition().mutable();
        for (int i = 0; i < 12 && l.getBlockState(p.below()).getCollisionShape(l, p.below()).isEmpty(); i++)
            p.move(0, -1, 0);
        if (l.getBlockState(p.below()).getCollisionShape(l, p.below()).isEmpty())
            return;
        Vec3 q = new Vec3(t.getX(), p.getY(), t.getZ());
        if (l.noCollision(this, getDimensions(getPose()).makeBoundingBox(q).deflate(0.6, 0, 0.6).move(0, 1.2, 0)))
            teleportTo(q.x, q.y, q.z);
    }

    private void salir(ServerLevel l) {
        if (tiempo < 14 && tiempo % 4 == 0)
            playSound(SoundEvents.ROOTED_DIRT_BREAK, 2, 0.5f);
        if (tiempo == 15) {
            playSound(PlanetaRegistro.SON_CRUJIDO.get(), 4, 0.9f);
            for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.5, 1, 0.5), v -> v != this && v.isAlive()))
                if (v.hurt(damageSources().mobAttack(this), 14)) {
                    Vec3 k = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                    v.setDeltaMovement(k.x * 0.9, 1.0, k.z * 0.9);
                    v.hurtMarked = true;
                }
        }
        if (tiempo > SALIR)
            acabar();
    }

    // ------------------------------------------------------------------ el daño

    @Override
    public boolean isInvulnerableTo(DamageSource s) {
        return super.isInvulnerableTo(s) || bajoTierra() && !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (s.getEntity() == this)
            return false;
        if (!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            boolean agotado = estado() == AGOTADO;
            if (!agotado && s.is(DamageTypeTags.IS_PROJECTILE)) {
                // en la coraza de cristal las flechas resbalan
                if (!level().isClientSide)
                    playSound(SoundEvents.AMETHYST_BLOCK_HIT, 2, 1.4f);
                n *= 0.15f;
            } else
                n *= agotado ? 1.7f : 0.45f;
        }
        return super.hurt(s, n);
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (level() instanceof ServerLevel l) {
            l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1.5, getZ(), 2, 1, 1, 1, 0);
            l.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.5, getZ(), 120, 1.6, 1.2, 1.6, 0.25);
            playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 4, 0.5f);
            for (ServerPlayer p : l.players())
                if (p.distanceToSqr(this) < 60 * 60) {
                    LogrosPlaneta.dar(p, "escorpion");
                    p.displayClientMessage(Component.literal("El Escorpión de cristal se ha roto en mil pedazos").withStyle(ChatFormatting.LIGHT_PURPLE), true);
                }
        }
    }

    // ------------------------------------------------------------------ lo de siempre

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
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return super.isPickable() && !bajoTierra();
    }

    @Override
    protected void doPush(Entity e) {
        if (!bajoTierra())
            super.doPush(e);
    }

    @Override
    public boolean causeFallDamage(float d, float k, DamageSource s) {
        return false;
    }

    @Override
    public boolean canRide(Entity e) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Furia", furioso());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ESTADO, ANDA);
        entityData.set(FURIA, tag.getBoolean("Furia"));
        barra.setColor(furioso() ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.PINK);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return estado() == AGOTADO ? SoundEvents.SPIDER_HURT : SoundEvents.AMETHYST_BLOCK_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return PlanetaRegistro.SON_ESCORPION.get();
    }

    @Override
    protected float getSoundVolume() {
        return 2.5f;
    }
}
