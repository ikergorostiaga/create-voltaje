package com.voltaje.clonadora;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Clonadora de bichos: con una Jaula de captura llena dentro, hace copias de ese bicho encima o al lado de la máquina
 * (como un generador de monstruos). Para si ya hay bastantes cerca. Con redstone se para.
 */
public class ClonadoraBlockEntity extends MaquinaGranja {

    private int progreso = 0;

    public ClonadoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 500_000, 1, 0);
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.getItem() instanceof JaulaItem && JaulaItem.llena(stack);
    }

    @Override
    protected int limiteHueco(int slot) {
        return 1;
    }

    private EntityType<?> tipo() {
        return JaulaItem.bicho(items.getStackInSlot(0));
    }

    private int ticks() {
        return VoltajeConfig.get(VoltajeConfig.CLONADORA_TICKS);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        EntityType<?> tipo = tipo();
        trabajando = false;
        if (tipo == null) {
            progreso = 0;
            return;
        }
        AABB cerca = new AABB(worldPosition).inflate(8, 4, 8);
        if (level.getEntities(tipo, cerca, Entity::isAlive).size() >= VoltajeConfig.get(VoltajeConfig.CLONADORA_MAX_CERCA))
            return;
        int porTick = Math.max(1, VoltajeConfig.get(VoltajeConfig.CLONADORA_FE) / ticks());
        if (!gastar(porTick))
            return;
        trabajando = true;
        if (++progreso < ticks())
            return;
        progreso = 0;
        BlockPos sitio = sitioLibre(level);
        if (sitio == null)
            return;
        Entity e = tipo.spawn(level, sitio, MobSpawnType.SPAWNER);
        if (e != null) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 20, 0.3, 0.5, 0.3, 0.1);
            level.playSound(null, worldPosition, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.6f, 1.6f);
        }
    }

    private BlockPos sitioLibre(ServerLevel level) {
        if (level.getBlockState(worldPosition.above()).isAir() && level.getBlockState(worldPosition.above(2)).isAir())
            return worldPosition.above();
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos p = worldPosition.relative(d);
            if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir())
                return p;
        }
        return null;
    }

    @Override
    public int getProgresoGui() {
        return (int) ((long) progreso * 1000 / ticks());
    }

    @Override
    public int getProgresoMaxGui() {
        return 1000;
    }

    @Override
    protected String nombre() {
        return "Clonadora";
    }

    @Override
    protected void info(List<Component> tooltip) {
        EntityType<?> tipo = tipo();
        if (tipo == null)
            tooltip.add(Component.literal("    Pon una Jaula de captura llena").withStyle(ChatFormatting.DARK_GRAY));
        else
            tooltip.add(Component.literal("    Clonando: ").append(tipo.getDescription()).append(" (" + getProgresoGui() / 10 + "%)")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
        if (clientPacket)
            tag.put("Jaula", items.getStackInSlot(0).saveOptional(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
        if (clientPacket)
            items.setStackInSlot(0, ItemStack.parseOptional(registries, tag.getCompound("Jaula")));
    }
}
