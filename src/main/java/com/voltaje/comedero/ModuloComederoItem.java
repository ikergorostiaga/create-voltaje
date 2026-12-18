package com.voltaje.comedero;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.item.ArmaduraElectricaItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Módulo comedero: con el casco eléctrico puesto, clic derecho lo instala en el casco. */
public class ModuloComederoItem extends Item {

    public ModuloComederoItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    public static boolean tiene(ItemStack casco) {
        return casco.getItem() instanceof ArmaduraElectricaItem a && a.getType() == ArmorItem.Type.HELMET
                && casco.getOrDefault(VoltajeComponents.COMEDERO.get(), false);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack casco = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(casco.getItem() instanceof ArmaduraElectricaItem a) || a.getType() != ArmorItem.Type.HELMET) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Ponte el casco eléctrico para instalarlo").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (tiene(casco)) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Tu casco ya tiene el módulo comedero").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            casco.set(VoltajeComponents.COMEDERO.get(), true);
            if (!player.isCreative())
                stack.shrink(1);
            player.displayClientMessage(Component.literal("Módulo comedero instalado: comerás solo de la mochila").withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Con el casco eléctrico puesto, clic derecho para instalarlo").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Te da de comer cuando tienes hambre: primero de la mochila").withStyle(ChatFormatting.DARK_GRAY));
    }
}
