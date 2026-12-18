package com.voltaje.red;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.VoltajeMenus;

import it.unimi.dsi.fastutil.objects.Object2LongMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * La pantalla de la terminal: lo que hay en la red (se manda al jugador cada medio segundo si cambia), una mesa de
 * crafteo 3x3 que se rellena sola desde la red, y el inventario del jugador.
 * Huecos: 0 = resultado, 1-9 = mesa de crafteo, 10-45 = inventario.
 */
public class RedMenu extends AbstractContainerMenu {

    public static final int RESULTADO = 0, MESA = 1, INVENTARIO = 10;

    /** Una línea de la lista: un tipo de objeto y cuántos hay en toda la red. */
    public record Entrada(ItemStack tipo, int cantidad) {
    }

    public final BlockPos pos;
    public final boolean remoto;
    private final Player player;
    private final ResourceKey<Level> dimension;
    private final TransientCraftingContainer mesa;
    private final ResultContainer resultado = new ResultContainer();
    private int timer = 0;
    private int ultimoHash = 0;

    // Lo que ve el jugador (lo rellena RedContenidoPayload)
    public List<Entrada> lista = new ArrayList<>();
    public boolean encendida = true;
    public int version = 0;
    /** El último aviso del autocrafteo y hasta cuándo se enseña. */
    public Component aviso = Component.empty();
    public long avisoHasta = 0;

    public static void abrir(ServerPlayer player, TerminalRedBlockEntity terminal, boolean remoto) {
        BlockPos pos = terminal.getBlockPos();
        ResourceKey<Level> dim = terminal.getLevel().dimension();
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new RedMenu(id, inv, pos, remoto, dim),
                Component.translatable(terminal.getBlockState().getBlock().getDescriptionId())), buf -> {
                    buf.writeBlockPos(pos);
                    buf.writeBoolean(remoto);
                });
    }

    public static RedMenu fromNetwork(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        return new RedMenu(id, inv, buf.readBlockPos(), buf.readBoolean(), inv.player.level().dimension());
    }

    public RedMenu(int id, Inventory inv, BlockPos pos, boolean remoto, ResourceKey<Level> dimension) {
        super(VoltajeMenus.RED.get(), id);
        this.pos = pos;
        this.remoto = remoto;
        this.player = inv.player;
        this.dimension = dimension;
        this.mesa = new TransientCraftingContainer(this, 3, 3);
        addSlot(new HuecoResultado(inv.player, 124, 132));
        for (int r = 0; r < 3; r++)
            for (int c = 0; c < 3; c++)
                addSlot(new Slot(mesa, c + r * 3, 30 + c * 18, 114 + r * 18));
        for (int row = 0; row < 3; row++)
            for (int col = 0; col < 9; col++)
                addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 174 + row * 18));
        for (int col = 0; col < 9; col++)
            addSlot(new Slot(inv, col, 8 + col * 18, 232));
    }

    /** La terminal (solo en el servidor). */
    public TerminalRedBlockEntity terminal() {
        if (!(player instanceof ServerPlayer sp))
            return null;
        ServerLevel l = sp.server.getLevel(dimension);
        if (l == null || !l.isLoaded(pos))
            return null;
        return l.getBlockEntity(pos) instanceof TerminalRedBlockEntity t ? t : null;
    }

    /** La terminal si tiene energía (solo en el servidor). */
    public TerminalRedBlockEntity terminalEncendida() {
        TerminalRedBlockEntity t = terminal();
        return t != null && t.encendida() ? t : null;
    }

    @Override
    public boolean stillValid(Player player) {
        if (player.level().isClientSide)
            return true;
        if (terminal() == null)
            return false;
        return remoto || (player.level().dimension() == dimension && player.distanceToSqr(pos.getCenter()) <= 64);
    }

    // ------------------------------------------------------------------ lista para el jugador

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (!(player instanceof ServerPlayer sp) || ++timer < 10)
            return;
        timer = 0;
        mandarLista(sp, false);
    }

    /** Manda la lista al jugador (si ha cambiado desde la última vez, o siempre con {@code forzar}). */
    public void mandarLista(ServerPlayer sp, boolean forzar) {
        TerminalRedBlockEntity t = terminal();
        List<ItemStack> tipos = new ArrayList<>();
        List<Integer> cantidades = new ArrayList<>();
        boolean on = t != null && t.encendida();
        if (on)
            for (Object2LongMap.Entry<ItemStack> e : t.contenido().object2LongEntrySet()) {
                tipos.add(e.getKey());
                cantidades.add((int) Math.min(Integer.MAX_VALUE, e.getLongValue()));
            }
        int h = on ? 1 : 0;
        for (int i = 0; i < tipos.size(); i++)
            h = h * 31 + ItemStack.hashItemAndComponents(tipos.get(i)) * 17 + cantidades.get(i);
        if (!forzar && h == ultimoHash)
            return;
        ultimoHash = h;
        PacketDistributor.sendToPlayer(sp, new RedContenidoPayload(containerId, on, tipos, cantidades));
    }

    /** Llega la lista del servidor (en el juego del jugador). */
    public void recibir(RedContenidoPayload msg) {
        List<Entrada> l = new ArrayList<>();
        for (int i = 0; i < msg.tipos().size() && i < msg.cantidades().size(); i++)
            l.add(new Entrada(msg.tipos().get(i), msg.cantidades().get(i)));
        lista = l;
        encendida = msg.encendida();
        version++;
    }

    // ------------------------------------------------------------------ crafteo

    @Override
    public void slotsChanged(Container container) {
        if (container == mesa && player instanceof ServerPlayer sp) {
            Level level = sp.level();
            CraftingInput input = mesa.asCraftInput();
            ItemStack sale = ItemStack.EMPTY;
            var receta = sp.server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
            if (receta.isPresent()) {
                RecipeHolder<CraftingRecipe> r = receta.get();
                if (resultado.setRecipeUsed(level, sp, r)) {
                    ItemStack s = r.value().assemble(input, level.registryAccess());
                    if (s.isItemEnabled(level.enabledFeatures()))
                        sale = s;
                }
            }
            resultado.setItem(0, sale);
        }
        super.slotsChanged(container);
    }

    /** El hueco del resultado: al coger lo crafteado, vuelve a poner en la mesa los ingredientes desde la red. */
    private class HuecoResultado extends ResultSlot {
        HuecoResultado(Player player, int x, int y) {
            super(player, mesa, resultado, 0, x, y);
        }

        @Override
        public void onTake(Player p, ItemStack stack) {
            ItemStack[] antes = new ItemStack[9];
            for (int i = 0; i < 9; i++)
                antes[i] = mesa.getItem(i).copy();
            super.onTake(p, stack);
            if (p.level().isClientSide)
                return;
            TerminalRedBlockEntity t = terminalEncendida();
            if (t == null)
                return;
            for (int i = 0; i < 9; i++) {
                if (antes[i].isEmpty())
                    continue;
                ItemStack ahora = mesa.getItem(i);
                if (ahora.isEmpty()) {
                    ItemStack s = t.sacar(antes[i], 1);
                    if (!s.isEmpty())
                        mesa.setItem(i, s);
                } else if (ItemStack.isSameItemSameComponents(ahora, antes[i]) && ahora.getCount() < antes[i].getCount()) {
                    ItemStack s = t.sacar(antes[i], antes[i].getCount() - ahora.getCount());
                    if (!s.isEmpty())
                        ahora.grow(s.getCount());
                }
            }
            slotsChanged(mesa);
        }
    }

    /** Devuelve a la red lo que hay en la mesa de crafteo (o al inventario si no cabe). */
    public void vaciarMesa(Player p) {
        TerminalRedBlockEntity t = terminalEncendida();
        for (int i = 0; i < 9; i++) {
            ItemStack s = mesa.removeItemNoUpdate(i);
            if (s.isEmpty())
                continue;
            if (t != null)
                s = t.meter(s);
            if (!s.isEmpty())
                p.getInventory().placeItemBackInInventory(s);
        }
        slotsChanged(mesa);
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        if (!p.level().isClientSide)
            vaciarMesa(p);
    }

    // ------------------------------------------------------------------ mayúsculas + clic

    @Override
    public ItemStack quickMoveStack(Player p, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem())
            return ItemStack.EMPTY;
        if (index == RESULTADO) {
            // Craftea todo lo que se pueda (como mucho 64 veces) y lo manda al inventario
            ItemStack primero = slot.getItem().copy();
            for (int n = 0; n < 64 && slot.hasItem(); n++) {
                ItemStack s = slot.getItem();
                if (!ItemStack.isSameItemSameComponents(s, primero))
                    break;
                if (p.getInventory().getFreeSlot() < 0 && p.getInventory().getSlotWithRemainingSpace(s) < 0)
                    break;
                ItemStack hecho = slot.remove(s.getCount());
                slot.onTake(p, hecho);
                if (!p.getInventory().add(hecho))
                    p.drop(hecho, false);
            }
            return ItemStack.EMPTY;
        }
        if (index < INVENTARIO) {
            ItemStack s = slot.getItem();
            if (!moveItemStackTo(s, INVENTARIO, INVENTARIO + 36, true))
                return ItemStack.EMPTY;
            slot.setChanged();
            return ItemStack.EMPTY;
        }
        // Del inventario a la red
        if (p.level().isClientSide)
            return ItemStack.EMPTY;
        TerminalRedBlockEntity t = terminalEncendida();
        if (t == null)
            return ItemStack.EMPTY;
        slot.setByPlayer(t.meter(slot.getItem()));
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != resultado && super.canTakeItemForPickAll(stack, slot);
    }
}
