package com.voltaje.feria.choque;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.LogrosFeria;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Un coche de choque. Solo anda sobre la pista, y solo mientras dura la ronda. Lo mueve siempre el servidor, para que todos los golpes cuadren:
 * W y S para ir hacia delante y hacia atrás, A y D para girar. Embestir de frente a otro da puntos.
 */
public class AutoChoqueEntity extends Entity {

    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(AutoChoqueEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PUNTOS = SynchedEntityData.defineId(AutoChoqueEntity.class, EntityDataSerializers.INT);
    /** Los ticks de ronda que quedan, o 0 si está parado. */
    private static final EntityDataAccessor<Integer> QUEDA = SynchedEntityData.defineId(AutoChoqueEntity.class, EntityDataSerializers.INT);
    /** Cambia con cada golpe: la fuerza del golpe (de 0 a 100) y un contador. */
    private static final EntityDataAccessor<Integer> GOLPE = SynchedEntityData.defineId(AutoChoqueEntity.class, EntityDataSerializers.INT);

    public static final double RADIO = 0.85;
    private double vx, vz;
    private float gira;
    private int desdeGolpe = 100, sinPista = 0, paciencia = 0, marchaAtras = 0, golpes = 0;
    @Nullable
    private Entity presa;
    // para que se mueva suave en el juego de cada uno
    private int pasos;
    private double lx, ly, lz;
    private float lyaw;
    public float sacudida, sacudidaAntes, ruedas, ruedasAntes;
    private int golpeVisto = 0;

    public AutoChoqueEntity(EntityType<? extends AutoChoqueEntity> t, Level l) {
        super(t, l);
        blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(COLOR, 14);
        b.define(PUNTOS, 0);
        b.define(QUEDA, 0);
        b.define(GOLPE, 0);
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public void pintar(int c) {
        entityData.set(COLOR, Mth.clamp(c, 0, 15));
    }

    public int puntos() {
        return entityData.get(PUNTOS);
    }

    public int queda() {
        return entityData.get(QUEDA);
    }

    /** Para las escenas de ayuda: en marcha, y si acaba de llevarse un golpe. */
    public void demo(boolean golpe) {
        entityData.set(QUEDA, 1000);
        if (golpe)
            entityData.set(GOLPE, (golpeVisto >> 8) + 1 << 8 | 60);
    }

    /** Lo dice la cabina de la pista, cada tick de la ronda. */
    void ronda(int queda, boolean empieza) {
        entityData.set(QUEDA, queda);
        sinPista = 0;
        if (empieza)
            entityData.set(PUNTOS, 0);
    }

    /** Alguien que conduce solo: un visitante. */
    @Nullable
    public Entity conductor() {
        return getFirstPassenger();
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) {
            enCliente();
            return;
        }
        if (++sinPista > 5 && queda() > 0)
            entityData.set(QUEDA, 0);
        desdeGolpe++;
        float gas = 0, volante = 0;
        Entity c = conductor();
        if (queda() > 0 && c != null) {
            if (c instanceof Player p) {
                gas = p.zza;
                volante = p.xxa;
            } else {
                float[] m = pensar(c);
                gas = m[0];
                volante = m[1];
            }
        }
        gira += Mth.clamp(volante, -1, 1) * -1.5f;
        gira *= 0.78f;
        setYRot(Mth.wrapDegrees(getYRot() + gira));
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        double empuje = gas > 0 ? 0.032 : gas < 0 ? -0.022 : 0;
        vx += f.x * empuje;
        vz += f.z * empuje;
        // de lado resbala menos que de frente
        double de = vx * f.x + vz * f.z, lado = -vx * f.z + vz * f.x;
        de *= 0.925;
        lado *= 0.86;
        vx = f.x * de - f.z * lado;
        vz = f.z * de + f.x * lado;
        contraOtros();
        mover();
        if (c != null)
            golpear();
    }

    private void mover() {
        boolean suelo = enPista(getX(), getZ());
        double nx = getX() + vx, nz = getZ() + vz;
        if (suelo) {
            // la pista se acaba: rebota contra el borde
            if (!enPista(nx + Math.signum(vx) * RADIO, getZ()))
                rebotar(true);
            if (!enPista(getX(), nz + Math.signum(vz) * RADIO))
                rebotar(false);
        } else {
            vx *= 0.7;
            vz *= 0.7;
        }
        Vec3 quiere = new Vec3(vx, onGround() ? -0.05 : getDeltaMovement().y - 0.06, vz);
        setDeltaMovement(quiere);
        double x = getX(), z = getZ();
        move(MoverType.SELF, quiere);
        if (horizontalCollision) {
            if (Math.abs(getX() - x - vx) > 0.01)
                rebotar(true);
            if (Math.abs(getZ() - z - vz) > 0.01)
                rebotar(false);
        }
    }

    private boolean enPista(double x, double z) {
        for (double y : new double[] { -0.2, -0.7 })
            if (level().getBlockState(BlockPos.containing(x, getY() + y, z)).is(FeriaBlocks.PISTA.get()))
                return true;
        return false;
    }

    private void rebotar(boolean enX) {
        double v = Math.abs(enX ? vx : vz);
        if (enX)
            vx = -vx * 0.55;
        else
            vz = -vz * 0.55;
        if (v > 0.12)
            alGolpe(v, position().add(enX ? Math.signum(-vx) * 0.8 : 0, 0.4, enX ? 0 : Math.signum(-vz) * 0.8), false);
    }

    private void contraOtros() {
        List<AutoChoqueEntity> cerca = level().getEntitiesOfClass(AutoChoqueEntity.class, getBoundingBox().inflate(0.6), o -> o != this && !o.isRemoved());
        for (AutoChoqueEntity o : cerca) {
            double dx = o.getX() - getX(), dz = o.getZ() - getZ(), d = Math.sqrt(dx * dx + dz * dz);
            if (d > RADIO * 2 || d < 1e-4)
                continue;
            dx /= d;
            dz /= d;
            double mia = vx * dx + vz * dz, suya = o.vx * dx + o.vz * dz, choque = mia - suya;
            // que no se queden uno dentro de otro
            double sobra = (RADIO * 2 - d) * 0.5;
            vx -= dx * sobra * 0.25;
            vz -= dz * sobra * 0.25;
            o.vx += dx * sobra * 0.25;
            o.vz += dz * sobra * 0.25;
            if (choque <= 0.02)
                continue;
            double cambio = choque * 0.92;
            vx -= dx * cambio;
            vz -= dz * cambio;
            o.vx += dx * cambio * 1.15;
            o.vz += dz * cambio * 1.15;
            if (choque < 0.1)
                continue;
            Vec3 f = Vec3.directionFromRotation(0, getYRot()), g = Vec3.directionFromRotation(0, o.getYRot());
            boolean yo = f.x * dx + f.z * dz > 0.55 && mia > 0.08, el = -(g.x * dx + g.z * dz) > 0.55 && suya < -0.08;
            if (desdeGolpe > 8 || o.desdeGolpe > 8) {
                int vale = choque > 0.4 ? 3 : choque > 0.24 ? 2 : 1;
                if (yo && !el)
                    puntuar(vale);
                if (el && !yo)
                    o.puntuar(vale);
            }
            Vec3 p = position().add(dx * RADIO, 0.4, dz * RADIO);
            alGolpe(choque, p, true);
            o.alGolpe(choque, p, false);
            o.gira += (random.nextFloat() - 0.5f) * (float) choque * 22;
        }
    }

    private void puntuar(int n) {
        if (queda() <= 0 || conductor() == null)
            return;
        entityData.set(PUNTOS, puntos() + n);
        if (conductor() instanceof ServerPlayer p && puntos() >= 20)
            LogrosFeria.dar(p, "choque");
    }

    private void alGolpe(double v, Vec3 donde, boolean suena) {
        if (desdeGolpe < 5)
            return;
        desdeGolpe = 0;
        golpes = golpes + 1 & 255;
        entityData.set(GOLPE, golpes << 8 | Mth.clamp((int) (v * 160), 1, 100));
        if (level() instanceof ServerLevel l) {
            l.playSound(null, donde.x, donde.y, donde.z, FeriaRegistro.SON_CHOQUE.get(), SoundSource.NEUTRAL, 0.5f + (float) v * 1.6f, 0.85f + random.nextFloat() * 0.3f);
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK, donde.x, donde.y, donde.z, 4 + (int) (v * 24), 0.1, 0.15, 0.1, 0.25);
        }
    }

    /** Tira a quien se ponga delante sin coche. */
    private void golpear() {
        if (vx * vx + vz * vz < 0.05)
            return;
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.15), e -> !e.isPassenger() && e.isAlive())) {
            e.push(vx * 1.3, 0.22, vz * 1.3);
            e.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ los que conducen solos

    /** A por el que tenga más cerca; si se atasca, marcha atrás. */
    private float[] pensar(Entity yo) {
        if (marchaAtras > 0) {
            marchaAtras--;
            return new float[] { -1, marchaAtras / 12 % 2 == 0 ? 0.8f : -0.8f };
        }
        if (presa == null || presa.isRemoved() || --paciencia <= 0 || presa instanceof AutoChoqueEntity a && a.conductor() == null) {
            paciencia = 60 + random.nextInt(80);
            List<AutoChoqueEntity> hay = level().getEntitiesOfClass(AutoChoqueEntity.class, getBoundingBox().inflate(24, 3, 24), o -> o != this && o.conductor() != null);
            presa = hay.isEmpty() ? null : hay.get(random.nextInt(hay.size()));
        }
        if (vx * vx + vz * vz < 0.0012 && tickCount % 20 == 0 && random.nextInt(2) == 0)
            marchaAtras = 14 + random.nextInt(16);
        if (presa == null)
            return new float[] { 0.8f, Mth.sin(tickCount * 0.05f) };
        double dx = presa.getX() - getX(), dz = presa.getZ() - getZ();
        float hacia = (float) Math.toDegrees(Math.atan2(-dx, dz)), falta = Mth.wrapDegrees(hacia - getYRot());
        return new float[] { Math.abs(falta) > 110 ? 0.3f : 1, Mth.clamp(-falta / 30, -1, 1) };
    }

    // ------------------------------------------------------------------ en el juego de cada uno

    private void enCliente() {
        if (pasos > 0) {
            lerpPositionAndRotationStep(pasos, lx, ly, lz, lyaw, 0);
            pasos--;
        }
        sacudidaAntes = sacudida;
        sacudida *= 0.82f;
        ruedasAntes = ruedas;
        ruedas += (float) Math.sqrt(Mth.square(getX() - xo) + Mth.square(getZ() - zo)) * 2;
        int g = entityData.get(GOLPE);
        if (g != golpeVisto) {
            golpeVisto = g;
            sacudida = Math.min(1, (g & 255) / 60f);
            com.voltaje.feria.client.ChoqueCliente.golpe(this, sacudida);
        }
        if (queda() > 0 && random.nextInt(14) == 0) {
            Vec3 a = Vec3.directionFromRotation(0, getYRot());
            level().addParticle(ParticleTypes.ELECTRIC_SPARK, getX() - a.x * 0.8, getY() + 2.6, getZ() - a.z * 0.8, 0, -0.1, 0);
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int pasos) {
        lx = x;
        ly = y;
        lz = z;
        lyaw = yaw;
        this.pasos = 3;
    }

    // ------------------------------------------------------------------ quien va dentro

    @Override
    protected void positionRider(Entity e, MoveFunction mueve) {
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        mueve.accept(e, getX() - f.x * 0.22, getY() - 0.18, getZ() - f.z * 0.22);
        if (e instanceof LivingEntity l && !(e instanceof Player)) {
            l.setYRot(getYRot());
            l.yBodyRot = l.yHeadRot = getYRot();
        } else if (level().isClientSide) {
            e.setYRot(e.getYRot() + Mth.wrapDegrees(getYRot() - yRotO));
            // el cuerpo mira hacia donde va el coche, y la cabeza hacia donde se quiera
            e.setYBodyRot(getYRot());
        }
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().isEmpty();
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (s.getItem() instanceof DyeItem d) {
            if (!level().isClientSide && color() != d.getDyeColor().getId()) {
                pintar(d.getDyeColor().getId());
                s.consume(1, p);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (p.isSecondaryUseActive() || p.isPassenger() || isVehicle())
            return InteractionResult.PASS;
        if (level().isClientSide)
            return InteractionResult.SUCCESS;
        return p.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity l) {
        Vec3 f = Vec3.directionFromRotation(0, getYRot() + 90);
        for (int s = -1; s <= 1; s += 2) {
            Vec3 p = position().add(f.x * 1.3 * s, 0, f.z * 1.3 * s);
            if (level().noCollision(l, l.getDimensions(l.getPose()).makeBoundingBox(p)))
                return p;
        }
        return position().add(0, 0.8, 0);
    }

    /** Un golpe con la mano lo recoge, si no va nadie dentro. */
    @Override
    public boolean hurt(DamageSource d, float n) {
        if (level().isClientSide || isRemoved() || isVehicle() || !(d.getEntity() instanceof Player p))
            return false;
        if (!p.hasInfiniteMaterials()) {
            ItemStack s = FeriaItems.AUTO.asStack();
            s.set(FeriaRegistro.COLOR.get(), color());
            spawnAtLocation(s);
        }
        discard();
        return true;
    }

    @Override
    public ItemStack getPickResult() {
        ItemStack s = FeriaItems.AUTO.asStack();
        s.set(FeriaRegistro.COLOR.get(), color());
        return s;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeCollidedWith() {
        return queda() <= 0 && !isRemoved();
    }

    @Override
    public boolean canCollideWith(Entity e) {
        return !(e instanceof AutoChoqueEntity) && super.canCollideWith(e);
    }

    @Override
    public Direction getMotionDirection() {
        return getDirection();
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
        pintar(t.getInt("Color"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
        t.putInt("Color", color());
    }
}
