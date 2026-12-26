package com.voltaje.espacio.europa;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Un arpón eléctrico: va igual de recto por el agua que por el aire, y al clavarse da un calambrazo a lo que haya alrededor. */
public class ArponEntity extends AbstractArrow {

    private float dano = 10, calambre = 4;
    /** El vehículo desde el que sale: no se le clava. */
    private int saltar = -1;

    public ArponEntity(EntityType<? extends ArponEntity> tipo, Level level) {
        super(tipo, level);
        pickup = Pickup.DISALLOWED;
    }

    public void lanzar(LivingEntity quien, Vec3 desde, Vec3 hacia, float rapidez, float dano, float calambre) {
        setOwner(quien);
        setPos(desde);
        this.dano = dano;
        this.calambre = calambre;
        if (quien.getVehicle() != null)
            saltar = quien.getVehicle().getId();
        shoot(hacia.x, hacia.y, hacia.z, rapidez, 0.3f);
    }

    @Override
    protected boolean canHitEntity(Entity e) {
        return e.getId() != saltar && (getOwner() == null || !getOwner().isPassengerOfSameVehicle(e)) && super.canHitEntity(e);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.015;
    }

    @Override
    protected float getWaterInertia() {
        return 0.985f;
    }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        if (!(level() instanceof ServerLevel server))
            return;
        Entity e = r.getEntity(), de = getOwner();
        DamageSource s = damageSources().trident(this, de == null ? this : de);
        if (e.hurt(s, dano) && e instanceof LivingEntity v) {
            Vec3 d = getDeltaMovement().normalize().scale(0.35);
            v.push(d.x, 0.05, d.z);
        }
        calambre(server, e);
        discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult r) {
        super.onHitBlock(r);
        if (level() instanceof ServerLevel server)
            calambre(server, null);
    }

    /** La descarga: dentro del agua llega el doble de lejos. */
    private void calambre(ServerLevel server, Entity menos) {
        if (calambre <= 0)
            return;
        double radio = isInWater() ? 4.5 : 2.2;
        Entity de = getOwner();
        for (LivingEntity v : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radio), v -> v != menos && v != de && v.isAlive() && v.getId() != saltar && (de == null || !de.isPassengerOfSameVehicle(v))))
            v.hurt(damageSources().indirectMagic(this, de), calambre);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 30, radio * 0.25, radio * 0.25, radio * 0.25, 0.4);
        server.playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_CALAMBRE.get(), getSoundSource(), 0.8f, 1.2f + random.nextFloat() * 0.2f);
        calambre = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide && !inGround)
            level().addParticle(isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 0, 0, 0);
    }

    @Override
    protected void tickDespawn() {
        // clavado se queda poco rato
        if (++clavado > 100)
            discard();
    }

    private int clavado = 0;

    @Override
    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return SoundEvents.TRIDENT_HIT_GROUND;
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }
}
