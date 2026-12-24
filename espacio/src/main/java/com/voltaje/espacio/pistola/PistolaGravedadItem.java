package com.voltaje.espacio.pistola;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/**
 * Pistola de gravedad, hecha con el corazón de la reina: mantén clic derecho para coger un bicho, un objeto o un bloque y llevarlo
 * por el aire, y con clic izquierdo sale disparado.
 */
public class PistolaGravedadItem extends Item implements ObjetoConEnergia {

    /** Lo que gasta en cada tick de llevar algo, y cada disparo. */
    public static final int LLEVAR = 40, LANZAR = 2_000;

    public PistolaGravedadItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 400_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (ObjetoConEnergia.energia(s) < LLEVAR && !p.isCreative()) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal("La pistola no tiene energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(s);
        }
        p.startUsingItem(mano);
        return InteractionResultHolder.consume(s);
    }

    @Override
    public void onUseTick(Level level, LivingEntity v, ItemStack s, int queda) {
        if (v instanceof ServerPlayer p)
            Agarre.llevar(p, s);
    }

    @Override
    public void releaseUsing(ItemStack s, Level level, LivingEntity v, int queda) {
        if (v instanceof ServerPlayer p)
            Agarre.soltar(p);
    }

    @Override
    public int getUseDuration(ItemStack s, LivingEntity v) {
        return 72_000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.NONE;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack antes, ItemStack ahora, boolean cambia) {
        return cambia || !antes.is(ahora.getItem());
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return barWidth(s);
    }

    @Override
    public int getBarColor(ItemStack s) {
        return barColor(s);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Mantén clic derecho para coger bichos, objetos y bloques").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Con clic izquierdo salen disparados").withStyle(ChatFormatting.GRAY));
        energyTooltip(s, t);
    }
}
