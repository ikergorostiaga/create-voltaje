package com.voltaje.planeta;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.planeta.estacion.EstacionBlockEntity;
import com.voltaje.planeta.estacion.GeneradorDesastresBlockEntity;
import com.voltaje.planeta.estacion.SismografoBlockEntity;
import com.voltaje.planeta.refugio.EstabilizadorBlockEntity;

public class PlanetaBlockEntities {

    public static final BlockEntityEntry<EstacionBlockEntity> ESTACION = VoltajePlaneta.REGISTRATE.blockEntity("estacion_alertas", EstacionBlockEntity::new)
            .validBlocks(PlanetaBlocks.ESTACION).renderer(() -> com.voltaje.planeta.client.EstacionRenderer::new).register();
    public static final BlockEntityEntry<SismografoBlockEntity> SISMOGRAFO = VoltajePlaneta.REGISTRATE.blockEntity("sismografo", SismografoBlockEntity::new)
            .validBlocks(PlanetaBlocks.SISMOGRAFO).renderer(() -> com.voltaje.planeta.client.SismografoRenderer::new).register();
    public static final BlockEntityEntry<EstabilizadorBlockEntity> ESTABILIZADOR = VoltajePlaneta.REGISTRATE.blockEntity("estabilizador", EstabilizadorBlockEntity::new)
            .validBlocks(PlanetaBlocks.ESTABILIZADOR).renderer(() -> com.voltaje.planeta.client.EstabilizadorRenderer::new).register();
    public static final BlockEntityEntry<GeneradorDesastresBlockEntity> GENERADOR = VoltajePlaneta.REGISTRATE.blockEntity("generador_desastres", GeneradorDesastresBlockEntity::new)
            .validBlocks(PlanetaBlocks.GENERADOR).renderer(() -> com.voltaje.planeta.client.GeneradorRenderer::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
