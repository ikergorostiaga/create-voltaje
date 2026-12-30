package com.voltaje.jurasico;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.jurasico.laboratorio.LimpiadoraBlockEntity;
import com.voltaje.jurasico.laboratorio.MaquinaJurasicaBlock;
import com.voltaje.jurasico.laboratorio.SecuenciadorBlockEntity;
import com.voltaje.jurasico.parque.CableVallaBlock;
import com.voltaje.jurasico.parque.ComederoBlock;
import com.voltaje.jurasico.parque.HojaPuertaBlock;
import com.voltaje.jurasico.parque.PosteBlock;
import com.voltaje.jurasico.parque.PuertaParqueBlock;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class JurasicoBlocks {

    // ---- los fósiles que hay en el mundo
    public static final BlockEntry<DropExperienceBlock> FOSIL_PIEDRA = fosil("fosil_piedra", MapColor.STONE, SoundType.STONE, 3);
    public static final BlockEntry<DropExperienceBlock> FOSIL_PIZARRA = fosil("fosil_pizarra", MapColor.DEEPSLATE, SoundType.DEEPSLATE, 4.5f);
    public static final BlockEntry<DropExperienceBlock> FOSIL_ARENISCA = fosil("fosil_arenisca", MapColor.SAND, SoundType.STONE, 1.6f);
    public static final BlockEntry<DropExperienceBlock> FOSIL_FONDO = fosil("fosil_fondo", MapColor.STONE, SoundType.STONE, 2.5f);
    public static final BlockEntry<DropExperienceBlock> MENA_AMBAR = fosil("mena_ambar", MapColor.COLOR_ORANGE, SoundType.STONE, 3);

    // ---- el laboratorio
    public static final BlockEntry<MaquinaJurasicaBlock<LimpiadoraBlockEntity>> LIMPIADORA = VoltajeJurasico.REGISTRATE
            .<MaquinaJurasicaBlock<LimpiadoraBlockEntity>>block("limpiadora_fosiles", p -> new MaquinaJurasicaBlock<>(p, LimpiadoraBlockEntity.class, () -> JurasicoBlockEntities.LIMPIADORA.get()))
            .properties(p -> maquina(p).lightLevel(MaquinaJurasicaBlock::luz)).item().build().register();
    public static final BlockEntry<MaquinaJurasicaBlock<SecuenciadorBlockEntity>> SECUENCIADOR = VoltajeJurasico.REGISTRATE
            .<MaquinaJurasicaBlock<SecuenciadorBlockEntity>>block("secuenciador_adn", p -> new MaquinaJurasicaBlock<>(p, SecuenciadorBlockEntity.class, () -> JurasicoBlockEntities.SECUENCIADOR.get()))
            .properties(p -> maquina(p).lightLevel(MaquinaJurasicaBlock::luz)).item().build().register();
    public static final BlockEntry<MaquinaJurasicaBlock.Incubadora> INCUBADORA = VoltajeJurasico.REGISTRATE
            .block("incubadora_dinos", p -> new MaquinaJurasicaBlock.Incubadora(p, () -> JurasicoBlockEntities.INCUBADORA.get()))
            .properties(p -> maquina(p).lightLevel(st -> 8).pushReaction(PushReaction.BLOCK)).item().build().register();

    // ---- el parque
    public static final BlockEntry<PosteBlock> POSTE = VoltajeJurasico.REGISTRATE.block("poste_contencion", PosteBlock::new)
            .properties(p -> maquina(p).strength(5, 30).lightLevel(PosteBlock::luz).pushReaction(PushReaction.BLOCK)).item().build().register();
    public static final BlockEntry<CableVallaBlock> CABLE_VALLA = VoltajeJurasico.REGISTRATE.block("cable_valla", CableVallaBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(6, 30).sound(SoundType.CHAIN).noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY)).register();
    public static final BlockEntry<PuertaParqueBlock> PUERTA = VoltajeJurasico.REGISTRATE.block("puerta_parque", PuertaParqueBlock::new)
            .properties(p -> maquina(p).strength(6, 60).sound(SoundType.WOOD).lightLevel(st -> 10).pushReaction(PushReaction.BLOCK)).item().build().register();
    public static final BlockEntry<HojaPuertaBlock> HOJA_PUERTA = VoltajeJurasico.REGISTRATE.block("hoja_puerta", HojaPuertaBlock::new)
            .properties(p -> p.mapColor(MapColor.WOOD).strength(6, 60).sound(SoundType.WOOD).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)).register();
    public static final BlockEntry<ComederoBlock> COMEDERO = VoltajeJurasico.REGISTRATE.block("comedero_dinos", ComederoBlock::new)
            .properties(p -> maquina(p).strength(2.5f, 6)).item().build().register();

    private static Properties maquina(Properties p) {
        return p.mapColor(MapColor.METAL).strength(4, 12).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops();
    }

    private static BlockEntry<DropExperienceBlock> fosil(String n, MapColor c, SoundType s, float duro) {
        return VoltajeJurasico.REGISTRATE.block(n, p -> new DropExperienceBlock(UniformInt.of(1, 4), p))
                .properties(p -> p.mapColor(c).strength(duro, 3).sound(s).requiresCorrectToolForDrops()).item().build().register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
