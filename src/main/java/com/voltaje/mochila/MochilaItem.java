package com.voltaje.mochila;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;

/**
 * Mochila eléctrica: guarda 27 (o 54, la grande) montones. Se abre con clic derecho o con la tecla B (aunque no la
 * lleves en la mano). Agachado + clic derecho cambia lo que recoge sola del suelo: nada, solo lo que ya lleva dentro,
 * o todo. Recoger gasta un poco de energía.
 */
public class MochilaItem extends Item implements ObjetoConEnergia {

    public static final int NADA = 0, LO_QUE_LLEVA = 1, TODO = 2;
    private static final String[] MODOS = { "No recoge nada", "Recoge lo que ya lleva dentro", "Recoge todo" };

    public final int filas;

    public MochilaItem(Properties properties, int filas) {
        super(properties.stacksTo(1));
        this.filas = filas;
    }

    public int huecos() {
        return filas * 9;
    }

    @Override
    public int getCapacidad() {
        return filas == 6 ? 200_000 : 100_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    public static int modo(ItemStack stack) {
        return stack.getOrDefault(VoltajeComponents.MODO.get(), NADA);
    }

    /** No se puede meter una mochila dentro de otra (ni en cajas de shulker). */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide)
            return InteractionResultHolder.success(stack);
        if (player.isShiftKeyDown()) {
            int m = (modo(stack) + 1) % MODOS.length;
            stack.set(VoltajeComponents.MODO.get(), m);
            player.displayClientMessage(Component.literal("Mochila: " + MODOS[m]).withStyle(m == NADA ? ChatFormatting.GRAY : ChatFormatting.GREEN), true);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5f, 1.2f);
        } else if (player instanceof ServerPlayer sp) {
            MochilaMenu.abrir(sp, hand == InteractionHand.MAIN_HAND ? player.getInventory().selected : 40);
        }
        return InteractionResultHolder.consume(stack);
    }

    /** Lo que lleva dentro (siempre tantos huecos como la mochila). */
    public NonNullList<ItemStack> contenido(ItemStack mochila) {
        NonNullList<ItemStack> l = NonNullList.withSize(huecos(), ItemStack.EMPTY);
        mochila.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(l);
        return l;
    }

    public static void guardar(ItemStack mochila, List<ItemStack> items) {
        mochila.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    /**
     * Mete lo que quepa de {@code stack} (primero junto a lo que ya hay) y devuelve lo que sobra.
     * Con {@code soloLoQueLleva}, solo mete cosas de las que ya haya alguna dentro.
     */
    public ItemStack meter(ItemStack mochila, ItemStack stack, boolean soloLoQueLleva) {
        if (stack.isEmpty() || !stack.getItem().canFitInsideContainerItems())
            return stack;
        NonNullList<ItemStack> l = contenido(mochila);
        boolean tiene = false;
        for (ItemStack s : l)
            if (ItemStack.isSameItemSameComponents(s, stack)) {
                tiene = true;
                break;
            }
        if (soloLoQueLleva && !tiene)
            return stack;
        ItemStack resto = stack.copy();
        for (int i = 0; i < l.size() && !resto.isEmpty(); i++) {
            ItemStack s = l.get(i);
            if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, resto) && s.getCount() < s.getMaxStackSize()) {
                int n = Math.min(resto.getCount(), s.getMaxStackSize() - s.getCount());
                s.grow(n);
                resto.shrink(n);
            }
        }
        for (int i = 0; i < l.size() && !resto.isEmpty(); i++)
            if (l.get(i).isEmpty()) {
                l.set(i, resto.copy());
                resto = ItemStack.EMPTY;
            }
        if (resto.getCount() != stack.getCount())
            guardar(mochila, l);
        return resto;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return barWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return barColor(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int ocupados = 0;
        for (ItemStack s : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems())
            if (!s.isEmpty())
                ocupados++;
        tooltip.add(Component.literal("Huecos usados: " + ocupados + " / " + huecos()).withStyle(ChatFormatting.GRAY));
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal(MODOS[Math.floorMod(modo(stack), MODOS.length)])
                .withStyle(modo(stack) == NADA ? ChatFormatting.DARK_GRAY : ChatFormatting.GREEN));
        tooltip.add(Component.literal("Clic derecho o tecla B: abrir. Agachado + clic derecho: qué recoge sola")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
