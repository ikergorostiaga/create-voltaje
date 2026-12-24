package com.voltaje.vehiculo;

import com.voltaje.Logros;
import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.accion.Acelerable;
import com.voltaje.clima.Ambiente;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Avioneta eléctrica: dos plazas, una detrás de otra, y maletero. Vuela de verdad: coge carrerilla, despega cuando va deprisa,
 * va hacia donde mira el piloto, gana velocidad al bajar y la pierde al subir, y si va muy despacio cae. Sin batería planea.
 */
public class AvionetaEntity extends VehiculoConMaletero implements Acelerable {

    /** Bloques por tick a los que las alas ya la sostienen. */
    public static final double DESPEGUE = 0.6;
    /** Por debajo de esto las alas no hacen nada. */
    private static final double MINIMA = 0.28;
    private static final double EMPUJE = 0.013;
    /** Lo que gana (o pierde) por tick al bajar (o subir) del todo recta. */
    private static final double CUESTA = 0.026;
    /** Dónde van el piloto y, detrás, el pasajero. */
    private static final Vec3[] SITIOS = { new Vec3(0, 0.86, 0.36), new Vec3(0, 0.86, -0.72) };
    /** Alrededor de este punto se inclina, a la altura de los asientos: así los de dentro no se salen. */
    public static final double PIVOTE = 1.25;

    /** El motor, de 0 a 1. Lo lleva el servidor (para gastar batería y para los que miran) y también el juego del que pilota. */
    private static final EntityDataAccessor<Float> GAS = SynchedEntityData.defineId(AvionetaEntity.class, EntityDataSerializers.FLOAT);

    /** Lo que pide el que pilota, que lo pone su juego: tirar hacia arriba (salto) y mirar sin girar (correr). */
    public boolean tirar, miraLibre;

    private float gas;
    private double v;
    private Vec3 va = Vec3.ZERO;
    private float arrastre;

    /** Los bloques que lleva volados sin tocar el suelo (solo en el servidor). */
    private double volado;

    private int pasos;
    private double metaX, metaY, metaZ;
    private float metaGiro, metaCabeceo;

    /** Solo para dibujarla: hélice, inclinaciones, mandos de las alas, ruedas (1 = fuera) y lo que corre de verdad. */
    public float helice, heliceAntes, alabeo, alabeoAntes, timon, timonAntes, elevador, elevadorAntes, tren = 1, trenAntes = 1, rueda, ruedaAntes;
    private double xPrevia, yPrevia, zPrevia;
    private float giroPrevio, cabeceoPrevio, rapidez, suben;

    public AvionetaEntity(EntityType<? extends AvionetaEntity> type, Level level) {
        super(type, level);
        // la gravedad la llevan sus alas: así el servidor no cree que alguien está volando con trampas
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(GAS, 0f);
    }

    @Override
    protected Item objeto() {
        return VoltajeItems.AVIONETA.get();
    }

    @Override
    public int capacidad() {
        return VoltajeConfig.get(VoltajeConfig.AVIONETA_CAPACIDAD);
    }

    @Override
    @Nullable
    protected Component alSubir(Player player) {
        if (!getPassengers().isEmpty())
            return Component.literal("Vas de pasajero: disfruta de las vistas");
        if (getEnergia() <= 0)
            return Component.literal("La avioneta no tiene batería: llévala a un poste de carga").withStyle(ChatFormatting.RED);
        if (Ambiente.aire(level()) <= 0)
            return Component.literal("Aquí no hay aire: las alas no sirven de nada").withStyle(ChatFormatting.RED);
        return Component.literal("W para dar motor. Cuando corra, mira hacia arriba (o salta) para despegar");
    }

    public float getGas() {
        return isControlledByLocalInstance() ? gas : entityData.get(GAS);
    }

    /** Para las escenas de Ponder, donde no hay nadie que dé gas. */
    public void ponerGas(float g) {
        gas = g;
        entityData.set(GAS, g);
    }

    /** Bloques por tick, medido por lo que se mueve. */
    public float rapidez() {
        return rapidez;
    }

    /** Lo que sube o baja, en bloques por tick. */
    public float sube() {
        return suben;
    }

    public boolean enElAire() {
        return !onGround() && !isInWater();
    }

    /** Si va tan despacio que las alas ya no la sostienen. */
    public boolean seCae() {
        return enElAire() && rapidez < DESPEGUE * 0.8 && Ambiente.aire(level()) > 0;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity l ? l : null;
    }

    @Override
    public float maxUpStep() {
        return onGround() ? 1.0f : 0.3f;
    }

    // ------------------------------------------------------------------ los que van dentro

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dimensions, float scale) {
        // con el morro arriba, el de atrás va más bajo
        float cab = getXRot() * Mth.DEG_TO_RAD;
        Vec3 s = SITIOS[Mth.clamp(getPassengers().indexOf(e), 0, 1)].subtract(0, PIVOTE, 0).xRot(-cab).add(0, PIVOTE, 0);
        return s.yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mover) {
        super.positionRider(e, mover);
        e.setYRot(e.getYRot() + arrastre);
        e.setYHeadRot(e.getYHeadRot() + arrastre);
        if (e instanceof LivingEntity l)
            l.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        for (double x : new double[] { 1.3, -1.3 }) {
            Vec3 p = position().add(new Vec3(x, enElAire() ? 0.1 : 0.9, 0).yRot(-getYRot() * Mth.DEG_TO_RAD));
            if (level().noCollision(e, e.getBoundingBox().move(p.subtract(e.position()))))
                return p;
        }
        return new Vec3(getX(), getY() + getBbHeight(), getZ());
    }

    @Override
    public boolean causeFallDamage(float distancia, float veces, DamageSource source) {
        // el golpe al aterrizar lo cuenta chocar()
        return false;
    }

    // ------------------------------------------------------------------ volar

    @Override
    public void tick() {
        super.tick();
        arrastre = 0;
        LivingEntity piloto = getControllingPassenger();
        if (piloto == null || getEnergia() <= 0)
            gas = Math.max(0, gas - 0.03f);
        else
            gas = Mth.clamp(gas + (piloto.zza > 0 ? 0.025f : piloto.zza < 0 ? -0.04f : 0), 0, 1);
        if (isInWater())
            gas = 0;
        if (isControlledByLocalInstance()) {
            pasos = 0;
            volar(piloto);
        } else if (level().isClientSide)
            suave();
        if (!level().isClientSide) {
            entityData.set(GAS, gas);
            if (gas > 0)
                setEnergia(getEnergia() - Mth.ceil(gas * VoltajeConfig.get(VoltajeConfig.AVIONETA_FE)));
        }
        medir();
        if (getControllingPassenger() instanceof ServerPlayer p) {
            double antes = volado;
            volado = enElAire() ? volado + rapidez : 0;
            if (antes < 80 && volado >= 80)
                Logros.dar(p, "avioneta");
            if (antes < 1000 && volado >= 1000)
                Logros.dar(p, "avioneta_lejos");
        }
    }

    private void volar(@Nullable LivingEntity piloto) {
        float aire = Ambiente.aire(level());
        boolean suelo = onGround(), libre = piloto == null || miraLibre;
        double max = VoltajeConfig.get(VoltajeConfig.AVIONETA_VELOCIDAD);
        // el motor empuja, el aire frena (a tope de motor, justo lo que empuja) y las cuestas ayudan o estorban
        v += gas * EMPUJE * Math.min(1, aire) - EMPUJE / (max * max) * v * Math.abs(v);
        if (suelo) {
            boolean freno = piloto != null && piloto.zza < 0 && gas <= 0;
            if (freno)
                v = v > 0 ? Math.max(0, v - 0.028) : Math.max(-0.1, v - 0.005);
            else if (gas <= 0)
                v = Math.abs(v) < 0.004 ? 0 : v * (piloto == null ? 0.94 : 0.985);
        } else
            v = Math.max(0, v + Mth.sin(getXRot() * Mth.DEG_TO_RAD) * CUESTA);
        float alas = (float) Mth.clamp((v - MINIMA) / (DESPEGUE - MINIMA), 0, 1) * Math.min(1, aire);

        // en el suelo solo giran las ruedas (A y D); en el aire va hacia donde mira el piloto, y A y D ayudan
        float gira = 0;
        if (piloto != null) {
            if (suelo)
                arrastre = -piloto.xxa * 3.6f * (float) (Math.min(1, Math.abs(v) / 0.12) * Math.signum(v));
            else {
                arrastre = -piloto.xxa * 1.9f * alas;
                if (!libre)
                    gira = Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()) * 0.11f, -3.4f, 3.4f) * alas;
            }
        }
        setYRot(getYRot() + arrastre + gira);

        boolean despega = suelo && v >= DESPEGUE && aire > 0 && piloto != null && (tirar || piloto.getXRot() < -5);
        float quiere = suelo && !despega ? 0 : libre && !tirar ? (piloto == null ? 7 : getXRot()) : tirar ? -28 : Mth.clamp(piloto.getXRot(), -50, 65);
        if (despega)
            quiere = Math.min(-8, Math.max(quiere, -28));
        else if (!suelo && alas < 0.75f)
            // sin velocidad, el morro cae solo
            quiere = Math.max(quiere, 34 * (1 - alas));
        setXRot(getXRot() + Mth.clamp((quiere - getXRot()) * 0.14f, -2.4f, 2.4f));

        Vec3 meta = Vec3.directionFromRotation(suelo && !despega ? 0 : getXRot(), getYRot()).scale(v);
        if (suelo && !despega)
            va = new Vec3(meta.x, -0.1, meta.z);
        else {
            if (getY() > level().getMaxBuildHeight() + 80 && meta.y > 0)
                meta = new Vec3(meta.x, 0, meta.z);
            meta = meta.add(0, -(1 - alas) * (aire > 0 ? 0.75 : 1.6), 0);
            double f = despega ? 0.5 : 0.1 + 0.12 * alas;
            va = va.lerp(meta, f);
        }
        if (isInWater()) {
            // ameriza: flota y se para
            v *= 0.92;
            va = new Vec3(va.x * 0.9, isUnderWater() ? 0.08 : Math.max(-0.02, va.y * 0.5), va.z * 0.9);
        }
        mover();
    }

    private void mover() {
        Vec3 antes = va;
        double x = getX(), z = getZ();
        setDeltaMovement(va);
        move(MoverType.SELF, va);
        float golpe = 0;
        if (horizontalCollision) {
            double iba = antes.horizontalDistance(), queda = Math.hypot(getX() - x, getZ() - z);
            if (iba - queda > 0.3) {
                golpe = (float) (iba - queda);
                v = queda * 0.5;
                va = new Vec3(getX() - x, antes.y, getZ() - z).scale(0.5);
            }
        }
        if (verticalCollision && onGround() && antes.y < -0.45)
            golpe = Math.max(golpe, (float) -antes.y);
        if (verticalCollision)
            va = new Vec3(va.x, 0, va.z);
        if (golpe > 0.45f) {
            gas = golpe > 0.8f ? 0 : gas;
            if (level().isClientSide)
                ChoquePayload.enviar(this, golpe);
            else
                chocar(golpe);
        }
    }

    /** Un golpe contra algo (o un aterrizaje a plomo). La avioneta aguanta, pero los de dentro se llevan el porrazo. */
    void chocar(float golpe) {
        if (!(level() instanceof ServerLevel server))
            return;
        golpe = Math.min(golpe, 2.5f);
        if (golpe > 0.8f)
            gas = 0;
        server.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1, getZ(), (int) (golpe * 14), 0.8, 0.4, 0.8, 0.02);
        server.sendParticles(ParticleTypes.CRIT, getX(), getY() + 1, getZ(), (int) (golpe * 20), 0.9, 0.4, 0.9, 0.3);
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.NEUTRAL, 0.6f + golpe * 0.3f, 0.7f);
        float dano = (golpe - 0.45f) * 9;
        for (Entity e : getPassengers())
            e.hurt(damageSources().flyIntoWall(), dano);
    }

    @Override
    public void acelerar(double x, double z) {
        v = Acelerable.empujada((float) v, getYRot() * Mth.DEG_TO_RAD, x, z);
    }

    // ------------------------------------------------------------------ lo que se ve

    /** Lo que se mueve de verdad, y con eso cómo van los mandos, la hélice y las ruedas. */
    private void medir() {
        double dx = getX() - xPrevia, dy = getY() - yPrevia, dz = getZ() - zPrevia;
        xPrevia = getX();
        yPrevia = getY();
        zPrevia = getZ();
        float giro = Mth.wrapDegrees(getYRot() - giroPrevio), cab = getXRot() - cabeceoPrevio;
        giroPrevio = getYRot();
        cabeceoPrevio = getXRot();
        heliceAntes = helice;
        alabeoAntes = alabeo;
        timonAntes = timon;
        elevadorAntes = elevador;
        trenAntes = tren;
        ruedaAntes = rueda;
        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (tickCount < 3 || d > 8)
            return;
        rapidez += ((float) d - rapidez) * 0.3f;
        suben += ((float) dy - suben) * 0.3f;
        boolean vuela = enElAire();
        float g = getGas();
        // al planear, el aire también la hace girar un poco
        helice += Math.max(g * 62, vuela ? Math.min(20, rapidez * 16) : 0);
        alabeo += ((vuela ? Mth.clamp(giro * 14, -58, 58) : 0) - alabeo) * 0.14f;
        timon += (Mth.clamp(giro * 9, -25, 25) - timon) * 0.3f;
        elevador += (Mth.clamp(cab * 11, -25, 25) - elevador) * 0.3f;
        if (onGround())
            rueda += (float) (dx * -Mth.sin(getYRot() * Mth.DEG_TO_RAD) + dz * Mth.cos(getYRot() * Mth.DEG_TO_RAD)) * 286;
        // el tren de aterrizaje se guarda al alejarse del suelo
        boolean fuera = !vuela || !level().noCollision(this, getBoundingBox().expandTowards(0, -7, 0));
        tren = Mth.clamp(tren + (fuera ? 0.05f : -0.035f), 0, 1);
        if (level().isClientSide)
            estelas(vuela, g);
    }

    /** Al girar o bajar deprisa, las puntas de las alas dejan una estela blanca. */
    private void estelas(boolean vuela, float g) {
        if (!vuela || rapidez < 0.9f || Math.abs(alabeo) < 24 && getXRot() < 24)
            return;
        for (int lado = -1; lado <= 1; lado += 2) {
            Vec3 p = punto(3.25 * lado, 0.95, -0.3);
            level().addParticle(ParticleTypes.CLOUD, true, p.x, p.y, p.z, 0, 0, 0);
        }
    }

    /** Un punto de la avioneta (x a la izquierda, y arriba, z hacia el morro, en bloques desde el suelo), inclinada como va. */
    public Vec3 punto(double x, double y, double z) {
        return new Vec3(x, y - PIVOTE, z).zRot(-alabeo * Mth.DEG_TO_RAD).xRot(-getXRot() * Mth.DEG_TO_RAD).yRot(-getYRot() * Mth.DEG_TO_RAD).add(getX(), getY() + PIVOTE, getZ());
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(3.5, 1.5, 3.5);
    }

    // ------------------------------------------------------------------ suavizar lo que llega del servidor

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int n) {
        metaX = x;
        metaY = y;
        metaZ = z;
        metaGiro = yaw;
        metaCabeceo = pitch;
        pasos = 3;
    }

    private void suave() {
        if (pasos <= 0)
            return;
        double f = 1.0 / pasos;
        setPos(getX() + (metaX - getX()) * f, getY() + (metaY - getY()) * f, getZ() + (metaZ - getZ()) * f);
        setYRot(getYRot() + Mth.wrapDegrees(metaGiro - getYRot()) * (float) f);
        setXRot(getXRot() + (metaCabeceo - getXRot()) * (float) f);
        pasos--;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Gas", gas);
        tag.putDouble("Velocidad", v);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        gas = tag.getFloat("Gas");
        entityData.set(GAS, gas);
        v = tag.getDouble("Velocidad");
        va = Vec3.directionFromRotation(getXRot(), getYRot()).scale(v);
    }
}
