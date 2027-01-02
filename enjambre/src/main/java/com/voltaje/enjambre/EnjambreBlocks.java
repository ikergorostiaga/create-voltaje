package com.voltaje.enjambre;

import java.util.List;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.base.EdificioBlock;
import com.voltaje.enjambre.base.EdificioItem;
import com.voltaje.enjambre.base.ExtractorBlockEntity;
import com.voltaje.enjambre.base.FabricaBlockEntity;
import com.voltaje.enjambre.base.ManantialBlock;
import com.voltaje.enjambre.colmena.CorazonBlock;
import com.voltaje.enjambre.llegada.CapsulaBlock;
import com.voltaje.enjambre.nido.MantoBlock;
import com.voltaje.enjambre.nido.NidoBlock;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Los bloques de Enjambre. */
public class EnjambreBlocks {

    public static final BlockEntry<CapsulaBlock> CAPSULA = VoltajeEnjambre.REGISTRATE.block("capsula_estrellada", CapsulaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(4, 1200).sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(st -> 8).isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false))
            .item(BlockItem::new).properties(p -> p.stacksTo(1).rarity(Rarity.RARE).fireResistant()).build().register();
    public static final BlockEntry<Block> ALEACION = VoltajeEnjambre.REGISTRATE.block("aleacion_viva", Block::new).properties(p -> p.mapColor(MapColor.WARPED_WART_BLOCK).strength(2, 30).sound(SoundType.NETHERITE_BLOCK).lightLevel(st -> 7)).item().build().register();

    public static final BlockEntry<NidoBlock> NIDO = VoltajeEnjambre.REGISTRATE.block("nido", NidoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(5, 1200).sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(st -> 10).isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false))
            .item(BlockItem::new).properties(p -> p.stacksTo(1).rarity(Rarity.RARE).fireResistant()).build().register();
    /** El suelo que va cubriendo el nido. */
    public static final BlockEntry<MantoBlock> MANTO = VoltajeEnjambre.REGISTRATE.block("manto", MantoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(0.3f).sound(SoundType.SCULK_VEIN).noOcclusion().noCollission().replaceable().randomTicks().pushReaction(PushReaction.DESTROY).lightLevel(st -> 3)).item().build().register();
    public static final BlockEntry<Block> COSTRA = VoltajeEnjambre.REGISTRATE.block("costra", Block::new).properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(2.5f, 30).sound(SoundType.NETHERITE_BLOCK)).item().build().register();
    public static final BlockEntry<Block> VENA = VoltajeEnjambre.REGISTRATE.block("vena", Block::new).properties(p -> p.mapColor(MapColor.COLOR_RED).strength(2.5f, 30).sound(SoundType.NETHERITE_BLOCK).lightLevel(st -> 9)).item().build().register();
    public static final BlockEntry<CorazonBlock> CORAZON = VoltajeEnjambre.REGISTRATE.block("corazon_colmena", CorazonBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_RED).strength(6, 1200).sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(st -> st.getValue(CorazonBlock.LATE) ? 12 : 0).isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false))
            .item(BlockItem::new).properties(p -> p.rarity(Rarity.RARE)).build().register();

    // los edificios que crecen sobre el manto
    public static final BlockEntry<EdificioBlock<ExtractorBlockEntity>> EXTRACTOR = VoltajeEnjambre.REGISTRATE.<EdificioBlock<ExtractorBlockEntity>>block("extractor", p -> new EdificioBlock<>(p, ExtractorBlockEntity.class, () -> EnjambreBlockEntities.EXTRACTOR.get(), () -> Edificio.EXTRACTOR, 16))
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(3, 1200).sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 12 : 7).isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false))
            .item(EdificioItem::new).properties(p -> p.stacksTo(16).rarity(Rarity.UNCOMMON).fireResistant()).build().register();
    public static final BlockEntry<ManantialBlock> MANANTIAL = VoltajeEnjambre.REGISTRATE.<ManantialBlock>block("manantial", ManantialBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(3, 1200).sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 12 : 7).isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false))
            .item(EdificioItem::new).properties(p -> p.stacksTo(16).rarity(Rarity.UNCOMMON).fireResistant()).build().register();
    public static final BlockEntry<EdificioBlock<FabricaBlockEntity>> FABRICA = VoltajeEnjambre.REGISTRATE.<EdificioBlock<FabricaBlockEntity>>block("fabrica", p -> new EdificioBlock<>(p, FabricaBlockEntity.class, () -> EnjambreBlockEntities.FABRICA.get(), () -> Edificio.FABRICA, 12))
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(3, 1200).sound(SoundType.NETHERITE_BLOCK).noOcclusion().lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 12 : 7).isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false))
            .item(EdificioItem::new).properties(p -> p.stacksTo(16).rarity(Rarity.UNCOMMON).fireResistant()).build().register();

    public static List<BlockEntry<?>> todos() {
        return List.of(NIDO, EXTRACTOR, MANANTIAL, FABRICA, ALEACION, MANTO, COSTRA, VENA, CORAZON, CAPSULA);
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
