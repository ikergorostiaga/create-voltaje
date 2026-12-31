package com.voltaje.cromo.ciudad;

import java.util.EnumMap;
import java.util.Map;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.ciudad.bloque.AnuncioBlock;
import com.voltaje.cromo.ciudad.bloque.AnuncioBlockEntity;
import com.voltaje.cromo.ciudad.bloque.AsfaltoBlock;
import com.voltaje.cromo.ciudad.bloque.CajaFuerteBlock;
import com.voltaje.cromo.ciudad.bloque.CajaFuerteBlockEntity;
import com.voltaje.cromo.ciudad.bloque.CajeroBlock;
import com.voltaje.cromo.ciudad.bloque.ElevadorBlock;
import com.voltaje.cromo.ciudad.bloque.MaquinaBebidasBlock;
import com.voltaje.cromo.ciudad.bloque.RejillaVaporBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Los bloques de la ciudad. Todos se pueden fabricar, para que cada uno se haga la suya. */
public final class CiudadBlocks {

    /** Los ocho colores de la ciudad. */
    public enum Neon {
        CIAN("cian", MapColor.COLOR_LIGHT_BLUE), ROSA("rosa", MapColor.COLOR_PINK), MORADO("morado", MapColor.COLOR_PURPLE), AMARILLO("amarillo", MapColor.COLOR_YELLOW),
        VERDE("verde", MapColor.COLOR_LIGHT_GREEN), NARANJA("naranja", MapColor.COLOR_ORANGE), ROJO("rojo", MapColor.COLOR_RED), BLANCO("blanco", MapColor.SNOW);

        public final String id;
        final MapColor mapa;

        Neon(String id, MapColor mapa) {
            this.id = id;
            this.mapa = mapa;
        }
    }

    private static BlockBehaviour.Properties muro(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_GRAY).strength(1.8f, 6).sound(SoundType.STONE).requiresCorrectToolForDrops();
    }

    private static BlockEntry<Block> liso(String id, SoundType son, int luz) {
        return VoltajeCromo.REGISTRATE.block(id, Block::new).properties(p -> muro(p).sound(son).lightLevel(st -> luz)).item().build().register();
    }

    public static final Map<Neon, BlockEntry<Block>> LUZ = new EnumMap<>(Neon.class);

    static {
        for (Neon n : Neon.values())
            LUZ.put(n, VoltajeCromo.REGISTRATE.block("luz_neon_" + n.id, Block::new).properties(p -> p.mapColor(n.mapa).strength(0.5f).sound(SoundType.GLASS).lightLevel(st -> 13)).item().build().register());
    }

    /** Las fachadas: cada bloque es una ventana, y unas tienen la luz encendida y otras no. */
    public static final BlockEntry<Block> VENTANA_OFICINA = liso("ventana_oficina", SoundType.GLASS, 3);
    public static final BlockEntry<Block> VENTANA_VIVIENDA = liso("ventana_vivienda", SoundType.GLASS, 3);
    public static final BlockEntry<Block> VENTANA_NAVE = liso("ventana_nave", SoundType.GLASS, 2);
    public static final BlockEntry<Block> PANEL = liso("panel_ciudad", SoundType.NETHERITE_BLOCK, 0);
    public static final BlockEntry<Block> HORMIGON = liso("hormigon_ciudad", SoundType.STONE, 0);
    public static final BlockEntry<Block> CHAPA = liso("chapa_oxidada", SoundType.COPPER, 0);
    public static final BlockEntry<Block> ACERA = liso("acera_ciudad", SoundType.STONE, 0);

    public static final BlockEntry<AsfaltoBlock> ASFALTO = VoltajeCromo.REGISTRATE.block("asfalto", AsfaltoBlock::new).properties(p -> muro(p).mapColor(MapColor.COLOR_BLACK)).item().build().register();
    public static final BlockEntry<RejillaVaporBlock> REJILLA = VoltajeCromo.REGISTRATE.block("rejilla_vapor", RejillaVaporBlock::new).properties(p -> muro(p).sound(SoundType.METAL)).item().build().register();

    public static final BlockEntry<AnuncioBlock> ANUNCIO = VoltajeCromo.REGISTRATE.block("anuncio", AnuncioBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(1.5f, 6).sound(SoundType.METAL).noOcclusion().noCollission().lightLevel(st -> 11).pushReaction(PushReaction.BLOCK)).item().build().register();
    public static final BlockEntry<MaquinaBebidasBlock> BEBIDAS = VoltajeCromo.REGISTRATE.block("maquina_bebidas", MaquinaBebidasBlock::new)
            .properties(p -> muro(p).mapColor(MapColor.COLOR_RED).sound(SoundType.METAL).noOcclusion().lightLevel(st -> 9).pushReaction(PushReaction.BLOCK)).item().build().register();
    public static final BlockEntry<CajeroBlock> CAJERO = VoltajeCromo.REGISTRATE.block("cajero", CajeroBlock::new)
            .properties(p -> muro(p).strength(6, 1200).sound(SoundType.METAL).noOcclusion().lightLevel(st -> 7).pushReaction(PushReaction.BLOCK)).item().build().register();
    public static final BlockEntry<CajaFuerteBlock> CAJA = VoltajeCromo.REGISTRATE.block("caja_fuerte", CajaFuerteBlock::new)
            .properties(p -> muro(p).strength(-1, 3_600_000).sound(SoundType.NETHERITE_BLOCK).noOcclusion().noLootTable().lightLevel(st -> 6).pushReaction(PushReaction.BLOCK)).item().build().register();
    public static final BlockEntry<ElevadorBlock> ELEVADOR = VoltajeCromo.REGISTRATE.block("placa_elevadora", ElevadorBlock::new)
            .properties(p -> muro(p).sound(SoundType.METAL).lightLevel(st -> 8)).item().build().register();

    public static final BlockEntityEntry<AnuncioBlockEntity> ANUNCIO_BE = VoltajeCromo.REGISTRATE.blockEntity("anuncio", AnuncioBlockEntity::new).validBlocks(ANUNCIO)
            .renderer(() -> com.voltaje.cromo.client.ciudad.AnuncioRenderer::new).register();
    public static final BlockEntityEntry<CajaFuerteBlockEntity> CAJA_BE = VoltajeCromo.REGISTRATE.blockEntity("caja_fuerte", CajaFuerteBlockEntity::new).validBlocks(CAJA).register();

    private CiudadBlocks() {
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
