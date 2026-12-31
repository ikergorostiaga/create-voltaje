package com.voltaje.planeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.datafixers.util.Pair;
import com.voltaje.planeta.centro.CapulloBlock;
import com.voltaje.planeta.centro.Centro;
import com.voltaje.planeta.centro.EscorpionEntity;
import com.voltaje.planeta.centro.GeodonEntity;
import com.voltaje.planeta.centro.GuanteItem;
import com.voltaje.planeta.centro.Rayo;
import com.voltaje.planeta.centro.TopoEntity;
import com.voltaje.planeta.centro.TuneladoraEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Las pruebas del Centro de la Tierra: dos túneles y un viaje hacia abajo en el mundo plano, cómo sale el mundo de debajo, y sus bichos. */
final class PruebaCentro {

    private static final int Y = -60;
    private static final BlockPos TUNEL = new BlockPos(1330, Y, 1130), ANCHO = new BlockPos(1330, Y, 1150), POZO = new BlockPos(1320, Y, 1172), RUEDO = new BlockPos(1370, Y, 1172), PARED = new BlockPos(1320, Y, 1190);
    private static float vidaDura, vidaBlanda;
    private static int muroAntes;
    private static boolean rayo, traido, mareado;

    private PruebaCentro() {
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack(), "say " + (bien ? "OK " : "FALLO ") + que);
    }

    private static void llena(ServerLevel l, BlockPos a, BlockPos b, BlockState st) {
        for (BlockPos p : BlockPos.betweenClosed(a, b))
            l.setBlock(p, st, Block.UPDATE_CLIENTS);
    }

    private static int cuenta(ServerLevel l, Block que, BlockPos a, BlockPos b) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(a, b))
            if (l.getBlockState(p).is(que))
                n++;
        return n;
    }

    private static <T extends Entity> T pon(ServerLevel l, EntityType<T> t, Vec3 p, float yaw, String marca) {
        T e = t.create(l);
        e.moveTo(p.x, p.y, p.z, yaw, 0);
        // la marca "luna" la respetan las limpiezas de las otras pruebas
        e.addTag("luna");
        e.addTag("centro");
        e.addTag(marca);
        if (e instanceof Mob m)
            m.setPersistenceRequired();
        l.addFreshEntity(e);
        return e;
    }

    private static List<Entity> marcados(ServerLevel l, String marca) {
        List<Entity> r = new ArrayList<>();
        for (Entity e : l.getAllEntities())
            if (e != null && e.getTags().contains(marca))
                r.add(e);
        return r;
    }

    /** La hace avanzar taladrando, como si alguien apretara hacia delante. */
    private static int avanza(ServerLevel l, TuneladoraEntity t, int ticks, float pitch, double hastaY) {
        t.setXRot(pitch);
        int i = 0;
        for (double x = t.getX(); i < ticks && t.getY() > hastaY && t.getX() < x + 17; i++)
            if (t.taladrar(l, null) == 0)
                t.setPos(t.position().add(Vec3.directionFromRotation(pitch, t.getYRot()).scale(t.carbonado() ? 0.26 : 0.17)));
        return i;
    }

    static int preparar(ServerLevel l) {
        for (int x = 1296; x < 1408; x += 16)
            for (int z = 1104; z < 1216; z += 16)
                l.setChunkForced(x >> 4, z >> 4, true);
        // dos montes de piedra, uno para cada broca
        for (BlockPos p : List.of(TUNEL, ANCHO))
            llena(l, p.offset(4, 0, -5), p.offset(20, 8, 5), Blocks.STONE.defaultBlockState());
        TuneladoraEntity t = pon(l, PlanetaRegistro.TUNELADORA.get(), Vec3.atBottomCenterOf(TUNEL), -90, "tunel"), g = pon(l, PlanetaRegistro.TUNELADORA.get(), Vec3.atBottomCenterOf(ANCHO), -90, "tunel");
        t.setEnergia(TuneladoraEntity.CAPACIDAD);
        g.setEnergia(TuneladoraEntity.CAPACIDAD);
        g.ponerCarbonado(true);
        int tarda = avanza(l, t, 400, 0, -1000), tardaCarb = avanza(l, g, 400, 0, -1000);
        BlockPos a = TUNEL.offset(6, 0, -1), b = TUNEL.offset(10, 2, 1);
        int hueco = cuenta(l, Blocks.AIR, a, b), fuera = cuenta(l, Blocks.STONE, a.offset(0, 0, -1), b.offset(0, 0, -2)) + cuenta(l, Blocks.STONE, a.offset(0, 3, 0), b.offset(0, 1, 0));
        decir(l, hueco == 45, "la tuneladora abre un túnel de tres por tres (" + hueco + " de 45)");
        decir(l, fuera == 30, "y no toca lo de alrededor (" + fuera + " de 30)");
        int piedras = 0;
        for (ItemStack s : t.bodega().getItems())
            piedras += s.is(Items.COBBLESTONE) ? s.getCount() : 0;
        decir(l, piedras >= 45 && t.getEnergia() == TuneladoraEntity.CAPACIDAD - piedras * 220, "lo que saca va a la bodega y gasta energía (" + piedras + " piedras)");
        int ancho = cuenta(l, Blocks.AIR, ANCHO.offset(6, 0, -2), ANCHO.offset(10, 4, 2));
        decir(l, ancho == 125 && tardaCarb < tarda, "con la broca de carbonado, de cinco por cinco (" + ancho + " de 125) y más deprisa (" + tardaCarb + " ticks en vez de " + tarda + ")");
        ServerLevel c = l.getServer().getLevel(Centro.MUNDO);
        c.setChunkForced(POZO.getX() >> 4, POZO.getZ() >> 4, true);
        // hacia abajo, con un cerdo dentro: atraviesa la piedra base y viaja sola
        TuneladoraEntity v = pon(l, PlanetaRegistro.TUNELADORA.get(), Vec3.atBottomCenterOf(POZO), 0, "viajera");
        v.setEnergia(500_000);
        Mob cerdo = pon(l, EntityType.PIG, Vec3.atBottomCenterOf(POZO), 0, "viajero");
        cerdo.startRiding(v, true);
        avanza(l, v, 600, 78, l.getMinBuildHeight() + 1.3);
        decir(l, v.getY() <= l.getMinBuildHeight() + 1.35 && l.getBlockState(new BlockPos(v.getBlockX(), l.getMinBuildHeight(), v.getBlockZ())).is(Blocks.BEDROCK), "llega al fondo del mundo sin romper la última capa");
        // el ruedo del escorpión, un geodón contra una pared y un topo que cava
        l.setBlockAndUpdate(RUEDO, PlanetaBlocks.CAPULLO.getDefaultState());
        llena(l, RUEDO.offset(9, 0, -3), RUEDO.offset(9, 6, 3), PlanetaBlocks.CRISTALES.get(1).getDefaultState());
        boolean sale = CapulloBlock.despertar(l, RUEDO);
        for (EscorpionEntity e : l.getEntitiesOfClass(EscorpionEntity.class, new AABB(RUEDO).inflate(4))) {
            e.addTag("luna");
            e.addTag("centro");
            e.addTag("escorpion");
        }
        decir(l, sale && !marcados(l, "escorpion").isEmpty() && l.getBlockState(RUEDO).isAir(), "del capullo sale el escorpión");
        llena(l, PARED.offset(9, 0, -3), PARED.offset(9, 3, 3), Blocks.STONE.defaultBlockState());
        GeodonEntity d = pon(l, PlanetaRegistro.GEODON.get(), Vec3.atBottomCenterOf(PARED), -90, "geodon");
        d.rodarHacia(new Vec3(1, 0, 0));
        TopoEntity o = pon(l, PlanetaRegistro.TOPO.get(), Vec3.atBottomCenterOf(PARED.offset(0, 0, 14)), 0, "topo");
        o.setTame(true, true);
        o.cavar();
        // el guante, con un jugador de mentira
        FakePlayer f = FakePlayerFactory.getMinecraft(l);
        f.moveTo(PARED.getX() + 40.5, Y, PARED.getZ() + 0.5, 0, 0);
        boolean puas = GuanteItem.puas(l, f);
        f.moveTo(PARED.getX() + 50.5, Y, PARED.getZ() + 0.5, 0, 0);
        boolean muro = GuanteItem.muro(l, f);
        muroAntes = cuenta(l, PlanetaBlocks.ROCA_ALZADA.get(), PARED.offset(40, 0, -4), PARED.offset(60, 6, 10));
        decir(l, puas && muro && muroAntes >= 20, "el guante saca púas y levanta un muro (" + muroAntes + " bloques)");
        return 1;
    }

    /** Dos veces por segundo, mientras dura. */
    static int mirar(ServerLevel l) {
        for (Entity e : marcados(l, "escorpion"))
            if (e instanceof EscorpionEntity s) {
                if (s.estado() == EscorpionEntity.ANDA && vidaDura == 0) {
                    float h = s.getHealth();
                    s.hurt(l.damageSources().generic(), 40);
                    vidaDura = h - s.getHealth();
                    s.pasarA(EscorpionEntity.RAYO);
                } else if (s.estado() == EscorpionEntity.RAYO)
                    rayo |= s.rayo(1).size() > 1;
                else if (s.estado() == EscorpionEntity.AGOTADO && vidaBlanda == 0) {
                    float h = s.getHealth();
                    s.invulnerableTime = 0;
                    s.hurt(l.damageSources().generic(), 40);
                    vidaBlanda = h - s.getHealth();
                }
            }
        for (Entity e : marcados(l, "geodon"))
            mareado |= e instanceof GeodonEntity g && g.estado() == GeodonEntity.MAREADO;
        List<ItemEntity> hay = l.getEntitiesOfClass(ItemEntity.class, new AABB(PARED.offset(0, 0, 14)).inflate(5), e -> true);
        traido |= !hay.isEmpty();
        return 1;
    }

    static int fin(ServerLevel l) {
        ServerLevel c = l.getServer().getLevel(Centro.MUNDO);
        List<Entity> v = marcados(c, "viajera"), p = marcados(c, "viajero");
        decir(l, !v.isEmpty() && !p.isEmpty() && p.get(0).getVehicle() == v.get(0), "la tuneladora llega al Centro de la Tierra con su pasajero");
        if (!v.isEmpty())
            decir(l, c.noCollision(v.get(0)) && v.get(0).getY() > 200, "en un hueco dentro de la roca de arriba (altura " + v.get(0).getBlockY() + ")");
        decir(l, vidaDura > 0 && vidaBlanda > vidaDura * 2.5, "el escorpión aguanta los golpes (" + Math.round(vidaDura) + ") menos cuando está agotado (" + Math.round(vidaBlanda) + ")");
        decir(l, rayo, "echa el rayo por el aguijón");
        List<Vec3> camino = Rayo.camino(l, marcados(l, "centro").stream().findFirst().orElse(null), Vec3.atCenterOf(RUEDO.offset(0, 3, 0)), new Vec3(1, 0, 0.12));
        decir(l, camino.size() > 2 && camino.get(2).x < camino.get(1).x, "el rayo rebota en los cristales (" + camino.size() + " puntos)");
        for (Entity e : marcados(l, "escorpion"))
            e.hurt(l.damageSources().genericKill(), 100000);
        decir(l, mareado, "el geodón se queda mareado al chocar con la pared");
        decir(l, traido, "el topo cava y trae algo");
        decir(l, cuenta(l, PlanetaBlocks.ROCA_ALZADA.get(), PARED.offset(40, 0, -4), PARED.offset(60, 6, 10)) == 0, "el muro del guante se deshace solo");
        return 1;
    }

    /** Cómo sale el mundo de debajo: los biomas, el hueco de las cavernas, lo que crece y las estructuras. */
    static int mundo(ServerLevel l) {
        ServerLevel c = l.getServer().getLevel(Centro.MUNDO);
        if (c == null) {
            decir(l, false, "existe el Centro de la Tierra");
            return 0;
        }
        var gen = c.getChunkSource().getGenerator();
        var azar = c.getChunkSource().randomState();
        Map<String, Integer> biomas = new HashMap<>();
        Map<String, BlockPos> donde = new HashMap<>();
        int abiertas = 0, n = 0;
        for (int x = -1200; x <= 1200; x += 100)
            for (int z = -1200; z <= 1200; z += 100) {
                Holder<Biome> b = gen.getBiomeSource().getNoiseBiome(x >> 2, 20, z >> 2, azar.sampler());
                String k = b.unwrapKey().map(q -> q.location().getPath()).orElse("?");
                biomas.merge(k, 1, Integer::sum);
                BlockPos q = new BlockPos(x, 80, z);
                if (!donde.containsKey(k) || q.distSqr(BlockPos.ZERO) < donde.get(k).distSqr(BlockPos.ZERO))
                    donde.put(k, q);
                if (x % 200 != 0 || z % 200 != 0)
                    continue;
                NoiseColumn col = gen.getBaseColumn(x, z, c, azar);
                int aire = 0;
                for (int y = 20; y < 230; y++)
                    aire += col.getBlock(y).isAir() ? 1 : 0;
                n++;
                abiertas += aire > 50 ? 1 : 0;
            }
        decir(l, biomas.size() == 3 && biomas.values().stream().allMatch(k -> k > 40), "el Centro de la Tierra tiene sus tres sitios " + biomas);
        decir(l, abiertas > n * 0.6 && abiertas < n, "con cavernas enormes (" + abiertas + " de " + n + " puntos abiertos)");
        Map<Block, Integer> hay = new HashMap<>();
        long antes = System.currentTimeMillis();
        for (BlockPos p : donde.values())
            for (int i = -1; i <= 1; i++)
                for (int j = -1; j <= 1; j++) {
                    var ch = c.getChunk((p.getX() >> 4) + i, (p.getZ() >> 4) + j);
                    for (var s : ch.getSections())
                        if (!s.hasOnlyAir())
                            s.getStates().count((st, k) -> hay.merge(st.getBlock(), k, Integer::sum));
                }
        long tarda = (System.currentTimeMillis() - antes) / 27;
        int cristal = PlanetaBlocks.CRISTALES.stream().mapToInt(b -> hay.getOrDefault(b.get(), 0)).sum(), sombrero = hay.getOrDefault(PlanetaBlocks.SOMBRERO_AZUL.get(), 0) + hay.getOrDefault(PlanetaBlocks.SOMBRERO_VIOLETA.get(), 0);
        decir(l, cristal > 200, "crecen cristales gigantes (" + cristal + " bloques)");
        decir(l, sombrero > 200 && hay.getOrDefault(PlanetaBlocks.LIANA.get(), 0) > 20 && hay.getOrDefault(PlanetaBlocks.HIERBA.get(), 0) > 50, "y setas gigantes, lianas y hierba de luz (" + sombrero + ", " + hay.getOrDefault(PlanetaBlocks.LIANA.get(), 0) + ", "
                + hay.getOrDefault(PlanetaBlocks.HIERBA.get(), 0) + ")");
        decir(l, hay.getOrDefault(PlanetaBlocks.MENA_CARBONADO.get(), 0) > 5 && hay.getOrDefault(PlanetaBlocks.MENA_RUBI.get(), 0) > 30, "con carbonado y rubíes (" + hay.getOrDefault(PlanetaBlocks.MENA_CARBONADO.get(), 0) + " y " + hay.getOrDefault(PlanetaBlocks.MENA_RUBI.get(), 0)
                + " en 27 trozos)");
        decir(l, hay.getOrDefault(Blocks.LAVA, 0) > 2000 && hay.getOrDefault(Blocks.BASALT, 0) > 100, "y un mar de magma (" + hay.getOrDefault(Blocks.LAVA, 0) + " de lava, " + hay.getOrDefault(Blocks.BASALT, 0) + " de basalto)");
        StringBuilder todo = new StringBuilder("CENTRO " + tarda + " ms por trozo:");
        hay.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(34).forEach(e -> todo.append(' ').append(BuiltInRegistries.BLOCK.getKey(e.getKey()).getPath()).append('=').append(e.getValue()));
        decir(l, true, "(dato) " + todo);
        for (String s : List.of("campamento_explorador", "nido_escorpion")) {
            var reg = c.registryAccess().registryOrThrow(Registries.STRUCTURE);
            Holder<Structure> h = reg.getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, VoltajePlaneta.rl(s)));
            Pair<BlockPos, Holder<Structure>> r = gen.findNearestMapStructure(c, HolderSet.direct(h), BlockPos.ZERO, 12, false);
            decir(l, r != null, "hay " + s + (r == null ? "" : " en " + r.getFirst().getX() + " " + r.getFirst().getZ()));
            if (r == null)
                continue;
            var trozo = c.getChunk(r.getFirst());
            var st = c.structureManager().getStartForStructure(net.minecraft.core.SectionPos.bottomOf(trozo), h.value(), trozo);
            if (st == null || !st.isValid()) {
                decir(l, false, s + " tiene sus piezas");
                continue;
            }
            var caja = st.getBoundingBox();
            // que se construya entera
            for (int x = caja.minX() >> 4; x <= caja.maxX() >> 4; x++)
                for (int z = caja.minZ() >> 4; z <= caja.maxZ() >> 4; z++)
                    c.getChunk(x, z);
            BlockPos m = new BlockPos(caja.getCenter().getX(), caja.minY(), caja.getCenter().getZ());
            Set<Block> busca = s.startsWith("nido") ? Set.of(PlanetaBlocks.CAPULLO.get()) : Set.of(Blocks.CAMPFIRE);
            int ve = 0, debajo = 0;
            for (BlockPos p : BlockPos.betweenClosed(caja.minX(), caja.minY(), caja.minZ(), caja.maxX(), caja.maxY(), caja.maxZ()))
                ve += busca.contains(c.getBlockState(p).getBlock()) ? 1 : 0;
            for (int x = -6; x <= 6; x += 3)
                for (int z = -6; z <= 6; z += 3)
                    debajo += c.getBlockState(m.offset(x, -1, z)).isAir() ? 0 : 1;
            decir(l, ve == 1 && debajo > 18, s + " está entero y apoyado (altura " + caja.minY() + ", apoyo " + debajo + " de 25)");
        }
        return 1;
    }

    static int limpiar(ServerLevel l) {
        List<ItemEntity> hay = l.getEntitiesOfClass(ItemEntity.class, new AABB(RUEDO).inflate(30), e -> e.getItem().is(PlanetaItems.AGUIJON.get()));
        decir(l, !hay.isEmpty(), "el escorpión deja su aguijón");
        l.getServer().getLevel(Centro.MUNDO).setChunkForced(POZO.getX() >> 4, POZO.getZ() >> 4, false);
        for (ServerLevel w : List.of(l, l.getServer().getLevel(Centro.MUNDO)))
            for (Entity e : marcados(w, "centro"))
                e.discard();
        for (int x = 1296; x < 1408; x += 16)
            for (int z = 1104; z < 1216; z += 16)
                l.setChunkForced(x >> 4, z >> 4, false);
        return 1;
    }
}
