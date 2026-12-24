package com.voltaje.defensa.ovni;

import java.util.List;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.Destrozos;
import com.voltaje.defensa.asalto.TitanEntity;
import com.voltaje.defensa.camuflaje.Camuflaje;
import com.voltaje.defensa.client.TemblorCliente;
import com.voltaje.defensa.cuartel.SoldadoEntity;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.nucleo.Oleadas;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;

/**
 * La nave nodriza: 22 bloques de platillo encima de la base. Mientras le quede alguno de sus cuatro generadores el escudo lo
 * para todo; sin ellos cae medio aturdida y se le puede hacer daño, sobre todo en el cañón de abajo cuando abre la compuerta.
 */
public class NaveNodrizaEntity extends FlyingMob implements Enemy {

    /** Bajando del cielo; dando vueltas; disparando desde el borde; soltando naves y marcianos; el rayo gordo; aturdida. */
    public static final int LLEGA = 0, VUELA = 1, CANONES = 2, TROPA = 3, RAYO = 4, ATURDIDA = 5;
    public static final int BAJADA = 150, CARGA = 56, FIN_RAYO = 136, MUERE = 120;
    private static final int FIN_CANONES = 62, FIN_TROPA = 120, ATURDE = 170;
    public static final int TODOS = 15;
    /** Medidas en bloques: a qué distancia del centro están los generadores y los cañones, y lo alta que se pone. */
    public static final double GENERADOR_R = 7.2, CANON_R = 9.8;
    private static final double ALTURA = 17;
    private static final byte TIEMBLA = 61;

    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(NaveNodrizaEntity.class, EntityDataSerializers.INT);
    /** Un bit por cada generador que le queda. */
    private static final EntityDataAccessor<Integer> GENERADORES = SynchedEntityData.defineId(NaveNodrizaEntity.class, EntityDataSerializers.INT);
    /** Donde acaba el rayo gordo. */
    private static final EntityDataAccessor<Vector3f> DIANA = SynchedEntityData.defineId(NaveNodrizaEntity.class, EntityDataSerializers.VECTOR3);
    /** Sube con cada golpe que para el escudo, para que se vea. */
    private static final EntityDataAccessor<Integer> PARADAS = SynchedEntityData.defineId(NaveNodrizaEntity.class, EntityDataSerializers.INT);

    /** Una zona de la nave a la que se le puede dar. */
    public static class Parte extends PartEntity<NaveNodrizaEntity> {

        private final EntityDimensions medida;
        private final Vec3 sitio;

        Parte(NaveNodrizaEntity duena, double ancho, double alto, double x, double y, double z) {
            super(duena);
            medida = EntityDimensions.scalable((float) ancho, (float) alto);
            sitio = new Vec3(x, y, z);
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

    private final Parte[] generadores = new Parte[4];
    private final Parte canon;
    private final Parte[] partes;
    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_defensa.nave_nodriza"),
            BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_12);
    private int tiempo = 0, descanso = 40, ultimo = 0, aviso = 0;
    private final float[] danoGenerador = new float[4];
    private Vec3 vel = Vec3.ZERO;
    /** El sitio del suelo que persigue con el rayo. */
    private Vec3 apunta = Vec3.ZERO;
    private double rumbo = 0;
    /** Dónde estaba cuando empezó a bajar, si no hay ningún núcleo que atacar. */
    @Nullable
    private Vec3 casa;
    @Nullable
    private LivingEntity blanco;

    /** Para dibujarla: lo abierta que está la compuerta, lo encendido del escudo, lo torcida que va y el último golpe parado. */
    public float abre, abreAntes, escudo = 1, escudoAntes = 1, tuerce, tuerceAntes;
    private int paradaEn = -100;
    private float escala = 1;

    public NaveNodrizaEntity(EntityType<? extends NaveNodrizaEntity> type, Level level) {
        super(type, level);
        partes = new Parte[15];
        for (int i = 0; i < 4; i++) {
            double a = Math.PI / 4 + i * Math.PI / 2;
            partes[i] = generadores[i] = new Parte(this, 2.8, 2.6, Math.cos(a) * GENERADOR_R, -1.3, Math.sin(a) * GENERADOR_R);
        }
        partes[4] = canon = new Parte(this, 3.6, 2.4, 0, -1.8, 0);
        partes[5] = new Parte(this, 7.5, 3.6, 0, 0.8, 0);
        partes[6] = new Parte(this, 5, 3.2, 0, 4.4, 0);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            partes[7 + i] = new Parte(this, 5.2, 2.2, Math.cos(a) * 7.4, 1.3, Math.sin(a) * 7.4);
        }
        // reserva los números de sus partes, como el dragón
        setId(ENTITY_COUNTER.getAndAdd(partes.length + 1) + 1);
        xpReward = 600;
        noPhysics = true;
        setNoGravity(true);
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

    /** A ella entera no se le puede apuntar: se apunta a sus partes. */
    @Override
    public boolean isPickable() {
        return false;
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 650)
                .add(Attributes.ARMOR, 8)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ESTADO, LLEGA).define(GENERADORES, TODOS).define(DIANA, new Vector3f()).define(PARADAS, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (!level().isClientSide)
            return;
        if (dato == ESTADO)
            tiempo = 0;
        if (dato == PARADAS && !firstTick)
            paradaEn = tickCount;
    }

    /** Con el huevo no sale del suelo: baja del cielo hasta ese sitio. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance dificultad, MobSpawnType motivo, @Nullable SpawnGroupData grupo) {
        if (motivo == MobSpawnType.SPAWN_EGG) {
            casa = position();
            setPos(getX(), getY() + ALTURA + 38, getZ());
        }
        return super.finalizeSpawn(level, dificultad, motivo, grupo);
    }

    public int getEstado() {
        return entityData.get(ESTADO);
    }

    public float tiempo(float pt) {
        return tiempo + pt;
    }

    public boolean tieneGenerador(int i) {
        return (entityData.get(GENERADORES) >> i & 1) != 0;
    }

    public boolean conEscudo() {
        return entityData.get(GENERADORES) != 0;
    }

    /** La compuerta de abajo está abierta y se ve el cañón. */
    public boolean abierta() {
        return getEstado() == RAYO || getEstado() == ATURDIDA || getEstado() == TROPA;
    }

    public Vec3 getDiana() {
        return new Vec3(entityData.get(DIANA));
    }

    /** Ticks desde que el escudo paró el último golpe. */
    public float edadParada(float pt) {
        return tickCount - paradaEn + pt;
    }

    public float getEscala() {
        return escala;
    }

    /** En pequeño y haciendo una sola cosa, como sale en Ponder. */
    public void posar(float escala, int estado, int cuantos) {
        this.escala = escala;
        entityData.set(ESTADO, estado);
        entityData.set(GENERADORES, cuantos);
    }

    public void posarRayo(Vec3 fin) {
        entityData.set(DIANA, fin.toVector3f());
    }

    // ------------------------------------------------------------------ moverse

    /** De las medidas de la nave a la posición en el mundo. */
    public Vec3 aqui(double x, double y, double z) {
        return position().add(new Vec3(x, y, z).yRot(-yBodyRot * Mth.DEG_TO_RAD));
    }

    /** La boca del cañón de abajo. */
    public Vec3 boca() {
        return position().add(0, -1.6 * escala, 0);
    }

    /** No tiene cabeza que girar: el cuerpo va con ella. */
    @Override
    protected float tickHeadTurn(float giro, float paso) {
        yBodyRot = yHeadRot = getYRot();
        return paso;
    }

    @Override
    public void tick() {
        super.tick();
        tiempo++;
        abreAntes = abre;
        escudoAntes = escudo;
        tuerceAntes = tuerce;
        abre += ((abierta() && !isDeadOrDying() ? 1 : 0) - abre) * 0.12f;
        escudo = Mth.clamp(escudo + (conEscudo() && !isDeadOrDying() ? 0.05f : -0.05f), 0, 1);
        tuerce += ((isDeadOrDying() ? 1 : getEstado() == ATURDIDA ? 0.45f : 0) - tuerce) * 0.05f;
        for (Parte p : partes) {
            p.xo = p.xOld = p.getX();
            p.yo = p.yOld = p.getY();
            p.zo = p.zOld = p.getZ();
            Vec3 v = aqui(p.sitio.x, p.sitio.y, p.sitio.z);
            p.setPos(v.x, v.y, v.z);
        }
        if (level().isClientSide)
            humo();
    }

    private void humo() {
        for (int i = 0; i < 4; i++)
            if (!tieneGenerador(i) && random.nextInt(2) == 0) {
                Vec3 p = generadores[i].getBoundingBox().getCenter();
                level().addAlwaysVisibleParticle(random.nextInt(4) == 0 ? ParticleTypes.LAVA : ParticleTypes.LARGE_SMOKE, true, p.x + random.nextGaussian() * 0.5, p.y + 0.6, p.z + random.nextGaussian() * 0.5, 0, 0.04, 0);
            }
        if (getEstado() == RAYO && tiempo < CARGA && escala == 1)
            for (int i = 0; i < 4; i++) {
                Vec3 o = boca(), r = new Vec3(random.nextGaussian(), random.nextGaussian() * 0.6 - 0.6, random.nextGaussian()).normalize().scale(5);
                level().addAlwaysVisibleParticle(ParticleTypes.GLOW, true, o.x + r.x, o.y + r.y, o.z + r.z, -r.x * 0.09, -r.y * 0.09, -r.z * 0.09);
            }
    }

    @Nullable
    private NucleoBlockEntity nucleo() {
        if (!getPersistentData().contains(Oleadas.ETIQUETA))
            return null;
        BlockPos p = BlockPos.of(getPersistentData().getLong(Oleadas.ETIQUETA));
        return level().isLoaded(p) && level().getBlockEntity(p) instanceof NucleoBlockEntity n && n.enCurso() ? n : null;
    }

    private boolean vale(LivingEntity e) {
        return e.isAlive() && (e instanceof Player p ? !p.isCreative() && !p.isSpectator() && !Camuflaje.oculto(p) : e instanceof SoldadoEntity);
    }

    private double alto(ServerLevel server, Vec3 centro) {
        return Math.max(centro.y + ALTURA, server.getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ()) + 13) + (getEstado() == ATURDIDA ? -4 : 0);
    }

    private void cambiar(int estado) {
        entityData.set(ESTADO, estado);
        tiempo = 0;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel server = (ServerLevel) level();
        float escudos = 0;
        for (int i = 0; i < 4; i++)
            if (tieneGenerador(i))
                escudos += 1 - danoGenerador[i] / aguante();
        barra.setProgress(conEscudo() ? Math.max(0.02f, escudos / 4) : getHealth() / getMaxHealth());
        barra.setColor(conEscudo() ? BossEvent.BossBarColor.BLUE : BossEvent.BossBarColor.GREEN);
        barra.setName(Component.translatable("entity.voltaje_defensa.nave_nodriza").append(conEscudo() ? ": escudo" : ""));
        if (aviso > 0)
            aviso--;
        if (casa == null)
            casa = position().add(0, -ALTURA - 28, 0);
        NucleoBlockEntity n = nucleo();
        if (tickCount % 10 == 0 || blanco != null && !vale(blanco))
            blanco = server.getNearestEntity(server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(34, 30, 34), this::vale),
                    net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat().range(90).ignoreLineOfSight(), this, getX(), getY(), getZ());
        Vec3 centro = n != null ? n.getBlockPos().getCenter() : blanco != null ? blanco.position() : casa;
        rumbo += 0.006;
        Vec3 meta = centro.add(Math.cos(rumbo) * 7, 0, Math.sin(rumbo) * 7);
        double sube = alto(server, centro) + Math.sin(tickCount * 0.04) * 0.5 - getY();
        if (getEstado() == LLEGA)
            vel = new Vec3((meta.x - getX()) * 0.02, Mth.clamp(sube * 0.035, -0.42, 0.2), (meta.z - getZ()) * 0.02);
        else {
            Vec3 d = meta.subtract(position()).multiply(1, 0, 1);
            double k = getEstado() == RAYO || getEstado() == TROPA ? 0.03 : getEstado() == ATURDIDA ? 0 : 0.13;
            Vec3 quiere = d.length() < 0.3 ? Vec3.ZERO : d.normalize().scale(Math.min(k, d.length() * 0.05));
            vel = vel.lerp(new Vec3(quiere.x, Mth.clamp(sube * 0.05, -0.2, 0.15), quiere.z), 0.08);
        }
        setDeltaMovement(vel);
        setYRot(getYRot() + (getEstado() == ATURDIDA ? 0.9f : 0.35f));
        yBodyRot = yHeadRot = getYRot();

        switch (getEstado()) {
            case LLEGA -> {
                if (tiempo == 2)
                    server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_NODRIZA.get(), SoundSource.HOSTILE, 8f, 1f);
                if (tiempo >= BAJADA && Math.abs(sube) < 4 || tiempo > BAJADA * 3)
                    cambiar(VUELA);
            }
            case VUELA -> volar(n);
            case CANONES -> canones(server, n);
            case TROPA -> tropa(server, n);
            case RAYO -> rayo(server, n);
            default -> {
                if (tiempo % 12 == 0)
                    Danos.particulas(server, ParticleTypes.EXPLOSION, aqui(random.nextGaussian() * 5, 1 + random.nextDouble() * 2, random.nextGaussian() * 5), 1, 0, 0);
                if (tiempo >= ATURDE) {
                    descanso = 20;
                    cambiar(VUELA);
                }
            }
        }
    }

    private void volar(@Nullable NucleoBlockEntity n) {
        if (--descanso > 0 || blanco == null && n == null)
            return;
        // no repite dos veces seguidas lo mismo
        int x = random.nextInt(3) + CANONES;
        ultimo = x == ultimo ? CANONES + (x - CANONES + 1) % 3 : x;
        cambiar(ultimo);
        if (ultimo == RAYO) {
            apunta = position().add(0, -ALTURA, 0);
            entityData.set(DIANA, apunta.toVector3f());
            level().playSound(null, getX(), getY() - 6, getZ(), DefensaRegistro.SON_NODRIZA_RAYO.get(), SoundSource.HOSTILE, 6f, 1f);
        }
    }

    private void descansar() {
        cambiar(VUELA);
        // sin escudo va con más prisa
        descanso = conEscudo() ? 50 + random.nextInt(40) : 24 + random.nextInt(24);
    }

    // ------------------------------------------------------------------ lo que hace

    /** Una lluvia de plasma desde los cañones del borde. */
    private void canones(ServerLevel server, @Nullable NucleoBlockEntity n) {
        if (tiempo > FIN_CANONES) {
            descansar();
            return;
        }
        if (tiempo < 12 || tiempo % 3 != 0)
            return;
        Vec3 donde = blanco != null && (n == null || random.nextInt(4) > 0) ? blanco.getBoundingBox().getCenter().add(blanco.getDeltaMovement().multiply(8, 0, 8))
                : n != null ? n.getBlockPos().getCenter() : null;
        if (donde == null)
            return;
        double a = random.nextInt(8) * Math.PI / 4 + Math.PI / 8;
        Vec3 boca = aqui(Math.cos(a) * CANON_R, 0.9, Math.sin(a) * CANON_R);
        donde = donde.add(random.nextGaussian() * 1.1, random.nextGaussian() * 0.4, random.nextGaussian() * 1.1);
        PlasmaEntity.lanzar(server, this, boca, donde, 1.4, 6, 1.2f, false);
        server.playSound(null, boca.x, boca.y, boca.z, DefensaRegistro.SON_PLASMA.get(), SoundSource.HOSTILE, 3f, 0.7f + random.nextFloat() * 0.1f);
    }

    /** Suelta dos cazas y baja marcianos por el rayo verde. */
    private void tropa(ServerLevel server, @Nullable NucleoBlockEntity n) {
        if (tiempo > FIN_TROPA) {
            descansar();
            return;
        }
        if (tiempo == 6)
            server.playSound(null, getX(), getY() - 6, getZ(), DefensaRegistro.SON_TRACTOR.get(), SoundSource.HOSTILE, 5f, 0.7f);
        if ((tiempo == 24 || tiempo == 44) && server.getEntitiesOfClass(OvniEntity.class, getBoundingBox().inflate(48), LivingEntity::isAlive).size() < 4) {
            OvniEntity o = DefensaRegistro.OVNI.get().create(server);
            if (o != null) {
                double a = random.nextDouble() * Math.PI * 2;
                Vec3 p = aqui(Math.cos(a) * 3, -2, Math.sin(a) * 3);
                o.moveTo(p.x, p.y, p.z, 0, 0);
                o.sinTropa();
                echar(server, o, n);
            }
        }
        double suelo = server.getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
        if (tiempo >= 50 && tiempo <= 98 && tiempo % 12 == 2 && getY() - suelo < 40) {
            MarcianoEntity m = DefensaRegistro.MARCIANO.get().create(server);
            if (m != null) {
                m.moveTo(getX() + random.nextGaussian() * 0.8, getY() - 3.8, getZ() + random.nextGaussian() * 0.8, random.nextFloat() * 360, 0);
                if (echar(server, m, n))
                    m.abrirParacaidas();
            }
        }
    }

    private boolean echar(ServerLevel server, Mob m, @Nullable NucleoBlockEntity n) {
        m.setPersistenceRequired();
        m.setCanPickUpLoot(false);
        if (n != null)
            m.getPersistentData().putLong(Oleadas.ETIQUETA, n.getBlockPos().asLong());
        if (!server.addFreshEntity(m))
            return false;
        if (n != null)
            n.refuerzo(m);
        return true;
    }

    /** Carga (da tiempo a apartarse) y luego arrasa el suelo persiguiendo a su blanco, más despacio de lo que se corre. */
    private void rayo(ServerLevel server, @Nullable NucleoBlockEntity n) {
        if (tiempo > FIN_RAYO) {
            descansar();
            return;
        }
        // a dónde apunta va aparte de dónde da: si no, según cava la zanja el punto se le iría cada vez más lejos
        Vec3 busca = blanco != null ? blanco.position() : n != null ? n.getBlockPos().getCenter() : apunta.add(Math.cos(rumbo) * 4, 0, Math.sin(rumbo) * 4);
        Vec3 d = busca.subtract(apunta).multiply(1, 0, 1);
        double corre = tiempo < CARGA ? 0.3 : 0.17;
        d = d.length() < corre ? d : d.normalize().scale(corre);
        apunta = new Vec3(apunta.x + d.x, busca.y, apunta.z + d.z);
        // hasta el primer bloque que encuentra
        Vec3 boca = boca(), hacia = apunta.subtract(boca).normalize();
        BlockHitResult b = server.clip(new ClipContext(boca, boca.add(hacia.scale(64)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 fin = b.getLocation();
        entityData.set(DIANA, fin.toVector3f());
        if (tiempo < CARGA)
            return;
        if (tiempo == CARGA)
            server.broadcastEntityEvent(this, TIEMBLA);
        if (tiempo % 5 == 0) {
            for (Entity e : server.getEntities(this, new AABB(boca, fin).inflate(2.2), x -> x.isAlive() && !(x instanceof Enemy) && (x instanceof LivingEntity || x instanceof VehiculoBlindado))) {
                if (e.getBoundingBox().inflate(1.5).clip(boca, fin.add(hacia)).isEmpty() && !e.getBoundingBox().inflate(1.5).contains(fin))
                    continue;
                if (e instanceof LivingEntity vivo) {
                    vivo.invulnerableTime = 0;
                    vivo.igniteForSeconds(3);
                }
                e.hurt(server.damageSources().source(Danos.DISPARO, this), 7);
            }
            if (n != null && n.getBlockPos().getCenter().distanceToSqr(fin) < 9)
                n.danar(2);
        }
        if (b.getType() == HitResult.Type.MISS || tiempo % 2 != 0)
            return;
        Danos.particulas(server, ParticleTypes.GLOW, fin, 8, 0.9, 0.3);
        Danos.particulas(server, ParticleTypes.LAVA, fin, 3, 0.6, 0.1);
        Danos.particulas(server, ParticleTypes.LARGE_SMOKE, fin.add(0, 0.5, 0), 6, 0.9, 0.05);
        if (EventHooks.canEntityGrief(server, this))
            abrirZanja(server, b.getBlockPos());
    }

    /** Una zanja poco honda por donde pasa. Los bloques blindados, las máquinas y lo que cuida un inhibidor aguantan. */
    private void abrirZanja(ServerLevel server, BlockPos c) {
        List<BlockPos> quietos = Destrozos.inhibidores(server, c.getCenter(), 3);
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-1, 0, -1), c.offset(1, 1, 1))) {
            BlockState st = server.getBlockState(q);
            float dureza = st.getDestroySpeed(server, q);
            if (st.isAir() || st.hasBlockEntity() || dureza < 0 || dureza > 12 || random.nextInt(3) == 0 || Destrozos.aguanta(server, q, st, quietos))
                continue;
            server.destroyBlock(q.immutable(), random.nextInt(4) == 0, this);
        }
    }

    // ------------------------------------------------------------------ daño

    /** Lo que aguanta cada generador. */
    private float aguante() {
        return getMaxHealth() * 0.11f;
    }

    /** Lo que le llega sin decir en qué parte: las torretas, los misiles, las explosiones... */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        return danar(null, source, amount);
    }

    private boolean danar(@Nullable Parte p, DamageSource s, float a) {
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return super.hurt(s, a);
        if (!(level() instanceof ServerLevel server) || isDeadOrDying() || isInvulnerableTo(s) || s.getEntity() instanceof Enemy)
            return false;
        if (getEstado() == LLEGA) {
            entityData.set(PARADAS, entityData.get(PARADAS) + 1);
            return false;
        }
        if (conEscudo()) {
            int cual = -1;
            for (int i = 0; i < 4; i++)
                if (tieneGenerador(i) && (p == null || p == generadores[i])) {
                    cual = i;
                    break;
                }
            if (cual >= 0)
                // a las torretas les cuesta más: disparan al bulto
                generador(server, cual, p == null ? a * 0.55f : a);
            else {
                entityData.set(PARADAS, entityData.get(PARADAS) + 1);
                server.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.4f, 1.5f);
                avisar(s, "El escudo lo para todo: ¡a los cuatro generadores de abajo!");
            }
            // que cuente como suyo aunque no baje la vida (para que la experiencia salga)
            if (s.getEntity() instanceof Player j)
                setLastHurtByPlayer(j);
            return cual >= 0;
        }
        float k = p == canon && abre > 0.4f ? 1.7f : p == null ? 0.6f : 0.5f;
        if (p == canon && abre > 0.4f)
            Danos.particulas(server, ParticleTypes.LAVA, canon.getBoundingBox().getCenter(), 3, 0.5, 0);
        else if (p != null)
            avisar(s, "Cuando abra la compuerta de abajo, ¡dale en el cañón!");
        return super.hurt(s, a * k);
    }

    private void avisar(DamageSource s, String texto) {
        if (aviso > 0 || !(s.getEntity() instanceof ServerPlayer j))
            return;
        aviso = 100;
        j.displayClientMessage(Component.literal(texto).withStyle(ChatFormatting.GOLD), true);
    }

    private void generador(ServerLevel server, int i, float a) {
        danoGenerador[i] += a;
        Vec3 c = generadores[i].getBoundingBox().getCenter();
        Danos.particulas(server, ParticleTypes.ELECTRIC_SPARK, c, 8, 0.8, 0.3);
        server.playSound(null, c.x, c.y, c.z, SoundEvents.COPPER_BULB_HIT, SoundSource.HOSTILE, 2f, 0.8f);
        if (danoGenerador[i] < aguante())
            return;
        entityData.set(GENERADORES, entityData.get(GENERADORES) & ~(1 << i));
        Danos.efectoExplosion(server, c, 0.8f);
        Danos.particulas(server, ParticleTypes.GLOW, c, 40, 1, 0.5);
        int quedan = Integer.bitCount(entityData.get(GENERADORES));
        if (quedan == 0) {
            cambiar(ATURDIDA);
            server.broadcastEntityEvent(this, TIEMBLA);
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_OVNI_CAE.get(), SoundSource.HOSTILE, 8f, 0.6f);
        }
        for (ServerPlayer j : server.getPlayers(x -> x.distanceToSqr(this) < 96 * 96))
            j.displayClientMessage(Component.literal(quedan == 0 ? "¡Se ha quedado sin escudo! ¡Ahora!" : quedan == 1 ? "¡Generador roto! Queda 1" : "¡Generador roto! Quedan " + quedan)
                    .withStyle(ChatFormatting.GREEN), true);
    }

    /** Se va torciendo, le revienta todo y acaba estallando contra el suelo. No rompe bloques. */
    @Override
    protected void tickDeath() {
        ++deathTime;
        vel = new Vec3(vel.x * 0.97, Math.max(-0.4, vel.y - 0.006), vel.z * 0.97);
        setDeltaMovement(vel);
        setYRot(getYRot() + 1.6f);
        if (!(level() instanceof ServerLevel server))
            return;
        if (deathTime % 5 == 0) {
            double a = random.nextDouble() * Math.PI * 2, r = random.nextDouble() * 9;
            Danos.efectoExplosion(server, position().add(Math.cos(a) * r, random.nextDouble() * 4, Math.sin(a) * r), 0.8f + random.nextFloat() * 0.4f);
        }
        boolean suelo = getY() < server.getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ()) + 1.5;
        if (deathTime < MUERE && !suelo)
            return;
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            Danos.efectoExplosion(server, position().add(Math.cos(a) * (3 + i % 3 * 3), 0.5 + i % 4, Math.sin(a) * (3 + i % 3 * 3)), 0.5f);
        }
        Danos.particulas(server, ParticleTypes.GLOW, position().add(0, 1, 0), 200, 5, 0.8);
        Danos.particulas(server, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, position(), 60, 4, 0.03);
        TitanEntity.onda(server, new Vec3(getX(), server.getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ()), getZ()), 14);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_ESTALLIDO.get(), SoundSource.HOSTILE, 8f, 0.8f);
        server.broadcastEntityEvent(this, TIEMBLA);
        for (ServerPlayer p : server.getPlayers(x -> x.distanceToSqr(this) < 128 * 128))
            DefensaLogros.dar(p, "nodriza");
        remove(RemovalReason.KILLED);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == TIEMBLA)
            TemblorCliente.sumar(position(), 1.8f, 20, 80);
        else
            super.handleEntityEvent(id);
    }

    // ------------------------------------------------------------------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Generadores", entityData.get(GENERADORES));
        tag.putInt("Estado", getEstado());
        for (int i = 0; i < 4; i++)
            tag.putFloat("Dano" + i, danoGenerador[i]);
        if (casa != null) {
            tag.putDouble("CasaX", casa.x);
            tag.putDouble("CasaY", casa.y);
            tag.putDouble("CasaZ", casa.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Generadores"))
            entityData.set(GENERADORES, tag.getInt("Generadores"));
        // a medias de un ataque no se puede volver: sigue dando vueltas
        if (tag.contains("Estado"))
            entityData.set(ESTADO, tag.getInt("Estado") == LLEGA ? LLEGA : VUELA);
        for (int i = 0; i < 4; i++)
            danoGenerador[i] = tag.getFloat("Dano" + i);
        if (tag.contains("CasaX"))
            casa = new Vec3(tag.getDouble("CasaX"), tag.getDouble("CasaY"), tag.getDouble("CasaZ"));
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
    protected void pushEntities() {
    }

    @Override
    public boolean isInWall() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 224 * 224;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        AABB b = AABB.ofSize(position().add(0, 2, 0), 26, 12, 26);
        return getEstado() == RAYO ? b.minmax(new AABB(getDiana(), getDiana())) : getEstado() == TROPA ? b.expandTowards(0, -30, 0) : b;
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
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DefensaRegistro.SON_OVNI_CAE.get();
    }

    @Override
    protected float getSoundVolume() {
        return 6f;
    }

    @Override
    public float getVoicePitch() {
        return 0.5f;
    }
}
