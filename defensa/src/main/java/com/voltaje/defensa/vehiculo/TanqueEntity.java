package com.voltaje.defensa.vehiculo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.canon.ObusEntity;

import net.minecraft.core.particles.ParticleTypes;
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
 * Tanque: el primero que sube conduce y el segundo maneja la torre (clic izquierdo, cañón; clic derecho, ametralladora). Si
 * va uno solo hace las dos cosas. Las orugas pasan por encima de los enemigos.
 */
public class TanqueEntity extends VehiculoBlindado {

    /** A qué altura gira la torre, y dónde está la punta del cañón desde ese eje. */
    public static final double TORRE_Y = 1.025, CANON_Y = 0.2875, CANON_LARGO = 2.1;

    /** Hacia dónde mira la torre (grados del mundo) y cuánto sube el cañón. */
    private float torre, torreAntes, canon, canonAntes;
    /** Lo que ha andado cada oruga: al girar, una va más deprisa que la otra. */
    public float orugaD, orugaDAntes, orugaI, orugaIAntes;
    private float yawAntes;

    public TanqueEntity(EntityType<? extends TanqueEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public int vidaMaxima() {
        return 400;
    }

    @Override
    public int capacidad() {
        return 600_000;
    }

    @Override
    protected int feAlMoverse() {
        return 90;
    }

    @Override
    public int balasMaximas() {
        return 640;
    }

    @Override
    public int pesadaMaxima() {
        return 32;
    }

    @Override
    public Item municionPesada() {
        return DefensaItems.OBUS.get();
    }

    @Override
    public String nombrePesada() {
        return "Obuses";
    }

    @Override
    protected Item objeto() {
        return DefensaItems.TANQUE.get();
    }

    @Override
    public int tipo() {
        return VehiculoBlindado.TANQUE;
    }

    @Override
    public float maxUpStep() {
        return 1.1f;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < 2;
    }

    /** El que maneja la torre: el segundo, o el conductor si va solo. */
    @Nullable
    public Player artillero() {
        int n = getPassengers().size();
        return n == 0 ? null : getPassengers().get(n - 1) instanceof Player p ? p : null;
    }

    public float getTorre(float pt) {
        return Mth.rotLerp(pt, torreAntes, torre);
    }

    public float getCanon(float pt) {
        return Mth.lerp(pt, canonAntes, canon);
    }

    /** Si va dentro de la torre, con el ojo en la mira del cañón: el segundo que sube. No se le ve por fuera. */
    public boolean vaDentro(Entity e) {
        return getPassengers().indexOf(e) > 0;
    }

    /** El que conduce asoma medio cuerpo por la escotilla, en el centro de la torre; el artillero mira justo encima del cañón. */
    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dimensions, float scale) {
        return (vaDentro(e) ? new Vec3(0, 0.76, 0.55) : new Vec3(0, 1.2, -0.25)).yRot(-torre * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mover) {
        super.positionRider(e, mover);
        // mira con la torre, pero si la lleva otro puede darse la vuelta
        if (e instanceof LivingEntity l)
            l.setYBodyRot(l.getYHeadRot() - Mth.clamp(Mth.wrapDegrees(l.getYHeadRot() - torre), -60, 60));
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        for (double lado : new double[] { 2, -2 }) {
            Vec3 p = position().add(new Vec3(lado, 0, 0).yRot(-getYRot() * Mth.DEG_TO_RAD));
            if (level().noCollision(e, e.getBoundingBox().move(p.subtract(e.position()))))
                return p;
        }
        return new Vec3(getX(), getY() + getBbHeight(), getZ());
    }

    @Override
    protected void conducir(LivingEntity piloto) {
        float adelante = piloto.zza, lado = piloto.xxa;
        if (getEnergia() <= 0)
            adelante = lado = 0;
        float max = 0.3f;
        if (adelante > 0)
            velocidad = Math.min(max, velocidad + 0.012f);
        else if (adelante < 0)
            velocidad = Math.max(-max * 0.6f, velocidad - 0.02f);
        else
            velocidad *= 0.88f;
        if (Math.abs(velocidad) < 0.003f)
            velocidad = 0;
        // las orugas giran sobre el sitio; marcha atrás, al revés, como un coche
        setYRot(getYRot() - lado * 3.2f * (velocidad < -0.02f ? -1 : 1));
        mover(-Mth.sin(getYRot() * Mth.DEG_TO_RAD) * velocidad, Mth.cos(getYRot() * Mth.DEG_TO_RAD) * velocidad);
    }

    @Override
    public void tick() {
        super.tick();
        torreAntes = torre;
        canonAntes = canon;
        Player p = averiado() ? null : artillero();
        if (p != null) {
            torre += Mth.clamp(Mth.wrapDegrees(p.getYHeadRot() - torre), -7, 7);
            canon += Mth.clamp(Mth.clamp(-p.getXRot(), -10, 35) - canon, -4, 4);
        } else {
            // sin nadie, la torre va con el casco
            torre += Mth.clamp(Mth.wrapDegrees(getYRot() - torre), -2, 2);
            canon *= 0.9f;
        }
        if (tickCount <= 2)
            torre = torreAntes = getYRot();
        if (level().isClientSide) {
            float giro = Mth.wrapDegrees(getYRot() - yawAntes) * Mth.DEG_TO_RAD, paso = andado - andadoAntes;
            yawAntes = getYRot();
            orugaDAntes = orugaD;
            orugaIAntes = orugaI;
            // cada oruga está a algo más de un bloque del centro
            orugaD += paso - giro * 1.06f;
            orugaI += paso + giro * 1.06f;
        }
    }

    @Override
    protected void sonar(ServerLevel server) {
        if (tickCount % 14 == 0)
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_ORUGAS.get(), SoundSource.PLAYERS, 0.8f, 0.9f + Math.abs(velocidad) * 0.6f);
    }

    /** Con dos dentro, el conductor también puede usar la ametralladora. */
    @Override
    protected boolean manejaBalas(Player p) {
        // clic izquierdo: el cañón es del artillero, así que para el conductor es la ametralladora
        return hasPassenger(p);
    }

    @Override
    protected boolean manejaPesada(Player p) {
        return p == artillero();
    }

    /** En el tanque el clic izquierdo es el cañón (lo principal) y el derecho la ametralladora. */
    @Override
    public void apretar(Player p, boolean derecho) {
        super.apretar(p, p == artillero() && !derecho);
    }

    private Vec3 direccion() {
        return Vec3.directionFromRotation(-canon, torre);
    }

    /** La punta del cañón. */
    private Vec3 boca() {
        return position().add(0, TORRE_Y + CANON_Y, 0).add(direccion().scale(CANON_LARGO));
    }

    @Override
    protected void dispararBalas(ServerLevel server, Player p) {
        if (!gastar(50))
            return;
        espera = 3;
        setBalas(getBalas() - 1);
        bala(server, p, 48, 4);
        server.playSound(null, getX(), getY() + 1, getZ(), DefensaRegistro.SON_BALA.get(), SoundSource.PLAYERS, 0.8f, 0.85f + random.nextFloat() * 0.1f);
        avisarTiro();
    }

    @Override
    protected void dispararPesada(ServerLevel server, Player p) {
        if (!gastar(2_000))
            return;
        esperaPesada = 40;
        setPesada(getPesada() - 1);
        // el ojo va más alto que el cañón: el obús sale hacia lo que hay en la mira, si el cañón ya apunta más o menos ahí
        Vec3 b = boca(), fin = mira(p, 96);
        LivingEntity e = enLaMira(p, fin);
        Vec3 d = (e == null ? fin : e.getBoundingBox().getCenter()).subtract(b).normalize();
        if (d.dot(direccion()) < 0.97)
            d = direccion();
        ObusEntity o = new ObusEntity(DefensaRegistro.OBUS.get(), server);
        o.lanzar(b, b.add(d), 45, p.getUUID());
        server.addFreshEntity(o);
        server.sendParticles(ParticleTypes.LARGE_SMOKE, b.x, b.y, b.z, 14, 0.2, 0.2, 0.2, 0.04);
        server.sendParticles(ParticleTypes.FLAME, b.x, b.y, b.z, 8, 0.1, 0.1, 0.1, 0.05);
        server.playSound(null, getX(), getY() + 1, getZ(), DefensaRegistro.SON_CANON.get(), SoundSource.PLAYERS, 2.5f, 1.25f);
        avisarPesada();
    }
}
