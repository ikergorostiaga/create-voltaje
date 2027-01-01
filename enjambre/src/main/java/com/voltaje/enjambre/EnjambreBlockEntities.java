package com.voltaje.enjambre;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.enjambre.llegada.CapsulaBlockEntity;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Los bloques con memoria de Enjambre, quién los dibuja y por dónde les entra la energía. */
public class EnjambreBlockEntities {

    public static final BlockEntityEntry<CapsulaBlockEntity> CAPSULA = VoltajeEnjambre.REGISTRATE.<CapsulaBlockEntity>blockEntity("capsula_estrellada", CapsulaBlockEntity::new).validBlocks(EnjambreBlocks.CAPSULA)
            .renderer(() -> com.voltaje.enjambre.client.CapsulaRenderer::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }

    static void capacidades(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CAPSULA.get(), (be, cara) -> be.getEnergyStorage());
    }
}
