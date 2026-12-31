package com.voltaje.cromo.ciber;

import java.util.ArrayList;
import java.util.List;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Los bloques del ciberespacio. Los del suelo y la luz también se fabrican, para construir con ellos en casa. */
public final class CiberBlocks {

    public static final String[] TONOS = { "azul", "roja", "ambar", "morada" };
    private static final MapColor[] MAPA = { MapColor.COLOR_CYAN, MapColor.COLOR_RED, MapColor.COLOR_ORANGE, MapColor.COLOR_PURPLE };

    /** La losa oscura con la cuadrícula y la que es todo luz, en los cuatro tonos: azul, rojo, ámbar y morado. */
    private static final List<BlockEntry<Block>> SUELO = new ArrayList<>(), LUZ = new ArrayList<>();

    static {
        for (int i = 0; i < 4; i++) {
            int t = i;
            SUELO.add(VoltajeCromo.REGISTRATE.block("red_" + TONOS[i], Block::new).properties(p -> p.mapColor(MAPA[t]).strength(1.5f, 6).sound(SoundType.NETHERITE_BLOCK).lightLevel(st -> 6)).item().build().register());
        }
        for (int i = 0; i < 4; i++) {
            int t = i;
            LUZ.add(VoltajeCromo.REGISTRATE.block("luz_red_" + TONOS[i], Block::new).properties(p -> p.mapColor(MAPA[t]).strength(0.6f).sound(SoundType.GLASS).lightLevel(st -> 14)).item().build().register());
        }
    }

    public static final BlockEntry<Block> CUBO = VoltajeCromo.REGISTRATE.block("cubo_datos", Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BLACK).strength(1.5f, 6).sound(SoundType.NETHERITE_BLOCK).lightLevel(st -> 3)).item().build().register();

    /** El muro de fuego que cierra el paso hasta que se vacía la sala. */
    public static final BlockEntry<BarreraBlock> BARRERA = VoltajeCromo.REGISTRATE.block("muro_fuego", BarreraBlock::new)
            .properties(p -> p.mapColor(MapColor.FIRE).strength(-1, 3_600_000).sound(SoundType.GLASS).noOcclusion().noLootTable().lightLevel(st -> 12).pushReaction(PushReaction.BLOCK)).register();
    /** Por donde se sale con lo robado. */
    public static final BlockEntry<SalidaBlock> SALIDA = VoltajeCromo.REGISTRATE.block("salida_red", SalidaBlock::new)
            .properties(p -> p.mapColor(MapColor.DIAMOND).strength(-1, 3_600_000).sound(SoundType.GLASS).noOcclusion().noCollission().noLootTable().lightLevel(st -> 15).pushReaction(PushReaction.BLOCK)).register();
    /** Donde están los datos. */
    public static final BlockEntry<NodoBlock> NODO = VoltajeCromo.REGISTRATE.block("nodo_datos", NodoBlock::new)
            .properties(p -> p.mapColor(MapColor.GOLD).strength(-1, 3_600_000).sound(SoundType.GLASS).noOcclusion().noLootTable().lightLevel(st -> st.getValue(NodoBlock.VACIO) ? 3 : 13).pushReaction(PushReaction.BLOCK)).register();

    public static final BlockEntry<SillonRedBlock> SILLON = VoltajeCromo.REGISTRATE.block("sillon_inmersion", SillonRedBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3, 6).sound(SoundType.NETHERITE_BLOCK).noOcclusion().pushReaction(PushReaction.BLOCK).lightLevel(st -> 7).requiresCorrectToolForDrops())
            .item().build().register();

    private CiberBlocks() {
    }

    public static BlockState suelo(int tono) {
        return SUELO.get(tono).getDefaultState();
    }

    public static BlockState luz(int tono) {
        return LUZ.get(tono).getDefaultState();
    }

    /** Los que se ponen en casa, para la pestaña. */
    public static List<BlockEntry<Block>> deCasa() {
        List<BlockEntry<Block>> l = new ArrayList<>(SUELO);
        l.addAll(LUZ);
        l.add(CUBO);
        return l;
    }

    public static void register() {
    }
}
