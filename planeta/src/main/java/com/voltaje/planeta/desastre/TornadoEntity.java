package com.voltaje.planeta.desastre;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.item.SondaEntity;
import com.voltaje.planeta.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * El remolino: chupa lo que tiene cerca, lo sube dando vueltas y lo tira por arriba, y va pelando las casas de arriba abajo. El pequeño (el que
 * sale de un tornado embotellado) persigue monstruos y no rompe nada.
 */
public class TornadoEntity extends Entity {

    public static final ResourceKey<DamageType> DANO = ResourceKey.create(Registries.DAMAGE_TYPE, com.voltaje.planeta.VoltajePlaneta.rl("escombros"));
    private static final EntityDataAccessor<Integer> FUERZA = SynchedEntityData.defineId(TornadoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> MINI = SynchedEntityData.defineId(TornadoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SE_VA = SynchedEntityData.defineId(TornadoEntity.class, EntityDataSerializers.BOOLEAN);
    /** Lo que dura el que sale de la botella. */
    public static final int DURA_MINI = 260;

    /** Un bloque que da vueltas en él. Solo se ve. */
    public static final class Resto {
        public final BlockState que;
        public final float vel, giro;
        public float angulo, alto, abre;
        public int edad = 0;

        Resto(BlockState que, float angulo, float alto, float abre, float vel, float giro) {
            this.que = que;
            this.angulo = angulo;
            this.alto = alto;
            this.abre = abre;
            this.vel = vel;
            this.giro = giro;
        }
    }

    /** Hacia dónde va, en radianes. */
    public double rumbo = 0;
    @Nullable
    private UUID amo;
    private int yendose = 0;
    /** De 0 a 1: cuando nace baja de las nubes, y al irse se deshace. */
    public float cuajo = 0, cuajoAntes = 0;
    public final List<Resto> restos = new ArrayList<>();
    private int lerp = 0;
    private double lerpX, lerpY, lerpZ;
    /** Dónde estaba en el tick anterior, y lo que ha andado desde entonces. */
    private double xAntes = Double.NaN, zAntes, andaX, andaZ;

    public TornadoEntity(EntityType<? extends TornadoEntity> t, Level l) {
        super(t, l);
        noPhysics = true;
        setNoGravity(true);
    }

    public void preparar(int fuerza, boolean mini) {
        entityData.set(FUERZA, fuerza);
        entityData.set(MINI, mini);
    }

    public void de(@Nullable Entity e) {
        amo = e == null ? null : e.getUUID();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(FUERZA, 1);
        b.define(MINI, false);
        b.define(SE_VA, false);
    }

    public int fuerza() {
        return entityData.get(FUERZA);
    }

    public boolean mini() {
        return entityData.get(MINI);
    }

    public void deshacer() {
        entityData.set(SE_VA, true);
    }

    // ------------------------------------------------------------------ medidas

    /** El radio del pie. */
    public float radio() {
        return mini() ? 1.1f : 1.8f + fuerza() * 1.25f;
    }

    public float alto() {
        return mini() ? 11 : 46 + fuerza() * 13;
    }

    public static double alcance(int fuerza) {
        return 14 + fuerza * 5.5;
    }

    public double alcance() {
        return mini() ? 9 : alcance(fuerza());
    }

    /** Lo ancho que es a esa altura (de 0 a 1): estrecho abajo y como una trompeta arriba. */
    public float ancho(float h) {
        return radio() * (0.75f + 0.7f * h + 3.1f * h * h * h);
    }

    /** El suelo de ese sitio, sin contar los árboles ni las casas altas: el pie va por abajo. */
    public static double piso(ServerLevel l, BlockPos b) {
        int aqui = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, b.getX(), b.getZ()), y = aqui;
        for (int[] d : new int[][] { { 9, 0 }, { -9, 0 }, { 0, 9 }, { 0, -9 } }) {
            BlockPos p = b.offset(d[0], 0, d[1]);
            if (l.isLoaded(p))
                y = Math.min(y, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()));
        }
        return Math.max(y, aqui - 12);
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        cuajoAntes = cuajo;
        cuajo = Mth.clamp(cuajo + (entityData.get(SE_VA) ? -0.0125f : mini() ? 0.05f : 0.014f), 0, 1);
        if (level() instanceof ServerLevel l)
            servidor(l);
        else {
            if (lerp > 0) {
                setPos(getX() + (lerpX - getX()) / lerp, getY() + (lerpY - getY()) / lerp, getZ() + (lerpZ - getZ()) / lerp);
                lerp--;
            }
            cliente();
        }
    }

    private void servidor(ServerLevel l) {
        if (entityData.get(SE_VA)) {
            if (++yendose > 80)
                discard();
            return;
        }
        if (mini()) {
            if (tickCount > DURA_MINI)
                deshacer();
            cazar(l);
        }
        if (cuajo < 0.45f)
            return;
        chupar(l);
        if (!mini() && Proteccion.rompe(l))
            arrancar(l);
    }

    /** El pequeño va hacia el monstruo que tenga más cerca, y si no hay, sigue recto. */
    private void cazar(ServerLevel l) {
        LivingEntity mejor = null;
        double cerca = 24 * 24;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(24, 12, 24), v -> v instanceof net.minecraft.world.entity.monster.Enemy && v.isAlive()))
            if (v.distanceToSqr(this) < cerca) {
                cerca = v.distanceToSqr(this);
                mejor = v;
            }
        if (mejor != null && cerca > 2)
            rumbo = Mth.rotLerp(0.15f, (float) (rumbo * Mth.RAD_TO_DEG), (float) (Mth.atan2(mejor.getZ() - getZ(), mejor.getX() - getX()) * Mth.RAD_TO_DEG)) * Mth.DEG_TO_RAD;
        double v = mejor != null && cerca < 6 ? 0.06 : 0.24, x = getX() + Math.cos(rumbo) * v, z = getZ() + Math.sin(rumbo) * v;
        // sigue el suelo, subiendo escalones
        BlockPos p = BlockPos.containing(x, getY() + 1.2, z);
        int baja = 0;
        while (baja < 5 && l.getBlockState(p).getCollisionShape(l, p).isEmpty()) {
            p = p.below();
            baja++;
        }
        setPos(x, Mth.lerp(0.3, getY(), p.getY() + 1), z);
    }

    private void chupar(ServerLevel l) {
        double r = alcance(), sube = mini() ? 9 : 9 + fuerza() * 6;
        andaX = Double.isNaN(xAntes) ? 0 : Mth.clamp(getX() - xAntes, -1, 1);
        andaZ = Double.isNaN(xAntes) ? 0 : Mth.clamp(getZ() - zAntes, -1, 1);
        xAntes = getX();
        zAntes = getZ();
        int f = mini() ? 3 : fuerza();
        for (Entity e : l.getEntities(this, new AABB(getX() - r, getY() - 5, getZ() - r, getX() + r, getY() + sube + 16, getZ() + r))) {
            if (e instanceof TornadoEntity || e instanceof OlaEntity || e.isSpectator() || e.isPassenger() || e instanceof Player p && (p.isCreative() || p.getAbilities().flying))
                continue;
            if (mini() && (!(e instanceof LivingEntity) || e.getUUID().equals(amo) || e instanceof Player && !l.getServer().isPvpAllowed()
                    || e instanceof net.minecraft.world.entity.OwnableEntity o && o.getOwnerUUID() != null && o.getOwnerUUID().equals(amo)))
                continue;
            double dx = getX() - e.getX(), dz = getZ() - e.getZ(), d = Math.sqrt(dx * dx + dz * dz);
            if (d > r || !(e instanceof SondaEntity) && !(e instanceof FallingBlockEntity) && Proteccion.aCubierto(e, position()))
                continue;
            double nx = d < 0.01 ? 0 : dx / d, nz = d < 0.01 ? 0 : dz / d, cerca = 1 - d / r, sobre = e.getY() - getY();
            // el que pesa se mueve menos
            double pesa = e instanceof LivingEntity v ? 1 - 0.75 * Mth.clamp(v.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE), 0, 1) : 1;
            double tira = (0.018 + 0.016 * f) * Math.pow(cerca, 1.3) * pesa;
            Vec3 v = e.getDeltaMovement();
            double hondo = ancho((float) Mth.clamp(sobre / alto(), 0, 1)) * 1.5;
            if (d < hondo + 1.5) {
                // dentro: da vueltas alrededor del eje y sube, hasta que arriba lo suelta de lado
                double gira = (0.42 + 0.07 * f) * pesa;
                boolean arriba = sobre > sube;
                if (arriba)
                    v = new Vec3(-nz * gira * 1.5 - nx * 0.6, Math.min(v.y, 0.3), nx * gira * 1.5 - nz * 0.6);
                else {
                    // el sitio al que toca llegar en este tick: el mismo círculo, un poco más allá, y con el tornado
                    double a = gira / Math.max(d, 1.6), r2 = Mth.lerp(0.1, d, hondo * 0.6), c = Math.cos(a), q = Math.sin(a);
                    double qx = -(nx * c - nz * q) * r2 + dx, qz = -(nx * q + nz * c) * r2 + dz;
                    v = new Vec3(v.x * 0.25 + (qx + andaX) * 0.75, Mth.lerp(0.35, v.y, (0.24 + 0.05 * f) * pesa), v.z * 0.25 + (qz + andaZ) * 0.75);
                }
                e.fallDistance = 0;
                if (e instanceof LivingEntity vivo && tickCount % 20 == 0 && (mini() || random.nextInt(3) == 0))
                    vivo.hurt(damageSources().source(DANO, this), mini() ? 4 : 1 + f * 0.6f);
                if (e instanceof ServerPlayer p && sobre > 12)
                    LogrosPlaneta.dar(p, "volar");
                if (e instanceof SondaEntity s)
                    s.dentro(this);
            } else
                v = v.add((nx * 0.8 - nz * 0.6) * tira, e.onGround() ? 0 : tira * 0.3, (nz * 0.8 + nx * 0.6) * tira);
            e.setDeltaMovement(v);
            if (e instanceof ServerPlayer)
                e.hurtMarked = true;
            else
                e.hasImpulse = true;
        }
        if (!mini() && tickCount % 40 == 0)
            for (ServerPlayer p : l.players())
                if (p.distanceToSqr(this) < 70 * 70) {
                    LogrosPlaneta.dar(p, "tornado");
                    if (f == 5)
                        LogrosPlaneta.dar(p, "ef5");
                }
    }

    /** Va pelando lo que pisa, siempre por arriba: primero el tejado y luego lo demás. */
    private void arrancar(ServerLevel l) {
        int f = fuerza(), veces = 10 + f * 13;
        double r = radio() * 1.9 + 2;
        int volando = tickCount % 10 == 0 || cayendo < 0 ? cayendo = l.getEntitiesOfClass(FallingBlockEntity.class, getBoundingBox().inflate(40, 60, 40)).size() : cayendo;
        for (int i = 0; i < veces; i++) {
            double a = random.nextDouble() * Math.PI * 2, d = r * Math.pow(random.nextDouble(), 0.7);
            int x = Mth.floor(getX() + Math.cos(a) * d), z = Mth.floor(getZ() + Math.sin(a) * d);
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, 0, z);
            if (!l.isLoaded(p))
                continue;
            int alto = l.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
            p.setY(alto - (random.nextInt(4) == 0 ? random.nextInt(3) : 0));
            if (p.getY() > getY() + 12 + f * 8 || p.getY() < getY() - 8)
                continue;
            BlockState st = l.getBlockState(p);
            if (st.is(Blocks.GRASS_BLOCK) || st.is(Blocks.PODZOL) || st.is(Blocks.MYCELIUM)) {
                // el rastro: la hierba levantada
                if (f > 1 && random.nextInt(4) == 0 && Proteccion.tocable(l, p, st))
                    l.setBlock(p, (random.nextInt(3) == 0 ? Blocks.COARSE_DIRT : Blocks.DIRT).defaultBlockState(), Block.UPDATE_CLIENTS);
                continue;
            }
            if (!Proteccion.vuela(l, p, st, f, random))
                continue;
            BlockPos q = p.immutable();
            boolean entero = st.isCollisionShapeFullBlock(l, q);
            if (entero && volando < 45 && random.nextInt(5) == 0) {
                lanzar(l, q, st, f);
                volando = ++cayendo;
            } else {
                l.setBlock(q, st.getFluidState().createLegacyBlock(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                if (entero ? random.nextInt(3) != 0 : random.nextInt(4) == 0)
                    PacketDistributor.sendToPlayersTrackingEntity(this, new Red.Escombro(getId(), st, q));
                if (!entero && random.nextInt(3) == 0)
                    l.levelEvent(2001, q, Block.getId(st));
            }
        }
    }

    private int cayendo = -1;

    /** Un bloque que sale volando de verdad: da vueltas, golpea y se queda donde cae. */
    private void lanzar(ServerLevel l, BlockPos p, BlockState st, int f) {
        FallingBlockEntity b = FallingBlockEntity.fall(l, p, st);
        double dx = getX() - b.getX(), dz = getZ() - b.getZ(), d = Math.max(1, Math.sqrt(dx * dx + dz * dz));
        b.setDeltaMovement(-dz / d * 0.5, 0.5 + 0.1 * f, dx / d * 0.5);
        b.setHurtsEntities(0.6f, 6 + f * 2);
        b.dropItem = random.nextInt(3) == 0;
        b.hasImpulse = true;
    }

    // ------------------------------------------------------------------ lo que se ve

    /** El servidor cuenta que se ha llevado ese bloque: se pone a dar vueltas aquí. */
    public void escombro(BlockState st, BlockPos desde) {
        if (restos.size() > 90)
            restos.remove(0);
        double dx = desde.getX() + 0.5 - getX(), dz = desde.getZ() + 0.5 - getZ();
        restos.add(new Resto(st, (float) Math.atan2(dz, dx), (float) Mth.clamp((desde.getY() - getY()) / alto(), 0, 0.6), (float) Mth.clamp(Math.sqrt(dx * dx + dz * dz) / radio(), 1, 4),
                0.13f + random.nextFloat() * 0.09f, 4 + random.nextFloat() * 14));
    }

    private void cliente() {
        for (Resto r : restos) {
            r.edad++;
            r.angulo += r.vel;
            r.alto = Math.min(1, r.alto + 0.0016f + 0.0022f * r.vel * 6);
            r.abre += (1.12f + 0.35f * Mth.sin(r.edad * 0.05f + r.giro) - r.abre) * 0.03f;
        }
        restos.removeIf(r -> r.edad > 420 || r.alto >= 0.98f);
        com.voltaje.planeta.client.DesastresCliente.sonar(this);
        if (cuajo < 0.4f)
            return;
        // lo que levanta del suelo
        float r = radio();
        int n = mini() ? 3 : 7 + fuerza() * 3;
        for (int i = 0; i < n; i++) {
            double a = random.nextDouble() * Math.PI * 2, d = r * (0.7 + random.nextDouble() * 1.5), x = getX() + Math.cos(a) * d, z = getZ() + Math.sin(a) * d;
            BlockPos p = BlockPos.containing(x, getY() - 0.6, z);
            BlockState st = level().getBlockState(p);
            double v = 0.25 + r * 0.05;
            if (i % 3 == 0 && !st.isAir() && st.getFluidState().isEmpty())
                level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), true, x, getY() + 0.3 + random.nextDouble() * 2, z, -Math.sin(a) * v * 6, 1.4, Math.cos(a) * v * 6);
            else
                level().addParticle(mini() ? ParticleTypes.POOF : ParticleTypes.CAMPFIRE_COSY_SMOKE, true, x, getY() + 0.2 + random.nextDouble() * r * 0.5, z, -Math.sin(a) * v, 0.03 + random.nextDouble() * 0.06, Math.cos(a) * v);
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int pasos) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerp = 4;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return new AABB(getX() - 40, getY() - 4, getZ() - 40, getX() + 40, getY() + alto() + 20, getZ() + 40);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 420 * 420;
    }

    /** Los grandes los lleva el reloj de los desastres, que los vuelve a poner. */
    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        if (t.contains("Fuerza"))
            preparar(t.getInt("Fuerza"), t.getBoolean("Mini"));
    }

    /** Suelta uno pequeño ahí. */
    public static TornadoEntity soltar(ServerLevel l, Vec3 donde, double rumbo, @Nullable Entity amo) {
        TornadoEntity t = PlanetaRegistro.TORNADO.get().create(l);
        t.preparar(2, true);
        t.de(amo);
        t.rumbo = rumbo;
        t.moveTo(donde.x, donde.y, donde.z);
        l.addFreshEntity(t);
        return t;
    }
}
