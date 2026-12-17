package com.voltaje.torre;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.LongArrayTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Guarda con qué otras torres está unida esta por un cable colgante. */
public class TorreBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private final List<BlockPos> enlaces = new ArrayList<>();
    private final Map<Direction, IEnergyStorage> porCara = new EnumMap<>(Direction.class);
    private IEnergyStorage sinCara;
    private int revisar = 0;

    public TorreBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        if (side == null) {
            if (sinCara == null)
                sinCara = new TorreEnergyHandler(level, worldPosition, null);
            return sinCara;
        }
        return porCara.computeIfAbsent(side, d -> new TorreEnergyHandler(level, worldPosition, d));
    }

    public List<BlockPos> getEnlaces() {
        return enlaces;
    }

    /** Dónde se engancha el cable (en coordenadas del mundo). */
    public static Vec3 enganche(BlockPos p) {
        return new Vec3(p.getX() + 0.5, p.getY() + 0.97, p.getZ() + 0.5);
    }

    public boolean lleno() {
        return enlaces.size() >= VoltajeConfig.get(VoltajeConfig.TORRE_MAX_ENLACES);
    }

    public boolean unidaA(BlockPos otra) {
        return enlaces.contains(otra);
    }

    public void anadir(BlockPos otra) {
        if (!enlaces.contains(otra)) {
            enlaces.add(otra.immutable());
            cambio();
        }
    }

    public void quitar(BlockPos otra) {
        if (enlaces.remove(otra))
            cambio();
    }

    private void cambio() {
        setChanged();
        sendData();
    }

    /** Quita todos los cables de esta torre (también de las torres del otro lado) y devuelve las bobinas. */
    public void quitarCables(@Nullable Player player) {
        if (level == null || enlaces.isEmpty()) {
            if (player != null)
                player.displayClientMessage(Component.literal("Esta torre no tiene cables").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        int n = enlaces.size();
        for (BlockPos otra : enlaces)
            if (level.isLoaded(otra) && level.getBlockEntity(otra) instanceof TorreBlockEntity t)
                t.quitar(worldPosition);
        enlaces.clear();
        cambio();
        ItemStack bobinas = new ItemStack(VoltajeItems.BOBINA_ALTA_TENSION.get(), n);
        if (player != null) {
            if (!player.isCreative() && !player.getInventory().add(bobinas))
                player.drop(bobinas, false);
            player.displayClientMessage(Component.literal("Cables quitados: " + n).withStyle(ChatFormatting.YELLOW), true);
        } else
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, bobinas);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || ++revisar < 40)
            return;
        revisar = 0;
        // Quita los cables que van a torres que ya no están (por ejemplo, rotas mientras esta estaba descargada)
        boolean cambiado = enlaces.removeIf(otra -> level.isLoaded(otra)
                && !(level.getBlockEntity(otra) instanceof TorreBlockEntity t && t.unidaA(worldPosition)));
        if (cambiado)
            cambio();
    }

    public Component resumen() {
        return Component.literal("Torre de alta tensión: " + enlaces.size() + " / " + VoltajeConfig.get(VoltajeConfig.TORRE_MAX_ENLACES)
                + " cables, " + TorreRed.get(level, worldPosition).size() + " torres en la línea").withStyle(ChatFormatting.GOLD);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Torre de alta tensión").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Cables: " + enlaces.size() + " / " + VoltajeConfig.get(VoltajeConfig.TORRE_MAX_ENLACES))
                .withStyle(enlaces.isEmpty() ? ChatFormatting.DARK_GRAY : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    Pasan hasta " + VoltajeConfig.get(VoltajeConfig.TORRE_MAX_TRANSFER) + " FE/t")
                .withStyle(ChatFormatting.GRAY));
        if (enlaces.isEmpty())
            tooltip.add(Component.literal("    Únela a otra torre con la Bobina de alta tensión").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    /** Para dibujar los cables: una caja que llegue hasta todas las torres unidas (y un poco más abajo, por la curva). */
    public AABB cajaDibujo() {
        AABB caja = new AABB(worldPosition);
        for (BlockPos o : enlaces)
            caja = caja.minmax(new AABB(o));
        return caja.inflate(1, 4, 1);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        long[] l = new long[enlaces.size()];
        for (int i = 0; i < l.length; i++)
            l[i] = enlaces.get(i).asLong();
        tag.put("Enlaces", new LongArrayTag(l));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        enlaces.clear();
        for (long v : tag.getLongArray("Enlaces"))
            enlaces.add(BlockPos.of(v));
    }
}
