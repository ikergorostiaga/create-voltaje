package com.voltaje.cromo.item;

import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Psicosis;
import com.voltaje.cromo.red.EfectoPayload;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Una dosis que calma la ciberpsicosis: durante un rato, la cabeza va como si no llevaras cromo. */
public class InhibidorItem extends Item {

    public InhibidorItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        Cuerpo c = Cuerpo.si(p);
        if (c == null || c.vacio()) {
            if (level.isClientSide)
                p.displayClientMessage(Component.literal("No llevas ningún implante: no te hace falta").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(p.getItemInHand(mano));
        }
        return ItemUtils.startUsingInstantly(level, p, mano);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level level, LivingEntity quien) {
        if (level instanceof ServerLevel) {
            inyectar(quien);
            s.consume(1, quien);
        }
        return s;
    }

    public static void inyectar(LivingEntity quien) {
        Cuerpo c = Cuerpo.de(quien);
        c.inhibidor = Psicosis.INHIBIDOR;
        c.avisar();
        quien.level().playSound(null, quien.blockPosition(), CromoRegistro.SON_INHIBIDOR.get(), SoundSource.PLAYERS, 0.8f, 1);
        EfectoPayload.enviar(quien, EfectoPayload.INHIBIDOR, 0);
    }

    @Override
    public int getUseDuration(ItemStack s, LivingEntity quien) {
        return 20;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.BOW;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Calma la ciberpsicosis durante " + Psicosis.INHIBIDOR / 1200 + " minutos").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Clic derecho para pinchártelo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
