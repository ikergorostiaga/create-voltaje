package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.foco.CorazonBlock;
import com.voltaje.infeccion.foco.Focos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;

/** El vial mutante: de aquí sale un corazón nuevo. Solo agachado, para que nadie lo haga sin querer. */
public class VialItem extends Item {

    public VialItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        Player p = c.getPlayer();
        BlockPos b = new BlockPlaceContext(c).getClickedPos();
        if (p != null && !p.isSecondaryUseActive()) {
            if (!c.getLevel().isClientSide)
                p.displayClientMessage(Component.literal("Agáchate para soltarlo: la infección se extenderá por todo esto").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        if (!c.getLevel().getBlockState(b).canBeReplaced())
            return InteractionResult.FAIL;
        if (c.getLevel() instanceof ServerLevel l) {
            if (Focos.de(l).cerca(b, 90) != null) {
                if (p != null)
                    p.displayClientMessage(Component.literal("Aquí cerca ya hay un corazón").withStyle(ChatFormatting.GOLD), true);
                return InteractionResult.FAIL;
            }
            l.setBlockAndUpdate(b, InfeccionBlocks.CORAZON.getDefaultState());
            CorazonBlock.despertar(l, b);
            c.getItemInHand().consume(1, p);
        }
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("PELIGRO: hace nacer un Corazón mutante").withStyle(ChatFormatting.RED));
        t.add(Component.literal("La infección se come el terreno, poco a poco,").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("hasta que la cures").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Agachado y clic derecho en el suelo").withStyle(ChatFormatting.GRAY));
    }
}
