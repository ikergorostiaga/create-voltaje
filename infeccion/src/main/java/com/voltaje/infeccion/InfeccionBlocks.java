package com.voltaje.infeccion;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.infeccion.cura.ArcoBlockEntity;
import com.voltaje.infeccion.cura.BiorreactorBlockEntity;
import com.voltaje.infeccion.cura.CentrifugadoraBlockEntity;
import com.voltaje.infeccion.cura.DifusorBlockEntity;
import com.voltaje.infeccion.cura.MicroscopioBlockEntity;
import com.voltaje.infeccion.foco.BiomasaBlock;
import com.voltaje.infeccion.foco.CorazonBlock;
import com.voltaje.infeccion.foco.PustulaBlock;
import com.voltaje.infeccion.foco.TentaculoBlock;
import com.voltaje.infeccion.foco.VenasBlock;
import com.voltaje.infeccion.laboratorio.ConsolaBlock;
import com.voltaje.infeccion.laboratorio.DeParedBlock;
import com.voltaje.infeccion.laboratorio.LuzBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class InfeccionBlocks {

    // ---- la infección
    public static final BlockEntry<BiomasaBlock> BIOMASA = VoltajeInfeccion.REGISTRATE.block("biomasa", BiomasaBlock::new).properties(p -> carne(p).strength(0.9f)).item().build().register();
    public static final BlockEntry<RotatedPillarBlock> MADERA = VoltajeInfeccion.REGISTRATE.block("madera_infectada", RotatedPillarBlock::new).properties(p -> carne(p).strength(1.6f)).item().build().register();
    public static final BlockEntry<TransparentBlock> MEMBRANA = VoltajeInfeccion.REGISTRATE.block("membrana", TransparentBlock::new)
            .properties(p -> carne(p).strength(0.4f).noOcclusion().isValidSpawn((a, b, c, d) -> false).isSuffocating((a, b, c) -> false).isViewBlocking((a, b, c) -> false)).item().build().register();
    public static final BlockEntry<VenasBlock> VENAS = VoltajeInfeccion.REGISTRATE.block("venas", p -> new VenasBlock(p, 1))
            .properties(p -> carne(p).noCollission().instabreak().pushReaction(PushReaction.DESTROY)).item().build().register();
    public static final BlockEntry<TentaculoBlock> TENTACULO = VoltajeInfeccion.REGISTRATE.block("tentaculo", TentaculoBlock::new)
            .properties(p -> carne(p).noCollission().strength(0.3f).pushReaction(PushReaction.DESTROY)).item().build().register();
    public static final BlockEntry<PustulaBlock> PUSTULA = VoltajeInfeccion.REGISTRATE.block("pustula", PustulaBlock::new)
            .properties(p -> carne(p).strength(0.3f).noOcclusion().randomTicks().lightLevel(st -> st.getValue(PustulaBlock.LLENA) ? 6 : 0).pushReaction(PushReaction.DESTROY)).item().build().register();
    public static final BlockEntry<VenasBlock> SACO = VoltajeInfeccion.REGISTRATE.block("saco", p -> new VenasBlock(p, 14))
            .properties(p -> carne(p).strength(0.5f).noOcclusion().lightLevel(st -> 5).pushReaction(PushReaction.DESTROY)).item().build().register();
    public static final BlockEntry<CorazonBlock> CORAZON = VoltajeInfeccion.REGISTRATE.block("corazon_mutante", CorazonBlock::new)
            .properties(p -> carne(p).strength(30, 1200).noOcclusion().lightLevel(st -> st.getValue(CorazonBlock.DORMIDO) ? 5 : 11).pushReaction(PushReaction.BLOCK).noLootTable()).register();

    // ---- las máquinas de la cura
    public static final BlockEntry<AparatoBlock<MicroscopioBlockEntity>> MICROSCOPIO = VoltajeInfeccion.REGISTRATE
            .<AparatoBlock<MicroscopioBlockEntity>>block("microscopio", p -> new AparatoBlock<>(p, MicroscopioBlockEntity.class, () -> InfeccionBlockEntities.MICROSCOPIO.get(), Block.box(1, 0, 1, 15, 15, 15)))
            .properties(p -> maquina(p).lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 7 : 0)).item().build().register();
    public static final BlockEntry<AparatoBlock<CentrifugadoraBlockEntity>> CENTRIFUGADORA = VoltajeInfeccion.REGISTRATE
            .<AparatoBlock<CentrifugadoraBlockEntity>>block("centrifugadora", p -> new AparatoBlock<>(p, CentrifugadoraBlockEntity.class, () -> InfeccionBlockEntities.CENTRIFUGADORA.get(), Block.box(0, 0, 0, 16, 14, 16)))
            .properties(p -> maquina(p).lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 8 : 0)).item().build().register();
    public static final BlockEntry<AparatoBlock<BiorreactorBlockEntity>> BIORREACTOR = VoltajeInfeccion.REGISTRATE
            .<AparatoBlock<BiorreactorBlockEntity>>block("biorreactor", p -> new AparatoBlock<>(p, BiorreactorBlockEntity.class, () -> InfeccionBlockEntities.BIORREACTOR.get(), Block.box(0, 0, 0, 16, 31, 16)))
            .properties(p -> maquina(p).lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 12 : 4)).item().build().register();
    public static final BlockEntry<AparatoBlock<DifusorBlockEntity>> DIFUSOR = VoltajeInfeccion.REGISTRATE
            .<AparatoBlock<DifusorBlockEntity>>block("difusor_cura", p -> new AparatoBlock<>(p, DifusorBlockEntity.class, () -> InfeccionBlockEntities.DIFUSOR.get(), Shapes.or(Block.box(0, 0, 0, 16, 8, 16), Block.box(4, 8, 4, 12, 32, 12))))
            .properties(p -> maquina(p).lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 13 : 0)).item().build().register();
    private static final VoxelShape ARCO_FORMA = Shapes.box(0, 0, 0, 1, 1 / 16.0, 1);
    public static final BlockEntry<AparatoBlock<ArcoBlockEntity>> ARCO = VoltajeInfeccion.REGISTRATE
            .<AparatoBlock<ArcoBlockEntity>>block("arco_descontaminacion", p -> new AparatoBlock<>(p, ArcoBlockEntity.class, () -> InfeccionBlockEntities.ARCO.get(), ARCO_FORMA))
            .properties(p -> maquina(p).lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 12 : 4)).item().build().register();

    // ---- el laboratorio
    public static final BlockEntry<Block> PARED = VoltajeInfeccion.REGISTRATE.block("pared_laboratorio", Block::new).properties(InfeccionBlocks::pared).item().build().register();
    public static final BlockEntry<Block> SUELO = VoltajeInfeccion.REGISTRATE.block("suelo_laboratorio", Block::new).properties(InfeccionBlocks::pared).item().build().register();
    public static final BlockEntry<LuzBlock> LUZ = VoltajeInfeccion.REGISTRATE.block("luz_laboratorio", LuzBlock::new).properties(p -> pared(p).lightLevel(st -> st.getValue(LuzBlock.ALARMA) ? 9 : 15)).item().build().register();
    public static final BlockEntry<TransparentBlock> CRISTAL = VoltajeInfeccion.REGISTRATE.block("cristal_contencion", TransparentBlock::new)
            .properties(p -> p.mapColor(MapColor.NONE).strength(2, 1200).sound(SoundType.GLASS).noOcclusion().isValidSpawn((a, b, c, d) -> false).isSuffocating((a, b, c) -> false).isViewBlocking((a, b, c) -> false)
                    .isRedstoneConductor((a, b, c) -> false)).item().build().register();
    public static final BlockEntry<DeParedBlock> CARTEL = VoltajeInfeccion.REGISTRATE.block("cartel_biologico", p -> new DeParedBlock(p, 1))
            .properties(p -> p.mapColor(MapColor.COLOR_YELLOW).strength(1).sound(SoundType.METAL).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY)).item().build().register();
    public static final BlockEntry<DeParedBlock> PANTALLA = VoltajeInfeccion.REGISTRATE.block("pantalla_laboratorio", p -> new DeParedBlock(p, 3))
            .properties(p -> p.mapColor(MapColor.METAL).strength(1.5f).sound(SoundType.METAL).noOcclusion().lightLevel(st -> 7).pushReaction(PushReaction.DESTROY)).item().build().register();
    public static final BlockEntry<ConsolaBlock> CONSOLA = VoltajeInfeccion.REGISTRATE.block("consola_contencion", ConsolaBlock::new)
            .properties(p -> maquina(p).strength(20, 1200).lightLevel(st -> 7)).item().build().register();

    private static Properties carne(Properties p) {
        return p.mapColor(MapColor.CRIMSON_NYLIUM).sound(SoundType.SLIME_BLOCK);
    }

    private static Properties pared(Properties p) {
        return p.mapColor(MapColor.QUARTZ).strength(2.5f, 9).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    private static Properties maquina(Properties p) {
        return p.mapColor(MapColor.METAL).strength(4, 1200).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
