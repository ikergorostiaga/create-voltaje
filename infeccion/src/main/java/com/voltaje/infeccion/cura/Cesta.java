package com.voltaje.infeccion.cura;

import java.util.function.BiPredicate;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Lo que lleva dentro una máquina: unos huecos donde entra cada cosa y otros de los que solo se saca. */
public class Cesta extends ItemStackHandler {

    private final int salidas, tope;
    private final BiPredicate<Integer, ItemStack> vale;
    private final Runnable cambia;

    /** Los últimos huecos son los de salida. */
    public Cesta(int huecos, int salidas, int tope, BiPredicate<Integer, ItemStack> vale, Runnable cambia) {
        super(huecos);
        this.salidas = salidas;
        this.tope = tope;
        this.vale = vale;
        this.cambia = cambia;
    }

    private boolean sale(int i) {
        return i >= getSlots() - salidas;
    }

    @Override
    public boolean isItemValid(int i, ItemStack s) {
        return !sale(i) && vale.test(i, s);
    }

    @Override
    public int getSlotLimit(int i) {
        return sale(i) ? 64 : tope;
    }

    /** Los tubos y las tolvas solo sacan lo que ya está hecho. */
    @Override
    public ItemStack extractItem(int i, int n, boolean prueba) {
        return sale(i) ? super.extractItem(i, n, prueba) : ItemStack.EMPTY;
    }

    @Override
    protected void onContentsChanged(int i) {
        cambia.run();
    }

    public ItemStack ver(int i) {
        return getStackInSlot(i);
    }

    public void gastar(int i, int n) {
        ItemStack s = getStackInSlot(i).copy();
        s.shrink(n);
        setStackInSlot(i, s);
    }

    /** Si cabe eso en ese hueco de salida. */
    public boolean cabe(int i, ItemStack s) {
        ItemStack hay = getStackInSlot(i);
        return hay.isEmpty() || ItemStack.isSameItemSameComponents(hay, s) && hay.getCount() + s.getCount() <= hay.getMaxStackSize();
    }

    public void dejar(int i, ItemStack s) {
        ItemStack hay = getStackInSlot(i);
        setStackInSlot(i, hay.isEmpty() ? s.copy() : hay.copyWithCount(hay.getCount() + s.getCount()));
    }

    /** Mete lo que valga de esa pila. Dice cuánto ha metido. */
    public int meter(ItemStack s) {
        int antes = s.getCount();
        ItemStack queda = s.copy();
        for (int i = 0; i < getSlots() && !queda.isEmpty(); i++)
            queda = insertItem(i, queda, false);
        s.setCount(queda.getCount());
        return antes - queda.getCount();
    }

    /** Coge del inventario de un jugador todo lo que le sirva. */
    public int cargar(Player p) {
        int n = 0;
        for (int i = 0; i < p.getInventory().items.size(); i++) {
            ItemStack s = p.getInventory().items.get(i);
            if (!s.isEmpty())
                n += meter(s);
        }
        return n;
    }

    /** Le da al jugador lo que hay en esos huecos. */
    public void sacar(Player p, int desde, int hasta) {
        for (int i = desde; i < hasta; i++) {
            ItemStack s = getStackInSlot(i);
            if (!s.isEmpty()) {
                setStackInSlot(i, ItemStack.EMPTY);
                ItemHandlerHelper.giveItemToPlayer(p, s);
            }
        }
    }
}
