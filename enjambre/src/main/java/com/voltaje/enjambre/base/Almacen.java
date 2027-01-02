package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Predicate;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** La despensa del nido: una sola bolsa en la que cada cosa es un montón, sin límite por montón. Solo cuenta cuánto hay en total. */
public class Almacen implements IItemHandler {

    public static final int TIPOS = 300;

    private static final class Monton {
        final ItemStack que;
        int cuanto;

        Monton(ItemStack que, int cuanto) {
            this.que = que;
            this.cuanto = cuanto;
        }
    }

    private final List<Monton> montones = new ArrayList<>();
    private final IntSupplier cabe;
    private final Runnable alCambiar;
    private int total = 0;

    public Almacen(IntSupplier cabe, Runnable alCambiar) {
        this.cabe = cabe;
        this.alCambiar = alCambiar;
    }

    public int total() {
        return total;
    }

    public int cabe() {
        return cabe.getAsInt();
    }

    public int libre() {
        return Math.max(0, cabe() - total);
    }

    public int tipos() {
        return montones.size();
    }

    public ItemStack que(int i) {
        return montones.get(i).que;
    }

    public int cuanto(int i) {
        return montones.get(i).cuanto;
    }

    /** ¿Es la cosa tal cual, sin nombre, ni daño, ni encantamientos? */
    public static boolean normal(ItemStack s) {
        return s.getComponentsPatch().isEmpty();
    }

    /** Cuántos hay de esos, sin contar los que tienen algo especial. */
    public int cuenta(Item i) {
        for (Monton m : montones)
            if (m.que.is(i) && normal(m.que))
                return m.cuanto;
        return 0;
    }

    /** Guarda lo que quepa y devuelve lo que sobra. */
    public ItemStack mete(ItemStack s, boolean prueba) {
        if (s.isEmpty())
            return ItemStack.EMPTY;
        Monton m = null;
        for (Monton x : montones)
            if (ItemStack.isSameItemSameComponents(x.que, s)) {
                m = x;
                break;
            }
        int n = m == null && montones.size() >= TIPOS ? 0 : Math.min(libre(), s.getCount());
        if (n > 0 && !prueba) {
            if (m == null)
                montones.add(new Monton(s.copyWithCount(1), n));
            else
                m.cuanto += n;
            total += n;
            alCambiar.run();
        }
        return n == s.getCount() ? ItemStack.EMPTY : s.copyWithCount(s.getCount() - n);
    }

    /** Saca del primer montón que valga, hasta ese número (que puede ser más de una pila). */
    public ItemStack saca(Predicate<ItemStack> vale, int n, boolean prueba) {
        for (int i = 0; i < montones.size(); i++)
            if (vale.test(montones.get(i).que))
                return sacaDe(i, n, prueba);
        return ItemStack.EMPTY;
    }

    private ItemStack sacaDe(int i, int n, boolean prueba) {
        Monton m = montones.get(i);
        int q = Math.min(n, m.cuanto);
        if (q <= 0)
            return ItemStack.EMPTY;
        ItemStack s = m.que.copyWithCount(q);
        if (!prueba) {
            m.cuanto -= q;
            total -= q;
            if (m.cuanto <= 0)
                montones.remove(i);
            alCambiar.run();
        }
        return s;
    }

    // ------------------------------------------------------------------ para los tubos

    @Override
    public int getSlots() {
        return montones.size() + 1;
    }

    @Override
    public ItemStack getStackInSlot(int i) {
        if (i < 0 || i >= montones.size())
            return ItemStack.EMPTY;
        Monton m = montones.get(i);
        return m.que.copyWithCount(Math.min(m.cuanto, m.que.getMaxStackSize()));
    }

    @Override
    public ItemStack insertItem(int i, ItemStack s, boolean prueba) {
        return mete(s, prueba);
    }

    @Override
    public ItemStack extractItem(int i, int n, boolean prueba) {
        return i < 0 || i >= montones.size() ? ItemStack.EMPTY : sacaDe(i, Math.min(n, montones.get(i).que.getMaxStackSize()), prueba);
    }

    @Override
    public int getSlotLimit(int i) {
        return Item.ABSOLUTE_MAX_STACK_SIZE;
    }

    @Override
    public boolean isItemValid(int i, ItemStack s) {
        return true;
    }

    // ------------------------------------------------------------------ guardar

    public ListTag guardar(HolderLookup.Provider r) {
        ListTag l = new ListTag();
        for (Monton m : montones) {
            CompoundTag t = new CompoundTag();
            t.put("Que", m.que.save(r));
            t.putInt("N", m.cuanto);
            l.add(t);
        }
        return l;
    }

    public void leer(HolderLookup.Provider r, ListTag l) {
        montones.clear();
        total = 0;
        for (Tag x : l)
            if (x instanceof CompoundTag t)
                ItemStack.parse(r, t.getCompound("Que")).ifPresent(s -> {
                    montones.add(new Monton(s.copyWithCount(1), t.getInt("N")));
                    total += t.getInt("N");
                });
    }
}
