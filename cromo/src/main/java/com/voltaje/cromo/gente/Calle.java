package com.voltaje.cromo.gente;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.moto.MotoEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Lo que pasa de noche: a quien ya lleva cromo lo busca de vez en cuando un ciberpsicópata, o se cruza con una patrulla de una banda. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class Calle {

    /** Cada cuántos ticks se tira el dado, y una de cuántas sale: de media, algo cada dos noches y media. */
    private static final int CADA = 400, DADO = 60;

    private Calle() {
    }

    @SubscribeEvent
    public static void alTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel server) || server.dimension() != Level.OVERWORLD || server.getGameTime() % CADA != 0 || !server.isNight()
                || server.getDifficulty() == Difficulty.PEACEFUL || !server.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))
            return;
        for (ServerPlayer p : server.players()) {
            Cuerpo c = Cuerpo.si(p);
            if (c == null || c.vacio() || p.isCreative() || p.isSpectator() || !server.canSeeSky(p.blockPosition()) || server.random.nextInt(DADO) != 0)
                continue;
            if (!server.getEntitiesOfClass(Cromado.class, p.getBoundingBox().inflate(96)).isEmpty())
                continue;
            if (server.random.nextBoolean())
                psicopata(server, p);
            else
                patrulla(server, p, server.random.nextInt(2));
        }
    }

    /** Un sitio al aire libre, a esa distancia, donde quepa. */
    @Nullable
    public static BlockPos sitio(ServerLevel server, BlockPos centro, int minimo, int maximo, Mob quien) {
        RandomSource r = server.random;
        for (int i = 0; i < 24; i++) {
            double a = r.nextDouble() * Mth.TWO_PI, d = minimo + r.nextDouble() * (maximo - minimo);
            int x = Mth.floor(centro.getX() + Math.cos(a) * d), z = Mth.floor(centro.getZ() + Math.sin(a) * d);
            if (!server.hasChunkAt(new BlockPos(x, centro.getY(), z)))
                continue;
            BlockPos p = new BlockPos(x, server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            if (Math.abs(p.getY() - centro.getY()) > 24 || !server.getFluidState(p.below()).isEmpty())
                continue;
            quien.moveTo(x + 0.5, p.getY(), z + 0.5, r.nextFloat() * 360, 0);
            if (server.noCollision(quien))
                return p;
        }
        return null;
    }

    public static boolean psicopata(ServerLevel server, ServerPlayer p) {
        CiberpsicopataEntity e = CromoRegistro.CIBERPSICOPATA.get().create(server);
        if (e == null || sitio(server, p.blockPosition(), 22, 34, e) == null)
            return false;
        server.addFreshEntity(e);
        e.setTarget(p);
        p.sendSystemMessage(Component.literal("⚠ Hay un ciberpsicópata suelto muy cerca").withStyle(ChatFormatting.LIGHT_PURPLE));
        server.playSound(null, e.getX(), e.getY(), e.getZ(), CromoRegistro.SON_PSICOSIS.get(), SoundSource.HOSTILE, 3, 0.8f);
        return true;
    }

    public static boolean patrulla(ServerLevel server, ServerPlayer p, int banda) {
        PandilleroEntity primero = CromoRegistro.PANDILLERO.get().create(server);
        BlockPos sitio = primero == null ? null : sitio(server, p.blockPosition(), 24, 38, primero);
        if (sitio == null)
            return false;
        int n = 3 + server.random.nextInt(3);
        for (int i = 0; i < n; i++) {
            PandilleroEntity e = i == 0 ? primero : CromoRegistro.PANDILLERO.get().create(server);
            if (e == null || i > 0 && sitio(server, sitio, 1, 4, e) == null)
                continue;
            e.de(banda, i % 3);
            e.setTarget(p);
            server.addFreshEntity(e);
        }
        // y uno viene en moto, disparando
        PandilleroEntity motorista = CromoRegistro.PANDILLERO.get().create(server);
        MotoEntity moto = CromoRegistro.MOTO.get().create(server);
        if (motorista != null && moto != null && sitio(server, sitio, 3, 9, motorista) != null) {
            moto.moveTo(motorista.getX(), motorista.getY(), motorista.getZ(), motorista.getYRot(), 0);
            moto.deBanda(banda == 0 ? DyeColor.CYAN : DyeColor.ORANGE, true);
            motorista.de(banda, PandilleroEntity.PISTOLA);
            motorista.setTarget(p);
            server.addFreshEntity(moto);
            server.addFreshEntity(motorista);
            motorista.startRiding(moto, true);
            server.playSound(null, moto.getX(), moto.getY(), moto.getZ(), CromoRegistro.SON_MOTO_ARRANCA.get(), SoundSource.HOSTILE, 3, 1);
        }
        p.sendSystemMessage(Component.literal("Se oyen motores: una patrulla de " + PandilleroEntity.BANDAS[banda] + " anda cerca").withStyle(banda == 0 ? ChatFormatting.AQUA : ChatFormatting.GOLD));
        return true;
    }
}
