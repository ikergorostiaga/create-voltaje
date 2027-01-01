package com.voltaje.enjambre.colmena;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Una cría de la colmena rival: de luz roja, y con muy malas intenciones. */
public class RivalEntity extends CriaEntity implements Enemy {

    public static final int ROJO = 0xFF3A28;

    private BlockPos casa = BlockPos.ZERO;
    private int espera = 0;

    public RivalEntity(EntityType<? extends RivalEntity> t, Level l) {
        super(t, l);
        color(ROJO);
        xpReward = 5;
    }

    public static AttributeSupplier.Builder atributos() {
        return CriaEntity.atributos().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    public static RivalEntity soltar(ServerLevel l, Vec3 a, BlockPos casa, LivingEntity contra) {
        RivalEntity e = new RivalEntity(EnjambreRegistro.RIVAL.get(), l);
        e.moveTo(a.x, a.y, a.z, l.random.nextFloat() * 360, 0);
        e.casa = casa;
        e.setTarget(contra);
        e.setDeltaMovement((l.random.nextDouble() - 0.5) * 0.5, 0.4, (l.random.nextDouble() - 0.5) * 0.5);
        l.addFreshEntity(e);
        Ataques.sonar(e, EnjambreRegistro.SON_CRIA.get(), 0.9f, 0.6f);
        return e;
    }

    private boolean vale(LivingEntity t) {
        return t != null && t.isAlive() && !(t instanceof Player p && (p.isCreative() || p.isSpectator())) && !(Cuerpo.alien(t) != null && Cuerpo.alien(t).nucleo > 0) && t.distanceToSqr(this) < 40 * 40;
    }

    @Override
    protected void trabajar() {
        noPhysics = nube();
        if (espera > 0)
            espera--;
        LivingEntity t = getTarget();
        if (!vale(t)) {
            t = null;
            if (tickCount % 15 == getId() % 15)
                for (LivingEntity x : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(22, 10, 22), x -> (x instanceof Player || x.getClass() == CriaEntity.class) && vale(x)))
                    if (t == null || x.distanceToSqr(this) < t.distanceToSqr(this))
                        t = x;
            setTarget(t);
        }
        if (t == null) {
            if (!casa.equals(BlockPos.ZERO) && distanceToSqr(casa.getCenter()) > 9 * 9)
                ir(casa.getBottomCenter().add((getId() % 7 - 3) * 1.4, -2, (getId() % 5 - 2) * 1.6), 2, 1, false);
            else if (nube() && level().noCollision(this))
                ir(position(), 1, 1, false);
            return;
        }
        if (!ir(t.position(), 1.1 + t.getBbWidth() / 2, 1.25, false) || espera > 0)
            return;
        espera = 18;
        Vec3 d = t.position().subtract(position());
        d = d.horizontalDistance() < 0.1 ? Vec3.ZERO : new Vec3(d.x, 0, d.z).normalize();
        setDeltaMovement(d.x * 0.4, 0.3, d.z * 0.4);
        if (t.hurt(damageSources().mobAttack(this), level().getDifficulty() == Difficulty.HARD ? 5 : 3.5f))
            Ataques.sonar(this, EnjambreRegistro.SON_DOLOR.get(), 0.4f, 1.3f);
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (s.getEntity() instanceof ReinaEntity)
            return false;
        if (s.getEntity() instanceof LivingEntity x && vale(x))
            setTarget(x);
        return super.hurt(s, n);
    }

    @Override
    public void checkDespawn() {
        if (level().getDifficulty() == Difficulty.PEACEFUL || tickCount > 1200 && level().getNearestPlayer(this, 80) == null)
            discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putLong("Casa", casa.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        casa = BlockPos.of(t.getLong("Casa"));
        color(ROJO);
    }
}
