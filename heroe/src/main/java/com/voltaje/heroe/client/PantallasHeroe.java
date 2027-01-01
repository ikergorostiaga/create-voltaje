package com.voltaje.heroe.client;

import com.voltaje.heroe.base.PlataformaBlockEntity;
import com.voltaje.heroe.villano.CentralBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Qué pantalla se abre con cada máquina. */
public final class PantallasHeroe {

    private PantallasHeroe() {
    }

    public static void abrir(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        BlockEntity b = mc.level == null ? null : mc.level.getBlockEntity(pos);
        if (b instanceof PlataformaBlockEntity)
            mc.setScreen(new PlataformaScreen(pos.immutable()));
        else if (b instanceof CentralBlockEntity)
            mc.setScreen(new CentralScreen(pos.immutable()));
    }
}
