package com.voltaje.planeta.centro;

import com.mojang.serialization.Codec;
import com.voltaje.planeta.PlanetaBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.Vec3;

/**
 * Un ramo de cristales gigantes: uno grande, como una torre de seis caras acabada en punta, y unos cuantos más pequeños inclinados a su
 * alrededor. Salen del suelo o cuelgan del techo. Los de una misma zona son casi todos del mismo color.
 */
public class CristalFeature extends Feature<NoneFeatureConfiguration> {

    /** Lo más lejos que se puede poner un bloque desde el centro sin salirse de los trozos que se están haciendo. */
    private static final double SITIO = 15;

    public CristalFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    /** El color de esa zona: 0 a 3. */
    public static int color(int x, int z) {
        long h = SueloCentro.mezcla(Math.floorDiv(x, 112) * 341873128712L ^ Math.floorDiv(z, 112) * 132897987541L ^ 0x5EEDL);
        return (int) (SueloCentro.parte(h, 0) * 3.999);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        WorldGenLevel l = ctx.level();
        RandomSource r = ctx.random();
        boolean techo = r.nextInt(3) == 0;
        BlockPos c = apoyo(l, ctx.origin(), techo);
        if (c == null)
            return false;
        int color = r.nextInt(7) == 0 ? r.nextInt(4) : color(c.getX(), c.getZ());
        Vec3 sale = new Vec3(0, techo ? -1 : 1, 0);
        double largo = 12 + r.nextDouble() * r.nextDouble() * 24, radio = 1.5 + largo / 15;
        torre(l, r, c, sale, largo, radio, 0.45, color);
        int hijos = 2 + r.nextInt(5);
        for (int i = 0; i < hijos; i++) {
            BlockPos q = c.offset(Mth.nextInt(r, -4, 4), 0, Mth.nextInt(r, -4, 4));
            torre(l, r, q, sale, largo * (0.25 + 0.35 * r.nextDouble()), Math.max(1.1, radio * (0.35 + 0.3 * r.nextDouble())), 0.95, color);
        }
        brotes(l, r, c, color, techo);
        return true;
    }

    /** Desde ese punto, el primer suelo hacia abajo o el primer techo hacia arriba. */
    static BlockPos apoyo(WorldGenLevel l, BlockPos de, boolean techo) {
        BlockPos.MutableBlockPos p = de.mutable();
        if (!l.getBlockState(p).isAir())
            return null;
        int d = techo ? 1 : -1;
        for (int i = 0; i < 150; i++) {
            p.move(0, d, 0);
            if (l.isOutsideBuildHeight(p))
                return null;
            BlockState st = l.getBlockState(p);
            if (!st.getFluidState().isEmpty())
                return null;
            if (!st.isAir())
                return st.isCollisionShapeFullBlock(l, p) ? p.immutable() : null;
        }
        return null;
    }

    private static void torre(WorldGenLevel l, RandomSource r, BlockPos c, Vec3 sale, double largo, double radio, double tumba, int color) {
        // cuanto más larga, más derecha: así cabe entera
        double angulo = Math.min(r.nextDouble() * tumba, Math.asin(Mth.clamp((SITIO - 4 - radio) / largo, 0.05, 0.95))), giro = r.nextDouble() * Math.PI * 2;
        Vec3 eje = new Vec3(Math.sin(angulo) * Math.cos(giro), sale.y * Math.cos(angulo), Math.sin(angulo) * Math.sin(giro));
        Vec3 u = eje.cross(new Vec3(0.3, 0.2, 0.9)).normalize(), v = eje.cross(u), base = c.getCenter();
        Vec3[] caras = new Vec3[3];
        for (int i = 0; i < 3; i++)
            caras[i] = u.scale(Math.cos(i * Math.PI / 3)).add(v.scale(Math.sin(i * Math.PI / 3)));
        Vec3 punta = base.add(eje.scale(largo)), raiz = base.subtract(eje.scale(3));
        int m = Mth.ceil(radio) + 1;
        BlockPos a = BlockPos.containing(Math.min(raiz.x, punta.x) - m, Math.min(raiz.y, punta.y) - m, Math.min(raiz.z, punta.z) - m);
        BlockPos b = BlockPos.containing(Math.max(raiz.x, punta.x) + m, Math.max(raiz.y, punta.y) + m, Math.max(raiz.z, punta.z) + m);
        BlockState st = PlanetaBlocks.CRISTALES.get(color).getDefaultState();
        double filo = radio * 2.1;
        for (BlockPos q : BlockPos.betweenClosed(a, b)) {
            Vec3 d = q.getCenter().subtract(base);
            double t = d.dot(eje);
            if (t < -3 || t > largo)
                continue;
            double lejos = 0;
            for (Vec3 cara : caras)
                lejos = Math.max(lejos, Math.abs(d.dot(cara)));
            // la punta no es un cono perfecto: se afila por un lado antes que por el otro
            double ancho = t > largo - filo ? radio * (largo - t + d.dot(u) * 0.35) / filo : radio;
            if (lejos > ancho || l.isOutsideBuildHeight(q) || !l.ensureCanWrite(q))
                continue;
            BlockState hay = l.getBlockState(q);
            if (hay.isAir() || t < 1 && !hay.is(net.minecraft.world.level.block.Blocks.BEDROCK) && !hay.is(PlanetaBlocks.CAPULLO.get()))
                l.setBlock(q, st, 2);
        }
    }

    /** Alrededor, los brotes pequeños pegados a la roca. */
    private static void brotes(WorldGenLevel l, RandomSource r, BlockPos c, int color, boolean techo) {
        BlockState st = PlanetaBlocks.BROTES.get(color).getDefaultState();
        for (int i = 0; i < 46; i++) {
            BlockPos q = c.offset(Mth.nextInt(r, -9, 9), Mth.nextInt(r, -4, 4), Mth.nextInt(r, -9, 9));
            if (!l.getBlockState(q).isAir())
                continue;
            for (Direction d : Direction.values()) {
                BlockPos detras = q.relative(d.getOpposite());
                if (l.getBlockState(detras).isFaceSturdy(l, detras, d)) {
                    l.setBlock(q, st.setValue(AmethystClusterBlock.FACING, d), 2);
                    break;
                }
            }
        }
    }
}
