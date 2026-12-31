package com.voltaje.espacio.venus;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** El globo guardado. Se pone en el suelo; y si se usa cayendo por el aire, se hincha y te coge al vuelo. */
public class GloboItem extends Item implements ObjetoConEnergia {

    public GloboItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return GloboEntity.CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        BlockHitResult r = getPlayerPOVHitResult(level, p, ClipContext.Fluid.NONE);
        boolean cayendo = !p.onGround() && !p.isPassenger() && !p.isInWater() && r.getType() != HitResult.Type.BLOCK;
        if (r.getType() != HitResult.Type.BLOCK && !cayendo)
            return InteractionResultHolder.pass(s);
        if (level.isClientSide)
            return InteractionResultHolder.success(s);
        GloboEntity g = EspacioRegistro.GLOBO.get().create(level);
        if (g == null)
            return InteractionResultHolder.fail(s);
        Vec3 donde = cayendo ? p.position() : r.getLocation();
        g.moveTo(donde.x, donde.y + 0.01, donde.z, p.getYRot(), 0);
        if (!level.noCollision(g)) {
            p.displayClientMessage(Component.literal("Aquí no cabe el globo").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        g.setEnergia(ObjetoConEnergia.energia(s));
        if (s.has(DataComponents.CUSTOM_NAME))
            g.setCustomName(s.getHoverName());
        level.addFreshEntity(g);
        level.playSound(null, donde.x, donde.y, donde.z, SoundEvents.WOOL_PLACE, SoundSource.NEUTRAL, 1, 0.7f);
        s.shrink(1);
        if (cayendo) {
            p.fallDistance = 0;
            p.startRiding(g);
        }
        return InteractionResultHolder.consume(s);
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return barWidth(s);
    }

    @Override
    public int getBarColor(ItemStack s) {
        return barColor(s);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        t.add(Component.literal("En Venus sube solo hasta por encima de las nubes: es la vuelta a casa").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Úsalo mientras caes y te coge al vuelo. Dos plazas").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("En la Tierra también vuela, pero gasta siempre. Sin aire, nada").withStyle(ChatFormatting.DARK_GRAY));
    }
}
