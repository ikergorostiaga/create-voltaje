package com.voltaje.planeta.desastre;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.estacion.SismografoBlockEntity;
import com.voltaje.planeta.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Un terremoto: el suelo tiembla, se abren grietas, saltan los cristales y se caen trozos de los techos que no están reforzados. */
public class Terremoto extends Desastre {

    /** Una grieta que se va abriendo desde el centro hacia las dos puntas. */
    private final class Fisura {
        final double x, z, rumbo, largo, ancho, hondo, onda;
        int por = 0;

        Fisura(double x, double z, double rumbo, RandomSource r) {
            this.x = x;
            this.z = z;
            this.rumbo = rumbo;
            largo = (14 + 9 * fuerza) * (0.8 + r.nextDouble() * 0.4);
            ancho = 0.7 + 0.42 * fuerza;
            hondo = 7 + 4 * fuerza;
            onda = r.nextDouble() * 100;
        }

        boolean abierta() {
            return por > largo;
        }

        /** Un paso más por cada lado. */
        void abrir(ServerLevel l, RandomSource r) {
            columna(l, por, r);
            if (por > 0)
                columna(l, -por, r);
            por++;
        }

        private void columna(ServerLevel l, double s, RandomSource r) {
            double queda = 1 - Math.abs(s) / largo;
            if (queda <= 0)
                return;
            // la línea va a tirones: dos ondas y un poco de azar
            double lado = Math.sin(s * 0.21 + onda) * 2.6 + Math.sin(s * 0.63 + onda * 1.7) * 1.1;
            double cx = x + Math.cos(rumbo) * s - Math.sin(rumbo) * lado, cz = z + Math.sin(rumbo) * s + Math.cos(rumbo) * lado;
            double w = ancho * Math.pow(queda, 0.6) * (0.75 + 0.5 * r.nextDouble()), h = hondo * (1 - (1 - queda) * (1 - queda));
            int n = Mth.ceil(w);
            for (int i = -n; i <= n; i++) {
                double t = i / (w + 0.5);
                if (Math.abs(t) >= 1)
                    continue;
                for (int j = 0; j < 2; j++) {
                    // dos puntos por paso, para que en diagonal no queden huecos
                    int bx = Mth.floor(cx - Math.sin(rumbo) * i + Math.cos(rumbo) * j * 0.5), bz = Mth.floor(cz + Math.cos(rumbo) * i + Math.sin(rumbo) * j * 0.5);
                    pozo(l, bx, bz, h * (1 - t * t) * (0.85 + 0.3 * r.nextDouble()), i == 0, r);
                }
            }
        }

        private void pozo(ServerLevel l, int bx, int bz, double h, boolean centro, RandomSource r) {
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(bx, 0, bz);
            if (!l.isLoaded(p))
                return;
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1, techo = y;
            // si encima hay un árbol o una casa, se hunde también, pero la hondura se cuenta desde el suelo
            while (y > l.getMinBuildHeight() + 6 && !delSuelo(l.getBlockState(p.setY(y))) && techo - y < 40)
                y--;
            if (!l.getBlockState(p.setY(y + 1)).getFluidState().isEmpty())
                return;
            int fondo = Math.max(l.getMinBuildHeight() + 6, y - (int) h);
            BlockState antes = l.getBlockState(p.setY(y));
            for (int k = techo; k > fondo; k--) {
                p.setY(k);
                BlockState st = l.getBlockState(p);
                if (st.isAir())
                    continue;
                if (!st.getFluidState().isEmpty() || !Proteccion.tocable(l, p, st))
                    return;
                l.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                if (k < y - 2 && r.nextInt(26) == 0)
                    cristal(l, p.immutable(), r);
            }
            if (centro && fuerza >= 4 && r.nextInt(3) > 0)
                l.setBlock(p.setY(fondo).immutable(), fuerza == 5 ? Blocks.LAVA.defaultBlockState() : Blocks.MAGMA_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
            if (r.nextInt(5) == 0) {
                l.levelEvent(2001, new BlockPos(bx, y, bz), Block.getId(antes));
                l.playSound(null, bx, y, bz, PlanetaRegistro.SON_CRUJIDO.get(), SoundSource.BLOCKS, 2, 0.7f + r.nextFloat() * 0.5f);
            }
        }

        /** En la pared recién abierta asoman cristales. */
        private void cristal(ServerLevel l, BlockPos p, RandomSource r) {
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r);
            BlockPos pared = p.relative(d);
            BlockState st = l.getBlockState(pared);
            if (st.is(BlockTags.BASE_STONE_OVERWORLD) && st.isFaceSturdy(l, pared, d.getOpposite()))
                l.setBlock(p, PlanetaBlocks.CUMULO.getDefaultState().setValue(AmethystClusterBlock.FACING, d.getOpposite()), Block.UPDATE_ALL);
        }
    }

    private static boolean delSuelo(BlockState st) {
        return st.is(BlockTags.DIRT) || st.is(BlockTags.BASE_STONE_OVERWORLD) || st.is(BlockTags.BASE_STONE_NETHER) || st.is(BlockTags.SAND) || st.is(BlockTags.TERRACOTTA) || st.is(Blocks.GRAVEL)
                || st.is(Blocks.SANDSTONE) || st.is(Blocks.END_STONE) || st.is(Blocks.SNOW_BLOCK);
    }

    private final List<Fisura> fisuras = new ArrayList<>();
    private int caidos = 0;

    public Terremoto(int fuerza, int espera, Vec3 sitio, Vec3 meta, double rumbo) {
        super(Tipo.TERREMOTO, fuerza, espera, sitio, meta, rumbo);
    }

    public int dura() {
        return 220 + fuerza * 90;
    }

    @Override
    public double alcance() {
        return 60 + fuerza * 22;
    }

    /** Antes del grande hay pequeños temblores, cada vez más seguidos. */
    @Override
    protected void antes(ServerLevel l) {
        int cada = espera > 900 ? 300 : espera > 300 ? 140 : 70;
        if (espera % cada == 0 && espera > 20) {
            float f = 0.10f + 0.12f * (1 - espera / 1800f) * fuerza;
            Red.temblar(l, sitio, f, 26, (float) alcance());
            SismografoBlockEntity.sentir(l, sitio, 12 + fuerza * 5, alcance() * 2);
            if (espera < 900)
                l.playSound(null, sitio.x, sitio.y, sitio.z, PlanetaRegistro.SON_TERREMOTO.get(), SoundSource.AMBIENT, 1.5f, 0.6f);
        }
        // los animales lo notan antes que nadie
        if (espera < 500 && espera % 60 == 0)
            for (var a : l.getEntitiesOfClass(net.minecraft.world.entity.animal.Animal.class, new AABB(sitio, sitio).inflate(alcance() * 0.6, 40, alcance() * 0.6)))
                if (!a.isPassenger() && !a.isVehicle() && a.getNavigation().isDone()) {
                    Vec3 d = a.position().subtract(sitio).multiply(1, 0, 1);
                    d = d.lengthSqr() < 1 ? new Vec3(1, 0, 0) : d.normalize();
                    a.getNavigation().moveTo(a.getX() + d.x * 14, a.getY(), a.getZ() + d.z * 14, 1.7);
                }
    }

    @Override
    protected void empezar(ServerLevel l) {
        RandomSource r = l.getRandom();
        int n = 1 + fuerza / 2 + (fuerza >= 4 ? 1 : 0);
        for (int i = 0; i < n; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = i == 0 ? 0 : 14 + r.nextDouble() * 26;
            fisuras.add(new Fisura(sitio.x + Math.cos(a) * d, sitio.z + Math.sin(a) * d, i == 0 ? rumbo : r.nextDouble() * Math.PI, r));
        }
        l.playSound(null, sitio.x, sitio.y, sitio.z, PlanetaRegistro.SON_TERREMOTO.get(), SoundSource.AMBIENT, 6 + fuerza * 2, 0.85f);
    }

    /** De 0 a 1: sube deprisa y se va apagando. */
    private float ahora() {
        float t = edad / (float) dura();
        return Mth.clamp(edad / 40f, 0, 1) * (t < 0.6f ? 1 : Math.max(0, (1 - t) / 0.4f));
    }

    @Override
    protected boolean seguir(ServerLevel l) {
        float k = ahora();
        RandomSource r = l.getRandom();
        if (edad % 8 == 0) {
            Red.temblar(l, sitio, (0.5f + 0.42f * fuerza) * k, 22, (float) alcance());
            SismografoBlockEntity.sentir(l, sitio, (int) ((36 + fuerza * 13) * k), alcance() * 4);
        }
        if (edad % 90 == 0)
            l.playSound(null, sitio.x, sitio.y, sitio.z, PlanetaRegistro.SON_TERREMOTO.get(), SoundSource.AMBIENT, 6 + fuerza * 2, 0.8f + r.nextFloat() * 0.15f);
        boolean rompe = Proteccion.rompe(l);
        if (rompe && edad > 50 && edad % 2 == 0)
            for (Fisura f : fisuras)
                if (!f.abierta())
                    f.abrir(l, r);
        if (edad % 5 == 0)
            sacudir(l, r, k);
        if (rompe && k > 0.3f)
            for (ServerPlayer p : l.players())
                if (p.position().subtract(sitio).horizontalDistance() < alcance())
                    techos(l, p.blockPosition(), r);
        if (edad < dura())
            return false;
        for (ServerPlayer p : l.players())
            if (fuerza >= 3 && p.isAlive() && !p.isSpectator() && p.position().subtract(sitio).horizontalDistance() < alcance() * 0.7)
                LogrosPlaneta.dar(p, "terremoto");
        // a veces queda una réplica
        if (fuerza >= 3 && r.nextInt(5) < 2)
            Desastres.de(l).poner(new Terremoto(fuerza - 2, 1200, Desastres.suelo(l, sitio.add(r.nextGaussian() * 18, 0, r.nextGaussian() * 18)), meta, r.nextDouble() * Math.PI));
        return true;
    }

    /** Los que están de pie en el suelo pierden el equilibrio. */
    private void sacudir(ServerLevel l, RandomSource r, float k) {
        double a = alcance();
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(sitio, sitio).inflate(a, 60, a), v -> v.onGround() && !v.isPassenger())) {
            if (v instanceof Player p && (p.isCreative() || p.isSpectator()) || Proteccion.cubre(l, v.blockPosition()))
                continue;
            double f = (0.03 + 0.024 * fuerza) * k * (1 - v.position().subtract(sitio).horizontalDistance() / a);
            if (f <= 0)
                continue;
            v.push(r.nextGaussian() * f, r.nextInt(4) == 0 ? f : 0, r.nextGaussian() * f);
            if (v instanceof ServerPlayer)
                v.hurtMarked = true;
        }
    }

    /** Alrededor de un sitio: saltan los cristales y se sueltan trozos de techo. */
    public void techos(ServerLevel l, BlockPos c, RandomSource r) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 16 + fuerza * 14; i++) {
            p.set(c.getX() + r.nextInt(45) - 22, c.getY() + r.nextInt(20) - 5, c.getZ() + r.nextInt(45) - 22);
            BlockState st = l.getBlockState(p);
            if (st.isAir() || !Proteccion.tocable(l, p, st))
                continue;
            if (st.getSoundType(l, p, null) == net.minecraft.world.level.block.SoundType.GLASS) {
                if (fuerza >= 2 && r.nextInt(3) == 0)
                    l.destroyBlock(p, false);
                continue;
            }
            // un techo: aire debajo, y que haya sitio para que alguien pase
            if (caidos >= fuerza * 45 || !Proteccion.seCae(l, p, st, fuerza) || !l.getBlockState(p.below()).isAir() || !l.getBlockState(p.below(2)).isAir() || r.nextInt(3) != 0)
                continue;
            BlockPos q = p.immutable();
            l.levelEvent(2001, q, Block.getId(st));
            FallingBlockEntity b = FallingBlockEntity.fall(l, q, st);
            b.setHurtsEntities(1, 8 + fuerza * 2);
            caidos++;
        }
    }
}
