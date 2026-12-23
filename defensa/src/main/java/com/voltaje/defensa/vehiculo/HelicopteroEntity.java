package com.voltaje.defensa.vehiculo;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Helicóptero de combate: el primero que sube lo pilota (salto para subir, la tecla de bajar para bajar) y lleva la
 * ametralladora del morro y los cohetes; caben otros tres, que van sueltos y pueden usar sus propias armas.
 */
public class HelicopteroEntity extends VehiculoBlindado {

    public static final int ASIENTOS = 4;
    /** Altura del rotor sobre el suelo, en bloques. */
    public static final double ROTOR_Y = 47 / 16.0;
    private static final double RAPIDEZ = 0.8;
    private static final Vec3[] SITIOS = { new Vec3(0.39, 0.72, 0.58), new Vec3(-0.39, 0.72, 0.58), new Vec3(0.39, 0.72, -0.56), new Vec3(-0.39, 0.72, -0.56) };

    /** De 0 (rotor parado) a 1 (a tope): hasta que no gira casi del todo, no despega. */
    public float potencia, potenciaAntes;
    private double vx, vy, vz;
    private int lado = 1;

    /** Solo en el cliente: el giro del rotor y lo que se inclina al moverse (en grados). */
    public float rotor, rotorAntes, cabeceo, cabeceoAntes, alabeo, alabeoAntes;
    private double xPrevia, zPrevia;

    public HelicopteroEntity(EntityType<? extends HelicopteroEntity> type, Level level) {
        super(type, level);
        // la gravedad la lleva mover(): así el servidor no cree que alguien está volando con trampas
        setNoGravity(true);
    }

    @Override
    public int vidaMaxima() {
        return 200;
    }

    @Override
    public int capacidad() {
        return 800_000;
    }

    @Override
    protected int feAlMoverse() {
        return 80;
    }

    /** Aunque se quede quieto en el aire, el rotor gasta. */
    @Override
    protected boolean gastaQuieto() {
        return potencia > 0.3f;
    }

    @Override
    public int balasMaximas() {
        return 640;
    }

    @Override
    public int pesadaMaxima() {
        return 24;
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
        return DefensaItems.HELICOPTERO.get();
    }

    @Override
    public int tipo() {
        return HELICOPTERO;
    }

    @Override
    protected String consejo() {
        return getPassengers().isEmpty() ? "Salto para subir y %s para bajar. Los clics disparan" : "Vas de pasajero: puedes disparar tus armas";
    }

    @Override
    public float maxUpStep() {
        return 0.5f;
    }

    // ------------------------------------------------------------------ los que van dentro

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < ASIENTOS;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dimensions, float scale) {
        int i = Mth.clamp(getPassengers().indexOf(e), 0, ASIENTOS - 1);
        return SITIOS[i].yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mover) {
        super.positionRider(e, mover);
        if (e instanceof LivingEntity l)
            l.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        for (double x : new double[] { 1.9, -1.9 }) {
            Vec3 p = position().add(new Vec3(x, 0.1, 0).yRot(-getYRot() * Mth.DEG_TO_RAD));
            if (level().noCollision(e, e.getBoundingBox().move(p.subtract(e.position()))))
                return p;
        }
        return new Vec3(getX(), getY() + getBbHeight(), getZ());
    }

    /** El que baja en el aire no cae a plomo desde el primer momento, pero el golpe es suyo. */
    @Override
    public boolean dismountsUnderwater() {
        return true;
    }

    // ------------------------------------------------------------------ volar

    private boolean encendido() {
        return !averiado() && getEnergia() > 0 && getControllingPassenger() != null;
    }

    public boolean enElAire() {
        return !onGround() && !isInWater();
    }

    @Override
    protected void conducir(LivingEntity piloto) {
        float adelante = piloto.zza, costado = piloto.xxa;
        boolean vuela = potencia > 0.85f && getEnergia() > 0;
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()) * 0.25f, -5, 5) * potencia);
        double qx = 0, qz = 0, qy = -0.32;
        if (vuela) {
            qy = subir > 0 ? 0.38 : subir < 0 ? -0.38 : Math.sin(tickCount * 0.09) * 0.008;
            if (subir > 0 && getY() > level().getMaxBuildHeight() + 32)
                qy = 0;
            if (enElAire()) {
                Vec3 d = new Vec3(costado * 0.6, 0, adelante < 0 ? adelante * 0.5 : adelante).scale(RAPIDEZ).yRot(-getYRot() * Mth.DEG_TO_RAD);
                qx = d.x;
                qz = d.z;
            }
        }
        double f = vuela ? 0.055 : 0.02;
        vx += (qx - vx) * f;
        vz += (qz - vz) * f;
        vy += (qy - vy) * (vuela ? 0.12 : 0.05);
        if (onGround()) {
            vx *= 0.7;
            vz *= 0.7;
        }
        volar();
    }

    /** Sin piloto (o sin energía) baja despacio: el rotor sigue girando con el aire. */
    @Override
    protected void mover(double a, double b) {
        vx *= 0.96;
        vz *= 0.96;
        vy += (-0.28 - vy) * 0.08;
        volar();
    }

    private void volar() {
        if (isInWater())
            vy = Math.max(vy, 0.04);
        if (Math.abs(vx) + Math.abs(vz) < 0.002)
            vx = vz = 0;
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) {
            vx *= -0.25;
            vz *= -0.25;
        }
        if (verticalCollision)
            vy = onGround() ? Math.max(vy, -0.05) : Math.min(vy, 0);
    }

    @Override
    public void tick() {
        potenciaAntes = potencia;
        potencia = Mth.clamp(potencia + (encendido() ? 0.02f : enElAire() ? -0.004f : -0.012f), enElAire() && !averiado() ? 0.35f : 0, 1);
        super.tick();
        if (!level().isClientSide)
            return;
        rotorAntes = rotor;
        rotor += potencia * 41;
        double dx = getX() - xPrevia, dz = getZ() - zPrevia;
        xPrevia = getX();
        zPrevia = getZ();
        cabeceoAntes = cabeceo;
        alabeoAntes = alabeo;
        if (tickCount < 3 || dx * dx + dz * dz > 9)
            return;
        Vec3 d = new Vec3(dx, 0, dz).yRot(getYRot() * Mth.DEG_TO_RAD);
        float suelo = enElAire() ? 1 : 0;
        cabeceo += (Mth.clamp((float) d.z * 16, -9, 13) * suelo - cabeceo) * 0.12f;
        alabeo += (Mth.clamp((float) d.x * -22, -12, 12) * suelo - alabeo) * 0.12f;
        if (potencia > 0.6f)
            polvo();
    }

    /** El aire del rotor levanta el polvo (o el agua) del suelo cuando vuela bajo. */
    private void polvo() {
        int y = level().getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
        double alto = getY() - y;
        if (alto > 9 || alto < -2)
            return;
        for (int i = 0; i < 3 - alto / 4; i++) {
            double a = random.nextDouble() * Math.PI * 2, r = 1.5 + random.nextDouble() * 2.2, c = Math.cos(a), s = Math.sin(a);
            double x = getX() + c * r, z = getZ() + s * r;
            int h = level().getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            if (Math.abs(h - y) > 3)
                continue;
            BlockState st = level().getBlockState(BlockPos.containing(x, h - 1, z));
            if (!st.getFluidState().isEmpty())
                level().addParticle(ParticleTypes.CLOUD, x, h + 0.1, z, c * 0.25, 0.03, s * 0.25);
            else if (random.nextInt(3) == 0)
                level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), x, h + 0.1, z, c * 3, 0.4, s * 3);
            else
                level().addParticle(ParticleTypes.POOF, x, h + 0.1, z, c * 0.28, 0.02, s * 0.28);
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3, 1, 3);
    }

    @Override
    protected void sonar(ServerLevel server) {
        // el ruido del rotor lo pone el juego de cada jugador (SonidoVehiculo)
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

    private Vec3 punto(double x, double y, double z) {
        return position().add(new Vec3(x, y, z).yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    @Override
    protected void dispararBalas(ServerLevel server, Player p) {
        if (!gastar(50))
            return;
        espera = 2;
        setBalas(getBalas() - 1);
        bala(server, p, 80, 5);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_TRIPULADA.get(), SoundSource.PLAYERS, 1.2f, 0.95f + random.nextFloat() * 0.1f);
        avisarTiro();
    }

    /** Un cohete de cada lado. */
    @Override
    protected void dispararPesada(ServerLevel server, Player p) {
        if (!gastar(500))
            return;
        esperaPesada = 9;
        setPesada(getPesada() - 1);
        lado = -lado;
        CoheteEntity c = new CoheteEntity(DefensaRegistro.COHETE.get(), server);
        c.lanzar(punto(1.21 * lado, 0.35, 1.0), mira(p, 96), p);
        server.addFreshEntity(c);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_MISIL.get(), SoundSource.PLAYERS, 1.4f, 1.15f);
        avisarPesada();
    }
}
