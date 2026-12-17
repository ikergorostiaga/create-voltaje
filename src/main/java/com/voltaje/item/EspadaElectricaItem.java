package com.voltaje.item;

import java.util.List;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;

/**
 * Espada eléctrica: con carga, cada golpe suelta una descarga que hace daño extra al que golpeas
 * y salta a los monstruos que tenga cerca. No se desgasta: gasta energía.
 */
public class EspadaElectricaItem extends SwordItem implements ObjetoConEnergia {

    public EspadaElectricaItem(Properties properties) {
        super(Tiers.DIAMOND, properties.stacksTo(1).attributes(SwordItem.createAttributes(Tiers.DIAMOND, 3, -2.4f)));
    }

    @Override
    public int getCapacidad() {
        return 100_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!(attacker.level() instanceof ServerLevel server))
            return true;
        int fe = VoltajeConfig.get(VoltajeConfig.ESPADA_FE);
        boolean creativo = attacker instanceof Player p && p.isCreative();
        if (!creativo && ObjetoConEnergia.energia(stack) < fe)
            return true;
        if (!creativo)
            ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - fe);
        float extra = (float) VoltajeConfig.get(VoltajeConfig.ESPADA_DANO_EXTRA);
        var fuente = attacker instanceof Player p ? server.damageSources().playerAttack(p) : server.damageSources().mobAttack(attacker);
        target.invulnerableTime = 0;
        target.hurt(fuente, extra);
        chispas(server, target);
        // La descarga salta a los monstruos de alrededor (con la mitad de daño)
        for (LivingEntity otro : server.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3),
                e -> e != target && e != attacker && e instanceof Enemy && e.isAlive())) {
            otro.invulnerableTime = 0;
            otro.hurt(fuente, extra / 2);
            chispas(server, otro);
        }
        server.playSound(null, target.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 0.6f, 1.6f);
        return true;
    }

    private static void chispas(ServerLevel server, LivingEntity e) {
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 12, 0.3, 0.4, 0.3, 0.2);
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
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
        tooltip.add(Component.literal("Con carga, cada golpe suelta una descarga que salta a los monstruos de alrededor")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Gasta " + VoltajeConfig.get(VoltajeConfig.ESPADA_FE) + " FE por golpe; no se desgasta")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
