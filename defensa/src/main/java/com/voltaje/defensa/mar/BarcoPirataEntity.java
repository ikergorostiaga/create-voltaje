package com.voltaje.defensa.mar;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.camuflaje.Camuflaje;
import com.voltaje.defensa.cuartel.SoldadoEntity;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.nucleo.Oleadas;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.entity.PartEntity;

/**
 * Los barcos de la noche pirata: la balandra, rápida y con tres cañones por banda, y el galeón, el jefe, con seis. Navegan solos
 * alrededor de lo que atacan, se ponen de costado para soltar la andanada y lanzan a los piratas por los aires. Al hundirse sueltan
 * sus cofres.
 */
public class BarcoPirataEntity extends Mob implements Enemy, Estela.Barco {

    /** Lo que cambia de un barco al otro. */
    public record Clase(boolean galeon, double[] canones, double canonX, double canonY, float maxima, float giro, double cerca, double lejos, int recarga, float dano, float proa, float popa,
            float manga, double mastil, double[][] trozos) {
    }

    public static final Clase BALANDRA = new Clase(false, new double[] { -1.6, 0, 1.6 }, 1.12, 1.98, 0.3f, 1.7f, 14, 25, 100, 7, 5.2f, 5.2f, 1.4f, 10,
            new double[][] { { 2.6, 3, 0, 3.4 }, { 3, 3.2, 0, -3.4 } });
    public static final Clase GALEON = new Clase(true, new double[] { -5.6, -3.2, -1.6, 0, 1.6, 3.2 }, 2.3, 2.55, 0.2f, 0.9f, 20, 34, 120, 9, 9.2f, 9.2f, 2.3f, 15,
            new double[][] { { 4.4, 5, 0, 4.6 }, { 3, 5.2, 0.2, 8 }, { 5, 5.4, 0, -4.4 }, { 4.6, 6.4, 0.2, -8 } });

    public static final double CALADO = 1;
    /** Ticks que tarda en irse al fondo. */
    public static final int HUNDE = 120;
    private static final double ALCANCE = 58, GRAVEDAD = 0.05;

    private static final EntityDataAccessor<Integer> CANONAZOS = SynchedEntityData.defineId(BarcoPirataEntity.class, EntityDataSerializers.INT);

    private final Clase clase;
    private final Trozo<?>[] trozos;
    @Nullable
    private final ServerBossEvent barra;

    private float velocidad, timon, rumbo;
    private double vy;
    private int recarga = 60, andanada = 0, lado = 1, vuelta = 1, tripulacion, proximoPirata = 80, choqueEn = -100, golpeEn;
    private boolean capitan = false;
    @Nullable
    private Entity objetivo, golpeDe;

    /** Solo en el cliente. */
    private final int[] canonazoEn;
    private final Estela estela = new Estela();
    public float balanceo, balanceoAntes, cabeceo, cabeceoAntes;
    private float yawAntes, balanceoV;

    public BarcoPirataEntity(EntityType<? extends BarcoPirataEntity> type, Level level) {
        super(type, level);
        clase = type == DefensaRegistro.GALEON.get() ? GALEON : BALANDRA;
        trozos = new Trozo<?>[clase.trozos.length];
        for (int i = 0; i < trozos.length; i++)
            trozos[i] = new Trozo<>(this, clase.trozos[i][0], clase.trozos[i][1], clase.trozos[i][2], clase.trozos[i][3]);
        canonazoEn = new int[clase.canones.length * 2];
        java.util.Arrays.fill(canonazoEn, -1000);
        barra = clase.galeon ? new ServerBossEvent(Component.translatable("entity.voltaje_defensa.galeon_pirata"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10) : null;
        tripulacion = clase.galeon ? 6 : 2;
        xpReward = clase.galeon ? 200 : 40;
        setNoGravity(true);
        setId(ENTITY_COUNTER.getAndAdd(trozos.length + 1) + 1);
    }

    public static AttributeSupplier.Builder atributos(boolean galeon) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, galeon ? 700 : 150)
                .add(Attributes.ARMOR, galeon ? 6 : 2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    public Clase clase() {
        return clase;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (trozos != null)
            for (int i = 0; i < trozos.length; i++)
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

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CANONAZOS, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (dato == CANONAZOS && level().isClientSide && !firstTick) {
            int i = entityData.get(CANONAZOS) & 15;
            if (i < canonazoEn.length)
                canonazoEn[i] = tickCount;
            // el retroceso tumba el barco hacia el otro lado
            balanceoV += (i % 2 == 0 ? -1 : 1) * (clase.galeon ? 0.12f : 0.22f);
        }
    }

    /** Con el huevo aparece a flote, si hay agua. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dificultad, MobSpawnType motivo, @Nullable SpawnGroupData grupo) {
        double agua = Mar.superficie(level(), getX(), getY() + 1, getZ());
        if (!Double.isNaN(agua))
            setPos(getX(), agua - CALADO, getZ());
        rumbo = getYRot();
        return super.finalizeSpawn(level, dificultad, motivo, grupo);
    }

    @Nullable
    private NucleoBlockEntity nucleo() {
        if (!getPersistentData().contains(Oleadas.ETIQUETA))
            return null;
        BlockPos p = BlockPos.of(getPersistentData().getLong(Oleadas.ETIQUETA));
        return level().isLoaded(p) && level().getBlockEntity(p) instanceof NucleoBlockEntity n && n.enCurso() ? n : null;
    }

    // ------------------------------------------------------------------ navegar

    @Override
    public void travel(Vec3 v) {
        // se mueve en navegar()
    }

    @Override
    public void tick() {
        super.tick();
        for (Trozo<?> t : trozos)
            t.colocar();
        if (level().isClientSide)
            verNavegar();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel server = (ServerLevel) level();
        if (barra != null)
            barra.setProgress(getHealth() / getMaxHealth());
        NucleoBlockEntity n = nucleo();
        if (tickCount % 20 == 1 || objetivo != null && !vale(objetivo))
            objetivo = buscar(server);
        Vec3 a = objetivo != null ? objetivo.position() : n != null ? n.getBlockPos().getCenter() : null;
        if (tickCount % 8 == 0 || tickCount < 3)
            rumbo = elegirRumbo(a);
        navegar(a != null || tickCount % 400 < 200);
        embestir(server);
        if (a != null)
            canones(server, n, a);
        piratas(server, n, a);
        yBodyRot = yHeadRot = getYRot();
    }

    /** Prueba varios rumbos y se queda con el que tiene mar por delante y le deja a buena distancia y de costado. */
    private float elegirRumbo(@Nullable Vec3 a) {
        float ideal = getYRot() + (a == null ? 12 : 0);
        if (a != null) {
            double dx = a.x - getX(), dz = a.z - getZ(), d = Math.sqrt(dx * dx + dz * dz);
            float hacia = (float) Math.toDegrees(Math.atan2(-dx, dz));
            // lejos, se acerca; a tiro, da vueltas alrededor; demasiado cerca, se abre
            double abre = d > clase.lejos + 14 ? 15 : d > clase.lejos ? 55 : d < clase.cerca ? 125 : 90;
            ideal = hacia + (float) abre * vuelta;
        }
        float mejor = getYRot();
        double nota = -1e9;
        int techo = Mth.floor(getY() + CALADO - 0.3);
        for (int g = -90; g <= 90; g += 15) {
            float y = getYRot() + g;
            double libre = 0;
            for (int l = 1; l <= 5; l++) {
                double lejos = clase.proa + l * 4 - 2;
                if (!mar(getX() - Mth.sin(y * Mth.DEG_TO_RAD) * lejos, techo, getZ() + Mth.cos(y * Mth.DEG_TO_RAD) * lejos))
                    break;
                libre += 1;
            }
            double n = libre * 24 - Math.abs(Mth.wrapDegrees(ideal - y)) * 0.55 - Math.abs(g) * 0.12;
            if (n > nota) {
                nota = n;
                mejor = y;
            }
        }
        // si por ese lado no hay mar, la próxima vuelta la da al revés
        if (a != null && Math.abs(Mth.wrapDegrees(ideal - mejor)) > 80 && random.nextInt(4) == 0)
            vuelta = -vuelta;
        return mejor;
    }

    private boolean mar(double x, int techo, double z) {
        BlockPos p = BlockPos.containing(x, techo, z);
        return level().isLoaded(p) && (Mar.fondo(level(), p.getX(), techo, p.getZ()) >= 2 || Mar.rompible(level().getBlockState(p))) && !Mar.tierra(level(), x, techo + 1.2, z);
    }

    private void navegar(boolean avante) {
        double agua = Mar.superficie(level(), getX(), getY() + CALADO, getZ());
        boolean flota = !Double.isNaN(agua) && getY() < agua - CALADO + 0.7;
        float falta = Mth.wrapDegrees(rumbo - getYRot());
        int techo = Mth.floor(getY() + CALADO - 0.3);
        double s = -Mth.sin(getYRot() * Mth.DEG_TO_RAD), c = Mth.cos(getYRot() * Mth.DEG_TO_RAD);
        boolean delante = mar(getX() + s * (clase.proa + 1.5), techo, getZ() + c * (clase.proa + 1.5)), detras = mar(getX() - s * (clase.popa + 1), techo, getZ() - c * (clase.popa + 1));
        float quiere = !flota ? 0 : !delante ? detras ? -clase.maxima * 0.4f : 0 : !avante ? 0 : clase.maxima * (Math.abs(falta) > 60 ? 0.45f : 1);
        velocidad += Mth.clamp(quiere - velocidad, -0.012f, 0.005f);
        if (!flota)
            velocidad *= 0.7f;
        timon += (Mth.clamp(falta * 0.08f, -1, 1) - timon) * 0.12f;
        if (flota)
            setYRot(getYRot() + timon * clase.giro * (0.35f + 0.65f * Math.abs(velocidad) / clase.maxima));
        vy = flota ? vy + (Mth.clamp((agua - CALADO - getY()) * 0.2, -0.25, 0.25) - vy) * 0.4 : onGround() ? -0.04 : Math.max(-1.6, vy - 0.06);
        setDeltaMovement(s * velocidad, vy, c * velocidad);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision)
            velocidad *= 0.5f;
        if (verticalCollision)
            vy = 0;
        hasImpulse = true;
    }

    /** Si choca con un barco de guerra salen perdiendo los dos, pero más el que tiene menos hierro. */
    private void embestir(ServerLevel server) {
        if (tickCount - choqueEn < 30)
            return;
        for (BarcoGuerraEntity b : server.getEntitiesOfClass(BarcoGuerraEntity.class, getBoundingBox().inflate(14))) {
            if (!tocan(this, b))
                continue;
            choqueEn = tickCount;
            Vec3 aparta = position().subtract(b.position()).multiply(1, 0, 1).normalize();
            float fuerza = 0.4f + Math.abs(b.rapidez()) * 2 + Math.abs(velocidad);
            b.hurt(damageSources().mobAttack(this), 14 * fuerza);
            Danos.golpear(server, this, 45 * fuerza, b.getFirstPassenger() instanceof Player p ? p.getUUID() : null);
            velocidad *= -0.4f;
            move(MoverType.SELF, aparta.scale(0.6));
            Vec3 m = position().add(b.position()).scale(0.5).add(0, 1.6, 0);
            Danos.particulas(server, ParticleTypes.CLOUD, m, 16, 0.8, 0.08);
            server.playSound(null, m.x, m.y, m.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 2.5f, 0.5f);
            return;
        }
    }

    private static boolean tocan(Entity a, Entity b) {
        for (AABB x : cajas(a))
            for (AABB y : cajas(b))
                if (x.intersects(y))
                    return true;
        return false;
    }

    private static AABB[] cajas(Entity e) {
        PartEntity<?>[] p = e.getParts();
        AABB[] r = new AABB[p == null ? 1 : p.length + 1];
        r[0] = e.getBoundingBox();
        for (int i = 1; i < r.length; i++)
            r[i] = p[i - 1].getBoundingBox();
        return r;
    }

    // ------------------------------------------------------------------ a quién dispara

    private boolean vale(Entity e) {
        if (!e.isAlive() || e.distanceToSqr(this) > ALCANCE * ALCANCE)
            return false;
        if (e instanceof VehiculoBlindado v)
            return v.getFirstPassenger() instanceof Player p && !p.isCreative() && !v.averiado();
        return e instanceof Player p ? !p.isCreative() && !p.isSpectator() && !Camuflaje.oculto(p) : e instanceof SoldadoEntity;
    }

    @Nullable
    private Entity buscar(ServerLevel server) {
        Entity mejor = null;
        double d = 1e9;
        for (Entity e : server.getEntities(this, getBoundingBox().inflate(ALCANCE, 40, ALCANCE), this::vale)) {
            // los barcos que le plantan cara, lo primero; los que van dentro de un vehículo cuentan por él
            if (e.getVehicle() instanceof VehiculoBlindado)
                continue;
            double x = Math.sqrt(e.distanceToSqr(this)) * (e instanceof BarcoGuerraEntity ? 0.4 : 1);
            if (x < d && (x < 44 || e instanceof BarcoGuerraEntity)) {
                d = x;
                mejor = e;
            }
        }
        return mejor;
    }

    // ------------------------------------------------------------------ los cañones

    private Vec3 local(double x, double y, double z) {
        return position().add(new Vec3(x, y, z).yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    private void canones(ServerLevel server, @Nullable NucleoBlockEntity n, Vec3 a) {
        if (andanada > 0) {
            // uno detrás de otro, de proa a popa
            if (--andanada % 4 == 0)
                fuego(server, clase.canones.length - 1 - andanada / 4, a);
            return;
        }
        if (--recarga > 0)
            return;
        double dx = a.x - getX(), dz = a.z - getZ(), d = Math.sqrt(dx * dx + dz * dz);
        float rel = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - getYRot());
        if (d > ALCANCE || Math.abs(rel) < 48 || Math.abs(rel) > 132)
            return;
        // +x local queda a la izquierda, que es girar en negativo
        lado = rel < 0 ? 1 : -1;
        andanada = clase.canones.length * 4;
        recarga = clase.recarga + random.nextInt(30);
        if (objetivo == null && n == null)
            andanada = 0;
    }

    /** Dispara ese cañón (contando desde popa) de la banda que toca. */
    private void fuego(ServerLevel server, int i, Vec3 a) {
        Vec3 boca = local(lado * (clase.canonX + 0.98), clase.canonY, clase.canones[i]);
        double d = a.subtract(boca).horizontalDistance(), abre = 0.7 + d * 0.045;
        Vec3 blanco = a.add(random.nextGaussian() * abre, 0.8, random.nextGaussian() * abre);
        if (objetivo != null) {
            Vec3 v = objetivo instanceof Player p ? p.getKnownMovement() : objetivo.getDeltaMovement();
            blanco = blanco.add(v.multiply(1, 0, 1).scale(Math.min(d / 1.5, 30) * 0.7));
        }
        BolaCanonEntity.lanzar(server, this, boca, blanco, clase.dano);
        entityData.set(CANONAZOS, (entityData.get(CANONAZOS) >> 4) + 1 << 4 | i * 2 + (lado > 0 ? 1 : 0));
        humo(server, boca);
        server.playSound(null, boca.x, boca.y, boca.z, DefensaRegistro.SON_CANON_PIRATA.get(), SoundSource.HOSTILE, 4, 0.9f + random.nextFloat() * 0.2f);
    }

    private void humo(ServerLevel server, Vec3 boca) {
        Danos.particulas(server, ParticleTypes.CAMPFIRE_COSY_SMOKE, boca, 2, 0.15, 0.015);
        Danos.particulas(server, ParticleTypes.LARGE_SMOKE, boca, 6, 0.2, 0.03);
        Danos.particulas(server, ParticleTypes.FLAME, boca, 5, 0.1, 0.05);
    }

    /** Para Ponder, que no dibuja a los muertos: se hunde sin morirse. */
    public boolean demoHunde;

    public boolean hundiendose() {
        return demoHunde || isDeadOrDying();
    }

    /** Para Ponder: el retroceso de ese cañón. */
    public void demoTiro(int canon, boolean izquierda) {
        entityData.set(CANONAZOS, (entityData.get(CANONAZOS) >> 4) + 1 << 4 | canon * 2 + (izquierda ? 1 : 0));
    }

    /** Una andanada por esa banda sin apuntar a nadie, para las fotos y las pruebas. */
    public void demoAndanada(boolean izquierda) {
        if (!(level() instanceof ServerLevel server))
            return;
        lado = izquierda ? 1 : -1;
        Vec3 a = local(lado * 30, 0, 0);
        for (int i = 0; i < clase.canones.length; i++)
            fuego(server, i, a);
    }

    // ------------------------------------------------------------------ los piratas

    /** Fuera de las oleadas lleva su propia tripulación; en ellas, los piratas los va mandando el núcleo. */
    private void piratas(ServerLevel server, @Nullable NucleoBlockEntity n, @Nullable Vec3 a) {
        if (a == null || a.distanceTo(position()) > ALCANCE)
            return;
        if (!capitan && clase.galeon && getHealth() < getMaxHealth() / 2) {
            capitan = true;
            server.playSound(null, getX(), getY() + 6, getZ(), DefensaRegistro.SON_CAMPANA.get(), SoundSource.HOSTILE, 5, 1);
            refuerzo(server, n, PirataEntity.CAPITAN, a);
            for (int i = 0; i < 3; i++)
                refuerzo(server, n, i % 2, a);
        }
        if (n == null && tripulacion > 0 && --proximoPirata <= 0) {
            proximoPirata = 50 + random.nextInt(40);
            tripulacion--;
            refuerzo(server, null, random.nextInt(3) == 0 ? PirataEntity.TRABUCO : PirataEntity.SABLE, a);
        }
    }

    private void refuerzo(ServerLevel server, @Nullable NucleoBlockEntity n, int cual, Vec3 a) {
        PirataEntity p = DefensaRegistro.PIRATA.get().create(server);
        if (p == null)
            return;
        p.setVariante(cual);
        p.setPersistenceRequired();
        p.setCanPickUpLoot(false);
        if (n != null)
            p.getPersistentData().putLong(Oleadas.ETIQUETA, n.getBlockPos().asLong());
        if (lanzar(server, p, a) && n != null)
            n.refuerzo(p);
    }

    /** Un pirata sale volando desde la cubierta como una bala de cañón, hacia ese sitio. Devuelve si ha salido. */
    public boolean lanzar(ServerLevel server, PirataEntity p, Vec3 a) {
        Vec3 b = local(0, clase.galeon ? 6 : 3.4, clase.galeon ? -2 : -0.6);
        p.moveTo(b.x, b.y, b.z, getYRot(), 0);
        if (!server.addFreshEntity(p))
            return false;
        p.volar(a);
        humo(server, b);
        server.playSound(null, b.x, b.y, b.z, DefensaRegistro.SON_CANON_PIRATA.get(), SoundSource.HOSTILE, 3, 1.35f);
        server.playSound(null, b.x, b.y, b.z, DefensaRegistro.SON_PIRATA.get(), SoundSource.HOSTILE, 3, p.getVoicePitch());
        return true;
    }

    // ------------------------------------------------------------------ hundirse

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Enemy && !(source.getEntity() instanceof Player) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.CACTUS)
                || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FREEZING))
            return false;
        Entity de = source.getDirectEntity();
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            // una explosión da a varios trozos a la vez: solo cuenta una
            if (de != null && de == golpeDe && golpeEn == tickCount)
                return false;
            golpeDe = de;
            golpeEn = tickCount;
        }
        invulnerableTime = 0;
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (level() instanceof ServerLevel server) {
            server.playSound(null, getX(), getY() + 2, getZ(), DefensaRegistro.SON_HUNDIRSE.get(), SoundSource.HOSTILE, 6, clase.galeon ? 0.85f : 1.1f);
            if (clase.galeon)
                for (ServerPlayer p : server.getPlayers(x -> x.distanceToSqr(this) < 110 * 110))
                    DefensaLogros.dar(p, "galeon");
        }
    }

    /** Se tumba, levanta la proa y se va al fondo entre explosiones y burbujas. */
    @Override
    protected void tickDeath() {
        ++deathTime;
        if (!(level() instanceof ServerLevel server))
            return;
        velocidad *= 0.96f;
        double s = -Mth.sin(getYRot() * Mth.DEG_TO_RAD), c = Mth.cos(getYRot() * Mth.DEG_TO_RAD), baja = deathTime < 30 ? 0.005 : 0.02 + (deathTime - 30) * (clase.galeon ? 0.0014 : 0.0011);
        setPos(getX() + s * velocidad, getY() - baja, getZ() + c * velocidad);
        if (deathTime % (clase.galeon ? 6 : 11) == 3 && deathTime < 75) {
            Vec3 b = local((random.nextDouble() - 0.5) * 3, 1.5 + random.nextDouble() * 2, (random.nextDouble() - 0.5) * 1.6 * clase.proa);
            Danos.efectoExplosion(server, b, 0.8f + random.nextFloat() * 0.3f);
        }
        double agua = Mar.superficie(level(), getX(), getY() + CALADO + deathTime * 0.03, getZ());
        if (deathTime % 3 == 0 && !Double.isNaN(agua))
            for (int i = 0; i < 4; i++) {
                Vec3 b = local((random.nextDouble() - 0.5) * clase.manga * 2.4, 0, (random.nextDouble() - 0.5) * 2 * clase.popa);
                Danos.particulas(server, ParticleTypes.CLOUD, new Vec3(b.x, agua + 0.1, b.z), 2, 0.3, 0.02);
                server.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, b.x, agua - 0.4, b.z, 6, 0.4, 0.2, 0.4, 0.1);
            }
        if (deathTime >= HUNDE)
            remove(RemovalReason.KILLED);
    }

    // ------------------------------------------------------------------ cosas de bichos

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        if (barra != null)
            barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        if (barra != null)
            barra.removePlayer(p);
    }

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
    public void knockback(double fuerza, double x, double z) {
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected boolean canRide(Entity e) {
        return false;
    }

    @Override
    public int getMaxHeadYRot() {
        return 1;
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        return isInWater() ? SoundEvents.LADDER_STEP : null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR;
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public float getVoicePitch() {
        return clase.galeon ? 0.55f : 0.75f;
    }

    @Override
    protected float getSoundVolume() {
        return 1.4f;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Tripulacion", tripulacion);
        tag.putBoolean("Capitan", capitan);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Tripulacion"))
            tripulacion = tag.getInt("Tripulacion");
        capitan = tag.getBoolean("Capitan");
        // para las fotos y las pruebas
        if (tag.getBoolean("Andanada"))
            demoAndanada(getYRot() > 0);
        rumbo = getYRot();
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(clase.proa + 3, 2, clase.proa + 3).expandTowards(0, clase.mastil, 0);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 200 * 200;
    }

    // ------------------------------------------------------------------ lo que se ve

    @Override
    public Estela estela() {
        return estela;
    }

    @Override
    public float proa() {
        return clase.proa - 0.6f;
    }

    @Override
    public float popa() {
        return clase.popa - 0.4f;
    }

    @Override
    public float mangas() {
        return clase.manga;
    }

    @Override
    public double calado() {
        return CALADO;
    }

    /** i: el cañón contando desde popa; izquierda: el de +x. */
    public float edadCanon(int i, boolean izquierda, float pt) {
        return tickCount - canonazoEn[i * 2 + (izquierda ? 1 : 0)] + pt;
    }

    /** Si el capitán sigue a bordo, en el timón. */
    public boolean conCapitan() {
        return getHealth() >= getMaxHealth() / 2;
    }

    /** Lo hinchadas que van las velas, de 0 a 1. */
    public float viento() {
        return hundiendose() ? 0.15f : 0.55f + Math.min(0.45f, estela.rapidez * 2);
    }

    private void verNavegar() {
        boolean agua = !Double.isNaN(Mar.superficie(level(), getX(), getY() + CALADO, getZ())) && !hundiendose();
        estela.tick(this, agua);
        float gira = Mth.wrapDegrees(getYRot() - yawAntes);
        yawAntes = getYRot();
        balanceoAntes = balanceo;
        cabeceoAntes = cabeceo;
        if (demoHunde)
            deathTime++;
        if (hundiendose()) {
            // se tumba y mete la popa
            float f = Math.min(1, deathTime / (float) HUNDE);
            balanceo += (28 * f * (getId() % 2 == 0 ? 1 : -1) - balanceo) * 0.05f;
            cabeceo += (-34 * f - cabeceo) * 0.05f;
            if (random.nextInt(2) == 0) {
                Vec3 p = local((random.nextDouble() - 0.5) * 3, 3 + random.nextDouble() * 3, (random.nextDouble() - 0.5) * 1.6 * clase.proa);
                level().addParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, p.x, p.y, p.z, 0, 0.06, 0);
            }
            return;
        }
        balanceoV += (Mth.clamp(gira * 3, -5, 5) - balanceo) * 0.02f - balanceoV * 0.06f;
        balanceo += balanceoV;
        cabeceo += (Math.min(1, estela.rapidez * 3) * 0.8f - cabeceo) * 0.04f;
        if (tickCount < 3)
            return;
        if (agua && estela.rapidez > 0.05f)
            for (int i = -1; i <= 1; i += 2) {
                Vec3 p = local(i * 0.35, CALADO + 0.15, clase.proa - 0.4), v = new Vec3(i * 0.12, 0.12 + random.nextDouble() * 0.08, 0.05).yRot(-getYRot() * Mth.DEG_TO_RAD);
                level().addParticle(ParticleTypes.SPLASH, p.x, p.y, p.z, v.x, v.y, v.z);
                if (random.nextInt(3) == 0)
                    level().addParticle(ParticleTypes.CLOUD, p.x, p.y, p.z, v.x * 0.4, 0.03, v.z * 0.4);
            }
        // tocado, arde
        if (getHealth() < getMaxHealth() * 0.45f && random.nextInt(3) == 0) {
            Vec3 p = local((random.nextDouble() - 0.5) * 2.4, clase.galeon ? 3.4 : 2.1, (random.nextDouble() - 0.5) * 1.3 * clase.proa);
            level().addParticle(ParticleTypes.FLAME, p.x, p.y, p.z, 0, 0.03, 0);
            level().addParticle(ParticleTypes.LARGE_SMOKE, p.x, p.y + 0.3, p.z, 0, 0.06, 0);
        }
    }
}
