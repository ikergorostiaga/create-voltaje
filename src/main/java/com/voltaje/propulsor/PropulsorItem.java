package com.voltaje.propulsor;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Propulsor para élitros: volando con élitros, mantén clic derecho y empuja como un cohete de fuegos artificiales
 * mientras le quede energía. Se carga en el cargador como las demás herramientas.
 */
public class PropulsorItem extends Item implements ObjetoConEnergia {

    public PropulsorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 300_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    private static boolean puede(Player p, ItemStack stack) {
        return p.isCreative() || ObjetoConEnergia.energia(stack) >= VoltajeConfig.get(VoltajeConfig.PROPULSOR_FE);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isFallFlying()) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Úsalo volando con élitros").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!puede(player, stack)) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("El propulsor no tiene energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72_000;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int quedan) {
        if (!(entity instanceof Player p))
            return;
        if (!p.isFallFlying() || !puede(p, stack)) {
            p.releaseUsingItem();
            return;
        }
        // El mismo empujón que un cohete de fuegos artificiales (se calcula en los dos lados, como el cohete)
        Vec3 mira = p.getLookAngle();
        Vec3 v = p.getDeltaMovement();
        p.setDeltaMovement(v.add(mira.x * 0.1 + (mira.x * 1.5 - v.x) * 0.5, mira.y * 0.1 + (mira.y * 1.5 - v.y) * 0.5,
                mira.z * 0.1 + (mira.z * 1.5 - v.z) * 0.5));
        if (level instanceof ServerLevel server) {
            if (!p.isCreative())
                ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - VoltajeConfig.get(VoltajeConfig.PROPULSOR_FE));
            Vec3 atras = p.position().add(0, 0.6, 0).subtract(mira.scale(0.8));
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, atras.x, atras.y, atras.z, 3, 0.1, 0.1, 0.1, 0.05);
            server.sendParticles(ParticleTypes.FIREWORK, atras.x, atras.y, atras.z, 1, 0.05, 0.05, 0.05, 0.02);
            if (quedan % 12 == 0)
                level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.4f, 0.6f);
        }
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
        tooltip.add(Component.literal("Volando con élitros, mantén clic derecho para impulsarte").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal(VoltajeConfig.get(VoltajeConfig.PROPULSOR_FE) + " FE por tick mientras empuja").withStyle(ChatFormatting.DARK_GRAY));
    }
}
