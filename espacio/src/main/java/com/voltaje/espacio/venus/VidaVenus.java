package com.voltaje.espacio.venus;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** La vida de encima de las nubes, que no tiene suelo donde nacer: las bandadas de mantas pasan cerca de quien esté arriba. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class VidaVenus {

    private VidaVenus() {
    }

    @SubscribeEvent
    public static void cadaTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel venus) || !Venus.es(venus) || venus.getGameTime() % 100 != 7)
            return;
        for (ServerPlayer p : venus.players())
            if (p.getY() > Venus.CIMA - 14 && !p.isSpectator() && venus.random.nextInt(3) == 0
                    && venus.getEntitiesOfClass(MantaEntity.class, p.getBoundingBox().inflate(96)).size() < 5)
                bandada(venus, p);
    }

    /** Una bandada de una a tres, a media distancia. */
    public static int bandada(ServerLevel venus, ServerPlayer p) {
        double a = venus.random.nextDouble() * Math.PI * 2, r = 34 + venus.random.nextDouble() * 24;
        int hechas = 0;
        for (int i = 0; i < 1 + venus.random.nextInt(3); i++) {
            BlockPos b = BlockPos.containing(p.getX() + Math.cos(a) * r + i * 5, Venus.CIMA + 4 + venus.random.nextInt(24), p.getZ() + Math.sin(a) * r + i * 4);
            if (!venus.isLoaded(b) || !venus.getBlockState(b).isAir() || venus.getHeight(Heightmap.Types.MOTION_BLOCKING, b.getX(), b.getZ()) > b.getY() - 4)
                continue;
            MantaEntity m = EspacioRegistro.MANTA.get().create(venus);
            if (m == null)
                continue;
            m.moveTo(b, venus.random.nextFloat() * 360, 0);
            m.finalizeSpawn(venus, venus.getCurrentDifficultyAt(b), MobSpawnType.NATURAL, null);
            venus.addFreshEntity(m);
            hechas++;
        }
        return hechas;
    }

    // ------------------------------------------------------------------ quien cierra el juego dentro de una góndola

    private static final String GONDOLA = "voltaje_espacio_gondola";
    /** Los que acaban de entrar y esperan a que su cabrestante vuelva a colgar la góndola. */
    private static final Map<UUID, Vuelta> ESPERAN = new HashMap<>();

    private record Vuelta(BlockPos casa, Vec3 sitio, int[] ticks) {
    }

    @SubscribeEvent
    public static void salir(PlayerEvent.PlayerLoggedOutEvent event) {
        ESPERAN.remove(event.getEntity().getUUID());
        if (event.getEntity().getVehicle() instanceof GondolaEntity g)
            event.getEntity().getPersistentData().putLong(GONDOLA, g.casa().asLong());
    }

    @SubscribeEvent
    public static void entrar(PlayerEvent.PlayerLoggedInEvent event) {
        CompoundTag t = event.getEntity().getPersistentData();
        if (!t.contains(GONDOLA))
            return;
        BlockPos casa = BlockPos.of(t.getLong(GONDOLA));
        t.remove(GONDOLA);
        if (casa.distToCenterSqr(event.getEntity().getX(), casa.getY(), event.getEntity().getZ()) < 100)
            ESPERAN.put(event.getEntity().getUUID(), new Vuelta(casa, event.getEntity().position(), new int[1]));
    }

    /** Se queda quieto en el aire hasta que haya góndola. Si no la hay, arriba, al lado del cabrestante. */
    @SubscribeEvent
    public static void volver(PlayerTickEvent.Pre event) {
        if (ESPERAN.isEmpty() || !(event.getEntity() instanceof ServerPlayer p))
            return;
        Vuelta v = ESPERAN.get(p.getUUID());
        if (v == null)
            return;
        p.fallDistance = 0;
        if (p.distanceToSqr(v.sitio) > 0.2)
            p.teleportTo(v.sitio.x, v.sitio.y, v.sitio.z);
        boolean hay = p.level().getBlockEntity(v.casa) instanceof CabrestanteBlockEntity c && c.gondola() != null && p.startRiding(c.gondola(), true);
        if (!hay && ++v.ticks[0] > 200)
            p.teleportTo(v.casa.getX() + 0.5, v.casa.getY() + 1, v.casa.getZ() + 0.5);
        if (hay || v.ticks[0] > 200)
            ESPERAN.remove(p.getUUID());
    }
}
