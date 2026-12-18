package com.voltaje.mochila;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * La pantalla de la mochila: es la de un cofre normal (o doble), así que el juego la dibuja solo. Lo que cambia es que
 * todo se guarda dentro del objeto al momento, que no se pueden meter mochilas dentro y que la mochila abierta no se
 * puede mover mientras tanto.
 */
public class MochilaMenu extends ChestMenu {

    private final ItemStack mochila;
    private final int huecoInventario;
    private final int huecoMenu;

    /** Abre la mochila que hay en ese hueco del inventario (40 = la otra mano). */
    public static void abrir(ServerPlayer player, int hueco) {
        ItemStack stack = player.getInventory().getItem(hueco);
        if (!(stack.getItem() instanceof MochilaItem m))
            return;
        Component titulo = stack.getHoverName();
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new MochilaMenu(id, inv, stack, hueco, m), titulo));
        player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.7f, 1.1f);
    }

    /** Lo de dentro: cada vez que cambia algo se guarda en el objeto. */
    private static class Contenedor extends SimpleContainer {
        private final ItemStack mochila;
        private boolean cargando = true;

        Contenedor(ItemStack mochila, MochilaItem item) {
            super(item.huecos());
            this.mochila = mochila;
            var l = item.contenido(mochila);
            for (int i = 0; i < l.size(); i++)
                getItems().set(i, l.get(i));
            cargando = false;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (!cargando)
                MochilaItem.guardar(mochila, getItems());
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getItem().canFitInsideContainerItems();
        }
    }

    private MochilaMenu(int id, Inventory inv, ItemStack mochila, int hueco, MochilaItem item) {
        super(item.filas == 6 ? MenuType.GENERIC_9x6 : MenuType.GENERIC_9x3, id, inv, new Contenedor(mochila, item), item.filas);
        this.mochila = mochila;
        this.huecoInventario = hueco;
        int n = item.huecos();
        // Los huecos de la mochila no aceptan otra mochila
        for (int i = 0; i < n; i++) {
            Slot viejo = slots.get(i);
            Slot nuevo = new Slot(viejo.container, i, viejo.x, viejo.y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.getItem().canFitInsideContainerItems();
                }
            };
            nuevo.index = i;
            slots.set(i, nuevo);
        }
        // La mochila abierta se queda quieta en su sitio
        int idx = hueco < 9 ? n + 27 + hueco : hueco < 36 ? n + hueco - 9 : -1;
        this.huecoMenu = idx;
        if (idx >= 0) {
            Slot viejo = slots.get(idx);
            Slot fijo = new Slot(inv, hueco, viejo.x, viejo.y) {
                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }

                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            };
            fijo.index = idx;
            slots.set(idx, fijo);
        }
    }

    /** Si esta pantalla es la de esa mochila. */
    public boolean esDe(ItemStack stack) {
        return stack == mochila;
    }

    @Override
    public void clicked(int slotId, int button, ClickType type, Player player) {
        if (slotId == huecoMenu && huecoMenu >= 0)
            return;
        if (type == ClickType.SWAP && (button == huecoInventario || (huecoInventario == 40 && button == 40)))
            return;
        super.clicked(slotId, button, type, player);
    }

    @Override
    public boolean stillValid(Player player) {
        return player.isAlive() && player.getInventory().getItem(huecoInventario) == mochila;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide)
            player.level().playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.5f, 0.9f);
    }
}
