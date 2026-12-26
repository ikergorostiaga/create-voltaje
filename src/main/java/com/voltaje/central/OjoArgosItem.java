package com.voltaje.central;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** El ojo de Argos: con clic derecho, su mismo láser, que atraviesa a todos; agachado, marca todo lo vivo de alrededor. */
public class OjoArgosItem extends Item implements ObjetoConEnergia {

    public static final int GASTO = 250, VISION = 20_000, ALCANCE = 32, CALIENTA = 10;

    public OjoArgosItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 400_000;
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

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        int hace = p.isSecondaryUseActive() ? VISION : GASTO;
        if (!p.isCreative() && ObjetoConEnergia.energia(s) < hace) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal("El ojo no tiene energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(s);
        }
        if (!p.isSecondaryUseActive()) {
            if (!level.isClientSide)
                level.playSound(null, p.blockPosition(), VoltajeSonidos.RAILGUN_CARGA.get(), SoundSource.PLAYERS, 0.6f, 1.4f);
            p.startUsingItem(hand);
            return InteractionResultHolder.consume(s);
        }
        if (level instanceof ServerLevel sl) {
            int n = 0;
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(40, 24, 40), x -> x != p && x.isAlive())) {
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 240, 0, false, false));
                n++;
            }
            if (!p.isCreative())
                ObjetoConEnergia.setEnergia(s, ObjetoConEnergia.energia(s) - VISION);
            p.getCooldowns().addCooldown(this, 100);
            sl.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getEyeY(), p.getZ(), 40, 0.2, 0.2, 0.2, 0.5);
            sl.playSound(null, p.blockPosition(), VoltajeSonidos.VARITA.get(), SoundSource.PLAYERS, 1, 0.7f);
            p.displayClientMessage(Component.literal("Argos lo ve todo: " + n + (n == 1 ? " ser vivo" : " seres vivos")).withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    /** Hasta dónde llega el rayo de quien lo lleva. */
    public static Vec3 fin(LivingEntity e, float pt) {
        Vec3 ojo = e.getEyePosition(pt), lejos = ojo.add(e.getViewVector(pt).scale(ALCANCE));
        var b = e.level().clip(new ClipContext(ojo, lejos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
        return b.getType() == HitResult.Type.MISS ? lejos : b.getLocation();
    }

    @Override
    public void onUseTick(Level level, LivingEntity e, ItemStack s, int quedan) {
        int t = getUseDuration(s, e) - quedan;
        if (!(level instanceof ServerLevel sl) || t < CALIENTA)
            return;
        boolean gratis = e instanceof Player p && p.isCreative();
        if (!gratis) {
            int hay = ObjetoConEnergia.energia(s);
            if (hay < GASTO) {
                e.stopUsingItem();
                return;
            }
            ObjetoConEnergia.setEnergia(s, hay - GASTO);
        }
        Vec3 ojo = e.getEyePosition(), fin = fin(e, 1);
        if (t % 8 == 2)
            sl.playSound(null, e.blockPosition(), VoltajeSonidos.RODADOR.get(), SoundSource.PLAYERS, 0.5f, 0.6f);
        if (t % 3 == 0)
            sl.sendParticles(ParticleTypes.LAVA, fin.x, fin.y, fin.z, 1, 0.05, 0.05, 0.05, 0);
        sl.sendParticles(ParticleTypes.SMOKE, fin.x, fin.y, fin.z, 2, 0.08, 0.08, 0.08, 0.02);
        if (t % 4 != 0)
            return;
        for (Entity x : sl.getEntities(e, new AABB(ojo, fin).inflate(1), q -> q.isAlive() && q.isPickable() && q != e.getVehicle()))
            if (x.getBoundingBox().inflate(0.3).clip(ojo, fin).isPresent() || x.getBoundingBox().contains(ojo)) {
                x.invulnerableTime = 0;
                x.hurt(e instanceof Player p ? sl.damageSources().playerAttack(p) : sl.damageSources().mobAttack(e), 3.5f);
                x.igniteForSeconds(4);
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
        tooltip.add(Component.literal("Mantén clic derecho: el láser de Argos (" + GASTO + " FE por tick)").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Agachado: marca todo lo vivo a 40 bloques (" + VISION / 1000 + "k FE)").withStyle(ChatFormatting.DARK_GRAY));
    }
}
