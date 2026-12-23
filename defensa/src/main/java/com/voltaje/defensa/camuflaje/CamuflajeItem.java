package com.voltaje.defensa.camuflaje;

import java.util.List;

import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Las cuatro piezas del traje de camuflaje. Protege poco: lo suyo es que no te vean. */
public class CamuflajeItem extends ArmorItem {

    public CamuflajeItem(ArmorItem.Type tipo, Properties p) {
        super(DefensaRegistro.CAMUFLAJE, tipo, p.stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Con las cuatro piezas, los enemigos no te ven").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Agachado te vuelves invisible del todo").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Si disparas o pegas, te descubren unos segundos").withStyle(ChatFormatting.DARK_GRAY));
    }

    /** La chaqueta lleva la batería de todo el traje. */
    public static class Chaqueta extends CamuflajeItem implements ObjetoConEnergia {

        public Chaqueta(ArmorItem.Type tipo, Properties p) {
            super(tipo, p);
        }

        @Override
        public int getCapacidad() {
            return 200_000;
        }

        @Override
        public int getMaxTransferencia() {
            return 5_000;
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
            energyTooltip(stack, tooltip);
            super.appendHoverText(stack, context, tooltip, flag);
        }
    }
}
