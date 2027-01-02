package com.voltaje.enjambre.colmena;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.caza.Caza;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La reina de la colmena rival: seis patas de cuchilla, dos guadañas y una corona. Según pierde vida, suelta crías y se deshace para aparecer detrás. */
public class ReinaEntity extends PathfinderMob implements Enemy {

    public static final int NADA = 0, TAJO = 1, PINCHOS = 2, SALTO = 3, CRIAS = 4, NUBE = 5;
    /** Lo que dura cada ataque y el tick en el que hace daño. */
    public static final int[] DURA = { 0, 24, 34, 60, 34, 36 }, PEGA = { 0, 11, 14, 0, 20, 17 };
    private static final EntityDataAccessor<Integer> ATAQUE = SynchedEntityData.defineId(ReinaEntity.class, EntityDataSerializers.INT), FASE = SynchedEntityData.defineId(ReinaEntity.class, EntityDataSerializers.INT);

    private record Brote(double x, double y, double z, int cuando, float talla) {
    }

    private final ServerBossEvent barra = new ServerBossEvent(getDisplayName(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_6);
    private final List<Brote> brotes = new ArrayList<>();
    private BlockPos casa = BlockPos.ZERO;
    private int espera = 40, sola = 0, parada = 0, antes = NADA;
    private boolean vuela = false;
    /** Los ticks que lleva de este ataque, y lo que ha andado (para las patas). */
    public int ticks = 0;
    public float anda = 0, andaAntes = 0;

    public ReinaEntity(EntityType<? extends ReinaEntity> t, Level l) {
        super(t, l);
        xpReward = 250;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.MOVEMENT_SPEED, 0.33).add(Attributes.ATTACK_DAMAGE, 12).add(Attributes.ARMOR, 6).add(Attributes.FOLLOW_RANGE, 60).add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.STEP_HEIGHT, 2.1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ATAQUE, NADA);
        b.define(FASE, 1);
    }

    public int ataque() {
        return Math.floorMod(entityData.get(ATAQUE), DURA.length);
    }

    public int fase() {
        return entityData.get(FASE);
    }

    /** Las de las colmenas de después aguantan y pegan más. */
    void fuerza(int nivel) {
        double k = Math.min(3, 1 + 0.25 * (nivel - 1));
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(400 * k);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(12 * (1 + (k - 1) * 0.5));
        setHealth(getMaxHealth());
    }

    void casa(BlockPos q) {
        casa = q;
    }

    /** Para las escenas y las pruebas: empieza ese ataque ya. */
    public void atacar(int que) {
        entityData.set(ATAQUE, que);
        ticks = 0;
        vuela = false;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> d) {
        super.onSyncedDataUpdated(d);
        if (d == ATAQUE && level().isClientSide)
            ticks = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (ataque() != NADA)
                ticks++;
            andaAntes = anda;
            anda += (float) Math.min(0.6, Math.sqrt((getX() - xo) * (getX() - xo) + (getZ() - zo) * (getZ() - zo)));
        }
    }

    private boolean vale(LivingEntity t) {
        return t != null && t.isAlive() && !(t instanceof Player p && (p.isCreative() || p.isSpectator())) && t.level() == level() && distanceToSqr(t) < 60 * 60 && !(Cuerpo.alien(t) != null && Cuerpo.alien(t).nucleo > 0);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel l = (ServerLevel) level();
        float v = getHealth() / getMaxHealth();
        barra.setProgress(v);
        int f = v > 0.66f ? 1 : v > 0.33f ? 2 : 3;
        if (f > fase()) {
            entityData.set(FASE, f);
            Ataques.sonar(this, EnjambreRegistro.SON_REINA.get(), 3, 1.15f);
            Red.efecto(l, Red.ONDA, this, position(), 8, RivalEntity.ROJO);
            espera = 6;
        }
        for (Iterator<Brote> i = brotes.iterator(); i.hasNext();) {
            Brote b = i.next();
            if (b.cuando <= tickCount) {
                i.remove();
                brotar(l, b);
            }
        }
        LivingEntity t = getTarget();
        if (!vale(t)) {
            t = Colmena.cerca(l, blockPosition(), 48);
            if (t == null)
                t = l.getNearestEntity(CriaEntity.class, net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat().ignoreLineOfSight().selector(CriaEntity::mansa), this, getX(), getY(), getZ(), getBoundingBox().inflate(30));
            setTarget(t);
        }
        if (ataque() != NADA) {
            getNavigation().stop();
            seguir(l, t);
            return;
        }
        if (t == null) {
            // no queda nadie: se cura y, al rato, vuelve al corazón
            if (tickCount % 10 == 0)
                heal(4);
            if (++sola > 500) {
                Red.efecto(l, Red.SALPICA, this, position(), 2, RivalEntity.ROJO);
                discard();
            }
            return;
        }
        sola = 0;
        getLookControl().setLookAt(t, 30, 30);
        double d = distanceTo(t) - t.getBbWidth() / 2;
        if (d > 3)
            getNavigation().moveTo(t, fase() == 3 ? 1.35 : 1.1);
        // si no encuentra por dónde ir (es muy ancha para bajar escalones sueltos), salta
        parada = (d > 4 || getY() - t.getY() > 1.5) && getNavigation().isDone() && onGround() ? parada + 1 : 0;
        if (parada > 8) {
            parada = 0;
            antes = SALTO;
            mirar(t);
            atacar(SALTO);
            return;
        }
        if (--espera > 0)
            return;
        elegir(l, t, d);
    }

    private void elegir(ServerLevel l, LivingEntity t, double d) {
        int que;
        boolean lejos = d > 5 || Math.abs(t.getY() - getY()) > 3;
        int r = random.nextInt(10);
        if (fase() >= 2 && antes != CRIAS && r < 3 && l.getEntitiesOfClass(RivalEntity.class, getBoundingBox().inflate(40)).size() < 5)
            que = CRIAS;
        else if (fase() == 3 && antes != NUBE && r < 6)
            que = NUBE;
        else if (!lejos)
            que = antes == TAJO && r < 5 ? PINCHOS : TAJO;
        else if (d < 18 && antes != SALTO && r < 7)
            que = SALTO;
        else if (d < 20)
            que = PINCHOS;
        else
            return;
        antes = que;
        mirar(t);
        atacar(que);
        Ataques.sonar(this, EnjambreRegistro.SON_REINA.get(), 1, que == TAJO ? 1.6f : 1.3f);
    }

    private void mirar(LivingEntity t) {
        float g = (float) Math.toDegrees(Math.atan2(t.getZ() - getZ(), t.getX() - getX())) - 90;
        setYRot(g);
        yBodyRot = yHeadRot = g;
    }

    private Vec3 delante() {
        return Vec3.directionFromRotation(0, yBodyRot);
    }

    private void seguir(ServerLevel l, LivingEntity t) {
        ticks++;
        int q = ataque();
        switch (q) {
            case TAJO -> {
                if (ticks < 8 && t != null)
                    mirar(t);
                if (ticks == PEGA[TAJO]) {
                    Vec3 d = delante(), c = position().add(d.scale(2.6));
                    Ataques.sonar(this, EnjambreRegistro.SON_TENTACULO.get(), 1.5f, 0.6f);
                    for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(3.4, 3, 3.4), this::enemigo)) {
                        Vec3 a = v.position().subtract(position());
                        if (a.horizontalDistance() > 0.5 && new Vec3(a.x, 0, a.z).normalize().dot(d) < 0.1)
                            continue;
                        herir(v, 12, d, 1.1, 0.3);
                    }
                }
            }
            case PINCHOS -> {
                if (ticks == PEGA[PINCHOS]) {
                    Red.efecto(l, Red.MARTILLO, this, position().add(delante().scale(2)), 3, RivalEntity.ROJO);
                    Ataques.sonar(this, EnjambreRegistro.SON_MARTILLO.get(), 1.5f, 0.8f);
                    int filas = fase() == 1 ? 3 : 5;
                    for (int i = 0; i < filas; i++) {
                        Vec3 d = delante().yRot((i - (filas - 1) / 2f) * 0.3f);
                        double y = getY();
                        for (int k = 0; k < 14; k++) {
                            Vec3 a = position().add(d.scale(2.6 + k * 1.3));
                            Double s = Ataques.suelo(l, a.x, y, a.z);
                            if (s == null)
                                break;
                            y = s;
                            brotes.add(new Brote(a.x, y, a.z, tickCount + 1 + k, 1 + 0.05f * k));
                        }
                    }
                    if (fase() == 3)
                        anillo(l, 5, 16);
                }
            }
            case SALTO -> {
                if (ticks < 12 && t != null)
                    mirar(t);
                if (ticks == 12 && t != null) {
                    Vec3 d = t.position().subtract(position());
                    double h = Math.min(18, d.horizontalDistance());
                    Vec3 n = h < 0.1 ? delante() : new Vec3(d.x, 0, d.z).normalize();
                    // desde su trono, aunque le tenga justo debajo
                    if (d.y < -1.5)
                        h = Math.max(h, 5);
                    setDeltaMovement(n.x * h / 15, 0.95 + Math.clamp(d.y * 0.06, 0, 0.5), n.z * h / 15);
                    vuela = true;
                    Ataques.sonar(this, EnjambreRegistro.SON_LIQUIDO.get(), 1.5f, 0.6f);
                }
                // en el aire no se frena
                if (vuela && ticks > 12 && !onGround())
                    setDeltaMovement(getDeltaMovement().x * 1.08, getDeltaMovement().y, getDeltaMovement().z * 1.08);
                if (vuela && ticks > 16 && (onGround() || isInWater()) || ticks == DURA[SALTO] - 1 && vuela) {
                    vuela = false;
                    caer(l);
                    ticks = DURA[SALTO] - 12;
                }
                if (ticks < 12 || vuela)
                    return;
            }
            case CRIAS -> {
                if (ticks == PEGA[CRIAS])
                    for (int i = 0; i < fase() + 1; i++) {
                        double a = random.nextDouble() * Math.PI * 2;
                        RivalEntity.soltar(l, position().add(Math.cos(a) * 1.6, 1.5, Math.sin(a) * 1.6), casa, t == null ? this : t);
                    }
            }
            case NUBE -> {
                if (ticks == PEGA[NUBE] && t != null) {
                    Red.efecto(l, Red.SALPICA, this, position(), 2, RivalEntity.ROJO);
                    // detrás del que persigue
                    Vec3 d = Vec3.directionFromRotation(0, t.getYRot());
                    for (int i = 0; i < 8; i++) {
                        Vec3 a = t.position().subtract(d.yRot(i * 0.8f * (i % 2 == 0 ? 1 : -1)).scale(4));
                        Double s = Ataques.suelo(l, a.x, t.getY(), a.z);
                        if (s != null && l.noCollision(this, getType().getDimensions().makeBoundingBox(a.x, s + 0.05, a.z))) {
                            moveTo(a.x, s + 0.05, a.z, getYRot(), 0);
                            mirar(t);
                            break;
                        }
                    }
                    Ataques.sonar(this, EnjambreRegistro.SON_NUBE.get(), 1.5f, 0.6f);
                }
                if (ticks >= DURA[NUBE]) {
                    // y pega sin dar tiempo
                    atacar(TAJO);
                    ticks = 3;
                    antes = NUBE;
                    return;
                }
            }
            default -> {
            }
        }
        if (ticks >= DURA[q]) {
            atacar(NADA);
            espera = (fase() == 1 ? 26 : fase() == 2 ? 17 : 10) + random.nextInt(10);
        }
    }

    private void caer(ServerLevel l) {
        Red.efecto(l, Red.MARTILLO, this, position(), 6.5f, RivalEntity.ROJO);
        Ataques.sonar(this, EnjambreRegistro.SON_MARTILLO.get(), 2.5f, 0.6f);
        BlockState bajo = l.getBlockState(getOnPos());
        if (!bajo.isAir())
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, bajo), getX(), getY() + 0.1, getZ(), 120, 3, 0.1, 3, 0.4);
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(5, 1, 5), this::enemigo)) {
            Vec3 d = v.position().subtract(position());
            herir(v, (float) Math.clamp(18 - d.horizontalDistance() * 1.8, 5, 18), d.horizontalDistance() < 0.1 ? delante() : new Vec3(d.x, 0, d.z).normalize(), 1.4, 0.6);
        }
        if (fase() >= 2)
            anillo(l, 4.5, 14);
    }

    /** Pinchos todo alrededor. */
    private void anillo(ServerLevel l, double r, int n) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n, x = getX() + Math.cos(a) * r, z = getZ() + Math.sin(a) * r;
            Double s = Ataques.suelo(l, x, getY(), z);
            if (s != null)
                brotes.add(new Brote(x, s, z, tickCount + 5, 1.3f));
        }
    }

    private void brotar(ServerLevel l, Brote b) {
        Red.efecto(l, Red.PINCHO, this, new Vec3(b.x, b.y, b.z), b.talla, RivalEntity.ROJO);
        l.playSound(null, b.x, b.y, b.z, EnjambreRegistro.SON_PINCHO.get(), net.minecraft.sounds.SoundSource.HOSTILE, 0.8f, 0.7f + random.nextFloat() * 0.3f);
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(b.x - 0.8, b.y - 0.5, b.z - 0.8, b.x + 0.8, b.y + 2.2 * b.talla, b.z + 0.8), this::enemigo))
            if (v.hurtTime < 6)
                herir(v, 8, Vec3.ZERO, 0, 0.5);
    }

    private boolean enemigo(LivingEntity v) {
        return v != this && v.isAlive() && !(v instanceof RivalEntity) && !v.isInvulnerable() && !v.isSpectator() && !(v instanceof Player p && p.isCreative());
    }

    private void herir(LivingEntity v, float n, Vec3 d, double empuja, double sube) {
        v.invulnerableTime = 0;
        float k = level().getDifficulty() == Difficulty.HARD ? 1.3f : level().getDifficulty() == Difficulty.EASY ? 0.7f : 1;
        if (!v.hurt(damageSources().mobAttack(this), n * k))
            return;
        if (empuja > 0)
            v.knockback(empuja, -d.x, -d.z);
        v.setDeltaMovement(v.getDeltaMovement().add(0, sube, 0));
        v.hurtMarked = true;
    }

    // ------------------------------------------------------------------ recibir y morir

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (s.is(DamageTypes.FALL) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.CRAMMING) || s.getEntity() instanceof RivalEntity)
            return false;
        // mientras no es más que una nube, casi no le da nada
        if (ataque() == NUBE && ticks > 8 && ticks < 26)
            n *= 0.25f;
        if (s.is(DamageTypeTags.IS_LIGHTNING) || s.is(Caza.ELECTRICO))
            n *= 2;
        boolean da = super.hurt(s, n);
        if (da && s.getEntity() instanceof LivingEntity x && vale(x) && (getTarget() == null || random.nextInt(3) == 0))
            setTarget(x);
        return da;
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (!(level() instanceof ServerLevel l))
            return;
        barra.removeAllPlayers();
        Red.efecto(l, Red.REVIENTA, this, position().add(0, 1.6, 0), 60, RivalEntity.ROJO);
        Ataques.sonar(this, EnjambreRegistro.SON_NUCLEO.get(), 3, 0.5f);
        Colmena.muere(l, casa);
        for (RivalEntity r : l.getEntitiesOfClass(RivalEntity.class, getBoundingBox().inflate(60)))
            r.hurt(damageSources().genericKill(), 999);
        for (ServerPlayer p : l.players())
            if (p.distanceToSqr(this) < 60 * 60) {
                Logros.dar(p, "reina");
                if (Cuerpo.alien(p) != null)
                    Cuerpo.decir(p, "La reina ha caído. Su núcleo es nuestro: cógelo y absórbelo con el botón derecho");
            }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource s, boolean jugador) {
        super.dropCustomDeathLoot(l, s, jugador);
        var e = spawnAtLocation(EnjambreItems.NUCLEO_REINA.get());
        if (e != null)
            e.setExtendedLifetime();
        spawnAtLocation(new ItemStack(EnjambreItems.NANITES.get(), 24 + random.nextInt(16)));
        spawnAtLocation(new ItemStack(com.voltaje.enjambre.EnjambreBlocks.ALEACION.get(), 6 + random.nextInt(5)));
    }

    @Override
    protected void tickDeath() {
        if (++deathTime >= 14 && !level().isClientSide && !isRemoved())
            remove(RemovalReason.KILLED);
    }

    // ------------------------------------------------------------------ lo demás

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
    public void checkDespawn() {
        if (level().getDifficulty() == Difficulty.PEACEFUL)
            discard();
    }

    @Override
    protected boolean canRide(net.minecraft.world.entity.Entity e) {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return EnjambreRegistro.SON_DOLOR.get();
    }

    @Override
    public float getVoicePitch() {
        return 0.6f + 0.1f * random.nextFloat();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putLong("Casa", casa.asLong());
        t.putInt("Fase", fase());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        casa = BlockPos.of(t.getLong("Casa"));
        entityData.set(FASE, Math.clamp(t.getInt("Fase"), 1, 3));
    }
}
