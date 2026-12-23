package com.voltaje.defensa.cuartel;

import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.ItemConTexto;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Baliza de refuerzos: tres soldados caen del cielo y luchan a tu lado dos minutos. */
public class BalizaRefuerzosItem extends ItemConTexto {

    public static final int CUANTOS = 3, DURA = 20 * 120;

    public BalizaRefuerzosItem(Properties p) {
        super(p.stacksTo(16), "Clic derecho en el suelo: llegan 3 soldados durante 2 minutos", "Solo se consigue en la tienda del núcleo");
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player p = ctx.getPlayer();
        if (p == null)
            return InteractionResult.PASS;
        BlockPos sitio = ctx.getClickedPos().relative(ctx.getClickedFace());
        if (!level.canSeeSky(sitio.above())) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal("Tiene que ser al aire libre: los soldados caen del cielo"), true);
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) {
            for (int i = 0; i < CUANTOS; i++) {
                double a = Math.PI * 2 * i / CUANTOS + 0.5;
                SoldadoEntity s = new SoldadoEntity(DefensaRegistro.SOLDADO.get(), level);
                s.moveTo(sitio.getX() + 0.5 + Math.cos(a) * 1.8, sitio.getY() + 22 + i * 3, sitio.getZ() + 0.5 + Math.sin(a) * 1.8, p.getYRot(), 0);
                s.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false));
                s.refuerzo(p.getUUID(), DURA);
                server.addFreshEntity(s);
            }
            for (int y = 0; y < 24; y++)
                server.sendParticles(ParticleTypes.END_ROD, sitio.getX() + 0.5, sitio.getY() + y, sitio.getZ() + 0.5, 3, 0.1, 0.4, 0.1, 0.01);
            server.playSound(null, sitio, SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS, 1.5f, 1.4f);
            ctx.getItemInHand().consume(1, p);
            p.getCooldowns().addCooldown(this, 100);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
