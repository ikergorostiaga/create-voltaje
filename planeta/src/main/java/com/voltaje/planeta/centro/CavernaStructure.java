package com.voltaje.planeta.centro;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voltaje.planeta.PlanetaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;

/** Una construcción en el suelo de una caverna: como el mundo tiene techo, el suelo se busca de arriba abajo por dentro del hueco. */
public class CavernaStructure extends Structure {

    public static final MapCodec<CavernaStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.pieza), Codec.INT.optionalFieldOf("hondo", 0).forGetter(s -> s.hondo)).apply(i, CavernaStructure::new));

    private final Holder<StructureTemplatePool> pieza;
    private final int hondo;

    public CavernaStructure(StructureSettings s, Holder<StructureTemplatePool> pieza, int hondo) {
        super(s);
        this.pieza = pieza;
        this.hondo = hondo;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        int x = ctx.chunkPos().getMiddleBlockX(), z = ctx.chunkPos().getMiddleBlockZ();
        int bajo = 999, alto = -999;
        // el centro y cuatro puntos alrededor: tiene que haber sitio y no estar en una cuesta
        for (int[] d : new int[][] { { 0, 0 }, { 10, 0 }, { -10, 0 }, { 0, 10 }, { 0, -10 } }) {
            int y = suelo(ctx.chunkGenerator().getBaseColumn(x + d[0], z + d[1], ctx.heightAccessor(), ctx.randomState()));
            if (y < 0)
                return Optional.empty();
            bajo = Math.min(bajo, y);
            alto = Math.max(alto, y);
        }
        if (alto - bajo > 9)
            return Optional.empty();
        return JigsawPlacement.addPieces(ctx, pieza, Optional.empty(), 1, new BlockPos(x, (bajo + alto) / 2 + 1 + hondo, z), false, Optional.empty(), 80, PoolAliasLookup.EMPTY, DimensionPadding.ZERO, LiquidSettings.APPLY_WATERLOGGING);
    }

    /** La altura del suelo de la caverna en esa columna, o -1 si no hay hueco o está bajo el magma. */
    private static int suelo(NoiseColumn c) {
        int aire = 0;
        for (int y = 170; y > SueloCentro.MAGMA; y--) {
            var st = c.getBlock(y);
            if (st.isAir())
                aire++;
            else
                return aire > 24 && st.getFluidState().isEmpty() ? y : -1;
        }
        return -1;
    }

    @Override
    public StructureType<?> type() {
        return PlanetaRegistro.CAVERNA.get();
    }
}
