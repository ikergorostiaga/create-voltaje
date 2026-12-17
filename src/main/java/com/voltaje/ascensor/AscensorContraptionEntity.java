package com.voltaje.ascensor;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.ContraptionCollider;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;

/** El ascensor en marcha: sube o baja por el raíl hasta el piso de destino y allí se vuelve a poner como bloques. */
public class AscensorContraptionEntity extends AbstractContraptionEntity {

    private static final EntityDataAccessor<Integer> DESTINO =
            SynchedEntityData.defineId(AscensorContraptionEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> VELOCIDAD =
            SynchedEntityData.defineId(AscensorContraptionEntity.class, EntityDataSerializers.FLOAT);

    public AscensorContraptionEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    public static AscensorContraptionEntity crear(Level level, AscensorContraption contraption, int destino) {
        AscensorContraptionEntity e = new AscensorContraptionEntity(AscensorRegistro.ENTIDAD.get(), level);
        e.setContraption(contraption);
        e.entityData.set(DESTINO, destino);
        e.entityData.set(VELOCIDAD, (float) VoltajeConfig.get(VoltajeConfig.ASCENSOR_VELOCIDAD));
        return e;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DESTINO, 0);
        builder.define(VELOCIDAD, 0.25f);
    }

    public int destino() {
        return entityData.get(DESTINO);
    }

    @Nullable
    private Direction haciaRail() {
        return contraption instanceof AscensorContraption c ? c.haciaRail() : null;
    }

    /** La posición del raíl a la altura del motor (o null si aún no se sabe). */
    @Nullable
    public BlockPos columnaRail() {
        Direction d = haciaRail();
        if (d == null)
            return null;
        return BlockPos.containing(getAnchorVec().add(.5, .5, .5)).relative(d);
    }

    @Override
    protected void tickContraption() {
        if (!(contraption instanceof AscensorContraption))
            return;
        tickActors();
        double y = getY();
        int dest = destino();
        double dif = dest - y;
        if (Math.abs(dif) < 1e-4) {
            setContraptionMotion(Vec3.ZERO);
            if (!level().isClientSide && tickCount > 1)
                llegar();
            return;
        }
        double v = Math.max(0.01, entityData.get(VELOCIDAD));
        double paso = Math.signum(dif) * Math.min(v, Math.abs(dif));
        setContraptionMotion(new Vec3(0, paso, 0));

        if (!level().isClientSide) {
            // ¿Sigue habiendo raíl por donde va a pasar?
            BlockPos rail = columnaRail();
            int siguiente = paso > 0 ? (int) Math.ceil(y + paso) : (int) Math.floor(y + paso);
            if (rail == null || !Pisos.esRail(level(), new BlockPos(rail.getX(), siguiente, rail.getZ()))) {
                parar(paso);
                return;
            }
            if (ContraptionCollider.collideBlocks(this)) {
                parar(paso);
                return;
            }
        }
        if (tickCount > 2)
            move(0, paso, 0);
    }

    /** Se para donde está (en el bloque más cercano) porque algo se lo impide. */
    private void parar(double paso) {
        // vuelve al último bloque entero por el que ya ha pasado
        int y = paso > 0 ? (int) Math.floor(getY() + 1e-4) : (int) Math.ceil(getY() - 1e-4);
        setContraptionMotion(Vec3.ZERO);
        setPos(getX(), y, getZ());
        entityData.set(DESTINO, y);
        llegar();
    }

    private void llegar() {
        BlockPos motor = BlockPos.containing(getAnchorVec().add(.5, .5, .5));
        disassemble();
        if (level().getBlockEntity(motor) instanceof MotorAscensorBlockEntity m)
            m.alLlegar();
    }

    /** Lo llaman desde un sensor mientras va de camino: cambia de destino si hay raíl hasta allí. */
    public boolean cambiarDestino(int nuevo, @Nullable Player player) {
        BlockPos rail = columnaRail();
        if (rail == null)
            return false;
        if (!Pisos.railContinuo(level(), rail.getX(), rail.getZ(), (int) Math.round(getY()), nuevo)) {
            if (player != null)
                player.displayClientMessage(Component.literal("Falta raíl hasta ese piso").withStyle(ChatFormatting.RED), true);
            return false;
        }
        int extra = Math.abs(nuevo - destino());
        boolean gratis = player != null && player.isCreative();
        if (!gratis && !gastar(extra * VoltajeConfig.get(VoltajeConfig.ASCENSOR_FE_POR_BLOQUE))) {
            if (player != null)
                player.displayClientMessage(Component.literal("Al ascensor le falta energía").withStyle(ChatFormatting.RED), true);
            return false;
        }
        entityData.set(DESTINO, nuevo);
        return true;
    }

    /** La botonera de la cabina: un piso más arriba o más abajo del destino actual. */
    public void botonera(Player player, boolean subir) {
        BlockPos rail = columnaRail();
        if (rail == null)
            return;
        List<Integer> pisos = Pisos.pisos(level(), rail);
        Integer sig = Pisos.siguiente(pisos, destino(), subir);
        if (sig == null) {
            player.displayClientMessage(Component.literal(subir ? "No hay más pisos arriba" : "No hay más pisos abajo"), true);
            return;
        }
        cambiarDestino(sig, player);
    }

    /** Gasta energía del motor que va dentro (está guardada en los datos de su bloque). */
    private boolean gastar(int fe) {
        if (fe <= 0)
            return true;
        StructureBlockInfo info = contraption.getBlocks().get(BlockPos.ZERO);
        if (info == null || info.nbt() == null)
            return false;
        int tiene = info.nbt().getInt("Energia");
        if (tiene < fe)
            return false;
        CompoundTag nbt = info.nbt().copy();
        nbt.putInt("Energia", tiene - fe);
        setBlock(BlockPos.ZERO, new StructureBlockInfo(info.pos(), info.state(), nbt));
        return true;
    }

    @Override
    protected void writeAdditional(CompoundTag tag, HolderLookup.Provider registries, boolean spawnPacket) {
        tag.putInt("Destino", destino());
        tag.putFloat("Velocidad", entityData.get(VELOCIDAD));
        super.writeAdditional(tag, registries, spawnPacket);
    }

    @Override
    protected void readAdditional(CompoundTag tag, boolean spawnData) {
        entityData.set(DESTINO, tag.getInt("Destino"));
        if (tag.contains("Velocidad"))
            entityData.set(VELOCIDAD, tag.getFloat("Velocidad"));
        super.readAdditional(tag, spawnData);
    }

    @Override
    public Vec3 applyRotation(Vec3 localPos, float partialTicks) {
        return localPos;
    }

    @Override
    public Vec3 reverseRotation(Vec3 localPos, float partialTicks) {
        return localPos;
    }

    @Override
    protected StructureTransform makeStructureTransform() {
        return new StructureTransform(BlockPos.containing(getAnchorVec().add(.5, .5, .5)), 0, 0, 0);
    }

    @Override
    protected float getStalledAngle() {
        return 0;
    }

    @Override
    protected void handleStallInformation(double x, double y, double z, float angle) {
        setPosRaw(x, y, z);
    }

    @Override
    public void teleportTo(double x, double y, double z) {
    }

    /** El servidor manda su posición de vez en cuando: si nos hemos desviado mucho, la corregimos. */
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        if (Math.abs(y - getY()) > 0.75)
            setPos(x, y, z);
    }

    @Override
    public ContraptionRotationState getRotationState() {
        return ContraptionRotationState.NONE;
    }

    @Override
    public void applyLocalTransforms(PoseStack matrixStack, float partialTicks) {
    }
}
