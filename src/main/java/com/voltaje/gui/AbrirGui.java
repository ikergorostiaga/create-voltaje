package com.voltaje.gui;

import com.simibubi.create.AllItems;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

public class AbrirGui {

    /** Abre la pantalla de una máquina (solo en el servidor; el juego la manda al jugador). */
    public static void abrir(Player player, BlockEntity be, TipoGui tipo) {
        if (player instanceof ServerPlayer sp && be != null)
            sp.openMenu(new SimpleMenuProvider((id, inv, p) -> new VoltajeMenu(tipo, id, inv, be),
                            Component.translatable(be.getBlockState().getBlock().getDescriptionId())),
                    buf -> buf.writeBlockPos(be.getBlockPos()));
    }

    /** La llave inglesa de Create no abre la pantalla: gira el bloque. */
    public static boolean esLlave(ItemStack stack) {
        return AllItems.WRENCH.isIn(stack);
    }
}
