package com.voltaje.red;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Mando inalámbrico de la red: clic derecho en una terminal lo une a ella; luego, clic derecho en el aire abre esa
 * terminal estés donde estés (la terminal tiene que estar cargada: si está lejos, usa un cargador de chunks).
 */
public class MandoRedItem extends Item implements ObjetoConEnergia {

    public MandoRedItem(Properties properties) {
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

    public static void vincular(ItemStack stack, Level level, BlockPos pos, Player player) {
        stack.set(VoltajeComponents.VINCULO.get(), GlobalPos.of(level.dimension(), pos.immutable()));
        player.displayClientMessage(Component.literal("Mando unido a la terminal en " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ())
                .withStyle(ChatFormatting.GREEN), true);
        level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5f, 1.6f);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp))
            return InteractionResultHolder.success(stack);
        GlobalPos v = stack.get(VoltajeComponents.VINCULO.get());
        if (v == null) {
            aviso(player, "Haz clic derecho en una terminal de la red para unir el mando");
            return InteractionResultHolder.fail(stack);
        }
        ServerLevel l = sp.server.getLevel(v.dimension());
        if (l == null || !l.isLoaded(v.pos())) {
            aviso(player, "La terminal está demasiado lejos (no está cargada)");
            return InteractionResultHolder.fail(stack);
        }
        if (!(l.getBlockEntity(v.pos()) instanceof TerminalRedBlockEntity t)) {
            aviso(player, "La terminal ya no está ahí");
            return InteractionResultHolder.fail(stack);
        }
        int fe = VoltajeConfig.get(VoltajeConfig.MANDO_FE);
        if (!player.isCreative()) {
            if (ObjetoConEnergia.energia(stack) < fe) {
                aviso(player, "El mando no tiene energía");
                return InteractionResultHolder.fail(stack);
            }
            ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - fe);
        }
        RedMenu.abrir(sp, t, true);
        return InteractionResultHolder.consume(stack);
    }

    private static void aviso(Player player, String texto) {
        player.displayClientMessage(Component.literal(texto).withStyle(ChatFormatting.RED), true);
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
    public boolean isFoil(ItemStack stack) {
        return stack.has(VoltajeComponents.VINCULO.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        GlobalPos v = stack.get(VoltajeComponents.VINCULO.get());
        if (v != null)
            tooltip.add(Component.literal("Terminal: " + v.pos().getX() + ", " + v.pos().getY() + ", " + v.pos().getZ())
                    .withStyle(ChatFormatting.AQUA));
        else
            tooltip.add(Component.literal("Sin unir: haz clic derecho en una terminal").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("Clic derecho: abrir la terminal desde cualquier sitio").withStyle(ChatFormatting.DARK_GRAY));
    }
}
