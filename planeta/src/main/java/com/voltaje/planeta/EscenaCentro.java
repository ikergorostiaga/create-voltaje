package com.voltaje.planeta;

import java.util.List;

import com.mojang.datafixers.util.Pair;
import com.voltaje.planeta.centro.CapulloBlock;
import com.voltaje.planeta.centro.Centro;
import com.voltaje.planeta.centro.SueloCentro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;

/** Lleva a un administrador a ver cada sitio del Centro de la Tierra: /voltaje_planeta centro ver bosque_luminoso 0. Lo usan las fotos. */
final class EscenaCentro {

    static final List<String> SITIOS = List.of("bosque_luminoso", "cavernas_cristal", "mar_magma", "campamento_explorador", "nido_escorpion");

    private EscenaCentro() {
    }

    /** El suelo de la caverna en esa columna, o -1 si está cerrada. */
    private static int suelo(ServerLevel c, int x, int z) {
        NoiseColumn col = c.getChunkSource().getGenerator().getBaseColumn(x, z, c, c.getChunkSource().randomState());
        int aire = 0;
        for (int y = 170; y > 12; y--) {
            if (col.getBlock(y).isAir())
                aire++;
            else
                return aire > 45 ? y : -1;
        }
        return -1;
    }

    private static String bioma(ServerLevel c, int x, int z) {
        return c.getChunkSource().getGenerator().getBiomeSource().getNoiseBiome(x >> 2, 20, z >> 2, c.getChunkSource().randomState().sampler()).unwrapKey().map(k -> k.location().getPath()).orElse("");
    }

    static int ver(ServerPlayer p, String que, int cual) {
        ServerLevel c = p.server.getLevel(Centro.MUNDO);
        if (que.equals("campamento_explorador") || que.equals("nido_escorpion"))
            return construccion(p, c, que);
        // el sitio más abierto de unos cuantos: con el mismo bioma alrededor
        BlockPos mejor = null;
        double nota = -1;
        int salta = cual;
        for (int r = 0; r < 26 && nota < 60; r++)
            for (int i = -r; i <= r; i++)
                for (int j = -r; j <= r; j++) {
                    if (Math.max(Math.abs(i), Math.abs(j)) != r)
                        continue;
                    int x = i * 48, z = j * 48, y = suelo(c, x, z);
                    if (y < 0 || !bioma(c, x, z).equals(que) || !bioma(c, x + 24, z).equals(que) || !bioma(c, x, z + 24).equals(que) || !bioma(c, x - 24, z).equals(que))
                        continue;
                    double[] g = mira(c, x, y + 22, z);
                    if (g[1] > 60 && salta-- > 0)
                        continue;
                    if (g[1] > nota) {
                        nota = g[1];
                        mejor = new BlockPos(x, y + 22, z);
                    }
                }
        if (mejor == null)
            return 0;
        double[] g = mira(c, mejor.getX(), mejor.getY(), mejor.getZ());
        p.teleportTo(c, mejor.getX() + 0.5, mejor.getY(), mejor.getZ() + 0.5, (float) g[0], que.equals("mar_magma") ? 14 : 8);
        return 1;
    }

    /** Hacia dónde se ve más lejos desde ahí: el giro y los bloques. */
    private static double[] mira(ServerLevel c, int x, int y, int z) {
        double[] m = { 0, 0 };
        for (int k = 0; k < 16; k++) {
            float yaw = k * 22.5f;
            Vec3 d = Vec3.directionFromRotation(0, yaw);
            int n = 0;
            while (n < 13) {
                int s = suelo(c, Mth.floor(x + d.x * (n + 1) * 9), Mth.floor(z + d.z * (n + 1) * 9));
                if (s < 0 || s > y - 3)
                    break;
                n++;
            }
            if (n * 9 > m[1]) {
                m[0] = yaw;
                m[1] = n * 9;
            }
        }
        return m;
    }

    private static int construccion(ServerPlayer p, ServerLevel c, String que) {
        Holder<Structure> h = c.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, VoltajePlaneta.rl(que)));
        Pair<BlockPos, Holder<Structure>> r = c.getChunkSource().getGenerator().findNearestMapStructure(c, HolderSet.direct(h), BlockPos.ZERO, 14, false);
        if (r == null)
            return 0;
        var trozo = c.getChunk(r.getFirst());
        var st = c.structureManager().getStartForStructure(net.minecraft.core.SectionPos.bottomOf(trozo), h.value(), trozo);
        if (st == null)
            return 0;
        var caja = st.getBoundingBox();
        BlockPos m = caja.getCenter();
        for (int x = (m.getX() >> 4) - 3; x <= (m.getX() >> 4) + 3; x++)
            for (int z = (m.getZ() >> 4) - 3; z <= (m.getZ() >> 4) + 3; z++)
                c.getChunk(x, z);
        // desde donde se vea de más lejos sin nada por medio
        Vec3 centro = Vec3.atCenterOf(new BlockPos(m.getX(), caja.minY() + 4, m.getZ()));
        double nota = -1;
        Vec3 sitio = centro.add(0, 12, 0);
        for (int k = 0; k < 16; k++)
            for (double lejos = que.startsWith("nido") ? 25 : 17; lejos > 6; lejos -= 2)
                for (int alto = 6; alto <= 16; alto += 2) {
                    Vec3 q = centro.add(Math.cos(k * Math.PI / 8) * lejos, alto, Math.sin(k * Math.PI / 8) * lejos);
                    if (!c.noCollision(net.minecraft.world.phys.AABB.ofSize(q, 6, 5, 6)))
                        continue;
                    int ve = 0;
                    for (int i = -1; i <= 1; i++)
                        for (int j = -1; j <= 1; j++) {
                            Vec3 a = centro.add(i * 6, 0, j * 6);
                            Vec3 toca = c.clip(new net.minecraft.world.level.ClipContext(q, a, net.minecraft.world.level.ClipContext.Block.VISUAL, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getLocation();
                            ve += toca.distanceTo(a) < 5 ? 1 : 0;
                        }
                    double n = ve * 10 + lejos - Math.abs(alto - 9) * 0.5;
                    if (n > nota) {
                        nota = n;
                        sitio = q;
                    }
                }
        Vec3 d = centro.subtract(sitio);
        p.teleportTo(c, sitio.x, sitio.y - p.getEyeHeight(), sitio.z, (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG), (float) (-Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG));
        return 1;
    }

    /** Pone al que lo pide al lado del capullo del nido más cercano y lo rompe. */
    static int despertar(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-34, -22, -34), p.blockPosition().offset(34, 6, 34)))
            if (l.getBlockState(q).is(PlanetaBlocks.CAPULLO.get())) {
                BlockPos c = q.immutable();
                p.teleportTo(l, c.getX() - 6.5, c.getY(), c.getZ() - 3.5, -62, -4);
                return CapulloBlock.despertar(l, c) ? 1 : 0;
            }
        return 0;
    }

    /** El suelo llano más cercano al que lo pide, para poner allí a los bichos y a él delante. */
    static int alSuelo(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        for (int r = 0; r < 40; r += 2)
            for (int k = 0; k < 16; k++) {
                int x = Mth.floor(p.getX() + Math.cos(k * Math.PI / 8) * r), z = Mth.floor(p.getZ() + Math.sin(k * Math.PI / 8) * r), y = p.getBlockY();
                while (y > SueloCentro.MAGMA && l.getBlockState(new BlockPos(x, y, z)).getCollisionShape(l, new BlockPos(x, y, z)).isEmpty())
                    y--;
                boolean llano = y > SueloCentro.MAGMA + 2;
                for (int i = -2; i <= 2 && llano; i++)
                    for (int j = 0; j <= 9 && llano; j++) {
                        BlockPos q = new BlockPos(x + i, y, z + j);
                        llano = !l.getBlockState(q).getCollisionShape(l, q).isEmpty() && l.getBlockState(q.above()).getCollisionShape(l, q.above()).isEmpty() && l.getBlockState(q.above(2)).getCollisionShape(l, q.above(2)).isEmpty();
                    }
                if (llano) {
                    p.teleportTo(l, x + 0.5, y + 1, z + 0.5, 0, 14);
                    return 1;
                }
            }
        return 0;
    }
}
