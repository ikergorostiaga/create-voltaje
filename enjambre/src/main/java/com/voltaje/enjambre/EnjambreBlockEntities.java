package com.voltaje.enjambre;

import com.voltaje.enjambre.base.PuertaBlockEntity;
import com.voltaje.enjambre.base.EscupidorBlockEntity;
import com.voltaje.enjambre.base.TentaculoBlockEntity;
import com.voltaje.enjambre.base.HormigueroBlockEntity;
import com.voltaje.enjambre.base.EstomagoBlockEntity;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.enjambre.base.ExtractorBlockEntity;
import com.voltaje.enjambre.base.FabricaBlockEntity;
import com.voltaje.enjambre.base.ManantialBlockEntity;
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
    public static final BlockEntityEntry<com.voltaje.enjambre.colmena.BroteBlockEntity> BROTE = VoltajeEnjambre.REGISTRATE.<com.voltaje.enjambre.colmena.BroteBlockEntity>blockEntity("brote_rival", com.voltaje.enjambre.colmena.BroteBlockEntity::new).validBlocks(EnjambreBlocks.BROTE).renderer(() -> com.voltaje.enjambre.client.BroteRenderer::new).register();
    public static final BlockEntityEntry<ExtractorBlockEntity> EXTRACTOR = VoltajeEnjambre.REGISTRATE.<ExtractorBlockEntity>blockEntity("extractor", ExtractorBlockEntity::new).validBlocks(EnjambreBlocks.EXTRACTOR)
            .renderer(() -> com.voltaje.enjambre.client.EdificioRenderer::new).register();
    public static final BlockEntityEntry<ManantialBlockEntity> MANANTIAL = VoltajeEnjambre.REGISTRATE.<ManantialBlockEntity>blockEntity("manantial", ManantialBlockEntity::new).validBlocks(EnjambreBlocks.MANANTIAL)
            .renderer(() -> com.voltaje.enjambre.client.EdificioRenderer::new).register();
    public static final BlockEntityEntry<FabricaBlockEntity> FABRICA = VoltajeEnjambre.REGISTRATE.<FabricaBlockEntity>blockEntity("fabrica", FabricaBlockEntity::new).validBlocks(EnjambreBlocks.FABRICA)
            .renderer(() -> com.voltaje.enjambre.client.EdificioRenderer::new).register();
    public static final BlockEntityEntry<EstomagoBlockEntity> ESTOMAGO = VoltajeEnjambre.REGISTRATE.<EstomagoBlockEntity>blockEntity("estomago", EstomagoBlockEntity::new).validBlocks(EnjambreBlocks.ESTOMAGO)
            .renderer(() -> com.voltaje.enjambre.client.EdificioRenderer::new).register();
    public static final BlockEntityEntry<com.voltaje.enjambre.base.TronoBlockEntity> TRONO = VoltajeEnjambre.REGISTRATE.<com.voltaje.enjambre.base.TronoBlockEntity>blockEntity("trono", com.voltaje.enjambre.base.TronoBlockEntity::new).validBlocks(EnjambreBlocks.TRONO)
            .renderer(() -> com.voltaje.enjambre.client.EdificioRenderer::new).register();
    public static final BlockEntityEntry<HormigueroBlockEntity> HORMIGUERO = VoltajeEnjambre.REGISTRATE.<HormigueroBlockEntity>blockEntity("hormiguero", HormigueroBlockEntity::new).validBlocks(EnjambreBlocks.HORMIGUERO)
            .renderer(() -> com.voltaje.enjambre.client.EdificioRenderer::new).register();
    public static final BlockEntityEntry<TentaculoBlockEntity> TENTACULO = VoltajeEnjambre.REGISTRATE.<TentaculoBlockEntity>blockEntity("tentaculo", TentaculoBlockEntity::new).validBlocks(EnjambreBlocks.TENTACULO)
            .renderer(() -> com.voltaje.enjambre.client.EdificioRenderer::new).register();
    public static final BlockEntityEntry<EscupidorBlockEntity> ESCUPIDOR = VoltajeEnjambre.REGISTRATE.<EscupidorBlockEntity>blockEntity("escupidor", EscupidorBlockEntity::new).validBlocks(EnjambreBlocks.ESCUPIDOR)
            .renderer(() -> com.voltaje.enjambre.client.EdificioRenderer::new).register();
    public static final BlockEntityEntry<PuertaBlockEntity> PUERTA = VoltajeEnjambre.REGISTRATE.<PuertaBlockEntity>blockEntity("puerta_viva", PuertaBlockEntity::new).validBlocks(EnjambreBlocks.PUERTA)
            .renderer(() -> com.voltaje.enjambre.client.PuertaRenderer::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }

    static void capacidades(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CAPSULA.get(), (be, cara) -> be.getEnergyStorage());
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, NIDO.get(), (be, cara) -> be.getEnergyStorage());
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NIDO.get(), (be, cara) -> be.tubos);
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ESTOMAGO.get(), (be, cara) -> be.entra);
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MANANTIAL.get(), (be, cara) -> be.tubos);
    }
}
