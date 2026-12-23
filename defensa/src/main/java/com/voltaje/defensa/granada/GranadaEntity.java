package com.voltaje.defensa.granada;

import java.util.List;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.nucleo.Oleadas;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Una granada volando: rebota en el suelo y las paredes, y estalla al segundo y medio o al dar a un enemigo. */
public class GranadaEntity extends ThrowableProjectile {

    private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(GranadaEntity.class, EntityDataSerializers.INT);
    private static final int MECHA = 32;

    /** Solo en el cliente: las vueltas que da. */
    public float giro, giroAntes;

    public GranadaEntity(EntityType<? extends GranadaEntity> type, Level level) {
        super(type, level);
    }

    GranadaEntity(Level level, LivingEntity quien, TipoGranada tipo) {
        super(DefensaRegistro.GRANADA.get(), quien, level);
        entityData.set(TIPO, tipo.ordinal());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TIPO, 0);
    }

    public TipoGranada getTipo() {
        return TipoGranada.values()[Math.floorMod(entityData.get(TIPO), TipoGranada.values().length)];
    }

    public void setTipo(TipoGranada tipo) {
        entityData.set(TIPO, tipo.ordinal());
    }

    @Override
    protected double getDefaultGravity() {
        return 0.045;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            if (tickCount >= MECHA && isAlive())
                estallar(server);
            return;
        }
        giroAntes = giro;
        giro += (float) Math.min(45, getDeltaMovement().length() * 60);
        level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 0.2, getZ(), 0, 0.01, 0);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        super.onHitEntity(hit);
        if (hit.getEntity() instanceof Enemy && level() instanceof ServerLevel server)
            estallar(server);
        else
            setDeltaMovement(getDeltaMovement().scale(-0.2));
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        Vec3 v = getDeltaMovement();
        double x = v.x * 0.6, y = v.y * 0.6, z = v.z * 0.6;
        switch (hit.getDirection().getAxis()) {
            case X -> x = -v.x * 0.4;
            case Y -> y = -v.y * 0.4;
            case Z -> z = -v.z * 0.4;
        }
        // ya casi parada: se queda donde está
        if (v.lengthSqr() < 0.02) {
            x = z = 0;
            y = getDefaultGravity();
        } else if (!level().isClientSide)
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.CHAIN_HIT, SoundSource.PLAYERS, 0.4f, 1.6f);
        setDeltaMovement(x, y, z);
    }

    private List<LivingEntity> enemigos(ServerLevel server, double radio) {
        Vec3 c = position();
        return server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, radio * 2, radio * 2, radio * 2),
                e -> e instanceof Enemy && e.isAlive() && e.getBoundingBox().distanceToSqr(c) < radio * radio);
    }

    private void estallar(ServerLevel server) {
        Vec3 c = position().add(0, 0.1, 0);
        var dueno = getOwner() == null ? null : getOwner().getUUID();
        switch (getTipo()) {
            case EXPLOSIVA -> {
                Danos.efectoExplosion(server, c, 1.2f);
                Danos.explosion(server, c, 4.5f, 24, dueno);
            }
            case CONGELANTE -> {
                Danos.particulas(server, ParticleTypes.SNOWFLAKE, c, 160, 1.8, 0.15);
                Danos.particulas(server, ParticleTypes.ITEM_SNOWBALL, c, 40, 1.2, 0.1);
                server.playSound(null, c.x, c.y, c.z, DefensaRegistro.SON_HIELO.get(), SoundSource.PLAYERS, 1.4f, 0.8f);
                server.playSound(null, c.x, c.y, c.z, SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1f, 0.7f);
                for (LivingEntity e : enemigos(server, 5.5)) {
                    // los jefes solo se frenan; los demás se quedan clavados
                    boolean jefe = Oleadas.esJefe(e);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, jefe ? 80 : 160, jefe ? 1 : 9));
                    e.setTicksFrozen(e.getTicksRequiredToFreeze() + 160);
                    Danos.golpear(server, e, 3, dueno);
                }
            }
            case ELECTRICA -> {
                server.playSound(null, c.x, c.y, c.z, DefensaRegistro.SON_CALAMBRE.get(), SoundSource.PLAYERS, 1.6f, 0.8f);
                Danos.particulas(server, ParticleTypes.ELECTRIC_SPARK, c, 90, 0.6, 0.8);
                Danos.particulas(server, ParticleTypes.FLASH, c, 1, 0, 0);
                for (LivingEntity e : enemigos(server, 6)) {
                    // un chispazo desde la granada hasta cada uno
                    Vec3 hasta = e.getBoundingBox().getCenter();
                    for (int i = 1; i <= 8; i++) {
                        Vec3 p = c.lerp(hasta, i / 8.0);
                        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.08, 0.08, 0.08, 0.02);
                    }
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, Oleadas.esJefe(e) ? 1 : 9));
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 2));
                    Danos.golpear(server, e, 9, dueno);
                }
            }
            case GRAVEDAD -> {
                PozoGravedadEntity pozo = new PozoGravedadEntity(DefensaRegistro.POZO_GRAVEDAD.get(), server);
                pozo.setPos(c.x, c.y + 1.3, c.z);
                pozo.setDueno(dueno);
                server.addFreshEntity(pozo);
                server.playSound(null, c.x, c.y, c.z, DefensaRegistro.SON_GRAVEDAD.get(), SoundSource.PLAYERS, 1.8f, 1f);
            }
        }
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Tipo", entityData.get(TIPO));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(TIPO, tag.getInt("Tipo"));
    }
}
