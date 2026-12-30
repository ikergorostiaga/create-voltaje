package com.voltaje.jurasico;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.jurasico.laboratorio.IncubadoraBlockEntity;
import com.voltaje.jurasico.laboratorio.LimpiadoraBlockEntity;
import com.voltaje.jurasico.laboratorio.SecuenciadorBlockEntity;
import com.voltaje.jurasico.parque.ComederoBlockEntity;
import com.voltaje.jurasico.parque.PosteBlockEntity;
import com.voltaje.jurasico.parque.PuertaParqueBlockEntity;

public class JurasicoBlockEntities {

    public static final BlockEntityEntry<LimpiadoraBlockEntity> LIMPIADORA = VoltajeJurasico.REGISTRATE.blockEntity("limpiadora_fosiles", LimpiadoraBlockEntity::new)
            .validBlocks(JurasicoBlocks.LIMPIADORA).renderer(() -> com.voltaje.jurasico.client.LimpiadoraRenderer::new).register();
    public static final BlockEntityEntry<SecuenciadorBlockEntity> SECUENCIADOR = VoltajeJurasico.REGISTRATE.blockEntity("secuenciador_adn", SecuenciadorBlockEntity::new)
            .validBlocks(JurasicoBlocks.SECUENCIADOR).renderer(() -> com.voltaje.jurasico.client.SecuenciadorRenderer::new).register();
    public static final BlockEntityEntry<IncubadoraBlockEntity> INCUBADORA = VoltajeJurasico.REGISTRATE.blockEntity("incubadora_dinos", IncubadoraBlockEntity::new)
            .validBlocks(JurasicoBlocks.INCUBADORA).renderer(() -> com.voltaje.jurasico.client.IncubadoraRenderer::new).register();
    public static final BlockEntityEntry<PosteBlockEntity> POSTE = VoltajeJurasico.REGISTRATE.blockEntity("poste_contencion", PosteBlockEntity::new)
            .validBlocks(JurasicoBlocks.POSTE).register();
    public static final BlockEntityEntry<PuertaParqueBlockEntity> PUERTA = VoltajeJurasico.REGISTRATE.blockEntity("puerta_parque", PuertaParqueBlockEntity::new)
            .validBlocks(JurasicoBlocks.PUERTA).renderer(() -> com.voltaje.jurasico.client.PuertaRenderer::new).register();
    public static final BlockEntityEntry<ComederoBlockEntity> COMEDERO = VoltajeJurasico.REGISTRATE.blockEntity("comedero_dinos", ComederoBlockEntity::new)
            .validBlocks(JurasicoBlocks.COMEDERO).renderer(() -> com.voltaje.jurasico.client.ComederoRenderer::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
