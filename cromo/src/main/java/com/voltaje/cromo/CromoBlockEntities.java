package com.voltaje.cromo;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.cromo.sillon.SillonBlockEntity;

public class CromoBlockEntities {

    public static final BlockEntityEntry<SillonBlockEntity> SILLON = VoltajeCromo.REGISTRATE
            .blockEntity("sillon_operaciones", SillonBlockEntity::new)
            .validBlocks(CromoBlocks.SILLON)
            .renderer(() -> com.voltaje.cromo.client.SillonRenderer::new)
            .register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
