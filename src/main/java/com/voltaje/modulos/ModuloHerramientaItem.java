package com.voltaje.modulos;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.MultiherramientaItem;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.item.TaladroItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Módulos para el taladro eléctrico y la multiherramienta. Se instalan cogiendo el módulo con el ratón y haciendo
 * clic derecho sobre la herramienta en el inventario (o con la herramienta en la otra mano y clic derecho).
 * <ul>
 * <li>Fundidor: lo que pica sale ya fundido (hierro en lingotes, arena en cristal...).</li>
 * <li>Selector: la herramienta pasa a tener Toque de seda o Fortuna III; agachado + clic derecho al aire cambia.</li>
 * </ul>
 */
@EventBusSubscriber(modid = com.voltaje.Voltaje.MOD_ID)
public class ModuloHerramientaItem extends Item {

    public final boolean fundidor;

    public ModuloHerramientaItem(Properties properties, boolean fundidor) {
        super(properties.stacksTo(16));
        this.fundidor = fundidor;
    }

    public static boolean esHerramienta(ItemStack s) {
        return s.getItem() instanceof TaladroItem || s.getItem() instanceof MultiherramientaItem;
    }

    public static boolean tieneFundidor(ItemStack s) {
        return s.getOrDefault(VoltajeComponents.FUNDIDOR.get(), false);
    }

    public static int selector(ItemStack s) {
        return s.getOrDefault(VoltajeComponents.SELECTOR.get(), 0);
    }

    /** Pone Toque de seda (1) o Fortuna III (2) y quita el otro. */
    public static void aplicar(ItemStack herramienta, int modo, RegistryAccess ra) {
        herramienta.set(VoltajeComponents.SELECTOR.get(), modo);
        var reg = ra.lookupOrThrow(Registries.ENCHANTMENT);
        Holder<Enchantment> seda = reg.getOrThrow(Enchantments.SILK_TOUCH);
        Holder<Enchantment> fortuna = reg.getOrThrow(Enchantments.FORTUNE);
        EnchantmentHelper.updateEnchantments(herramienta, m -> {
            m.removeIf(h -> h.is(Enchantments.SILK_TOUCH) || h.is(Enchantments.FORTUNE));
            if (modo == 1)
                m.set(seda, 1);
            else if (modo == 2)
                m.set(fortuna, 3);
        });
    }

    public static String nombreModo(int modo) {
        return modo == 1 ? "Toque de seda" : modo == 2 ? "Fortuna III" : "";
    }

    /** Instala el módulo en esa herramienta. Devuelve el mensaje, o null si no se puede. */
    private Component instalar(ItemStack herramienta, Player player) {
        if (!esHerramienta(herramienta))
            return null;
        if (fundidor) {
            if (tieneFundidor(herramienta))
                return Component.literal("Ya tiene el módulo fundidor").withStyle(ChatFormatting.YELLOW);
            herramienta.set(VoltajeComponents.FUNDIDOR.get(), true);
            return Component.literal("Módulo fundidor instalado: lo que piques saldrá fundido").withStyle(ChatFormatting.GREEN);
        }
        if (selector(herramienta) != 0)
            return Component.literal("Ya tiene el módulo selector").withStyle(ChatFormatting.YELLOW);
        aplicar(herramienta, 1, player.level().registryAccess());
        return Component.literal("Módulo selector instalado: agachado + clic derecho al aire cambia entre seda y fortuna")
                .withStyle(ChatFormatting.GREEN);
    }

    private static boolean yaPuesto(Component msg) {
        return msg.getStyle().getColor() != null && msg.getStyle().getColor().getValue() == ChatFormatting.YELLOW.getColor();
    }

    /** Con el módulo en el ratón, clic derecho sobre la herramienta. */
    @Override
    public boolean overrideStackedOnOther(ItemStack modulo, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY)
            return false;
        ItemStack herramienta = slot.getItem();
        Component msg = instalar(herramienta, player);
        if (msg == null)
            return false;
        if (!yaPuesto(msg)) {
            modulo.shrink(1);
            slot.setChanged();
            player.playSound(SoundEvents.SMITHING_TABLE_USE, 0.6f, 1.4f);
        }
        if (!player.level().isClientSide)
            player.displayClientMessage(msg, true);
        return true;
    }

    /** Con la herramienta en la otra mano. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack modulo = player.getItemInHand(hand);
        ItemStack otra = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!esHerramienta(otra)) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Pon el taladro o la multiherramienta en la otra mano").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(modulo);
        }
        if (!level.isClientSide) {
            Component msg = instalar(otra, player);
            if (!yaPuesto(msg)) {
                if (!player.isCreative())
                    modulo.shrink(1);
                level.playSound(null, player.blockPosition(), SoundEvents.SMITHING_TABLE_USE, SoundSource.PLAYERS, 0.6f, 1.4f);
            }
            player.displayClientMessage(msg, true);
        }
        return InteractionResultHolder.sidedSuccess(modulo, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(fundidor ? "El taladro o la multiherramienta funden lo que pican"
                : "Toque de seda o Fortuna III, a elegir").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Con el módulo en el ratón, clic derecho sobre la herramienta").withStyle(ChatFormatting.DARK_GRAY));
    }

    /** Tooltip de las herramientas con módulos. */
    public static void lineas(ItemStack herramienta, List<Component> tooltip) {
        if (tieneFundidor(herramienta))
            tooltip.add(Component.literal("Módulo fundidor").withStyle(ChatFormatting.GOLD));
        int m = selector(herramienta);
        if (m != 0)
            tooltip.add(Component.literal("Módulo selector: " + nombreModo(m)).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    /** Lo que pica con el módulo fundidor sale fundido. */
    @SubscribeEvent
    public static void onDrops(BlockDropsEvent event) {
        ItemStack herramienta = event.getTool();
        if (herramienta.isEmpty() || !tieneFundidor(herramienta))
            return;
        ServerLevel level = event.getLevel();
        int fe = VoltajeConfig.get(VoltajeConfig.FUNDIDOR_FE);
        boolean alguno = false;
        for (ItemEntity e : event.getDrops()) {
            ItemStack s = e.getItem();
            var r = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(s.copyWithCount(1)), level);
            if (r.isEmpty())
                continue;
            int energia = ObjetoConEnergia.energia(herramienta);
            int coste = fe * s.getCount();
            if (energia < coste)
                break;
            ObjetoConEnergia.setEnergia(herramienta, energia - coste);
            ItemStack res = r.get().value().getResultItem(level.registryAccess());
            e.setItem(res.copyWithCount(Math.min(res.getMaxStackSize(), res.getCount() * s.getCount())));
            alguno = true;
        }
        if (alguno)
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME, event.getPos().getX() + 0.5,
                    event.getPos().getY() + 0.5, event.getPos().getZ() + 0.5, 6, 0.25, 0.25, 0.25, 0.01);
    }
}
