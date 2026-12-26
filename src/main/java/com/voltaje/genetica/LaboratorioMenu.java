package com.voltaje.genetica;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** El menú del laboratorio: las dos muestras, la comida y el inventario. */
public class LaboratorioMenu extends AbstractContainerMenu {

    public static final int X = 8, Y_A = 32, Y_B = 62, Y_COMIDA = 92, Y_MIO = 151;

    public final BlockPos pos;
    private final Player player;

    public LaboratorioMenu(int id, Inventory inv, @Nullable LaboratorioBlockEntity be, BlockPos pos) {
        super(VoltajeMenus.LABORATORIO.get(), id);
        this.pos = pos;
        this.player = inv.player;
        IItemHandler h = be != null ? be.getItemsGui() : new ItemStackHandler(3) {
            @Override
            public boolean isItemValid(int hueco, ItemStack s) {
                return hueco == 2 ? s.has(DataComponents.FOOD) : Adn.bicho(s) != null;
            }
        };
        addSlot(new SlotItemHandler(h, 0, X, Y_A));
        addSlot(new SlotItemHandler(h, 1, X, Y_B));
        addSlot(new SlotItemHandler(h, 2, X, Y_COMIDA));
        for (int f = 0; f < 3; f++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(inv, c + f * 9 + 9, X + c * 18, Y_MIO + f * 18));
        for (int c = 0; c < 9; c++)
            addSlot(new Slot(inv, c, X + c * 18, Y_MIO + 58));
    }

    public LaboratorioMenu(int id, Inventory inv, LaboratorioBlockEntity be) {
        this(id, inv, be, be.getBlockPos());
    }

    public static LaboratorioMenu deRed(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new LaboratorioMenu(id, inv, null, buf.readBlockPos());
    }

    @Nullable
    public LaboratorioBlockEntity laboratorio() {
        return player.level().getBlockEntity(pos) instanceof LaboratorioBlockEntity l ? l : null;
    }

    @Override
    public boolean stillValid(Player p) {
        return laboratorio() != null && p.distanceToSqr(pos.getCenter()) < 100;
    }

    @Override
    public boolean clickMenuButton(Player p, int id) {
        LaboratorioBlockEntity l = laboratorio();
        if (l == null)
            return false;
        l.boton(p, id);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int i) {
        Slot h = slots.get(i);
        if (!h.hasItem())
            return ItemStack.EMPTY;
        ItemStack s = h.getItem(), antes = s.copy();
        if (!(i < 3 ? moveItemStackTo(s, 3, 39, true) : moveItemStackTo(s, 0, 3, false)))
            return ItemStack.EMPTY;
        h.setByPlayer(s.isEmpty() ? ItemStack.EMPTY : s);
        return antes;
    }
}
