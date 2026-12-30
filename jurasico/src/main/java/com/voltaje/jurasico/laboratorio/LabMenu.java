package com.voltaje.jurasico.laboratorio;

import org.jetbrains.annotations.Nullable;

import com.voltaje.jurasico.JurasicoRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/** El menú de las tres máquinas del laboratorio: los huecos los dice cada una. */
public class LabMenu extends AbstractContainerMenu {

    public static final int ANCHO = 236, X = 37, Y = 128;

    public final BlockPos pos;
    private final Player player;
    private final int suyos;

    public LabMenu(int id, Inventory inv, @Nullable MaquinaJurasica m) {
        super(JurasicoRegistro.MENU_LAB.get(), id);
        this.pos = m == null ? BlockPos.ZERO : m.getBlockPos();
        this.player = inv.player;
        this.suyos = m == null ? 0 : m.huecos().size();
        for (int i = 0; i < suyos; i++) {
            MaquinaJurasica.Hueco h = m.huecos().get(i);
            addSlot(new SlotItemHandler(m.getItemsGui(), i, h.x(), h.y()) {
                @Override
                public boolean mayPlace(ItemStack s) {
                    return !h.salida() && super.mayPlace(s);
                }
            });
        }
        for (int f = 0; f < 3; f++)
            for (int c = 0; c < 9; c++)
                addSlot(new Slot(inv, c + f * 9 + 9, X + c * 18, Y + f * 18));
        for (int c = 0; c < 9; c++)
            addSlot(new Slot(inv, c, X + c * 18, Y + 58));
    }

    public static LabMenu deRed(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new LabMenu(id, inv, inv.player.level().getBlockEntity(buf.readBlockPos()) instanceof MaquinaJurasica m ? m : null);
    }

    @Nullable
    public MaquinaJurasica maquina() {
        return player.level().getBlockEntity(pos) instanceof MaquinaJurasica m ? m : null;
    }

    @Override
    public boolean stillValid(Player p) {
        return maquina() != null && p.distanceToSqr(pos.getCenter()) < 100;
    }

    @Override
    public boolean clickMenuButton(Player p, int id) {
        MaquinaJurasica m = maquina();
        if (m == null)
            return false;
        m.boton(p, id);
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int i) {
        Slot h = slots.get(i);
        if (!h.hasItem())
            return ItemStack.EMPTY;
        ItemStack s = h.getItem(), antes = s.copy();
        if (!(i < suyos ? moveItemStackTo(s, suyos, suyos + 36, true) : moveItemStackTo(s, 0, suyos, false)))
            return ItemStack.EMPTY;
        h.setByPlayer(s.isEmpty() ? ItemStack.EMPTY : s);
        return antes;
    }
}
