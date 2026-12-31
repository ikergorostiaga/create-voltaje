package com.voltaje.feria;

import com.voltaje.feria.carrera.MetaBlockEntity;
import com.voltaje.feria.carrera.TallerBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.feria.choque.ChoqueBlockEntity;
import com.voltaje.feria.gente.TaquillaBlockEntity;
import com.voltaje.feria.montana.EstacionBlockEntity;
import com.voltaje.feria.noria.NoriaBlockEntity;
import com.voltaje.feria.puesto.AlgodonBlockEntity;
import com.voltaje.feria.puesto.MartilloBlockEntity;
import com.voltaje.feria.puesto.PosteBlockEntity;

/** Los bloques con memoria de Feria, y quién los dibuja. */
public class FeriaBlockEntities {

    public static final BlockEntityEntry<EstacionBlockEntity> ESTACION = VoltajeFeria.REGISTRATE.blockEntity("estacion_montana", EstacionBlockEntity::new)
            .validBlocks(FeriaBlocks.ESTACION).renderer(() -> com.voltaje.feria.client.EstacionRenderer::new).register();
    public static final BlockEntityEntry<NoriaBlockEntity> NORIA = VoltajeFeria.REGISTRATE.blockEntity("noria", NoriaBlockEntity::new)
            .validBlocks(FeriaBlocks.NORIA).renderer(() -> com.voltaje.feria.client.NoriaRenderer::new).register();
    public static final BlockEntityEntry<ChoqueBlockEntity> CHOQUE = VoltajeFeria.REGISTRATE.blockEntity("cabina_choque", ChoqueBlockEntity::new)
            .validBlocks(FeriaBlocks.CHOQUE).renderer(() -> com.voltaje.feria.client.ChoqueRenderer::new).register();
    public static final BlockEntityEntry<TaquillaBlockEntity> TAQUILLA = VoltajeFeria.REGISTRATE.blockEntity("taquilla", TaquillaBlockEntity::new)
            .validBlocks(FeriaBlocks.TAQUILLA).renderer(() -> com.voltaje.feria.client.TaquillaRenderer::new).register();
    public static final BlockEntityEntry<AlgodonBlockEntity> ALGODON = VoltajeFeria.REGISTRATE.blockEntity("puesto_algodon", AlgodonBlockEntity::new)
            .validBlocks(FeriaBlocks.ALGODON).renderer(() -> com.voltaje.feria.client.AlgodonRenderer::new).register();
    public static final BlockEntityEntry<MartilloBlockEntity> MARTILLO = VoltajeFeria.REGISTRATE.blockEntity("martillo_feria", MartilloBlockEntity::new)
            .validBlocks(FeriaBlocks.MARTILLO).renderer(() -> com.voltaje.feria.client.MartilloRenderer::new).register();
    public static final BlockEntityEntry<PosteBlockEntity> POSTE = VoltajeFeria.REGISTRATE.<PosteBlockEntity>blockEntity("poste_luces", PosteBlockEntity::new)
            .validBlocks(FeriaBlocks.POSTE).renderer(() -> com.voltaje.feria.client.PosteRenderer::new).register();

    public static final BlockEntityEntry<MetaBlockEntity> META = VoltajeFeria.REGISTRATE.blockEntity("torre_meta", MetaBlockEntity::new)
            .validBlocks(FeriaBlocks.META).renderer(() -> com.voltaje.feria.client.MetaRenderer::new).register();
    public static final BlockEntityEntry<TallerBlockEntity> TALLER = VoltajeFeria.REGISTRATE.blockEntity("taller_carreras", TallerBlockEntity::new)
            .validBlocks(FeriaBlocks.TALLER).renderer(() -> com.voltaje.feria.client.TallerRenderer::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
