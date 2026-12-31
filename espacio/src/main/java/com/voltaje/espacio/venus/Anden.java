package com.voltaje.espacio.venus;

import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

/** El andén que hay en el suelo, debajo de cada ciudad: una plataforma sobre patas para que la góndola no acabe en la lava. */
final class Anden {

    private static final ResourceKey<LootTable> BOTIN = ResourceKey.create(Registries.LOOT_TABLE, VoltajeEspacio.rl("chests/anden_venus"));
    private static final int R = 5;

    private Anden() {
    }

    /** centro: el hueco justo encima del suelo, donde se posa la góndola. */
    static void hacer(ServerLevel l, BlockPos centro) {
        int alto = centro.getY() - 1;
        BlockState piso = EspacioBlocks.SUELO_CIUDAD.getDefaultState(), casco = EspacioBlocks.CASCO_CIUDAD.getDefaultState(), luz = EspacioBlocks.LUZ_CIUDAD.getDefaultState();
        for (int dx = -R; dx <= R; dx++)
            for (int dz = -R; dz <= R; dz++) {
                if (Math.abs(dx) + Math.abs(dz) > R + 2)
                    continue;
                BlockPos b = new BlockPos(centro.getX() + dx, alto, centro.getZ() + dz);
                boolean borde = Math.abs(dx) == R || Math.abs(dz) == R || Math.abs(dx) + Math.abs(dz) == R + 2, esquina = borde && (dx + dz & 3) == 0;
                l.setBlock(b, esquina ? luz : borde ? casco : piso, Block.UPDATE_CLIENTS);
                for (int y = 1; y <= 7; y++)
                    if (!l.getBlockState(b.above(y)).isAir())
                        l.setBlock(b.above(y), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                // las patas, hasta que toquen roca
                if (Math.abs(dx) == 3 && Math.abs(dz) == 3)
                    for (int y = 1; y < 40; y++) {
                        BlockState st = l.getBlockState(b.below(y));
                        if (st.isSolid() && st.getFluidState().isEmpty() || b.getY() - y <= l.getMinBuildHeight())
                            break;
                        l.setBlock(b.below(y), casco, Block.UPDATE_CLIENTS);
                    }
                // escaleras de tierra por los cuatro lados, si el suelo queda más abajo
                if (borde)
                    for (int y = 1; y < 3; y++)
                        if (l.getBlockState(b.below(y)).isAir())
                            l.setBlock(b.below(y), EspacioBlocks.ROCA_VENUSIANA.getDefaultState(), Block.UPDATE_CLIENTS);
            }
        BlockPos caja = new BlockPos(centro.getX() + 4, alto + 1, centro.getZ() - 2);
        l.setBlock(caja, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP), Block.UPDATE_ALL);
        if (l.getBlockEntity(caja) instanceof RandomizableContainerBlockEntity c)
            c.setLootTable(BOTIN, l.random.nextLong());
        for (int[] d : new int[][] { { 4, 2 }, { -4, 2 }, { -4, -2 } }) {
            BlockPos p = new BlockPos(centro.getX() + d[0], alto + 1, centro.getZ() + d[1]);
            l.setBlock(p, casco, Block.UPDATE_CLIENTS);
            l.setBlock(p.above(), casco, Block.UPDATE_CLIENTS);
            l.setBlock(p.above(2), luz, Block.UPDATE_CLIENTS);
        }
    }
}
