package com.voltaje.genetica;

import java.util.List;

import com.voltaje.VoltajeItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Clic derecho en un bicho para sacarle una muestra de ADN. Le duele un poco (y a algunos no les hace gracia). */
public class JeringuillaItem extends Item {

    public JeringuillaItem(Properties p) {
        super(p.durability(64));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack s, Player p, LivingEntity e, InteractionHand mano) {
        if (!(e instanceof Mob) || !e.isAlive())
            return InteractionResult.PASS;
        boolean cliente = p.level().isClientSide;
        if (e.getType().is(Adn.SIN_ADN) || !e.getType().canSerialize()) {
            if (!cliente)
                p.displayClientMessage(Component.literal(e instanceof QuimeraEntity ? "Su ADN ya está mezclado: no sirve" : "De este no se puede sacar una muestra").withStyle(ChatFormatting.RED), true);
            return InteractionResult.sidedSuccess(cliente);
        }
        if (p.level() instanceof ServerLevel sl) {
            ItemStack m = Adn.muestra(e.getType());
            if (!p.getInventory().add(m))
                p.drop(m, false);
            s.hurtAndBreak(1, p, LivingEntity.getSlotForHand(mano));
            e.hurt(p.damageSources().playerAttack(p), 1);
            sl.playSound(null, e.blockPosition(), SoundEvents.BEE_STING, SoundSource.PLAYERS, 0.8f, 1.4f);
            sl.sendParticles(ParticleTypes.WITCH, e.getX(), e.getY(0.6), e.getZ(), 10, e.getBbWidth() / 3, 0.3, e.getBbWidth() / 3, 0);
            p.displayClientMessage(Component.literal("Muestra de ").append(e.getType().getDescription()).append(": gen " + Gen.de(e.getType()).nombre).withColor(Gen.de(e.getType()).color), true);
            p.getCooldowns().addCooldown(this, 10);
            if (p instanceof ServerPlayer sp)
                com.voltaje.Logros.dar(sp, "muestra_adn");
        }
        return InteractionResult.sidedSuccess(cliente);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Clic derecho en un animal o monstruo:").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("saca una muestra de su ADN").withStyle(ChatFormatting.GRAY));
    }

    /** El tubo con la muestra: dice de quién es y qué gen lleva. */
    public static class Muestra extends Item {

        public Muestra(Properties p) {
            super(p.stacksTo(16));
        }

        @Override
        public Component getName(ItemStack s) {
            var t = Adn.bicho(s);
            return t == null ? super.getName(s) : Component.translatable("item.voltaje.muestra_adn.de", t.getDescription());
        }

        @Override
        public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag f) {
            var b = Adn.bicho(s);
            if (b == null) {
                t.add(Component.literal("Vacía: se llena con la jeringuilla").withStyle(ChatFormatting.GRAY));
                return;
            }
            Gen g = Gen.de(b);
            t.add(Component.literal("Gen: " + g.nombre).withColor(g.color));
            t.add(Component.literal(g.pasivo).withStyle(ChatFormatting.GRAY));
            t.add(Component.literal("Poder: " + g.poder).withStyle(ChatFormatting.DARK_AQUA));
        }
    }

    /** Clic derecho: vienen todas tus quimeras. Agachado: se sientan o se levantan. */
    public static class Silbato extends Item {

        public Silbato(Properties p) {
            super(p.stacksTo(1));
        }

        @Override
        public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level l, Player p, InteractionHand mano) {
            ItemStack s = p.getItemInHand(mano);
            p.getCooldowns().addCooldown(this, 20);
            if (l instanceof ServerLevel sl) {
                boolean sienta = p.isSecondaryUseActive();
                sl.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.PLAYERS, 1.2f, sienta ? 1.2f : 1.8f);
                List<QuimeraEntity> suyas = new java.util.ArrayList<>();
                for (var e : sl.getAllEntities())
                    if (e instanceof QuimeraEntity q && q.isAlive() && q.isOwnedBy(p) && !q.isVehicle())
                        suyas.add(q);
                boolean levanta = suyas.stream().anyMatch(QuimeraEntity::isOrderedToSit);
                for (QuimeraEntity q : suyas) {
                    q.setOrderedToSit(sienta && !levanta);
                    q.setTarget(null);
                    if (!sienta && q.distanceTo(p) > 6) {
                        double a = q.getRandom().nextDouble() * Math.PI * 2;
                        q.teleportTo(p.getX() + Math.cos(a) * 1.5, p.getY(), p.getZ() + Math.sin(a) * 1.5);
                        q.fallDistance = 0;
                    }
                    q.getNavigation().stop();
                }
                p.displayClientMessage(Component.literal(suyas.isEmpty() ? "No te oye ninguna quimera" : sienta ? levanta ? "Tus quimeras te siguen" : "Tus quimeras se quedan aquí" : "Vienen " + suyas.size() + " quimeras")
                        .withStyle(ChatFormatting.AQUA), true);
            }
            return net.minecraft.world.InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }

        @Override
        public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag f) {
            t.add(Component.literal("Clic derecho: vienen tus quimeras").withStyle(ChatFormatting.GRAY));
            t.add(Component.literal("Agachado: que se queden o que te sigan").withStyle(ChatFormatting.GRAY));
        }
    }
}
