package com.voltaje.item;

import java.util.List;

import com.voltaje.VoltajeConfig;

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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Lanzarrayos: una bobina Tesla de mano. Clic derecho dispara un rayo a lo que apuntas. */
public class LanzarrayosItem extends Item implements ObjetoConEnergia {

    public LanzarrayosItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return VoltajeConfig.get(VoltajeConfig.LANZARRAYOS_CAPACITY);
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int fe = VoltajeConfig.get(VoltajeConfig.LANZARRAYOS_FE);
        if (!player.isCreative() && ObjetoConEnergia.energia(stack) < fe) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("El lanzarrayos no tiene energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (level instanceof ServerLevel server) {
            double alcance = VoltajeConfig.get(VoltajeConfig.LANZARRAYOS_ALCANCE);
            Vec3 ojo = player.getEyePosition();
            Vec3 fin = ojo.add(player.getViewVector(1f).scale(alcance));
            BlockHitResult bloque = level.clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (bloque.getType() != HitResult.Type.MISS)
                fin = bloque.getLocation();
            EntityHitResult golpe = ProjectileUtil.getEntityHitResult(level, player, ojo, fin, new AABB(ojo, fin).inflate(1),
                    e -> e instanceof LivingEntity && e != player && e.isAlive() && !e.isSpectator());
            if (golpe != null) {
                fin = golpe.getLocation();
                LivingEntity objetivo = (LivingEntity) golpe.getEntity();
                objetivo.hurt(level.damageSources().playerAttack(player), (float) VoltajeConfig.get(VoltajeConfig.LANZARRAYOS_DANO));
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, objetivo.getX(), objetivo.getY() + objetivo.getBbHeight() / 2,
                        objetivo.getZ(), 20, 0.3, 0.4, 0.3, 0.2);
            }
            // El rayo: chispas a lo largo de la línea, un poco en zigzag
            Vec3 desde = ojo.add(player.getViewVector(1f).scale(0.8)).subtract(0, 0.2, 0);
            Vec3 tramo = fin.subtract(desde);
            int pasos = (int) Math.max(4, tramo.length() * 3);
            for (int i = 0; i <= pasos; i++) {
                Vec3 p = desde.add(tramo.scale(i / (double) pasos));
                double j = 0.12;
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x + (server.random.nextDouble() - 0.5) * j,
                        p.y + (server.random.nextDouble() - 0.5) * j, p.z + (server.random.nextDouble() - 0.5) * j, 1, 0, 0, 0, 0);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.5f, 1.8f);
            if (!player.isCreative())
                ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - fe);
        }
        player.getCooldowns().addCooldown(this, 10);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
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
        tooltip.add(Component.literal("Clic derecho: dispara un rayo (" + VoltajeConfig.get(VoltajeConfig.LANZARRAYOS_FE) + " FE)")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
