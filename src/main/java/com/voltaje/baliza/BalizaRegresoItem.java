package com.voltaje.baliza;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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

/**
 * Baliza de regreso: agachado + clic derecho guarda dónde estás. Después, mantener clic derecho 2 segundos te lleva
 * allí, aunque estés en otra dimensión. Gasta energía (más si cambias de dimensión) y tiene un rato de espera.
 */
public class BalizaRegresoItem extends Item implements ObjetoConEnergia {

    public static final int CARGA = 40;

    public BalizaRegresoItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 500_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    public static GlobalPos punto(ItemStack stack) {
        return stack.get(VoltajeComponents.PUNTO.get());
    }

    private static int coste(Level level, GlobalPos p) {
        return p.dimension().equals(level.dimension()) ? VoltajeConfig.get(VoltajeConfig.BALIZA_FE)
                : VoltajeConfig.get(VoltajeConfig.BALIZA_FE_DIMENSION);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                stack.set(VoltajeComponents.PUNTO.get(), GlobalPos.of(level.dimension(), player.blockPosition()));
                player.displayClientMessage(Component.literal("Baliza: punto guardado en " + texto(player.blockPosition()))
                        .withStyle(ChatFormatting.GREEN), true);
                level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.5f, 1.6f);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        GlobalPos p = punto(stack);
        if (p == null) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Primero guarda un punto: agachado + clic derecho").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        int fe = coste(level, p);
        if (!player.isCreative() && ObjetoConEnergia.energia(stack) < fe) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Falta energía: el viaje cuesta " + fe + " FE").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide)
            level.playSound(null, player.blockPosition(), SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 0.3f, 1.8f);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return CARGA;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int quedan) {
        if (level instanceof ServerLevel server && quedan % 2 == 0)
            server.sendParticles(ParticleTypes.PORTAL, entity.getX(), entity.getY() + 1, entity.getZ(), 6, 0.4, 0.6, 0.4, 0.4);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player) || !(level instanceof ServerLevel origen))
            return stack;
        GlobalPos p = punto(stack);
        if (p == null)
            return stack;
        ServerLevel destino = origen.getServer().getLevel(p.dimension());
        if (destino == null) {
            player.displayClientMessage(Component.literal("Esa dimensión ya no existe").withStyle(ChatFormatting.RED), true);
            return stack;
        }
        int fe = coste(level, p);
        if (!player.isCreative()) {
            int e = ObjetoConEnergia.energia(stack);
            if (e < fe)
                return stack;
            ObjetoConEnergia.setEnergia(stack, e - fe);
        }
        origen.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 50, 0.4, 0.8, 0.4, 0.2);
        origen.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1f);
        BlockPos d = p.pos();
        player.teleportTo(destino, d.getX() + 0.5, d.getY(), d.getZ() + 0.5, player.getYRot(), player.getXRot());
        player.fallDistance = 0;
        destino.sendParticles(ParticleTypes.REVERSE_PORTAL, d.getX() + 0.5, d.getY() + 1, d.getZ() + 0.5, 50, 0.4, 0.8, 0.4, 0.2);
        destino.playSound(null, d, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.1f);
        player.getCooldowns().addCooldown(this, VoltajeConfig.get(VoltajeConfig.BALIZA_ESPERA) * 20);
        return stack;
    }

    private static String texto(BlockPos p) {
        return p.getX() + ", " + p.getY() + ", " + p.getZ();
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
        return punto(stack) != null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        GlobalPos p = punto(stack);
        if (p != null)
            tooltip.add(Component.literal("Vuelve a " + texto(p.pos()) + " (" + p.dimension().location().getPath() + ")")
                    .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Agachado + clic derecho: guardar dónde estás").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Mantén clic derecho 2 segundos: volver ("
                + VoltajeConfig.get(VoltajeConfig.BALIZA_FE) + " FE, " + VoltajeConfig.get(VoltajeConfig.BALIZA_FE_DIMENSION)
                + " FE desde otra dimensión)").withStyle(ChatFormatting.DARK_GRAY));
    }
}
