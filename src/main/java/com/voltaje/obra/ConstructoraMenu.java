package com.voltaje.obra;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** El menú de la base constructora: el hueco del plano, los 18 de materiales y el inventario. */
public class ConstructoraMenu extends AbstractContainerMenu {

    public static final int X = 8, Y_PLANO = 22, Y_MATERIALES = 96, Y_MIO = 143;

    public final BlockPos pos;
    private final Player player;

    public ConstructoraMenu(int id, Inventory inv, @Nullable ConstructoraBlockEntity be, BlockPos pos) {
        super(VoltajeMenus.CONSTRUCTORA.get(), id);
        this.pos = pos;
        this.player = inv.player;
        IItemHandler h = be != null ? be.getItemsGui() : new ItemStackHandler(1 + ConstructoraBlockEntity.MATERIALES);
        addSlot(new SlotItemHandler(h, 0, X, Y_PLANO) {
            @Override
            public boolean mayPlace(ItemStack s) {
                return s.getItem() instanceof PlanoItem && PlanoItem.ficha(s) != null;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });
        for (int f = 0; f < 2; f++)
            for (int c = 0; c < 9; c++)
                addSlot(new SlotItemHandler(h, 1 + c + f * 9, X + c * 18, Y_MATERIALES + f * 18));
        for (int f = 0; f < 3; f++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(inv, c + f * 9 + 9, X + c * 18, Y_MIO + f * 18));
        for (int c = 0; c < 9; c++)
            addSlot(new Slot(inv, c, X + c * 18, Y_MIO + 58));
    }

    public ConstructoraMenu(int id, Inventory inv, ConstructoraBlockEntity be) {
        this(id, inv, be, be.getBlockPos());
    }

    public static ConstructoraMenu deRed(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new ConstructoraMenu(id, inv, null, buf.readBlockPos());
    }

    @Nullable
    public ConstructoraBlockEntity base() {
        return player.level().getBlockEntity(pos) instanceof ConstructoraBlockEntity c ? c : null;
    }

    @Override
    public boolean stillValid(Player p) {
        ConstructoraBlockEntity c = base();
        if (c == null || p.distanceToSqr(pos.getCenter()) > 100)
            return false;
        c.mirada();
        return true;
    }

    @Override
    public boolean clickMenuButton(Player p, int id) {
        ConstructoraBlockEntity c = base();
        if (c == null)
            return false;
        c.botonGui(p, id);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int i) {
        Slot h = slots.get(i);
        if (!h.hasItem())
            return ItemStack.EMPTY;
        ItemStack s = h.getItem(), antes = s.copy();
        int mios = 1 + ConstructoraBlockEntity.MATERIALES;
        if (!(i < mios ? moveItemStackTo(s, mios, mios + 36, true) : moveItemStackTo(s, 0, mios, false)))
            return ItemStack.EMPTY;
        h.setByPlayer(s.isEmpty() ? ItemStack.EMPTY : s);
        return antes;
    }
}
