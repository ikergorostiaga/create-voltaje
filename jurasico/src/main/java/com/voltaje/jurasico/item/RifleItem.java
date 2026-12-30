package com.voltaje.jurasico.item;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Rifle de dardos: duerme a los dinosaurios y atonta a los demás. Gasta energía y un dardo por disparo. */
public class RifleItem extends Item implements ObjetoConEnergia {

    public static final int CAPACIDAD = 60_000, GASTA = 600;

    public RifleItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 2_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        boolean gratis = p.isCreative();
        ItemStack dardos = ItemStack.EMPTY;
        for (int i = 0; i < p.getInventory().getContainerSize() && dardos.isEmpty(); i++)
            if (p.getInventory().getItem(i).is(JurasicoItems.DARDO.get()))
                dardos = p.getInventory().getItem(i);
        String falta = gratis ? null : ObjetoConEnergia.energia(s) < GASTA ? "Sin energía: cárgalo en un Cargador" : dardos.isEmpty() ? "No te quedan dardos tranquilizantes" : null;
        if (falta != null) {
            if (l.isClientSide)
                p.displayClientMessage(Component.literal(falta).withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        p.getCooldowns().addCooldown(this, 14);
        if (!l.isClientSide) {
            if (!gratis) {
                ObjetoConEnergia.setEnergia(s, ObjetoConEnergia.energia(s) - GASTA);
                dardos.shrink(1);
            }
            DardoEntity d = new DardoEntity(l, p);
            d.shootFromRotation(p, p.getXRot(), p.getYRot(), 0, 3.6f, 0.3f);
            l.addFreshEntity(d);
            l.playSound(null, p.blockPosition(), JurasicoRegistro.SON_DARDO.get(), SoundSource.PLAYERS, 1, 0.95f + l.random.nextFloat() * 0.1f);
        }
        return InteractionResultHolder.sidedSuccess(s, false);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack antes, ItemStack ahora, boolean cambia) {
        return cambia || antes.getItem() != ahora.getItem();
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
        return 0x7CE05A;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        energyTooltip(s, t);
        t.add(Component.literal("Clic derecho: dispara un dardo tranquilizante").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Cuanto más grande, más dardos: de 2 a 9").withStyle(ChatFormatting.GRAY));
    }
}
