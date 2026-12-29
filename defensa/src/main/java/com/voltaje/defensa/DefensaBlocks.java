package com.voltaje.defensa;

import java.util.function.Supplier;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.defensa.barrera.AlambradaBlock;
import com.voltaje.defensa.barrera.MinaBlock;
import com.voltaje.defensa.barrera.MinaElectricaBlock;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.barrera.PinchosBlock;
import com.voltaje.defensa.barrera.PuertaBlindadaBlock;
import com.voltaje.defensa.basenemiga.NucleoEnemigoBlock;
import com.voltaje.defensa.basenemiga.TorretaEnemigaBlock;
import com.voltaje.defensa.bunker.AspilleraBlock;
import com.voltaje.defensa.bunker.CristalBlindadoBlock;
import com.voltaje.defensa.bunker.RejillaBlock;
import com.voltaje.defensa.bunker.TrampillaBlindadaBlock;
import com.voltaje.defensa.camara.CamaraBlock;
import com.voltaje.defensa.camara.MonitorBlock;
import com.voltaje.defensa.campo.CampoEnergiaBlock;
import com.voltaje.defensa.campo.PosteEnergiaBlock;
import com.voltaje.defensa.canon.BaseCanonBlock;
import com.voltaje.defensa.canon.CanonPesadoBlockEntity;
import com.voltaje.defensa.capsula.CascoBunkerBlock;
import com.voltaje.defensa.capsula.ConsolaBunkerBlock;
import com.voltaje.defensa.cuartel.CuartelBlock;
import com.voltaje.defensa.dron.HangarDronBlockEntity;
import com.voltaje.defensa.fabrica.FabricaBlock;
import com.voltaje.defensa.gui.TipoDefensa;
import com.voltaje.defensa.mando.CentroMandoBlockEntity;
import com.voltaje.defensa.nucleo.NucleoBlock;
import com.voltaje.defensa.guerra.NucleoGuerraBlock;
import com.voltaje.defensa.ovni.TransmisorBlock;
import com.voltaje.defensa.panico.BotonPanicoBlock;
import com.voltaje.defensa.porton.PortonBlock;
import com.voltaje.defensa.puente.HojaPuenteBlock;
import com.voltaje.defensa.puente.PuenteBlock;
import com.voltaje.defensa.radar.RadarBaseBlockEntity;
import com.voltaje.defensa.senuelo.SenueloBlock;
import com.voltaje.defensa.silo.CompuertaSiloBlock;
import com.voltaje.defensa.silo.SiloBlock;
import com.voltaje.defensa.torreta.AmetralladoraBlockEntity;
import com.voltaje.defensa.torreta.AntiaereaBlockEntity;
import com.voltaje.defensa.torreta.CriogenicaBlockEntity;
import com.voltaje.defensa.torreta.FrancotiradoraBlockEntity;
import com.voltaje.defensa.torreta.LanzallamasBlockEntity;
import com.voltaje.defensa.torreta.MorteroBlockEntity;
import com.voltaje.defensa.torreta.ReparadoraBlockEntity;
import com.voltaje.defensa.torreta.SonicaBlockEntity;
import com.voltaje.defensa.torreta.TorretaBase;
import com.voltaje.defensa.torreta.TorretaDefensaBlock;
import com.voltaje.defensa.torreta.TripuladaBlock;
import com.voltaje.defensa.trampa.PrensaBlock;
import com.voltaje.defensa.trampa.SueloFalsoBlock;
import com.voltaje.defensa.tren.TorretaTrenBlockEntity;
import com.voltaje.defensa.tren.TorretaTrenMovimiento;
import com.voltaje.defensa.vehiculo.EstacionBlockEntity;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.multibloque.CarcasaConBEBlock;

import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DefensaBlocks {

    // ---------------------------------------------------------------- núcleo y mandos

    public static final BlockEntry<NucleoBlock> NUCLEO = VoltajeDefensa.REGISTRATE
            .block("nucleo_base", p -> new NucleoBlock(p, () -> DefensaBlockEntities.NUCLEO.get()))
            // las explosiones no lo rompen: le quitan vida
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(5f, 3_600_000f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 14 : 8).pushReaction(PushReaction.BLOCK).requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<BloqueDefensa<RadarBaseBlockEntity>> RADAR_BASE = aparato("radar_base", RadarBaseBlockEntity.class,
            () -> DefensaBlockEntities.RADAR_BASE.get(), Block.box(1, 0, 1, 15, 14, 15), 6);

    public static final BlockEntry<BloqueDefensa<CentroMandoBlockEntity>> CENTRO_MANDO = aparato("centro_mando", CentroMandoBlockEntity.class,
            () -> DefensaBlockEntities.CENTRO_MANDO.get(), null, 9);

    // ---------------------------------------------------------------- torretas

    public static final BlockEntry<TorretaDefensaBlock<AmetralladoraBlockEntity>> AMETRALLADORA = torreta("torreta_ametralladora",
            AmetralladoraBlockEntity.class, () -> DefensaBlockEntities.AMETRALLADORA.get(), TipoDefensa.AMETRALLADORA);
    public static final BlockEntry<TorretaDefensaBlock<LanzallamasBlockEntity>> LANZALLAMAS = torreta("torreta_lanzallamas",
            LanzallamasBlockEntity.class, () -> DefensaBlockEntities.LANZALLAMAS.get(), TipoDefensa.LANZALLAMAS);
    public static final BlockEntry<TorretaDefensaBlock<MorteroBlockEntity>> MORTERO = torreta("torreta_mortero",
            MorteroBlockEntity.class, () -> DefensaBlockEntities.MORTERO.get(), TipoDefensa.MORTERO);
    public static final BlockEntry<TorretaDefensaBlock<CriogenicaBlockEntity>> CRIOGENICA = torreta("torreta_criogenica",
            CriogenicaBlockEntity.class, () -> DefensaBlockEntities.CRIOGENICA.get(), TipoDefensa.CRIOGENICA);
    public static final BlockEntry<TorretaDefensaBlock<AntiaereaBlockEntity>> ANTIAEREA = torreta("torreta_antiaerea",
            AntiaereaBlockEntity.class, () -> DefensaBlockEntities.ANTIAEREA.get(), TipoDefensa.ANTIAEREA);

    public static final BlockEntry<TorretaDefensaBlock<FrancotiradoraBlockEntity>> FRANCOTIRADORA = torreta("torreta_francotiradora",
            FrancotiradoraBlockEntity.class, () -> DefensaBlockEntities.FRANCOTIRADORA.get(), TipoDefensa.FRANCOTIRADORA);
    public static final BlockEntry<TorretaDefensaBlock<SonicaBlockEntity>> SONICA = torreta("torreta_sonica",
            SonicaBlockEntity.class, () -> DefensaBlockEntities.SONICA.get(), TipoDefensa.SONICA);
    public static final BlockEntry<TorretaDefensaBlock<ReparadoraBlockEntity>> REPARADORA = torreta("torreta_reparadora",
            ReparadoraBlockEntity.class, () -> DefensaBlockEntities.REPARADORA.get(), TipoDefensa.REPARADORA);

    public static final BlockEntry<TripuladaBlock> TRIPULADA = VoltajeDefensa.REGISTRATE
            .block("torreta_tripulada", p -> new TripuladaBlock(p, () -> DefensaBlockEntities.TRIPULADA.get()))
            .properties(DefensaBlocks::deTorreta)
            .item().build()
            .register();

    public static final BlockEntry<TorretaDefensaBlock<CanonPesadoBlockEntity>> CANON_PESADO = torreta("canon_pesado",
            CanonPesadoBlockEntity.class, () -> DefensaBlockEntities.CANON_PESADO.get(), TipoDefensa.CANON_PESADO);
    public static final BlockEntry<BaseCanonBlock> BASE_CANON = VoltajeDefensa.REGISTRATE
            .block("base_canon", BaseCanonBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(4f, 12f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<FabricaBlock> FABRICA = VoltajeDefensa.REGISTRATE
            .block("fabrica_municion", p -> new FabricaBlock(p, () -> DefensaBlockEntities.FABRICA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(3f, 6f).sound(SoundType.METAL)
                    .lightLevel(MaquinaGranjaBlock::luz).requiresCorrectToolForDrops())
            .item().build()
            .register();

    // ---------------------------------------------------------------- barreras

    public static final BlockEntry<MuroBlindadoBlock> MURO = VoltajeDefensa.REGISTRATE
            .block("muro_blindado", MuroBlindadoBlock::new)
            // resistencia baja a propósito: así las explosiones le "llegan" y BarreraEventos las convierte en grietas
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(8f, 6f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<PuertaBlindadaBlock> PUERTA = VoltajeDefensa.REGISTRATE
            .block("puerta_blindada", PuertaBlindadaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(12f, 1200f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                    .pushReaction(PushReaction.DESTROY).requiresCorrectToolForDrops())
            .item(DoubleHighBlockItem::new).build()
            .register();

    public static final BlockEntry<AlambradaBlock> ALAMBRADA = VoltajeDefensa.REGISTRATE
            .block("alambrada_electrica", p -> new AlambradaBlock(p, () -> DefensaBlockEntities.ALAMBRADA.get()))
            .properties(p -> p.mapColor(MapColor.METAL).strength(3f, 8f).sound(SoundType.CHAIN).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 4 : 0).requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<MinaBlock> MINA_EXPLOSIVA = mina("mina_explosiva", false);
    public static final BlockEntry<MinaBlock> MINA_HUMO = mina("mina_humo", true);

    public static final BlockEntry<MinaElectricaBlock> MINA_ELECTRICA = VoltajeDefensa.REGISTRATE
            .block("mina_electrica", p -> new MinaElectricaBlock(p, () -> DefensaBlockEntities.MINA_ELECTRICA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(1f, 6f).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 4 : 0).pushReaction(PushReaction.DESTROY))
            .item().build()
            .register();

    public static final BlockEntry<PosteEnergiaBlock> POSTE_ENERGIA = VoltajeDefensa.REGISTRATE
            .block("poste_energia", p -> new PosteEnergiaBlock(p, () -> DefensaBlockEntities.POSTE_ENERGIA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(5f, 1200f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 9 : 0).pushReaction(PushReaction.BLOCK).requiresCorrectToolForDrops())
            .item().build()
            .register();
    /** El campo entre dos postes: lo ponen y lo quitan ellos (no hay objeto). */
    public static final BlockEntry<CampoEnergiaBlock> CAMPO_ENERGIA = VoltajeDefensa.REGISTRATE
            .block("campo_energia", CampoEnergiaBlock::new)
            .properties(p -> p.mapColor(MapColor.NONE).strength(-1f, 3_600_000f).sound(SoundType.GLASS).noOcclusion().dynamicShape().forceSolidOn()
                    .lightLevel(st -> 7).noLootTable().replaceable().forceSolidOn().pushReaction(PushReaction.DESTROY)
                    .isSuffocating((st, l, pos) -> false).isViewBlocking((st, l, pos) -> false).isRedstoneConductor((st, l, pos) -> false)
                    .isValidSpawn((st, l, pos, e) -> false))
            .register();

    public static final BlockEntry<PortonBlock> PORTON = VoltajeDefensa.REGISTRATE
            .block("porton_blindado", p -> new PortonBlock(p, () -> DefensaBlockEntities.PORTON.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(12f, 1200f).sound(SoundType.NETHERITE_BLOCK).noOcclusion().dynamicShape().forceSolidOn()
                    .pushReaction(PushReaction.BLOCK).requiresCorrectToolForDrops().isValidSpawn((st, l, pos, e) -> false))
            .item().build()
            .register();

    public static final BlockEntry<PinchosBlock> PINCHOS = VoltajeDefensa.REGISTRATE
            .block("pinchos_electricos", p -> new PinchosBlock(p, () -> DefensaBlockEntities.PINCHOS.get()))
            .properties(p -> p.mapColor(MapColor.METAL).strength(3f, 8f).sound(SoundType.METAL)
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 4 : 0).requiresCorrectToolForDrops())
            .item().build()
            .register();

    // ---------------------------------------------------------------- botón del pánico, trampas y puente levadizo

    public static final BlockEntry<BotonPanicoBlock> BOTON_PANICO = VoltajeDefensa.REGISTRATE
            .block("boton_panico", p -> new BotonPanicoBlock(p, () -> DefensaBlockEntities.BOTON_PANICO.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_RED).strength(2f, 1200f).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 10 : 3).pushReaction(PushReaction.DESTROY))
            .item().build()
            .register();

    public static final BlockEntry<NucleoEnemigoBlock> NUCLEO_ENEMIGO = VoltajeDefensa.REGISTRATE
            .block("nucleo_enemigo", p -> new NucleoEnemigoBlock(p, () -> DefensaBlockEntities.NUCLEO_ENEMIGO.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_RED).strength(6f, 3_600_000f).sound(SoundType.NETHERITE_BLOCK).noOcclusion().noLootTable()
                    .lightLevel(st -> 11).pushReaction(PushReaction.BLOCK))
            .item().build()
            .register();
    public static final BlockEntry<TorretaEnemigaBlock> TORRETA_ENEMIGA = VoltajeDefensa.REGISTRATE
            .block("torreta_enemiga", p -> new TorretaEnemigaBlock(p, () -> DefensaBlockEntities.TORRETA_ENEMIGA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(9f, 30f).sound(SoundType.NETHERITE_BLOCK).noOcclusion().requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<SueloFalsoBlock> SUELO_FALSO = VoltajeDefensa.REGISTRATE
            .block("suelo_falso", p -> new SueloFalsoBlock(p, () -> DefensaBlockEntities.SUELO_FALSO.get()))
            .properties(p -> p.mapColor(MapColor.METAL).strength(3f, 8f).sound(SoundType.METAL).noOcclusion().dynamicShape().forceSolidOn().requiresCorrectToolForDrops()
                    .isSuffocating((st, l, pos) -> false).isViewBlocking((st, l, pos) -> false).isRedstoneConductor((st, l, pos) -> false)
                    .isValidSpawn((st, l, pos, e) -> false))
            .item().build()
            .register();

    public static final BlockEntry<PrensaBlock> PRENSA = VoltajeDefensa.REGISTRATE
            .block("prensa_trampa", p -> new PrensaBlock(p, () -> DefensaBlockEntities.PRENSA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(4f, 12f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 4 : 0).requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<PuenteBlock> PUENTE = VoltajeDefensa.REGISTRATE
            .block("puente_levadizo", p -> new PuenteBlock(p, () -> DefensaBlockEntities.PUENTE.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_BROWN).strength(6f, 1200f).sound(SoundType.NETHERITE_BLOCK).noOcclusion().dynamicShape().forceSolidOn()
                    .pushReaction(PushReaction.BLOCK).requiresCorrectToolForDrops().isValidSpawn((st, l, pos, e) -> false)
                    .isSuffocating((st, l, pos) -> false).isViewBlocking((st, l, pos) -> false).isRedstoneConductor((st, l, pos) -> false))
            .item().build()
            .register();
    /** La pared que hace el puente levantado: la pone y la quita él (no hay objeto). */
    public static final BlockEntry<HojaPuenteBlock> HOJA_PUENTE = VoltajeDefensa.REGISTRATE
            .block("hoja_puente", HojaPuenteBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_BROWN).strength(-1f, 3_600_000f).sound(SoundType.NETHERITE_BLOCK).noOcclusion().forceSolidOn().noLootTable()
                    .pushReaction(PushReaction.BLOCK).isSuffocating((st, l, pos) -> false).isViewBlocking((st, l, pos) -> false)
                    .isRedstoneConductor((st, l, pos) -> false).isValidSpawn((st, l, pos, e) -> false))
            .register();

    // ---------------------------------------------------------------- cápsula búnker (sus bloques van y vienen con ella: no hay objetos)

    public static final BlockEntry<CascoBunkerBlock> CASCO_BUNKER = VoltajeDefensa.REGISTRATE
            .block("casco_bunker", CascoBunkerBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(14f, 1200f).sound(SoundType.NETHERITE_BLOCK).noLootTable().noOcclusion()
                    .lightLevel(st -> st.getValue(CascoBunkerBlock.PARTE) == CascoBunkerBlock.Parte.LUZ ? 14 : 0).pushReaction(PushReaction.BLOCK)
                    .isValidSpawn((st, l, pos, e) -> false))
            .register();
    public static final BlockEntry<PuertaBlindadaBlock> PUERTA_BUNKER = VoltajeDefensa.REGISTRATE
            .block("puerta_bunker", PuertaBlindadaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(14f, 1200f).sound(SoundType.NETHERITE_BLOCK).noOcclusion().noLootTable()
                    .pushReaction(PushReaction.BLOCK))
            .register();
    public static final BlockEntry<ConsolaBunkerBlock> CONSOLA_BUNKER = VoltajeDefensa.REGISTRATE
            .block("consola_bunker", p -> new ConsolaBunkerBlock(p, () -> DefensaBlockEntities.CONSOLA_BUNKER.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(-1f, 3_600_000f).sound(SoundType.NETHERITE_BLOCK).noOcclusion().noLootTable()
                    .lightLevel(st -> 9).pushReaction(PushReaction.BLOCK))
            .register();

    // ---------------------------------------------------------------- piezas de búnker

    /** Los cristales blindados pegados se unen en una sola ventana. */
    public static final BlockEntry<CristalBlindadoBlock> CRISTAL = VoltajeDefensa.REGISTRATE
            .block("cristal_blindado", CristalBlindadoBlock::new)
            .properties(p -> p.mapColor(MapColor.NONE).strength(6f, 1200f).sound(SoundType.GLASS).noOcclusion().requiresCorrectToolForDrops()
                    .isSuffocating((st, l, pos) -> false).isViewBlocking((st, l, pos) -> false).isRedstoneConductor((st, l, pos) -> false)
                    .isValidSpawn((st, l, pos, e) -> false))
            .onRegister(CreateRegistrate.connectedTextures(() -> com.voltaje.defensa.client.CristalUnido.crear()))
            .item().build()
            .register();

    public static final BlockEntry<AspilleraBlock> ASPILLERA = VoltajeDefensa.REGISTRATE
            .block("aspillera", AspilleraBlock::new)
            .properties(DefensaBlocks::deBunker)
            .item().build()
            .register();

    public static final BlockEntry<TrampillaBlindadaBlock> TRAMPILLA = VoltajeDefensa.REGISTRATE
            .block("trampilla_blindada", TrampillaBlindadaBlock::new)
            .properties(p -> deBunker(p).isValidSpawn((st, l, pos, e) -> false))
            .item().build()
            .register();

    public static final BlockEntry<RejillaBlock> REJILLA = VoltajeDefensa.REGISTRATE
            .block("rejilla_blindada", RejillaBlock::new)
            .properties(DefensaBlocks::deBunker)
            .item().build()
            .register();

    // ---------------------------------------------------------------- vehículos

    public static final BlockEntry<BloqueDefensa<EstacionBlockEntity>> ESTACION = aparato("estacion_blindada", EstacionBlockEntity.class,
            () -> DefensaBlockEntities.ESTACION.get(), Block.box(0, 0, 0, 16, 5, 16), 9);

    // ---------------------------------------------------------------- cámaras

    public static final BlockEntry<CamaraBlock> CAMARA = VoltajeDefensa.REGISTRATE
            .block("camara_vigilancia", p -> new CamaraBlock(p, () -> DefensaBlockEntities.CAMARA.get()))
            .properties(p -> p.mapColor(MapColor.METAL).strength(2f, 8f).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.DESTROY))
            .item().build()
            .register();
    public static final BlockEntry<MonitorBlock> MONITOR = VoltajeDefensa.REGISTRATE
            .block("monitor_camaras", p -> new MonitorBlock(p, () -> DefensaBlockEntities.MONITOR.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(3f, 8f).sound(SoundType.METAL)
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 8 : 0).requiresCorrectToolForDrops())
            .item().build()
            .register();

    // ---------------------------------------------------------------- dron y señuelo

    public static final BlockEntry<BloqueDefensa<HangarDronBlockEntity>> HANGAR_DRON = aparato("hangar_dron", HangarDronBlockEntity.class,
            () -> DefensaBlockEntities.HANGAR_DRON.get(), Block.box(0, 0, 0, 16, 7, 16), 7);

    public static final BlockEntry<SenueloBlock> SENUELO = VoltajeDefensa.REGISTRATE
            .block("senuelo", p -> new SenueloBlock(p, () -> DefensaBlockEntities.SENUELO.get()))
            // aguanta las explosiones: los zapadores vienen a estallar justo aquí
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(4f, 1200f).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 10 : 0).requiresCorrectToolForDrops())
            .item().build()
            .register();

    /** Llama a la invasión ovni. */
    public static final BlockEntry<TransmisorBlock> TRANSMISOR = VoltajeDefensa.REGISTRATE
            .block("transmisor", p -> new TransmisorBlock(p, () -> DefensaBlockEntities.TRANSMISOR.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GREEN).strength(4f, 1200f).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 13 : 3).requiresCorrectToolForDrops())
            .item().build()
            .register();

    /** El de la guerra de bases. No hay explosión que lo rompa: solo se le quita vida en la guerra. */
    public static final BlockEntry<NucleoGuerraBlock> NUCLEO_GUERRA = VoltajeDefensa.REGISTRATE
            .block("nucleo_guerra", p -> new NucleoGuerraBlock(p, () -> DefensaBlockEntities.NUCLEO_GUERRA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_LIGHT_BLUE).strength(6f, 3_600_000f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                    .pushReaction(PushReaction.BLOCK).lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 15 : 10).requiresCorrectToolForDrops())
            .item().build()
            .register();

    // ---------------------------------------------------------------- cuartel, silo y trenes

    public static final BlockEntry<CuartelBlock> CUARTEL = VoltajeDefensa.REGISTRATE
            .block("cuartel_robots", p -> new CuartelBlock(p, () -> DefensaBlockEntities.CUARTEL.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(4f, 12f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                    .lightLevel(MaquinaGranjaBlock::luz).requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<SiloBlock> SILO = VoltajeDefensa.REGISTRATE
            .block("silo_misiles", p -> new SiloBlock(p, () -> DefensaBlockEntities.SILO.get()))
            .properties(p -> deSilo(p).lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 12 : st.getValue(SiloBlock.FORMADO) ? 6 : 0))
            .item().build()
            .register();
    public static final BlockEntry<CarcasaConBEBlock> CARCASA_SILO = VoltajeDefensa.REGISTRATE
            .block("carcasa_silo", p -> new CarcasaConBEBlock(p, () -> DefensaBlockEntities.PIEZA.get()))
            .properties(DefensaBlocks::deSilo)
            .item().build()
            .register();
    public static final BlockEntry<CompuertaSiloBlock> COMPUERTA_SILO = VoltajeDefensa.REGISTRATE
            .block("compuerta_silo", CompuertaSiloBlock::new)
            .properties(p -> deSilo(p).noOcclusion())
            .item().build()
            .register();

    /** Vale en el suelo y también montada en un tren o en cualquier estructura que se mueva. */
    public static final BlockEntry<TorretaDefensaBlock<TorretaTrenBlockEntity>> TORRETA_TREN = VoltajeDefensa.REGISTRATE
            .block("torreta_tren", p -> new TorretaDefensaBlock<TorretaTrenBlockEntity>(p, TorretaTrenBlockEntity.class, () -> DefensaBlockEntities.TORRETA_TREN.get(), TipoDefensa.AMETRALLADORA))
            .properties(DefensaBlocks::deTorreta)
            .onRegister(MovementBehaviour.movementBehaviour(new TorretaTrenMovimiento()))
            .item().build()
            .register();

    // ---------------------------------------------------------------- ayudas

    private static BlockBehaviour.Properties deSilo(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_GRAY).strength(5f, 1200f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties deBunker(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_GRAY).strength(8f, 1200f).sound(SoundType.NETHERITE_BLOCK).noOcclusion().requiresCorrectToolForDrops();
    }

    private static BlockBehaviour.Properties deTorreta(BlockBehaviour.Properties p) {
        return p.mapColor(MapColor.COLOR_GRAY).strength(4f, 12f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                .lightLevel(st -> st.getValue(MaquinaGranjaBlock.ACTIVA) ? 5 : 0).requiresCorrectToolForDrops();
    }

    private static <T extends TorretaBase> BlockEntry<TorretaDefensaBlock<T>> torreta(String nombre, Class<T> clase,
            Supplier<BlockEntityType<? extends T>> tipo, TipoDefensa gui) {
        return VoltajeDefensa.REGISTRATE
                .block(nombre, p -> new TorretaDefensaBlock<T>(p, clase, tipo, gui))
                .properties(DefensaBlocks::deTorreta)
                .item().build()
                .register();
    }

    private static <T extends BlockEntity> BlockEntry<BloqueDefensa<T>> aparato(String nombre, Class<T> clase,
            Supplier<BlockEntityType<? extends T>> tipo, VoxelShape forma, int luz) {
        return VoltajeDefensa.REGISTRATE
                .block(nombre, p -> new BloqueDefensa<T>(p, clase, tipo, forma))
                .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(3f, 8f).sound(SoundType.METAL).noOcclusion()
                        .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? luz : 0).requiresCorrectToolForDrops())
                .item().build()
                .register();
    }

    private static BlockEntry<MinaBlock> mina(String nombre, boolean humo) {
        return VoltajeDefensa.REGISTRATE
                .block(nombre, p -> new MinaBlock(p, humo))
                .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(0.5f, 6f).sound(SoundType.METAL).noOcclusion().noCollission()
                        .pushReaction(PushReaction.DESTROY))
                .item().build()
                .register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
