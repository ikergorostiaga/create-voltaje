package com.voltaje.espacio.venus;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * La góndola que cuelga de un cabrestante: una cabina de cristal con cuatro plazas que baja por su cable hasta el suelo, atravesando las
 * nubes de ácido. Dentro se está fresco y hay aire. La mueve el servidor; no se guarda en el mundo: la vuelve a hacer su cabrestante.
 */
public class GondolaEntity extends Entity {

    public static final int PARADA = 0, BAJA = 1, SUBE = 2;
    /** Lo más deprisa que va, en bloques por tick. */
    public static final double RAPIDEZ = 0.62;
    private static final Vec3[] SITIOS = { new Vec3(0.55, 0.32, 0.5), new Vec3(-0.55, 0.32, 0.5), new Vec3(0.55, 0.32, -0.6), new Vec3(-0.55, 0.32, -0.6) };

    private static final EntityDataAccessor<Integer> VIAJE = SynchedEntityData.defineId(GondolaEntity.class, EntityDataSerializers.INT);
    /** La altura de la polea y la del suelo de abajo. */
    private static final EntityDataAccessor<Float> POLEA = SynchedEntityData.defineId(GondolaEntity.class, EntityDataSerializers.FLOAT), FONDO = SynchedEntityData.defineId(GondolaEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<BlockPos> CASA = SynchedEntityData.defineId(GondolaEntity.class, EntityDataSerializers.BLOCK_POS);

    private double vy = 0;
    private int lerp = 0, sinCasa = 0;
    private double lerpX, lerpY, lerpZ;
    /** Lo que se mece, que solo se ve. */
    public float meceo, meceoAntes;

    public GondolaEntity(EntityType<? extends GondolaEntity> type, Level level) {
        super(type, level);
        noPhysics = true;
        setNoGravity(true);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(VIAJE, PARADA);
        b.define(POLEA, 0f);
        b.define(FONDO, 0f);
        b.define(CASA, BlockPos.ZERO);
    }

    public int viaje() {
        return entityData.get(VIAJE);
    }

    public float polea() {
        return entityData.get(POLEA);
    }

    public float fondo() {
        return entityData.get(FONDO);
    }

    public BlockPos casa() {
        return entityData.get(CASA);
    }

    public double velocidad() {
        return vy;
    }

    public void preparar(BlockPos casa, double polea) {
        entityData.set(CASA, casa.immutable());
        entityData.set(POLEA, (float) polea);
    }

    public void fondo(double y) {
        entityData.set(FONDO, (float) y);
    }

    /** Se pone en marcha (o se para). Lo decide el cabrestante, que es el que tiene la energía. */
    void mandar(int que) {
        if (que == viaje())
            return;
        entityData.set(VIAJE, que);
        if (que != PARADA)
            level().playSound(null, getX(), getY() + 1, getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.7f, 1.3f);
    }

    @Nullable
    public CabrestanteBlockEntity cabrestante() {
        return level().isLoaded(casa()) && level().getBlockEntity(casa()) instanceof CabrestanteBlockEntity c ? c : null;
    }

    // ------------------------------------------------------------------ moverse

    @Override
    public void tick() {
        super.tick();
        meceoAntes = meceo;
        if (level().isClientSide) {
            if (lerp > 0) {
                double f = 1.0 / lerp--;
                setPos(Mth.lerp(f, getX(), lerpX), Mth.lerp(f, getY(), lerpY), Mth.lerp(f, getZ(), lerpZ));
            }
            vy = getY() - yo;
            float largo = Math.max(0, polea() - (float) getY() - 3);
            meceo += (Mth.sin(tickCount * 0.045f) * Math.min(3.2f, largo * 0.03f) - meceo) * 0.08f;
            com.voltaje.espacio.client.VenusCliente.gondola(this);
            return;
        }
        ServerLevel server = (ServerLevel) level();
        CabrestanteBlockEntity c = cabrestante();
        if (c == null || !c.esMia(this)) {
            // sin cabrestante no hay cable: a los pocos ticks se queda en nada
            if (++sinCasa > 40)
                discard();
            return;
        }
        sinCasa = 0;
        double arriba = c.arriba(), abajo = Math.min(arriba, fondo()), quiere = switch (viaje()) {
            case BAJA -> -Math.min(RAPIDEZ, 0.03 + Math.sqrt(2 * 0.008 * Math.max(0, getY() - abajo)));
            case SUBE -> Math.min(RAPIDEZ, 0.03 + Math.sqrt(2 * 0.008 * Math.max(0, arriba - getY())));
            default -> 0;
        };
        vy += Mth.clamp(quiere - vy, -0.02, 0.02);
        if (viaje() == PARADA && Math.abs(vy) < 0.02)
            vy = 0;
        double y = Mth.clamp(getY() + vy, abajo, arriba);
        if (viaje() == BAJA && y - abajo < 0.02 || viaje() == SUBE && arriba - y < 0.02) {
            y = viaje() == BAJA ? abajo : arriba;
            llegar(server, viaje() == BAJA);
        }
        setPos(getX(), y, getZ());
        if (vy != 0 && tickCount % 30 == 0)
            server.playSound(null, getX(), getY() + 1.5, getZ(), EspacioRegistro.SON_GONDOLA.get(), SoundSource.NEUTRAL, 0.7f, 0.85f + (float) Math.abs(vy) * 0.4f);
    }

    private void llegar(ServerLevel server, boolean abajo) {
        vy = 0;
        entityData.set(VIAJE, PARADA);
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_DOOR_OPEN, SoundSource.NEUTRAL, 0.8f, 1.1f);
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.NEUTRAL, 0.8f, abajo ? 0.8f : 1.2f);
        for (Entity e : getPassengers())
            if (e instanceof ServerPlayer p) {
                p.displayClientMessage(Component.literal(abajo ? Venus.es(server) ? "Abajo. Fuera hay " + Venus.grados(getY()) + " °C: agáchate para salir" : "Abajo. Agáchate para salir" : "Arriba. Agáchate para salir")
                        .withStyle(abajo ? ChatFormatting.GOLD : ChatFormatting.GREEN), true);
                if (abajo && Venus.es(server))
                    Logro.dar(p, "gondola");
            }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int pasos) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        setYRot(yRot);
        lerp = 3;
    }

    // ------------------------------------------------------------------ los de dentro

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        if (p.isSecondaryUseActive() || !canAddPassenger(p))
            return InteractionResult.PASS;
        if (!level().isClientSide)
            p.startRiding(this);
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Desde dentro, con la tecla de saltar: si está quieta se va al otro lado, y si se mueve se para. */
    public void palanca(Player p) {
        CabrestanteBlockEntity c = cabrestante();
        if (c == null || !hasPassenger(p))
            return;
        c.pedir(p, viaje() != PARADA ? PARADA : getY() > (c.arriba() + fondo()) / 2 ? BAJA : SUBE);
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < SITIOS.length && (e instanceof LivingEntity);
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float escala) {
        return SITIOS[Math.max(0, getPassengers().indexOf(e)) % SITIOS.length].yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity v) {
        // primero hacia el cabrestante, que arriba es donde hay suelo
        for (Vec3 d : new Vec3[] { new Vec3(0, 0.1, -2.1), new Vec3(2.1, 0.1, 0), new Vec3(-2.1, 0.1, 0), new Vec3(0, 0.1, 2.1), new Vec3(0, 1.1, -2.1), new Vec3(2.1, 1.1, 0), new Vec3(-2.1, 1.1, 0) }) {
            Vec3 p = position().add(d.yRot(-getYRot() * Mth.DEG_TO_RAD));
            AABB hueco = v.getDimensions(v.getPose()).makeBoundingBox(p);
            if (level().noCollision(v, hueco) && !level().noCollision(v, hueco.move(0, -1.3, 0)))
                return p;
        }
        return position().add(new Vec3(0, 0.1, -2.1).yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean hurt(DamageSource source, float n) {
        return false;
    }

    @Override
    public ItemStack getPickResult() {
        return com.voltaje.espacio.EspacioBlocks.CABRESTANTE.asStack();
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(1, 0, 1).setMaxY(Math.max(getY() + 3, polea() + 1));
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 220 * 220;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
