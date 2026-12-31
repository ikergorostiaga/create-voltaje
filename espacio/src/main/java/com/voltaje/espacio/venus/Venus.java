package com.voltaje.espacio.venus;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * La dimensión de Venus. Abajo, un horno de roca y lava; en medio, una capa de nubes de ácido; y por encima, donde la temperatura es
 * buena, las ciudades flotantes. El aire es tan espeso que por debajo de las nubes se cae despacio, como dentro del agua.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Venus {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajeEspacio.rl("venus"));
    public static final ResourceKey<StructureSet> CIUDADES = ResourceKey.create(Registries.STRUCTURE_SET, VoltajeEspacio.rl("ciudad_flotante"));
    /** Dónde empiezan y acaban las nubes de ácido, y a qué altura flotan las ciudades. */
    public static final int NUBES = 176, CIMA = 206, CIUDAD = 236;
    /** Los bloques que queman por debajo: lo que está cuarteado, y la lava. */
    public static final TagKey<Block> ARDE = TagKey.create(Registries.BLOCK, VoltajeEspacio.rl("arde_venus"));

    private Venus() {
    }

    public static boolean es(@Nullable Level level) {
        return level != null && level.dimension() == MUNDO;
    }

    public static boolean enNubes(Level level, double y) {
        return es(level) && y > NUBES + 2 && y < CIMA - 1;
    }

    /** Los grados que hay a esa altura: 465 en el llano, 75 al entrar en las nubes y 27 en las ciudades. */
    public static int grados(double y) {
        if (y >= CIUDAD)
            return 27;
        if (y >= CIMA)
            return (int) Mth.lerp((y - CIMA) / (CIUDAD - CIMA), 42, 27);
        if (y >= NUBES)
            return (int) Mth.lerp((y - NUBES) / (CIMA - NUBES), 95, 42);
        return (int) Mth.lerp(Mth.clamp((y - 60) / (NUBES - 60), 0, 1), 465, 95);
    }

    /** Lo más deprisa que se cae a esa altura, en bloques por tick. Encima de las nubes, lo normal. */
    public static double tope(double y) {
        return y >= CIMA ? 4 : Mth.lerp(Mth.clamp((y - 60) / (CIMA - 60), 0, 1), 0.30, 0.95);
    }

    /** El aire espeso frena las caídas. A los jugadores los mueve su juego, así que vale en los dos lados. */
    @SubscribeEvent
    public static void caer(EntityTickEvent.Post event) {
        Entity e = event.getEntity();
        if (!es(e.level()) || !(e instanceof LivingEntity v) || e.getY() >= CIMA || v.onGround() || v.isFallFlying() || v instanceof Player p && p.getAbilities().flying)
            return;
        double t = tope(e.getY());
        var d = e.getDeltaMovement();
        if (d.y < -t)
            e.setDeltaMovement(d.x, Mth.lerp(0.25, d.y, -t), d.z);
        if (d.y > -t * 1.6)
            e.fallDistance = Math.min(e.fallDistance, 2);
    }

    // ------------------------------------------------------------------ las ciudades

    /** La pista de la ciudad más cercana. Las ciudades salen siempre con la pista en la esquina de su trozo de mundo, así que se sabe sin tener que hacerlo. */
    @Nullable
    public static BlockPos ciudad(ServerLevel venus, int x, int z) {
        var estado = venus.getChunkSource().getGeneratorState();
        StructureSet s = venus.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(CIUDADES);
        if (s == null || !(s.placement() instanceof RandomSpreadStructurePlacement sitio))
            return null;
        int cx = x >> 4, cz = z >> 4, paso = sitio.spacing();
        BlockPos mejor = null;
        for (int i = -1; i <= 1; i++)
            for (int j = -1; j <= 1; j++) {
                ChunkPos c = sitio.getPotentialStructureChunk(estado.getLevelSeed(), cx + i * paso, cz + j * paso);
                BlockPos b = new BlockPos(c.getMinBlockX(), CIUDAD, c.getMinBlockZ());
                if (mejor == null || dist(b, x, z) < dist(mejor, x, z))
                    mejor = b;
            }
        return mejor;
    }

    private static double dist(BlockPos b, int x, int z) {
        return Mth.square((double) b.getX() - x) + Mth.square((double) b.getZ() - z);
    }
}
