package com.voltaje.item;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Gancho eléctrico: mantén clic derecho apuntando a un bloque y te lleva volando hasta él.
 * Mientras tira no te haces daño al caer. Gasta energía por cada tick que tira.
 */
public class GanchoItem extends Item implements ObjetoConEnergia {

    /** Adónde tira cada jugador (en cada lado: cliente y servidor). */
    private static final Map<Player, Vec3> ENGANCHES = java.util.Collections.synchronizedMap(new WeakHashMap<>());

    public GanchoItem(Properties properties) {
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

    private static int coste() {
        return VoltajeConfig.get(VoltajeConfig.GANCHO_FE_POR_TICK);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (ObjetoConEnergia.energia(stack) < coste()) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Al gancho le falta energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        int alcance = VoltajeConfig.get(VoltajeConfig.GANCHO_ALCANCE);
        Vec3 ojo = player.getEyePosition();
        Vec3 fin = ojo.add(player.getLookAngle().scale(alcance));
        BlockHitResult hit = level.clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.BLOCK)
            return InteractionResultHolder.fail(stack);
        // Un poco separado de la pared para no quedarse metido dentro
        Vec3 punto = hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(0.6));
        ENGANCHES.put(player, punto);
        level.playSound(player, player.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.8f, 1.6f);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int restante) {
        if (!(entity instanceof Player player))
            return;
        Vec3 meta = ENGANCHES.get(player);
        if (meta == null) {
            player.stopUsingItem();
            return;
        }
        if (!level.isClientSide) {
            int e = ObjetoConEnergia.energia(stack);
            if (e < coste() && !player.isCreative()) {
                player.stopUsingItem();
                return;
            }
            if (!player.isCreative())
                ObjetoConEnergia.setEnergia(stack, e - coste());
        }
        player.fallDistance = 0;
        Vec3 pies = player.position().add(0, 0.9, 0);
        Vec3 d = meta.subtract(pies);
        double dist = d.length();
        if (dist < 1.2) {
            player.setDeltaMovement(player.getDeltaMovement().scale(0.3));
            return;
        }
        double v = Math.min(1.3, 0.35 + dist * 0.08);
        player.setDeltaMovement(d.scale(v / dist));
        if (level.isClientSide) {
            // La cuerda: chispas en línea hasta el enganche
            Vec3 mano = player.getEyePosition().add(0, -0.4, 0);
            Vec3 cuerda = meta.subtract(mano);
            int n = (int) Math.min(24, cuerda.length() * 1.5);
            for (int i = 1; i <= n; i++) {
                Vec3 p = mano.add(cuerda.scale((double) i / n));
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 0, 0, 0);
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int restante) {
        if (entity instanceof Player player) {
            ENGANCHES.remove(player);
            player.fallDistance = 0;
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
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
        tooltip.add(Component.literal("Mantén clic derecho mirando a un bloque").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Gasta " + coste() + " FE por tick mientras tira").withStyle(ChatFormatting.DARK_GRAY));
    }
}
