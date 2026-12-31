package com.voltaje.espacio;

import java.util.function.Supplier;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.espacio.alien.CapulloBlock;
import com.voltaje.espacio.alien.HuevoBlock;
import com.voltaje.espacio.bandera.BanderaBlock;
import com.voltaje.espacio.carga.TorreCargaBlock;
import com.voltaje.espacio.esclusa.CompuertaBlock;
import com.voltaje.espacio.europa.BalizaSonarBlock;
import com.voltaje.espacio.europa.FumarolaBlock;
import com.voltaje.espacio.europa.GeiserBlock;
import com.voltaje.espacio.europa.GeneradorHidrotermalBlockEntity;
import com.voltaje.espacio.europa.PlantaAbisalBlock;
import com.voltaje.espacio.venus.AlgaAereaBlock;
import com.voltaje.espacio.venus.CabrestanteBlock;
import com.voltaje.espacio.venus.CondensadorBlockEntity;
import com.voltaje.espacio.venus.CorazonCiudadBlockEntity;
import com.voltaje.espacio.venus.RocaCuarteadaBlock;
import com.voltaje.espacio.venus.VejigaBlock;
import com.voltaje.espacio.venus.VejigaItem;
import com.voltaje.espacio.gigante.GiganteBlock;
import com.voltaje.espacio.gigante.Plantas;
import com.voltaje.espacio.gravedad.GeneradorGravedadBlockEntity;
import com.voltaje.espacio.helio.GeneradorHelioBlockEntity;
import com.voltaje.espacio.huerto.HuertoBlockEntity;
import com.voltaje.espacio.marte.HieloSecoBlock;
import com.voltaje.espacio.marte.TerraformadorBlockEntity;
import com.voltaje.espacio.orbita.PuertoBlock;
import com.voltaje.espacio.portal.PortalEstelarBlockEntity;
import com.voltaje.espacio.oxigeno.GeneradorOxigenoBlockEntity;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class EspacioBlocks {

    // ---------------------------------------------------------------- el suelo de la Luna

    public static final BlockEntry<Block> REGOLITO = polvo("regolito", MapColor.COLOR_LIGHT_GRAY);
    public static final BlockEntry<Block> REGOLITO_OSCURO = polvo("regolito_oscuro", MapColor.COLOR_GRAY);
    public static final BlockEntry<Block> PIEDRA_LUNAR = piedra("piedra_lunar", MapColor.STONE, 1.6f, 6);
    public static final BlockEntry<Block> LADRILLOS = piedra("ladrillos_lunares", MapColor.STONE, 1.8f, 7);
    public static final BlockEntry<StairBlock> ESCALERAS = VoltajeEspacio.REGISTRATE
            .block("escaleras_ladrillos_lunares", p -> new StairBlock(LADRILLOS.getDefaultState(), p))
            .properties(p -> roca(p, MapColor.STONE, 1.8f, 7)).item().build().register();
    public static final BlockEntry<SlabBlock> LOSA = VoltajeEspacio.REGISTRATE
            .block("losa_ladrillos_lunares", SlabBlock::new)
            .properties(p -> roca(p, MapColor.STONE, 1.8f, 7)).item().build().register();
    public static final BlockEntry<HalfTransparentBlock> HIELO_LUNAR = VoltajeEspacio.REGISTRATE
            .block("hielo_lunar", HalfTransparentBlock::new)
            .properties(p -> p.mapColor(MapColor.ICE).strength(0.8f).friction(0.98f).sound(SoundType.GLASS).noOcclusion())
            .item().build().register();

    // ---------------------------------------------------------------- el suelo de Marte

    public static final BlockEntry<Block> ARENA_MARCIANA = polvo("arena_marciana", MapColor.TERRACOTTA_ORANGE);
    public static final BlockEntry<Block> ARENA_OSCURA = polvo("arena_marciana_oscura", MapColor.TERRACOTTA_BROWN);
    /** La roca de Marte va a capas: se ven en las paredes de los cañones. */
    public static final BlockEntry<Block> ROCA_MARCIANA = piedra("roca_marciana", MapColor.TERRACOTTA_RED, 1.6f, 6);
    public static final BlockEntry<Block> ROCA_CLARA = piedra("roca_marciana_clara", MapColor.TERRACOTTA_ORANGE, 1.6f, 6);
    public static final BlockEntry<Block> ROCA_OSCURA = piedra("roca_marciana_oscura", MapColor.TERRACOTTA_BROWN, 1.6f, 6);
    public static final BlockEntry<Block> LADRILLOS_MARCIANOS = piedra("ladrillos_marcianos", MapColor.TERRACOTTA_RED, 1.8f, 7);
    public static final BlockEntry<StairBlock> ESCALERAS_MARCIANAS = VoltajeEspacio.REGISTRATE
            .block("escaleras_ladrillos_marcianos", p -> new StairBlock(LADRILLOS_MARCIANOS.getDefaultState(), p))
            .properties(p -> roca(p, MapColor.TERRACOTTA_RED, 1.8f, 7)).item().build().register();
    public static final BlockEntry<SlabBlock> LOSA_MARCIANA = VoltajeEspacio.REGISTRATE
            .block("losa_ladrillos_marcianos", SlabBlock::new)
            .properties(p -> roca(p, MapColor.TERRACOTTA_RED, 1.8f, 7)).item().build().register();
    /** El hielo de los polos de Marte, que es dióxido de carbono: humea al sol. */
    public static final BlockEntry<HieloSecoBlock> HIELO_SECO = VoltajeEspacio.REGISTRATE
            .block("hielo_seco", HieloSecoBlock::new)
            .properties(p -> p.mapColor(MapColor.SNOW).strength(0.7f).friction(0.97f).sound(SoundType.GLASS))
            .item().build().register();

    // ---------------------------------------------------------------- el hielo, el mar y el fondo de Europa

    public static final BlockEntry<Block> HIELO_EUROPEO = hielo("hielo_europeo", MapColor.ICE);
    /** El de las grietas, manchado por las sales que suben del océano. */
    public static final BlockEntry<Block> HIELO_ROJIZO = hielo("hielo_rojizo", MapColor.TERRACOTTA_PINK);
    public static final BlockEntry<Block> ESCARCHA = VoltajeEspacio.REGISTRATE
            .block("escarcha_europea", Block::new)
            .properties(p -> p.mapColor(MapColor.SNOW).strength(0.4f).sound(SoundType.SNOW)).item().build().register();
    public static final BlockEntry<GeiserBlock> GEISER = VoltajeEspacio.REGISTRATE
            .block("geiser", GeiserBlock::new)
            .properties(p -> p.mapColor(MapColor.ICE).strength(1.2f).sound(SoundType.GLASS)).item().build().register();
    public static final BlockEntry<Block> ROCA_EUROPEA = piedra("roca_europea", MapColor.COLOR_GRAY, 1.8f, 6);
    public static final BlockEntry<Block> LADRILLOS_EUROPEOS = piedra("ladrillos_europeos", MapColor.COLOR_GRAY, 2, 7);
    public static final BlockEntry<StairBlock> ESCALERAS_EUROPEAS = VoltajeEspacio.REGISTRATE
            .block("escaleras_ladrillos_europeos", p -> new StairBlock(LADRILLOS_EUROPEOS.getDefaultState(), p))
            .properties(p -> roca(p, MapColor.COLOR_GRAY, 2, 7)).item().build().register();
    public static final BlockEntry<SlabBlock> LOSA_EUROPEA = VoltajeEspacio.REGISTRATE
            .block("losa_ladrillos_europeos", SlabBlock::new)
            .properties(p -> roca(p, MapColor.COLOR_GRAY, 2, 7)).item().build().register();
    public static final BlockEntry<Block> SEDIMENTO = VoltajeEspacio.REGISTRATE
            .block("sedimento_abisal", Block::new)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).strength(0.6f).sound(SoundType.MUD)).item().build().register();
    /** Las bolas de metal que crecen en el barro del fondo: al romperlas dan de todo. */
    public static final BlockEntry<Block> NODULO = piedra("nodulo_metalico", MapColor.TERRACOTTA_BROWN, 2.5f, 5);
    public static final BlockEntry<Block> ROCA_FUMAROLA = piedra("roca_fumarola", MapColor.COLOR_BROWN, 1.6f, 6);
    public static final BlockEntry<FumarolaBlock> FUMAROLA = VoltajeEspacio.REGISTRATE
            .block("fumarola", FumarolaBlock::new)
            .properties(p -> roca(p, MapColor.COLOR_ORANGE, 2.5f, 9).lightLevel(st -> 11)).item().build().register();
    public static final BlockEntry<PlantaAbisalBlock> GUSANO_TUBO = planta("gusano_tubo", MapColor.COLOR_RED, true, 0, 4);
    public static final BlockEntry<PlantaAbisalBlock> CORAL = planta("coral_luminoso", MapColor.COLOR_PINK, false, 10, 10);
    public static final BlockEntry<PlantaAbisalBlock> ALGA = planta("alga_luminosa", MapColor.COLOR_CYAN, true, 6, 12);

    // ---------------------------------------------------------------- los asteroides

    /** De qué están hechos: los de carbono son oscuros, los de metal tienen vetas de hierro que brilla, y los de hielo son cometas viejos. */
    public static final BlockEntry<Block> ROCA_ASTEROIDE = piedra("roca_asteroide", MapColor.COLOR_GRAY, 1.7f, 6);
    public static final BlockEntry<Block> REGOLITO_ASTEROIDE = polvo("regolito_asteroide", MapColor.TERRACOTTA_GRAY);
    public static final BlockEntry<Block> HIERRO_METEORICO = metal("hierro_meteorico", MapColor.METAL, 0);
    public static final BlockEntry<Block> HIELO_COMETA = hielo("hielo_cometa", MapColor.ICE);
    public static final BlockEntry<Block> MENA_PLATINO = piedra("mena_platino", MapColor.COLOR_GRAY, 4, 6);
    public static final BlockEntry<Block> MENA_IRIDIO = VoltajeEspacio.REGISTRATE
            .block("mena_iridio", Block::new)
            .properties(p -> roca(p, MapColor.COLOR_GRAY, 5.5f, 12).lightLevel(st -> 3)).item().build().register();
    public static final BlockEntry<Block> MENA_DIAMANTE = piedra("mena_diamante_asteroide", MapColor.COLOR_GRAY, 3.5f, 5);
    public static final BlockEntry<Block> MENA_ORO = piedra("mena_oro_asteroide", MapColor.COLOR_GRAY, 3, 4);

    // ---------------------------------------------------------------- Venus: el suelo, las ciudades y los jardines de las nubes

    public static final BlockEntry<Block> ROCA_VENUSIANA = piedra("roca_venusiana", MapColor.TERRACOTTA_ORANGE, 1.6f, 6);
    public static final BlockEntry<Block> POLVO_VENUSIANO = polvo("polvo_venusiano", MapColor.COLOR_ORANGE);
    /** La de las orillas de los ríos de lava: quema. */
    public static final BlockEntry<RocaCuarteadaBlock> ROCA_CUARTEADA = VoltajeEspacio.REGISTRATE
            .block("roca_cuarteada", RocaCuarteadaBlock::new)
            .properties(p -> roca(p, MapColor.NETHER, 1.4f, 6).sound(SoundType.BASALT).lightLevel(st -> 7)).item().build().register();
    /** La "nieve" de los montes de Venus, que es de metal. */
    public static final BlockEntry<Block> ESCARCHA_METALICA = VoltajeEspacio.REGISTRATE
            .block("escarcha_metalica", Block::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(0.8f).sound(SoundType.NETHERITE_BLOCK).lightLevel(st -> 3)).item().build().register();
    public static final BlockEntry<Block> LADRILLOS_VENUSIANOS = piedra("ladrillos_venusianos", MapColor.TERRACOTTA_ORANGE, 1.8f, 7);
    public static final BlockEntry<StairBlock> ESCALERAS_VENUSIANAS = VoltajeEspacio.REGISTRATE
            .block("escaleras_ladrillos_venusianos", p -> new StairBlock(LADRILLOS_VENUSIANOS.getDefaultState(), p))
            .properties(p -> roca(p, MapColor.TERRACOTTA_ORANGE, 1.8f, 7)).item().build().register();
    public static final BlockEntry<SlabBlock> LOSA_VENUSIANA = VoltajeEspacio.REGISTRATE
            .block("losa_ladrillos_venusianos", SlabBlock::new)
            .properties(p -> roca(p, MapColor.TERRACOTTA_ORANGE, 1.8f, 7)).item().build().register();
    public static final BlockEntry<Block> MENA_BISMUTO = piedra("mena_bismuto", MapColor.TERRACOTTA_ORANGE, 3.5f, 5);
    public static final BlockEntry<AmethystClusterBlock> DRUSA_BISMUTO = VoltajeEspacio.REGISTRATE
            .block("drusa_bismuto", p -> new AmethystClusterBlock(9, 3, p))
            .properties(p -> p.mapColor(MapColor.COLOR_MAGENTA).strength(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(st -> 8).noOcclusion().forceSolidOn()
                    .pushReaction(PushReaction.DESTROY).requiresCorrectToolForDrops())
            .item().build().register();
    public static final BlockEntry<Block> BLOQUE_BISMUTO = metal("bloque_bismuto", MapColor.COLOR_MAGENTA, 0);
    public static final BlockEntry<Block> CASCO_CIUDAD = metal("casco_ciudad", MapColor.SNOW, 0);
    public static final BlockEntry<Block> SUELO_CIUDAD = metal("suelo_ciudad", MapColor.GOLD, 0);
    public static final BlockEntry<Block> LUZ_CIUDAD = metal("luz_ciudad", MapColor.GOLD, 15);
    public static final BlockEntry<TransparentBlock> CRISTAL_DORADO = VoltajeEspacio.REGISTRATE
            .block("cristal_dorado", TransparentBlock::new)
            .properties(p -> p.mapColor(MapColor.NONE).strength(2, 12).sound(SoundType.GLASS).noOcclusion()
                    .isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false).isRedstoneConductor((st, l, pos) -> false))
            .item().build().register();
    public static final BlockEntry<Block> LONA_GLOBO = VoltajeEspacio.REGISTRATE
            .block("lona_globo", Block::new)
            .properties(p -> p.mapColor(MapColor.SNOW).strength(0.8f).sound(SoundType.WOOL)).item().build().register();
    public static final BlockEntry<VejigaBlock> VEJIGA = VoltajeEspacio.REGISTRATE
            .block("vejiga", VejigaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_PINK).strength(0.4f).sound(SoundType.SLIME_BLOCK).lightLevel(st -> 7).noOcclusion()
                    .isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false).isRedstoneConductor((st, l, pos) -> false))
            .item(VejigaItem::new).build().register();
    public static final BlockEntry<AlgaAereaBlock> ALGA_AEREA = VoltajeEspacio.REGISTRATE
            .block("alga_aerea", AlgaAereaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GREEN).instabreak().noCollission().noOcclusion().sound(SoundType.WET_GRASS)
                    .lightLevel(st -> st.getValue(AlgaAereaBlock.PUNTA) ? 10 : 2).pushReaction(PushReaction.DESTROY))
            .item().build().register();
    public static final BlockEntry<CabrestanteBlock> CABRESTANTE = VoltajeEspacio.REGISTRATE
            .block("cabrestante", p -> new CabrestanteBlock(p, () -> EspacioBlockEntities.CABRESTANTE.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_GRAY).strength(3, 8).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 7 : 0).requiresCorrectToolForDrops())
            .item().build().register();
    public static final BlockEntry<AparatoBlock<CorazonCiudadBlockEntity>> CORAZON_CIUDAD = aparato("corazon_ciudad", CorazonCiudadBlockEntity.class,
            () -> EspacioBlockEntities.CORAZON_CIUDAD.get(), 15);
    public static final BlockEntry<AparatoBlock<CondensadorBlockEntity>> CONDENSADOR = aparato("condensador_nubes", CondensadorBlockEntity.class,
            () -> EspacioBlockEntities.CONDENSADOR.get(), 8);

    // ---------------------------------------------------------------- minerales

    public static final BlockEntry<Block> MENA_CRISTAL = VoltajeEspacio.REGISTRATE
            .block("mena_cristal_abisal", Block::new)
            .properties(p -> roca(p, MapColor.COLOR_GRAY, 3.5f, 6).lightLevel(st -> 6)).item().build().register();

    public static final BlockEntry<Block> MENA_TITANIO = piedra("mena_titanio", MapColor.STONE, 3.5f, 5);
    public static final BlockEntry<Block> MENA_HIERRO = piedra("mena_hierro_lunar", MapColor.STONE, 3, 4);
    public static final BlockEntry<Block> MENA_LITIO = piedra("mena_litio_lunar", MapColor.STONE, 3, 4);
    public static final BlockEntry<Block> MENA_HEMATITES = piedra("mena_hematites", MapColor.TERRACOTTA_RED, 3, 4);
    public static final BlockEntry<Block> MENA_WOLFRAMIO = piedra("mena_wolframio", MapColor.TERRACOTTA_RED, 5, 7);
    public static final BlockEntry<Block> MENA_OLIVINO = piedra("mena_olivino", MapColor.TERRACOTTA_RED, 3, 4);
    /** La pared de las geodas de helio-3, y los cristales que crecen en ella. */
    public static final BlockEntry<Block> ROCA_HELIO = VoltajeEspacio.REGISTRATE
            .block("roca_helio", Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(1.8f, 4).sound(SoundType.AMETHYST).lightLevel(st -> 4).requiresCorrectToolForDrops())
            .item().build().register();
    public static final BlockEntry<AmethystClusterBlock> CRISTAL_HELIO = VoltajeEspacio.REGISTRATE
            .block("cristal_helio", p -> new AmethystClusterBlock(9, 3, p))
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(1.5f).sound(SoundType.AMETHYST_CLUSTER).lightLevel(st -> 11).noOcclusion().forceSolidOn()
                    .pushReaction(PushReaction.DESTROY).requiresCorrectToolForDrops())
            .item().build().register();
    public static final BlockEntry<Block> METEORITO = VoltajeEspacio.REGISTRATE
            .block("roca_meteorito", Block::new)
            .properties(p -> p.mapColor(MapColor.TERRACOTTA_BLACK).strength(4, 9).sound(SoundType.BASALT).lightLevel(st -> 7).requiresCorrectToolForDrops())
            .item().build().register();

    // ---------------------------------------------------------------- para la base

    public static final BlockEntry<Block> BLOQUE_TITANIO = metal("bloque_titanio", MapColor.METAL, 0);
    public static final BlockEntry<Block> BLOQUE_WOLFRAMIO = metal("bloque_wolframio", MapColor.COLOR_GRAY, 0);
    public static final BlockEntry<Block> BLOQUE_PLATINO = metal("bloque_platino", MapColor.METAL, 0);
    public static final BlockEntry<Block> BLOQUE_IRIDIO = metal("bloque_iridio", MapColor.COLOR_LIGHT_BLUE, 0);
    public static final BlockEntry<Block> PANEL_BASE = metal("panel_base", MapColor.SNOW, 0);
    public static final BlockEntry<Block> LUZ_BASE = metal("luz_base", MapColor.SNOW, 15);
    public static final BlockEntry<TransparentBlock> CRISTAL_BASE = VoltajeEspacio.REGISTRATE
            .block("cristal_base", TransparentBlock::new)
            .properties(p -> p.mapColor(MapColor.NONE).strength(2, 12).sound(SoundType.GLASS).noOcclusion()
                    .isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false).isRedstoneConductor((st, l, pos) -> false))
            .item().build().register();
    public static final BlockEntry<BanderaBlock> BANDERA = VoltajeEspacio.REGISTRATE
            .block("bandera", BanderaBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(0.6f, 3).sound(SoundType.METAL).noOcclusion().noCollission().pushReaction(PushReaction.DESTROY))
            .item().build().register();

    // ---------------------------------------------------------------- máquinas

    public static final BlockEntry<AparatoBlock<GeneradorOxigenoBlockEntity>> GENERADOR_OXIGENO = aparato("generador_oxigeno", GeneradorOxigenoBlockEntity.class,
            () -> EspacioBlockEntities.GENERADOR_OXIGENO.get(), 9);
    public static final BlockEntry<AparatoBlock<GeneradorGravedadBlockEntity>> GENERADOR_GRAVEDAD = aparato("generador_gravedad", GeneradorGravedadBlockEntity.class,
            () -> EspacioBlockEntities.GENERADOR_GRAVEDAD.get(), 9);
    public static final BlockEntry<AparatoBlock<GeneradorHelioBlockEntity>> GENERADOR_HELIO = aparato("generador_helio", GeneradorHelioBlockEntity.class,
            () -> EspacioBlockEntities.GENERADOR_HELIO.get(), 12);

    public static final BlockEntry<AparatoBlock<HuertoBlockEntity>> HUERTO = aparato("huerto_espacial", HuertoBlockEntity.class,
            () -> EspacioBlockEntities.HUERTO.get(), 12);
    public static final BlockEntry<AparatoBlock<GeneradorHidrotermalBlockEntity>> GENERADOR_HIDROTERMAL = aparato("generador_hidrotermal", GeneradorHidrotermalBlockEntity.class,
            () -> EspacioBlockEntities.GENERADOR_HIDROTERMAL.get(), 10);
    public static final BlockEntry<BalizaSonarBlock> BALIZA_SONAR = VoltajeEspacio.REGISTRATE
            .block("baliza_sonar", BalizaSonarBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE).strength(3, 12).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops()
                    .lightLevel(st -> st.getValue(BalizaSonarBlock.PITIDOS) > 0 ? 14 : 6)).item().build().register();
    public static final BlockEntry<Block> LAMPARA_ABISAL = VoltajeEspacio.REGISTRATE
            .block("lampara_abisal", Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(1, 4).sound(SoundType.GLASS).lightLevel(st -> 15)).item().build().register();
    public static final BlockEntry<CompuertaBlock> COMPUERTA = VoltajeEspacio.REGISTRATE
            .block("compuerta_esclusa", p -> new CompuertaBlock(p, () -> EspacioBlockEntities.COMPUERTA.get()))
            .properties(p -> p.mapColor(MapColor.SNOW).strength(4, 16).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK)
                    .isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false).requiresCorrectToolForDrops())
            .item().build().register();

    public static final BlockEntry<TorreCargaBlock> TORRE_CARGA = VoltajeEspacio.REGISTRATE
            .block("torre_carga", p -> new TorreCargaBlock(p, () -> EspacioBlockEntities.TORRE_CARGA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE).strength(4, 12).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK)
                    .lightLevel(st -> st.getValue(TorreCargaBlock.PARTE) == TorreCargaBlock.ALTO - 1 ? 7 : 0).requiresCorrectToolForDrops())
            .item().build().register();

    // ---------------------------------------------------------------- las gigantes

    /** Las máquinas gigantes: se ponen de una vez, y sus huecos los llenan las piezas invisibles de Voltaje. */
    public static final BlockEntry<GiganteBlock<TerraformadorBlockEntity>> TERRAFORMADOR = VoltajeEspacio.REGISTRATE
            .block("terraformador", p -> new GiganteBlock<>(p, TerraformadorBlockEntity.class, () -> EspacioBlockEntities.TERRAFORMADOR.get(), Plantas.TORRE))
            .properties(p -> gigante(p).lightLevel(st -> st.getValue(GiganteBlock.ACTIVA) ? 12 : 0)).item().build().register();

    public static final BlockEntry<GiganteBlock<PortalEstelarBlockEntity>> PORTAL = VoltajeEspacio.REGISTRATE
            .block("portal_estelar", p -> new GiganteBlock<>(p, PortalEstelarBlockEntity.class, () -> EspacioBlockEntities.PORTAL.get(), Plantas.ARO))
            .properties(p -> gigante(p).lightLevel(st -> st.getValue(GiganteBlock.ACTIVA) ? 13 : 0)).item().build().register();

    // ---------------------------------------------------------------- la estación

    public static final BlockEntry<Block> CASCO_ESTACION = metal("casco_estacion", MapColor.SNOW, 0);
    public static final BlockEntry<Block> LAMINA = metal("lamina_dorada", MapColor.GOLD, 0);
    public static final BlockEntry<Block> VIGA = VoltajeEspacio.REGISTRATE.block("viga_estacion", Block::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(2, 10).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops()
                    .isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false).isRedstoneConductor((st, l, pos) -> false)).item().build().register();
    public static final BlockEntry<PuertoBlock> PUERTO = VoltajeEspacio.REGISTRATE.block("puerto_acoplamiento", PuertoBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_ORANGE).strength(3, 12).sound(SoundType.METAL).lightLevel(st -> 6).requiresCorrectToolForDrops()).item().build().register();

    // ---------------------------------------------------------------- los nidos de los selenitas

    public static final BlockEntry<Block> RESINA = VoltajeEspacio.REGISTRATE.block("resina_alienigena", Block::new)
            .properties(p -> p.mapColor(MapColor.COLOR_PURPLE).strength(1.2f, 4).sound(SoundType.HONEY_BLOCK).speedFactor(0.8f)).item().build().register();
    public static final BlockEntry<Block> BIOLUZ = VoltajeEspacio.REGISTRATE.block("bioluz", Block::new)
            .properties(p -> p.mapColor(MapColor.WARPED_WART_BLOCK).strength(0.8f).sound(SoundType.FROGLIGHT).lightLevel(st -> 11)).item().build().register();
    public static final BlockEntry<Block> BLOQUE_QUITINA = piedra("bloque_quitina", MapColor.COLOR_BLUE, 3, 9);
    public static final BlockEntry<HuevoBlock> HUEVO = VoltajeEspacio.REGISTRATE.block("huevo_alienigena", HuevoBlock::new)
            .properties(p -> p.mapColor(MapColor.WARPED_WART_BLOCK).strength(0.5f).sound(SoundType.FROGSPAWN).lightLevel(st -> 5).noOcclusion().randomTicks().pushReaction(PushReaction.DESTROY))
            .item().build().register();
    public static final BlockEntry<CapulloBlock> CAPULLO = VoltajeEspacio.REGISTRATE.block("capullo_real", p -> new CapulloBlock(p, () -> EspacioBlockEntities.CAPULLO.get()))
            .properties(p -> p.mapColor(MapColor.WARPED_WART_BLOCK).strength(30, 1200).sound(SoundType.SLIME_BLOCK).lightLevel(st -> 9).noOcclusion().pushReaction(PushReaction.BLOCK))
            .item().build().register();

    // ----------------------------------------------------------------

    private static BlockBehaviour.Properties roca(BlockBehaviour.Properties p, MapColor color, float dureza, float aguante) {
        return p.mapColor(color).strength(dureza, aguante).sound(SoundType.STONE).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties gigante(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.METAL).strength(4, 16).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK).requiresCorrectToolForDrops()
                .isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false).isRedstoneConductor((st, l, pos) -> false);
    }

    private static BlockEntry<Block> piedra(String nombre, MapColor color, float dureza, float aguante) {
        return VoltajeEspacio.REGISTRATE.block(nombre, Block::new).properties(p -> roca(p, color, dureza, aguante)).item().build().register();
    }

    private static BlockEntry<Block> polvo(String nombre, MapColor color) {
        return VoltajeEspacio.REGISTRATE.block(nombre, Block::new)
                .properties(p -> p.mapColor(color).strength(0.6f).sound(SoundType.SUSPICIOUS_SAND)).item().build().register();
    }

    private static BlockEntry<Block> hielo(String nombre, MapColor color) {
        return VoltajeEspacio.REGISTRATE.block(nombre, Block::new)
                .properties(p -> p.mapColor(color).strength(0.8f).friction(0.98f).sound(SoundType.GLASS)).item().build().register();
    }

    /** Lo que crece en el fondo del mar: la luz que da por el tallo y por la punta. */
    private static BlockEntry<PlantaAbisalBlock> planta(String nombre, MapColor color, boolean alta, int tallo, int punta) {
        return VoltajeEspacio.REGISTRATE.block(nombre, p -> new PlantaAbisalBlock(p, alta))
                .properties(p -> p.mapColor(color).instabreak().noCollission().noOcclusion().sound(SoundType.WET_GRASS).offsetType(BlockBehaviour.OffsetType.XZ).dynamicShape()
                        .lightLevel(st -> st.getValue(PlantaAbisalBlock.PUNTA) ? punta : tallo).pushReaction(PushReaction.DESTROY))
                .item().build().register();
    }

    private static BlockEntry<Block> metal(String nombre, MapColor color, int luz) {
        return VoltajeEspacio.REGISTRATE.block(nombre, Block::new)
                .properties(p -> p.mapColor(color).strength(3, 12).sound(SoundType.METAL).lightLevel(st -> luz).requiresCorrectToolForDrops()).item().build().register();
    }

    private static <T extends BlockEntity> BlockEntry<AparatoBlock<T>> aparato(String nombre, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo, int luz) {
        return VoltajeEspacio.REGISTRATE
                .block(nombre, p -> new AparatoBlock<T>(p, clase, tipo, null))
                .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_GRAY).strength(3, 8).sound(SoundType.METAL).noOcclusion()
                        .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? luz : 0).requiresCorrectToolForDrops())
                .item().build().register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
