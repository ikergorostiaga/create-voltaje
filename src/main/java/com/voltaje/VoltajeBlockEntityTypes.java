package com.voltaje;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.dinamo.DinamoBlockEntity;

public class VoltajeBlockEntityTypes {

    public static final BlockEntityEntry<DinamoBlockEntity> DINAMO = Voltaje.REGISTRATE
            .blockEntity("dinamo", DinamoBlockEntity::new)
            .validBlocks(VoltajeBlocks.DINAMO)
            .register();

    public static void register() {
    }
}
