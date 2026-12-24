package com.voltaje.defensa.ovni;

import java.util.List;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.nucleo.Oleadas;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El platillo volante, pilotado por ti: se queda quieto en el aire, dispara plasma con su propia batería y con el rayo tractor
 * levanta lo que tenga debajo (monstruos, animales y objetos) y se lo lleva a donde vaya.
 */
public class PlatilloEntity extends VehiculoBlindado {

    private static final EntityDataAccessor<Boolean> TRACTOR = SynchedEntityData.defineId(PlatilloEntity.class, EntityDataSerializers.BOOLEAN);
    private static final double RAPIDEZ = 1.05, ALCANCE_TRACTOR = 14, RADIO_TRACTOR = 2.2;
    private static final int FE_PLASMA = 400, FE_TRACTOR = 60;

    private double vx, vy, vz;
    private int tractor = 0, lado = 1;
    /** Solo en el servidor, que no sabe a qué velocidad lo lleva el piloto: dónde estaba en el tick anterior. */
    private double antesX, antesZ;

    /** Solo en el cliente. */
    public float giro, giroAntes, inclinaX, inclinaXAntes, inclinaZ, inclinaZAntes, luzRayo, luzRayoAntes;
    private double xPrevia, zPrevia;

    public PlatilloEntity(EntityType<? extends PlatilloEntity> type, Level level) {
        super(type, level);
        // la gravedad la lleva mover(): así el servidor no cree que alguien está volando con trampas
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TRACTOR, false);
    }

    @Override
    public int vidaMaxima() {
        return 220;
    }

    @Override
    public int capacidad() {
        return 1_000_000;
    }

    @Override
    protected int feAlMoverse() {
        return 60;
    }

    @Override
    protected boolean gastaQuieto() {
        return enElAire();
    }

    /** No lleva munición: los disparos salen de la batería. */
    @Override
    public int balasMaximas() {
        return 0;
    }

    @Override
    public int getBalas() {
        return getEnergia() / FE_PLASMA;
    }

    @Override
    public int pesadaMaxima() {
        return 0;
    }

    @Override
    public int getPesada() {
        return getEnergia() / FE_TRACTOR;
    }

    @Override
    public Item municionPesada() {
        return DefensaItems.NUCLEO_PLASMA.get();
    }

    @Override
    public String nombrePesada() {
        return "Rayo tractor";
    }

    @Override
    protected Item objeto() {
        return DefensaItems.PLATILLO.get();
    }

    @Override
    public int tipo() {
        return PLATILLO;
    }

    @Override
    protected String consejo() {
        return "Salto para subir y %s para bajar. Clic izquierdo: plasma. Clic derecho: rayo tractor";
    }

    @Override
    public float maxUpStep() {
        return 0.6f;
    }

    public boolean conRayo() {
        return entityData.get(TRACTOR);
    }

    public void demoRayo(boolean si) {
        entityData.set(TRACTOR, si);
    }

    // ------------------------------------------------------------------ el que va dentro

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().isEmpty();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dimensions, float escala) {
        return new Vec3(0, 0.62, -0.05).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mover) {
        super.positionRider(e, mover);
        if (e instanceof LivingEntity l)
            l.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        for (double x : new double[] { 2.3, -2.3 }) {
            Vec3 p = position().add(new Vec3(x, 0.1, 0).yRot(-getYRot() * Mth.DEG_TO_RAD));
            if (level().noCollision(e, e.getBoundingBox().move(p.subtract(e.position()))))
                return p;
        }
        return new Vec3(getX(), getY() + getBbHeight(), getZ());
    }

    // ------------------------------------------------------------------ volar

    public boolean enElAire() {
        return !onGround() && !isInWater();
    }

    @Override
    protected void conducir(LivingEntity piloto) {
        boolean vuela = getEnergia() > 0;
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()) * 0.35f, -9, 9));
        double qx = 0, qz = 0, qy = -0.3;
        if (vuela) {
            // parado en el suelo no pide nada; en cuanto sube se queda flotando
            qy = subir > 0 ? 0.5 : subir < 0 ? -0.5 : onGround() ? -0.05 : Math.sin(tickCount * 0.1) * 0.012;
            if (subir > 0 && getY() > level().getMaxBuildHeight() + 32)
                qy = 0;
            if (enElAire()) {
                // igual de bien de lado que de frente: para eso es redondo
                Vec3 d = new Vec3(piloto.xxa, 0, piloto.zza);
                if (d.lengthSqr() > 1)
                    d = d.normalize();
                d = d.scale(conRayo() ? RAPIDEZ * 0.5 : RAPIDEZ).yRot(-getYRot() * Mth.DEG_TO_RAD);
                qx = d.x;
                qz = d.z;
            }
        }
        double f = vuela ? 0.09 : 0.02;
        vx += (qx - vx) * f;
        vz += (qz - vz) * f;
        vy += (qy - vy) * (vuela ? 0.16 : 0.05);
        if (onGround()) {
            vx *= 0.6;
            vz *= 0.6;
        }
        volar();
    }

    /** Sin piloto o sin batería baja despacio, como una hoja. */
    @Override
    protected void mover(double a, double b) {
        vx *= 0.94;
        vz *= 0.94;
        vy += (-0.22 - vy) * 0.08;
        volar();
    }

    private void volar() {
        if (isInWater())
            vy = Math.max(vy, 0.05);
        if (Math.abs(vx) + Math.abs(vz) < 0.002)
            vx = vz = 0;
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) {
            vx *= -0.3;
            vz *= -0.3;
        }
        if (verticalCollision)
            vy = onGround() ? Math.max(vy, -0.05) : Math.min(vy, 0);
    }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel server) {
            if (tractor > 0 && --tractor == 0)
                entityData.set(TRACTOR, false);
            if (tractor > 0)
                atraer(server);
            antesX = getX();
            antesZ = getZ();
            return;
        }
        giroAntes = giro;
        giro += averiado() ? 0 : getEnergia() <= 0 ? 0.5f : isVehicle() ? 13 : 2;
        inclinaXAntes = inclinaX;
        inclinaZAntes = inclinaZ;
        luzRayoAntes = luzRayo;
        luzRayo = Mth.clamp(luzRayo + (conRayo() ? 0.2f : -0.2f), 0, 1);
        double dx = getX() - xPrevia, dz = getZ() - zPrevia;
        xPrevia = getX();
        zPrevia = getZ();
        if (tickCount < 3 || dx * dx + dz * dz > 9)
            return;
        // lo que se inclina, visto desde el platillo
        Vec3 d = new Vec3(dx, 0, dz).yRot(getYRot() * Mth.DEG_TO_RAD);
        float aire = enElAire() ? 1 : 0;
        inclinaX += (Mth.clamp((float) d.z * 20, -18, 18) * aire - inclinaX) * 0.18f;
        inclinaZ += (Mth.clamp((float) d.x * -20, -18, 18) * aire - inclinaZ) * 0.18f;
        if (conRayo() || isVehicle() && aire > 0 && random.nextInt(3) == 0) {
            double a = random.nextDouble() * Math.PI * 2, r = conRayo() ? RADIO_TRACTOR * Math.sqrt(random.nextDouble()) : 0.7;
            level().addParticle(ParticleTypes.GLOW, getX() + Math.cos(a) * r, getY() - 0.3 - (conRayo() ? random.nextDouble() * 7 : 0), getZ() + Math.sin(a) * r, 0, conRayo() ? 0.12 : -0.04, 0);
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return conRayo() ? getBoundingBox().inflate(1.5).expandTowards(0, -ALCANCE_TRACTOR, 0) : getBoundingBox().inflate(1.5);
    }

    @Override
    protected void sonar(ServerLevel server) {
        // el zumbido lo pone el juego de cada jugador (SonidoVehiculo)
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
        if (!gastar(FE_PLASMA))
            return;
        espera = 5;
        lado = -lado;
        Vec3 fin = mira(p, 96), boca = position().add(new Vec3(1.1 * lado, 0.35, 1.35).yRot(-getYRot() * Mth.DEG_TO_RAD));
        LivingEntity e = enLaMira(p, fin);
        if (e != null)
            fin = e.getBoundingBox().getCenter();
        PlasmaEntity.lanzar(server, p, boca, fin, 2.4, 11, 1.6f, true);
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_PLASMA.get(), SoundSource.PLAYERS, 1.2f, 1.1f + random.nextFloat() * 0.1f);
        avisarTiro();
    }

    /** Mientras se mantiene apretado, el rayo sigue encendido. */
    @Override
    protected void dispararPesada(ServerLevel server, Player p) {
        if (!enElAire() || !gastar(FE_TRACTOR))
            return;
        if (!conRayo()) {
            entityData.set(TRACTOR, true);
            server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_TRACTOR.get(), SoundSource.PLAYERS, 1.4f, 1.1f);
        }
        tractor = 5;
    }

    private static boolean pesa(Entity e) {
        return e instanceof ItemEntity || e instanceof LivingEntity vivo && vivo.isAlive() && !(e instanceof Player) && !Oleadas.esJefe(vivo) && !(e instanceof OvniEntity) && !e.isPassenger();
    }

    /** Los sube hasta quedarse colgando justo debajo, y van con él. Al soltar el botón, caen. */
    private void atraer(ServerLevel server) {
        double suelo = Math.max(getY() - ALCANCE_TRACTOR, server.getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ()) - 1);
        AABB zona = new AABB(getX() - RADIO_TRACTOR, suelo, getZ() - RADIO_TRACTOR, getX() + RADIO_TRACTOR, getY(), getZ() + RADIO_TRACTOR);
        List<Entity> l = server.getEntities(this, zona, PlatilloEntity::pesa);
        // lo que acaba de moverse el platillo, para que lo de abajo no se quede atrás
        double mx = Mth.clamp((getX() - antesX) * 1.1, -1.5, 1.5), mz = Mth.clamp((getZ() - antesZ) * 1.1, -1.5, 1.5);
        for (int i = 0; i < Math.min(8, l.size()); i++) {
            Entity e = l.get(i);
            double falta = getY() - 1.6 - e.getBbHeight() - e.getY();
            Vec3 v = new Vec3((getX() - e.getX()) * 0.35 + mx, Mth.clamp(falta * 0.2, -0.3, 0.42) + (e.isNoGravity() ? 0 : 0.08), (getZ() - e.getZ()) * 0.35 + mz);
            e.setDeltaMovement(v);
            e.fallDistance = 0;
            e.hurtMarked = true;
            if (e instanceof ItemEntity o)
                o.setExtendedLifetime();
        }
    }
}
