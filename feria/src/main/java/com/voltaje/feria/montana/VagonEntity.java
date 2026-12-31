package com.voltaje.feria.montana;

import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Un vagón de la montaña rusa, con dos asientos. No se mueve solo: se pone donde le toca según va el tren de su estación. */
public class VagonEntity extends Entity {

    private static final EntityDataAccessor<BlockPos> ESTACION = SynchedEntityData.defineId(VagonEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> NUMERO = SynchedEntityData.defineId(VagonEntity.class, EntityDataSerializers.INT);
    /** Lo que queda el asiento por encima de los raíles, y los ojos de quien va sentado por encima del asiento. */
    public static final double ASIENTO = 0.42, OJOS = 1.02;

    /** Cómo está puesto en el mundo: ahora y en el tick de antes. */
    public final Quaternionf pose = new Quaternionf(), poseAntes = new Quaternionf();
    /** Hacia dónde va, sin volverse loco en los loopings: boca abajo se queda como estaba. */
    public float rumbo, rumboAntes;
    private boolean colocado = false;
    private int huerfano = 0;

    public VagonEntity(EntityType<? extends VagonEntity> t, Level l) {
        super(t, l);
        noPhysics = true;
        setNoGravity(true);
    }

    void poner(BlockPos estacion, int numero) {
        entityData.set(ESTACION, estacion);
        entityData.set(NUMERO, numero);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ESTACION, BlockPos.ZERO);
        b.define(NUMERO, 0);
    }

    public int numero() {
        return entityData.get(NUMERO);
    }

    @Nullable
    public EstacionBlockEntity estacion() {
        BlockPos p = entityData.get(ESTACION);
        return level().isLoaded(p) && level().getBlockEntity(p) instanceof EstacionBlockEntity e ? e : null;
    }

    @Override
    public void tick() {
        EstacionBlockEntity e = estacion();
        rumboAntes = rumbo;
        if (e == null || e.isRemoved()) {
            if (!level().isClientSide && ++huerfano > 40)
                discard();
            return;
        }
        huerfano = 0;
        Via.Punto p = e.enMundo(e.tren.vagon(numero()));
        poseAntes.set(pose);
        mirar(p, pose);
        if (p.u().y > 0.15f && Math.abs(p.f().y) < 0.9f)
            rumbo += Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-p.f().x, p.f().z)) - rumbo);
        if (!colocado) {
            colocado = true;
            poseAntes.set(pose);
            rumboAntes = rumbo;
        }
        setPos(p.p());
        setYRot(Mth.wrapDegrees(rumbo));
        // al que juega desde dentro se le gira la vista con el tren (antes de que le toque a él, para que no vaya a tirones)
        if (level().isClientSide)
            for (Entity x : getPassengers())
                if (x instanceof Player j && j.isLocalPlayer())
                    j.setYRot(j.getYRot() + rumbo - rumboAntes);
    }

    /** El giro que lleva el modelo (que mira hacia +z) a como está ese punto de la vía. */
    public static void mirar(Via.Punto p, Quaternionf q) {
        Vector3f f = p.f(), u = p.u(), x = new Vector3f(u).cross(f);
        q.setFromNormalized(new Matrix3f(x, u, f));
    }

    public Quaternionf pose(float pt) {
        return new Quaternionf(poseAntes).slerp(pose, pt);
    }

    // ------------------------------------------------------------------ los asientos

    /** El sitio del asiento (0 el de la izquierda, 1 el de la derecha), hasta los ojos de quien va en él. */
    private Vec3 ojos(int i) {
        Vector3f v = pose.transform(new Vector3f(i == 0 ? 0.36f : -0.36f, (float) (ASIENTO + OJOS), -0.12f));
        return position().add(v.x, v.y, v.z);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mueve) {
        int i = getPassengers().indexOf(e);
        if (i < 0)
            return;
        // se coloca por los ojos: así quien va boca abajo ve de verdad desde donde está su cabeza
        Vec3 o = ojos(i);
        mueve.accept(e, o.x, o.y - e.getEyeHeight(), o.z);
        if (e instanceof LivingEntity l && !(e instanceof Player)) {
            l.setYRot(getYRot());
            l.yBodyRot = l.yHeadRot = getYRot();
        }
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < 2;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return null;
    }

    @Override
    public boolean shouldRiderSit() {
        return true;
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        if (p.isSecondaryUseActive() || p.isPassenger())
            return InteractionResult.PASS;
        if (level().isClientSide)
            return InteractionResult.SUCCESS;
        EstacionBlockEntity e = estacion();
        if (e == null)
            return InteractionResult.PASS;
        String no = !e.abierta() ? "Espera a que vuelva el tren" : !e.cerrada() ? "La montaña está en obras: falta cerrar el circuito" : !e.ficha().completa() ? "El tren no daría la vuelta entera: cambia la vía"
                : !e.lista() ? "La estación no tiene energía" : getPassengers().size() >= 2 ? "Este vagón está lleno" : null;
        if (no != null) {
            p.displayClientMessage(Component.literal(no).withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }
        return p.startRiding(this) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    /** Con el tren en marcha, la barra de seguridad no deja bajarse. */
    public boolean barra() {
        EstacionBlockEntity e = estacion();
        return e != null && e.tren.estado != Tren.EMBARCA;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity l) {
        EstacionBlockEntity e = estacion();
        if (e != null && e.tren.estado == Tren.EMBARCA) {
            Direction d = e.frente();
            return new Vec3(getX() + d.getStepX() * 1.7, e.getBlockPos().getY(), getZ() + d.getStepZ() * 1.7);
        }
        return new Vec3(getX(), Math.min(getY(), level().getHeight(Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ())), getZ());
    }

    // ------------------------------------------------------------------ lo demás

    /** Su sitio lo calcula cada uno con la vía: lo que llega del servidor solo vale si no se ve la estación. */
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int pasos) {
        if (estacion() == null)
            super.lerpTo(x, y, z, yaw, pitch, pasos);
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurt(DamageSource d, float n) {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 160 * 160;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(2.5);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag t) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag t) {
    }
}
