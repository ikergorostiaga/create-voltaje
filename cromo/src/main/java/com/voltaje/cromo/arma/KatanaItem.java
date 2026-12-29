package com.voltaje.cromo.arma;

import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.cuerpo.Armas;
import com.voltaje.cromo.cuerpo.Cuerpo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** La katana de neón: corta más deprisa que una espada, y con clic derecho cruza a los enemigos de una estocada (con la batería del cuerpo). */
public class KatanaItem extends SwordItem {

    public static final int FE_ESTOCADA = 400;
    private static final double LARGO = 6;

    public KatanaItem(Properties properties) {
        super(Tiers.DIAMOND, properties.attributes(SwordItem.createAttributes(Tiers.DIAMOND, 4, -1.9f)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        Cuerpo c = Cuerpo.si(p);
        if (mano != InteractionHand.MAIN_HAND)
            return InteractionResultHolder.pass(s);
        if (!p.isCreative() && (c == null || c.vacio() || c.energia() < FE_ESTOCADA)) {
            if (level.isClientSide)
                p.displayClientMessage(Component.literal(c == null || c.vacio() ? "La estocada gasta la batería del cuerpo: te hace falta algún implante" : "No te queda batería").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        Vec3 mira = p.getLookAngle(), plano = new Vec3(mira.x, 0, mira.z).normalize();
        // el salto lo da cada lado a la vez; el daño, solo el servidor
        p.setDeltaMovement(plano.x * 1.7, 0.12 + Math.max(0, mira.y) * 0.5, plano.z * 1.7);
        p.resetFallDistance();
        p.getCooldowns().addCooldown(this, 24);
        if (level instanceof ServerLevel server) {
            if (!p.isCreative())
                c.consumir(FE_ESTOCADA);
            cortar(server, p, plano, (float) p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) * 1.3f);
            s.hurtAndBreak(1, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            server.playSound(null, p.blockPosition(), CromoRegistro.SON_KATANA.get(), SoundSource.PLAYERS, 1, 1);
        }
        p.swing(mano);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    /** Todos los que haya en la línea se llevan el corte. */
    public static void cortar(ServerLevel server, LivingEntity e, Vec3 hacia, float dano) {
        Vec3 a = e.position().add(0, 0.9, 0);
        HitResult r = server.clip(new ClipContext(a, a.add(hacia.scale(LARGO)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
        Vec3 b = r.getLocation();
        for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(1.2), x -> Armas.vale(e, x)))
            if (x.getBoundingBox().inflate(0.7).clip(a, b).isPresent() || x.getBoundingBox().inflate(0.7).contains(a)) {
                x.invulnerableTime = 0;
                x.hurt(e instanceof Player p ? server.damageSources().playerAttack(p) : server.damageSources().mobAttack(e), dano);
                server.sendParticles(ParticleTypes.SWEEP_ATTACK, x.getX(), x.getY() + x.getBbHeight() * 0.6, x.getZ(), 1, 0, 0, 0, 0);
            }
        double d = a.distanceTo(b);
        for (double q = 0; q < d; q += 0.35) {
            Vec3 v = a.add(hacia.scale(q));
            server.sendParticles(ParticleTypes.END_ROD, v.x, v.y, v.z, 1, 0.05, 0.05, 0.05, 0.01);
        }
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Clic derecho: estocada que atraviesa a los enemigos").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Gasta " + FE_ESTOCADA + " FE de la batería de tu cuerpo").withStyle(ChatFormatting.DARK_AQUA));
    }
}
