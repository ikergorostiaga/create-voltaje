package com.voltaje.espacio.europa;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El arpón eléctrico de mano: funciona igual dentro y fuera del agua, y no gasta más que energía. */
public class ArponItem extends Item implements ObjetoConEnergia {

    public static final int CAPACIDAD = 120_000, GASTO = 400;

    public ArponItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        int fe = ObjetoConEnergia.energia(s);
        if (fe < GASTO && !p.isCreative()) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal("Sin batería").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(s);
        }
        p.getCooldowns().addCooldown(this, 16);
        if (!level.isClientSide) {
            if (!p.isCreative())
                ObjetoConEnergia.setEnergia(s, fe - GASTO);
            Vec3 mira = p.getLookAngle(), lado = Vec3.directionFromRotation(0, p.getYRot() + 90).scale(mano == InteractionHand.MAIN_HAND ? 0.32 : -0.32);
            ArponEntity a = new ArponEntity(EspacioRegistro.ARPON.get(), level);
            a.lanzar(p, p.getEyePosition().add(lado).add(0, -0.2, 0).add(mira.scale(0.6)), mira, 2.4f, 10, 4);
            level.addFreshEntity(a);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), EspacioRegistro.SON_ARPON.get(), SoundSource.PLAYERS, 0.9f, 0.95f + level.random.nextFloat() * 0.1f);
        }
        p.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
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
        energyTooltip(s, t);
        t.add(Component.literal("Clic derecho para disparar: 10 de daño, y un calambrazo alrededor").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Funciona igual debajo del agua, y ahí la descarga llega más lejos").withStyle(ChatFormatting.DARK_GRAY));
    }
}
