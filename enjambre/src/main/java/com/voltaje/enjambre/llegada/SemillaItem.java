package com.voltaje.enjambre.llegada;

import java.util.List;

import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Evolucion;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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

/** La semilla: convierte a un humano en enjambre, en un mundo ya empezado. A un enjambre le devuelve su cuerpo de antes. */
public class SemillaItem extends Item {

    public SemillaItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        return ItemUtils.startUsingInstantly(l, p, h);
    }

    @Override
    public int getUseDuration(ItemStack s, LivingEntity e) {
        return 40;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.BOW;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level l, LivingEntity e) {
        if (!(e instanceof ServerPlayer p))
            return s;
        Cuerpo c = Cuerpo.de(p);
        if (c.llega != null)
            return s;
        if (c.ser == Cuerpo.ALIEN) {
            Evolucion.humano(p, c);
            Cuerpo.decir(p, "Te dejamos ir. Lo que aprendimos juntos no se olvida");
        } else {
            Evolucion.convertir(p, c);
            c.decir(75, "Ahora somos muchos, y somos tú");
            c.decir(190, "Mantén la R mirando un bloque para absorberlo. Con la C verás en qué podemos convertirnos");
        }
        p.getCooldowns().addCooldown(this, 100);
        return s;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Mantén el clic derecho para convertirte").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("en un enjambre de nanites. Si ya lo eres,").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("te devuelve tu cuerpo humano").withStyle(ChatFormatting.GRAY));
    }
}
