package com.voltaje.feria;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.feria.choque.ChoqueBlockEntity;
import com.voltaje.feria.gente.TaquillaBlockEntity;
import com.voltaje.feria.montana.EstacionBlock;
import com.voltaje.feria.noria.NoriaBlock;
import com.voltaje.feria.puesto.AlgodonBlock;
import com.voltaje.feria.puesto.MartilloBlock;
import com.voltaje.feria.puesto.PelucheBlock;
import com.voltaje.feria.puesto.PosteBlock;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Los bloques de Feria. */
public class FeriaBlocks {

    // ---- las atracciones
    public static final BlockEntry<EstacionBlock> ESTACION = VoltajeFeria.REGISTRATE.block("estacion_montana", EstacionBlock::new).properties(FeriaBlocks::mando).item().build().register();
    public static final BlockEntry<NoriaBlock> NORIA = VoltajeFeria.REGISTRATE.block("noria", NoriaBlock::new).properties(FeriaBlocks::mando).item().build().register();
    public static final BlockEntry<AparatoBlock<ChoqueBlockEntity>> CHOQUE = VoltajeFeria.REGISTRATE
            .<AparatoBlock<ChoqueBlockEntity>>block("cabina_choque", p -> new AparatoBlock<>(p, ChoqueBlockEntity.class, () -> FeriaBlockEntities.CHOQUE.get(), Block.box(1, 0, 1, 15, 18, 15)))
            .properties(FeriaBlocks::mando).item().build().register();
    public static final BlockEntry<Block> PISTA = VoltajeFeria.REGISTRATE.block("pista_choque", Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(2, 9).sound(SoundType.METAL).friction(0.7f).lightLevel(st -> 3).requiresCorrectToolForDrops()).item().build().register();

    // ---- el parque
    public static final BlockEntry<AparatoBlock<TaquillaBlockEntity>> TAQUILLA = VoltajeFeria.REGISTRATE
            .<AparatoBlock<TaquillaBlockEntity>>block("taquilla", p -> new AparatoBlock<>(p, TaquillaBlockEntity.class, () -> FeriaBlockEntities.TAQUILLA.get(), Block.box(0, 0, 0, 16, 32, 16)))
            .properties(FeriaBlocks::mando).item().build().register();
    public static final BlockEntry<AlgodonBlock> ALGODON = VoltajeFeria.REGISTRATE.block("puesto_algodon", AlgodonBlock::new).properties(FeriaBlocks::mando).item().build().register();
    public static final BlockEntry<MartilloBlock> MARTILLO = VoltajeFeria.REGISTRATE.block("martillo_feria", MartilloBlock::new).properties(FeriaBlocks::mando).item().build().register();
    public static final BlockEntry<PosteBlock> POSTE = VoltajeFeria.REGISTRATE.block("poste_luces", PosteBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(1.5f).sound(SoundType.METAL).noOcclusion().lightLevel(st -> st.getValue(PosteBlock.PUNTA) ? 13 : 0)).item().build().register();
    public static final BlockEntry<PelucheBlock> PELUCHE_CREEPER = peluche("peluche_creeper"), PELUCHE_VACA = peluche("peluche_vaca"), PELUCHE_DINO = peluche("peluche_dino"), PELUCHE_PATO = peluche("peluche_pato");

    private static BlockEntry<PelucheBlock> peluche(String id) {
        return VoltajeFeria.REGISTRATE.block(id, PelucheBlock::new).properties(p -> p.mapColor(MapColor.WOOL).strength(0.4f).sound(SoundType.WOOL).noOcclusion().pushReaction(PushReaction.DESTROY)).item().build().register();
    }

    private static Properties mando(Properties p) {
        return p.mapColor(MapColor.METAL).strength(4, 1200).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 12 : 4);
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
