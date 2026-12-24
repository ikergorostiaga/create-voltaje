package com.voltaje.espacio.carga;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioRegistro;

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

/** El menú de la torre de carga: a la izquierda lo que va a salir, a la derecha lo que ha llegado, y debajo el inventario. */
public class TorreCargaMenu extends AbstractContainerMenu {

    /** Dónde van los huecos en la pantalla (TorreCargaScreen los dibuja en el mismo sitio). */
    public static final int X_ENTRADA = 9, X_LLEGADAS = 183, Y_HUECOS = 89, X_MIO = 96, Y_MIO = 150;

    public final BlockPos pos;
    private final Player player;

    public TorreCargaMenu(int id, Inventory inv, @Nullable TorreCargaBlockEntity be, BlockPos pos) {
        super(EspacioRegistro.MENU_CARGA.get(), id);
        this.pos = pos;
        this.player = inv.player;
        // en el juego del jugador las cosas llegan solas: basta con unos huecos vacíos
        IItemHandler sale = be != null ? be.entrada() : new ItemStackHandler(27), llega = be != null ? be.llegadas() : new ItemStackHandler(27);
        for (int f = 0; f < 3; f++)
            for (int c = 0; c < 9; c++)
                addSlot(new SlotItemHandler(sale, c + f * 9, X_ENTRADA + c * 18, Y_HUECOS + f * 18));
        for (int f = 0; f < 3; f++)
            for (int c = 0; c < 9; c++)
                addSlot(new SlotItemHandler(llega, c + f * 9, X_LLEGADAS + c * 18, Y_HUECOS + f * 18) {
                    @Override
                    public boolean mayPlace(ItemStack s) {
                        return false;
                    }
                });
        for (int f = 0; f < 3; f++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(inv, c + f * 9 + 9, X_MIO + c * 18, Y_MIO + f * 18));
        for (int c = 0; c < 9; c++)
            addSlot(new Slot(inv, c, X_MIO + c * 18, Y_MIO + 56));
    }

    public TorreCargaMenu(int id, Inventory inv, TorreCargaBlockEntity be) {
        this(id, inv, be, be.getBlockPos());
    }

    public static TorreCargaMenu deRed(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new TorreCargaMenu(id, inv, null, buf.readBlockPos());
    }

    @Nullable
    public TorreCargaBlockEntity torre() {
        return player.level().getBlockEntity(pos) instanceof TorreCargaBlockEntity t ? t : null;
    }

    @Override
    public boolean stillValid(Player p) {
        return torre() != null && p.distanceToSqr(pos.getCenter()) <= 100;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int i) {
        Slot h = slots.get(i);
        if (!h.hasItem())
            return ItemStack.EMPTY;
        ItemStack s = h.getItem(), antes = s.copy();
        // de la torre al jugador, y del jugador a lo que va a salir
        if (!(i < 54 ? moveItemStackTo(s, 54, 90, true) : moveItemStackTo(s, 0, 27, false)))
            return ItemStack.EMPTY;
        h.setByPlayer(s.isEmpty() ? ItemStack.EMPTY : s);
        return antes;
    }
}
