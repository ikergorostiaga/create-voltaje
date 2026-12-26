package com.voltaje.espacio.europa;

import com.mojang.serialization.Codec;
import com.voltaje.espacio.EspacioBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

/**
 * La vida del fondo del mar de Europa, trozo a trozo de mundo: bosques de algas de luz, jardines de coral, campos de fumarolas con sus
 * gusanos de tubo y llanuras de barro casi vacías con nódulos de metal. Un ruido muy grande decide qué toca, para que cada cosa ocupe
 * sitios enteros y se pueda buscar.
 */
public class FondoEuropaFeature extends Feature<NoneFeatureConfiguration> {

    private static final int ALTO = 112;
    private static final SimplexNoise QUE = new SimplexNoise(RandomSource.create(1610)), CLAROS = new SimplexNoise(RandomSource.create(1979));

    public FondoEuropaFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel level = ctx.level();
        RandomSource r = ctx.random();
        BlockPos o = ctx.origin();
        int x0 = o.getX() & ~15, z0 = o.getZ() & ~15;
        double que = QUE.getValue(x0 * 0.0075, z0 * 0.0075);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        barro(level, r, x0, z0, que < -0.45);
        // las fumarolas van por el lado más bajo del ruido, y siempre en grupo
        if (que < -0.45)
            for (int i = 0; i < 1 + r.nextInt(3); i++)
                if (suelo(level, p.set(x0 + 2 + r.nextInt(12), 0, z0 + 2 + r.nextInt(12))))
                    chimenea(level, r, p.immutable());
        for (int i = 0; i < 70; i++) {
            int x = x0 + r.nextInt(16), z = z0 + r.nextInt(16);
            double claro = CLAROS.getValue(x * 0.06, z * 0.06);
            if (!suelo(level, p.set(x, 0, z)))
                continue;
            boolean barro = level.getBlockState(p.below()).is(EspacioBlocks.SEDIMENTO.get());
            if (que < -0.45) {
                if (claro > 0.1)
                    pila(level, r, p, EspacioBlocks.GUSANO_TUBO.getDefaultState(), 1 + r.nextInt(3));
            } else if (que > 0.3) {
                // el bosque de algas, con claros; las más altas, en medio
                if (claro > -0.15)
                    pila(level, r, p, EspacioBlocks.ALGA.getDefaultState(), 3 + r.nextInt(5) + Mth.floor(Math.max(0, claro) * 14));
            } else if (que > -0.05) {
                if (claro > 0.05 || r.nextInt(12) == 0)
                    pila(level, r, p, EspacioBlocks.CORAL.getDefaultState(), 1);
            } else if (barro && r.nextInt(16) == 0) {
                level.setBlock(p.below(), EspacioBlocks.NODULO.getDefaultState(), 2);
                if (r.nextBoolean())
                    level.setBlock(p, EspacioBlocks.NODULO.getDefaultState(), 2);
            } else if (r.nextInt(40) == 0)
                pila(level, r, p, EspacioBlocks.CORAL.getDefaultState(), 1);
        }
        return true;
    }

    /** El barro del fondo: más hondo en lo llano, y nada en las cuestas, donde se ve la roca. En los campos de fumarolas hay piedra tostada. */
    private static void barro(WorldGenLevel level, RandomSource r, int x0, int z0, boolean caliente) {
        int[] alto = new int[256];
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 256; i++)
            alto[i] = suelo(level, p.set(x0 + (i >> 4), 0, z0 + (i & 15))) ? p.getY() - 1 : -1;
        for (int i = 0; i < 256; i++) {
            int x = i >> 4, z = i & 15, y = alto[i];
            if (y < 0)
                continue;
            int cuesta = 0;
            for (int j : new int[] { x > 0 ? i - 16 : i, x < 15 ? i + 16 : i, z > 0 ? i - 1 : i, z < 15 ? i + 1 : i })
                if (alto[j] >= 0)
                    cuesta = Math.max(cuesta, Math.abs(alto[j] - y));
            double mancha = CLAROS.getValue((x0 + x) * 0.045 + 300, (z0 + z) * 0.045);
            if (cuesta > 1 || cuesta == 1 && mancha > 0.35)
                continue;
            BlockState st = caliente && mancha > -0.1 ? EspacioBlocks.ROCA_FUMAROLA.getDefaultState() : EspacioBlocks.SEDIMENTO.getDefaultState();
            for (int k = 0; k < 2 + (mancha < 0 ? 1 : 0); k++)
                if (level.getBlockState(p.set(x0 + x, y - k, z0 + z)).is(EspacioBlocks.ROCA_EUROPEA.get()))
                    level.setBlock(p, caliente && k == 0 && r.nextInt(38) == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : st, 2);
        }
    }

    /** Baja p hasta el primer hueco con agua encima del fondo. Dice si lo hay. */
    private static boolean suelo(WorldGenLevel level, BlockPos.MutableBlockPos p) {
        p.setY(ALTO);
        if (!level.getBlockState(p).is(Blocks.WATER))
            return false;
        while (p.getY() > 6 && level.getBlockState(p).is(Blocks.WATER))
            p.move(0, -1, 0);
        p.move(0, 1, 0);
        return p.getY() > 7;
    }

    private static void pila(WorldGenLevel level, RandomSource r, BlockPos p, BlockState st, int alto) {
        if (!level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP) || level.getBlockState(p.below()).is(EspacioBlocks.FUMAROLA.get()))
            return;
        for (int i = 0; i < alto; i++) {
            BlockPos q = p.above(i);
            boolean mas = i + 1 < alto && level.getBlockState(q.above()).is(Blocks.WATER) && q.getY() < ALTO;
            if (!level.getBlockState(q).is(Blocks.WATER))
                return;
            level.setBlock(q, st.setValue(PlantaAbisalBlock.AGUA, true).setValue(PlantaAbisalBlock.PUNTA, !mas), 2);
            if (!mas)
                return;
        }
    }

    /** Una chimenea de roca, más ancha abajo, con la fumarola en la boca y a veces otra más baja pegada. */
    private static void chimenea(WorldGenLevel level, RandomSource r, BlockPos base) {
        int alto = 4 + r.nextInt(8);
        double ancho = 1.2 + r.nextDouble() * 1.1;
        for (BlockPos q : BlockPos.betweenClosed(base.offset(-3, -2, -3), base.offset(3, alto, 3))) {
            double h = Math.max(0, q.getY() - base.getY()) / (double) alto, radio = ancho * (1 - h) + 0.55 + (r.nextDouble() - 0.5) * 0.6 * (1 - h);
            double d = Math.sqrt(Mth.square(q.getX() - base.getX()) + Mth.square(q.getZ() - base.getZ()));
            if (d <= radio && level.getBlockState(q).getDestroySpeed(level, q) >= 0)
                level.setBlock(q, h < 0.25 && r.nextInt(7) == 0 ? Blocks.MAGMA_BLOCK.defaultBlockState() : EspacioBlocks.ROCA_FUMAROLA.getDefaultState(), 2);
        }
        level.setBlock(base.above(alto), EspacioBlocks.FUMAROLA.getDefaultState(), 2);
        if (r.nextBoolean()) {
            BlockPos q = base.offset(r.nextBoolean() ? 1 : -1, 0, r.nextBoolean() ? 1 : -1);
            int bajo = 1 + r.nextInt(Math.max(1, alto - 2));
            for (int i = 0; i < bajo; i++)
                level.setBlock(q.above(i), EspacioBlocks.ROCA_FUMAROLA.getDefaultState(), 2);
            if (level.getBlockState(q.above(bajo + 1)).is(Blocks.WATER))
                level.setBlock(q.above(bajo), EspacioBlocks.FUMAROLA.getDefaultState(), 2);
        }
        level.setBlock(base.above(alto + 1), Blocks.WATER.defaultBlockState(), 2);
    }
}
