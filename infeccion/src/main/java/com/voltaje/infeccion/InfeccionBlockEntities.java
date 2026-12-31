package com.voltaje.infeccion;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.infeccion.cura.ArcoBlockEntity;
import com.voltaje.infeccion.cura.BiorreactorBlockEntity;
import com.voltaje.infeccion.cura.CentrifugadoraBlockEntity;
import com.voltaje.infeccion.cura.DifusorBlockEntity;
import com.voltaje.infeccion.cura.MicroscopioBlockEntity;
import com.voltaje.infeccion.foco.CorazonBlockEntity;
import com.voltaje.infeccion.foco.TentaculoBlockEntity;

public class InfeccionBlockEntities {

    public static final BlockEntityEntry<CorazonBlockEntity> CORAZON = VoltajeInfeccion.REGISTRATE.blockEntity("corazon_mutante", CorazonBlockEntity::new)
            .validBlocks(InfeccionBlocks.CORAZON).renderer(() -> com.voltaje.infeccion.client.CorazonRenderer::new).register();
    public static final BlockEntityEntry<TentaculoBlockEntity> TENTACULO = VoltajeInfeccion.REGISTRATE.<TentaculoBlockEntity>blockEntity("tentaculo", TentaculoBlockEntity::new)
            .validBlocks(InfeccionBlocks.TENTACULO).renderer(() -> com.voltaje.infeccion.client.TentaculoRenderer::new).register();
    public static final BlockEntityEntry<MicroscopioBlockEntity> MICROSCOPIO = VoltajeInfeccion.REGISTRATE.blockEntity("microscopio", MicroscopioBlockEntity::new)
            .validBlocks(InfeccionBlocks.MICROSCOPIO).renderer(() -> com.voltaje.infeccion.client.MicroscopioRenderer::new).register();
    public static final BlockEntityEntry<CentrifugadoraBlockEntity> CENTRIFUGADORA = VoltajeInfeccion.REGISTRATE.blockEntity("centrifugadora", CentrifugadoraBlockEntity::new)
            .validBlocks(InfeccionBlocks.CENTRIFUGADORA).renderer(() -> com.voltaje.infeccion.client.CentrifugadoraRenderer::new).register();
    public static final BlockEntityEntry<BiorreactorBlockEntity> BIORREACTOR = VoltajeInfeccion.REGISTRATE.blockEntity("biorreactor", BiorreactorBlockEntity::new)
            .validBlocks(InfeccionBlocks.BIORREACTOR).renderer(() -> com.voltaje.infeccion.client.BiorreactorRenderer::new).register();
    public static final BlockEntityEntry<DifusorBlockEntity> DIFUSOR = VoltajeInfeccion.REGISTRATE.blockEntity("difusor_cura", DifusorBlockEntity::new)
            .validBlocks(InfeccionBlocks.DIFUSOR).renderer(() -> com.voltaje.infeccion.client.DifusorRenderer::new).register();
    public static final BlockEntityEntry<ArcoBlockEntity> ARCO = VoltajeInfeccion.REGISTRATE.blockEntity("arco_descontaminacion", ArcoBlockEntity::new)
            .validBlocks(InfeccionBlocks.ARCO).renderer(() -> com.voltaje.infeccion.client.ArcoRenderer::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
