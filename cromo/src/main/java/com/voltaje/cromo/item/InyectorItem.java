package com.voltaje.cromo.item;

import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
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

/** Una jeringuilla de energía: se carga en cualquier cargador y te la pinchas para llenar la batería del cuerpo lejos de casa. */
public class InyectorItem extends Item implements ObjetoConEnergia {

    public InyectorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 100_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        Cuerpo c = Cuerpo.si(p);
        String pega = c == null || c.vacio() ? "No llevas ningún implante" : ObjetoConEnergia.energia(s) <= 0 ? "Está vacío: cárgalo en un Cargador"
                : c.energia() >= c.capacidad() ? "Tu batería ya está llena" : null;
        if (pega != null) {
            if (level.isClientSide)
                p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        return ItemUtils.startUsingInstantly(level, p, mano);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level level, LivingEntity quien) {
        Cuerpo c = Cuerpo.si(quien);
        if (level instanceof ServerLevel server && c != null) {
            int entra = c.cargar(ObjetoConEnergia.energia(s), false);
            ObjetoConEnergia.setEnergia(s, ObjetoConEnergia.energia(s) - entra);
            server.playSound(null, quien.blockPosition(), CromoRegistro.SON_INYECTOR.get(), SoundSource.PLAYERS, 0.8f, 1);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, quien.getX(), quien.getY() + 1.1, quien.getZ(), 16, 0.3, 0.4, 0.3, 0.1);
            if (quien instanceof Player p)
                p.displayClientMessage(Component.literal("+" + Implante.miles(entra) + " FE").withStyle(ChatFormatting.AQUA), true);
        }
        return s;
    }

    @Override
    public int getUseDuration(ItemStack s, LivingEntity quien) {
        return 16;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.BOW;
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
        return 0x3FE8FF;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        t.add(Component.literal("Clic derecho: pasa su energía a tus implantes").withStyle(ChatFormatting.DARK_GRAY));
    }
}
