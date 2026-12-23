package com.voltaje.viaje;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.Voltaje;
import com.voltaje.vehiculo.VehiculoRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;
import net.neoforged.neoforge.event.entity.EntityMountEvent;

/**
 * Lo que lleva al jugador por los tubos: no se ve, y sigue el camino que le dieron al salir. Cada juego lo calcula por su cuenta
 * con las mismas cuentas, así que va suave. Mientras dura, el jugador va volando tumbado y encogido, para caber.
 */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class ViajeroEntity extends Entity implements IEntityWithComplexSpawn {

    private static final double MAXIMA = 1.5, ACELERA = 0.045;
    private static final ResourceLocation ENCOGE = ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "en_el_tubo");

    private List<BlockPos> camino = List.of();
    /** Los bloques que lleva recorridos, lo rápido que va y lo que mide el camino. */
    private double avance = 0, rapidez = 0.15, total = 0;
    private boolean suelta = false;

    public ViajeroEntity(EntityType<? extends ViajeroEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    public ViajeroEntity(Level level, List<BlockPos> camino) {
        this(VehiculoRegistro.VIAJERO.get(), level);
        poner(camino);
    }

    private void poner(List<BlockPos> c) {
        camino = c;
        total = 0;
        for (int i = 1; i < c.size(); i++)
            total += Math.sqrt(c.get(i).distSqr(c.get(i - 1)));
        setPos(en(avance));
        setOldPosAndRot();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    /** El sitio a esa distancia de la salida. */
    private Vec3 en(double d) {
        for (int i = 1; i < camino.size(); i++) {
            Vec3 a = camino.get(i - 1).getCenter(), b = camino.get(i).getCenter();
            double l = a.distanceTo(b);
            if (d <= l || i == camino.size() - 1)
                return l < 1e-6 ? b : a.lerp(b, Math.min(1, d / l));
            d -= l;
        }
        return camino.isEmpty() ? position() : camino.get(0).getCenter();
    }

    /** Hacia dónde va en ese momento. */
    public Vec3 rumbo() {
        Vec3 d = en(Math.min(total, avance + 0.6)).subtract(en(Math.max(0, avance - 0.6)));
        return d.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : d.normalize();
    }

    /** De 0 a 1. */
    public float prisa() {
        return (float) (rapidez / MAXIMA);
    }

    @Override
    public void tick() {
        super.tick();
        // frena para llegar casi parado
        double resta = total - avance;
        rapidez = Math.min(Math.min(rapidez + ACELERA, MAXIMA), Math.sqrt(2 * ACELERA * 1.6 * Math.max(0, resta)) + 0.12);
        avance = Math.min(total, avance + rapidez);
        setPos(en(avance));
        if (level().isClientSide)
            return;
        if (getPassengers().isEmpty()) {
            discard();
            return;
        }
        if (avance >= total - 0.01) {
            llegar((ServerLevel) level());
            return;
        }
        // si el tubo está roto, sale disparado por ahí
        BlockState st = level().getBlockState(BlockPos.containing(en(Math.min(total, avance + 1))));
        if (!(st.getBlock() instanceof TuboViajeBlock) && !(st.getBlock() instanceof EstacionTuboBlock))
            soltar(en(Math.min(total, avance + 1)), rumbo().scale(rapidez));
    }

    private void llegar(ServerLevel server) {
        BlockPos fin = camino.get(camino.size() - 1);
        BlockPos fuera = server.getBlockEntity(fin) instanceof EstacionTuboBlockEntity e ? e.salida() : null;
        Direction d = server.getBlockState(fin).getBlock() instanceof EstacionTuboBlock ? server.getBlockState(fin).getValue(EstacionTuboBlock.FACING) : Direction.UP;
        if (server.getBlockEntity(fin) instanceof EstacionTuboBlockEntity e)
            e.soplar(false);
        soltar(fuera != null ? fuera.getBottomCenter() : fin.above().getBottomCenter(), Vec3.atLowerCornerOf(d.getNormal()).scale(0.35));
    }

    private void soltar(Vec3 donde, Vec3 empuje) {
        suelta = true;
        for (Entity p : List.copyOf(getPassengers())) {
            p.stopRiding();
            if (p instanceof ServerPlayer sp && empuje.y == 0 && empuje.horizontalDistanceSqr() > 0)
                sp.connection.teleport(donde.x, donde.y, donde.z, (float) Math.toDegrees(Math.atan2(-empuje.x, empuje.z)), sp.getXRot());
            else
                p.teleportTo(donde.x, donde.y, donde.z);
            p.setDeltaMovement(empuje);
            p.hurtMarked = true;
            p.resetFallDistance();
        }
        discard();
    }

    // ------------------------------------------------------------------ el que va dentro

    @Override
    protected void addPassenger(Entity p) {
        super.addPassenger(p);
        if (p instanceof Player j)
            j.setForcedPose(Pose.SWIMMING);
        if (!level().isClientSide && p instanceof LivingEntity v && v.getAttribute(Attributes.SCALE) != null)
            v.getAttribute(Attributes.SCALE).addOrUpdateTransientModifier(new AttributeModifier(ENCOGE, -0.45, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    @Override
    protected void removePassenger(Entity p) {
        super.removePassenger(p);
        if (p instanceof Player j)
            j.setForcedPose(null);
        if (!level().isClientSide && p instanceof LivingEntity v && v.getAttribute(Attributes.SCALE) != null)
            v.getAttribute(Attributes.SCALE).removeModifier(ENCOGE);
    }

    @Override
    protected boolean canAddPassenger(Entity p) {
        return getPassengers().isEmpty();
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    protected void positionRider(Entity p, MoveFunction mover) {
        mover.accept(p, getX(), getY() - p.getBbHeight() * 0.6, getZ());
        if (p instanceof LivingEntity v) {
            Vec3 r = rumbo();
            if (r.horizontalDistanceSqr() > 0.01)
                v.setYBodyRot((float) Math.toDegrees(Math.atan2(-r.x, r.z)));
        }
        p.resetFallDistance();
    }

    /** En mitad del tubo no se puede bajar. */
    @SubscribeEvent
    public static void alBajar(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof ViajeroEntity v && !v.suelta && !v.isRemoved() && !v.level().isClientSide
                && event.getEntityMounting().isAlive() && !(event.getEntityMounting() instanceof ServerPlayer sp && sp.hasDisconnected()))
            event.setCanceled(true);
    }

    @Override
    public boolean dismountsUnderwater() {
        return false;
    }

    /** Cada juego lo mueve solo: lo que diga el servidor no lo cambia. */
    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int pasos) {
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buf) {
        buf.writeCollection(camino, (b, p) -> b.writeBlockPos(p));
        buf.writeDouble(avance);
        buf.writeDouble(rapidez);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buf) {
        List<BlockPos> c = buf.readCollection(ArrayList::new, b -> b.readBlockPos());
        avance = buf.readDouble();
        rapidez = buf.readDouble();
        poner(c);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putLongArray("Camino", camino.stream().mapToLong(BlockPos::asLong).toArray());
        tag.putDouble("Avance", avance);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        List<BlockPos> c = new ArrayList<>();
        for (long l : tag.getLongArray("Camino"))
            c.add(BlockPos.of(l));
        avance = tag.getDouble("Avance");
        if (!c.isEmpty())
            poner(c);
        else
            discard();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return false;
    }

    /** Lo que gira la cámara al tomar una curva, para el juego del que viaja. */
    public float giro(float antes) {
        Vec3 r = rumbo();
        return r.horizontalDistanceSqr() < 0.05 ? antes : Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-r.x, r.z)));
    }
}
