package com.voltaje.acero;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Horno de arco: con un arco eléctrico funde hierro con carbón y saca acero.
 * Hueco 0: hierro. Hueco 1: carbón o carbón vegetal. Hueco 2: el acero.
 */
public class HornoArcoBlockEntity extends MaquinaGranja {

    private int progreso = 0;

    public HornoArcoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 40_000, 2, 1);
    }

    public static boolean esHierro(ItemStack s) {
        return s.is(Items.IRON_INGOT);
    }

    public static boolean esCarbon(ItemStack s) {
        return s.is(ItemTags.COALS);
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return esHierro(stack) || esCarbon(stack);
    }

    /** Cada cosa a su hueco: el hierro al 0 y el carbón al 1. */
    @Override
    protected boolean exteriorPuedeMeter(int slot) {
        return slot < 2;
    }

    @Override
    protected String nombre() {
        return "Horno de arco";
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return tipo != MejoraItem.Tipo.AREA;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        ItemStack hierro = items.getStackInSlot(0), carbon = items.getStackInSlot(1), salida = items.getStackInSlot(2);
        boolean cabe = salida.isEmpty() || (salida.is(VoltajeItems.LINGOTE_ACERO.get()) && salida.getCount() < salida.getMaxStackSize());
        int fe = VoltajeConfig.get(VoltajeConfig.HORNO_ARCO_FE_PER_TICK);
        if (!esHierro(hierro) || !esCarbon(carbon) || !cabe || !gastar(fe)) {
            trabajando = false;
            if (hierro.isEmpty() || carbon.isEmpty())
                progreso = 0;
            return;
        }
        trabajando = true;
        if (level.random.nextInt(8) == 0) {
            double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 1.05, z = worldPosition.getZ() + 0.5;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 3, 0.2, 0.05, 0.2, 0.05);
        }
        if (level.random.nextInt(40) == 0)
            level.playSound(null, worldPosition, SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.8f, 1.3f);
        if (++progreso < VoltajeConfig.get(VoltajeConfig.HORNO_ARCO_TICKS))
            return;
        progreso = 0;
        items.extractItem(0, 1, false);
        items.extractItem(1, 1, false);
        if (salida.isEmpty())
            items.setStackInSlot(2, new ItemStack(VoltajeItems.LINGOTE_ACERO.get()));
        else
            salida.grow(1);
        setChanged();
        level.playSound(null, worldPosition, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.3f, 1.6f);
    }

    /** Los embudos y tubos meten cada cosa en su hueco. */
    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return slot == 0 ? esHierro(stack) : slot == 1 ? esCarbon(stack) : true;
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.HORNO_ARCO_TICKS);
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Hierro + carbón = acero").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
    }
}
