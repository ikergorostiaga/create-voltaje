package com.voltaje.defensa.vehiculo;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Mecha: un robot grande que se pilota desde dentro. Anda hacia donde quieras sin dejar de mirar al enemigo, lleva una
 * ametralladora en un brazo (clic izquierdo) y un lanzacohetes en el otro (clic derecho), y pisa a los que pilla.
 */
public class MechaEntity extends VehiculoBlindado {

    private static final float RAPIDEZ = 0.21f;
    private double vx, vz;

    public MechaEntity(EntityType<? extends MechaEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public int vidaMaxima() {
        return 250;
    }

    @Override
    public int capacidad() {
        return 400_000;
    }

    @Override
    protected int feAlMoverse() {
        return 60;
    }

    @Override
    public int balasMaximas() {
        return 640;
    }

    @Override
    public int pesadaMaxima() {
        return 16;
    }

    @Override
    public Item municionPesada() {
        return DefensaItems.MISIL.get();
    }

    @Override
    public String nombrePesada() {
        return "Cohetes";
    }

    @Override
    protected Item objeto() {
        return DefensaItems.MECHA.get();
    }

    @Override
    public int tipo() {
        return VehiculoBlindado.MECHA;
    }

    @Override
    public float maxUpStep() {
        return 1.6f;
    }

    /** Sentado en la cabina. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity entity, EntityDimensions dimensions, float scale) {
        return new Vec3(0, 1.75, -0.16).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mover) {
        super.positionRider(e, mover);
        if (e instanceof LivingEntity l)
            l.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        Vec3 lado = new Vec3(1.6, 0, 0).yRot(-getYRot() * Mth.DEG_TO_RAD);
        Vec3 p = position().add(lado);
        return level().noCollision(e, e.getBoundingBox().move(p.subtract(e.position()))) ? p : new Vec3(getX(), getY() + getBbHeight(), getZ());
    }

    /** El cuerpo gira hacia donde mira el piloto; las teclas lo mueven en cualquier dirección. */
    @Override
    protected void conducir(LivingEntity piloto) {
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()), -9, 9));
        float adelante = piloto.zza, lado = piloto.xxa;
        double qx = 0, qz = 0;
        if (getEnergia() > 0 && (adelante != 0 || lado != 0)) {
            Vec3 d = new Vec3(lado, 0, adelante);
            d = d.scale((adelante < 0 ? 0.7 : 1) * RAPIDEZ / Math.max(1e-4, d.length())).yRot(-getYRot() * Mth.DEG_TO_RAD);
            qx = d.x;
            qz = d.z;
        }
        vx += (qx - vx) * 0.2;
        vz += (qz - vz) * 0.2;
        if (Math.abs(vx) + Math.abs(vz) < 0.004)
            vx = vz = 0;
        mover(vx, vz);
        if (horizontalCollision) {
            vx *= 0.5;
            vz *= 0.5;
        }
    }

    /** Andando de lado también mueve las patas. */
    @Override
    protected float avance(double dx, double dz, float yaw) {
        double d = -Mth.sin(yaw) * dx + Mth.cos(yaw) * dz;
        return (float) (Math.sqrt(dx * dx + dz * dz) * (d < -0.02 ? -1 : 1));
    }

    @Override
    protected void sonar(ServerLevel server) {
        if (tickCount % 11 == 0)
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_PASO_MECHA.get(), SoundSource.PLAYERS, 0.8f, 0.9f + random.nextFloat() * 0.2f);
    }

    @Override
    protected boolean manejaBalas(Player p) {
        return p == getFirstPassenger();
    }

    @Override
    protected boolean manejaPesada(Player p) {
        return p == getFirstPassenger();
    }

    /** Dónde está la punta de cada arma: la ametralladora a la derecha y los cohetes a la izquierda. */
    private Vec3 arma(double lado) {
        return position().add(new Vec3(lado, 2.45, 1.1).yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    @Override
    protected void dispararBalas(ServerLevel server, Player p) {
        if (!gastar(50))
            return;
        espera = 2;
        setBalas(getBalas() - 1);
        bala(server, p, 48, 5);
        server.playSound(null, getX(), getY() + 2, getZ(), DefensaRegistro.SON_TRIPULADA.get(), SoundSource.PLAYERS, 0.8f, 0.85f + random.nextFloat() * 0.1f);
        avisarTiro();
    }

    @Override
    protected void dispararPesada(ServerLevel server, Player p) {
        if (!gastar(500))
            return;
        esperaPesada = 16;
        setPesada(getPesada() - 1);
        CoheteEntity c = new CoheteEntity(DefensaRegistro.COHETE.get(), server);
        c.lanzar(arma(1.31), mira(p, 64), p);
        server.addFreshEntity(c);
        server.playSound(null, getX(), getY() + 2, getZ(), DefensaRegistro.SON_MISIL.get(), SoundSource.PLAYERS, 1.2f, 1.1f);
        avisarPesada();
    }
}
