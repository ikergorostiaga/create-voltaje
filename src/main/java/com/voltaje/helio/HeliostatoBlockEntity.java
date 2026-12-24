package com.voltaje.helio;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.clima.Ambiente;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Espejo (heliostato): busca el receptor solar más cercano y le refleja el sol. El espejo gira solo. */
public class HeliostatoBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    @Nullable
    private BlockPos receptor;
    private boolean funciona = false;
    private String motivo = "";
    private int timer;

    public HeliostatoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        timer = Math.floorMod(pos.hashCode(), 100);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Nullable
    public BlockPos getReceptor() {
        return receptor;
    }

    public boolean funciona() {
        return funciona;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (++timer < 100)
            return;
        timer = 0;
        BlockPos antes = receptor;
        boolean antesF = funciona;
        receptor = buscar();
        funciona = false;
        if (receptor == null)
            motivo = "No hay ningún receptor solar cerca y más alto";
        else if (Ambiente.sol(level) < 0.2f)
            motivo = "Solo funciona de día y con el cielo despejado";
        else if (!level.canSeeSky(worldPosition.above()))
            motivo = "Necesita ver el cielo";
        else if (level.getBlockEntity(receptor) instanceof ReceptorSolarBlockEntity r) {
            funciona = true;
            motivo = "";
            r.reportar(worldPosition);
        }
        if (antesF != funciona)
            com.voltaje.generador.BloqueConBE.activa(level, worldPosition, funciona);
        if (antesF != funciona || (antes == null ? receptor != null : !antes.equals(receptor)))
            sendData();
    }

    @Nullable
    private BlockPos buscar() {
        int alcance = VoltajeConfig.get(VoltajeConfig.HELIO_ALCANCE);
        Vec3 yo = Vec3.atCenterOf(worldPosition).add(0, 0.2, 0);
        BlockPos mejor = null;
        double mejorD = Double.MAX_VALUE;
        for (BlockPos r : ReceptorSolarBlockEntity.receptores(level)) {
            if (r.getY() <= worldPosition.getY())
                continue;
            double dx = r.getX() - worldPosition.getX(), dz = r.getZ() - worldPosition.getZ();
            double d = dx * dx + dz * dz;
            if (d > (double) alcance * alcance || d >= mejorD || !level.isLoaded(r)
                    || !(level.getBlockEntity(r) instanceof ReceptorSolarBlockEntity))
                continue;
            // que se vean: ningún bloque en medio
            BlockHitResult hit = level.clip(new ClipContext(yo, Vec3.atCenterOf(r), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
            if (hit.getType() == HitResult.Type.BLOCK && !hit.getBlockPos().equals(r) && !hit.getBlockPos().equals(worldPosition))
                continue;
            mejor = r;
            mejorD = d;
        }
        return mejor;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Heliostato").withStyle(ChatFormatting.WHITE));
        if (funciona)
            tooltip.add(Component.literal("    Reflejando el sol al receptor").withStyle(ChatFormatting.GREEN));
        else
            tooltip.add(Component.literal("    " + (motivo.isEmpty() ? "Buscando receptor..." : motivo)).withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (receptor != null)
            tag.put("Receptor", NbtUtils.writeBlockPos(receptor));
        tag.putBoolean("Funciona", funciona);
        tag.putString("Motivo", motivo);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        receptor = NbtUtils.readBlockPos(tag, "Receptor").orElse(null);
        funciona = tag.getBoolean("Funciona");
        motivo = tag.getString("Motivo");
    }
}
