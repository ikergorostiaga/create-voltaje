package com.voltaje.cocina;

import java.util.List;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.cocina.carta.CultivoBlock;
import com.voltaje.cocina.carta.Puesto;
import com.voltaje.cocina.fogon.EncimeraBlock;
import com.voltaje.cocina.fogon.FuegoBlock;
import com.voltaje.cocina.robot.ChefBlockEntity;
import com.voltaje.cocina.robot.PaseBlock;
import com.voltaje.cocina.sala.CajaBlock;
import com.voltaje.cocina.sala.CajaBlockEntity;
import com.voltaje.cocina.sala.MesaBlock;
import com.voltaje.cocina.sala.MuebleBlock;
import com.voltaje.cocina.sala.PantallaBlock;
import com.voltaje.cocina.sala.SillaBlock;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Los bloques de Cocina. */
public class CocinaBlocks {

    // ---- la cocina
    public static final BlockEntry<EncimeraBlock> ENCIMERA = VoltajeCocina.REGISTRATE.block("encimera", EncimeraBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(3, 6).sound(SoundType.METAL).noOcclusion()).item().build().register();
    public static final BlockEntry<FuegoBlock> COCINA = fuego("cocina_electrica", null, 16), FREIDORA = fuego("freidora", Puesto.FREIDORA, 17), HORNO = fuego("horno_pizza", Puesto.HORNO, 20);
    public static final BlockEntry<PaseBlock> PASE = VoltajeCocina.REGISTRATE.block("pase", PaseBlock::new).properties(CocinaBlocks::mando).item().build().register();
    public static final BlockEntry<CajaBlock<ChefBlockEntity>> CHEF = VoltajeCocina.REGISTRATE
            .<CajaBlock<ChefBlockEntity>>block("robot_cocinero", p -> new CajaBlock<>(p, ChefBlockEntity.class, () -> CocinaBlockEntities.CHEF.get(), Block.box(0, 0, 0, 16, 16, 16), ChefBlockEntity::alRomper))
            .properties(CocinaBlocks::mando).item().build().register();

    // ---- la sala
    public static final BlockEntry<CajaBlock<CajaBlockEntity>> CAJA = VoltajeCocina.REGISTRATE
            .<CajaBlock<CajaBlockEntity>>block("caja_registradora", p -> new CajaBlock<>(p, CajaBlockEntity.class, () -> CocinaBlockEntities.CAJA.get(), Block.box(0, 0, 0, 16, 22, 16), CajaBlockEntity::alRomper))
            .properties(CocinaBlocks::mando).item().build().register();
    public static final BlockEntry<PantallaBlock> PANTALLA = VoltajeCocina.REGISTRATE.block("pantalla_pedidos", PantallaBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(2, 6).sound(SoundType.METAL).noOcclusion().lightLevel(st -> 7)).item().build().register();
    public static final BlockEntry<MesaBlock> MESA = VoltajeCocina.REGISTRATE.block("mesa", MesaBlock::new)
            .properties(p -> p.mapColor(MapColor.WOOD).strength(1.2f).sound(SoundType.WOOD).noOcclusion()).item().build().register();
    public static final BlockEntry<SillaBlock> SILLA = VoltajeCocina.REGISTRATE.block("silla", SillaBlock::new)
            .properties(p -> p.mapColor(MapColor.WOOD).strength(1).sound(SoundType.WOOD).noOcclusion()).item().build().register();

    // ---- para que quede bonito
    public static final BlockEntry<MuebleBlock> LAMPARA = VoltajeCocina.REGISTRATE.block("lampara_comedor", p -> new MuebleBlock(p, false, 3, 2, 3, 13, 16, 13))
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE).strength(0.8f).sound(SoundType.LANTERN).noOcclusion().noCollission().lightLevel(st -> 15)).item().build().register();
    public static final BlockEntry<MuebleBlock> CAMPANA = VoltajeCocina.REGISTRATE.block("campana_extractora", p -> new MuebleBlock(p, true, 0, 0, 0, 16, 8, 16))
            .properties(p -> p.mapColor(MapColor.METAL).strength(2, 6).sound(SoundType.METAL).noOcclusion().lightLevel(st -> 10)).item().build().register();
    public static final BlockEntry<MuebleBlock> ESTRELLA = VoltajeCocina.REGISTRATE.block("estrella_voltaje", p -> new MuebleBlock(p, true, 1, 1, 14, 15, 15, 16))
            .properties(p -> p.mapColor(MapColor.GOLD).strength(0.6f).sound(SoundType.METAL).noOcclusion().noCollission().lightLevel(st -> 9)).item(net.minecraft.world.item.BlockItem::new).properties(p -> p.rarity(net.minecraft.world.item.Rarity.EPIC)).build().register();
    public static final BlockEntry<Block> AZULEJO = pared("azulejo_cocina", MapColor.QUARTZ), DAMERO = pared("suelo_damero", MapColor.COLOR_LIGHT_GRAY);

    // ---- el huerto
    public static final BlockEntry<CultivoBlock> TOMATERA = cultivo("tomatera", () -> CocinaItems.SEMILLAS_TOMATE.get()), LECHUGAS = cultivo("lechugas", () -> CocinaItems.SEMILLAS_LECHUGA.get()),
            CEBOLLAS = cultivo("cebollas", () -> CocinaItems.CEBOLLA.get()), ARROZAL = cultivo("arrozal", () -> CocinaItems.ARROZ.get());

    /** Los que gastan energía y la encimera, en el orden en que salen en la pestaña. */
    public static List<BlockEntry<?>> maquinas() {
        return List.of(ENCIMERA, COCINA, FREIDORA, HORNO, CAJA, MESA, SILLA, PANTALLA, PASE, CHEF);
    }

    public static List<BlockEntry<?>> muebles() {
        return List.of(LAMPARA, CAMPANA, AZULEJO, DAMERO, ESTRELLA);
    }

    private static BlockEntry<FuegoBlock> fuego(String id, @Nullable Puesto fijo, int alto) {
        return VoltajeCocina.REGISTRATE.block(id, p -> new FuegoBlock(p, fijo, Block.box(0, 0, 0, 16, alto, 16))).properties(CocinaBlocks::mando).item().build().register();
    }

    private static BlockEntry<Block> pared(String id, MapColor c) {
        return VoltajeCocina.REGISTRATE.block(id, Block::new).properties(p -> p.mapColor(c).strength(1.5f, 6).sound(SoundType.DEEPSLATE_TILES).requiresCorrectToolForDrops()).item().build().register();
    }

    private static BlockEntry<CultivoBlock> cultivo(String id, Supplier<? extends Item> semilla) {
        return VoltajeCocina.REGISTRATE.block(id, p -> new CultivoBlock(p, semilla))
                .properties(p -> p.mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)).register();
    }

    private static Properties mando(Properties p) {
        return p.mapColor(MapColor.METAL).strength(4, 1200).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops().lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 11 : 3);
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
