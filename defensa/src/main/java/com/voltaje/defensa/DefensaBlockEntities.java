package com.voltaje.defensa;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.defensa.barrera.AlambradaBlockEntity;
import com.voltaje.defensa.barrera.MinaElectricaBlockEntity;
import com.voltaje.defensa.fabrica.FabricaBlockEntity;
import com.voltaje.defensa.mando.CentroMandoBlockEntity;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.radar.RadarBaseBlockEntity;
import com.voltaje.defensa.torreta.AmetralladoraBlockEntity;
import com.voltaje.defensa.torreta.AntiaereaBlockEntity;
import com.voltaje.defensa.torreta.CriogenicaBlockEntity;
import com.voltaje.defensa.torreta.LanzallamasBlockEntity;
import com.voltaje.defensa.torreta.MorteroBlockEntity;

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

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
