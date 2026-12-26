package com.voltaje.espacio;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.espacio.alien.CapulloBlockEntity;
import com.voltaje.espacio.bandera.BanderaBlockEntity;
import com.voltaje.espacio.carga.TorreCargaBlockEntity;
import com.voltaje.espacio.esclusa.CompuertaBlockEntity;
import com.voltaje.espacio.europa.GeiserBlockEntity;
import com.voltaje.espacio.europa.GeneradorHidrotermalBlockEntity;
import com.voltaje.espacio.gigante.PiezaBlockEntity;
import com.voltaje.espacio.gravedad.GeneradorGravedadBlockEntity;
import com.voltaje.espacio.helio.GeneradorHelioBlockEntity;
import com.voltaje.espacio.huerto.HuertoBlockEntity;
import com.voltaje.espacio.marte.TerraformadorBlockEntity;
import com.voltaje.espacio.portal.PortalEstelarBlockEntity;
import com.voltaje.espacio.oxigeno.GeneradorOxigenoBlockEntity;

public class EspacioBlockEntities {

    public static final BlockEntityEntry<GeneradorOxigenoBlockEntity> GENERADOR_OXIGENO = VoltajeEspacio.REGISTRATE
            .blockEntity("generador_oxigeno", GeneradorOxigenoBlockEntity::new)
            .validBlocks(EspacioBlocks.GENERADOR_OXIGENO)
            .renderer(() -> com.voltaje.espacio.client.OxigenoRenderer::new)
            .register();

    public static final BlockEntityEntry<GeneradorGravedadBlockEntity> GENERADOR_GRAVEDAD = VoltajeEspacio.REGISTRATE
            .blockEntity("generador_gravedad", GeneradorGravedadBlockEntity::new)
            .validBlocks(EspacioBlocks.GENERADOR_GRAVEDAD)
            .renderer(() -> com.voltaje.espacio.client.GravedadRenderer::new)
            .register();

    public static final BlockEntityEntry<GeneradorHelioBlockEntity> GENERADOR_HELIO = VoltajeEspacio.REGISTRATE
            .blockEntity("generador_helio", GeneradorHelioBlockEntity::new)
            .validBlocks(EspacioBlocks.GENERADOR_HELIO)
            .renderer(() -> com.voltaje.espacio.client.HelioRenderer::new)
            .register();

    public static final BlockEntityEntry<HuertoBlockEntity> HUERTO = VoltajeEspacio.REGISTRATE
            .blockEntity("huerto_espacial", HuertoBlockEntity::new)
            .validBlocks(EspacioBlocks.HUERTO)
            .renderer(() -> com.voltaje.espacio.client.HuertoRenderer::new)
            .register();

    public static final BlockEntityEntry<CompuertaBlockEntity> COMPUERTA = VoltajeEspacio.REGISTRATE
            .blockEntity("compuerta_esclusa", CompuertaBlockEntity::new)
            .validBlocks(EspacioBlocks.COMPUERTA)
            .renderer(() -> com.voltaje.espacio.client.EsclusaRenderer::new)
            .register();

    public static final BlockEntityEntry<TorreCargaBlockEntity> TORRE_CARGA = VoltajeEspacio.REGISTRATE
            .blockEntity("torre_carga", TorreCargaBlockEntity::new)
            .validBlocks(EspacioBlocks.TORRE_CARGA)
            .renderer(() -> com.voltaje.espacio.client.TorreCargaRenderer::new)
            .register();

    public static final BlockEntityEntry<BanderaBlockEntity> BANDERA = VoltajeEspacio.REGISTRATE
            .blockEntity("bandera", BanderaBlockEntity::new)
            .validBlocks(EspacioBlocks.BANDERA)
            .renderer(() -> com.voltaje.espacio.client.BanderaRenderer::new)
            .register();

    public static final BlockEntityEntry<CapulloBlockEntity> CAPULLO = VoltajeEspacio.REGISTRATE
            .blockEntity("capullo_real", CapulloBlockEntity::new)
            .validBlocks(EspacioBlocks.CAPULLO)
            .renderer(() -> com.voltaje.espacio.client.CapulloRenderer::new)
            .register();

    public static final BlockEntityEntry<GeneradorHidrotermalBlockEntity> GENERADOR_HIDROTERMAL = VoltajeEspacio.REGISTRATE
            .blockEntity("generador_hidrotermal", GeneradorHidrotermalBlockEntity::new)
            .validBlocks(EspacioBlocks.GENERADOR_HIDROTERMAL)
            .renderer(() -> com.voltaje.espacio.client.HidrotermalRenderer::new)
            .register();

    public static final BlockEntityEntry<GeiserBlockEntity> GEISER = VoltajeEspacio.REGISTRATE
            .blockEntity("geiser", GeiserBlockEntity::new)
            .validBlocks(EspacioBlocks.GEISER)
            .register();

    public static final BlockEntityEntry<PiezaBlockEntity> PIEZA = VoltajeEspacio.REGISTRATE
            .blockEntity("pieza_gigante", PiezaBlockEntity::new)
            .validBlocks(EspacioBlocks.PIEZA)
            .register();

    public static final BlockEntityEntry<TerraformadorBlockEntity> TERRAFORMADOR = VoltajeEspacio.REGISTRATE
            .blockEntity("terraformador", TerraformadorBlockEntity::new)
            .validBlocks(EspacioBlocks.TERRAFORMADOR)
            .renderer(() -> com.voltaje.espacio.client.TerraformadorRenderer::new)
            .register();

    public static final BlockEntityEntry<PortalEstelarBlockEntity> PORTAL = VoltajeEspacio.REGISTRATE
            .blockEntity("portal_estelar", PortalEstelarBlockEntity::new)
            .validBlocks(EspacioBlocks.PORTAL)
            .renderer(() -> com.voltaje.espacio.client.PortalRenderer::new)
            .register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
