package com.voltaje.enjambre;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.enjambre.colmena.CorazonBlockEntity;
import com.voltaje.enjambre.llegada.CapsulaBlockEntity;
import com.voltaje.enjambre.nido.NidoBlockEntity;

import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** Los bloques con memoria de Enjambre, quién los dibuja y por dónde les entra la energía. */
public class EnjambreBlockEntities {

    public static final BlockEntityEntry<CapsulaBlockEntity> CAPSULA = VoltajeEnjambre.REGISTRATE.<CapsulaBlockEntity>blockEntity("capsula_estrellada", CapsulaBlockEntity::new).validBlocks(EnjambreBlocks.CAPSULA)
            .renderer(() -> com.voltaje.enjambre.client.CapsulaRenderer::new).register();

    public static final BlockEntityEntry<NidoBlockEntity> NIDO = VoltajeEnjambre.REGISTRATE.<NidoBlockEntity>blockEntity("nido", NidoBlockEntity::new).validBlocks(EnjambreBlocks.NIDO).renderer(() -> com.voltaje.enjambre.client.NidoRenderer::new).register();
    public static final BlockEntityEntry<CorazonBlockEntity> CORAZON = VoltajeEnjambre.REGISTRATE.<CorazonBlockEntity>blockEntity("corazon_colmena", CorazonBlockEntity::new).validBlocks(EnjambreBlocks.CORAZON).renderer(() -> com.voltaje.enjambre.client.CorazonRenderer::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }

    static void capacidades(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CAPSULA.get(), (be, cara) -> be.getEnergyStorage());
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, NIDO.get(), (be, cara) -> be.getEnergyStorage());
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NIDO.get(), (be, cara) -> be.tubos);
    }
}
