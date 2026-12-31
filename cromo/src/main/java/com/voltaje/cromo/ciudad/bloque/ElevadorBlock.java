package com.voltaje.cromo.ciudad.bloque;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Una placa que te lleva a la siguiente que tenga justo encima (saltando) o debajo (agachándose), esté al piso que esté. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public class ElevadorBlock extends Block {

    public ElevadorBlock(Properties p) {
        super(p);
    }

    private static boolean encima(ServerPlayer p) {
        return p.level().getBlockState(p.getOnPos()).getBlock() instanceof ElevadorBlock;
    }

    /** La siguiente placa de esa columna que tenga sitio para estar de pie. */
    private static boolean ir(ServerPlayer p, int hacia) {
        ServerLevel level = p.serverLevel();
        BlockPos de = p.getOnPos();
        BlockPos.MutableBlockPos q = de.mutable();
        for (int i = 0; i < 256; i++) {
            q.move(0, hacia, 0);
            if (level.isOutsideBuildHeight(q))
                break;
            if (!(level.getBlockState(q).getBlock() instanceof ElevadorBlock) || !libre(level, q.above()) || !libre(level, q.above(2)))
                continue;
            luz(level, p);
            p.teleportTo(level, p.getX(), q.getY() + 1, p.getZ(), p.getYRot(), p.getXRot());
            luz(level, p);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), CromoRegistro.SON_ELEVADOR.get(), SoundSource.BLOCKS, 0.8f, hacia > 0 ? 1.1f : 0.9f);
            return true;
        }
        p.displayClientMessage(Component.literal(hacia > 0 ? "No hay más pisos arriba" : "No hay más pisos abajo"), true);
        return false;
    }

    private static boolean libre(Level level, BlockPos pos) {
        BlockState st = level.getBlockState(pos);
        return st.getCollisionShape(level, pos).isEmpty();
    }

    private static void luz(ServerLevel level, ServerPlayer p) {
        level.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.8, p.getZ(), 24, 0.25, 0.7, 0.25, 0.02);
    }

    @SubscribeEvent
    public static void alSaltar(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && !p.isSpectator() && encima(p))
            ir(p, 1);
    }

    @SubscribeEvent
    public static void alAgacharse(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || p.isSpectator())
            return;
        boolean ahora = p.isShiftKeyDown() && p.onGround();
        var datos = p.getPersistentData();
        boolean antes = datos.getBoolean("VoltajeAgachado");
        if (ahora != antes) {
            datos.putBoolean("VoltajeAgachado", ahora);
            if (ahora && encima(p))
                ir(p, -1);
        }
    }
}
