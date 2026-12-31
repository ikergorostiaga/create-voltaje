package com.voltaje.espacio.europa;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

/**
 * El leviatán, el jefe del mar de Europa: una serpiente de más de veinte bloques. Nada en círculos alrededor de su presa y de pronto
 * embiste con la boca abierta, suelta una descarga eléctrica que recorre el agua o abre un remolino que arrastra hacia sus dientes. Con
 * la mitad de la vida se enfurece y encadena los ataques.
 */
public class LeviatanEntity extends Monster {

    /** Cuántos anillos lleva detrás de la cabeza, y a qué distancia van uno de otro. */
    public static final int ANILLOS = 15;
    public static final double PASO = 1.45;
    private static final int PARTES = 7;
    public static final int NADA = 0, EMBISTE = 1, DESCARGA = 2, REMOLINO = 3;
    /** Los ticks que avisa antes de embestir y antes de la descarga, y lo que dura cada cosa. */
    public static final int AVISO = 22, EMBESTIDA = 40, CARGA = 48, GIRA = 100;
    private static final double LEJOS = 13;
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(LeviatanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FURIA = SynchedEntityData.defineId(LeviatanEntity.class, EntityDataSerializers.BOOLEAN);

    /** Un trozo del cuerpo que se puede golpear. */
    public static class Trozo extends PartEntity<LeviatanEntity> {

        Trozo(LeviatanEntity dueno) {
            super(dueno);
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
        public boolean hurt(DamageSource source, float n) {
            LeviatanEntity l = getParent();
            if (isInvulnerableTo(source))
                return false;
            l.alCuerpo = true;
            boolean dado = l.hurt(source, n * 0.7f);
            l.alCuerpo = false;
            return dado;
        }

        @Override
        public boolean is(Entity e) {
            return this == e || getParent() == e;
        }

        @Override
        public EntityDimensions getDimensions(Pose pose) {
            return EntityDimensions.scalable(1.6f, 1.6f);
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }
    }

    private final Trozo[] trozos = new Trozo[PARTES];
    private boolean alCuerpo = false;
    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_espacio.leviatan"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
    /** Por dónde ha pasado la cabeza, lo más nuevo primero: por ahí va el cuerpo. */
    private final Deque<Vec3> rastro = new ArrayDeque<>();
    private int tiempo = 0, espera = 90, mordisco = 0, solo = 0, seguidas = 0;
    private double vuelta = 0;
    private Vec3 rumbo = new Vec3(0, 0, 1), meta = Vec3.ZERO;
    /** Para dibujarlo en pequeño en Ponder. */
    private float escala = 1;

    public LeviatanEntity(EntityType<? extends LeviatanEntity> tipo, Level level) {
        super(tipo, level);
        for (int i = 0; i < PARTES; i++)
            trozos[i] = new Trozo(this);
        // reserva los números de sus partes, como el dragón
        setId(ENTITY_COUNTER.getAndAdd(PARTES + 1) + 1);
        noPhysics = true;
        setNoGravity(true);
        xpReward = 400;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (trozos != null)
            for (int i = 0; i < trozos.length; i++)
                if (trozos[i] != null)
                    trozos[i].setId(id + i + 1);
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
        return trozos;
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 420).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 15).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 96);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ESTADO, NADA);
        b.define(FURIA, false);
    }

    public int getEstado() {
        return entityData.get(ESTADO);
    }

    public boolean furioso() {
        return entityData.get(FURIA);
    }

    /** Lo que lleva en este estado, en ticks (en cada juego se cuenta aparte). */
    public int tiempo() {
        return tiempo;
    }

    private void pasarA(int estado) {
        entityData.set(ESTADO, estado);
        tiempo = 0;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (ESTADO.equals(dato) && level().isClientSide)
            tiempo = 0;
    }

    public void setEscala(float e) {
        escala = e;
    }

    public float getEscala() {
        return escala;
    }

    // ------------------------------------------------------------------ el cuerpo

    @Override
    public void tick() {
        noPhysics = true;
        super.tick();
        setNoGravity(true);
        tiempo++;
        if (rastro.isEmpty() || rastro.peekFirst().distanceToSqr(position()) > 0.01) {
            rastro.addFirst(position());
            while (rastro.size() > 320)
                rastro.removeLast();
        }
        List<Vec3> cuerpo = cuerpo(PARTES, PASO * 2);
        for (int i = 0; i < PARTES; i++) {
            Vec3 p = cuerpo.get(i);
            trozos[i].xo = trozos[i].xOld = trozos[i].getX();
            trozos[i].yo = trozos[i].yOld = trozos[i].getY();
            trozos[i].zo = trozos[i].zOld = trozos[i].getZ();
            trozos[i].setPos(p.x, p.y + 0.2, p.z);
        }
        if (level().isClientSide)
            dibujar();
    }

    /** Dónde está cada anillo: a lo largo del camino que ha hecho la cabeza. */
    public List<Vec3> cuerpo(int n, double paso) {
        List<Vec3> l = new ArrayList<>(n);
        Vec3 antes = position();
        double falta = paso;
        for (Vec3 p : rastro) {
            double d = antes.distanceTo(p);
            while (d >= falta && l.size() < n && d > 1e-6) {
                antes = antes.lerp(p, falta / d);
                l.add(antes);
                d = antes.distanceTo(p);
                falta = paso;
            }
            falta -= d;
            antes = p;
            if (l.size() >= n)
                break;
        }
        // recién nacido aún no tiene camino: los que faltan, rectos hacia atrás
        Vec3 atras = Vec3.directionFromRotation(0, getYRot()).scale(-paso);
        while (l.size() < n)
            l.add(antes = antes.add(atras));
        return l;
    }

    private void dibujar() {
        if (!isAlive())
            return;
        Vec3 boca = position().add(0, 1, 0).add(getLookAngle().scale(2.4));
        int e = getEstado();
        if (e == DESCARGA && tiempo < CARGA)
            for (Vec3 p : cuerpo(ANILLOS, PASO))
                if (random.nextInt(CARGA) < tiempo)
                    level().addParticle(ParticleTypes.ELECTRIC_SPARK, p.x + random.nextGaussian() * 0.9, p.y + 1 + random.nextGaussian() * 0.9, p.z + random.nextGaussian() * 0.9, 0, 0, 0);
        if (e == REMOLINO)
            // un embudo de burbujas que entra en la boca
            for (int i = 0; i < 14; i++) {
                double d = 3 + random.nextDouble() * 18, a = d * 0.55 - tickCount * 0.35 + (i % 3) * 2.09, r = 0.6 + d * 0.32;
                Vec3 h = getLookAngle(), x = h.cross(new Vec3(0, 1, 0)).normalize(), y = h.cross(x);
                Vec3 p = boca.add(h.scale(d)).add(x.scale(Math.cos(a) * r)).add(y.scale(Math.sin(a) * r)), v = boca.subtract(p).normalize().scale(0.45);
                level().addParticle(ParticleTypes.BUBBLE, true, p.x, p.y, p.z, v.x, v.y, v.z);
            }
        if (e == EMBISTE && tiempo > AVISO)
            for (int i = 0; i < 6; i++)
                level().addParticle(ParticleTypes.BUBBLE, true, boca.x + random.nextGaussian(), boca.y + random.nextGaussian(), boca.z + random.nextGaussian(), 0, 0.02, 0);
    }

    // ------------------------------------------------------------------ lo que hace

    @Override
    public void travel(Vec3 v) {
        // va siempre a la velocidad que le pone pensar(), sin frenos del agua
        if (isControlledByLocalInstance())
            move(MoverType.SELF, getDeltaMovement());
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
        if (!(level() instanceof ServerLevel server) || !isAlive())
            return;
        if (!furioso() && getHealth() < getMaxHealth() / 2) {
            entityData.set(FURIA, true);
            barra.setColor(BossEvent.BossBarColor.RED);
            playSound(EspacioRegistro.SON_LEVIATAN.get(), 5, 0.7f);
            espera = 10;
        }
        LivingEntity t = presa(server);
        if (t == null) {
            pasear(server);
            return;
        }
        solo = 0;
        double k = furioso() ? 1.3 : 1;
        switch (getEstado()) {
            case EMBISTE -> embestir(server, t, k);
            case DESCARGA -> descargar(server, t);
            case REMOLINO -> tragar(server, t);
            default -> rodear(t, k);
        }
        morder(server);
    }

    /** La presa: el jugador más cercano que esté dentro del agua, también en un batiscafo. */
    @Nullable
    private LivingEntity presa(ServerLevel server) {
        if (getTarget() != null && getTarget().isAlive() && !(getTarget() instanceof Player) && distanceToSqr(getTarget()) < 80 * 80)
            return getTarget();
        Player mejor = null;
        double cerca = 96 * 96;
        for (ServerPlayer p : server.players()) {
            double d = p.distanceToSqr(this);
            if (d < cerca && p.isAlive() && !p.isCreative() && !p.isSpectator() && (p.isInWater() || p.getVehicle() != null && p.getVehicle().isInWater())) {
                cerca = d;
                mejor = p;
            }
        }
        return mejor;
    }

    /** Sin nadie a quien perseguir da vueltas, y al rato se vuelve a lo hondo. */
    private void pasear(ServerLevel server) {
        if (getEstado() != NADA)
            pasarA(NADA);
        vuelta += 0.02;
        ir(position().add(Math.cos(vuelta) * 12, Math.sin(vuelta * 0.7) * 2, Math.sin(vuelta) * 12), 0.28, 0.05);
        if (!isPersistenceRequired() && ++solo > 1_500) {
            for (ServerPlayer p : server.players())
                if (p.distanceToSqr(this) < 160 * 160)
                    p.displayClientMessage(Component.literal("El leviatán vuelve a lo hondo").withStyle(ChatFormatting.AQUA), true);
            discard();
        }
    }

    /** Hacia un sitio, girando poco a poco. */
    private void ir(Vec3 a, double rapidez, double giro) {
        double techo = Europa.es(level()) ? Europa.HIELO - 7 : level().getSeaLevel() - 3;
        Vec3 d = new Vec3(a.x, Mth.clamp(a.y, level().getMinBuildHeight() + 14, techo), a.z).subtract(position());
        if (d.lengthSqr() > 1e-4)
            rumbo = rumbo.scale(1 - giro).add(d.normalize().scale(giro));
        if (rumbo.lengthSqr() < 1e-4)
            rumbo = new Vec3(0, 0, 1);
        rumbo = rumbo.normalize();
        setDeltaMovement(rumbo.scale(Mth.lerp(0.15, getDeltaMovement().length(), rapidez)));
        mirar(rumbo);
        hasImpulse = true;
    }

    private void mirar(Vec3 d) {
        setYRot((float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG));
        setXRot((float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG));
        yBodyRot = yHeadRot = getYRot();
    }

    private void rodear(LivingEntity t, double k) {
        vuelta += 0.035 * k;
        Vec3 c = t.position();
        ir(c.add(Math.cos(vuelta) * LEJOS, Math.sin(vuelta * 1.7) * 4, Math.sin(vuelta) * LEJOS), 0.42 * k + Math.min(0.5, distanceTo(t) * 0.006), 0.13);
        if (--espera > 0 || distanceTo(t) > 40)
            return;
        int suerte = random.nextInt(10);
        seguidas = furioso() ? 2 : 1;
        pasarA(suerte < 5 ? EMBISTE : suerte < 8 ? DESCARGA : REMOLINO);
        playSound(suerte >= 5 && suerte < 8 ? EspacioRegistro.SON_LEVIATAN_CARGA.get() : EspacioRegistro.SON_LEVIATAN.get(), 4, 1);
    }

    private void calmarse() {
        pasarA(NADA);
        espera = (furioso() ? 35 : 80) + random.nextInt(40);
        // al volver a rodear sigue desde donde está
        vuelta = Math.atan2(rumbo.z, rumbo.x);
    }

    /** Se frena mirándola con la boca abierta, y sale disparado hacia donde estaba. */
    private void embestir(ServerLevel server, LivingEntity t, double k) {
        if (tiempo < AVISO) {
            ir(t.position(), 0.08, 0.3);
            meta = t.position().add(t.getDeltaMovement().scale(6));
            return;
        }
        if (tiempo == AVISO)
            rumbo = meta.subtract(position()).normalize();
        ir(position().add(rumbo.scale(10)).lerp(t.position(), 0.12), 1.15 * k, 0.05);
        if (tiempo < AVISO + EMBESTIDA)
            return;
        if (--seguidas > 0)
            pasarA(EMBISTE);
        else
            calmarse();
    }

    /** Le recorre una luz de la cabeza a la cola, cada vez más fuerte, y suelta la descarga por el agua. */
    private void descargar(ServerLevel server, LivingEntity t) {
        vuelta += 0.05;
        ir(t.position().add(Math.cos(vuelta) * 7, 0, Math.sin(vuelta) * 7), 0.4, 0.2);
        if (tiempo < CARGA)
            return;
        AABB caja = getBoundingBox();
        for (Vec3 p : cuerpo(ANILLOS, PASO))
            caja = caja.minmax(AABB.ofSize(p, 2, 2, 2));
        List<Vec3> cuerpo = cuerpo(ANILLOS, PASO);
        cuerpo.add(position());
        for (LivingEntity v : server.getEntitiesOfClass(LivingEntity.class, caja.inflate(8), v -> v != this && !(v instanceof Enemy) && v.isAlive() && (v.isInWater() || v.getVehicle() != null && v.getVehicle().isInWater()))) {
            double d = cuerpo.stream().mapToDouble(p -> p.distanceTo(v.position())).min().orElse(99);
            if (d < 8)
                v.hurt(damageSources().mobAttack(this), (float) (furioso() ? 14 : 10) * (float) (1 - d / 14));
        }
        for (Vec3 p : cuerpo)
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 1, p.z, 40, 2.6, 2.6, 2.6, 0.9);
        server.sendParticles(ParticleTypes.FLASH, getX(), getY() + 1, getZ(), 2, 0, 0, 0, 0);
        server.playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_CALAMBRE.get(), SoundSource.HOSTILE, 4, 0.6f);
        calmarse();
    }

    /** Quieto y con la boca abierta, arrastra hacia sí todo lo que nada delante. */
    private void tragar(ServerLevel server, LivingEntity t) {
        Vec3 d = t.position().subtract(position());
        ir(t.position(), d.length() > 16 ? 0.4 : 0.03, 0.22);
        Vec3 boca = position().add(0, 0.8, 0).add(getLookAngle().scale(2.4));
        for (Entity e : server.getEntities(this, getBoundingBox().inflate(24), e -> e.isInWater() && !(e instanceof Enemy) && !(e instanceof PartEntity<?>) && !e.isSpectator() && !e.isPassenger())) {
            Vec3 h = boca.subtract(e.position());
            double lejos = h.length();
            if (lejos > 24 || lejos < 0.5 || h.normalize().dot(getLookAngle()) > -0.3)
                continue;
            Vec3 tira = h.normalize().scale(0.055 + 0.05 * (1 - lejos / 24));
            // al batiscafo lo mueve el juego de su piloto: el empujón le llega como el de los demás
            if (e instanceof BatiscafoEntity b && b.getFirstPassenger() instanceof ServerPlayer p)
                com.voltaje.espacio.red.Red.empujar(p, tira);
            else {
                e.setDeltaMovement(e.getDeltaMovement().add(tira));
                e.hurtMarked = true;
            }
        }
        if (tiempo > GIRA)
            calmarse();
    }

    /** Lo que toca la cabeza se lleva un mordisco. */
    private void morder(ServerLevel server) {
        if (mordisco > 0) {
            mordisco--;
            return;
        }
        boolean fuerte = getEstado() != NADA;
        for (LivingEntity v : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.7).move(getLookAngle().scale(1.2)), v -> v != this && !(v instanceof Enemy) && v.isAlive())) {
            mordisco = 16;
            v.hurt(damageSources().mobAttack(this), fuerte ? 15 : 9);
            v.push(rumbo.x * 0.7, 0.2, rumbo.z * 0.7);
            v.hurtMarked = true;
            playSound(SoundEvents.EVOKER_FANGS_ATTACK, 2, 0.5f);
        }
    }

    // ------------------------------------------------------------------ daño y muerte

    /** Con la boca abierta, lo que le da en la cabeza le duele casi el doble. */
    @Override
    public boolean hurt(DamageSource s, float n) {
        boolean dado = super.hurt(s, !alCuerpo && getEstado() != NADA && n < 1e6f ? n * 1.8f : n);
        // a los jugadores los busca él solo: esto es por los gólems y los robots
        if (dado && s.getEntity() instanceof LivingEntity v && v != this && !(v instanceof Player))
            setTarget(v);
        return dado;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource s) {
        return super.isInvulnerableTo(s) || !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && (s.is(DamageTypeTags.IS_FALL) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypeTags.IS_DROWNING) || s.is(DamageTypeTags.IS_FREEZING)
                || s.is(DamageTypes.HOT_FLOOR));
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (level() instanceof ServerLevel server) {
            playSound(EspacioRegistro.SON_LEVIATAN.get(), 5, 0.5f);
            for (ServerPlayer p : server.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(80)))
                Logro.dar(p, "leviatan");
        }
    }

    /** Tarda en deshacerse: se hunde despacio y se le van apagando los anillos. */
    @Override
    protected void tickDeath() {
        deathTime++;
        setDeltaMovement(0, -0.05, 0);
        if (!(level() instanceof ServerLevel server))
            return;
        if (deathTime % 4 == 0) {
            Vec3 p = cuerpo(ANILLOS, PASO).get(Mth.clamp(deathTime * ANILLOS / 60, 0, ANILLOS - 1));
            server.sendParticles(ParticleTypes.GLOW, p.x, p.y + 1, p.z, 40, 0.8, 0.8, 0.8, 0.1);
            server.sendParticles(ParticleTypes.BUBBLE, p.x, p.y + 1, p.z, 40, 0.8, 0.8, 0.8, 0.3);
            server.playSound(null, p.x, p.y, p.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1, 1.4f);
        }
        if (deathTime >= 60 && !isRemoved())
            remove(RemovalReason.KILLED);
    }

    /** Lo que suelta se queda flotando ahí mismo, y brilla para encontrarlo. */
    @Override
    @Nullable
    public ItemEntity spawnAtLocation(ItemStack s, float y) {
        ItemEntity i = super.spawnAtLocation(s, y);
        if (i != null) {
            i.setNoGravity(true);
            i.setGlowingTag(true);
        }
        return i;
    }

    // ------------------------------------------------------------------ la barra y lo demás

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
    public boolean canChangeDimensions(Level de, Level a) {
        return false;
    }

    @Override
    protected boolean canRide(Entity e) {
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
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 128 * 128;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(ANILLOS * PASO);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Furioso", furioso());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(FURIA, tag.getBoolean("Furioso"));
        if (furioso())
            barra.setColor(BossEvent.BossBarColor.RED);
        // para las pruebas y las fotos: empezar atacando
        if (tag.contains("Ataque"))
            pasarA(Mth.clamp(tag.getInt("Ataque"), NADA, REMOLINO));
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        return EspacioRegistro.SON_LEVIATAN.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 260;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.ELDER_GUARDIAN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ELDER_GUARDIAN_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 3;
    }

    /** Sale en lo hondo, lejos de donde lo llaman pero a la vista del sónar. */
    @Nullable
    public static LeviatanEntity llamar(ServerLevel server, BlockPos desde) {
        for (int i = 0; i < 40; i++) {
            double a = server.random.nextDouble() * Math.PI * 2, d = 30 + server.random.nextInt(14);
            BlockPos p = desde.offset((int) (Math.cos(a) * d), server.random.nextInt(25) - 16, (int) (Math.sin(a) * d));
            if (p.getY() < server.getMinBuildHeight() + 12 || !server.isLoaded(p) || !server.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER) || !server.getFluidState(p.above(3)).is(net.minecraft.tags.FluidTags.WATER)
                    || !server.getFluidState(p.below(3)).is(net.minecraft.tags.FluidTags.WATER))
                continue;
            LeviatanEntity l = EspacioRegistro.LEVIATAN.get().create(server);
            if (l == null)
                return null;
            l.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, (float) (Math.atan2(Math.cos(a), -Math.sin(a)) * Mth.RAD_TO_DEG), 0);
            l.rumbo = Vec3.directionFromRotation(0, l.getYRot());
            server.addFreshEntity(l);
            l.playSound(EspacioRegistro.SON_LEVIATAN.get(), 6, 0.8f);
            return l;
        }
        return null;
    }
}
