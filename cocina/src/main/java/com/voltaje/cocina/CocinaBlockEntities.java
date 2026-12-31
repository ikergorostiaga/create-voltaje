package com.voltaje.cocina;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.voltaje.cocina.fogon.EncimeraBlockEntity;
import com.voltaje.cocina.fogon.FuegoBlockEntity;
import com.voltaje.cocina.robot.ChefBlockEntity;
import com.voltaje.cocina.robot.PaseBlockEntity;
import com.voltaje.cocina.sala.CajaBlockEntity;
import com.voltaje.cocina.sala.MesaBlockEntity;
import com.voltaje.cocina.sala.PantallaBlockEntity;

/** Los bloques con memoria de Cocina, y quién los dibuja. */
public class CocinaBlockEntities {

    public static final BlockEntityEntry<EncimeraBlockEntity> ENCIMERA = VoltajeCocina.REGISTRATE.<EncimeraBlockEntity>blockEntity("encimera", EncimeraBlockEntity::new)
            .validBlocks(CocinaBlocks.ENCIMERA).renderer(() -> com.voltaje.cocina.client.EncimeraRenderer::new).register();
    public static final BlockEntityEntry<FuegoBlockEntity> FUEGO = VoltajeCocina.REGISTRATE.<FuegoBlockEntity>blockEntity("fuego", FuegoBlockEntity::new)
            .validBlocks(CocinaBlocks.COCINA, CocinaBlocks.FREIDORA, CocinaBlocks.HORNO).renderer(() -> com.voltaje.cocina.client.FuegoRenderer::new).register();
    public static final BlockEntityEntry<PaseBlockEntity> PASE = VoltajeCocina.REGISTRATE.<PaseBlockEntity>blockEntity("pase", PaseBlockEntity::new)
            .validBlocks(CocinaBlocks.PASE).renderer(() -> com.voltaje.cocina.client.PaseRenderer::new).register();
    public static final BlockEntityEntry<ChefBlockEntity> CHEF = VoltajeCocina.REGISTRATE.<ChefBlockEntity>blockEntity("robot_cocinero", ChefBlockEntity::new)
            .validBlocks(CocinaBlocks.CHEF).renderer(() -> com.voltaje.cocina.client.ChefRenderer::new).register();
    public static final BlockEntityEntry<CajaBlockEntity> CAJA = VoltajeCocina.REGISTRATE.<CajaBlockEntity>blockEntity("caja_registradora", CajaBlockEntity::new)
            .validBlocks(CocinaBlocks.CAJA).renderer(() -> com.voltaje.cocina.client.CajaRenderer::new).register();
    public static final BlockEntityEntry<PantallaBlockEntity> PANTALLA = VoltajeCocina.REGISTRATE.<PantallaBlockEntity>blockEntity("pantalla_pedidos", PantallaBlockEntity::new)
            .validBlocks(CocinaBlocks.PANTALLA).renderer(() -> com.voltaje.cocina.client.PantallaRenderer::new).register();
    public static final BlockEntityEntry<MesaBlockEntity> MESA = VoltajeCocina.REGISTRATE.<MesaBlockEntity>blockEntity("mesa", MesaBlockEntity::new)
            .validBlocks(CocinaBlocks.MESA).renderer(() -> com.voltaje.cocina.client.MesaRenderer::new).register();

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
