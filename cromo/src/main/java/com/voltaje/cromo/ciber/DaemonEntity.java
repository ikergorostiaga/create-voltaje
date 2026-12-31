package com.voltaje.cromo.ciber;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El que guarda el núcleo: un ojo enorme metido en una jaula de anillos. Tiene cuatro ataques, y mientras le quede un ancla en pie casi no se le
 * hace daño. A media vida, las anclas vuelven y se pone más nervioso.
 */
public class DaemonEntity extends ProgramaMalo {

    public static final int NADA = 0, RAFAGA = 1, ONDA = 2, RAYO = 3, LLAMADA = 4;
    /** Lo que dura cada ataque, y los primeros ticks son de aviso. */
    public static final int[] DURA = { 0, 44, 62, 100, 40 };
    public static final int AVISO = 20;
    /** Lo que avanza la onda en cada tick. */
    public static final float VELOCIDAD_ONDA = 0.5f;

    private static final EntityDataAccessor<Integer> ATAQUE = SynchedEntityData.defineId(DaemonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> PUNTO = SynchedEntityData.defineId(DaemonEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> ESCUDO = SynchedEntityData.defineId(DaemonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> SUELO = SynchedEntityData.defineId(DaemonEntity.class, EntityDataSerializers.FLOAT);

    private final ServerBossEvent barra = new ServerBossEvent(Component.literal("Daemon"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    private Vec3 casa;
    private int espera = 60, ultimo = NADA, avisado = 0;
    private boolean segunda = false;
    public final List<AnclaEntity> anclas = new ArrayList<>();
    /** Para el dibujo: los ticks que lleva el ataque, contados aquí. */
    public int va = 0, vaDe = NADA;

    public DaemonEntity(EntityType<? extends DaemonEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ATAQUE, NADA);
        b.define(PUNTO, new Vector3f());
        b.define(ESCUDO, 0);
        b.define(SUELO, 0f);
    }

    public int ataque() {
        return entityData.get(ATAQUE);
    }

    /** Donde pega el rayo ahora. */
    public Vec3 punto() {
        return new Vec3(entityData.get(PUNTO));
    }

    public int escudo() {
        return entityData.get(ESCUDO);
    }

    /** Para las escenas de ayuda y las fotos. */
    public void posar(int escudo, int ataque, Vec3 punto, float suelo) {
        entityData.set(ESCUDO, escudo);
        entityData.set(ATAQUE, ataque);
        entityData.set(PUNTO, punto.toVector3f());
        entityData.set(SUELO, suelo);
    }

    public float suelo() {
        return entityData.get(SUELO);
    }

    @Override
    protected double[] vidas() {
        return new double[] { 180, 270, 370, 500 };
    }

    @Override
    protected double[] danos() {
        return new double[] { 5, 6.5, 8, 10 };
    }

    @Override
    public int color() {
        return escudo() > 0 ? 0xB04CFF : 0xFF2A4A;
    }

    /** Se pone en su sitio, con su suelo ahí abajo. */
    public void colocar(Vec3 centro) {
        casa = centro.add(0, 5, 0);
        moveTo(casa.x, casa.y, casa.z, 180, 0);
        entityData.set(SUELO, (float) centro.y);
    }

    /** Levanta las anclas en esos sitios. */
    public void anclar(ServerLevel server, List<net.minecraft.core.BlockPos> sitios) {
        for (net.minecraft.core.BlockPos p : sitios) {
            AnclaEntity a = CromoRegistro.ANCLA.get().create(server);
            if (a == null)
                continue;
            a.preparar(sesion, getNivel());
            a.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0);
            server.addFreshEntity(a);
            server.sendParticles(polvo(0xB04CFF, 1.4f), a.getX(), a.getY() + 1.2, a.getZ(), 30, 0.4, 1, 0.4, 0.1);
            anclas.add(a);
        }
        entityData.set(ESCUDO, anclas.size());
    }

    @Override
    public void travel(Vec3 v) {
        if (isControlledByLocalInstance()) {
            setPos(position().add(getDeltaMovement()));
            setDeltaMovement(getDeltaMovement().scale(0.88));
        }
        calculateEntityAnimation(false);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            if (vaDe != ataque()) {
                vaDe = ataque();
                va = 0;
            } else
                va++;
        }
    }

    private List<Player> cerca() {
        return level().getEntitiesOfClass(Player.class, new AABB(casa, casa).inflate(30, 24, 30), p -> p.isAlive() && !p.isSpectator() && !p.isCreative());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (casa == null)
            colocar(position().add(0, -5, 0));
        ServerLevel server = (ServerLevel) level();
        barra.setProgress(getHealth() / getMaxHealth());
        anclas.removeIf(a -> !a.isAlive());
        if (anclas.size() != escudo()) {
            entityData.set(ESCUDO, anclas.size());
            if (anclas.isEmpty())
                server.playSound(null, blockPosition(), CromoRegistro.SON_DAEMON_ESCUDO.get(), SoundSource.HOSTILE, 2.5f, 1);
        }
        barra.setName(Component.literal(anclas.isEmpty() ? "Daemon" : "Daemon: escudo de " + anclas.size() + (anclas.size() == 1 ? " ancla" : " anclas")));
        barra.setColor(anclas.isEmpty() ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.PURPLE);
        if (avisado > 0)
            avisado--;
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive() || t.distanceToSqr(casa) > 34 * 34) {
            List<Player> l = cerca();
            t = l.isEmpty() ? null : l.get(random.nextInt(l.size()));
            setTarget(t);
        }
        // se mece alrededor de su sitio, sin dejar de mirarte
        Vec3 ir = casa.add(Math.sin(tickCount * 0.021) * 5, Math.sin(tickCount * 0.05) * 1.1 + (ataque() == ONDA && va < AVISO ? 2.5 : 0), Math.cos(tickCount * 0.017) * 4).subtract(position());
        setDeltaMovement(getDeltaMovement().add(ir.scale(0.012)));
        if (t == null) {
            parar();
            if (tickCount % 20 == 0 && getHealth() < getMaxHealth())
                heal(4);
            return;
        }
        Vec3 mira = t.getEyePosition().subtract(getBoundingBox().getCenter());
        setYRot(Mth.approachDegrees(getYRot(), (float) (Mth.atan2(mira.z, mira.x) * Mth.RAD_TO_DEG) - 90, 9));
        setXRot(Mth.approachDegrees(getXRot(), (float) -(Mth.atan2(mira.y, mira.horizontalDistance()) * Mth.RAD_TO_DEG), 6));
        yHeadRot = yBodyRot = getYRot();
        if (!segunda && getHealth() < getMaxHealth() / 2) {
            segunda = true;
            anclar(server, sesion != null ? sesion.plano.anclas() : List.of());
            server.playSound(null, blockPosition(), CromoRegistro.SON_DAEMON.get(), SoundSource.HOSTILE, 3, 0.8f);
            parar();
            espera = 40;
        }
        if (ataque() == NADA) {
            if (--espera <= 0)
                empezar(server, t);
            return;
        }
        va++;
        seguir(server, t);
        if (va >= DURA[ataque()])
            parar();
    }

    private void parar() {
        if (ataque() != NADA)
            espera = segunda ? 22 + random.nextInt(18) : 42 + random.nextInt(26);
        entityData.set(ATAQUE, NADA);
        va = 0;
    }

    /** Para las fotos: que haga ese. */
    public void hacer(int a) {
        entityData.set(ATAQUE, a);
        va = 0;
    }

    private void empezar(ServerLevel server, LivingEntity t) {
        int a = ultimo;
        while (a == ultimo || a == LLAMADA && sesion != null && sesion.vivos.size() > 7)
            a = 1 + random.nextInt(4);
        ultimo = a;
        hacer(a);
        if (a == RAYO)
            entityData.set(PUNTO, new Vector3f((float) (t.getX() + random.nextGaussian() * 3), suelo(), (float) (t.getZ() + random.nextGaussian() * 3)));
        server.playSound(null, blockPosition(), (a == RAYO ? CromoRegistro.SON_DAEMON_CARGA : CromoRegistro.SON_DAEMON).get(), SoundSource.HOSTILE, 2.5f, a == LLAMADA ? 1.3f : 1);
    }

    private void seguir(ServerLevel server, LivingEntity t) {
        float d = (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
        Vec3 ojo = getBoundingBox().getCenter();
        switch (ataque()) {
            case RAFAGA -> {
                if (va >= AVISO && va % (segunda ? 3 : 4) == 0) {
                    Vec3 v = t.getBoundingBox().getCenter().add(t.getDeltaMovement().multiply(8, 0, 8)).subtract(ojo).normalize();
                    for (int i = -1; i <= 1; i++) {
                        Vec3 w = v.yRot(i * 0.16f + (random.nextFloat() - 0.5f) * 0.1f);
                        PulsoEntity.lanzar(server, this, ojo.add(w.scale(2.2)), w.scale(0.95), d * 0.7f, 0xFF3B5C);
                    }
                    server.playSound(null, blockPosition(), CromoRegistro.SON_PULSO.get(), SoundSource.HOSTILE, 1.6f, 0.6f);
                }
            }
            case ONDA -> {
                // un anillo que corre por el suelo: hay que saltarlo
                if (va == AVISO)
                    server.playSound(null, blockPosition(), CromoRegistro.SON_DAEMON_ONDA.get(), SoundSource.HOSTILE, 3, 1);
                if (va >= AVISO) {
                    float r = (va - AVISO) * VELOCIDAD_ONDA;
                    for (Player p : cerca()) {
                        double q = Math.sqrt(Mth.square(p.getX() - getX()) + Mth.square(p.getZ() - getZ()));
                        if (Math.abs(q - r) < 0.75 && p.getY() < suelo() + 0.75 && p.getY() > suelo() - 1.5 && p.hurt(server.damageSources().indirectMagic(this, this), d * 1.2f)) {
                            p.push((p.getX() - getX()) / Math.max(1, q) * 0.7, 0.5, (p.getZ() - getZ()) / Math.max(1, q) * 0.7);
                            p.hurtMarked = true;
                        }
                    }
                }
            }
            case RAYO -> {
                Vec3 p = punto(), ir = new Vec3(t.getX() - p.x, 0, t.getZ() - p.z);
                double paso = segunda ? 0.2 : 0.155;
                if (ir.length() > paso)
                    ir = ir.normalize().scale(paso);
                p = p.add(ir);
                entityData.set(PUNTO, new Vector3f((float) p.x, suelo(), (float) p.z));
                if (va == AVISO)
                    server.playSound(null, blockPosition(), CromoRegistro.SON_DAEMON_RAYO.get(), SoundSource.HOSTILE, 3, 1);
                if (va >= AVISO) {
                    server.sendParticles(polvo(0xFF5030, 1.3f), p.x, p.y + 0.1, p.z, 5, 0.3, 0.1, 0.3, 0.1);
                    if (va % 5 == 0)
                        for (Player j : cerca())
                            if (j.position().distanceToSqr(p) < 1.3 * 1.3 || j.getBoundingBox().inflate(0.3).clip(ojo, p).isPresent())
                                j.hurt(server.damageSources().indirectMagic(this, this), d * 0.8f);
                }
            }
            case LLAMADA -> {
                if (va == AVISO + 6)
                    for (int i = 0; i < (segunda ? 3 : 2) + getNivel() / 2; i++) {
                        double a = random.nextDouble() * Mth.TWO_PI, r = 6 + random.nextDouble() * 5;
                        ProgramaMalo m = (i == 0 && segunda ? CromoRegistro.CENTINELA : CromoRegistro.VIRUS).get().create(server);
                        if (m == null)
                            continue;
                        m.preparar(sesion, getNivel());
                        Vec3 c = casa.add(Math.cos(a) * r, -4.9, Math.sin(a) * r);
                        m.moveTo(c.x, c.y, c.z, 0, 0);
                        m.setTarget(t);
                        server.addFreshEntity(m);
                        server.sendParticles(polvo(m.color(), 1.3f), c.x, c.y + 0.5, c.z, 20, 0.3, 0.5, 0.3, 0.1);
                        if (sesion != null)
                            sesion.vivos.add(m);
                    }
            }
            default -> {
            }
        }
    }

    @Override
    public boolean hurt(DamageSource s, float dano) {
        if (escudo() > 0 && !s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (level() instanceof ServerLevel server && avisado == 0) {
                avisado = 30;
                server.playSound(null, blockPosition(), CromoRegistro.SON_DAEMON_ESCUDO.get(), SoundSource.HOSTILE, 1.4f, 1.6f);
                if (s.getEntity() instanceof Player p)
                    p.displayClientMessage(Component.literal("El escudo lo para. ¡Rompe las anclas moradas!").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            }
            dano *= 0.1f;
        }
        return super.hurt(s, dano);
    }

    @Override
    public void die(DamageSource s) {
        for (AnclaEntity a : anclas)
            a.discard();
        super.die(s);
    }

    /** Este tarda más en deshacerse. */
    @Override
    protected void tickDeath() {
        deathTime++;
        setDeltaMovement(0, -0.02, 0);
        if (level() instanceof ServerLevel server) {
            if (deathTime % 4 == 0) {
                Vec3 c = getBoundingBox().getCenter();
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION, c.x + random.nextGaussian() * 1.6, c.y + random.nextGaussian() * 1.6, c.z + random.nextGaussian() * 1.6, 1, 0, 0, 0, 0);
                server.playSound(null, blockPosition(), CromoRegistro.SON_VIRUS_MUERE.get(), SoundSource.HOSTILE, 2, 0.5f + deathTime * 0.01f);
            }
            if (deathTime >= 60 && !isRemoved()) {
                server.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1.5, getZ(), 1, 0, 0, 0, 0);
                server.sendParticles(polvo(0xFF2A4A, 2), getX(), getY() + 1.7, getZ(), 160, 2.5, 2.5, 2.5, 0.3);
                remove(RemovalReason.KILLED);
            }
        }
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
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double f, double x, double z) {
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }
}
