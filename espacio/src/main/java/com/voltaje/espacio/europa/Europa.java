package com.voltaje.espacio.europa;

import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** La dimensión de Europa: una luna de Júpiter con el suelo de hielo y, debajo, un océano a oscuras. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Europa {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajeEspacio.rl("europa"));
    /** Hasta dónde llega el agua, y dónde acaba más o menos el hielo por debajo. */
    public static final int MAR = 150, HIELO = 134;

    /** Todo el hielo de Europa: lo que funde el batiscafo. */
    public static final TagKey<Block> HIELOS = TagKey.create(Registries.BLOCK, VoltajeEspacio.rl("hielo_europa"));

    private Europa() {
    }

    public static boolean es(Level level) {
        return level != null && level.dimension() == MUNDO;
    }

    /** /voltaje_espacio leviatan x y z: hace sonar la baliza que haya ahí, sin gastar ningún cristal. */
    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(VoltajeEspacio.MOD_ID).requires(s -> s.hasPermission(2))
                .then(Commands.literal("leviatan").then(Commands.argument("baliza", BlockPosArgument.blockPos()).executes(c -> {
                    ServerLevel level = c.getSource().getLevel();
                    BlockPos p = BlockPosArgument.getLoadedBlockPos(c, "baliza");
                    var st = level.getBlockState(p);
                    return st.getBlock() instanceof BalizaSonarBlock && BalizaSonarBlock.llamar(level, p, st) == null ? 1 : 0;
                }))));
    }

    /** Los bloques de océano que hay por encima, sin contar el hielo. Fuera del agua de Europa, 0. */
    public static double hondura(Level level, double y) {
        return es(level) ? Math.max(0, HIELO - y) : 0;
    }

    /** El hielo firme más cercano, para no dejar el cohete en una grieta ni en el agua. */
    public static BlockPos posadero(ServerLevel europa, int x, int z) {
        var gen = europa.getChunkSource().getGenerator();
        var azar = europa.getChunkSource().randomState();
        for (int anillo = 0; anillo <= 8; anillo++)
            for (int i = 0; i < Math.max(1, anillo * 8); i++) {
                double a = Math.PI * 2 * i / Math.max(1, anillo * 8);
                int cx = x + (int) Math.round(Math.cos(a) * anillo * 12), cz = z + (int) Math.round(Math.sin(a) * anillo * 12), bajo = 999, alto = -999;
                for (int[] d : new int[][] { { 0, 0 }, { 5, 0 }, { -5, 0 }, { 0, 5 }, { 0, -5 } }) {
                    int h = gen.getBaseHeight(cx + d[0], cz + d[1], Heightmap.Types.OCEAN_FLOOR_WG, europa, azar);
                    bajo = Math.min(bajo, h);
                    alto = Math.max(alto, h);
                }
                if (bajo > MAR + 3 && alto - bajo <= 3)
                    return new BlockPos(cx, bajo, cz);
            }
        return new BlockPos(x, MAR, z);
    }
}
