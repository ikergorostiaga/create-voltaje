package com.voltaje.espacio.venus;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El coloso de magma, el jefe del suelo de Venus: duerme hecho una montaña en su trono de basalto. Despierto golpea el suelo con los dos
 * puños (la onda se esquiva saltando), arranca pedruscos y los tira, y ruge con el pecho abierto mientras llueve magma. Su coraza lo para
 * casi todo: hay que darle en el corazón cuando lo enseña, o agrietarla con una cápsula de frío.
 */
public class ColosoEntity extends Monster {

    public static final int DORMIDO = 0, DESPIERTA = 1, ANDA = 2, GOLPE = 3, LANZA = 4, LLUVIA = 5, ABIERTO = 6;
    /** Los ticks de cada cosa: lo que tarda en levantarse, cuándo pega el golpe, cuándo suelta la piedra. */
    public static final int LEVANTA = 46, IMPACTO = 24, GOLPEA = 48, SUELTA = 30, TIRA = 44, LLUEVE = 110, GRIETA = 110;
    /** Lo que corre la onda por tick y hasta dónde llega. */
    public static final double ONDA = 0.62, ALCANCE = 17;
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(ColosoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FURIA = SynchedEntityData.defineId(ColosoEntity.class, EntityDataSerializers.BOOLEAN);

    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_espacio.coloso"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
    private int tiempo = 0, espera = 40, solo = 0, frio = 0;
    /** Lo que lleva abierto el pecho (0 a 1) y lo de pie que está, para dibujarlo. */
    private float pecho = 0, pechoAntes = 0, alzado = 0, alzadoAntes = 0;
    @Nullable
    private BlockPos trono;

    public ColosoEntity(EntityType<? extends ColosoEntity> type, Level level) {
        super(type, level);
        xpReward = 350;
        setPathfindingMalus(PathType.LAVA, 0);
        setPathfindingMalus(PathType.DANGER_FIRE, 0);
        setPathfindingMalus(PathType.DAMAGE_FIRE, 0);
    }

    public static AttributeSupplier.Builder atributos() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 400).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 16).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.STEP_HEIGHT, 2.1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ESTADO, DORMIDO);
        b.define(FURIA, false);
    }

    public int estado() {
        return entityData.get(ESTADO);
    }

    public boolean furioso() {
        return entityData.get(FURIA);
    }

    /** Lo que lleva en este estado, en ticks (cada juego lo cuenta por su lado). */
    public float tiempo(float pt) {
        return tiempo + pt;
    }

    public float pecho(float pt) {
        return Mth.lerp(pt, pechoAntes, pecho);
    }

    public float alzado(float pt) {
        return Mth.lerp(pt, alzadoAntes, alzado);
    }

    /** Si ahora mismo tiene el corazón a la vista. */
    public boolean blando() {
        return estado() == LLUVIA || estado() == ABIERTO;
    }

    public void pasarA(int e) {
        entityData.set(ESTADO, e);
        tiempo = 0;
        if (e != ANDA && !level().isClientSide)
            getNavigation().stop();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (ESTADO.equals(dato) && level().isClientSide)
            tiempo = 0;
    }

    // ------------------------------------------------------------------ lo que hace

    /** Solo se mueve cuando anda. (No vale isImmobile: con eso el juego tampoco lo deja pensar, y se quedaría de pie para siempre.) */
    @Override
    public void travel(Vec3 mueve) {
        super.travel(estado() == ANDA ? mueve : Vec3.ZERO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        tiempo++;
        pechoAntes = pecho;
        alzadoAntes = alzado;
        pecho = Mth.clamp(pecho + (blando() ? 0.09f : -0.09f), 0, 1);
        alzado = Mth.clamp(alzado + (estado() == DORMIDO ? -0.03f : 0.025f), 0, 1);
        if (level().isClientSide)
            dibujar();
    }

    private void dibujar() {
        int e = estado();
        if (e == DORMIDO) {
            if (random.nextInt(12) == 0)
                level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX() + random.nextGaussian(), getY() + 2.4, getZ() + random.nextGaussian(), 0, 0.04, 0);
            return;
        }
        if (random.nextInt(3) == 0)
            level().addParticle(random.nextBoolean() ? ParticleTypes.LAVA : ParticleTypes.LARGE_SMOKE, getX() + random.nextGaussian() * 1.2, getY() + 2 + random.nextDouble() * 4, getZ() + random.nextGaussian() * 1.2, 0, 0.03, 0);
        if (e == GOLPE && tiempo >= IMPACTO)
            anillo((tiempo - IMPACTO) * ONDA);
        if (blando())
            for (int i = 0; i < 3; i++)
                level().addParticle(ParticleTypes.FLAME, getX() + random.nextGaussian() * 0.6, getY() + 4.2 + random.nextGaussian() * 0.5, getZ() + random.nextGaussian() * 0.6, random.nextGaussian() * 0.06, 0.05, random.nextGaussian() * 0.06);
    }

    /** La onda, tal como se ve: la tierra que salta en un anillo cada vez más grande. */
    private void anillo(double r) {
        if (r < 1.5 || r > ALCANCE)
            return;
        int n = (int) (r * 5);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + random.nextDouble()) / n, x = getX() + Math.cos(a) * r, z = getZ() + Math.sin(a) * r;
            int y = level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            if (Math.abs(y - getY()) > 5)
                y = Mth.floor(getY());
            BlockState st = level().getBlockState(BlockPos.containing(x, y - 1, z));
            if (!st.isAir())
                level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), x, y + 0.1, z, 0, 0.35, 0);
            if (i % 4 == 0)
                level().addParticle(ParticleTypes.FLAME, x, y + 0.2, z, 0, 0.12, 0);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
        barra.setVisible(estado() != DORMIDO);
        if (!(level() instanceof ServerLevel server) || !isAlive())
            return;
        frio = Math.max(0, frio - 1);
        Player t = presa(server);
        if (estado() == DORMIDO) {
            if (trono == null)
                trono = blockPosition();
            if (tickCount % 5 == 0 && t != null && t.distanceToSqr(this) < 14 * 14)
                despertar();
            return;
        }
        if (t == null) {
            if (++solo > 500)
                dormirse();
            else if (estado() == ANDA)
                getNavigation().stop();
        } else
            solo = 0;
        if (!furioso() && getHealth() < getMaxHealth() / 2) {
            entityData.set(FURIA, true);
            barra.setColor(BossEvent.BossBarColor.RED);
            playSound(EspacioRegistro.SON_COLOSO.get(), 5, 0.7f);
            pasarA(LLUVIA);
        }
        switch (estado()) {
            case DESPIERTA -> {
                if (tiempo > LEVANTA)
                    pasarA(ANDA);
            }
            case GOLPE -> golpear(server);
            case LANZA -> lanzar(server, t);
            case LLUVIA -> llover(server, t);
            case ABIERTO -> {
                if (tiempo > GRIETA)
                    pasarA(ANDA);
            }
            default -> {
                if (t != null)
                    andar(t);
            }
        }
    }

    @Nullable
    private Player presa(ServerLevel server) {
        Player mejor = null;
        double cerca = 48 * 48;
        for (ServerPlayer p : server.players()) {
            double d = p.distanceToSqr(this);
            if (d < cerca && p.isAlive() && !p.isCreative() && !p.isSpectator() && Math.abs(p.getY() - getY()) < 30) {
                cerca = d;
                mejor = p;
            }
        }
        return mejor;
    }

    public void despertar() {
        if (estado() != DORMIDO)
            return;
        pasarA(DESPIERTA);
        espera = 30;
        solo = 0;
        playSound(EspacioRegistro.SON_COLOSO.get(), 5, 0.9f);
        if (level() instanceof ServerLevel s)
            s.sendParticles(ParticleTypes.LAVA, getX(), getY() + 1.5, getZ(), 50, 1.6, 1, 1.6, 0);
    }

    private void dormirse() {
        solo = 0;
        getNavigation().stop();
        if (trono != null)
            teleportTo(trono.getX() + 0.5, trono.getY(), trono.getZ() + 0.5);
        setHealth(getMaxHealth());
        entityData.set(FURIA, false);
        barra.setColor(BossEvent.BossBarColor.YELLOW);
        pasarA(DORMIDO);
    }

    private void andar(Player t) {
        getLookControl().setLookAt(t, 20, 20);
        double d = distanceTo(t);
        if (d > 4.5) {
            if (tickCount % 8 == 0)
                getNavigation().moveTo(t, furioso() ? 1.45 : 1.15);
        } else
            getNavigation().stop();
        if (tickCount % 18 == 0 && getDeltaMovement().horizontalDistanceSqr() > 0.002)
            playSound(SoundEvents.RAVAGER_STEP, 2.5f, 0.45f);
        if (--espera > 0)
            return;
        int suerte = random.nextInt(10);
        if (d < 9)
            pasarA(suerte < 7 ? GOLPE : suerte < 8 ? LANZA : LLUVIA);
        else
            pasarA(suerte < 7 ? LANZA : suerte < 9 ? LLUVIA : GOLPE);
        getNavigation().stop();
        if (estado() == LLUVIA)
            playSound(EspacioRegistro.SON_COLOSO.get(), 4, 1);
        else
            playSound(SoundEvents.RAVAGER_ROAR, 3, 0.5f);
    }

    private void acabar() {
        pasarA(ANDA);
        espera = (furioso() ? 18 : 42) + random.nextInt(25);
    }

    /** Los dos puños contra el suelo: a quien pilla debajo lo aplasta, y sale una onda que da a quien no salte. */
    private void golpear(ServerLevel server) {
        if (tiempo == IMPACTO) {
            playSound(EspacioRegistro.SON_COLOSO_GOLPE.get(), 5, 0.9f + random.nextFloat() * 0.2f);
            Vec3 c = position().add(Vec3.directionFromRotation(0, yBodyRot).scale(3));
            server.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + 0.4, c.z, 4, 1, 0.1, 1, 0);
            server.sendParticles(ParticleTypes.LAVA, c.x, c.y + 0.4, c.z, 25, 1, 0.2, 1, 0);
            for (LivingEntity v : server.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(2.6, 2.5, 2.6), v -> v != this && v.isAlive()))
                if (v.hurt(damageSources().mobAttack(this), 17))
                    v.push(0, 0.55, 0);
        }
        if (tiempo > IMPACTO) {
            double r = (tiempo - IMPACTO) * ONDA;
            for (LivingEntity v : server.getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(ALCANCE + 1, 3, ALCANCE + 1), v -> v != this && v.isAlive())) {
                double d = Math.sqrt(v.distanceToSqr(getX(), v.getY(), getZ()));
                if (Math.abs(d - r) < 0.75 && v.onGround() && !(v instanceof CangrejoEntity) && v.hurt(damageSources().mobAttack(this), 9)) {
                    Vec3 k = v.position().subtract(position()).multiply(1, 0, 1).normalize();
                    v.push(k.x * 0.7, 0.45, k.z * 0.7);
                    v.hurtMarked = true;
                }
            }
        }
        // enfurecido da otro golpe seguido
        if (tiempo >= GOLPEA) {
            if (furioso() && espera != -99) {
                pasarA(GOLPE);
                tiempo = 8;
                espera = -99;
            } else
                acabar();
        }
    }

    /** Arranca una piedra del suelo y la tira a donde va a estar. */
    private void lanzar(ServerLevel server, @Nullable Player t) {
        if (t != null)
            getLookControl().setLookAt(t, 30, 30);
        if (t != null && tiempo < SUELTA)
            yBodyRot = Mth.rotLerp(0.2f, yBodyRot, (float) (Mth.atan2(-(t.getX() - getX()), t.getZ() - getZ()) * Mth.RAD_TO_DEG));
        if (tiempo == SUELTA && t != null) {
            Vec3 de = position().add(Vec3.directionFromRotation(0, yBodyRot).scale(1.6)).add(0, 6.6, 0);
            for (int i = 0; i < (furioso() ? 3 : 1); i++)
                PedruscoEntity.tirar(server, this, de, t.position().add(t.getDeltaMovement().multiply(8, 0, 8)).add(i == 0 ? 0 : random.nextGaussian() * 4, 0, i == 0 ? 0 : random.nextGaussian() * 4));
            playSound(EspacioRegistro.SON_COLOSO_LANZA.get(), 4, 1);
        }
        if (tiempo >= TIRA)
            acabar();
    }

    /** Ruge con el pecho abierto y llueven piedras de fuego. Es cuando mejor se le puede dar. */
    private void llover(ServerLevel server, @Nullable Player t) {
        if (t != null && tiempo > 20 && tiempo % (furioso() ? 5 : 8) == 0) {
            Vec3 c = t.position().add(random.nextGaussian() * 6, 0, random.nextGaussian() * 6);
            PedruscoEntity.caer(server, this, c.add(0, 22 + random.nextInt(6), 0));
        }
        if (tiempo >= LLUEVE)
            acabar();
    }

    // ------------------------------------------------------------------ el daño

    /** Una cápsula de frío le parte la coraza y le deja el corazón al aire. */
    public boolean agrietar() {
        if (estado() == DORMIDO)
            despertar();
        if (frio > 0 || estado() == ABIERTO)
            return false;
        frio = GRIETA + 160;
        getNavigation().stop();
        pasarA(ABIERTO);
        playSound(SoundEvents.GLASS_BREAK, 4, 0.5f);
        playSound(EspacioRegistro.SON_COLOSO.get(), 3, 1.4f);
        if (level() instanceof ServerLevel s) {
            s.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 3.5, getZ(), 80, 1.4, 2, 1.4, 0.05);
            s.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 3.5, getZ(), 40, 1.4, 2, 1.4, 0.08);
        }
        return true;
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (!level().isClientSide && estado() == DORMIDO && s.getEntity() != null)
            despertar();
        if (!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (s.getEntity() == this)
                return false;
            n *= blando() ? 1.6f : 0.45f;
            if (!blando() && !level().isClientSide)
                playSound(SoundEvents.ANCIENT_DEBRIS_HIT, 1.2f, 0.6f);
        }
        return super.hurt(s, n);
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 3, getZ(), 3, 1, 1.5, 1, 0);
            server.sendParticles(ParticleTypes.LAVA, getX(), getY() + 3, getZ(), 90, 1.4, 2, 1.4, 0);
            for (ServerPlayer p : server.players())
                if (p.distanceToSqr(this) < 60 * 60) {
                    Logro.dar(p, "coloso");
                    p.displayClientMessage(Component.literal("El coloso se ha apagado").withStyle(ChatFormatting.GOLD), true);
                }
        }
    }

    // ------------------------------------------------------------------ lo de siempre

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
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity e) {
        if (estado() != DORMIDO)
            super.doPush(e);
    }

    @Override
    public boolean canBeCollidedWith() {
        return isAlive() && estado() == DORMIDO;
    }

    @Override
    public boolean causeFallDamage(float d, float k, DamageSource s) {
        return false;
    }

    @Override
    public boolean canRide(Entity e) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Despierto", estado() != DORMIDO);
        tag.putBoolean("Furia", furioso());
        if (trono != null)
            tag.putLong("Trono", trono.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(ESTADO, tag.getBoolean("Despierto") ? ANDA : DORMIDO);
        entityData.set(FURIA, tag.getBoolean("Furia"));
        trono = tag.contains("Trono") ? BlockPos.of(tag.getLong("Trono")) : null;
        barra.setColor(furioso() ? BossEvent.BossBarColor.RED : BossEvent.BossBarColor.YELLOW);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return blando() ? SoundEvents.MAGMA_CUBE_HURT : SoundEvents.BASALT_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return EspacioRegistro.SON_COLOSO.get();
    }

    @Override
    protected float getSoundVolume() {
        return 3;
    }

    /** De qué son las piedras que tira. */
    static BlockState piedra() {
        return EspacioBlocks.ROCA_CUARTEADA.getDefaultState();
    }
}
