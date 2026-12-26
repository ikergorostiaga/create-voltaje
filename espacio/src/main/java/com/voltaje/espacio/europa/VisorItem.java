package com.voltaje.espacio.europa;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.oxigeno.TrajeEspacialItem;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** El visor abisal: con el casco espacial puesto, clic derecho lo monta en él. Se ve debajo del agua y se aguanta cualquier presión. */
public class VisorItem extends Item {

    public VisorItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano), casco = p.getItemBySlot(EquipmentSlot.HEAD);
        String pega = !(casco.getItem() instanceof TrajeEspacialItem) ? "Ponte antes el casco espacial" : Presion.visor(casco) ? "El casco ya lleva el visor" : null;
        if (pega != null) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        if (!level.isClientSide) {
            casco.set(EspacioRegistro.VISOR.get(), true);
            if (!p.isCreative())
                s.shrink(1);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.9f, 1.2f);
            p.displayClientMessage(Component.literal("Visor montado: ahora aguantas cualquier presión y ves debajo del agua").withStyle(ChatFormatting.GREEN), true);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Con el casco espacial puesto, clic derecho para montarlo en él").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Se ve debajo del agua y se aguanta cualquier presión (con el traje entero)").withStyle(ChatFormatting.DARK_GRAY));
    }
}
