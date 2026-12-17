package com.voltaje.gui;

import com.voltaje.VoltajeMenus;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/**
 * La parte "lógica" de una pantalla de máquina: los huecos y los números que se mandan al jugador.
 * La misma clase sirve para el horno, la trituradora, la batería y la bobina Tesla.
 */
public class VoltajeMenu extends AbstractContainerMenu {

    public final TipoGui tipo;
    /** Dónde está la máquina (la pantalla de la batería lo usa para abrir la de caras). */
    public final net.minecraft.core.BlockPos pos;
    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final int machineSlots;
    private final MaquinaConGui maquina;

    /** Constructor del lado del jugador: lee la posición del bloque que manda el servidor. */
    public static VoltajeMenu fromNetwork(TipoGui tipo, int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        return new VoltajeMenu(tipo, id, inv, be);
    }

    public VoltajeMenu(TipoGui tipo, int id, Inventory inv, BlockEntity be) {
        super(VoltajeMenus.get(tipo), id);
        this.tipo = tipo;
        this.pos = be != null ? be.getBlockPos() : net.minecraft.core.BlockPos.ZERO;
        MaquinaConGui maquina = be instanceof MaquinaConGui m ? m : null;
        this.maquina = maquina;
        this.access = be != null && be.getLevel() != null
                ? ContainerLevelAccess.create(be.getLevel(), be.getBlockPos())
                : ContainerLevelAccess.NULL;

        IItemHandlerModifiable items = maquina != null ? maquina.getItemsGui() : new ItemStackHandler(tipo.huecos.size());
        this.machineSlots = tipo.huecos.size();
        for (int i = 0; i < machineSlots; i++) {
            TipoGui.Hueco h = tipo.huecos.get(i);
            if (h.salida())
                addSlot(new SlotItemHandler(items, i, h.x(), h.y()) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return false;
                    }

                    @Override
                    public void onTake(Player player, ItemStack stack) {
                        super.onTake(player, stack);
                        if (maquina != null)
                            maquina.onSalidaRecogida(player);
                    }
                });
            else
                addSlot(new SlotItemHandler(items, i, h.x(), h.y()));
        }

        // Inventario del jugador
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 142));

        // Números que se mandan al jugador. Van partidos en dos mitades porque cada uno solo
        // puede llevar hasta 32.767 y la batería guarda mucho más.
        if (maquina != null && !inv.player.level().isClientSide) {
            this.data = new ContainerData() {
                public int get(int i) {
                    return switch (i) {
                        case 0 -> maquina.getEnergiaGui() & 0xFFFF;
                        case 1 -> maquina.getEnergiaGui() >>> 16;
                        case 2 -> maquina.getCapacidadGui() & 0xFFFF;
                        case 3 -> maquina.getCapacidadGui() >>> 16;
                        case 4 -> maquina.getProgresoGui();
                        case 5 -> maquina.getProgresoMaxGui();
                        case 6 -> maquina.getExtraGui(0);
                        case 7 -> maquina.getExtraGui(1);
                        case 8 -> maquina.getTanqueGui();
                        default -> 0;
                    };
                }

                public void set(int i, int v) {
                }

                public int getCount() {
                    return 9;
                }
            };
        } else {
            this.data = new SimpleContainerData(9);
        }
        addDataSlots(data);
    }

    private int join(int lo, int hi) {
        return (lo & 0xFFFF) | ((hi & 0xFFFF) << 16);
    }

    public int getEnergia() {
        return join(data.get(0), data.get(1));
    }

    public int getCapacidad() {
        return join(data.get(2), data.get(3));
    }

    public int getProgreso() {
        return data.get(4);
    }

    public int getProgresoMax() {
        return data.get(5);
    }

    public int getExtra(int i) {
        return data.get(6 + i);
    }

    public int getTanque() {
        return data.get(8);
    }

    /** Los botones de la pantalla (la mesa de encantar). */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (maquina == null)
            return false;
        maquina.botonGui(player, id);
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, pos) -> player.distanceToSqr(pos.getCenter()) <= 64, true);
    }

    /** Mayúsculas + clic: mueve el objeto entre la máquina y el inventario. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int playerStart = machineSlots, playerEnd = machineSlots + 36;
        if (index < machineSlots) {
            if (!moveItemStackTo(stack, playerStart, playerEnd, true))
                return ItemStack.EMPTY;
            slot.onTake(player, stack);
        } else if (!moveItemStackTo(stack, 0, tipo.rapidas(), false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty())
            slot.setByPlayer(ItemStack.EMPTY);
        else
            slot.setChanged();
        return copy;
    }
}
