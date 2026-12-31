package com.voltaje.planeta;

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
