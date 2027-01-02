package com.voltaje.enjambre.base;

import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Un edificio en la mano: solo se deja plantar sobre el manto de un nido. */
public class EdificioItem extends BlockItem {

    public EdificioItem(Block b, Properties p) {
        super(b, p);
    }

    public Edificio que() {
        return ((EdificioBlock<?>) getBlock()).que();
    }

    /** ¿Hay manto ahí, o justo al lado, y sitio libre para que crezca? */
    public static boolean vale(Level l, BlockPos q) {
        if (!Colonia.manto(l, q))
            return false;
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-1, 1, -1), q.offset(1, 2, 1)))
            if (!l.getBlockState(x).getCollisionShape(l, x).isEmpty())
                return false;
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-2, -1, -2), q.offset(2, 1, 2)))
            if (l.getBlockState(x).getBlock() instanceof EdificioBlock<?> || l.getBlockState(x).getBlock() instanceof com.voltaje.enjambre.nido.NidoBlock)
                return false;
        return true;
    }

    @Override
    protected boolean canPlace(BlockPlaceContext c, BlockState st) {
        boolean si = vale(c.getLevel(), c.getClickedPos());
        if (!si && c.getLevel() instanceof ServerLevel && c.getPlayer() != null)
            Cuerpo.decir(c.getPlayer(), Colonia.manto(c.getLevel(), c.getClickedPos()) ? "Aquí no cabe. Necesita sitio libre alrededor" : "Solo crece sobre el manto del nido");
        return si && super.canPlace(c, st);
    }
}
