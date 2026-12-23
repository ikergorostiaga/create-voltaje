package com.voltaje.defensa.asalto;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.camuflaje.Camuflaje;
import com.voltaje.defensa.client.TemblorCliente;
import com.voltaje.defensa.cuartel.SoldadoEntity;
import com.voltaje.defensa.nucleo.NucleoBlock;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.nucleo.Oleadas;
import com.voltaje.defensa.proyectil.BombaEntity;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;

/**
 * El Titán, el jefe final: un robot de diez bloques de alto. Su blindaje lo aguanta casi todo, así que hay que romperle las
 * rodillas: con cada una cae al suelo un rato y se le abre el pecho, donde lleva el reactor. Con las dos rotas, ya no lo puede cerrar.
 * Pisa, lanza bombas por encima de los muros y dispara un rayo por los ojos.
 */
public class TitanEntity extends Monster {

    /** Los modelos están hechos a la mitad. */
    public static final float ESCALA = 2;
    /** Cuánto baja el cuerpo al caer de rodillas, en bloques. */
    public static final double BAJA = 2.25;
    /** Andando; pisando fuerte; lanzando bombas; con el rayo (primero carga); de rodillas, con el pecho abierto. */
    public static final int ANDA = 0, PISOTON = 1, BOMBAS = 2, RAYO = 3, CAIDO = 4;
    /** En qué tick pisa, cuándo empieza y acaba el rayo, y cuánto se queda en el suelo. */
    public static final int PISA = 18, CARGA = 34, FIN_RAYO = 86, EN_EL_SUELO = 180;
    public static final int MUERE = 72;
    private static final int FIN_PISOTON = 36, FIN_BOMBAS = 46;
    private static final double ALCANCE = 38;
    private static final byte TIEMBLA = 61, PASO = 62;

    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(TitanEntity.class, EntityDataSerializers.INT);
    /** Un bit por cada rodilla rota. */
    private static final EntityDataAccessor<Integer> ROTAS = SynchedEntityData.defineId(TitanEntity.class, EntityDataSerializers.INT);
    /** Donde acaba el rayo. */
    private static final EntityDataAccessor<Vector3f> DIANA = SynchedEntityData.defineId(TitanEntity.class, EntityDataSerializers.VECTOR3);

    /** Una zona del cuerpo a la que se le puede dar. */
    public static class Parte extends PartEntity<TitanEntity> {

        private final EntityDimensions medida;
        /** Dónde está de pie y dónde de rodillas (el centro de su base; z es hacia delante). */
        private final Vec3 pie, rodillas;

        Parte(TitanEntity dueno, float ancho, float alto, Vec3 pie, Vec3 rodillas) {
            super(dueno);
            medida = EntityDimensions.scalable(ancho, alto);
            this.pie = pie;
            this.rodillas = rodillas;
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

    private final Parte rodillaI, rodillaD, pecho;
    private final Parte[] partes;
    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_defensa.titan"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_12);
    /** Ticks que lleva en lo que está haciendo (cada juego cuenta los suyos). */
    private int tiempo = 0;
    private int descanso = 60, embestida = 0, ultimo = 0, aviso = 0;
    private final float[] danoRodilla = new float[2];
    private double camino = 0;
    @Nullable
    private LivingEntity blanco;

    /** Para dibujarlo: cuánto está de rodillas, cuánto ha andado y cómo de abierto tiene el pecho. */
    public float cae, caeAntes, andado, andadoAntes, marcha, marchaAntes, abre, abreAntes;
    /** Para enseñarlo en pequeño en Ponder. */
    private float escala = 1;

    public TitanEntity(EntityType<? extends TitanEntity> type, Level level) {
        super(type, level);
        rodillaI = parte(1.6f, 1.6f, 1.2, 1.95, 0.45, 0.05, 0.4);
        rodillaD = parte(1.6f, 1.6f, -1.2, 1.95, 0.45, 0.05, 0.4);
        pecho = parte(2f, 2f, 0, 6.5, 1.2, 3.9, 2.1);
        partes = new Parte[] { rodillaI, rodillaD, pecho, parte(1.8f, 1.8f, 0, 9.3, 0.2, 6.6, 2.1), parte(3f, 3.8f, 0, 5.4, -0.5, 3.1, 0.3),
                parte(1.9f, 3.4f, 2.9, 5.4, 0, 3.1, 1), parte(1.9f, 3.4f, -2.9, 5.4, 0, 3.1, 1), parte(1.5f, 1.9f, 1.2, 0, 0, 0, -1.2),
                parte(1.5f, 1.9f, -1.2, 0, 0, 0, -1.2), parte(2.8f, 1.8f, 0, 3.6, -0.2, 1.5, 0) };
        // reserva los números de sus partes, como el dragón
        setId(ENTITY_COUNTER.getAndAdd(partes.length + 1) + 1);
        xpReward = 500;
    }

    private Parte parte(float ancho, float alto, double x, double y, double z, double yCaido, double zCaido) {
        return new Parte(this, ancho, alto, new Vec3(x, y, z), new Vec3(x, yCaido, zCaido));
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
                .add(Attributes.MAX_HEALTH, 600)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.ATTACK_DAMAGE, 20)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.MOVEMENT_SPEED, 0.17)
                .add(Attributes.STEP_HEIGHT, 2.1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ESTADO, ANDA).define(ROTAS, 0).define(DIANA, new Vector3f());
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

    /** Ticks que lleva en ese estado. */
    public float tiempo(float pt) {
        return tiempo + pt;
    }

    /** 0, la izquierda; 1, la derecha. */
    public boolean rota(int rodilla) {
        return (entityData.get(ROTAS) >> rodilla & 1) != 0;
    }

    /** El pecho está abierto: ahí se le hace daño de verdad. */
    public boolean abierto() {
        return getEstado() == CAIDO || entityData.get(ROTAS) == 3;
    }

    public Vec3 getDiana() {
        return new Vec3(entityData.get(DIANA));
    }

    public float getEscala() {
        return escala;
    }

    /** En pequeño y haciendo una sola cosa, como sale en Ponder. */
    public void posar(float escala, int estado, int rotas) {
        this.escala = escala;
        entityData.set(ESTADO, estado);
        entityData.set(ROTAS, rotas);
    }

    /** Todo lo lleva {@link #pensar}. */
    @Override
    protected void registerGoals() {
    }

    // ------------------------------------------------------------------ moverse

    /** De las medidas del cuerpo a la posición en el mundo. */
    private Vec3 aqui(double x, double y, double z) {
        return position().add(new Vec3(x, y, z).yRot(-yBodyRot * Mth.DEG_TO_RAD));
    }

    /** De dónde sale el rayo. */
    public Vec3 ojos() {
        Vec3 p = new Vec3(0, 10.3, 1.4).lerp(new Vec3(0, 7.6, 3), cae);
        return aqui(p.x, p.y, p.z);
    }

    @Override
    public void tick() {
        super.tick();
        tiempo++;
        caeAntes = cae;
        andadoAntes = andado;
        marchaAntes = marcha;
        abreAntes = abre;
        cae += ((getEstado() == CAIDO || isDeadOrDying() ? 1 : 0) - cae) * 0.16f;
        abre += ((abierto() ? 1 : 0) - abre) * 0.2f;
        double d = Math.sqrt(Mth.square(getX() - xo) + Mth.square(getZ() - zo));
        andado += (float) d;
        marcha += ((float) Math.min(1, d * 14) - marcha) * 0.2f;
        for (Parte p : partes) {
            p.xo = p.xOld = p.getX();
            p.yo = p.yOld = p.getY();
            p.zo = p.zOld = p.getZ();
            Vec3 v = p.pie.lerp(p.rodillas, cae);
            v = aqui(v.x, v.y, v.z);
            p.setPos(v.x, v.y, v.z);
        }
        if (level().isClientSide && isAlive())
            humo();
    }

    /** Lo que se ve salir de él: chispas de las rodillas rotas y el aire que se traga antes del rayo. */
    private void humo() {
        for (int i = 0; i < 2; i++)
            if (rota(i) && random.nextInt(3) == 0) {
                Vec3 p = (i == 0 ? rodillaI : rodillaD).getBoundingBox().getCenter();
                level().addParticle(random.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 0, 0.06, 0);
            }
        if (abierto() && random.nextInt(2) == 0) {
            Vec3 p = pecho.getBoundingBox().getCenter();
            level().addParticle(ParticleTypes.SMALL_FLAME, p.x + random.nextGaussian() * 0.5, p.y + random.nextGaussian() * 0.5, p.z + random.nextGaussian() * 0.5, 0, 0.08, 0);
        }
        if (getEstado() == RAYO && tiempo < CARGA)
            for (int i = 0; i < 4; i++) {
                Vec3 o = ojos(), r = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(3);
                level().addParticle(ParticleTypes.FLAME, o.x + r.x, o.y + r.y, o.z + r.z, -r.x * 0.08, -r.y * 0.08, -r.z * 0.08);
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

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
        pensar((ServerLevel) level());
    }

    private void cambiar(int estado) {
        entityData.set(ESTADO, estado);
        tiempo = 0;
    }

    private void pensar(ServerLevel server) {
        if (embestida > 0)
            embestida--;
        if (aviso > 0)
            aviso--;
        if (tickCount % 10 == 0 || blanco != null && !vale(blanco))
            blanco = server.getNearestEntity(server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(ALCANCE, 16, ALCANCE), this::vale),
                    net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat().range(ALCANCE * 2).ignoreLineOfSight(), this, getX(), getY(), getZ());
        // las pisadas
        camino += Math.sqrt(Mth.square(getX() - xo) + Mth.square(getZ() - zo));
        if (camino > 3.4 && onGround()) {
            camino = 0;
            server.playSound(null, blockPosition(), DefensaRegistro.SON_TITAN_PASO.get(), SoundSource.HOSTILE, 2.2f, 0.9f + random.nextFloat() * 0.15f);
            server.broadcastEntityEvent(this, PASO);
        }
        if (blanco != null)
            getLookControl().setLookAt(blanco, 6, 30);
        switch (getEstado()) {
            case ANDA -> andar(server);
            case PISOTON -> {
                if (tiempo == PISA)
                    pisar(server);
                if (tiempo >= FIN_PISOTON)
                    descansar();
            }
            case BOMBAS -> {
                if (tiempo >= 12 && tiempo <= 37 && tiempo % 5 == 2)
                    bomba(server);
                if (tiempo >= FIN_BOMBAS)
                    descansar();
            }
            case RAYO -> rayo(server);
            default -> {
                if (tiempo >= EN_EL_SUELO) {
                    server.playSound(null, blockPosition(), DefensaRegistro.SON_TITAN.get(), SoundSource.HOSTILE, 4f, 0.9f);
                    descansar();
                }
            }
        }
    }

    private void descansar() {
        cambiar(ANDA);
        // con las dos rodillas rotas está furioso
        descanso = entityData.get(ROTAS) == 3 ? 24 : 55 + random.nextInt(30);
    }

    private void andar(ServerLevel server) {
        NucleoBlockEntity n = nucleo();
        Vec3 meta = n != null ? n.getBlockPos().getCenter() : blanco != null ? blanco.position() : null;
        double lejos = meta == null ? 0 : meta.subtract(position()).horizontalDistance();
        if (meta != null && lejos > (n != null ? 4.5 : 5)) {
            getMoveControl().setWantedPosition(meta.x, getY(), meta.z, entityData.get(ROTAS) == 3 ? 1.25 : 1);
            if (horizontalCollision)
                embestir(server, meta);
        }
        if (tickCount % 4 == 0)
            apartar(server);
        if (--descanso > 0)
            return;
        double d = blanco == null ? 999 : blanco.position().subtract(position()).horizontalDistance();
        if (n != null && lejos < 6.5 || d < 7.5) {
            cambiar(PISOTON);
        } else if (blanco != null) {
            // no repite dos veces seguidas lo mismo
            ultimo = ultimo == RAYO ? BOMBAS : ultimo == BOMBAS ? RAYO : random.nextBoolean() ? RAYO : BOMBAS;
            cambiar(ultimo);
            if (ultimo == RAYO) {
                entityData.set(DIANA, blanco.position().toVector3f());
                server.playSound(null, blockPosition(), DefensaRegistro.SON_TITAN_RAYO.get(), SoundSource.HOSTILE, 4f, 1f);
            }
        } else if (n != null && lejos < ALCANCE && random.nextInt(60) == 0) {
            cambiar(BOMBAS);
        }
    }

    /** Las hojas, los troncos y las cosas blandas no lo paran. */
    private void apartar(ServerLevel server) {
        if (!EventHooks.canEntityGrief(server, this))
            return;
        AABB b = getBoundingBox().inflate(0.7, 0, 0.7);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(b.minX, b.minY + 1, b.minZ), BlockPos.containing(b.maxX, b.maxY, b.maxZ))) {
            BlockState st = server.getBlockState(p);
            if (!st.isAir() && (st.is(BlockTags.LEAVES) || st.is(BlockTags.LOGS) || st.getDestroySpeed(server, p) >= 0 && st.getDestroySpeed(server, p) < 0.5f && !st.hasBlockEntity()))
                server.destroyBlock(p, random.nextInt(4) == 0, this);
        }
    }

    /** Contra un muro: le da un empujón con todo el cuerpo. */
    private void embestir(ServerLevel server, Vec3 hacia) {
        if (embestida > 0 || !EventHooks.canEntityGrief(server, this))
            return;
        embestida = 24;
        Vec3 d = hacia.subtract(position()).multiply(1, 0, 1).normalize();
        AABB b = getBoundingBox().move(d.scale(1.6)).setMinY(getY() + 0.1);
        boolean algo = false;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(b.minX, b.minY, b.minZ), BlockPos.containing(b.maxX, b.maxY, b.maxZ)))
            algo |= romper(server, p.immutable(), 12);
        if (algo) {
            server.playSound(null, blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 2f, 0.5f);
            server.broadcastEntityEvent(this, PASO);
        }
    }

    /** Rompe un bloque si es más blando que eso; los blindados se agrietan. */
    private boolean romper(ServerLevel server, BlockPos p, float dureza) {
        BlockState st = server.getBlockState(p);
        if (st.isAir() || st.getCollisionShape(server, p).isEmpty())
            return false;
        if (st.getBlock() instanceof MuroBlindadoBlock) {
            MuroBlindadoBlock.agrietar(server, p);
            return true;
        }
        float d = st.getDestroySpeed(server, p);
        if (d < 0 || d >= dureza || st.is(BlockTags.WITHER_IMMUNE) || st.getBlock() instanceof NucleoBlock)
            return false;
        return server.destroyBlock(p, random.nextInt(3) == 0, this);
    }

    // ------------------------------------------------------------------ lo que hace

    /** La onda de un pisotón (también la usa el Corazón del Titán): un anillo de tierra que sale por los aires. */
    public static void onda(ServerLevel server, Vec3 c, double radio) {
        BlockState st = server.getBlockState(BlockPos.containing(c.x, c.y - 0.5, c.z));
        BlockParticleOption tierra = new BlockParticleOption(ParticleTypes.DUST_PILLAR, st.isAir() ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : st);
        for (int a = 0; a < 40; a++) {
            Vec3 d = new Vec3(Math.cos(a * Math.PI / 20), 0, Math.sin(a * Math.PI / 20));
            for (double r = radio * 0.35; r <= radio; r += radio * 0.32)
                Danos.particulas(server, tierra, c.add(d.scale(r)).add(0, 0.2, 0), 3, 0.2, 0.2);
        }
        Danos.particulas(server, ParticleTypes.EXPLOSION, c.add(0, 0.5, 0), 6, radio * 0.25, 0);
        Danos.particulas(server, ParticleTypes.CAMPFIRE_COSY_SMOKE, c.add(0, 0.4, 0), 24, radio * 0.35, 0.03);
        server.playSound(null, c.x, c.y, c.z, DefensaRegistro.SON_TITAN_PASO.get(), SoundSource.HOSTILE, 4f, 0.7f);
        server.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6f, 0.55f);
    }

    private void pisar(ServerLevel server) {
        Vec3 c = aqui(-1.2, 0, 2.2);
        double radio = 8;
        onda(server, c, radio);
        server.broadcastEntityEvent(this, TIEMBLA);
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, radio * 2, 7, radio * 2), x -> !(x instanceof Enemy) && x.isAlive())) {
            double d = e.position().subtract(c).horizontalDistance();
            if (d > radio)
                continue;
            // el que salta a tiempo solo se lleva el empujón
            boolean salta = !e.onGround() && e.getY() > c.y + 0.6;
            e.hurt(damageSources().mobAttack(this), (float) ((salta ? 5 : 18) * (1 - 0.6 * d / radio)));
            Vec3 fuera = e.position().subtract(c).multiply(1, 0, 1).normalize();
            e.setDeltaMovement(fuera.x * 0.7, 0.75, fuera.z * 0.7);
            e.hurtMarked = true;
        }
        NucleoBlockEntity n = nucleo();
        if (n != null && n.getBlockPos().getCenter().distanceToSqr(c) < radio * radio)
            n.danar(25);
        if (!EventHooks.canEntityGrief(server, this))
            return;
        BlockPos o = BlockPos.containing(c);
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-4, 0, -4), o.offset(4, 4, 4)))
            if (p.distSqr(o) < 18 && !server.getBlockState(p).hasBlockEntity() && random.nextInt(3) > 0)
                romper(server, p.immutable(), 6);
    }

    private void bomba(ServerLevel server) {
        NucleoBlockEntity n = nucleo();
        Vec3 meta = blanco != null ? blanco.position().add(blanco.getDeltaMovement().multiply(20, 0, 20)) : n != null ? n.getBlockPos().getCenter() : aqui(0, 0, 14);
        int lado = tiempo / 5 % 2 == 0 ? 1 : -1;
        Vec3 boca = aqui(2.9 * lado, 9.4, 0.2);
        BombaEntity.lanzar(server, this, boca, meta.add(random.nextGaussian() * 2.2, 0, random.nextGaussian() * 2.2), 38);
        Danos.particulas(server, ParticleTypes.LARGE_SMOKE, boca, 10, 0.2, 0.05);
        Danos.particulas(server, ParticleTypes.FLAME, boca, 8, 0.15, 0.08);
        server.playSound(null, boca.x, boca.y, boca.z, DefensaRegistro.SON_MORTERO.get(), SoundSource.HOSTILE, 2.5f, 0.8f);
    }

    /** Carga (da tiempo a esconderse) y luego barre el suelo persiguiendo a su blanco, pero más despacio de lo que se corre. */
    private void rayo(ServerLevel server) {
        if (tiempo > FIN_RAYO || blanco == null && tiempo < CARGA) {
            descansar();
            return;
        }
        Vec3 diana = getDiana();
        if (blanco != null) {
            Vec3 d = blanco.position().add(0, 0.4, 0).subtract(diana);
            double corre = tiempo < CARGA ? 0.6 : 0.2;
            diana = d.length() < corre ? blanco.position().add(0, 0.4, 0) : diana.add(d.normalize().scale(corre));
        }
        // gira todo el cuerpo hacia donde dispara
        Vec3 h = diana.subtract(position());
        setYRot(Mth.approachDegrees(getYRot(), (float) Math.toDegrees(Math.atan2(-h.x, h.z)), 4));
        yBodyRot = getYRot();
        entityData.set(DIANA, diana.toVector3f());
        if (tiempo < CARGA)
            return;
        Vec3 ojo = ojos(), dir = diana.subtract(ojo).normalize();
        BlockHitResult b = server.clip(new ClipContext(ojo, ojo.add(dir.scale(60)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 fin = b.getLocation();
        entityData.set(DIANA, fin.toVector3f());
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, new AABB(ojo, fin).inflate(1), x -> !(x instanceof Enemy) && x.isAlive()))
            if (e.getBoundingBox().inflate(0.6).clip(ojo, fin.add(dir)).isPresent() && tiempo % 5 == 0) {
                e.invulnerableTime = 0;
                e.hurt(damageSources().mobAttack(this), 5);
                e.igniteForSeconds(3);
            }
        if (b.getType() == HitResult.Type.MISS || tiempo % 3 != 0)
            return;
        Danos.particulas(server, ParticleTypes.LAVA, fin, 4, 0.2, 0.1);
        Danos.particulas(server, ParticleTypes.LARGE_SMOKE, fin, 5, 0.3, 0.04);
        NucleoBlockEntity n = nucleo();
        if (n != null && n.getBlockPos().getCenter().distanceToSqr(fin) < 4)
            n.danar(3);
        if (!EventHooks.canEntityGrief(server, this))
            return;
        BlockPos p = b.getBlockPos();
        if (!server.getBlockState(p).hasBlockEntity())
            romper(server, p, 8);
        BlockPos encima = BlockPos.containing(fin.add(0, 0.3, 0));
        if (random.nextInt(4) == 0 && server.getBlockState(encima).isAir() && net.minecraft.world.level.block.BaseFireBlock.canBePlacedAt(server, encima, net.minecraft.core.Direction.UP))
            server.setBlockAndUpdate(encima, net.minecraft.world.level.block.BaseFireBlock.getState(server, encima));
    }

    // ------------------------------------------------------------------ daño

    /** Lo que aguanta cada rodilla. */
    private float aguante() {
        return getMaxHealth() * 0.13f;
    }

    /** A qué parte está apuntando ese jugador, o null. */
    @Nullable
    private Parte apuntada(Player j) {
        Vec3 a = j.getEyePosition(), b = a.add(j.getLookAngle().scale(128));
        Parte mejor = null;
        double cerca = Double.MAX_VALUE;
        for (Parte p : partes) {
            var c = p.getBoundingBox().inflate(0.15).clip(a, b);
            if (c.isPresent() && c.get().distanceToSqr(a) < cerca) {
                cerca = c.get().distanceToSqr(a);
                mejor = p;
            }
        }
        return mejor;
    }

    /** Lo que le llega sin decir en qué parte: las torretas, las explosiones... */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        // las armas de los vehículos van a donde mira el que los lleva
        Parte p = source.is(Danos.TORRETA) && lastHurtByPlayer != null && lastHurtByPlayer.getRootVehicle() instanceof VehiculoBlindado ? apuntada(lastHurtByPlayer) : null;
        return danar(p, source, amount);
    }

    private boolean danar(@Nullable Parte p, DamageSource s, float a) {
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return super.hurt(s, a);
        if (!(level() instanceof ServerLevel server) || isDeadOrDying() || isInvulnerableTo(s))
            return false;
        float k = abierto() ? 0.5f : 0.3f;
        int r = p == rodillaI ? 0 : p == rodillaD ? 1 : -1;
        if (p == pecho && abierto()) {
            k = 1.6f;
            Vec3 c = pecho.getBoundingBox().getCenter();
            Danos.particulas(server, ParticleTypes.LAVA, c, 3, 0.4, 0);
        } else if (r >= 0 && !rota(r)) {
            rodilla(server, r, a);
        } else if (p == null && (s.is(Danos.TORRETA) || s.is(Danos.PERFORANTE))) {
            // las torretas le dan a todo: un poco también a la rodilla que le quede sana
            int cual = !rota(0) ? 0 : !rota(1) ? 1 : -1;
            if (cual >= 0 && getEstado() != CAIDO)
                rodilla(server, cual, a * 0.35f);
        } else if (p != null && r < 0) {
            server.playSound(null, p.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 0.8f, 0.6f);
            if (s.getEntity() instanceof ServerPlayer j && aviso == 0) {
                aviso = 100;
                j.displayClientMessage(Component.literal(abierto() ? "¡Al reactor del pecho!" : "El blindaje lo para casi todo: ¡a las rodillas!").withStyle(ChatFormatting.GOLD), true);
            }
        }
        return super.hurt(s, a * k);
    }

    private void rodilla(ServerLevel server, int r, float a) {
        danoRodilla[r] += a;
        Vec3 c = (r == 0 ? rodillaI : rodillaD).getBoundingBox().getCenter();
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 6, 0.4, 0.4, 0.4, 0.2);
        if (danoRodilla[r] < aguante())
            return;
        entityData.set(ROTAS, entityData.get(ROTAS) | 1 << r);
        cambiar(CAIDO);
        Danos.efectoExplosion(server, c, 0.8f);
        server.broadcastEntityEvent(this, TIEMBLA);
        server.playSound(null, blockPosition(), DefensaRegistro.SON_TITAN.get(), SoundSource.HOSTILE, 4f, 0.6f);
        for (ServerPlayer j : server.getPlayers(x -> x.distanceToSqr(this) < 80 * 80))
            j.displayClientMessage(Component.literal(entityData.get(ROTAS) == 3 ? "¡Las dos rodillas rotas! Ya no puede cerrar el pecho" : "¡Rodilla rota! Se le ha abierto el pecho")
                    .withStyle(ChatFormatting.GREEN), true);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypes.IN_WALL) || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypes.CACTUS) || source.is(DamageTypes.SWEET_BERRY_BUSH);
    }

    /** Se arrodilla, le van reventando cosas y al final explota el reactor. */
    @Override
    protected void tickDeath() {
        ++deathTime;
        if (!(level() instanceof ServerLevel server))
            return;
        if (deathTime % 6 == 0 && deathTime < MUERE - 8) {
            Parte p = partes[random.nextInt(partes.length)];
            Danos.efectoExplosion(server, p.getBoundingBox().getCenter(), 0.9f + random.nextFloat() * 0.3f);
        }
        if (deathTime >= MUERE) {
            for (int i = 0; i < 7; i++)
                Danos.efectoExplosion(server, position().add(random.nextGaussian() * 2, 1 + random.nextDouble() * 6, random.nextGaussian() * 2), 0.5f);
            onda(server, position(), 9);
            server.broadcastEntityEvent(this, TIEMBLA);
            remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == TIEMBLA)
            TemblorCliente.sumar(position(), 1.7f, 16, 50);
        else if (id == PASO)
            TemblorCliente.sumar(position(), 0.35f, 7, 30);
        else
            super.handleEntityEvent(id);
    }

    // ------------------------------------------------------------------

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Rotas", entityData.get(ROTAS));
        tag.putFloat("RodillaI", danoRodilla[0]);
        tag.putFloat("RodillaD", danoRodilla[1]);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ROTAS, tag.getInt("Rotas"));
        danoRodilla[0] = tag.getFloat("RodillaI");
        danoRodilla[1] = tag.getFloat("RodillaD");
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

    /** Con ese peso no salta: sube los escalones andando. */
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
        return getEstado() == RAYO ? getBoundingBox().inflate(4).minmax(new AABB(getDiana(), getDiana())) : getBoundingBox().inflate(4);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return DefensaRegistro.SON_TITAN.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 260;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return DefensaRegistro.SON_TITAN.get();
    }

    @Override
    protected float getSoundVolume() {
        return 2.5f;
    }

    @Override
    public float getVoicePitch() {
        return 0.5f;
    }
}
