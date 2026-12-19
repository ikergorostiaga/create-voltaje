package com.voltaje.automata;

import java.util.List;

import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Papelera eléctrica: destruye todo lo que le meten (tubos, tolvas, cintas de Create...). En su hueco puedes poner un
 * objeto (solo destruye ese) o un filtro de Create; vacío destruye todo. Gasta 1 FE por objeto.
 */
public class PapeleraBlockEntity extends MaquinaGranja {

    private FilterItemStack filtroCache;
    private ItemStack filtroDe = ItemStack.EMPTY;
    private long ultimo = -100;

    private final IItemHandler sumidero = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return ItemStack.EMPTY; }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !pasa(stack))
                return stack;
            if (!tieneEnergia(stack.getCount()))
                return stack;
            if (!simulate) {
                gastar(stack.getCount());
                if (level != null)
                    ultimo = level.getGameTime();
            }
            return ItemStack.EMPTY;
        }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return pasa(stack); }
    };

    public PapeleraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 10_000, 1, 0);
    }

    @Override
    public IItemHandler getItemHandler() {
        return sumidero;
    }

    @Override
    protected int limiteHueco(int slot) {
        return 1;
    }

    @Override
    protected boolean exteriorPuedeMeter(int slot) {
        return false;
    }

    private boolean pasa(ItemStack stack) {
        ItemStack f = items.getStackInSlot(0);
        if (f.isEmpty())
            return true;
        if (f.getItem() instanceof FilterItem) {
            if (filtroCache == null || !ItemStack.matches(filtroDe, f)) {
                filtroCache = FilterItemStack.of(f);
                filtroDe = f.copy();
            }
            return level != null && filtroCache.test(level, stack);
        }
        return stack.is(f.getItem());
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = level.getGameTime() - ultimo < 10;
    }

    @Override
    protected String nombre() {
        return "Papelera eléctrica";
    }

    @Override
    protected void info(List<Component> tooltip) {
        ItemStack f = items.getStackInSlot(0);
        tooltip.add(Component.literal(f.isEmpty() ? "    Destruye todo lo que le llega"
                : "    Solo destruye: " + f.getHoverName().getString()).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo == com.voltaje.item.MejoraItem.Tipo.EFICIENCIA;
    }
}
