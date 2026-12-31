package com.voltaje.planeta;

import java.util.List;
import com.voltaje.planeta.centro.CapulloBlock;
import com.voltaje.planeta.centro.LianaBlock;
import com.voltaje.planeta.centro.PlantaBlock;
import com.voltaje.planeta.centro.RocaAlzadaBlock;
import com.voltaje.planeta.centro.SombreroBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.TransparentBlock;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.planeta.desastre.AguaRiadaBlock;
import com.voltaje.planeta.estacion.EstacionBlock;
import com.voltaje.planeta.estacion.GeneradorDesastresBlockEntity;
import com.voltaje.planeta.estacion.SismografoBlock;
import com.voltaje.planeta.refugio.EstabilizadorBlockEntity;

import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class PlanetaBlocks {

    // ---- para verlos venir
    public static final BlockEntry<EstacionBlock> ESTACION = VoltajePlaneta.REGISTRATE.block("estacion_alertas", p -> new EstacionBlock(p, () -> PlanetaBlockEntities.ESTACION.get()))
            .properties(p -> maquina(p).lightLevel(st -> st.getValue(EstacionBlock.ALERTA) ? 12 : st.getValue(BloqueConBE.ACTIVA) ? 6 : 0)).item().build().register();
    public static final BlockEntry<SismografoBlock> SISMOGRAFO = VoltajePlaneta.REGISTRATE.block("sismografo", p -> new SismografoBlock(p, () -> PlanetaBlockEntities.SISMOGRAFO.get()))
            .properties(PlanetaBlocks::maquina).item().build().register();

    // ---- para aguantarlos, y para llamarlos
    public static final BlockEntry<AparatoBlock<EstabilizadorBlockEntity>> ESTABILIZADOR = VoltajePlaneta.REGISTRATE
            .<AparatoBlock<EstabilizadorBlockEntity>>block("estabilizador", p -> new AparatoBlock<>(p, EstabilizadorBlockEntity.class, () -> PlanetaBlockEntities.ESTABILIZADOR.get(), null))
            .properties(p -> maquina(p).lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 10 : 0)).item().build().register();
    public static final BlockEntry<AparatoBlock<GeneradorDesastresBlockEntity>> GENERADOR = VoltajePlaneta.REGISTRATE
            .<AparatoBlock<GeneradorDesastresBlockEntity>>block("generador_desastres", p -> new AparatoBlock<>(p, GeneradorDesastresBlockEntity.class, () -> PlanetaBlockEntities.GENERADOR.get(), null))
            .properties(p -> maquina(p).lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 9 : 2)).item().build().register();

    // ---- el refugio
    public static final BlockEntry<Block> HORMIGON = VoltajePlaneta.REGISTRATE.block("hormigon_armado", Block::new).properties(PlanetaBlocks::hormigon).item().build().register();
    public static final BlockEntry<StairBlock> ESCALERAS = VoltajePlaneta.REGISTRATE.block("escaleras_hormigon_armado", p -> new StairBlock(HORMIGON.getDefaultState(), p))
            .properties(PlanetaBlocks::hormigon).item().build().register();
    public static final BlockEntry<SlabBlock> LOSA = VoltajePlaneta.REGISTRATE.block("losa_hormigon_armado", SlabBlock::new).properties(PlanetaBlocks::hormigon).item().build().register();

    // ---- lo que dejan
    public static final BlockEntry<AmethystClusterBlock> CUMULO = VoltajePlaneta.REGISTRATE.block("cumulo_sismico", p -> new AmethystClusterBlock(7, 3, p))
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE).strength(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(st -> 9).noOcclusion().forceSolidOn().pushReaction(PushReaction.DESTROY))
            .item().build().register();
    public static final BlockEntry<Block> CAJA = VoltajePlaneta.REGISTRATE.block("caja_naufragio", Block::new)
            .properties(p -> p.mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion()).item().build().register();
    public static final BlockEntry<AguaRiadaBlock> AGUA = VoltajePlaneta.REGISTRATE.block("agua_riada", AguaRiadaBlock::new)
            .properties(p -> p.mapColor(MapColor.WATER).replaceable().noCollission().strength(100).pushReaction(PushReaction.DESTROY).noLootTable().liquid().sound(SoundType.EMPTY).randomTicks())
            .register();

    // ---- el Centro de la Tierra
    public static final BlockEntry<Block> ROCA = VoltajePlaneta.REGISTRATE.block("roca_manto", Block::new)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN).strength(2.2f, 8).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops()).item().build().register();
    public static final BlockEntry<DropExperienceBlock> MENA_CARBONADO = VoltajePlaneta.REGISTRATE.block("mena_carbonado", p -> new DropExperienceBlock(UniformInt.of(5, 10), p))
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN).strength(6, 12).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops()).item().build().register();
    public static final BlockEntry<DropExperienceBlock> MENA_RUBI = VoltajePlaneta.REGISTRATE.block("mena_rubi", p -> new DropExperienceBlock(UniformInt.of(3, 7), p))
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN).strength(3.4f, 8).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops()).item().build().register();
    /** Los cristales gigantes y sus brotes: rosa, azul, verde y ámbar. */
    public static final List<String> COLORES = List.of("rosa", "azul", "verde", "ambar");
    private static final MapColor[] MAPA = { MapColor.COLOR_PINK, MapColor.COLOR_LIGHT_BLUE, MapColor.COLOR_LIGHT_GREEN, MapColor.COLOR_ORANGE };
    public static final List<BlockEntry<TransparentBlock>> CRISTALES = COLORES.stream().map(c -> VoltajePlaneta.REGISTRATE.block("cristal_" + c, TransparentBlock::new)
            .properties(p -> p.mapColor(MAPA[COLORES.indexOf(c)]).strength(1.4f).sound(SoundType.AMETHYST).lightLevel(st -> 11).noOcclusion().isValidSpawn((a, b, d, e) -> false).isViewBlocking((a, b, d) -> false)
                    .isSuffocating((a, b, d) -> false)).item().build().register()).toList();
    public static final List<BlockEntry<AmethystClusterBlock>> BROTES = COLORES.stream().map(c -> VoltajePlaneta.REGISTRATE.block("brote_" + c, p -> new AmethystClusterBlock(8, 3, p))
            .properties(p -> p.mapColor(MAPA[COLORES.indexOf(c)]).strength(1).sound(SoundType.AMETHYST_CLUSTER).lightLevel(st -> 7).noOcclusion().forceSolidOn().pushReaction(PushReaction.DESTROY)).item().build().register()).toList();
    public static final BlockEntry<Block> MUSGO = VoltajePlaneta.REGISTRATE.block("musgo_luz", Block::new)
            .properties(p -> p.mapColor(MapColor.WARPED_NYLIUM).strength(0.8f).sound(SoundType.MOSS).lightLevel(st -> 3)).item().build().register();
    public static final BlockEntry<RotatedPillarBlock> TALLO = VoltajePlaneta.REGISTRATE.block("tallo_seta", RotatedPillarBlock::new)
            .properties(p -> p.mapColor(MapColor.WOOL).strength(1.2f).sound(SoundType.FUNGUS)).item().build().register();
    public static final BlockEntry<SombreroBlock> SOMBRERO_AZUL = VoltajePlaneta.REGISTRATE.block("sombrero_azul", SombreroBlock::new)
            .properties(p -> p.mapColor(MapColor.WARPED_WART_BLOCK).strength(0.6f).sound(SoundType.SHROOMLIGHT).lightLevel(st -> 11)).item().build().register();
    public static final BlockEntry<SombreroBlock> SOMBRERO_VIOLETA = VoltajePlaneta.REGISTRATE.block("sombrero_violeta", SombreroBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_PURPLE).strength(0.6f).sound(SoundType.SHROOMLIGHT).lightLevel(st -> 11)).item().build().register();
    public static final BlockEntry<PlantaBlock> HIERBA = VoltajePlaneta.REGISTRATE.block("hierba_luz", PlantaBlock::new)
            .properties(p -> planta(p).replaceable().lightLevel(st -> 3)).item().build().register();
    public static final BlockEntry<PlantaBlock> FLOR = VoltajePlaneta.REGISTRATE.block("flor_farol", PlantaBlock::new).properties(p -> planta(p).lightLevel(st -> 11)).item().build().register();
    public static final BlockEntry<LianaBlock> LIANA = VoltajePlaneta.REGISTRATE.block("liana_luz", LianaBlock::new)
            .properties(p -> planta(p).sound(SoundType.CAVE_VINES).lightLevel(st -> st.getValue(LianaBlock.PUNTA) ? 10 : 4)).item().build().register();
    public static final BlockEntry<CapulloBlock> CAPULLO = VoltajePlaneta.REGISTRATE.block("capullo_cristal", CapulloBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_MAGENTA).strength(20, 1200).sound(SoundType.AMETHYST).lightLevel(st -> 13).noOcclusion().requiresCorrectToolForDrops()).item().build().register();
    public static final BlockEntry<RocaAlzadaBlock> ROCA_ALZADA = VoltajePlaneta.REGISTRATE.block("roca_alzada", RocaAlzadaBlock::new)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_BROWN).strength(4, 30).sound(SoundType.DEEPSLATE).noLootTable().randomTicks().pushReaction(PushReaction.BLOCK)).register();

    private static Properties planta(Properties p) {
        return p.mapColor(MapColor.WARPED_WART_BLOCK).noCollission().instabreak().sound(SoundType.FUNGUS).pushReaction(PushReaction.DESTROY);
    }

    private static Properties maquina(Properties p) {
        return p.mapColor(MapColor.METAL).strength(4, 1200).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops();
    }

    private static Properties hormigon(Properties p) {
        return p.mapColor(MapColor.STONE).strength(8, 1200).sound(SoundType.STONE).requiresCorrectToolForDrops();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
