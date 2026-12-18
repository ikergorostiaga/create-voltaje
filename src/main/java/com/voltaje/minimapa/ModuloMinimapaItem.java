package com.voltaje.minimapa;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ArmaduraElectricaItem;
import com.voltaje.item.ObjetoConEnergia;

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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Módulo minimapa: con el casco eléctrico puesto, clic derecho lo instala. Desde entonces ves un minimapa en la esquina
 * de la pantalla mientras el casco tenga energía.
 */
@EventBusSubscriber(modid = com.voltaje.Voltaje.MOD_ID)
public class ModuloMinimapaItem extends Item {

    public ModuloMinimapaItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    public static boolean tiene(ItemStack casco) {
        return casco.getItem() instanceof ArmaduraElectricaItem a && a.getType() == ArmorItem.Type.HELMET
                && casco.getOrDefault(VoltajeComponents.MINIMAPA.get(), false);
    }

    /** Si ese jugador ve el minimapa ahora (casco con módulo y con energía). */
    public static boolean activo(Player p) {
        ItemStack casco = p.getItemBySlot(EquipmentSlot.HEAD);
        return tiene(casco) && (p.isCreative() || ObjetoConEnergia.energia(casco) > 0);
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
                player.displayClientMessage(Component.literal("Tu casco ya tiene el minimapa").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            casco.set(VoltajeComponents.MINIMAPA.get(), true);
            if (!player.isCreative())
                stack.shrink(1);
            player.displayClientMessage(Component.literal("Minimapa instalado en el casco").withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Con el casco eléctrico puesto, clic derecho para instalarlo").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Un minimapa en la esquina de la pantalla (" + VoltajeConfig.get(VoltajeConfig.MINIMAPA_FE)
                + " FE/s del casco)").withStyle(ChatFormatting.DARK_GRAY));
    }

    /** Gasta la energía del casco mientras se ve el minimapa. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide || p.tickCount % 20 != 0 || p.isCreative())
            return;
        ItemStack casco = p.getItemBySlot(EquipmentSlot.HEAD);
        if (!tiene(casco))
            return;
        int e = ObjetoConEnergia.energia(casco);
        if (e > 0)
            ObjetoConEnergia.setEnergia(casco, Math.max(0, e - VoltajeConfig.get(VoltajeConfig.MINIMAPA_FE)));
    }
}
