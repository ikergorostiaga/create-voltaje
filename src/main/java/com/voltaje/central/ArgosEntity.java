package com.voltaje.central;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * Argos, el robot que guarda la central abandonada: un cuerpo con el reactor dentro sobre cuatro patas. Duerme hasta que alguien
 * enciende la consola. Su blindaje lo para casi todo, pero cada ataque lo calienta: a tope de calor se cae y abre el núcleo, y ahí
 * sí le duele. Las válvulas de refrigerante de la sala lo hacen caer antes. A media vida empieza el protocolo final.
 */
public class ArgosEntity extends Monster {

    /** Los modelos están hechos a la mitad. */
    public static final float ESCALA = 2;
    public static final int DORMIDO = 0, DESPIERTA = 1, ANDA = 2, ONDA = 3, MISILES = 4, BARRIDO = 5, GARRA = 6, ABIERTO = 7;
    public static final int DESPERTAR = 90, GOLPE = 18, FIN_ONDA = 56, CARGA = 30, FIN_BARRIDO = 88, FIN_MISILES = 52, ZARPA = 11, FIN_GARRA = 26, EN_EL_SUELO = 170;
    public static final int MUERE = 90;
    /** Lo que avanza la onda del golpe cada tick, y lo que baja el cuerpo al dormir o al caerse. */
    public static final double CORRE_ONDA = 0.5, BAJA = 1.9;
    private static final double ALCANCE = 40;
    private static final byte TIEMBLA = 71, VAPOR = 72;

    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(ArgosEntity.class, EntityDataSerializers.INT);
    /** De 0 a 100. */
    private static final EntityDataAccessor<Float> CALOR = SynchedEntityData.defineId(ArgosEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> FINAL = SynchedEntityData.defineId(ArgosEntity.class, EntityDataSerializers.BOOLEAN);
    /** Donde acaba el láser. */
    private static final EntityDataAccessor<Vector3f> DIANA = SynchedEntityData.defineId(ArgosEntity.class, EntityDataSerializers.VECTOR3);

    /** Una zona del cuerpo a la que se le puede dar. */
    public static class Parte extends PartEntity<ArgosEntity> {

        private final EntityDimensions medida;
        private final Vec3 sitio;
        private final boolean baja;

        Parte(ArgosEntity dueno, float ancho, float alto, Vec3 sitio, boolean baja) {
            super(dueno);
            medida = EntityDimensions.scalable(ancho, alto);
            this.sitio = sitio;
            this.baja = baja;
            refreshDimensions();
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
        }

        @Override
        protected void readAdditionalSaveData(CompoundTag tag) {
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag tag) {
        }

        @Override
        public boolean isPickable() {
            return getParent().isAlive();
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            return !isInvulnerableTo(source) && getParent().danar(this, source, amount);
        }

        @Override
        public boolean is(Entity e) {
            return this == e || getParent() == e;
        }

        @Override
        public EntityDimensions getDimensions(Pose pose) {
            return medida == null ? super.getDimensions(pose) : medida;
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }
    }

    /** Un pie: se queda clavado donde pisa hasta que el cuerpo se aleja. Solo existe en el juego de cada uno, para dibujarlo. */
    public static final class Pie {
        public Vec3 ahora, antes;
        private Vec3 desde, hasta;
        private int paso = -1;
    }

    /** Lo que dura un paso y dónde descansa cada pie (delante izquierda, detrás izquierda, detrás derecha, delante derecha). */
    private static final int DURA_PASO = 7;
    public static final double[][] REPOSO = { { 3.5, 3.1 }, { 3.5, -3.1 }, { -3.5, -3.1 }, { -3.5, 3.1 } };

    private final Parte nucleo;
    private final Parte[] partes;
    public final Pie[] pies = { new Pie(), new Pie(), new Pie(), new Pie() };
    private final ServerBossEvent barra = new ServerBossEvent(Component.literal("Argos"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    private final ServerBossEvent termometro = new ServerBossEvent(Component.literal("Temperatura del núcleo"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
    private final Set<ServerPlayer> mirones = new HashSet<>();

    /** Ticks que lleva en lo que está haciendo (cada juego cuenta los suyos). */
    private int tiempo = 0;
    private int descanso = 40, ultimo = 0, aviso = 0, solo = 0, rodeo = 0;
    private float angulo, sentido = 1, lejosRayo = 10;
    private boolean vuelta = false;
    private Vec3 centroOnda = Vec3.ZERO;
    private final Set<Integer> tocados = new HashSet<>();
    @Nullable
    private LivingEntity blanco;
    @Nullable
    private BlockPos consola;

    /** Para dibujarlo: cuánto está agachado y cuánto se le ha abierto el núcleo. */
    public float baja = 1, bajaAntes = 1, abre, abreAntes;
    private float escala = 1;

    public ArgosEntity(EntityType<? extends ArgosEntity> type, Level level) {
        super(type, level);
        nucleo = new Parte(this, 1.8f, 1.8f, new Vec3(0, 4.2, 1.35), true);
        List<Parte> l = new ArrayList<>(List.of(nucleo, new Parte(this, 2.1f, 1.7f, new Vec3(0, 6.2, 0.7), true), new Parte(this, 3f, 2.6f, new Vec3(0, 3.7, -0.5), true),
                new Parte(this, 3.7f, 1.4f, new Vec3(0, 2.4, 0), true), new Parte(this, 1.4f, 2.6f, new Vec3(2.5, 3.4, 0.9), true), new Parte(this, 1.4f, 2.6f, new Vec3(-2.5, 3.4, 0.9), true)));
        for (double[] r : REPOSO)
            l.add(new Parte(this, 1.2f, 2.9f, new Vec3(r[0] * 0.85, 0, r[1] * 0.85), false));
        partes = l.toArray(Parte[]::new);
        // reserva los números de sus partes, como el dragón
        setId(ENTITY_COUNTER.getAndAdd(partes.length + 1) + 1);
        xpReward = 400;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (partes != null)
            for (int i = 0; i < partes.length; i++)
                partes[i].setId(id + i + 1);
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        setId(packet.getId());
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return partes;
    }

    /** A él entero no se le puede apuntar: se apunta a sus partes. */
    @Override
    public boolean isPickable() {
        return false;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 420)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.ATTACK_DAMAGE, 14)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.STEP_HEIGHT, 1.1)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ESTADO, DORMIDO).define(CALOR, 0f).define(FINAL, false).define(DIANA, new Vector3f());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (dato == ESTADO && level().isClientSide)
            tiempo = 0;
    }

    public int getEstado() {
        return entityData.get(ESTADO);
    }

    public float tiempo(float pt) {
        return tiempo + pt;
    }

    public float getCalor() {
        return entityData.get(CALOR);
    }

    public boolean protocoloFinal() {
        return entityData.get(FINAL);
    }

    public Vec3 getDiana() {
        return new Vec3(entityData.get(DIANA));
    }

    public float getEscala() {
        return escala;
    }

    /** En pequeño y haciendo una sola cosa, como sale en Ponder. */
    public void posar(float escala, int estado, float calor) {
        this.escala = escala;
        entityData.set(ESTADO, estado);
        entityData.set(CALOR, calor);
    }

    /** Todo lo lleva {@link #pensar}. */
    @Override
    protected void registerGoals() {
    }

    // ------------------------------------------------------------------ el cuerpo

    /** De las medidas del cuerpo a la posición en el mundo. */
    private Vec3 aqui(double x, double y, double z) {
        return position().add(new Vec3(x, y, z).yRot(-yBodyRot * Mth.DEG_TO_RAD));
    }

    private boolean agachado() {
        int e = getEstado();
        return e == DORMIDO || e == ABIERTO || isDeadOrDying() || e == DESPIERTA && tiempo < DESPERTAR * 0.45;
    }

    /** De dónde sale el láser. */
    public Vec3 ojo() {
        return aqui(0, 7 - BAJA * baja, 1.8);
    }

    @Override
    public void tick() {
        super.tick();
        tiempo++;
        bajaAntes = baja;
        abreAntes = abre;
        baja += ((agachado() ? 1 : 0) - baja) * (getEstado() == DESPIERTA ? 0.07f : 0.2f);
        abre += ((getEstado() == ABIERTO || isDeadOrDying() ? 1 : 0) - abre) * 0.2f;
        for (Parte p : partes) {
            p.xo = p.xOld = p.getX();
            p.yo = p.yOld = p.getY();
            p.zo = p.zOld = p.getZ();
            Vec3 v = aqui(p.sitio.x, p.sitio.y - (p.baja ? BAJA * baja : 0), p.sitio.z);
            p.setPos(v.x, v.y, v.z);
        }
        if (level().isClientSide) {
            caminar();
            if (isAlive())
                humo();
        }
    }

    /** Cada pie se queda donde está y da un paso cuando el cuerpo se le aleja; nunca levanta dos seguidos. */
    private void caminar() {
        Vec3 va = new Vec3(getX() - xo, 0, getZ() - zo);
        for (int i = 0; i < 4; i++) {
            Pie p = pies[i];
            Vec3 aqui = aqui(REPOSO[i][0], 0, REPOSO[i][1]);
            if (p.ahora == null || p.ahora.distanceToSqr(aqui) > 49) {
                p.ahora = p.antes = aqui;
                p.paso = -1;
                continue;
            }
            p.antes = p.ahora;
            if (p.paso >= 0) {
                float f = ++p.paso / (float) DURA_PASO, s = f * f * (3 - 2 * f);
                p.ahora = p.desde.lerp(p.hasta, s).add(0, Mth.sin(Mth.PI * f) * 1.2, 0);
                if (p.paso >= DURA_PASO) {
                    p.ahora = p.hasta;
                    p.paso = -1;
                    BlockState st = level().getBlockState(BlockPos.containing(p.ahora.add(0, -0.4, 0)));
                    if (!st.isAir())
                        for (int k = 0; k < 7; k++)
                            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), p.ahora.x + random.nextGaussian() * 0.4, p.ahora.y + 0.1, p.ahora.z + random.nextGaussian() * 0.4, 0, 0.1, 0);
                    if (escala == 1) {
                        level().playLocalSound(p.ahora.x, p.ahora.y, p.ahora.z, VoltajeSonidos.ARGOS_PASO.get(), SoundSource.HOSTILE, 0.9f, 0.9f + random.nextFloat() * 0.2f, false);
                        com.voltaje.client.Temblor.sumar(p.ahora, 0.2f, 5, 18);
                    }
                }
                continue;
            }
            double lejos = p.ahora.subtract(aqui).multiply(1, 0, 1).length() + Math.abs(p.ahora.y - aqui.y);
            boolean quietos = pies[(i + 1) % 4].paso < 0 && pies[(i + 3) % 4].paso < 0;
            if (lejos > 0.9 && quietos || lejos > 2.6) {
                p.paso = 0;
                p.desde = p.ahora;
                Vec3 h = aqui.add(va.scale(7));
                BlockHitResult s = level().clip(new ClipContext(h.add(0, 1.4, 0), h.add(0, -2.2, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
                p.hasta = s.getType() == HitResult.Type.MISS ? h : s.getLocation();
            }
        }
    }

    /** Humo por las chimeneas según lo caliente que esté, y chispas del núcleo abierto. */
    private void humo() {
        float c = getCalor() / 100;
        if (getEstado() == DORMIDO || escala != 1)
            return;
        for (int s = -1; s <= 1; s += 2)
            if (random.nextFloat() < 0.15f + c * 0.8f) {
                Vec3 p = aqui(1.05 * s, 7 - BAJA * baja, -1.5);
                level().addParticle(c > 0.6f ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 0, 0.06 + 0.05 * c, 0);
                if (c > 0.75f)
                    level().addParticle(ParticleTypes.FLAME, p.x, p.y, p.z, random.nextGaussian() * 0.03, 0.12, random.nextGaussian() * 0.03);
            }
        if (abre > 0.5f) {
            Vec3 p = nucleo.getBoundingBox().getCenter();
            level().addParticle(random.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.ELECTRIC_SPARK, p.x + random.nextGaussian() * 0.6, p.y + random.nextGaussian() * 0.6, p.z + random.nextGaussian() * 0.6, 0, 0.08, 0);
        }
        if (getEstado() == BARRIDO && tiempo < CARGA)
            for (int i = 0; i < 4; i++) {
                Vec3 o = ojo(), r = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(2.6);
                level().addParticle(ParticleTypes.ELECTRIC_SPARK, o.x + r.x, o.y + r.y, o.z + r.z, -r.x * 0.12, -r.y * 0.12, -r.z * 0.12);
            }
    }

    // ------------------------------------------------------------------ pensar

    private boolean vale(LivingEntity e) {
        return e.isAlive() && e.level() == level() && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
        termometro.setProgress(getEstado() == ABIERTO ? Math.max(0, 1 - tiempo / (float) EN_EL_SUELO) : Mth.clamp(getCalor() / 100, 0, 1));
        pensar((ServerLevel) level());
    }

    private void cambiar(int estado) {
        entityData.set(ESTADO, estado);
        tiempo = 0;
    }

    /** La consola de la sala lo enciende. */
    public boolean despertar(@Nullable BlockPos consola) {
        if (getEstado() != DORMIDO || isDeadOrDying())
            return false;
        this.consola = consola;
        cambiar(DESPIERTA);
        solo = 0;
        level().playSound(null, blockPosition(), VoltajeSonidos.ARGOS.get(), SoundSource.HOSTILE, 4f, 0.8f);
        for (ServerPlayer p : mirones)
            ensenar(p);
        return true;
    }

    private void ensenar(ServerPlayer p) {
        barra.addPlayer(p);
        termometro.addPlayer(p);
    }

    private void calentar(float c) {
        entityData.set(CALOR, Mth.clamp(getCalor() + c, 0, 100));
    }

    /** Un chorro de refrigerante encima de un reactor al rojo: se le para todo de golpe. */
    public boolean choqueTermico() {
        int e = getEstado();
        if (e == DORMIDO || e == DESPIERTA || e == ABIERTO || isDeadOrDying())
            return false;
        caer();
        return true;
    }

    private void caer() {
        entityData.set(CALOR, 100f);
        cambiar(ABIERTO);
        if (level() instanceof ServerLevel s) {
            s.broadcastEntityEvent(this, VAPOR);
            s.playSound(null, blockPosition(), VoltajeSonidos.ARGOS.get(), SoundSource.HOSTILE, 4f, 0.55f);
            s.playSound(null, blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 3f, 0.6f);
        }
        termometro.setName(Component.literal("¡Núcleo abierto!"));
        termometro.setColor(BossEvent.BossBarColor.GREEN);
        decir("¡Se ha recalentado! ¡Dale al núcleo!", ChatFormatting.GREEN);
    }

    private void levantarse(ServerLevel s) {
        termometro.setName(Component.literal("Temperatura del núcleo"));
        termometro.setColor(BossEvent.BossBarColor.YELLOW);
        entityData.set(CALOR, 0f);
        // al cerrarse suelta de golpe todo el vapor: mejor no estar pegado
        s.broadcastEntityEvent(this, VAPOR);
        s.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 2f, 0.7f);
        for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(3.4), x -> !(x instanceof Enemy) && x.isAlive())) {
            Vec3 f = e.position().subtract(position()).multiply(1, 0, 1).normalize();
            e.hurt(damageSources().mobAttack(this), 5);
            e.setDeltaMovement(f.x * 1.3, 0.55, f.z * 1.3);
            e.hurtMarked = true;
        }
        descansar();
    }

    private void decir(String t, ChatFormatting color) {
        for (ServerPlayer p : mirones)
            p.displayClientMessage(Component.literal(t).withStyle(color), true);
    }

    private void descansar() {
        cambiar(ANDA);
        descanso = protocoloFinal() ? 16 + random.nextInt(14) : 38 + random.nextInt(24);
        if (getCalor() >= 100)
            caer();
    }

    private void pensar(ServerLevel s) {
        int estado = getEstado();
        if (estado == DORMIDO)
            return;
        if (aviso > 0)
            aviso--;
        if (tickCount % 10 == 0 || blanco != null && !vale(blanco)) {
            blanco = null;
            double cerca = ALCANCE * ALCANCE;
            for (ServerPlayer p : s.players())
                if (vale(p) && p.distanceToSqr(this) < cerca && Math.abs(p.getY() - getY()) < 14) {
                    cerca = p.distanceToSqr(this);
                    blanco = p;
                }
            // sin jugadores a la vista, la toma con sus golems y sus mascotas
            if (blanco == null)
                for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(20, 6, 20), x -> (x instanceof IronGolem || x instanceof OwnableEntity o && o.getOwnerUUID() != null) && vale(x)))
                    if (e.distanceToSqr(this) < cerca) {
                        cerca = e.distanceToSqr(this);
                        blanco = e;
                    }
        }
        // si se queda solo, se va reparando
        solo = blanco == null ? solo + 1 : 0;
        if (solo > 300 && tickCount % 20 == 0)
            heal(4);
        if (blanco != null && estado != DESPIERTA)
            getLookControl().setLookAt(blanco, 8, 40);
        if (!protocoloFinal() && getHealth() < getMaxHealth() / 2 && estado == ANDA)
            protocolo(s);
        switch (estado) {
            case DESPIERTA -> {
                if (tiempo == DESPERTAR - 28) {
                    s.playSound(null, blockPosition(), VoltajeSonidos.ARGOS.get(), SoundSource.HOSTILE, 5f, 1f);
                    s.broadcastEntityEvent(this, TIEMBLA);
                }
                if (tiempo >= DESPERTAR)
                    descansar();
            }
            case ANDA -> andar(s);
            case ONDA -> onda(s);
            case MISILES -> {
                int n = protocoloFinal() ? 9 : 6;
                if (tiempo >= 12 && tiempo < 12 + n * 4 && tiempo % 4 == 0)
                    misil(s, (tiempo - 12) / 4);
                if (tiempo >= FIN_MISILES)
                    descansar();
            }
            case BARRIDO -> barrer(s);
            case GARRA -> {
                if (tiempo == ZARPA)
                    zarpazo(s);
                if (tiempo >= FIN_GARRA)
                    descansar();
            }
            default -> {
                if (tiempo % 12 == 0)
                    s.playSound(null, blockPosition(), VoltajeSonidos.GEIGER.get(), SoundSource.HOSTILE, 2f, 1.2f);
                if (tiempo == EN_EL_SUELO - 24)
                    decir("¡Se está cerrando, apártate!", ChatFormatting.RED);
                if (tiempo >= EN_EL_SUELO)
                    levantarse(s);
            }
        }
    }

    private void protocolo(ServerLevel s) {
        entityData.set(FINAL, true);
        barra.setColor(BossEvent.BossBarColor.PURPLE);
        barra.setName(Component.literal("Argos: protocolo final"));
        s.playSound(null, blockPosition(), VoltajeSonidos.ALARMA.get(), SoundSource.HOSTILE, 4f, 1f);
        s.playSound(null, blockPosition(), VoltajeSonidos.ARGOS.get(), SoundSource.HOSTILE, 5f, 1.2f);
        decir("PROTOCOLO FINAL ACTIVADO", ChatFormatting.DARK_RED);
        for (int i = 0; i < 3; i++) {
            RodadorEntity r = CentralRegistro.RODADOR.get().create(s);
            if (r == null)
                continue;
            Vec3 p = aqui((i - 1) * 3, 0.2, -3.4);
            if (!s.noCollision(r.getType().getSpawnAABB(p.x, p.y, p.z)))
                p = position().add((i - 1) * 1.4, 0.2, 0);
            r.moveTo(p.x, p.y, p.z, getYRot(), 0);
            r.finalizeSpawn(s, s.getCurrentDifficultyAt(blockPosition()), MobSpawnType.MOB_SUMMONED, null);
            s.addFreshEntity(r);
            s.sendParticles(ParticleTypes.POOF, p.x, p.y + 0.5, p.z, 14, 0.4, 0.4, 0.4, 0.05);
        }
    }

    private void andar(ServerLevel s) {
        // en el protocolo final va soltando nubes radiactivas
        if (protocoloFinal() && tickCount % 90 == 0)
            Central.nube(s, aqui(0, 0.1, -2), 2.6f, 140, this);
        if (blanco == null)
            return;
        Vec3 d = blanco.position().subtract(position()).multiply(1, 0, 1);
        double lejos = d.length();
        if (rodeo > 0)
            rodeo--;
        else if (horizontalCollision)
            rodeo = 26;
        if (lejos > 4.6) {
            Vec3 h = (rodeo > 0 ? d.yRot((getId() & 1) == 0 ? 1.3f : -1.3f) : d).normalize().scale(4);
            getMoveControl().setWantedPosition(getX() + h.x, getY(), getZ() + h.z, protocoloFinal() ? 1.3 : 1);
        }
        if (--descanso > 0)
            return;
        if (lejos < 5.4 && ultimo != GARRA && random.nextInt(3) > 0)
            ultimo = GARRA;
        else {
            int nuevo;
            do
                nuevo = ONDA + random.nextInt(3);
            while (nuevo == ultimo);
            ultimo = nuevo;
        }
        vuelta = false;
        cambiar(ultimo);
        if (ultimo == BARRIDO)
            apuntar(s);
    }

    // ------------------------------------------------------------------ lo que hace

    /** Se levanta de manos y las clava: un anillo que corre por el suelo. Saltando a tiempo, no hace nada. */
    private void onda(ServerLevel s) {
        if (tiempo == GOLPE) {
            centroOnda = aqui(0, 0, 3.1);
            tocados.clear();
            s.broadcastEntityEvent(this, TIEMBLA);
            s.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 3f, 0.55f);
            s.playSound(null, blockPosition(), VoltajeSonidos.ARGOS_PASO.get(), SoundSource.HOSTILE, 4f, 0.6f);
            calentar(24);
        }
        if (tiempo > GOLPE) {
            double r = (tiempo - GOLPE) * CORRE_ONDA;
            BlockState st = s.getBlockState(BlockPos.containing(centroOnda.x, centroOnda.y - 0.5, centroOnda.z));
            BlockParticleOption polvo = new BlockParticleOption(ParticleTypes.BLOCK, st.isAir() ? Blocks.STONE.defaultBlockState() : st);
            for (int a = 0; a < 20; a++) {
                double g = (a + tiempo % 2 * 0.5) * Math.PI / 10;
                particulas(s, polvo, centroOnda.add(Math.cos(g) * r, 0.15, Math.sin(g) * r), 3, 0.15, 0.1);
            }
            for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(centroOnda, r * 2 + 3, 5, r * 2 + 3), x -> !(x instanceof Enemy) && x.isAlive())) {
                double d = e.position().subtract(centroOnda).horizontalDistance();
                if (Math.abs(d - r) > 0.8 || e.getY() > centroOnda.y + 0.5 || e.getY() < centroOnda.y - 2 || !tocados.add(e.getId()))
                    continue;
                Vec3 f = e.position().subtract(centroOnda).multiply(1, 0, 1).normalize();
                e.hurt(damageSources().mobAttack(this), 11);
                e.setDeltaMovement(f.x * 0.6, 0.6, f.z * 0.6);
                e.hurtMarked = true;
            }
        }
        if (tiempo >= FIN_ONDA)
            descansar();
    }

    private void misil(ServerLevel s, int i) {
        Vec3 boca = aqui((i % 3 - 1) * 0.55, 6.6 - BAJA * baja, -1.1 - (i / 3 % 2) * 0.5);
        MisilArgosEntity m = new MisilArgosEntity(CentralRegistro.MISIL.get(), s);
        m.setPos(boca);
        m.lanzar(this, blanco, new Vec3(random.nextGaussian() * 0.12, 0.62, random.nextGaussian() * 0.12), i * 2);
        s.addFreshEntity(m);
        particulas(s, ParticleTypes.CAMPFIRE_COSY_SMOKE, boca, 6, 0.2, 0.03);
        s.playSound(null, boca.x, boca.y, boca.z, SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.HOSTILE, 3f, 0.6f + i * 0.04f);
        calentar(3.4f);
    }

    /** Elige por dónde empieza a barrer: por un lado del que tiene delante. */
    private void apuntar(ServerLevel s) {
        Vec3 d = blanco == null ? aqui(0, 0, 10).subtract(position()) : blanco.position().subtract(position());
        angulo = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        sentido = random.nextBoolean() ? 1 : -1;
        lejosRayo = (float) Mth.clamp(d.horizontalDistance(), 6, 18);
        entityData.set(DIANA, enSuelo(angulo - 65 * sentido).toVector3f());
        s.playSound(null, blockPosition(), VoltajeSonidos.ARGOS_RAYO.get(), SoundSource.HOSTILE, 4f, 1f);
    }

    private Vec3 enSuelo(float grados) {
        float g = grados * Mth.DEG_TO_RAD;
        return position().add(-Mth.sin(g) * lejosRayo, 0.35, Mth.cos(g) * lejosRayo);
    }

    /** El láser del ojo recorre el suelo de lado a lado: hay que ponerse detrás de una columna o pegarse a él. */
    private void barrer(ServerLevel s) {
        int empieza = vuelta ? 8 : CARGA;
        float f = Mth.clamp((tiempo - empieza) / (float) (FIN_BARRIDO - CARGA - 6), 0, 1);
        float g = angulo + sentido * (-65 + 130 * f);
        setYRot(Mth.approachDegrees(getYRot(), g, 6));
        yBodyRot = getYRot();
        // si el blanco se aleja o se acerca, lo sigue, pero despacio
        if (blanco != null)
            lejosRayo += (float) Mth.clamp(Mth.clamp(blanco.position().subtract(position()).horizontalDistance(), 5, 20) - lejosRayo, -0.09, 0.09);
        Vec3 suelo = enSuelo(g), ojo = ojo(), dir = suelo.subtract(ojo).normalize();
        BlockHitResult b = s.clip(new ClipContext(ojo, ojo.add(dir.scale(40)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 fin = b.getLocation();
        entityData.set(DIANA, fin.toVector3f());
        if (tiempo < empieza)
            return;
        if (tiempo % 2 == 0)
            calentar(0.9f);
        for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, new AABB(ojo, fin).inflate(1), x -> !(x instanceof Enemy) && x.isAlive()))
            if (tiempo % 4 == 0 && e.getBoundingBox().inflate(0.45).clip(ojo, fin.add(dir)).isPresent()) {
                e.invulnerableTime = 0;
                e.hurt(damageSources().mobAttack(this), 6);
                e.igniteForSeconds(3);
            }
        particulas(s, ParticleTypes.LAVA, fin, 2, 0.15, 0);
        particulas(s, ParticleTypes.LARGE_SMOKE, fin, 3, 0.2, 0.03);
        particulas(s, ParticleTypes.FLAME, fin, 4, 0.25, 0.05);
        if (tiempo - empieza < FIN_BARRIDO - CARGA)
            return;
        // en el protocolo final barre también de vuelta
        if (protocoloFinal() && !vuelta && getCalor() < 100) {
            vuelta = true;
            sentido = -sentido;
            tiempo = 0;
            cambiar(BARRIDO);
            s.playSound(null, blockPosition(), VoltajeSonidos.ARGOS_RAYO.get(), SoundSource.HOSTILE, 4f, 1.4f);
        } else
            descansar();
    }

    private void zarpazo(ServerLevel s) {
        Vec3 c = aqui(0, 1, 3.6);
        calentar(12);
        s.playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 3f, 0.5f);
        particulas(s, ParticleTypes.SWEEP_ATTACK, c, 6, 1.2, 0);
        for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, 6.4, 5, 6.4), x -> !(x instanceof Enemy) && x.isAlive() && x.distanceToSqr(c) < 13)) {
            Vec3 f = e.position().subtract(position()).multiply(1, 0, 1).normalize();
            e.hurt(damageSources().mobAttack(this), 13);
            e.setDeltaMovement(f.x * 1.2, 0.45, f.z * 1.2);
            e.hurtMarked = true;
        }
    }

    private static void particulas(ServerLevel s, ParticleOptions p, Vec3 c, int n, double r, double v) {
        for (ServerPlayer j : s.players())
            if (j.distanceToSqr(c) < 80 * 80)
                s.sendParticles(j, p, true, c.x, c.y, c.z, n, r, r, r, v);
    }

    // ------------------------------------------------------------------ daño

    /** Lo que le llega sin decir en qué parte: explosiones, torretas... */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return danar(null, source, amount);
    }

    private boolean danar(@Nullable Parte p, DamageSource s, float a) {
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return super.hurt(s, a);
        if (!(level() instanceof ServerLevel server) || isDeadOrDying() || isInvulnerableTo(s))
            return false;
        int e = getEstado();
        if (e == DORMIDO || e == DESPIERTA) {
            if (e == DORMIDO && s.getEntity() instanceof ServerPlayer j && aviso-- <= 0) {
                aviso = 3;
                j.displayClientMessage(Component.literal("Está apagado: se enciende desde la consola de la sala").withStyle(ChatFormatting.GOLD), true);
            }
            return false;
        }
        float k = e == ABIERTO ? p == nucleo ? 1.7f : p == null ? 1 : 0.6f : 0.3f;
        if (e == ABIERTO && p == nucleo)
            particulas(server, ParticleTypes.LAVA, nucleo.getBoundingBox().getCenter(), 4, 0.4, 0);
        else if (e != ABIERTO && p != null) {
            server.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.8f, 0.6f);
            if (s.getEntity() instanceof ServerPlayer j && aviso == 0) {
                aviso = 120;
                j.displayClientMessage(Component.literal("El blindaje lo para casi todo: espera a que se recaliente o abre una válvula cuando esté cerca").withStyle(ChatFormatting.GOLD), true);
            }
        }
        return super.hurt(s, a * k);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH) || source.getEntity() instanceof ArgosEntity
                || source.getEntity() instanceof RodadorEntity;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel s)
            for (ServerPlayer p : s.players())
                if (p.distanceToSqr(this) < 48 * 48)
                    com.voltaje.Logros.dar(p, "argos");
        if (level() instanceof ServerLevel s && consola != null && s.getBlockEntity(consola) instanceof ConsolaCentralBlockEntity c)
            c.vencido();
    }

    /** Se queda clavado, le van reventando cosas y al final explota el núcleo. */
    @Override
    protected void tickDeath() {
        ++deathTime;
        if (!(level() instanceof ServerLevel s))
            return;
        if (deathTime % 6 == 0 && deathTime < MUERE - 10) {
            Vec3 c = partes[random.nextInt(partes.length)].getBoundingBox().getCenter();
            particulas(s, ParticleTypes.EXPLOSION, c, 2, 0.4, 0);
            particulas(s, ParticleTypes.LAVA, c, 6, 0.3, 0);
            s.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6f, 0.9f + random.nextFloat() * 0.4f);
        }
        if (deathTime == MUERE - 30)
            s.playSound(null, blockPosition(), VoltajeSonidos.ARGOS.get(), SoundSource.HOSTILE, 5f, 0.45f);
        if (deathTime >= MUERE) {
            particulas(s, ParticleTypes.EXPLOSION_EMITTER, position().add(0, 3, 0), 3, 1.5, 0);
            particulas(s, ParticleTypes.FLASH, position().add(0, 3, 0), 2, 0.5, 0);
            particulas(s, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, position().add(0, 2, 0), 30, 1.6, 0.05);
            s.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 5f, 0.5f);
            s.broadcastEntityEvent(this, TIEMBLA);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == TIEMBLA)
            com.voltaje.client.Temblor.sumar(position(), 1.6f, 16, 44);
        else if (id == VAPOR) {
            for (int i = 0; i < 70; i++) {
                double g = random.nextDouble() * Math.PI * 2, v = 0.15 + random.nextDouble() * 0.35;
                level().addParticle(i % 3 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.CLOUD, getX() + Math.cos(g) * 1.6, getY() + 1 + random.nextDouble() * 4, getZ() + Math.sin(g) * 1.6, Math.cos(g) * v, 0.05, Math.sin(g) * v);
            }
        } else
            super.handleEntityEvent(id);
    }

    // ------------------------------------------------------------------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Despierto", getEstado() != DORMIDO);
        tag.putFloat("Calor", getCalor());
        tag.putBoolean("Abierto", getEstado() == ABIERTO);
        tag.putBoolean("Final", protocoloFinal());
        if (consola != null)
            tag.putLong("Consola", consola.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ESTADO, tag.getBoolean("Despierto") ? ANDA : DORMIDO);
        entityData.set(CALOR, tag.getFloat("Calor"));
        entityData.set(FINAL, tag.getBoolean("Final"));
        // /data merge entity ... {Haz:5} le manda hacer un ataque (no se guarda)
        if (tag.contains("Haz") && level() instanceof ServerLevel s) {
            cambiar(Mth.clamp(tag.getInt("Haz"), DORMIDO, ABIERTO));
            if (getEstado() == BARRIDO)
                apuntar(s);
        }
        consola = tag.contains("Consola") ? BlockPos.of(tag.getLong("Consola")) : null;
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        mirones.add(p);
        if (getEstado() != DORMIDO)
            ensenar(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        mirones.remove(p);
        barra.removePlayer(p);
        termometro.removePlayer(p);
    }

    @Override
    public void jumpFromGround() {
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 160 * 160;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        AABB c = getBoundingBox().inflate(4);
        return switch (getEstado()) {
            case BARRIDO -> c.minmax(new AABB(getDiana(), getDiana()));
            case ONDA -> c.inflate(18, 0, 18);
            default -> c;
        };
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return getEstado() == DORMIDO ? null : VoltajeSonidos.ARGOS.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return VoltajeSonidos.ARGOS.get();
    }

    @Override
    protected float getSoundVolume() {
        return 2.5f;
    }

    @Override
    public float getVoicePitch() {
        return 0.6f;
    }
}
