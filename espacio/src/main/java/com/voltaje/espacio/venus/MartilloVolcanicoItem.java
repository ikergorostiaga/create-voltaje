package com.voltaje.espacio.venus;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** El martillo volcánico, hecho con el corazón del coloso: pega lento y muy fuerte, y el clic derecho abre una grieta de fuego hacia delante. */
public class MartilloVolcanicoItem extends Item {

    private static final double DANO = 15;
    public static final int LARGO = 12;

    public MartilloVolcanicoItem(Properties p) {
        super(p.stacksTo(1).attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, DANO - 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -3.1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!p.onGround() && !p.isPassenger())
            return InteractionResultHolder.fail(s);
        p.getCooldowns().addCooldown(this, 50);
        if (level instanceof ServerLevel server)
            grieta(server, p);
        p.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    /** Una fila de erupciones hacia donde mira. Devuelve a cuántos ha dado. */
    public static int grieta(ServerLevel l, LivingEntity p) {
        l.playSound(null, p.getX(), p.getY(), p.getZ(), EspacioRegistro.SON_COLOSO_GOLPE.get(), SoundSource.PLAYERS, 1.6f, 1.2f);
        Vec3 d = Vec3.directionFromRotation(0, p.getYRot());
        java.util.Set<LivingEntity> dados = new java.util.HashSet<>();
        double y = p.getY();
        for (int i = 1; i <= LARGO; i++) {
            double x = p.getX() + d.x * i, z = p.getZ() + d.z * i;
            // sigue el suelo, hasta dos bloques arriba o abajo
            BlockPos.MutableBlockPos b = BlockPos.containing(x, y + 2, z).mutable();
            while (b.getY() > y - 4 && l.getBlockState(b).getCollisionShape(l, b).isEmpty())
                b.move(0, -1, 0);
            if (b.getY() <= y - 4 || b.getY() >= y + 2)
                break;
            y = b.getY() + 1;
            BlockState st = l.getBlockState(b);
            l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), x, y + 0.2, z, 14, 0.4, 0.2, 0.4, 0.2);
            l.sendParticles(ParticleTypes.FLAME, x, y + 0.3, z, 12, 0.25, 0.7, 0.25, 0.04);
            l.sendParticles(ParticleTypes.LAVA, x, y + 0.2, z, 3, 0.2, 0.1, 0.2, 0);
            for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(x - 1.4, y - 1, z - 1.4, x + 1.4, y + 2.6, z + 1.4)))
                if (v != p && !v.isAlliedTo(p) && dados.add(v)) {
                    v.hurt(p instanceof Player q ? l.damageSources().playerAttack(q) : l.damageSources().mobAttack(p), 14);
                    v.igniteForSeconds(4);
                    v.push(d.x * 0.4, 0.65, d.z * 0.4);
                    v.hurtMarked = true;
                }
        }
        return dados.size();
    }

    @Override
    public boolean hurtEnemy(ItemStack s, LivingEntity v, LivingEntity de) {
        v.igniteForSeconds(3);
        if (v.level() instanceof ServerLevel server)
            server.sendParticles(ParticleTypes.LAVA, v.getX(), v.getY(0.6), v.getZ(), 8, 0.3, 0.3, 0.3, 0);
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
        t.add(Component.literal("Clic derecho: abre una grieta de fuego de " + LARGO + " bloques").withStyle(ChatFormatting.GOLD));
        t.add(Component.literal("Quema a quien golpea. No gasta nada ni se rompe").withStyle(ChatFormatting.GRAY));
    }
}
