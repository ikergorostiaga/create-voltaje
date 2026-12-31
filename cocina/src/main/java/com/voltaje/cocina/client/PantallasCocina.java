package com.voltaje.cocina.client;

import com.voltaje.cocina.robot.ChefBlockEntity;
import com.voltaje.cocina.sala.CajaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Qué pantalla se abre con cada máquina. */
public final class PantallasCocina {

    private PantallasCocina() {
    }

    public static void abrir(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        BlockEntity b = mc.level == null ? null : mc.level.getBlockEntity(pos);
        if (b instanceof CajaBlockEntity)
            mc.setScreen(new CajaScreen(pos.immutable()));
        else if (b instanceof ChefBlockEntity)
            mc.setScreen(new ChefScreen(pos.immutable()));
    }

    public static void recetario() {
        Minecraft.getInstance().setScreen(new RecetarioScreen());
    }
}
