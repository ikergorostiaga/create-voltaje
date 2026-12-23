package com.voltaje.defensa;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.defensa.barrera.AlambradaBlockEntity;
import com.voltaje.defensa.barrera.MinaElectricaBlockEntity;
import com.voltaje.defensa.barrera.PinchosBlockEntity;
import com.voltaje.defensa.camara.CamaraBlockEntity;
import com.voltaje.defensa.camara.MonitorBlockEntity;
import com.voltaje.defensa.campo.PosteEnergiaBlockEntity;
import com.voltaje.defensa.canon.CanonPesadoBlockEntity;
import com.voltaje.defensa.dron.HangarDronBlockEntity;
import com.voltaje.defensa.fabrica.FabricaBlockEntity;
import com.voltaje.defensa.mando.CentroMandoBlockEntity;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.porton.PortonBlockEntity;
import com.voltaje.defensa.radar.RadarBaseBlockEntity;
import com.voltaje.defensa.senuelo.SenueloBlockEntity;
import com.voltaje.defensa.torreta.AmetralladoraBlockEntity;
import com.voltaje.defensa.torreta.AntiaereaBlockEntity;
import com.voltaje.defensa.torreta.CriogenicaBlockEntity;
import com.voltaje.defensa.torreta.FrancotiradoraBlockEntity;
import com.voltaje.defensa.torreta.LanzallamasBlockEntity;
import com.voltaje.defensa.torreta.MorteroBlockEntity;
import com.voltaje.defensa.torreta.ReparadoraBlockEntity;
import com.voltaje.defensa.torreta.SonicaBlockEntity;
import com.voltaje.defensa.torreta.TripuladaBlockEntity;
import com.voltaje.defensa.vehiculo.EstacionBlockEntity;

public class DefensaBlockEntities {

    public static final BlockEntityEntry<NucleoBlockEntity> NUCLEO = VoltajeDefensa.REGISTRATE
            .blockEntity("nucleo_base", NucleoBlockEntity::new)
            .validBlocks(DefensaBlocks.NUCLEO)
            .renderer(() -> com.voltaje.defensa.client.NucleoRenderer::new)
            .register();

    public static final BlockEntityEntry<RadarBaseBlockEntity> RADAR_BASE = VoltajeDefensa.REGISTRATE
            .blockEntity("radar_base", RadarBaseBlockEntity::new)
            .validBlocks(DefensaBlocks.RADAR_BASE)
            .renderer(() -> com.voltaje.defensa.client.RadarBaseRenderer::new)
            .register();

    public static final BlockEntityEntry<CentroMandoBlockEntity> CENTRO_MANDO = VoltajeDefensa.REGISTRATE
            .blockEntity("centro_mando", CentroMandoBlockEntity::new)
            .validBlocks(DefensaBlocks.CENTRO_MANDO)
            .register();

    public static final BlockEntityEntry<AmetralladoraBlockEntity> AMETRALLADORA = VoltajeDefensa.REGISTRATE
            .blockEntity("torreta_ametralladora", AmetralladoraBlockEntity::new)
            .validBlocks(DefensaBlocks.AMETRALLADORA)
            .renderer(() -> com.voltaje.defensa.client.TorretaDefensaRenderer::new)
            .register();

    public static final BlockEntityEntry<LanzallamasBlockEntity> LANZALLAMAS = VoltajeDefensa.REGISTRATE
            .blockEntity("torreta_lanzallamas", LanzallamasBlockEntity::new)
            .validBlocks(DefensaBlocks.LANZALLAMAS)
            .renderer(() -> com.voltaje.defensa.client.TorretaDefensaRenderer::new)
            .register();

    public static final BlockEntityEntry<MorteroBlockEntity> MORTERO = VoltajeDefensa.REGISTRATE
            .blockEntity("torreta_mortero", MorteroBlockEntity::new)
            .validBlocks(DefensaBlocks.MORTERO)
            .renderer(() -> com.voltaje.defensa.client.TorretaDefensaRenderer::new)
            .register();

    public static final BlockEntityEntry<CriogenicaBlockEntity> CRIOGENICA = VoltajeDefensa.REGISTRATE
            .blockEntity("torreta_criogenica", CriogenicaBlockEntity::new)
            .validBlocks(DefensaBlocks.CRIOGENICA)
            .renderer(() -> com.voltaje.defensa.client.TorretaDefensaRenderer::new)
            .register();

    public static final BlockEntityEntry<AntiaereaBlockEntity> ANTIAEREA = VoltajeDefensa.REGISTRATE
            .blockEntity("torreta_antiaerea", AntiaereaBlockEntity::new)
            .validBlocks(DefensaBlocks.ANTIAEREA)
            .renderer(() -> com.voltaje.defensa.client.TorretaDefensaRenderer::new)
            .register();

    public static final BlockEntityEntry<FabricaBlockEntity> FABRICA = VoltajeDefensa.REGISTRATE
            .blockEntity("fabrica_municion", FabricaBlockEntity::new)
            .validBlocks(DefensaBlocks.FABRICA)
            .register();

    public static final BlockEntityEntry<AlambradaBlockEntity> ALAMBRADA = VoltajeDefensa.REGISTRATE
            .blockEntity("alambrada_electrica", AlambradaBlockEntity::new)
            .validBlocks(DefensaBlocks.ALAMBRADA)
            .register();

    public static final BlockEntityEntry<MinaElectricaBlockEntity> MINA_ELECTRICA = VoltajeDefensa.REGISTRATE
            .blockEntity("mina_electrica", MinaElectricaBlockEntity::new)
            .validBlocks(DefensaBlocks.MINA_ELECTRICA)
            .register();

    public static final BlockEntityEntry<FrancotiradoraBlockEntity> FRANCOTIRADORA = VoltajeDefensa.REGISTRATE
            .blockEntity("torreta_francotiradora", FrancotiradoraBlockEntity::new)
            .validBlocks(DefensaBlocks.FRANCOTIRADORA)
            .renderer(() -> com.voltaje.defensa.client.TorretaDefensaRenderer::new)
            .register();

    public static final BlockEntityEntry<SonicaBlockEntity> SONICA = VoltajeDefensa.REGISTRATE
            .blockEntity("torreta_sonica", SonicaBlockEntity::new)
            .validBlocks(DefensaBlocks.SONICA)
            .renderer(() -> com.voltaje.defensa.client.TorretaDefensaRenderer::new)
            .register();

    public static final BlockEntityEntry<ReparadoraBlockEntity> REPARADORA = VoltajeDefensa.REGISTRATE
            .blockEntity("torreta_reparadora", ReparadoraBlockEntity::new)
            .validBlocks(DefensaBlocks.REPARADORA)
            .renderer(() -> com.voltaje.defensa.client.TorretaDefensaRenderer::new)
            .register();

    public static final BlockEntityEntry<TripuladaBlockEntity> TRIPULADA = VoltajeDefensa.REGISTRATE
            .blockEntity("torreta_tripulada", TripuladaBlockEntity::new)
            .validBlocks(DefensaBlocks.TRIPULADA)
            .renderer(() -> com.voltaje.defensa.client.TripuladaRenderer::new)
            .register();

    public static final BlockEntityEntry<CanonPesadoBlockEntity> CANON_PESADO = VoltajeDefensa.REGISTRATE
            .blockEntity("canon_pesado", CanonPesadoBlockEntity::new)
            .validBlocks(DefensaBlocks.CANON_PESADO)
            .renderer(() -> com.voltaje.defensa.client.CanonPesadoRenderer::new)
            .register();

    public static final BlockEntityEntry<PosteEnergiaBlockEntity> POSTE_ENERGIA = VoltajeDefensa.REGISTRATE
            .blockEntity("poste_energia", PosteEnergiaBlockEntity::new)
            .validBlocks(DefensaBlocks.POSTE_ENERGIA)
            .register();

    public static final BlockEntityEntry<PortonBlockEntity> PORTON = VoltajeDefensa.REGISTRATE
            .blockEntity("porton_blindado", PortonBlockEntity::new)
            .validBlocks(DefensaBlocks.PORTON)
            .renderer(() -> com.voltaje.defensa.client.PortonRenderer::new)
            .register();

    public static final BlockEntityEntry<PinchosBlockEntity> PINCHOS = VoltajeDefensa.REGISTRATE
            .blockEntity("pinchos_electricos", PinchosBlockEntity::new)
            .validBlocks(DefensaBlocks.PINCHOS)
            .renderer(() -> com.voltaje.defensa.client.PinchosRenderer::new)
            .register();

    public static final BlockEntityEntry<HangarDronBlockEntity> HANGAR_DRON = VoltajeDefensa.REGISTRATE
            .blockEntity("hangar_dron", HangarDronBlockEntity::new)
            .validBlocks(DefensaBlocks.HANGAR_DRON)
            .register();

    public static final BlockEntityEntry<SenueloBlockEntity> SENUELO = VoltajeDefensa.REGISTRATE
            .blockEntity("senuelo", SenueloBlockEntity::new)
            .validBlocks(DefensaBlocks.SENUELO)
            .renderer(() -> com.voltaje.defensa.client.SenueloRenderer::new)
            .register();

    public static final BlockEntityEntry<EstacionBlockEntity> ESTACION = VoltajeDefensa.REGISTRATE
            .blockEntity("estacion_blindada", EstacionBlockEntity::new)
            .validBlocks(DefensaBlocks.ESTACION)
            .register();

    public static final BlockEntityEntry<CamaraBlockEntity> CAMARA = VoltajeDefensa.REGISTRATE
            .blockEntity("camara_vigilancia", CamaraBlockEntity::new)
            .validBlocks(DefensaBlocks.CAMARA)
            .renderer(() -> com.voltaje.defensa.client.CamaraRenderer::new)
            .register();

    public static final BlockEntityEntry<MonitorBlockEntity> MONITOR = VoltajeDefensa.REGISTRATE
            .blockEntity("monitor_camaras", MonitorBlockEntity::new)
            .validBlocks(DefensaBlocks.MONITOR)
            .register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
