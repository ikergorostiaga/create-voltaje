package com.voltaje.defensa.vehiculo;

import java.util.List;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Submarino de dos plazas: dentro se respira y los faros dejan ver el fondo, el sónar marca a los monstruos del agua, y lleva
 * torpedos que persiguen a su objetivo. Fuera del agua se queda varado.
 */
public class SubmarinoEntity extends VehiculoBlindado {

    /** El centro del casco sobre el suelo, en bloques. */
    public static final double EJE_Y = 18 / 16.0;
    public static final int SONAR = 40;
    private static final double RAPIDEZ = 0.42;

    private double vx, vy, vz;
    private int lado = 1;
    /** Cuántos enemigos ha marcado el sónar la última vez (para la pantalla). */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> ECOS = net.minecraft.network.syncher.SynchedEntityData
            .defineId(SubmarinoEntity.class, net.minecraft.network.syncher.EntityDataSerializers.INT);

    /** Solo en el cliente. */
    public float helice, heliceAntes, cabeceo, cabeceoAntes;
    private double xPrevia, yPrevia, zPrevia;

    public SubmarinoEntity(EntityType<? extends SubmarinoEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ECOS, 0);
    }

    public int ecos() {
        return entityData.get(ECOS);
    }

    @Override
    public int vidaMaxima() {
        return 220;
    }

    @Override
    public int capacidad() {
        return 600_000;
    }

    @Override
    protected int feAlMoverse() {
        return 50;
    }

    @Override
    public int balasMaximas() {
        return 320;
    }

    @Override
    public int pesadaMaxima() {
        return 12;
    }

    @Override
    public Item municionPesada() {
        return DefensaItems.TORPEDO.get();
    }

    @Override
    public String nombrePesada() {
        return "Torpedos";
    }

    @Override
    protected Item objeto() {
        return DefensaItems.SUBMARINO.get();
    }

    @Override
    public int tipo() {
        return SUBMARINO;
    }

    @Override
    protected String consejo() {
        return getPassengers().isEmpty() ? "Salto para subir y %s para bajar. Clic derecho, torpedos" : "Vas de pasajero: dentro se respira";
    }

    // ------------------------------------------------------------------ los que van dentro

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < 2;
    }

    @Override
    public boolean dismountsUnderwater() {
        return false;
    }

    @Override
    public boolean canBeRiddenUnderFluidType(net.neoforged.neoforge.fluids.FluidType type, Entity rider) {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dimensions, float scale) {
        return new Vec3(0, 0.62, getPassengers().indexOf(e) > 0 ? -0.35 : 0.72).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mover) {
        super.positionRider(e, mover);
        if (e instanceof LivingEntity l)
            l.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        return new Vec3(getX(), getY() + getBbHeight() + 0.4, getZ());
    }

    @Override
    protected void removePassenger(Entity e) {
        super.removePassenger(e);
        // las ventajas de ir dentro (pero no las pociones que llevara)
        if (e instanceof LivingEntity l && !level().isClientSide)
            for (var tipo : List.of(MobEffects.NIGHT_VISION, MobEffects.CONDUIT_POWER)) {
                MobEffectInstance i = l.getEffect(tipo);
                if (i != null && i.isAmbient() && !i.isVisible())
                    l.removeEffect(tipo);
            }
    }

    // ------------------------------------------------------------------ navegar

    /** Cuánta agua tiene por encima del eje: con menos de esto ya asoma, y no sube más. */
    private double hundido() {
        return getFluidHeight(FluidTags.WATER);
    }

    @Override
    protected void conducir(LivingEntity piloto) {
        boolean agua = isInWater(), anda = agua && getEnergia() > 0;
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()) * 0.2f, -4, 4) * (anda ? 1 : 0.2f));
        double qx = 0, qz = 0, qy = 0;
        if (anda) {
            Vec3 d = new Vec3(piloto.xxa * 0.4, 0, piloto.zza < 0 ? piloto.zza * 0.5 : piloto.zza).scale(RAPIDEZ).yRot(-getYRot() * Mth.DEG_TO_RAD);
            qx = d.x;
            qz = d.z;
            qy = subir * 0.24;
        }
        navegar(qx, qy, qz);
    }

    @Override
    protected void mover(double a, double b) {
        navegar(0, 0, 0);
    }

    private void navegar(double qx, double qy, double qz) {
        boolean agua = isInWater();
        double f = agua ? 0.07 : 0.3;
        vx += (qx - vx) * f;
        vz += (qz - vz) * f;
        if (!agua)
            vy = onGround() ? -0.04 : Math.max(-1.6, vy - 0.08);
        else {
            // cerca de la superficie flota con media torreta fuera
            double h = hundido();
            if (h < getBbHeight() - 0.35 && qy >= 0)
                qy = (h - 1.55) * 0.08;
            vy += (qy - vy) * 0.12;
        }
        if (Math.abs(vx) + Math.abs(vz) < 0.002)
            vx = vz = 0;
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) {
            vx *= 0.3;
            vz *= 0.3;
        }
        if (verticalCollision)
            vy = 0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            for (Entity e : getPassengers())
                if (e instanceof LivingEntity l && !averiado()) {
                    l.setAirSupply(l.getMaxAirSupply());
                    if (tickCount % 20 == 0 && getEnergia() > 0 && isInWater()) {
                        l.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
                        l.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 60, 0, true, false, false));
                    }
                }
            if (tickCount % 80 == 0)
                sonar();
            return;
        }
        double dx = getX() - xPrevia, dy = getY() - yPrevia, dz = getZ() - zPrevia;
        xPrevia = getX();
        yPrevia = getY();
        zPrevia = getZ();
        heliceAntes = helice;
        cabeceoAntes = cabeceo;
        if (tickCount < 3 || dx * dx + dz * dz > 9)
            return;
        double rapidez = Math.sqrt(dx * dx + dz * dz);
        helice += (float) (rapidez * 130 + (isVehicle() && getEnergia() > 0 ? 3 : 0));
        cabeceo += (Mth.clamp((float) (-dy * 60), -18, 18) - cabeceo) * 0.1f;
        if (isInWater() && rapidez > 0.08) {
            Vec3 cola = position().add(new Vec3(0, EJE_Y, -3).yRot(-getYRot() * Mth.DEG_TO_RAD));
            for (int i = 0; i < 1 + rapidez * 10; i++)
                level().addParticle(ParticleTypes.BUBBLE, cola.x + random.nextGaussian() * 0.35, cola.y + random.nextGaussian() * 0.35, cola.z + random.nextGaussian() * 0.35, -dx, 0.05, -dz);
        }
    }

    /** Un pitido cada cuatro segundos: marca a los monstruos que haya en el agua alrededor. */
    private void sonar() {
        if (getControllingPassenger() == null || !isInWater() || !gastar(200)) {
            entityData.set(ECOS, 0);
            return;
        }
        List<LivingEntity> hay = level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(SONAR),
                e -> e instanceof Enemy && e.isAlive() && e.isInWater() && e.distanceToSqr(this) < SONAR * SONAR);
        hay.forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, true, false)));
        entityData.set(ECOS, hay.size());
        level().playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_SONAR.get(), SoundSource.PLAYERS, 0.5f, hay.isEmpty() ? 0.95f : 1.1f);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(2, 1, 2);
    }

    @Override
    protected void sonar(ServerLevel server) {
        // el motor suena en el juego de cada jugador (SonidoVehiculo)
    }

    // ------------------------------------------------------------------ armas

    @Override
    protected boolean manejaBalas(Player p) {
        return p == getFirstPassenger();
    }

    @Override
    protected boolean manejaPesada(Player p) {
        return p == getFirstPassenger();
    }

    @Override
    protected void dispararBalas(ServerLevel server, Player p) {
        if (!gastar(50))
            return;
        espera = 4;
        setBalas(getBalas() - 1);
        bala(server, p, 32, 5);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_BALA.get(), SoundSource.PLAYERS, 0.7f, 0.6f + random.nextFloat() * 0.1f);
        avisarTiro();
    }

    @Override
    protected void dispararPesada(ServerLevel server, Player p) {
        if (!isInWater()) {
            esperaPesada = 20;
            avisar(p, "Los torpedos solo salen dentro del agua", net.minecraft.ChatFormatting.GOLD);
            return;
        }
        if (!gastar(800))
            return;
        esperaPesada = 24;
        setPesada(getPesada() - 1);
        lado = -lado;
        Vec3 fin = mira(p, 64), desde = position().add(new Vec3(0.62 * lado, 0.55, 1.6).yRot(-getYRot() * Mth.DEG_TO_RAD));
        TorpedoEntity t = new TorpedoEntity(DefensaRegistro.TORPEDO.get(), server);
        t.lanzar(desde, fin, p, enLaMira(p, fin));
        server.addFreshEntity(t);
        server.sendParticles(ParticleTypes.BUBBLE, desde.x, desde.y, desde.z, 30, 0.2, 0.2, 0.2, 0.2);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_TORPEDO.get(), SoundSource.PLAYERS, 1.4f, 1);
        avisarPesada();
    }
}
