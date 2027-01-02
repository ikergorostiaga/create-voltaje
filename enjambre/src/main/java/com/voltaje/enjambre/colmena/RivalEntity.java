package com.voltaje.enjambre.colmena;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import javax.annotation.Nullable;

import com.voltaje.enjambre.base.MuroBlock;
import com.voltaje.enjambre.base.PuertaBlock;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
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
    /** El nido que ha venido a comerse, si es de las que atacan. Y el muro que está mordiendo. */
    @Nullable
    private BlockPos presa, muro;
    private int muerde = 0;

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

    /** Una de las que vienen a por un nido. Las brutas son el doble de grandes y se comen los muros a bocados. */
    public static RivalEntity invadir(ServerLevel l, Vec3 a, BlockPos presa, boolean bruta) {
        RivalEntity e = new RivalEntity(EnjambreRegistro.RIVAL.get(), l);
        e.moveTo(a.x, a.y + 0.1, a.z, l.random.nextFloat() * 360, 0);
        e.presa = presa;
        if (bruta) {
            e.getAttribute(Attributes.SCALE).setBaseValue(2.1);
            e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(60);
            e.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.25);
            e.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.8);
            e.setHealth(60);
        }
        l.addFreshEntity(e);
        return e;
    }

    public boolean bruta() {
        return getAttributeBaseValue(Attributes.SCALE) > 1.5;
    }

    private static boolean vivo(BlockState st) {
        return st.getBlock() instanceof MuroBlock || st.getBlock() instanceof PuertaBlock;
    }

    /** Un muro vivo no se atraviesa ni hecha una nube: hay que comérselo. */
    @Override
    protected boolean pasa(Vec3 a) {
        BlockPos q = BlockPos.containing(a), alto = BlockPos.containing(a.x, a.y + getBbHeight() * 0.8, a.z);
        BlockPos m = vivo(level().getBlockState(q)) ? q : vivo(level().getBlockState(alto)) ? alto : null;
        if (m == null)
            return true;
        if (!m.equals(muro)) {
            soltar();
            muro = m;
        }
        int dura = bruta() ? 34 : 110;
        getLookControl().setLookAt(m.getCenter());
        if (++muerde % 10 == 0) {
            level().destroyBlockProgress(getId(), m, muerde * 10 / dura);
            Ataques.sonar(this, EnjambreRegistro.SON_ABSORBER.get(), 0.4f, 0.6f + random.nextFloat() * 0.2f);
        }
        if (muerde >= dura) {
            soltar();
            level().destroyBlock(m, false);
        }
        return false;
    }

    private void soltar() {
        if (muro != null)
            level().destroyBlockProgress(getId(), muro, -1);
        muro = null;
        muerde = 0;
    }

    @Override
    public void remove(RemovalReason r) {
        if (!level().isClientSide)
            soltar();
        super.remove(r);
    }

    /** Hacia el nido, y a darle bocados. Dice si tenía algo que hacer. */
    private boolean invadir() {
        if (presa == null)
            return false;
        if (level().isLoaded(presa) && !(level().getBlockEntity(presa) instanceof NidoBlockEntity)) {
            // el nido ya no está ahí
            casa = blockPosition();
            presa = null;
            return false;
        }
        double a = getId() * 2.4;
        if (!ir(presa.getBottomCenter().add(Math.cos(a) * 1.5, 0.2, Math.sin(a) * 1.5), 1.3 + getBbWidth() / 2, 1.15, false) || espera > 0)
            return true;
        espera = 20;
        if (level().getBlockEntity(presa) instanceof NidoBlockEntity n) {
            getLookControl().setLookAt(presa.getCenter());
            n.ganar(-Math.max(2, n.cabe() * 0.0015f) * (bruta() ? 2.5f : 1));
            Vec3 d = presa.getBottomCenter().subtract(position());
            setDeltaMovement(d.x * 0.25, 0.22, d.z * 0.25);
            Red.efecto((ServerLevel) level(), Red.SALPICA, this, presa.getCenter(), 0.4f, n.color);
            Ataques.sonar(this, EnjambreRegistro.SON_DEVORAR.get(), 0.6f, 0.7f);
        }
        return true;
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
        // las que van a por el nido no se entretienen con nadie que no tengan al lado
        int ve = presa == null ? 22 : 9;
        if (!vale(t) || presa != null && t.distanceToSqr(this) > 14 * 14) {
            t = null;
            if (tickCount % 15 == getId() % 15)
                for (LivingEntity x : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(ve, Math.min(ve, 10), ve), x -> (x instanceof Player || CriaEntity.mansa(x)) && vale(x)))
                    if (t == null || x.distanceToSqr(this) < t.distanceToSqr(this))
                        t = x;
            setTarget(t);
        }
        if (t == null) {
            if (invadir())
                return;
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
        if (t.hurt(damageSources().mobAttack(this), (level().getDifficulty() == Difficulty.HARD ? 5 : 3.5f) * (bruta() ? 2.2f : 1)))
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
        if (presa != null)
            t.putLong("Presa", presa.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        casa = BlockPos.of(t.getLong("Casa"));
        presa = t.contains("Presa") ? BlockPos.of(t.getLong("Presa")) : null;
        color(ROJO);
    }
}
