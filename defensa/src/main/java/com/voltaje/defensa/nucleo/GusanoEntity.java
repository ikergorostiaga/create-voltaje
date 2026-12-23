package com.voltaje.defensa.nucleo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;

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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;

/**
 * El Gusano de acero: viaja por debajo del suelo, donde nada le da, y sale de golpe delante de ti o del núcleo. Todo el rato
 * que pasa fuera se le puede disparar, también a los anillos del cuerpo.
 */
public class GusanoEntity extends Monster {

    /** Cuántos anillos lleva detrás de la cabeza, y a qué distancia van uno de otro. */
    public static final int ANILLOS = 14;
    public static final double PASO = 1.35;
    /** Los ticks que tarda en meterse entero. */
    private static final int METERSE = 34;
    /** Cuántas partes del cuerpo se pueden golpear. */
    private static final int PARTES = 7;

    /** Va por debajo; avisa de dónde va a salir; salta; se queda un rato fuera, mordiendo; vuelve a meterse. */
    public static final int BAJO = 0, AVISO = 1, SALTO = 2, FUERA = 3;
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(GusanoEntity.class, EntityDataSerializers.INT);

    /** Un trozo del cuerpo que se puede golpear. */
    public static class Trozo extends PartEntity<GusanoEntity> {

        Trozo(GusanoEntity dueno) {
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
        public boolean hurt(DamageSource source, float amount) {
            return !isInvulnerableTo(source) && getParent().hurt(source, amount * 0.7f);
        }

        @Override
        public boolean is(Entity e) {
            return this == e || getParent() == e;
        }

        @Override
        public net.minecraft.world.entity.EntityDimensions getDimensions(net.minecraft.world.entity.Pose pose) {
            return net.minecraft.world.entity.EntityDimensions.scalable(1.5f, 1.5f);
        }

        @Override
        public boolean shouldBeSaved() {
            return false;
        }
    }

    private final Trozo[] trozos = new Trozo[PARTES];
    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_defensa.gusano_acero"),
            BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
    /** Por dónde ha pasado la cabeza, lo más nuevo primero: por ahí va el cuerpo. */
    private final Deque<Vec3> rastro = new ArrayDeque<>();
    private int tiempo = 0, saltos = 0, mordisco = 0;
    private Vec3 meta = Vec3.ZERO;
    /** Hacia dónde se aleja al meterse, para que entre el cuerpo entero (ZERO al aparecer). */
    private Vec3 huida = Vec3.ZERO;
    /** Para dibujarlo en pequeño en Ponder. */
    private float escala = 1;

    public GusanoEntity(EntityType<? extends GusanoEntity> type, Level level) {
        super(type, level);
        for (int i = 0; i < PARTES; i++)
            trozos[i] = new Trozo(this);
        // reserva los números de sus partes, como el dragón
        setId(ENTITY_COUNTER.getAndAdd(PARTES + 1) + 1);
        noPhysics = true;
        setNoGravity(true);
        xpReward = 120;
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
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 380)
                .add(Attributes.ARMOR, 12)
                .add(Attributes.ATTACK_DAMAGE, 16)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ESTADO, BAJO);
    }

    public int getEstado() {
        return entityData.get(ESTADO);
    }

    /** En pequeño y fuera del suelo, como sale en Ponder. */
    public void setEscala(float escala) {
        this.escala = escala;
        entityData.set(ESTADO, SALTO);
    }

    public float getEscala() {
        return escala;
    }

    /** Si está debajo del suelo y no se le puede hacer nada. */
    public boolean enterrado() {
        return getEstado() == BAJO || getEstado() == AVISO;
    }

    /** Lo que suelta sale siempre encima del suelo, aunque muera con la cabeza metida dentro. */
    @Nullable
    @Override
    public ItemEntity spawnAtLocation(ItemStack stack, float alto) {
        ItemEntity e = super.spawnAtLocation(stack, alto);
        if (e != null && level() instanceof ServerLevel server)
            e.setPos(e.getX(), Math.max(e.getY(), suelo(server, e.getX(), e.getZ()) + 0.3), e.getZ());
        return e;
    }

    /** Sus objetivos no andan: todo lo lleva {@link #mover}. */
    @Override
    protected void registerGoals() {
    }

    // ------------------------------------------------------------------ moverse

    @Override
    public void tick() {
        noPhysics = true;
        super.tick();
        setNoGravity(true);
        if (rastro.isEmpty() || rastro.peekFirst().distanceToSqr(position()) > 0.01) {
            rastro.addFirst(position());
            while (rastro.size() > 260)
                rastro.removeLast();
        }
        List<Vec3> cuerpo = cuerpo(PARTES, PASO * 2);
        for (int i = 0; i < PARTES; i++) {
            Vec3 p = cuerpo.get(i);
            trozos[i].xo = trozos[i].xOld = trozos[i].getX();
            trozos[i].yo = trozos[i].yOld = trozos[i].getY();
            trozos[i].zo = trozos[i].zOld = trozos[i].getZ();
            trozos[i].setPos(p.x, p.y, p.z);
        }
        if (level().isClientSide && isAlive() && enterrado())
            surco();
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
        // recién nacido aún no tiene camino: los que faltan van todos debajo
        while (l.size() < n)
            l.add(antes.add(0, -0.4 * (l.size() + 1), 0));
        return l;
    }

    /** Por dónde pasa, la tierra se levanta. */
    private void surco() {
        // el juego del jugador solo conoce esta altura (la de NO_LEAVES no se la manda el servidor)
        BlockPos p = level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, blockPosition()).below();
        BlockState st = level().getBlockState(p);
        if (st.isAir() || Math.abs(p.getY() - getY()) > 12)
            return;
        int n = getEstado() == AVISO ? 14 : 4;
        double r = getEstado() == AVISO ? 1.8 : 0.9;
        for (int i = 0; i < n; i++)
            level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), getX() + (random.nextDouble() - 0.5) * 2 * r, p.getY() + 1.1,
                    getZ() + (random.nextDouble() - 0.5) * 2 * r, 0, 0.25 + random.nextDouble() * 0.3, 0);
    }

    @Override
    public void travel(Vec3 v) {
        // se mueve solo, en mover()
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
        mover((ServerLevel) level());
    }

    @Nullable
    private NucleoBlockEntity nucleo() {
        if (!getPersistentData().contains(Oleadas.ETIQUETA))
            return null;
        BlockPos p = BlockPos.of(getPersistentData().getLong(Oleadas.ETIQUETA));
        return level().isLoaded(p) && level().getBlockEntity(p) instanceof NucleoBlockEntity n && n.enCurso() ? n : null;
    }

    /** A quién va: a un jugador que tenga cerca o, si no, al núcleo. Una de cada tres veces, siempre al núcleo. */
    private Vec3 elegir(ServerLevel server) {
        NucleoBlockEntity n = nucleo();
        LivingEntity e = server.getNearestEntity(server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(40, 24, 40),
                x -> x.isAlive() && (x instanceof Player p ? !p.isCreative() && !p.isSpectator() : x instanceof com.voltaje.defensa.cuartel.SoldadoEntity)),
                net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat().range(60).ignoreLineOfSight(), this, getX(), getY(), getZ());
        if (n != null && (e == null || saltos % 3 == 2))
            return n.getBlockPos().getCenter();
        return e != null ? e.position() : position().add((random.nextDouble() - 0.5) * 24, 0, (random.nextDouble() - 0.5) * 24);
    }

    private double suelo(ServerLevel server, double x, double z) {
        return server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
    }

    private void mover(ServerLevel server) {
        tiempo++;
        Vec3 v = getDeltaMovement();
        switch (getEstado()) {
            case BAJO -> {
                if (tiempo == 1 || tiempo % 20 == 0)
                    meta = elegir(server);
                Vec3 d = meta.subtract(position()).multiply(1, 0, 1);
                double lejos = d.length(), hondo = suelo(server, getX(), getZ()) - 5;
                // recién metido sigue de largo: si se parase, medio cuerpo se quedaría fuera, tieso
                if (tiempo <= METERSE && huida != Vec3.ZERO) {
                    v = new Vec3(Mth.lerp(0.25, v.x, huida.x * 0.65), Mth.clamp((hondo - getY()) * 0.25, -0.7, 0.5), Mth.lerp(0.25, v.z, huida.z * 0.65));
                    break;
                }
                // se para a unos bloques: el salto lo lleva hasta allí
                if (tiempo > 50 && lejos < 7 || tiempo > 400) {
                    cambiar(AVISO);
                    v = Vec3.ZERO;
                } else {
                    Vec3 quiere = lejos < 0.5 ? Vec3.ZERO : d.normalize().scale(0.42);
                    v = new Vec3(Mth.lerp(0.12, v.x, quiere.x), Mth.clamp((hondo - getY()) * 0.2, -0.5, 0.5), Mth.lerp(0.12, v.z, quiere.z));
                }
                if (tiempo % 16 == 0)
                    server.playSound(null, blockPosition(), DefensaRegistro.SON_GUSANO.get(), SoundSource.HOSTILE, 1.2f, 0.6f);
            }
            case AVISO -> {
                // un segundo y medio temblando antes de salir
                v = new Vec3(0, Mth.clamp((suelo(server, getX(), getZ()) - 4 - getY()) * 0.3, -0.5, 0.5), 0);
                if (tiempo % 8 == 0)
                    server.playSound(null, blockPosition(), DefensaRegistro.SON_GUSANO.get(), SoundSource.HOSTILE, 1.8f, 0.9f + tiempo * 0.01f);
                if (tiempo >= 30) {
                    meta = elegir(server);
                    Vec3 d = meta.subtract(position()).multiply(1, 0, 1);
                    if (d.length() < 5) {
                        // lo tiene justo encima: sale debajo de él y cae al otro lado, haciendo un arco (y no un poste)
                        double a = random.nextDouble() * Math.PI * 2;
                        d = (d.length() < 0.5 ? new Vec3(Math.cos(a), 0, Math.sin(a)) : d.normalize()).scale(5.5);
                    }
                    Vec3 h = d.normalize().scale(Math.min(12, d.length()) / 30);
                    v = new Vec3(h.x, 1.12, h.z);
                    cambiar(SALTO);
                    reventar(server, 3.5, 10);
                }
            }
            case SALTO -> {
                v = v.add(0, -0.052, 0);
                golpear(server);
                // cae: si es junto al núcleo se queda mordiendo; si no, se vuelve a meter
                if (v.y < 0 && getY() < suelo(server, getX(), getZ()) + 0.5) {
                    reventar(server, 4, 14);
                    NucleoBlockEntity n = nucleo();
                    if (n != null && n.getBlockPos().getCenter().distanceToSqr(position()) < 49)
                        cambiar(FUERA);
                    else {
                        saltos++;
                        cambiar(BAJO);
                        huida = v.multiply(1, 0, 1).normalize();
                        v = new Vec3(v.x, -0.5, v.z);
                    }
                }
            }
            default -> {
                // levantado delante del núcleo, dándole mordiscos
                NucleoBlockEntity n = nucleo();
                if (n == null || tiempo > 130) {
                    saltos++;
                    cambiar(BAJO);
                    double a = random.nextDouble() * Math.PI * 2;
                    huida = new Vec3(Math.cos(a), 0, Math.sin(a));
                    v = new Vec3(0, -0.6, 0);
                    break;
                }
                Vec3 c = n.getBlockPos().getCenter(), lado = position().subtract(c).multiply(1, 0, 1);
                lado = lado.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : lado.normalize();
                boolean muerde = tiempo % 26 < 7;
                Vec3 donde = muerde ? c.add(0, 1.2, 0).add(lado.scale(1.4)) : c.add(lado.scale(3.6)).add(0, 4 + Math.sin(tiempo * 0.12) * 0.6, 0);
                v = donde.subtract(position()).scale(muerde ? 0.35 : 0.16);
                if (tiempo % 26 == 6) {
                    n.danar(12);
                    server.playSound(null, blockPosition(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.HOSTILE, 1.5f, 0.5f);
                }
                golpear(server);
            }
        }
        setDeltaMovement(v);
        setPos(position().add(v));
        if (getEstado() == FUERA && nucleo() != null)
            v = nucleo().getBlockPos().getCenter().subtract(position());
        if (v.lengthSqr() > 1e-4) {
            float yaw = (float) Math.toDegrees(Math.atan2(-v.x, v.z)), pitch = (float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance()));
            setYRot(v.horizontalDistanceSqr() < 1e-3 ? getYRot() : yaw);
            setXRot(pitch);
            yBodyRot = yHeadRot = getYRot();
        }
    }

    private void cambiar(int estado) {
        entityData.set(ESTADO, estado);
        tiempo = 0;
    }

    /** Lo que toca la cabeza o el cuerpo mientras está fuera se lleva un golpe. */
    private void golpear(ServerLevel server) {
        if (mordisco > 0) {
            mordisco--;
            return;
        }
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.6), x -> x != this && !(x instanceof Enemy) && x.isAlive())) {
            mordisco = 10;
            e.hurt(damageSources().mobAttack(this), 14);
            e.setDeltaMovement(e.getDeltaMovement().add(getDeltaMovement().multiply(0.6, 0, 0.6)).add(0, 0.5, 0));
            e.hurtMarked = true;
        }
    }

    /** Al salir y al caer: revienta el suelo, lanza por los aires a los de alrededor y agrieta los muros. */
    private void reventar(ServerLevel server, double radio, float dano) {
        double y = suelo(server, getX(), getZ());
        Vec3 c = new Vec3(getX(), y, getZ());
        BlockState st = server.getBlockState(BlockPos.containing(c).below());
        // un surtidor de tierra que se ve de lejos
        Vec3 tierra = c.add(0, 0.8, 0);
        if (!st.isAir()) {
            Danos.particulas(server, new BlockParticleOption(ParticleTypes.BLOCK, st), tierra, 200, radio * 0.4, 0.5);
            Danos.particulas(server, new BlockParticleOption(ParticleTypes.DUST_PILLAR, st), tierra, 120, radio * 0.3, 0.6);
        }
        Danos.particulas(server, ParticleTypes.CAMPFIRE_COSY_SMOKE, tierra, 18, radio * 0.35, 0.04);
        server.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 1.6f, 0.7f);
        server.playSound(null, c.x, c.y, c.z, DefensaRegistro.SON_GUSANO.get(), SoundSource.HOSTILE, 2.5f, 1.3f);
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, radio * 2, 5, radio * 2), x -> !(x instanceof Enemy) && x.isAlive())) {
            e.hurt(damageSources().mobAttack(this), dano);
            e.setDeltaMovement(e.getDeltaMovement().add(0, 0.7, 0));
            e.hurtMarked = true;
        }
        if (!EventHooks.canEntityGrief(server, this))
            return;
        int r = Mth.ceil(radio);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(c).offset(-r, -1, -r), BlockPos.containing(c).offset(r, 4, r))) {
            BlockState s = server.getBlockState(p);
            if (s.isAir() || p.getCenter().distanceToSqr(c) > radio * radio)
                continue;
            if (s.getBlock() instanceof MuroBlindadoBlock) {
                MuroBlindadoBlock.agrietar(server, p.immutable());
                continue;
            }
            float dureza = s.getDestroySpeed(server, p);
            // el suelo se queda, y los cofres y las máquinas también: solo rompe lo que haya encima y no sea muy duro
            if (p.getY() >= c.y && !s.hasBlockEntity() && dureza >= 0 && dureza < 10 && !s.is(BlockTags.WITHER_IMMUNE) && random.nextInt(3) > 0)
                server.destroyBlock(p, true, this);
        }
    }

    // ------------------------------------------------------------------ daño

    /** Debajo del suelo no le da nada. */
    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return super.isInvulnerableTo(source) || !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && (enterrado() || source.is(DamageTypeTags.IS_FALL)
                || source.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) || source.is(DamageTypeTags.IS_DROWNING) || source.is(DamageTypeTags.IS_FIRE));
    }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (level() instanceof ServerLevel server && deathTime % 3 == 0) {
            // revienta anillo a anillo
            List<Vec3> l = cuerpo(ANILLOS, PASO);
            Danos.efectoExplosion(server, l.get(Math.min(ANILLOS - 1, deathTime * ANILLOS / 20)), 0.7f);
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
        return d < 128 * 128;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(ANILLOS * PASO);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.45f;
    }
}
