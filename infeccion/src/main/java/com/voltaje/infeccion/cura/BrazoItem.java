package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.red.Red;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** El Brazo mutante, hecho con el corazón del Paciente Cero: un latigazo que engancha y tira, y un puñetazo que levanta el suelo. Da hambre. */
public class BrazoItem extends Item {

    public static final double LARGO = 18;

    public BrazoItem(Properties p) {
        super(p.stacksTo(1).fireResistant().attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 13, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(VoltajeInfeccion.rl("brazo"), 1.5, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build()));
    }

    @Override
    public boolean hurtEnemy(ItemStack s, LivingEntity v, LivingEntity quien) {
        // a cada golpe se cura un poco
        quien.heal(1.5f);
        v.knockback(0.8, quien.getX() - v.getX(), quien.getZ() - v.getZ());
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!p.isCreative() && p.getFoodData().getFoodLevel() < 3) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal("El brazo tiene hambre: come algo").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        boolean suelo = p.isSecondaryUseActive();
        if (level instanceof ServerLevel l) {
            if (suelo)
                golpe(l, p);
            else
                latigo(l, p);
            p.causeFoodExhaustion(suelo ? 6 : 2.5f);
            if (p instanceof ServerPlayer j)
                LogrosInfeccion.dar(j, "brazo_arma");
        }
        p.getCooldowns().addCooldown(this, suelo ? 90 : 26);
        p.swing(mano, true);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    /** El latigazo: si da a alguien lo trae; si da a un bloque, te lleva a ti. */
    public static LivingEntity latigo(ServerLevel l, Player p) {
        Vec3 a = p.getEyePosition(), d = p.getLookAngle();
        HitResult h = l.clip(new ClipContext(a, a.add(d.scale(LARGO)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        Vec3 b = h.getLocation();
        EntityHitResult e = ProjectileUtil.getEntityHitResult(l, p, a, b, new AABB(a, b).inflate(1), v -> v instanceof LivingEntity && v.isAlive() && v != p && !v.isSpectator(), 0.5f);
        if (e != null)
            b = e.getEntity().getBoundingBox().getCenter();
        // el tentáculo, de la mano hasta donde llega
        Vec3 desde = a.add(0, -0.4, 0);
        for (double t = 0.8; t < desde.distanceTo(b); t += 0.3) {
            Vec3 q = desde.lerp(b, t / desde.distanceTo(b)).add(0, Math.sin(t * 1.3) * 0.13, 0);
            l.sendParticles(com.voltaje.infeccion.mal.Enfermedad.VENENO, q.x, q.y, q.z, 2, 0.04, 0.04, 0.04, 0);
        }
        l.playSound(null, p.blockPosition(), InfeccionRegistro.SON_TENTACULO.get(), SoundSource.PLAYERS, 1.3f, 1.3f);
        if (e != null && e.getEntity() instanceof LivingEntity v) {
            v.hurt(p.damageSources().playerAttack(p), 9);
            Vec3 tira = p.position().subtract(v.position());
            double n = tira.horizontalDistance();
            if (n > 2.5) {
                v.setDeltaMovement(tira.x * 0.17, Math.min(0.65, 0.22 + n * 0.025), tira.z * 0.17);
                v.hurtMarked = true;
            }
            return v;
        }
        if (h.getType() == HitResult.Type.BLOCK) {
            Vec3 va = b.subtract(a);
            double n = va.length();
            if (n > 3) {
                p.setDeltaMovement(va.scale(1 / n).scale(Math.min(1.7, 0.5 + n * 0.08)).add(0, 0.28, 0));
                p.hurtMarked = true;
                p.fallDistance = 0;
            }
        }
        return null;
    }

    /** El puñetazo al suelo: un anillo que lanza por los aires todo lo que pilla. */
    public static int golpe(ServerLevel l, Player p) {
        int n = 0;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(7, 2.5, 7), v -> v != p && v.isAlive() && !v.isAlliedTo(p))) {
            double lejos = v.distanceTo(p);
            if (lejos > 7.5)
                continue;
            v.hurt(p.damageSources().playerAttack(p), (float) (16 - lejos * 1.2));
            Vec3 d = v.position().subtract(p.position()).normalize();
            v.setDeltaMovement(d.x * 0.7, 0.75, d.z * 0.7);
            v.hurtMarked = true;
            n++;
        }
        for (int r = 1; r <= 7; r++)
            for (int i = 0; i < r * 6; i++) {
                double g = i * Math.PI * 2 / (r * 6);
                BlockPos b = BlockPos.containing(p.getX() + Math.cos(g) * r, p.getY() - 0.5, p.getZ() + Math.sin(g) * r);
                BlockState st = l.getBlockState(b);
                if (!st.isAir())
                    l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), b.getX() + 0.5, b.getY() + 1.1, b.getZ() + 0.5, 3, 0.2, 0.1 + r * 0.05, 0.2, 0.15);
            }
        l.sendParticles(ParticleTypes.EXPLOSION, p.getX(), p.getY() + 0.2, p.getZ(), 5, 1.6, 0.1, 1.6, 0);
        l.playSound(null, p.blockPosition(), InfeccionRegistro.SON_GOLPE.get(), SoundSource.PLAYERS, 2, 0.9f);
        Red.temblar(l, p.position(), 0.8f, 14, 24);
        return n;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Clic derecho: un latigazo que trae a quien pilla,").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("o que te lleva a ti si da en una pared").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Agachado y clic derecho: levanta el suelo a tu alrededor").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Cada golpe te cura, pero da mucha hambre").withStyle(ChatFormatting.GRAY));
    }
}
