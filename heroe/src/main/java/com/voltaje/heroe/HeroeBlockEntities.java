package com.voltaje.heroe;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.heroe.base.EstatuaBlockEntity;
import com.voltaje.heroe.base.PlataformaBlockEntity;
import com.voltaje.heroe.base.VitrinaBlockEntity;
import com.voltaje.heroe.villano.CentralBlockEntity;

/** Los bloques con memoria de Héroe, y quién los dibuja. */
public class HeroeBlockEntities {

    public static final BlockEntityEntry<PlataformaBlockEntity> PLATAFORMA = VoltajeHeroe.REGISTRATE.<PlataformaBlockEntity>blockEntity("plataforma_montaje", PlataformaBlockEntity::new)
            .validBlocks(HeroeBlocks.PLATAFORMA).renderer(() -> com.voltaje.heroe.client.PlataformaRenderer::new).register();
    public static final BlockEntityEntry<VitrinaBlockEntity> VITRINA = VoltajeHeroe.REGISTRATE.<VitrinaBlockEntity>blockEntity("vitrina_traje", VitrinaBlockEntity::new)
            .validBlocks(HeroeBlocks.VITRINA).renderer(() -> com.voltaje.heroe.client.VitrinaRenderer::new).register();
    public static final BlockEntityEntry<CentralBlockEntity> CENTRAL = VoltajeHeroe.REGISTRATE.<CentralBlockEntity>blockEntity("central_emergencias", CentralBlockEntity::new)
            .validBlocks(HeroeBlocks.CENTRAL).renderer(() -> com.voltaje.heroe.client.CentralRenderer::new).register();
    public static final BlockEntityEntry<EstatuaBlockEntity> ESTATUA = VoltajeHeroe.REGISTRATE.<EstatuaBlockEntity>blockEntity("estatua_heroe", EstatuaBlockEntity::new)
            .validBlocks(HeroeBlocks.ESTATUA).renderer(() -> com.voltaje.heroe.client.EstatuaRenderer::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
