package com.voltaje.feria.puesto;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.feria.FeriaBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** La punta de un poste de luces: busca otros postes cerca y les echa una guirnalda de bombillas. */
public class PosteBlockEntity extends BlockEntity {

    public static final int LEJOS = 14, MAXIMO = 3;
    /** Las bombillas: de todos los colores (0), o de uno solo (el tinte más 1). */
    public int color = 0;
    /** Los postes a los que da la guirnalda: solo la dibuja uno de los dos. */
    public List<BlockPos> hasta = List.of();
    private int reloj = 0;

    public PosteBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s);
    }

    /** Lo que gira el tinte al darle clic. */
    public void pintar(int c) {
        color = c;
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    private static boolean punta(Level l, BlockPos p) {
        return l.getBlockState(p).is(FeriaBlocks.POSTE.get()) && l.getBlockState(p).getValue(PosteBlock.PUNTA);
    }

    public static void tick(Level l, BlockPos p, BlockState st, PosteBlockEntity be) {
        if (!l.isClientSide || be.reloj-- > 0)
            return;
        be.reloj = 30 + l.random.nextInt(20);
        if (!st.getValue(PosteBlock.PUNTA)) {
            be.hasta = List.of();
            return;
        }
        List<BlockPos> hay = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-LEJOS, -4, -LEJOS), p.offset(LEJOS, 4, LEJOS)))
            if (!q.equals(p) && l.isLoaded(q) && punta(l, q) && q.distSqr(p) <= LEJOS * LEJOS)
                hay.add(q.immutable());
        hay.sort(java.util.Comparator.comparingDouble(q -> q.distSqr(p)));
        List<BlockPos> r = new ArrayList<>();
        for (int i = 0; i < Math.min(MAXIMO, hay.size()); i++)
            // la dibuja el de coordenadas más pequeñas, si el otro también lo tiene entre los suyos se quedaría repetida
            if (p.compareTo(hay.get(i)) < 0 || !entreLosSuyos(l, hay.get(i), p))
                r.add(hay.get(i));
        be.hasta = r;
    }

    private static boolean entreLosSuyos(Level l, BlockPos otro, BlockPos yo) {
        int mejores = 0;
        double d = otro.distSqr(yo);
        for (BlockPos q : BlockPos.betweenClosed(otro.offset(-LEJOS, -4, -LEJOS), otro.offset(LEJOS, 4, LEJOS)))
            if (!q.equals(otro) && !q.equals(yo) && l.isLoaded(q) && q.distSqr(otro) < d && punta(l, q))
                mejores++;
        return mejores < MAXIMO;
    }

    @Override
    protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.saveAdditional(t, r);
        t.putInt("Color", color);
    }

    @Override
    protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.loadAdditional(t, r);
        color = t.getInt("Color");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider r) {
        return saveWithoutMetadata(r);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
