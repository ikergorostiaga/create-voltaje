package com.voltaje.infeccion.cura;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** La granada de cura: donde cae deja una nube que cura el suelo y a los infectados. */
public class GranadaItem extends Item implements ProjectileItem {

    public GranadaItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        l.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.7f, 0.7f);
        if (!l.isClientSide) {
            GranadaEntity g = new GranadaEntity(l, p);
            g.setItem(s);
            g.shootFromRotation(p, p.getXRot(), p.getYRot(), -8, 1.05f, 0.8f);
            l.addFreshEntity(g);
        }
        p.getCooldowns().addCooldown(this, 12);
        s.consume(1, p);
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }

    @Override
    public Projectile asProjectile(Level l, Position p, ItemStack s, Direction d) {
        GranadaEntity g = new GranadaEntity(l, p.x(), p.y(), p.z());
        g.setItem(s);
        return g;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Deja una nube de cura unos segundos:").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("limpia el suelo y cura a los infectados").withStyle(ChatFormatting.GRAY));
    }
}
