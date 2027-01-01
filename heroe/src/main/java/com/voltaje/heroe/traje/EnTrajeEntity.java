package com.voltaje.heroe.traje;

import org.jetbrains.annotations.Nullable;

import com.voltaje.heroe.HeroeRegistro;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Alguien que va dentro de un traje y no es un jugador: el centinela (que va vacío) y los villanos. Vuelan y andan. */
public abstract class EnTrajeEntity extends PathfinderMob {

    private static final EntityDataAccessor<ItemStack> TRAJE = SynchedEntityData.defineId(EnTrajeEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Byte> COSAS = SynchedEntityData.defineId(EnTrajeEntity.class, EntityDataSerializers.BYTE);
    /** Los ticks que lleva con el unirrayo, contados por cada uno desde que empieza. */
    private static final EntityDataAccessor<Boolean> PECHO = SynchedEntityData.defineId(EnTrajeEntity.class, EntityDataSerializers.BOOLEAN);

    public static final int VUELA = 1, RAPIDO = 2, APUNTA = 4, IZQUIERDA = 8, APAGADO = 16, ATERRIZA = 32, FUEGO = 64;

    /** Para el dibujo: de 0 a 1 lo que lleva de cada postura, y los ticks de la que dura un rato. */
    public float vuelo, vueloAntes, tumba, tumbaAntes, apunta, apuntaAntes;
    public int pecho = 0, aterriza = 0;
    protected int apuntando = 0;

    protected EnTrajeEntity(EntityType<? extends EnTrajeEntity> t, Level l) {
        super(t, l);
        setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(TRAJE, ItemStack.EMPTY);
        b.define(COSAS, (byte) 0);
        b.define(PECHO, false);
    }

    public ItemStack traje() {
        return entityData.get(TRAJE);
    }

    public void traje(ItemStack s) {
        entityData.set(TRAJE, s.copy(), true);
    }

    public Modelo modelo() {
        Modelo m = TrajeItem.modelo(traje());
        return m == null ? Modelo.CLASICO : m;
    }

    public boolean esta(int cosa) {
        return (entityData.get(COSAS) & cosa) != 0;
    }

    protected void esta(int cosa, boolean si) {
        int c = entityData.get(COSAS);
        entityData.set(COSAS, (byte) (si ? c | cosa : c & ~cosa));
    }

    /** En las escenas de ayuda no hay servidor que le diga qué hacer. */
    public void demo(int cosa, boolean si) {
        esta(cosa, si);
    }

    public void demoPecho(boolean si) {
        conElPecho(si);
    }

    public boolean conElPecho() {
        return entityData.get(PECHO);
    }

    protected void conElPecho(boolean si) {
        if (si != conElPecho()) {
            entityData.set(PECHO, si);
            pecho = 0;
        }
    }

    public int luz() {
        return TrajeItem.color(traje(), 2);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> d) {
        super.onSyncedDataUpdated(d);
        if (PECHO.equals(d) && level().isClientSide)
            pecho = 0;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (conElPecho())
            pecho++;
        if (level().isClientSide) {
            vueloAntes = vuelo;
            tumbaAntes = tumba;
            apuntaAntes = apunta;
            vuelo = Mth.approach(vuelo, esta(VUELA) ? 1 : 0, 0.12f);
            tumba = Mth.lerp(0.2f, tumba, esta(RAPIDO) ? 1 : 0);
            apunta = Mth.approach(apunta, esta(APUNTA) ? 1 : 0, 0.25f);
            aterriza = esta(ATERRIZA) ? Math.max(1, aterriza == 0 ? 26 : aterriza - 1) : 0;
        } else {
            if (apuntando > 0 && --apuntando == 0)
                esta(APUNTA, false);
            if (aterriza > 0 && --aterriza == 0)
                esta(ATERRIZA, false);
            setNoGravity(esta(VUELA));
            if (esta(VUELA))
                resetFallDistance();
        }
    }

    // ------------------------------------------------------------------ moverse

    /** Va volando hacia allí, o se queda flotando si ya está. */
    protected void volarA(Vec3 a, double vel) {
        esta(VUELA, true);
        getNavigation().stop();
        Vec3 d = a.subtract(position());
        double lejos = d.length();
        boolean corre = lejos > 9;
        esta(RAPIDO, corre);
        Vec3 quiere = lejos < 0.6 ? Vec3.ZERO : d.normalize().scale(Math.min(vel * (corre ? 1.6 : 1), lejos * 0.25));
        if (horizontalCollision)
            quiere = quiere.add(0, 0.35, 0);
        setDeltaMovement(getDeltaMovement().lerp(quiere, 0.16));
        if (corre)
            mirarA(position().add(getDeltaMovement().scale(10)).add(0, getEyeHeight(), 0), 20);
    }

    /** Se posa. */
    protected void posarse() {
        if (!esta(VUELA))
            return;
        esta(RAPIDO, false);
        Vec3 v = getDeltaMovement();
        setDeltaMovement(v.x * 0.8, Math.max(-0.35, v.y - 0.04), v.z * 0.8);
        if (onGround() || verticalCollisionBelow)
            esta(VUELA, false);
    }

    public void mirarA(Vec3 a, float giro) {
        Vec3 d = a.subtract(getEyePosition());
        float y = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, x = (float) -(Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG);
        setYRot(Mth.approachDegrees(getYRot(), y, giro));
        setXRot(Mth.approach(getXRot(), Mth.clamp(x, -88, 88), giro));
        yHeadRot = yBodyRot = getYRot();
        getLookControl().setLookAt(a);
    }

    /** Un rayo de la mano, alternando. {@code falla} es lo que se desvía, en bloques por bloque. */
    protected void dispararA(LivingEntity t, float dano, float fuerza, double falla) {
        Vec3 d = t.getBoundingBox().getCenter().subtract(getEyePosition()).normalize();
        d = d.add(random.nextGaussian() * falla, random.nextGaussian() * falla, random.nextGaussian() * falla).normalize();
        boolean izq = !esta(IZQUIERDA);
        esta(IZQUIERDA, izq);
        apuntar(14);
        Armas.rayo(this, dano, fuerza, luz(), izq, d);
    }

    public void apuntar(int ticks) {
        esta(APUNTA, true);
        apuntando = Math.max(apuntando, ticks);
    }

    protected void aterrizar(double r, float dano) {
        aterriza = 26;
        esta(ATERRIZA, true);
        esta(VUELA, false);
        esta(RAPIDO, false);
        ServerLevel l = (ServerLevel) level();
        Armas.sonar(this, HeroeRegistro.SON_ATERRIZAJE.get(), 1.8f, 0.8f);
        com.voltaje.heroe.red.Red.efecto(l, com.voltaje.heroe.red.Red.ONDA, this, position(), (float) r, luz());
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(r, 1.5, r), e -> Armas.vale(this, e))) {
            e.hurt(damageSources().mobAttack(this), dano);
            Vec3 d = e.position().subtract(position()).multiply(1, 0, 1).normalize();
            e.setDeltaMovement(d.x * 0.9, 0.5, d.z * 0.9);
            e.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ lo demás

    @Override
    public boolean causeFallDamage(float d, float k, DamageSource s) {
        return false;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    @Nullable
    protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource s) {
        return HeroeRegistro.SON_GOLPE.get();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 128 * 128;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (!traje().isEmpty())
            t.put("Traje", traje().save(registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("Traje"))
            traje(ItemStack.parseOptional(registryAccess(), t.getCompound("Traje")));
    }
}
