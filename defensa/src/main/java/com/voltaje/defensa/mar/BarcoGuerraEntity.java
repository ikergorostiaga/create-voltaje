package com.voltaje.defensa.mar;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.canon.ObusEntity;
import com.voltaje.defensa.vehiculo.VehiculoBlindado;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.entity.PartEntity;

/**
 * El barco de guerra: 19 bloques de acero. El capitán lleva el timón desde lo alto del puente y dispara las dos torres de proa;
 * el segundo que sube maneja el cañón de popa y los demás van en cubierta. Los dos antiaéreos de los lados disparan solos.
 */
public class BarcoGuerraEntity extends VehiculoBlindado implements Estela.Barco {

    /** Lo que se hunde el casco: su y es la de la quilla. */
    public static final double CALADO = 1;
    /** Los ejes de las torres de proa (y, z), lo altos que van los cañones sobre ellos, lo largos que son y lo separados que están. */
    public static final double[][] TORRES = { { 2.65, 4.6 }, { 3.45, 2 } };
    public static final double CANON_Y = 0.6, CANON_LARGO = 3, CANON_X = 0.4;
    /** El cañón de popa: su eje y el largo de sus tubos. */
    public static final Vec3 POPA = new Vec3(0, 2.2, -6.8);
    public static final double POPA_Y = 0.95, POPA_LARGO = 1.9;
    /** Los antiaéreos: el de la izquierda (+x); el otro es igual al otro lado. */
    public static final Vec3 ANTIAEREO = new Vec3(1.78, 2.75, -0.7);
    public static final double AA_Y = 0.55, AA_LARGO = 1.35, AA_ALCANCE = 44;
    /** Donde va cada uno: el capitán, el de popa (gira con su cañón), dos detrás del capitán y dos en la cubierta de atrás. */
    private static final Vec3[] SITIOS = { new Vec3(0, 5.3, -0.25), Vec3.ZERO, new Vec3(0.75, 5.3, -1.25), new Vec3(-0.75, 5.3, -1.25), new Vec3(1.5, 2.78, -5.6),
            new Vec3(-1.5, 2.78, -5.6) };
    /** Puntos del borde del casco, a la altura del agua: con ellos se sabe si toca tierra. */
    private static final double[][] BORDE = { { 0, 9.2 }, { 1, 7 }, { -1, 7 }, { 2, 3.5 }, { -2, 3.5 }, { 2.2, 0 }, { -2.2, 0 }, { 2.1, -4 }, { -2.1, -4 }, { 1.6, -8.4 }, { -1.6, -8.4 } };
    private static final float MAXIMA = 0.46f;
    private static final int SALVA = 4;

    private static final EntityDataAccessor<Integer> CANONAZOS = SynchedEntityData.defineId(BarcoGuerraEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TIROS_POPA = SynchedEntityData.defineId(BarcoGuerraEntity.class, EntityDataSerializers.INT);
    /** A quién dispara cada antiaéreo (su número de entidad), o 0. */
    private static final EntityDataAccessor<Integer> BLANCO_I = SynchedEntityData.defineId(BarcoGuerraEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BLANCO_D = SynchedEntityData.defineId(BarcoGuerraEntity.class, EntityDataSerializers.INT);

    private final Trozo<?>[] trozos = { new Trozo<>(this, 3, 3.2, 0.2, 7), new Trozo<>(this, 4.4, 3.4, 0, 3.6), new Trozo<>(this, 4.4, 3.4, 0, -4),
            new Trozo<>(this, 3.8, 3, 0, -7.6), new Trozo<>(this, 2.6, 2.6, 3.2, -0.6) };

    private double vy;
    private float timon;
    /** Sin capitán, para las pruebas y Ponder: gas y timón, de -1 a 1. */
    private float gasSolo, timonSolo;
    /** Cañonazos que faltan por salir de esta salva, y quién la ha pedido. */
    private int salva, esperaPopa, gatilloPopa;
    @Nullable
    private Player artilleroSalva;
    private int golpeEn;
    @Nullable
    private Entity golpeDe;

    /** Hacia dónde miran las torres y los antiaéreos (grados del mundo) y lo que suben. 0 y 1, las de proa; 2, la de popa; 3 y 4, los antiaéreos. */
    private final float[] giro = new float[5], giroAntes = new float[5], alza = new float[5], alzaAntes = new float[5];

    /** Solo en el cliente. */
    private final int[] canonazoEn = { -1000, -1000, -1000, -1000 };
    private int popaEn = -1000;
    public final Estela estela = new Estela();
    public float balanceo, balanceoAntes, cabeceo, cabeceoAntes;
    private float yawAntes, balanceoV;

    public BarcoGuerraEntity(EntityType<? extends BarcoGuerraEntity> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setId(ENTITY_COUNTER.getAndAdd(trozos.length + 1) + 1);
    }

    // ------------------------------------------------------------------ los trozos del casco

    @Override
    public void setId(int id) {
        super.setId(id);
        // la primera vez se llama antes de que estén hechos
        if (trozos != null)
            for (int i = 0; i < trozos.length; i++)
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

    // ------------------------------------------------------------------ datos

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(CANONAZOS, 0).define(TIROS_POPA, 0).define(BLANCO_I, 0).define(BLANCO_D, 0);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (!level().isClientSide || firstTick)
            return;
        if (dato == CANONAZOS) {
            int canon = Math.floorMod(entityData.get(CANONAZOS), SALVA);
            canonazoEn[canon] = tickCount;
            // el retroceso inclina el barco hacia el lado contrario
            balanceoV += Mth.sin((giro[canon / 2] - getYRot()) * Mth.DEG_TO_RAD) * 0.45f;
        }
        if (dato == TIROS_POPA)
            popaEn = tickCount;
    }

    @Override
    public int vidaMaxima() {
        return 600;
    }

    @Override
    public int capacidad() {
        return 1_500_000;
    }

    @Override
    protected int feAlMoverse() {
        return 120;
    }

    @Override
    public int balasMaximas() {
        return 1_280;
    }

    @Override
    public int pesadaMaxima() {
        return 64;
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
        return DefensaItems.BARCO_GUERRA.get();
    }

    @Override
    public int tipo() {
        return BARCO;
    }

    @Override
    protected String consejo() {
        return switch (getPassengers().size()) {
            case 0 -> "Capitán: W y S, motor; A y D, timón. Clic derecho, salva de cañones";
            case 1 -> "Artillero de popa: dispara con los dos clics";
            default -> "Vas de pasajero: usa tus propias armas";
        };
    }

    // ------------------------------------------------------------------ los que van a bordo

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < SITIOS.length;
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

    private boolean esArtillero(Entity e) {
        return getPassengers().indexOf(e) == 1;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions dimensions, float scale) {
        int i = Mth.clamp(getPassengers().indexOf(e), 0, SITIOS.length - 1);
        if (i == 1)
            // detrás del escudo del cañón, y gira con él
            return POPA.yRot(-getYRot() * Mth.DEG_TO_RAD).add(new Vec3(0, 0.75, -0.95).yRot(-giro[2] * Mth.DEG_TO_RAD));
        return SITIOS[i].yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    /** El que lleva a los pasajeros gira con ellos, como en una barca. */
    @Override
    protected void positionRider(Entity e, MoveFunction mover) {
        super.positionRider(e, mover);
        float vuelta = Mth.wrapDegrees(getYRot() - yRotO);
        if (e instanceof LivingEntity l && !esArtillero(e)) {
            if (level().isClientSide && getPassengers().indexOf(e) > 0) {
                l.setYRot(l.getYRot() + vuelta);
                l.setYHeadRot(l.getYHeadRot() + vuelta);
            }
            l.setYBodyRot(l.getYHeadRot() - Mth.clamp(Mth.wrapDegrees(l.getYHeadRot() - getYRot()), -70, 70));
        } else if (e instanceof LivingEntity l)
            l.setYBodyRot(giro[2]);
    }

    /** A tierra si la hay cerca; si no, al agua, al lado del casco. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity e) {
        for (double lejos = 3; lejos <= 6; lejos++)
            for (int lado = -1; lado <= 1; lado += 2)
                for (double z = 0; z <= 8; z += 2)
                    for (int s = -1; s <= 1; s += 2) {
                        Vec3 p = position().add(new Vec3(lejos * lado, 0, z * s).yRot(-getYRot() * Mth.DEG_TO_RAD));
                        for (int y = 3; y >= 0; y--) {
                            BlockPos b = BlockPos.containing(p.x, getY() + y, p.z);
                            Vec3 sitio = new Vec3(p.x, b.getY() + 1.01, p.z);
                            if (level().getBlockState(b).isFaceSturdy(level(), b, net.minecraft.core.Direction.UP)
                                    && level().noCollision(e, e.getDimensions(e.getPose()).makeBoundingBox(sitio)))
                                return sitio;
                        }
                    }
        return position().add(new Vec3(3, CALADO + 0.2, 0).yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    // ------------------------------------------------------------------ navegar

    /** Al ponerlo con el objeto: atracado de costado delante del que lo pone. */
    @Override
    public boolean acomodar(@Nullable Player p) {
        float yaw = p == null ? getYRot() : p.getYRot() + 90;
        Vec3 c = position(), mira = p == null ? Vec3.ZERO : Vec3.directionFromRotation(0, p.getYRot());
        for (int i = 0; i < 12; i++) {
            double lejos = 2.6 + i / 2;
            float y = i % 2 == 0 ? yaw : yaw + 90;
            Vec3 q = c.add(mira.scale(i % 2 == 0 ? lejos : lejos + 7));
            double agua = Mar.superficie(level(), q.x, q.y + 1, q.z);
            if (Double.isNaN(agua))
                continue;
            setPos(q.x, agua - CALADO, q.z);
            if (choca(q.x, q.z, y) == 0 && level().noCollision(this)) {
                setYRot(y);
                yRotO = y;
                return true;
            }
        }
        return false;
    }

    /** Cuántos puntos del borde del casco dan contra tierra si estuviera ahí. */
    private int choca(double x, double z, float yaw) {
        int n = 0;
        double s = Mth.sin(yaw * Mth.DEG_TO_RAD), c = Mth.cos(yaw * Mth.DEG_TO_RAD);
        for (double[] b : BORDE) {
            double px = x + b[0] * c - b[1] * s, pz = z + b[0] * s + b[1] * c;
            if (Mar.tierra(level(), px, getY() + CALADO - 0.35, pz) || Mar.tierra(level(), px, getY() + CALADO + 0.6, pz))
                n++;
        }
        return n;
    }

    /** A flote: hay agua debajo y no está encallado en seco. */
    public boolean flota() {
        double a = Mar.superficie(level(), getX(), getY() + CALADO, getZ());
        return !Double.isNaN(a) && getY() < a - CALADO + 0.7;
    }

    public float rapidez() {
        return velocidad;
    }

    @Override
    protected void conducir(LivingEntity piloto) {
        boolean anda = getEnergia() > 0;
        navegar(anda ? piloto.zza : 0, anda ? piloto.xxa : 0);
    }

    /** Sin capitán se para solo (o hace lo que le mande la prueba). */
    @Override
    protected void mover(double a, double b) {
        velocidad /= 0.8f;
        navegar(gasSolo, timonSolo);
    }

    private void navegar(float gas, float giraA) {
        double agua = Mar.superficie(level(), getX(), getY() + CALADO, getZ());
        boolean flota = !Double.isNaN(agua) && getY() < agua - CALADO + 0.7;
        if (!flota)
            gas = giraA = 0;
        // un barco así no arranca ni frena de golpe
        if (gas > 0)
            velocidad = Math.min(MAXIMA, velocidad + 0.006f);
        else if (gas < 0)
            velocidad = Math.max(-MAXIMA * 0.45f, velocidad - 0.008f);
        else
            velocidad *= flota ? 0.985f : 0.7f;
        if (Math.abs(velocidad) < 0.002f)
            velocidad = 0;
        timon += (giraA - timon) * 0.08f;
        if (Math.abs(timon) < 0.005f)
            timon = 0;
        float g = -timon * (0.3f + 1.9f * Math.abs(velocidad) / MAXIMA) * (velocidad < -0.02f ? -1 : 1);
        int ahora = choca(getX(), getZ(), getYRot());
        if (g != 0) {
            int n = choca(getX(), getZ(), getYRot() + g);
            if (n == 0 || n < ahora)
                setYRot(getYRot() + g);
            else
                timon = 0;
        }
        double dx = -Mth.sin(getYRot() * Mth.DEG_TO_RAD) * velocidad, dz = Mth.cos(getYRot() * Mth.DEG_TO_RAD) * velocidad;
        if (velocidad != 0) {
            int n = choca(getX() + dx * 1.5, getZ() + dz * 1.5, getYRot());
            if (n > 0 && n >= ahora) {
                // encalla: rebota un poco
                dx = dz = 0;
                velocidad *= -0.15f;
            }
        }
        if (flota)
            vy += (Mth.clamp((agua - CALADO - getY()) * 0.2, -0.25, 0.25) - vy) * 0.4;
        else
            vy = onGround() ? -0.04 : Math.max(-1.6, vy - 0.06);
        setDeltaMovement(dx, vy, dz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision)
            velocidad *= 0.5f;
        if (verticalCollision)
            vy = 0;
    }

    @Override
    public void tick() {
        super.tick();
        for (Trozo<?> t : trozos)
            t.colocar();
        apuntarTodo();
        if (level() instanceof ServerLevel server) {
            defender(server);
            salva(server);
            artilleroPopa(server);
            if (deltaX() * deltaX() + deltaZ() * deltaZ() > 0.0004)
                rompehielos(server);
            xAntes = getX();
            zAntes = getZ();
        } else
            verNavegar();
    }

    private double xAntes, zAntes;

    private double deltaX() {
        return getX() - xAntes;
    }

    private double deltaZ() {
        return getZ() - zAntes;
    }

    /** La proa parte el hielo y se lleva los nenúfares. */
    private void rompehielos(ServerLevel server) {
        if (tickCount < 3)
            return;
        double s = Mth.sin(getYRot() * Mth.DEG_TO_RAD), c = Mth.cos(getYRot() * Mth.DEG_TO_RAD);
        for (int z = -9; z <= 11; z++) {
            double ancho = z > 9 ? 0.6 : z > 6 ? 1.6 : 2.6;
            for (double x = -ancho; x <= ancho; x += 0.8)
                for (int y = 0; y <= 1; y++) {
                    BlockPos p = BlockPos.containing(getX() + x * c - z * s, getY() + CALADO - 0.4 + y, getZ() + x * s + z * c);
                    BlockState b = server.getBlockState(p);
                    if (!Mar.rompible(b))
                        continue;
                    server.destroyBlock(p, false);
                    if (b.is(BlockTags.ICE))
                        server.setBlockAndUpdate(p, Blocks.WATER.defaultBlockState());
                }
        }
    }

    // ------------------------------------------------------------------ hacia dónde apunta cada arma

    public float getGiro(int i, float pt) {
        return Mth.rotLerp(pt, giroAntes[i], giro[i]);
    }

    public float getAlza(int i, float pt) {
        return Mth.lerp(pt, alzaAntes[i], alza[i]);
    }

    /** El punto del mundo donde está el eje de un arma. */
    private Vec3 eje(int i) {
        Vec3 l = i < 2 ? new Vec3(0, TORRES[i][0] + CANON_Y, TORRES[i][1]) : i == 2 ? POPA.add(0, POPA_Y, 0)
                : new Vec3(i == 3 ? ANTIAEREO.x : -ANTIAEREO.x, ANTIAEREO.y + AA_Y, ANTIAEREO.z);
        return position().add(l.yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    private Vec3 direccion(int i) {
        return Vec3.directionFromRotation(-alza[i], giro[i]);
    }

    /** Hacia dónde mira cada arma cuando no la usa nadie, respecto a la proa. */
    private static float descanso(int i) {
        return i == 2 ? 180 : i == 3 ? -35 : i == 4 ? 35 : 0;
    }

    private void apuntarTodo() {
        Player capitan = getControllingPassenger() instanceof Player p ? p : null;
        Entity popa = getPassengers().size() > 1 && !averiado() ? getPassengers().get(1) : null;
        for (int i = 0; i < 5; i++) {
            giroAntes[i] = giro[i];
            alzaAntes[i] = alza[i];
            float centro = getYRot() + descanso(i), quiere = centro, sube = 0, corre = 4;
            LivingEntity quien = i < 2 ? capitan : i == 2 && popa instanceof LivingEntity l ? l : null;
            if (demoMira[i] != null) {
                quiere = centro + demoMira[i][0];
                sube = demoMira[i][1];
            } else if (quien != null) {
                quiere = quien.getYHeadRot();
                sube = Mth.clamp(-quien.getXRot(), i == 2 ? -12 : -2, i == 2 ? 70 : 40);
                corre = i == 2 ? 12 : 5;
            } else if (i > 2 && blanco(i) instanceof Entity e) {
                Vec3 d = e.getBoundingBox().getCenter().subtract(eje(i));
                quiere = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
                sube = Mth.clamp((float) Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())), -20, 85);
                corre = 16;
            }
            // las torres giran con el barco, y no pueden apuntar hacia el puente
            giro[i] += Mth.wrapDegrees(getYRot() - yRotO);
            float tope = i < 2 ? 140 : i == 2 ? 145 : 115, rel = Mth.wrapDegrees(giro[i] - centro);
            float meta = Mth.clamp(Mth.wrapDegrees(quiere - centro), -tope, tope);
            giro[i] = centro + rel + Mth.clamp(meta - rel, -corre, corre);
            alza[i] += Mth.clamp(sube - alza[i], -corre, corre);
            if (tickCount <= 2)
                giro[i] = giroAntes[i] = centro;
        }
    }

    // ------------------------------------------------------------------ antiaéreos: disparan solos

    @Nullable
    public Entity blanco(int i) {
        int id = entityData.get(i == 3 ? BLANCO_I : BLANCO_D);
        return id == 0 ? null : level().getEntity(id);
    }

    private void defender(ServerLevel server) {
        for (int i = 3; i <= 4; i++) {
            EntityDataAccessor<Integer> dato = i == 3 ? BLANCO_I : BLANCO_D;
            LivingEntity t = blanco(i) instanceof LivingEntity l && vale(server, i, l) ? l : null;
            if (t == null && tickCount % 10 == i) {
                Vec3 c = eje(i);
                int cual = i;
                for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(c, AA_ALCANCE * 2, AA_ALCANCE * 2, AA_ALCANCE * 2), x -> x instanceof Enemy))
                    if ((t == null || e.distanceToSqr(c) < t.distanceToSqr(c)) && vale(server, cual, e))
                        t = e;
            }
            entityData.set(dato, t == null ? 0 : t.getId());
            if (t == null || (tickCount + i * 2) % 4 != 0)
                continue;
            Vec3 b = eje(i), d = t.getBoundingBox().getCenter().subtract(b).normalize();
            if (d.dot(direccion(i)) < 0.96 || !gastar(40))
                continue;
            setBalas(getBalas() - 1);
            Danos.golpear(server, t, 4, null);
            if (tickCount % 8 == 0)
                server.playSound(null, b.x, b.y, b.z, DefensaRegistro.SON_BALA.get(), SoundSource.PLAYERS, 0.7f, 1.15f + random.nextFloat() * 0.1f);
        }
    }

    /** Si ese antiaéreo puede dispararle: vivo, a tiro, por su lado y sin nada en medio. */
    private boolean vale(ServerLevel server, int i, LivingEntity e) {
        if (averiado() || getBalas() <= 0 || getEnergia() < 40 || !e.isAlive() || e.isInvulnerable())
            return false;
        Vec3 b = eje(i), c = e.getBoundingBox().getCenter(), d = c.subtract(b);
        if (d.length() > AA_ALCANCE + e.getBbWidth() / 2)
            return false;
        float rel = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-d.x, d.z)) - getYRot() - descanso(i));
        return Math.abs(rel) < 112 && server.clip(new ClipContext(b, c, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    // ------------------------------------------------------------------ las armas que se manejan

    @Override
    protected boolean manejaBalas(Player p) {
        return p == getFirstPassenger() || esArtillero(p);
    }

    @Override
    protected boolean manejaPesada(Player p) {
        return p == getFirstPassenger() || esArtillero(p);
    }

    /** El artillero de popa dispara lo suyo con los dos botones, sin estorbar al capitán. */
    @Override
    public void apretar(Player p, boolean pesada) {
        if (esArtillero(p))
            gatilloPopa = 4;
        else
            super.apretar(p, pesada);
    }

    /** Clic izquierdo del capitán: las ametralladoras del puente. */
    @Override
    protected void dispararBalas(ServerLevel server, Player p) {
        if (!gastar(50))
            return;
        espera = 3;
        setBalas(getBalas() - 1);
        bala(server, p, 64, 6);
        server.playSound(null, getX(), getY() + 4, getZ(), DefensaRegistro.SON_BALA.get(), SoundSource.PLAYERS, 0.8f, 0.8f + random.nextFloat() * 0.1f);
        avisarTiro();
    }

    /** Clic derecho del capitán: los cuatro cañones de proa, uno detrás de otro. */
    @Override
    protected void dispararPesada(ServerLevel server, Player p) {
        if (Math.abs(Mth.wrapDegrees(p.getYHeadRot() - getYRot())) > 146) {
            esperaPesada = 12;
            avisar(p, "Los cañones de proa no llegan ahí: gira el barco", ChatFormatting.GOLD);
            return;
        }
        if (!gastar(6_000))
            return;
        esperaPesada = 76;
        salva = Math.min(SALVA, getPesada()) * 3;
        artilleroSalva = p;
    }

    /** Una salva sin nadie al mando, para las pruebas y las fotos. */
    public void demoSalva() {
        salva = SALVA * 3;
    }

    /** Para Ponder, que no tiene tripulación: hacia dónde miran sus armas (grados desde su sitio) y cuánto suben. */
    public final float[][] demoMira = new float[5][];

    /** Para Ponder: el retroceso del siguiente cañón de proa. */
    public void demoTiro() {
        entityData.set(CANONAZOS, entityData.get(CANONAZOS) + 1);
    }

    private void salva(ServerLevel server) {
        if (salva <= 0 || averiado()) {
            salva = 0;
            return;
        }
        if (--salva % 3 != 2)
            return;
        if (artilleroSalva != null)
            setPesada(getPesada() - 1);
        // el juego de cada jugador sabe qué cañón es por la cuenta
        int n = entityData.get(CANONAZOS) + 1, canon = Math.floorMod(n, SALVA), torre = canon / 2;
        entityData.set(CANONAZOS, n);
        Vec3 d = direccion(torre), b = eje(torre).add(new Vec3(canon % 2 == 0 ? CANON_X : -CANON_X, 0, 0).yRot(-giro[torre] * Mth.DEG_TO_RAD)).add(d.scale(CANON_LARGO));
        if (artilleroSalva != null && hasPassenger(artilleroSalva)) {
            Vec3 fin = mira(artilleroSalva, 160);
            LivingEntity e = enLaMira(artilleroSalva, fin);
            Vec3 a = (e == null ? fin : e.getBoundingBox().getCenter()).subtract(b).normalize();
            if (a.dot(d) > 0.96)
                d = a;
        }
        d = d.add(random.nextGaussian() * 0.006, random.nextGaussian() * 0.004, random.nextGaussian() * 0.006);
        ObusEntity o = new ObusEntity(DefensaRegistro.OBUS.get(), server);
        o.lanzar(b, b.add(d), 50, id(artilleroSalva));
        server.addFreshEntity(o);
        Danos.particulas(server, ParticleTypes.LARGE_SMOKE, b, 14, 0.25, 0.05);
        Danos.particulas(server, ParticleTypes.CAMPFIRE_COSY_SMOKE, b, 3, 0.2, 0.02);
        Danos.particulas(server, ParticleTypes.FLAME, b, 10, 0.12, 0.08);
        server.playSound(null, b.x, b.y, b.z, DefensaRegistro.SON_CANON.get(), SoundSource.PLAYERS, 4, 0.85f + random.nextFloat() * 0.1f);
        avisarPesada();
        if (salva == 0)
            artilleroSalva = null;
    }

    private void artilleroPopa(ServerLevel server) {
        if (esperaPopa > 0)
            esperaPopa--;
        if (gatilloPopa <= 0 || --gatilloPopa < 0 || esperaPopa > 0 || averiado() || getPassengers().size() < 2 || !(getPassengers().get(1) instanceof Player p))
            return;
        if (getBalas() < 2 || !gastar(150)) {
            esperaPopa = 20;
            avisar(p, getBalas() < 2 ? "Al barco no le quedan balas" : "El barco no tiene batería", ChatFormatting.RED);
            return;
        }
        esperaPopa = 6;
        setBalas(getBalas() - 2);
        Vec3 fin = mira(p, 80);
        LivingEntity e = enLaMira(p, fin);
        Vec3 c = e == null ? fin : e.getBoundingBox().getCenter();
        if (e != null)
            Danos.golpear(server, e, 9, p.getUUID());
        Danos.explosion(server, c, 2.2f, 5, p.getUUID());
        Danos.particulas(server, ParticleTypes.EXPLOSION, c, 1, 0, 0);
        server.playSound(null, getX(), getY() + 2, getZ(), DefensaRegistro.SON_CANON.get(), SoundSource.PLAYERS, 1.1f, 1.7f + random.nextFloat() * 0.1f);
        entityData.set(TIROS_POPA, entityData.get(TIROS_POPA) + 1);
    }

    /** La bocina: suena lejos y echa vapor por la chimenea. */
    public void bocina(Player p) {
        if (p != getFirstPassenger() || !(level() instanceof ServerLevel server) || tickCount - bocinaEn < 50)
            return;
        bocinaEn = tickCount;
        server.playSound(null, getX(), getY() + 5, getZ(), DefensaRegistro.SON_BOCINA.get(), SoundSource.PLAYERS, 6, 1);
        Vec3 c = position().add(new Vec3(0, 6.2, -3.3).yRot(-getYRot() * Mth.DEG_TO_RAD));
        Danos.particulas(server, ParticleTypes.CLOUD, c, 24, 0.15, 0.12);
    }

    private int bocinaEn = -100;

    // ------------------------------------------------------------------ daño

    /** Una explosión da a varios trozos a la vez: solo cuenta una. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity de = source.getDirectEntity();
        if (de != null && de == golpeDe && golpeEn == tickCount)
            return false;
        golpeDe = de;
        golpeEn = tickCount;
        return super.hurt(source, amount);
    }

    // ------------------------------------------------------------------ lo que se ve

    @Override
    public Estela estela() {
        return estela;
    }

    @Override
    public float proa() {
        return 8.6f;
    }

    @Override
    public float popa() {
        return 8.6f;
    }

    @Override
    public float mangas() {
        return 1.9f;
    }

    @Override
    public double calado() {
        return CALADO;
    }

    /** A bordo se va de pie. */
    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    public float edadCanon(int i, float pt) {
        return tickCount - canonazoEn[i] + pt;
    }

    public float edadPopa(float pt) {
        return tickCount - popaEn + pt;
    }

    private void verNavegar() {
        boolean agua = flota();
        estela.tick(this, agua);
        float v = estela.rapidez, vuelta = Mth.wrapDegrees(getYRot() - yawAntes);
        yawAntes = getYRot();
        balanceoAntes = balanceo;
        cabeceoAntes = cabeceo;
        // se tumba hacia fuera al girar y vuelve solo, como un péndulo
        balanceoV += (Mth.clamp(vuelta * 2.2f, -4, 4) - balanceo) * 0.02f - balanceoV * 0.06f;
        balanceo += balanceoV;
        cabeceo += (-Math.min(1, v * 2.2f) * 1.6f - cabeceo) * 0.04f;
        if (tickCount < 3)
            return;
        if (agua && v > 0.06f)
            for (int lado = -1; lado <= 1; lado += 2)
                for (int i = 0; i < 1 + v * 8; i++) {
                    double z = 7.6 + random.nextDouble() * 1.4;
                    Vec3 p = position().add(new Vec3(lado * (0.25 + (9 - z) * 0.35), CALADO + 0.15, z).yRot(-getYRot() * Mth.DEG_TO_RAD));
                    Vec3 d = new Vec3(lado * (0.05 + v * 0.35), 0.06 + v * 0.35 * random.nextDouble(), v * 0.5).yRot(-getYRot() * Mth.DEG_TO_RAD);
                    level().addParticle(random.nextInt(4) == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, p.x, p.y, p.z, d.x, d.y, d.z);
                }
        // humo de la chimenea
        if (!averiado() && (isVehicle() || v > 0.05f) && getEnergia() > 0 && random.nextInt(3) == 0) {
            Vec3 p = position().add(new Vec3(0, 6.1, -3.35).yRot(-getYRot() * Mth.DEG_TO_RAD));
            level().addParticle(v > 0.3f ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, p.x + random.nextGaussian() * 0.12, p.y, p.z + random.nextGaussian() * 0.12, 0, 0.05, 0);
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(24, 8, 24);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 220 * 220;
    }

    @Override
    protected void sonar(ServerLevel server) {
        // el motor suena en el juego de cada jugador (SonidoVehiculo)
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // para las pruebas: navegar solo, soltar una salva
        gasSolo = tag.getFloat("Gas");
        timonSolo = tag.getFloat("Timon");
        if (tag.getBoolean("Salva"))
            demoSalva();
    }
}
