package com.voltaje.defensa.nucleo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.proyectil.BombaEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * El Dirigible de guerra: el jefe volador de cada décima oleada. Cruza por encima del núcleo soltando bombas, y a media vida
 * tira paracaidistas. No aterriza nunca: hacen falta torretas que lleguen arriba.
 */
public class DirigibleEntity extends FlyingMob implements Enemy {

    private static final double RAPIDEZ = 0.24;
    private static final int ALTURA = 15, LEJOS = 28, CADA_BOMBA = 26;
    /** Ticks que tarda en caer cuando lo derriban. */
    private static final int CAIDA = 60;

    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_defensa.dirigible"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
    @Nullable
    private Vec3 meta;
    private double rumbo = 0;
    private int bomba = 60;
    private boolean paracaidistas = false;

    /** Solo en el cliente: lo que han girado las hélices. */
    public float helice, heliceAntes;

    public DirigibleEntity(EntityType<? extends DirigibleEntity> type, Level level) {
        super(type, level);
        xpReward = 120;
        noPhysics = true;
        setNoGravity(true);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 350)
                .add(Attributes.ARMOR, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64);
    }

    @Nullable
    private NucleoBlockEntity nucleo() {
        if (!getPersistentData().contains(Oleadas.ETIQUETA))
            return null;
        BlockPos p = BlockPos.of(getPersistentData().getLong(Oleadas.ETIQUETA));
        return level().isLoaded(p) && level().getBlockEntity(p) instanceof NucleoBlockEntity n && n.enCurso() ? n : null;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!level().isClientSide)
            return;
        heliceAntes = helice;
        helice += isDeadOrDying() ? 9 : 38;
        if (random.nextInt(3) == 0) {
            Vec3 atras = Vec3.directionFromRotation(0, yBodyRot).scale(-2.4);
            level().addParticle(isDeadOrDying() || getHealth() < getMaxHealth() / 2 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE,
                    getX() + atras.x, getY() + 0.6, getZ() + atras.z, 0, 0.02, 0);
        }
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel server = (ServerLevel) level();
        barra.setProgress(getHealth() / getMaxHealth());
        NucleoBlockEntity n = nucleo();
        Player p = n == null ? server.getNearestPlayer(this, 64) : null;
        // vuela en línea recta pasando por encima de lo que quiere bombardear, se aleja y vuelve por otro lado
        Vec3 centro = n != null ? n.getBlockPos().getCenter() : p != null ? p.position() : position();
        if (meta == null || meta.subtract(position()).horizontalDistanceSqr() < 9 || tickCount % 400 == 0) {
            rumbo += Math.PI + random.nextDouble() - 0.5;
            meta = centro.add(Math.cos(rumbo) * LEJOS, 0, Math.sin(rumbo) * LEJOS);
        }
        double suelo = server.getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
        double alto = Math.max(centro.y + ALTURA, suelo + 6) + Math.sin(tickCount * 0.03) * 0.8;
        Vec3 d = meta.subtract(position()).multiply(1, 0, 1).normalize().scale(RAPIDEZ);
        Vec3 v = getDeltaMovement().scale(0.93 / 0.91).add(d.scale(0.07));
        double sube = Math.max(-0.12, Math.min(0.2, (alto - getY()) * 0.05));
        // FlyingMob frena un poco cada tick: así va a la velocidad que toca
        setDeltaMovement(new Vec3(v.x, sube, v.z));
        float giro = (float) Math.toDegrees(Math.atan2(-v.x, v.z));
        setYRot(net.minecraft.util.Mth.approachDegrees(getYRot(), giro, 2.5f));
        yBodyRot = yHeadRot = getYRot();

        if (bomba > 0)
            bomba--;
        double lejos = centro.subtract(position()).horizontalDistance();
        if (bomba == 0 && lejos < 9 && (n != null || p != null)) {
            bomba = CADA_BOMBA;
            soltarBomba(server);
        }
        if (!paracaidistas && getHealth() < getMaxHealth() / 2) {
            paracaidistas = true;
            soltarParacaidistas(server, n);
        }
    }

    private void soltarBomba(ServerLevel server) {
        BombaEntity b = new BombaEntity(DefensaRegistro.BOMBA.get(), server);
        b.setPos(getX(), getY() - 0.4, getZ());
        // con la velocidad que lleva
        b.setDeltaMovement(getDeltaMovement().multiply(0.6, 0, 0.6));
        b.setOwner(this);
        server.addFreshEntity(b);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_BOMBA.get(), SoundSource.HOSTILE, 2f, 0.95f + random.nextFloat() * 0.1f);
    }

    private void soltarParacaidistas(ServerLevel server, @Nullable NucleoBlockEntity n) {
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_CUERNO.get(), SoundSource.HOSTILE, 3f, 1.2f);
        for (int i = 0; i < 4; i++) {
            Vec3 c = position().add((i % 2) * 2 - 1, -1, (i / 2) * 2 - 1);
            Oleadas.paracaidista(server, n, c);
        }
    }

    // ------------------------------------------------------------------ al caer

    /** No desaparece de golpe: se hunde echando humo y explosiones. */
    @Override
    protected void tickDeath() {
        ++deathTime;
        setDeltaMovement(getDeltaMovement().multiply(0.98, 0, 0.98).add(0, -0.04 - deathTime * 0.006, 0));
        if (!(level() instanceof ServerLevel server))
            return;
        if (deathTime % 7 == 0)
            Danos.efectoExplosion(server, position().add(random.nextGaussian() * 1.6, 0.8 + random.nextDouble() * 1.5, random.nextGaussian() * 1.6), 1.1f);
        boolean suelo = getY() < server.getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ()) + 0.5;
        if (deathTime >= CAIDA || suelo) {
            for (int i = 0; i < 3; i++)
                Danos.efectoExplosion(server, position().add(random.nextGaussian() * 1.5, 0.5, random.nextGaussian() * 1.5), 0.7f);
            for (ServerPlayer p : server.getPlayers(x -> x.distanceToSqr(this) < 96 * 96))
                DefensaLogros.dar(p, "dirigible");
            remove(RemovalReason.KILLED);
        }
    }

    // ------------------------------------------------------------------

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
    public boolean isInWall() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return DefensaRegistro.SON_DIRIGIBLE.get();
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
        return SoundEvents.GENERIC_EXPLODE.value();
    }

    @Override
    protected float getSoundVolume() {
        return 3f;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Paracaidistas", paracaidistas);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        paracaidistas = tag.getBoolean("Paracaidistas");
    }
}
