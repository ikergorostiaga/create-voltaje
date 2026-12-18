package com.voltaje.item;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.voltaje.VoltajeConfig;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Cañón de riel: mantén el clic derecho para cargarlo (como un arco) y suéltalo para disparar una bala de hierro
 * a muchísima velocidad que atraviesa hasta 5 bichos en línea. Gasta energía y una pepita de hierro por disparo.
 */
public class RailgunItem extends Item implements ObjetoConEnergia {

    public static final int CARGA_COMPLETA = 30;
    public static final int ATRAVIESA = 5;

    public RailgunItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 200_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72_000;
    }

    private static boolean tieneMunicion(Player player) {
        return player.isCreative() || player.getInventory().contains(new ItemStack(Items.IRON_NUGGET));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int fe = VoltajeConfig.get(VoltajeConfig.RAILGUN_FE);
        if (!player.isCreative() && ObjetoConEnergia.energia(stack) < fe) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("El cañón de riel no tiene energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!tieneMunicion(player)) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Necesitas pepitas de hierro como munición").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide)
            level.playSound(null, player.getX(), player.getY(), player.getZ(), VoltajeSonidos.RAILGUN_CARGA.get(), SoundSource.PLAYERS, 0.8f, 1f);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int quedan) {
        int t = getUseDuration(stack, entity) - quedan;
        if (level instanceof ServerLevel server && t <= CARGA_COMPLETA && t % 3 == 0) {
            // Chispas alrededor del cañón mientras se carga
            Vec3 boca = entity.getEyePosition().add(entity.getViewVector(1f).scale(0.9)).subtract(0, 0.25, 0);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, boca.x, boca.y, boca.z, 1 + t / 8, 0.12, 0.12, 0.12, 0.02);
        }
        if (t == CARGA_COMPLETA && entity instanceof Player p && !level.isClientSide)
            p.displayClientMessage(Component.literal("¡Cargado!").withStyle(ChatFormatting.AQUA), true);
    }

    public static float carga(int ticks) {
        return Math.min(1f, ticks / (float) CARGA_COMPLETA);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int quedan) {
        if (!(entity instanceof Player player))
            return;
        float carga = carga(getUseDuration(stack, entity) - quedan);
        if (carga < 0.3f)
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.RAILGUN_FE);
        if (!player.isCreative() && ObjetoConEnergia.energia(stack) < fe || !tieneMunicion(player))
            return;
        player.getCooldowns().addCooldown(this, 20);
        if (!(level instanceof ServerLevel server))
            return;
        double alcance = VoltajeConfig.get(VoltajeConfig.RAILGUN_ALCANCE);
        Vec3 ojo = player.getEyePosition();
        Vec3 dir = player.getViewVector(1f);
        Vec3 fin = ojo.add(dir.scale(alcance));
        BlockHitResult bloque = level.clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (bloque.getType() != HitResult.Type.MISS)
            fin = bloque.getLocation();
        final Vec3 hasta = fin;

        // Todos los bichos que cruza la bala, del más cercano al más lejano
        List<LivingEntity> tocados = new ArrayList<>();
        for (Entity e : level.getEntities(player, new AABB(ojo, hasta).inflate(1),
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && e.isPickable())) {
            Optional<Vec3> corte = e.getBoundingBox().inflate(0.3).clip(ojo, hasta);
            if (corte.isPresent() || e.getBoundingBox().contains(ojo))
                tocados.add((LivingEntity) e);
        }
        tocados.sort(Comparator.comparingDouble(e -> e.distanceToSqr(ojo)));
        float dano = carga * VoltajeConfig.get(VoltajeConfig.RAILGUN_DANO);
        int n = 0;
        for (LivingEntity e : tocados) {
            if (n++ >= ATRAVIESA)
                break;
            e.invulnerableTime = 0;
            e.hurt(level.damageSources().playerAttack(player), dano);
            e.knockback(0.6 * carga, -dir.x, -dir.z);
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 25, 0.3, 0.4, 0.3, 0.3);
            server.sendParticles(ParticleTypes.CRIT, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 10, 0.2, 0.3, 0.2, 0.4);
        }

        // La estela: una línea recta de luz y chispas
        Vec3 desde = ojo.add(dir.scale(0.9)).subtract(0, 0.2, 0);
        Vec3 tramo = hasta.subtract(desde);
        int pasos = (int) Math.max(4, tramo.length() * 2.5);
        for (int i = 0; i <= pasos; i++) {
            Vec3 p = desde.add(tramo.scale(i / (double) pasos));
            server.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            if (i % 3 == 0)
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 1, 0.05, 0.05, 0.05, 0.05);
        }
        if (bloque.getType() != HitResult.Type.MISS)
            server.sendParticles(ParticleTypes.LAVA, hasta.x, hasta.y, hasta.z, 4, 0.1, 0.1, 0.1, 0);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), VoltajeSonidos.RAILGUN_DISPARO.get(), SoundSource.PLAYERS,
                1f, 0.9f + 0.2f * level.random.nextFloat());
        player.push(-dir.x * 0.4 * carga, 0, -dir.z * 0.4 * carga);
        player.hurtMarked = true;

        if (!player.isCreative()) {
            ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - fe);
            int slot = player.getInventory().findSlotMatchingItem(new ItemStack(Items.IRON_NUGGET));
            if (slot >= 0)
                player.getInventory().removeItem(slot, 1);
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
        tooltip.add(Component.literal("Mantén clic derecho para cargar y suelta para disparar").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Atraviesa hasta " + ATRAVIESA + " bichos (" + VoltajeConfig.get(VoltajeConfig.RAILGUN_FE)
                + " FE + 1 pepita de hierro)").withStyle(ChatFormatting.DARK_GRAY));
    }
}
