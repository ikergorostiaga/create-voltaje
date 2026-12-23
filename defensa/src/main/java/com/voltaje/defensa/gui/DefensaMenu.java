package com.voltaje.defensa.gui;

import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.gui.MaquinaConGui;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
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

/** La parte "lógica" de las pantallas de las torretas y la fábrica: los huecos y los números que ve el jugador. */
public class DefensaMenu extends AbstractContainerMenu {

    /** Cuántos números extra ({@link MaquinaConGui#getExtraGui}) se mandan. */
    private static final int EXTRAS = 8;
    private static final int FIJOS = 7;

    public final TipoDefensa tipo;
    public final BlockPos pos;
    private final ContainerData data;
    private final ContainerLevelAccess access;
    private final MaquinaConGui maquina;

    public static DefensaMenu fromNetwork(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        TipoDefensa tipo = buf.readEnum(TipoDefensa.class);
        BlockEntity be = inv.player.level().getBlockEntity(buf.readBlockPos());
        return new DefensaMenu(tipo, id, inv, be);
    }

    /** Abre la pantalla (solo en el servidor; el juego la manda al jugador). */
    public static void abrir(Player player, BlockEntity be, TipoDefensa tipo) {
        if (player instanceof ServerPlayer sp && be != null)
            sp.openMenu(new SimpleMenuProvider((id, inv, p) -> new DefensaMenu(tipo, id, inv, be),
                    Component.translatable(be.getBlockState().getBlock().getDescriptionId())), buf -> {
                        buf.writeEnum(tipo);
                        buf.writeBlockPos(be.getBlockPos());
                    });
    }

    public DefensaMenu(TipoDefensa tipo, int id, Inventory inv, BlockEntity be) {
        super(DefensaRegistro.MENU.get(), id);
        this.tipo = tipo;
        this.pos = be != null ? be.getBlockPos() : BlockPos.ZERO;
        MaquinaConGui m = be instanceof MaquinaConGui x ? x : null;
        this.maquina = m;
        this.access = be != null && be.getLevel() != null ? ContainerLevelAccess.create(be.getLevel(), be.getBlockPos())
                : ContainerLevelAccess.NULL;

        IItemHandlerModifiable items = m != null ? m.getItemsGui() : new ItemStackHandler(tipo.huecos.size());
        for (int i = 0; i < tipo.huecos.size(); i++) {
            TipoDefensa.Hueco h = tipo.huecos.get(i);
            addSlot(new SlotItemHandler(items, i, h.x(), h.y()) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return !h.salida() && super.mayPlace(stack);
                }
            });
        }
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 142));

        // Cada número solo puede llevar 16 bits: la energía va partida en dos
        if (m != null && !inv.player.level().isClientSide) {
            this.data = new ContainerData() {
                @Override
                public int get(int i) {
                    return switch (i) {
                        case 0 -> m.getEnergiaGui() & 0xFFFF;
                        case 1 -> m.getEnergiaGui() >>> 16;
                        case 2 -> m.getCapacidadGui() & 0xFFFF;
                        case 3 -> m.getCapacidadGui() >>> 16;
                        case 4 -> m.getProgresoGui();
                        case 5 -> m.getProgresoMaxGui();
                        case 6 -> m.getTanqueGui();
                        default -> m.getExtraGui(i - FIJOS);
                    };
                }

                @Override
                public void set(int i, int v) {
                }

                @Override
                public int getCount() {
                    return FIJOS + EXTRAS;
                }
            };
        } else {
            this.data = new SimpleContainerData(FIJOS + EXTRAS);
        }
        addDataSlots(data);
    }

    private static int join(int lo, int hi) {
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

    public int getTanque() {
        return data.get(6);
    }

    public int getExtra(int i) {
        return data.get(FIJOS + i);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (maquina == null)
            return false;
        maquina.botonGui(player, id);
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return access.evaluate((level, p) -> level.getBlockEntity(p) instanceof MaquinaConGui
                && player.distanceToSqr(p.getCenter()) <= 64, true);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copia = stack.copy();
        int n = tipo.huecos.size();
        if (index < n) {
            if (!moveItemStackTo(stack, n, n + 36, true))
                return ItemStack.EMPTY;
        } else if (tipo.entradas() == 0 || !moveItemStackTo(stack, 0, tipo.entradas(), false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty())
            slot.setByPlayer(ItemStack.EMPTY);
        else
            slot.setChanged();
        return copia;
    }
}
