package com.voltaje.feria.client;

import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.carrera.MetaBlockEntity;
import com.voltaje.feria.carrera.TallerBlockEntity;
import com.voltaje.feria.montana.EstacionBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Qué pantalla se abre con cada máquina. */
public final class PantallasFeria {

    private PantallasFeria() {
    }

    public static void abrir(BlockPos pos) {
        Minecraft mc = Minecraft.getInstance();
        BlockEntity b = mc.level == null ? null : mc.level.getBlockEntity(pos);
        if (b instanceof EstacionBlockEntity)
            ConstructorScreen.abrir(pos.immutable());
        else if (b instanceof MetaBlockEntity)
            mc.setScreen(new MetaScreen(pos.immutable()));
        else if (b instanceof TallerBlockEntity)
            mc.setScreen(new TallerScreen(pos.immutable()));
        else if (b instanceof AparatoBlockEntity a)
            mc.setScreen(new AparatoScreen(pos.immutable(), a.nombre()));
    }
}
