package com.voltaje.defensa.dron;

import java.util.Comparator;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Dron centinela: da vueltas alrededor de su hangar, dispara un láser a los enemigos que ve y vuelve solo a cargarse. Los
 * enemigos no pueden derribarlo; su límite es la batería.
 */
public class DronCentinelaEntity extends Entity {

    public static final int POSADO = 0, PATRULLA = 1, ATAQUE = 2, VUELTA = 3;
    public static final int BATERIA = 24_000;
    /** Volar gasta 10 FE por tick; cada disparo, 100. Así una carga da para unos dos minutos. */
    private static final int FE_VUELO = 10, FE_DISPARO = 100;
    private static final int RADIO_PATRULLA = 14, RADIO_ATAQUE = 26;
    private static final double RAPIDO = 0.42, PASEO = 0.24;

    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(DronCentinelaEntity.class, EntityDataSerializers.INT);
    /** A quién dispara (su id), o -1. */
    private static final EntityDataAccessor<Integer> OBJETIVO = SynchedEntityData.defineId(DronCentinelaEntity.class, EntityDataSerializers.INT);
    /** Cambia con cada disparo, para que el cliente dibuje el láser. */
    private static final EntityDataAccessor<Integer> DISPAROS = SynchedEntityData.defineId(DronCentinelaEntity.class, EntityDataSerializers.INT);

    private BlockPos casa = BlockPos.ZERO;
    private int bateria = 0, espera = 0, sinCasa = 0;
    private double angulo = 0;

    /** Solo en el cliente: cuándo disparó por última vez, y el movimiento suave. */
    private int disparoEn = -100;
    private int pasos = 0;
    private double metaX, metaY, metaZ;
    private float metaGiro;

    public DronCentinelaEntity(EntityType<? extends DronCentinelaEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    void nacer(BlockPos casa, Vec3 pista) {
        this.casa = casa.immutable();
        setPos(pista);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ESTADO, POSADO);
        builder.define(OBJETIVO, -1);
        builder.define(DISPAROS, 0);
    }

    public int getEstado() {
        return entityData.get(ESTADO);
    }

    int getBateria() {
        return bateria;
    }

    void cargar(int fe) {
        bateria = Math.min(BATERIA, bateria + fe);
    }

    @Nullable
    public Entity getObjetivo() {
        int id = entityData.get(OBJETIVO);
        return id < 0 ? null : level().getEntity(id);
    }

    public int getDisparoEn() {
        return disparoEn;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (dato == DISPAROS && level().isClientSide)
            disparoEn = tickCount;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            suave();
            return;
        }
        ServerLevel server = (ServerLevel) level();
        if (!server.isLoaded(casa))
            return;
        HangarDronBlockEntity h = server.getBlockEntity(casa) instanceof HangarDronBlockEntity x && x.esMio(this) ? x : null;
        if (h == null) {
            // sin hangar (o si el hangar ya tiene otro dron) se apaga
            if (++sinCasa > 5) {
                server.sendParticles(ParticleTypes.POOF, getX(), getY(), getZ(), 10, 0.2, 0.2, 0.2, 0.02);
                discard();
            }
            return;
        }
        sinCasa = 0;
        if (espera > 0)
            espera--;
        int estado = getEstado();
        Vec3 pista = h.pista();
        if (estado == POSADO) {
            setPos(pista);
            setDeltaMovement(Vec3.ZERO);
            LivingEntity e = tickCount % 10 == 0 ? buscar(server) : null;
            // sale con la batería llena; si hay enemigos, con media le basta
            if (h.patrullar() && (bateria >= BATERIA * 0.95 || e != null && bateria >= BATERIA / 2)) {
                entityData.set(ESTADO, PATRULLA);
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.NEUTRAL, 0.5f, 1.8f);
            }
            return;
        }
        bateria = Math.max(0, bateria - FE_VUELO);
        if (tickCount % 30 == 0)
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.BEE_LOOP, SoundSource.NEUTRAL, 0.25f, 1.7f);
        if (estado != VUELTA && (bateria < BATERIA / 6 || !h.patrullar())) {
            estado = VUELTA;
            entityData.set(ESTADO, VUELTA);
            entityData.set(OBJETIVO, -1);
        }
        if (estado == VUELTA) {
            // vuelve por arriba y baja recto a la pista
            double lejos = pista.subtract(position()).horizontalDistance();
            Vec3 meta = lejos > 0.6 ? new Vec3(pista.x, Math.max(altura(server, getX(), getZ()), pista.y + 3), pista.z) : pista;
            volar(meta, lejos > 0.6 ? RAPIDO : 0.16);
            if (position().distanceToSqr(pista) < 0.02) {
                setPos(pista);
                entityData.set(ESTADO, POSADO);
            }
            return;
        }
        if (tickCount % 10 == 0) {
            LivingEntity e = getObjetivo() instanceof LivingEntity x && valido(x) ? x : buscar(server);
            entityData.set(OBJETIVO, e == null ? -1 : e.getId());
            entityData.set(ESTADO, e == null ? PATRULLA : ATAQUE);
        }
        if (getObjetivo() instanceof LivingEntity e && e.isAlive()) {
            atacar(server, e, h);
            return;
        }
        // da vueltas alrededor del hangar
        angulo += 0.02;
        double x = pista.x + Math.cos(angulo) * RADIO_PATRULLA, z = pista.z + Math.sin(angulo) * RADIO_PATRULLA;
        volar(new Vec3(x, altura(server, x, z) + Math.sin(tickCount * 0.05) * 0.4, z), PASEO + 0.12);
    }

    private void atacar(ServerLevel server, LivingEntity e, HangarDronBlockEntity h) {
        // se queda a unos bloques, por encima y dando vueltas a su alrededor
        angulo += 0.03;
        Vec3 c = e.getBoundingBox().getCenter();
        double x = c.x + Math.cos(angulo) * 6, z = c.z + Math.sin(angulo) * 6;
        volar(new Vec3(x, Math.max(c.y + 3.5, altura(server, x, z) - 2), z), RAPIDO);
        mirar(c);
        if (espera > 0 || !ve(e))
            return;
        espera = 10;
        bateria = Math.max(0, bateria - FE_DISPARO);
        Danos.golpear(server, e, 4, h.getDueno());
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 4, 0.15, 0.2, 0.15, 0.1);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_DRON.get(), SoundSource.NEUTRAL, 0.6f, 0.95f + random.nextFloat() * 0.1f);
        entityData.set(DISPAROS, entityData.get(DISPAROS) + 1);
    }

    /** A qué altura vuela en ese sitio: unos bloques por encima de lo que haya. */
    private double altura(ServerLevel server, double x, double z) {
        double suelo = server.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
        // que no se vaya a las nubes si pasa junto a una montaña o una torre
        return Math.min(suelo + 5, casa.getY() + 24);
    }

    private void volar(Vec3 meta, double rapidez) {
        Vec3 d = meta.subtract(position());
        double l = d.length();
        Vec3 quiere = l < 1e-3 ? Vec3.ZERO : d.scale(Math.min(rapidez, l * 0.25 + 0.02) / l);
        // acelera y frena poco a poco
        Vec3 v = getDeltaMovement().scale(0.8).add(quiere.scale(0.2));
        if (l < 0.3)
            v = d.scale(0.5);
        Vec3 sitio = position().add(v);
        // no se mete donde el mundo está parado: se quedaría allí colgado
        if (level() instanceof ServerLevel server && !server.isPositionEntityTicking(BlockPos.containing(sitio.add(v.scale(20))))) {
            setDeltaMovement(Vec3.ZERO);
            return;
        }
        setDeltaMovement(v);
        setPos(sitio);
        if (v.horizontalDistanceSqr() > 1e-3)
            setYRot((float) Math.toDegrees(Math.atan2(-v.x, v.z)));
    }

    private void mirar(Vec3 c) {
        Vec3 d = c.subtract(position());
        setYRot((float) Math.toDegrees(Math.atan2(-d.x, d.z)));
    }

    private boolean valido(LivingEntity e) {
        return e.isAlive() && e instanceof Enemy && !e.isInvulnerable() && !(e instanceof NeutralMob n && !n.isAngry())
                && e.distanceToSqr(casa.getCenter()) < RADIO_ATAQUE * RADIO_ATAQUE;
    }

    private boolean ve(LivingEntity e) {
        return level().clip(new ClipContext(position(), e.getBoundingBox().getCenter(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    /** El más cercano al hangar que esté al aire libre (no baja a las cuevas). */
    @Nullable
    private LivingEntity buscar(ServerLevel server) {
        return server.getEntitiesOfClass(LivingEntity.class, new AABB(casa).inflate(RADIO_ATAQUE), e -> valido(e)
                && e.getY() + e.getBbHeight() + 4 > server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, e.getBlockX(), e.getBlockZ()))
                .stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(casa.getCenter()))).orElse(null);
    }

    // ------------------------------------------------------------------ movimiento suave en el cliente

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int n) {
        metaX = x;
        metaY = y;
        metaZ = z;
        metaGiro = yaw;
        pasos = 3;
    }

    private void suave() {
        if (pasos <= 0)
            return;
        double f = 1.0 / pasos;
        setPos(getX() + (metaX - getX()) * f, getY() + (metaY - getY()) * f, getZ() + (metaZ - getZ()) * f);
        setYRot(getYRot() + net.minecraft.util.Mth.wrapDegrees(metaGiro - getYRot()) * (float) f);
        pasos--;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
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
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 128 * 128;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        casa = BlockPos.of(tag.getLong("Casa"));
        bateria = tag.getInt("Bateria");
        entityData.set(ESTADO, tag.getInt("Estado"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putLong("Casa", casa.asLong());
        tag.putInt("Bateria", bateria);
        tag.putInt("Estado", getEstado());
    }
}
