package com.voltaje.espacio.venus;

import java.util.List;

import com.voltaje.espacio.EspacioBlocks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Una bombona de nitrógeno líquido: al abrirla enfría a los que haya cerca, endurece la lava de alrededor y le parte la coraza al coloso. */
public class CapsulaFrioItem extends Item {

    public static final int FRIO = 45;
    public static final double RADIO = 9;

    public CapsulaFrioItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (level instanceof ServerLevel server) {
            soltar(server, p);
            s.consume(1, p);
        }
        p.getCooldowns().addCooldown(this, 30);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    /** Devuelve si ha agrietado a algún coloso. */
    public static boolean soltar(ServerLevel l, LivingEntity quien) {
        l.playSound(null, quien.getX(), quien.getY(), quien.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.2f, 0.7f);
        l.playSound(null, quien.getX(), quien.getY(), quien.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1, 0.8f);
        for (int i = 0; i < 48; i++) {
            double a = i * Math.PI / 24;
            l.sendParticles(i % 2 == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, quien.getX(), quien.getY() + 0.9, quien.getZ(), 0, Math.cos(a), 0.12, Math.sin(a), 0.45);
        }
        boolean agrietado = false;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, quien.getBoundingBox().inflate(RADIO))) {
            v.clearFire();
            if (v instanceof Player p && Calor.de(p) > 0)
                Calor.poner(p, Calor.de(p) - FRIO);
            if (v instanceof ColosoEntity c)
                agrietado |= c.agrietar();
            else if (v instanceof CangrejoEntity c) {
                c.hurt(l.damageSources().freeze(), 10);
                c.hacerse(true);
            }
        }
        BlockPos b = quien.blockPosition();
        for (BlockPos q : BlockPos.betweenClosed(b.offset(-4, -3, -4), b.offset(4, 1, 4))) {
            if (q.distSqr(b) > 20)
                continue;
            BlockState st = l.getBlockState(q);
            if (st.getFluidState().is(FluidTags.LAVA) && st.getFluidState().isSource() && l.getBlockState(q.above()).isAir())
                l.setBlockAndUpdate(q, Blocks.BASALT.defaultBlockState());
            else if (st.is(EspacioBlocks.ROCA_CUARTEADA.get()))
                l.setBlockAndUpdate(q, EspacioBlocks.ROCA_VENUSIANA.getDefaultState());
        }
        return agrietado;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Te quita " + FRIO + " puntos de calor, y a los que estén cerca").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Endurece la lava de alrededor y parte la coraza del coloso").withStyle(ChatFormatting.GRAY));
    }
}
