package com.voltaje.infeccion.cura;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** La máscara de gas: las esporas no pasan, y el filtro se va gastando. Se arregla con carbón. */
public class MascaraItem extends Item implements Equipable {

    public MascaraItem(Properties p) {
        super(p.durability(900));
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public Holder<SoundEvent> getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand mano) {
        return swapWithEquipmentSlot(this, l, p, mano);
    }

    @Override
    public boolean isValidRepairItem(ItemStack s, ItemStack con) {
        return con.is(Items.CHARCOAL) || con.is(Items.COAL);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Filtro: " + (s.getMaxDamage() - s.getDamageValue()) * 100 / s.getMaxDamage() + " %").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Puesta en la cabeza, las esporas no te hacen nada").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("El filtro se cambia con carbón en un yunque").withStyle(ChatFormatting.GRAY));
    }
}
