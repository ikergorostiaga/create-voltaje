package com.voltaje.enriquecedora;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

/**
 * Enriquecedora de minerales: cada mineral da 3 lingotes (y cada mineral en bruto, 2).
 * El lingote es lo que saldría de fundirlo en un horno.
 */
public class EnriquecedoraBlockEntity extends MaquinaGranja {

    private static final Map<Item, ItemStack> CACHE = new HashMap<>();
    private int progreso = 0;

    public EnriquecedoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 1, 2);
    }

    /** Lo que da un objeto (vacío si no es un mineral). */
    public static ItemStack resultado(Level level, ItemStack entrada) {
        if (level == null || entrada.isEmpty())
            return ItemStack.EMPTY;
        int mult;
        if (entrada.is(Tags.Items.ORES))
            mult = VoltajeConfig.get(VoltajeConfig.ENRIQ_MULT_MINERAL);
        else if (entrada.is(Tags.Items.RAW_MATERIALS))
            mult = VoltajeConfig.get(VoltajeConfig.ENRIQ_MULT_CRUDO);
        else
            return ItemStack.EMPTY;
        ItemStack fundido = CACHE.computeIfAbsent(entrada.getItem(), it -> level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(new ItemStack(it)), level)
                .map(r -> r.value().getResultItem(level.registryAccess()).copy())
                .orElse(ItemStack.EMPTY));
        if (fundido.isEmpty())
            return ItemStack.EMPTY;
        return fundido.copyWithCount(Math.min(fundido.getMaxStackSize(), fundido.getCount() * mult));
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return level == null || !resultado(level, stack).isEmpty();
    }

    @Override
    protected void trabajar(ServerLevel level) {
        ItemStack entrada = items.getStackInSlot(0);
        ItemStack sale = resultado(level, entrada);
        int fe = VoltajeConfig.get(VoltajeConfig.ENRIQ_FE_PER_TICK);
        if (sale.isEmpty() || !cabe(sale)) {
            progreso = 0;
            trabajando = false;
            return;
        }
        if (!gastar(fe)) {
            trabajando = false;
            return;
        }
        trabajando = true;
        if (++progreso >= VoltajeConfig.get(VoltajeConfig.ENRIQ_TICKS)) {
            progreso = 0;
            items.extractItem(0, 1, false);
            ItemStack resto = meterEnSalidas(sale);
            if (!resto.isEmpty())
                guardar(resto);
        }
    }

    private boolean cabe(ItemStack stack) {
        int hueco = 0;
        for (int i = entradas; i < entradas + salidas; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (s.isEmpty())
                hueco += stack.getMaxStackSize();
            else if (ItemStack.isSameItemSameComponents(s, stack))
                hueco += s.getMaxStackSize() - s.getCount();
        }
        return hueco >= stack.getCount();
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.ENRIQ_TICKS);
    }

    @Override
    protected String nombre() {
        return "Enriquecedora de minerales";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (trabajando)
            tooltip.add(Component.literal("    Progreso: " + (progreso * 100 / Math.max(1, getProgresoMaxGui())) + "%")
                    .withStyle(ChatFormatting.GRAY));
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

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }
}
