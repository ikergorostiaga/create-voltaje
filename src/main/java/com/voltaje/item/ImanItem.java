package com.voltaje.item;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Imán de bolsillo: encendido (clic derecho), atrae hacia ti los objetos y la experiencia del suelo. */
public class ImanItem extends Item implements ObjetoConEnergia {

    public ImanItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 50_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    public static boolean encendido(ItemStack stack) {
        return stack.getOrDefault(VoltajeComponents.ACTIVA.get(), false);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            boolean on = !encendido(stack);
            stack.set(VoltajeComponents.ACTIVA.get(), on);
            player.displayClientMessage(Component.literal(on ? "Imán encendido" : "Imán apagado")
                    .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5f, on ? 1.4f : 0.8f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player player) || !encendido(stack) || player.isSpectator())
            return;
        if (level.getGameTime() % 2 != 0)
            return;
        int r = VoltajeConfig.get(VoltajeConfig.IMAN_RADIO);
        int fe = VoltajeConfig.get(VoltajeConfig.IMAN_FE_POR_OBJETO);
        Vec3 destino = player.position().add(0, 0.5, 0);
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(r),
                e -> e.isAlive() && !e.hasPickUpDelay())) {
            if (!player.isCreative()) {
                if (ObjetoConEnergia.energia(stack) < fe)
                    return;
                if (item.distanceToSqr(player) > 2.5)
                    ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - fe);
            }
            atraer(item, destino);
        }
        for (ExperienceOrb orb : level.getEntitiesOfClass(ExperienceOrb.class, player.getBoundingBox().inflate(r)))
            atraer(orb, destino);
    }

    private static void atraer(Entity e, Vec3 destino) {
        Vec3 d = destino.subtract(e.position());
        double dist = d.length();
        if (dist < 0.5)
            return;
        e.setDeltaMovement(d.normalize().scale(Math.min(0.6, 0.15 + dist * 0.08)));
        e.hurtMarked = true;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return encendido(stack);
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
        tooltip.add(Component.literal(encendido(stack) ? "Encendido" : "Apagado")
                .withStyle(encendido(stack) ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        tooltip.add(Component.literal("Clic derecho: encender o apagar. Atrae los objetos a " + VoltajeConfig.get(VoltajeConfig.IMAN_RADIO)
                + " bloques").withStyle(ChatFormatting.DARK_GRAY));
    }
}
