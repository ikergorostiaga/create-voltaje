package com.voltaje.cromo;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.cromo.sillon.SillonBlockEntity;

public class CromoBlockEntities {

    public static final BlockEntityEntry<SillonBlockEntity> SILLON = VoltajeCromo.REGISTRATE
            .blockEntity("sillon_operaciones", SillonBlockEntity::new)
            .validBlocks(CromoBlocks.SILLON)
            .renderer(() -> com.voltaje.cromo.client.SillonRenderer::new)
            .register();

    public static final BlockEntityEntry<com.voltaje.cromo.ciber.SillonRedBlockEntity> SILLON_RED = VoltajeCromo.REGISTRATE
            .blockEntity("sillon_inmersion", com.voltaje.cromo.ciber.SillonRedBlockEntity::new)
            .validBlocks(com.voltaje.cromo.ciber.CiberBlocks.SILLON)
            .renderer(() -> com.voltaje.cromo.client.ciber.SillonRedRenderer::new)
            .register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
