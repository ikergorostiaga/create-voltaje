package com.voltaje.espacio.europa;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * El tridente del leviatán, el premio por vencerlo. No gasta nada ni se rompe: dentro del agua te lanza hacia donde miras, atravesando
 * lo que pilles, y fuera dispara una descarga como la del arpón, pero más fuerte.
 */
public class TridenteLeviatanItem extends Item {

    private static final double DANO = 12;

    public TridenteLeviatanItem(Properties p) {
        super(p.stacksTo(1).attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, DANO - 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.6, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (p.isPassenger())
            return InteractionResultHolder.fail(s);
        Vec3 mira = p.getLookAngle();
        if (p.isInWater()) {
            p.push(mira.x * 2.1, mira.y * 2.1, mira.z * 2.1);
            p.startAutoSpinAttack(16, 10, s);
            p.getCooldowns().addCooldown(this, 24);
            level.playSound(p, p.getX(), p.getY(), p.getZ(), SoundEvents.TRIDENT_RIPTIDE_2.value(), SoundSource.PLAYERS, 1, 0.8f);
        } else {
            p.getCooldowns().addCooldown(this, 22);
            if (!level.isClientSide) {
                ArponEntity a = new ArponEntity(EspacioRegistro.ARPON.get(), level);
                a.lanzar(p, p.getEyePosition().add(0, -0.15, 0).add(mira.scale(0.7)), mira, 3, 14, 9);
                level.addFreshEntity(a);
                level.playSound(null, p.getX(), p.getY(), p.getZ(), EspacioRegistro.SON_ARPON.get(), SoundSource.PLAYERS, 1, 0.7f);
            }
        }
        p.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    @Override
    public boolean hurtEnemy(ItemStack s, LivingEntity v, LivingEntity de) {
        if (v.level() instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, v.getX(), v.getY(0.6), v.getZ(), 14, 0.3, 0.4, 0.3, 0.3);
        return true;
    }

    @Override
    public boolean isEnchantable(ItemStack s) {
        return true;
    }

    @Override
    public int getEnchantmentValue() {
        return 18;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Dentro del agua, clic derecho te lanza hacia donde miras").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Fuera, dispara una descarga. No gasta nada ni se rompe").withStyle(ChatFormatting.GRAY));
    }
}
