package com.voltaje.almacen;

import com.voltaje.VoltajeMenus;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** La pantalla del almacén: solo tiene el inventario del jugador; lo guardado se dibuja aparte. */
public class AlmacenMenu extends AbstractContainerMenu {

    public final BlockPos pos;
    private final Player player;

    public AlmacenMenu(int id, Inventory inv, BlockPos pos) {
        super(VoltajeMenus.ALMACEN.get(), id);
        this.pos = pos;
        this.player = inv.player;
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 198));
    }

    public static AlmacenMenu fromNetwork(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new AlmacenMenu(id, inv, buf.readBlockPos());
    }

    public AlmacenBlockEntity almacen() {
        return player.level().getBlockEntity(pos) instanceof AlmacenBlockEntity a ? a : null;
    }

    @Override
    public boolean stillValid(Player player) {
        return almacen() != null && player.distanceToSqr(pos.getCenter()) <= 64;
    }

    /** Mayúsculas + clic en tu inventario: lo mete en el almacén. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        AlmacenBlockEntity a = almacen();
        if (a == null || !slot.hasItem() || player.level().isClientSide)
            return ItemStack.EMPTY;
        if (!a.encendido())
            return ItemStack.EMPTY;
        ItemStack resto = a.meter(slot.getItem(), false);
        slot.setByPlayer(resto);
        return ItemStack.EMPTY;
    }
}
