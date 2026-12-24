package com.voltaje.defensa.ovni;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.camuflaje.Camuflaje;
import com.voltaje.defensa.cuartel.SoldadoEntity;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.nucleo.Oleadas;
import com.voltaje.defensa.torreta.TorretaBase;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Los platillos de la invasión. El caza da vueltas muy deprisa y dispara plasma a los jugadores, a las torretas y al núcleo.
 * El abductor baja marcianos por su rayo y luego se lleva animales (y a ti te levanta y te suelta): si lo derribas, los
 * devuelve.
 */
public class OvniEntity extends FlyingMob implements Enemy {

    public static final int CAZA = 0, ABDUCTOR = 1;
    public static final int MUERE = 70;
    /** Lo alto que se pone el abductor sobre lo que quiere coger, y lo ancho que es su rayo. */
    private static final double ALTO_RAYO = 7;
    public static final double RADIO_RAYO = 1.6;
    private static final int BODEGA = 3;

    private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(OvniEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RAYO = SynchedEntityData.defineId(OvniEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> TIROS = SynchedEntityData.defineId(OvniEntity.class, EntityDataSerializers.INT);

    private Vec3 vel = Vec3.ZERO;
    @Nullable
    private Vec3 meta;
    private int cambia = 0, espera = 60, rafaga = 0, descanso = 0, sujeto = 0;
    /** Marcianos que aún tiene que bajar. */
    private int tropa = 3;
    private float golpes = 0;
    @Nullable
    private LivingEntity presa;
    @Nullable
    private BlockPos torreta;
    private final List<CompoundTag> bodega = new ArrayList<>();

    /** Solo en el cliente: el giro del aro, lo que se inclina, lo encendido que está el rayo y el último tiro. */
    public float giro, giroAntes, inclinaX, inclinaXAntes, inclinaZ, inclinaZAntes, luzRayo, luzRayoAntes;
    private int tiroEn = -100;
    private double xPrevia, zPrevia;

    public OvniEntity(EntityType<? extends OvniEntity> type, Level level) {
        super(type, level);
        xpReward = 20;
        noPhysics = true;
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 56)
                .add(Attributes.ARMOR, 4)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TIPO, CAZA).define(RAYO, false).define(TIROS, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (dato == TIROS && level().isClientSide && !firstTick)
            tiroEn = tickCount;
    }

    /** Con el huevo sale uno de los dos al azar. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dificultad, MobSpawnType motivo, @Nullable SpawnGroupData grupo) {
        if (motivo == MobSpawnType.SPAWN_EGG) {
            setTipo(level.getRandom().nextBoolean() ? ABDUCTOR : CAZA);
            setPos(getX(), getY() + 5, getZ());
        }
        return super.finalizeSpawn(level, dificultad, motivo, grupo);
    }

    public int getTipo() {
        return entityData.get(TIPO);
    }

    public void setTipo(int tipo) {
        entityData.set(TIPO, tipo);
        var vida = getAttribute(Attributes.MAX_HEALTH);
        if (vida != null && tipo == ABDUCTOR)
            vida.setBaseValue(90);
        setHealth(getMaxHealth());
    }

    public boolean conRayo() {
        return entityData.get(RAYO);
    }

    /** Encendido o apagado, para Ponder y para las fotos. */
    public void demoRayo(boolean si) {
        entityData.set(RAYO, si);
    }

    public float edadTiro(float pt) {
        return tickCount - tiroEn + pt;
    }

    public void demoTiro() {
        tiroEn = tickCount;
    }

    @Nullable
    private NucleoBlockEntity nucleo() {
        if (!getPersistentData().contains(Oleadas.ETIQUETA))
            return null;
        BlockPos p = BlockPos.of(getPersistentData().getLong(Oleadas.ETIQUETA));
        return level().isLoaded(p) && level().getBlockEntity(p) instanceof NucleoBlockEntity n && n.enCurso() ? n : null;
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide)
            cliente();
    }

    private void cliente() {
        giroAntes = giro;
        giro += isDeadOrDying() ? 30 : getTipo() == CAZA ? 11 : 6;
        inclinaXAntes = inclinaX;
        inclinaZAntes = inclinaZ;
        luzRayoAntes = luzRayo;
        luzRayo = Mth.clamp(luzRayo + (conRayo() && isAlive() ? 0.12f : -0.12f), 0, 1);
        double dx = getX() - xPrevia, dz = getZ() - zPrevia;
        xPrevia = getX();
        zPrevia = getZ();
        if (tickCount > 3 && dx * dx + dz * dz < 9) {
            // se inclina hacia donde va, como un disco
            inclinaX += (Mth.clamp((float) dz * 46, -28, 28) - inclinaX) * 0.2f;
            inclinaZ += (Mth.clamp((float) dx * -46, -28, 28) - inclinaZ) * 0.2f;
        }
        if (isDeadOrDying() || getHealth() < getMaxHealth() * 0.4f && random.nextInt(3) == 0)
            level().addParticle(ParticleTypes.LARGE_SMOKE, getX() + random.nextGaussian() * 0.6, getY() + 0.8, getZ() + random.nextGaussian() * 0.6, 0, 0.04, 0);
        if (conRayo() && isAlive())
            for (int i = 0; i < 2; i++) {
                double a = random.nextDouble() * Math.PI * 2, r = RADIO_RAYO * Math.sqrt(random.nextDouble());
                level().addParticle(ParticleTypes.GLOW, getX() + Math.cos(a) * r, getY() - 1 - random.nextDouble() * ALTO_RAYO, getZ() + Math.sin(a) * r, 0, 0.12, 0);
            }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel server = (ServerLevel) level();
        NucleoBlockEntity n = nucleo();
        if (descanso > 0)
            descanso--;
        if (getTipo() == ABDUCTOR)
            abductor(server, n);
        else
            caza(server, n);
        // FlyingMob frena un poco cada tick: aquí manda la velocidad propia
        setDeltaMovement(vel);
        setYRot(getYRot() + 1);
        yBodyRot = yHeadRot = getYRot();
    }

    /** Vuela hacia ese punto, acelerando poco a poco y frenando al llegar. */
    private void ir(Vec3 a, double rapidez, double agarre) {
        Vec3 d = a.subtract(position());
        double l = d.length();
        Vec3 quiere = l < 0.05 ? Vec3.ZERO : d.scale(Math.min(rapidez, l * 0.12) / l);
        vel = vel.lerp(quiere, agarre);
    }

    private double suelo(ServerLevel server, double x, double z) {
        return server.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
    }

    private boolean vale(LivingEntity e) {
        return e.isAlive() && (e instanceof Player p ? !p.isCreative() && !p.isSpectator() && !Camuflaje.oculto(p) : e instanceof SoldadoEntity);
    }

    // ------------------------------------------------------------------ el caza

    private void caza(ServerLevel server, @Nullable NucleoBlockEntity n) {
        if (tickCount % 60 == 1 || presa != null && !vale(presa)) {
            // casi siempre va a por alguien; a veces, a por una torreta o al núcleo
            presa = random.nextInt(5) < 3 || n == null ? cercano(server, 44) : null;
            torreta = presa == null || random.nextInt(4) == 0 ? torretaCerca(server) : null;
        }
        Vec3 blanco = torreta != null ? torreta.getCenter() : presa != null ? presa.getBoundingBox().getCenter() : n != null ? n.getBlockPos().getCenter() : null;
        Vec3 centro = blanco != null ? blanco : n != null ? n.getBlockPos().getCenter() : position();
        if (meta == null || --cambia <= 0 || meta.distanceToSqr(position()) < 4) {
            cambia = 30 + random.nextInt(35);
            double a = Math.atan2(getZ() - centro.z, getX() - centro.x) + (random.nextBoolean() ? 1 : -1) * (0.7 + random.nextDouble() * 1.3), r = 8 + random.nextDouble() * 9;
            double x = centro.x + Math.cos(a) * r, z = centro.z + Math.sin(a) * r;
            meta = new Vec3(x, Math.max(centro.y + 6, suelo(server, x, z) + 4) + random.nextDouble() * 6, z);
        }
        ir(meta, 0.72, 0.11);
        if (blanco == null || blanco.distanceToSqr(position()) > 34 * 34)
            return;
        if (--espera > 0)
            return;
        Vec3 boca = position().add(0, 0.1, 0);
        double lejos = blanco.distanceTo(boca);
        Vec3 donde = presa != null && torreta == null ? blanco.add(presa.getDeltaMovement().multiply(1, 0, 1).scale(lejos / 1.7 * 0.7)) : blanco;
        double abre = 0.028 * lejos;
        donde = donde.add(random.nextGaussian() * abre, random.nextGaussian() * abre * 0.5, random.nextGaussian() * abre);
        PlasmaEntity.lanzar(server, this, boca.add(donde.subtract(boca).normalize().scale(1.5)), donde, 1.6, 5, 0, false);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_PLASMA.get(), SoundSource.HOSTILE, 1.8f, 0.9f + random.nextFloat() * 0.1f);
        entityData.set(TIROS, entityData.get(TIROS) + 1);
        espera = ++rafaga % 4 == 0 ? 34 + random.nextInt(26) : 4;
    }

    @Nullable
    private LivingEntity cercano(ServerLevel server, double radio) {
        LivingEntity mejor = null;
        double d = radio * radio;
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(radio), this::vale))
            if (e.distanceToSqr(this) < d) {
                mejor = e;
                d = e.distanceToSqr(this);
            }
        return mejor;
    }

    @Nullable
    private BlockPos torretaCerca(ServerLevel server) {
        BlockPos mejor = null;
        double d = 34 * 34;
        int cx = SectionPos.blockToSectionCoord(getX()), cz = SectionPos.blockToSectionCoord(getZ());
        for (int x = cx - 2; x <= cx + 2; x++)
            for (int z = cz - 2; z <= cz + 2; z++) {
                LevelChunk c = server.getChunkSource().getChunkNow(x, z);
                if (c == null)
                    continue;
                for (BlockEntity be : c.getBlockEntities().values())
                    if (be instanceof TorretaBase t && !t.saboteada() && t.estaEncendida() && be.getBlockPos().getCenter().distanceToSqr(position()) < d) {
                        mejor = be.getBlockPos();
                        d = mejor.getCenter().distanceToSqr(position());
                    }
            }
        return mejor;
    }

    // ------------------------------------------------------------------ el abductor

    private void rayo(boolean si) {
        if (si != conRayo()) {
            entityData.set(RAYO, si);
            if (si)
                level().playSound(null, getX(), getY() - 3, getZ(), DefensaRegistro.SON_TRACTOR.get(), SoundSource.HOSTILE, 2.5f, 1f);
        }
    }

    private void abductor(ServerLevel server, @Nullable NucleoBlockEntity n) {
        if (tropa > 0) {
            bajarTropa(server, n);
            return;
        }
        if (presa != null && (!presa.isAlive() || presa.level() != level() || !apetece(presa) || presa.distanceToSqr(this) > 48 * 48))
            soltar();
        if (presa == null && descanso == 0 && tickCount % 20 == 0)
            presa = buscarPresa(server);
        if (presa == null) {
            rayo(n != null && descanso == 0 && sobre(n.getBlockPos().getCenter()));
            Vec3 c = n != null ? n.getBlockPos().getCenter() : null;
            if (c == null) {
                // sin nada que hacer, se queda flotando
                ir(new Vec3(getX(), suelo(server, getX(), getZ()) + 9 + Math.sin(tickCount * 0.05), getZ()), 0.3, 0.08);
                return;
            }
            // chupa la energía del núcleo desde arriba
            ir(new Vec3(c.x, Math.max(c.y + ALTO_RAYO, suelo(server, c.x, c.z) + 3), c.z), 0.36, 0.08);
            if (conRayo() && tickCount % 30 == 0)
                n.danar(2);
            return;
        }
        Vec3 c = presa.position();
        boolean encima = c.subtract(position()).horizontalDistance() < RADIO_RAYO && getY() > c.y;
        if (!conRayo()) {
            ir(new Vec3(c.x, Math.max(c.y + ALTO_RAYO, suelo(server, getX(), getZ()) + 3), c.z), 0.42, 0.1);
            if (encima && getY() - c.y < ALTO_RAYO + 3 && presa.level().canSeeSky(presa.blockPosition().above())) {
                rayo(true);
                golpes = 0;
                sujeto = 0;
            }
            return;
        }
        ir(new Vec3(getX(), getY(), getZ()), 0.1, 0.2);
        sujeto++;
        if (!encima && sujeto > 10 || sujeto > 130 || golpes > getMaxHealth() * 0.2f) {
            soltar();
            return;
        }
        levantar(server);
    }

    /** Lo sube por el rayo. A los animales se los queda; a los demás les da un calambre y los suelta. */
    private void levantar(ServerLevel server) {
        double falta = getY() - 1.4 - presa.getEyeY();
        presa.fallDistance = 0;
        if (presa instanceof Player) {
            // con levitación sube suave en su juego y el servidor no cree que vuela con trampas
            presa.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 6, falta > 0.6 ? 3 : 0, true, false, false));
            Vec3 v = presa.getDeltaMovement();
            presa.setDeltaMovement((getX() - presa.getX()) * 0.18, Math.max(v.y, 0.06), (getZ() - presa.getZ()) * 0.18);
        } else
            presa.setDeltaMovement((getX() - presa.getX()) * 0.2, falta > 0.4 ? 0.17 : 0.04, (getZ() - presa.getZ()) * 0.2);
        presa.hurtMarked = true;
        if (sujeto == 12 && presa instanceof ServerPlayer j)
            DefensaLogros.dar(j, "abducido");
        if (falta > 0.8)
            return;
        if (presa instanceof Animal a) {
            CompoundTag t = new CompoundTag();
            if (a.saveAsPassenger(t)) {
                bodega.add(t);
                a.discard();
                server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_ABDUCIDO.get(), SoundSource.HOSTILE, 2f, 1f);
                server.sendParticles(ParticleTypes.GLOW, getX(), getY() - 1.2, getZ(), 24, 0.6, 0.3, 0.6, 0.1);
            }
            soltar();
        } else if (sujeto > 60) {
            presa.hurt(damageSources().source(Danos.DISPARO, this), 4);
            soltar();
        }
    }

    private void soltar() {
        rayo(false);
        presa = null;
        descanso = 70 + random.nextInt(60);
    }

    private boolean apetece(LivingEntity e) {
        if (e instanceof Animal a)
            return bodega.size() < BODEGA && a.isAlive() && !a.hasCustomName() && !a.isLeashed() && !a.isVehicle() && !a.isPassenger()
                    && !(a instanceof TamableAnimal t && t.isTame()) && !(a instanceof net.minecraft.world.entity.animal.horse.AbstractHorse h && h.isTamed());
        return vale(e) && !e.isPassenger();
    }

    @Nullable
    private LivingEntity buscarPresa(ServerLevel server) {
        LivingEntity mejor = null;
        double d = 36 * 36;
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(36, 24, 36), this::apetece)) {
            // solo coge a los que están al aire libre
            double x = e.distanceToSqr(this) * (0.6 + random.nextDouble() * 0.8);
            if (x < d && server.canSeeSky(e.blockPosition().above())) {
                mejor = e;
                d = x;
            }
        }
        return mejor;
    }

    private boolean sobre(Vec3 c) {
        return c.subtract(position()).horizontalDistance() < 1.2 && getY() - c.y < ALTO_RAYO + 3;
    }

    /** Lo primero que hace: baja a sus marcianos en un claro cerca del núcleo. */
    private void bajarTropa(ServerLevel server, @Nullable NucleoBlockEntity n) {
        if (meta == null) {
            Vec3 c = n != null ? n.getBlockPos().getCenter() : position();
            for (int i = 0; i < 16; i++) {
                double a = random.nextDouble() * Math.PI * 2, r = n == null ? random.nextDouble() * 6 : 9 + random.nextDouble() * 10;
                double x = Mth.floor(c.x + Math.cos(a) * r) + 0.5, z = Mth.floor(c.z + Math.sin(a) * r) + 0.5, y = suelo(server, x, z);
                if (server.getFluidState(BlockPos.containing(x, y - 1, z)).isEmpty() && (n == null || Math.abs(y - c.y) < 12)) {
                    meta = new Vec3(x, y + ALTO_RAYO, z);
                    break;
                }
            }
            if (meta == null) {
                tropa = 0;
                return;
            }
        }
        ir(meta, 0.62, 0.09);
        if (meta.distanceToSqr(position()) > 1.2)
            return;
        rayo(true);
        if (++sujeto % 22 != 0)
            return;
        MarcianoEntity m = DefensaRegistro.MARCIANO.get().create(server);
        if (m != null) {
            m.moveTo(getX() + random.nextGaussian() * 0.3, getY() - 1.9, getZ() + random.nextGaussian() * 0.3, random.nextFloat() * 360, 0);
            m.setPersistenceRequired();
            m.setCanPickUpLoot(false);
            if (n != null)
                m.getPersistentData().putLong(Oleadas.ETIQUETA, n.getBlockPos().asLong());
            if (server.addFreshEntity(m)) {
                m.abrirParacaidas();
                if (n != null)
                    n.refuerzo(m);
            }
        }
        if (--tropa == 0) {
            sujeto = 0;
            descanso = 40;
            rayo(false);
        }
    }

    /** Sin marcianos que bajar (para las pruebas y para los que lanza la nave nodriza). */
    public void sinTropa() {
        tropa = 0;
    }

    /** Los animales que se había llevado vuelven, estén donde estén. */
    private void devolver(ServerLevel server) {
        for (CompoundTag t : bodega) {
            Optional<Entity> e = EntityType.create(t, server);
            if (e.isEmpty())
                continue;
            e.get().moveTo(getX() + random.nextGaussian() * 0.5, getY(), getZ() + random.nextGaussian() * 0.5, random.nextFloat() * 360, 0);
            server.addFreshEntity(e.get());
            // caen despacio, que no tienen culpa
            if (e.get() instanceof LivingEntity vivo)
                vivo.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false, false));
        }
        bodega.clear();
    }

    // ------------------------------------------------------------------ daño y caída

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // entre ellos no se hacen nada
        if (source.getEntity() instanceof Enemy && !(source.getEntity() instanceof Player))
            return false;
        boolean dado = super.hurt(source, amount);
        if (dado)
            golpes += amount;
        return dado;
    }

    /** Cae dando vueltas y echando humo, y estalla contra el suelo (sin romper nada). */
    @Override
    protected void tickDeath() {
        ++deathTime;
        vel = new Vec3(vel.x * 0.98, Math.max(-0.9, vel.y - 0.035), vel.z * 0.98);
        setDeltaMovement(vel);
        if (!(level() instanceof ServerLevel server))
            return;
        if (deathTime == 1) {
            rayo(false);
            devolver(server);
        }
        if (deathTime % 9 == 4)
            Danos.particulas(server, ParticleTypes.EXPLOSION, position().add(random.nextGaussian() * 0.7, 0.5, random.nextGaussian() * 0.7), 1, 0, 0);
        if (deathTime < MUERE && getY() > suelo(server, getX(), getZ()) + 0.2)
            return;
        Danos.efectoExplosion(server, position().add(0, 0.4, 0), 1.2f);
        Danos.particulas(server, ParticleTypes.GLOW, position().add(0, 0.6, 0), 40, 0.9, 0.4);
        Danos.particulas(server, ParticleTypes.FLAME, position().add(0, 0.4, 0), 24, 0.6, 0.08);
        for (ServerPlayer p : server.getPlayers(x -> x.distanceToSqr(this) < 96 * 96))
            DefensaLogros.dar(p, "ovni");
        remove(RemovalReason.KILLED);
    }

    @Override
    public void remove(RemovalReason r) {
        if (r != RemovalReason.UNLOADED_TO_CHUNK && r != RemovalReason.UNLOADED_WITH_PLAYER && level() instanceof ServerLevel server && !bodega.isEmpty())
            devolver(server);
        super.remove(r);
    }

    // ------------------------------------------------------------------

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity e) {
    }

    @Override
    public boolean isInWall() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return conRayo() || luzRayo > 0 ? getBoundingBox().inflate(1.5).expandTowards(0, -ALTO_RAYO - 6, 0) : getBoundingBox().inflate(1.5);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 160 * 160;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DefensaRegistro.SON_OVNI.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 60;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.COPPER_BULB_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DefensaRegistro.SON_OVNI_CAE.get();
    }

    @Override
    protected float getSoundVolume() {
        return 2.2f;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Tipo", getTipo());
        tag.putInt("Tropa", tropa);
        ListTag l = new ListTag();
        l.addAll(bodega);
        tag.put("Bodega", l);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Tipo") && tag.getInt("Tipo") != getTipo()) {
            float vida = getHealth();
            setTipo(tag.getInt("Tipo"));
            if (tag.contains("Health"))
                setHealth(vida);
        }
        if (tag.contains("Tropa"))
            tropa = tag.getInt("Tropa");
        bodega.clear();
        for (Tag t : tag.getList("Bodega", Tag.TAG_COMPOUND))
            bodega.add((CompoundTag) t);
    }
}
