package com.voltaje.espacio.propulsores;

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

/** Los propulsores del traje: con la mochila espacial puesta, clic derecho los monta en ella y ya se puede volar. */
public class PropulsoresItem extends Item {

    public PropulsoresItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano), mochila = p.getItemBySlot(EquipmentSlot.CHEST);
        String pega = !(mochila.getItem() instanceof TrajeEspacialItem) ? "Ponte antes la mochila espacial" : Propulsores.tiene(mochila) ? "La mochila ya lleva propulsores" : null;
        if (pega != null) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        if (!level.isClientSide) {
            mochila.set(EspacioRegistro.PROPULSORES.get(), true);
            if (!p.isCreative())
                s.shrink(1);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.9f, 1.2f);
            p.displayClientMessage(Component.literal("Propulsores montados: carga la mochila y salta dos veces para volar").withStyle(ChatFormatting.GREEN), true);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Con la mochila espacial puesta, clic derecho para montarlos en ella").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Salta dos veces para volar; la mochila se carga como cualquier objeto eléctrico").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Con poca gravedad gastan la cuarta parte").withStyle(ChatFormatting.DARK_GRAY));
    }
}
