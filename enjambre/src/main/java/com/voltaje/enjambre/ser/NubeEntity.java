package com.voltaje.enjambre.ser;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.red.Red;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Una nube de nanites que va a por alguien, lo cubre, se lo come a bocados y vuelve con su masa. */
public class NubeEntity extends Entity {

    public static final int IR = 0, COMER = 1, VOLVER = 2;
    private static final EntityDataAccessor<Integer> DUENO = SynchedEntityData.defineId(NubeEntity.class, EntityDataSerializers.INT), PRESA = SynchedEntityData.defineId(NubeEntity.class, EntityDataSerializers.INT),
            FASE = SynchedEntityData.defineId(NubeEntity.class, EntityDataSerializers.INT), COLOR = SynchedEntityData.defineId(NubeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> CARGA = SynchedEntityData.defineId(NubeEntity.class, EntityDataSerializers.FLOAT);

    /** Solo en el servidor: a los jugadores de mentira el mundo no los encuentra por su número. */
    @Nullable
    private ServerPlayer amo;
    private int nivel = 1, saltos = 0, edad = 0, come = 0;
    /** Hacia dónde sale al principio, para que salga en curva. */
    private Vec3 sale = Vec3.ZERO;

    public NubeEntity(EntityType<? extends NubeEntity> t, Level l) {
        super(t, l);
        noPhysics = true;
        setNoGravity(true);
    }

    /** Sale del pecho de alguien hacia su presa. */
    public static NubeEntity soltar(ServerPlayer p, Cuerpo c, LivingEntity presa, Vec3 sale) {
        NubeEntity e = new NubeEntity(EnjambreRegistro.NUBE.get(), p.level());
        e.nivel = Math.max(1, c.nivel(Habilidad.NUBE));
        e.saltos = e.nivel == 1 ? 0 : e.nivel == 2 ? 2 : 5;
        e.sale = sale;
        e.amo = p;
        e.entityData.set(DUENO, p.getId());
        e.entityData.set(PRESA, presa.getId());
        e.entityData.set(COLOR, c.color);
        e.setPos(p.position().add(0, p.getBbHeight() * 0.6, 0));
        p.level().addFreshEntity(e);
        return e;
    }

    /** Para las escenas de ayuda, que no tienen servidor: sin dueño ni presa. */
    public NubeEntity escena(int fase, float carga, Vec3 a) {
        entityData.set(FASE, fase);
        entityData.set(CARGA, carga);
        xo = xOld = getX();
        yo = yOld = getY();
        zo = zOld = getZ();
        setPos(a);
        return this;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(DUENO, -1);
        b.define(PRESA, -1);
        b.define(FASE, IR);
        b.define(COLOR, Cuerpo.COLORES[0]);
        b.define(CARGA, 0f);
    }

    public int fase() {
        return entityData.get(FASE);
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public float carga() {
        return entityData.get(CARGA);
    }

    @Nullable
    public LivingEntity presa() {
        return level().getEntity(entityData.get(PRESA)) instanceof LivingEntity v && !v.isRemoved() ? v : null;
    }

    @Nullable
    public Entity dueno() {
        return level().getEntity(entityData.get(DUENO));
    }

    private void cargar(float n) {
        entityData.set(CARGA, carga() + n);
    }

    private void ir(Vec3 a, double prisa) {
        Vec3 d = a.subtract(position());
        double k = Math.min(1, edad / 12.0);
        Vec3 v = d.length() < prisa ? d : d.normalize().scale(prisa * (0.35 + 0.65 * k)).add(sale.scale(1 - k));
        setDeltaMovement(v);
        setPos(position().add(v));
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel l))
            return;
        edad++;
        ServerPlayer p = amo;
        if (p == null || p.isRemoved() || !p.isAlive() || p.level() != l || edad > 900) {
            discard();
            return;
        }
        LivingEntity v = presa();
        switch (fase()) {
            case IR -> {
                if (v == null || !v.isAlive() || edad > 160) {
                    otra(l, p);
                    return;
                }
                Vec3 a = v.getBoundingBox().getCenter();
                ir(a, 0.85);
                if (distanceToSqr(a) < 0.5) {
                    entityData.set(FASE, COMER);
                    come = 0;
                }
            }
            case COMER -> {
                if (v == null) {
                    otra(l, p);
                    return;
                }
                setPos(v.getBoundingBox().getCenter());
                setDeltaMovement(Vec3.ZERO);
                comer(l, p, v);
            }
            default -> {
                Vec3 a = p.position().add(0, p.getBbHeight() * 0.6, 0);
                ir(a, 1.05);
                if (distanceToSqr(a) < 1.2 || tickCount > 860) {
                    llegar(l, p);
                }
            }
        }
    }

    private void comer(ServerLevel l, ServerPlayer p, LivingEntity v) {
        come++;
        if (v instanceof Mob m)
            m.getNavigation().stop();
        if (come % 10 == 1)
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 2, false, false));
        if (come % 15 == 1)
            l.playSound(null, getX(), getY(), getZ(), EnjambreRegistro.SON_ABSORBER.get(), net.minecraft.sounds.SoundSource.PLAYERS, 0.7f, 1.3f + random.nextFloat() * 0.3f);
        if (come % 10 == 0 && v.isAlive()) {
            float vida = v.getHealth();
            Vec3 m = v.getDeltaMovement();
            v.invulnerableTime = 0;
            v.hurt(p.damageSources().indirectMagic(this, p), nivel == 1 ? 3 : nivel == 2 ? 4.5f : 7);
            v.setDeltaMovement(m);
            cargar(Math.max(0, vida - Math.max(0, v.getHealth())) * 0.7f);
            l.sendParticles(EnjambreRegistro.CHISPA.get(), getX(), getY(), getZ(), 5, v.getBbWidth() * 0.4, v.getBbHeight() * 0.3, v.getBbWidth() * 0.4, 0.05);
        }
        if (!v.isAlive()) {
            // se lo ha comido entero: no queda nada que tirar por el suelo
            cargar(Math.min(30, 4 + v.getMaxHealth() * 0.3f));
            v.deathTime = Math.max(v.deathTime, 13);
            Cuerpo c = Cuerpo.alien(p);
            if (c != null) {
                Formas.aprender(p, c, v, false);
                Logros.dar(p, "nube");
            }
            l.playSound(null, getX(), getY(), getZ(), EnjambreRegistro.SON_DEVORAR.get(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 0.7f);
            otra(l, p);
        } else if (come > (nivel == 1 ? 90 : nivel == 2 ? 120 : 160))
            entityData.set(FASE, VOLVER);
    }

    /** A por otro que esté cerca, si le quedan saltos; si no, a casa. */
    private void otra(ServerLevel l, ServerPlayer p) {
        LivingEntity mejor = null;
        if (saltos > 0) {
            double cerca = 11 * 11;
            for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(11), x -> x instanceof net.minecraft.world.entity.monster.Enemy && Ataques.vale(p, x) && !cubierto(l, x)))
                if (x.distanceToSqr(this) < cerca) {
                    cerca = x.distanceToSqr(this);
                    mejor = x;
                }
        }
        edad = 12;
        if (mejor == null) {
            entityData.set(FASE, VOLVER);
            return;
        }
        saltos--;
        entityData.set(PRESA, mejor.getId());
        entityData.set(FASE, IR);
    }

    /** ¿Ya hay otra nube en ello? */
    static boolean cubierto(ServerLevel l, LivingEntity v) {
        return !l.getEntitiesOfClass(NubeEntity.class, v.getBoundingBox().inflate(40), n -> n.fase() != VOLVER && n.entityData.get(PRESA) == v.getId()).isEmpty();
    }

    private void llegar(ServerLevel l, ServerPlayer p) {
        Cuerpo c = Cuerpo.alien(p);
        if (c != null) {
            Evolucion.recibir(p, c, new Alimento.Da(carga() + Ataque.NUBE.masa * 0.5f, Materia.ORGANICO, Math.max(1, Math.round(carga() / 6))), 1);
            Red.efecto(l, Red.TRAGA, p, position(), 0.6f, c.color);
            Ataques.sonar(p, EnjambreRegistro.SON_NUBE.get(), 0.7f, 1.5f);
        }
        discard();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 96 * 96;
    }
}
