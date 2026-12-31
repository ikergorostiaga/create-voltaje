package com.voltaje.cocina.sala;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.carta.PlatoItem;
import com.voltaje.cocina.fogon.Manos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Lo que hay encima de una mesa: un plato por cada lado (lleno mientras comen, y vacío hasta que alguien lo recoge) y su número. */
public class MesaBlockEntity extends SmartBlockEntity {

    /** Por el lado de la silla: sur, oeste, norte y este, como los cuenta el juego. */
    public final ItemStack[] platos = { ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY };
    /** El número que le ha puesto la caja (0 es que no es de ningún restaurante). */
    public int numero = 0;

    public MesaBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> b) {
    }

    public void poner(int lado, ItemStack s) {
        platos[lado] = s;
        setChanged();
        sendData();
    }

    public void numerar(int n) {
        if (numero == n)
            return;
        numero = n;
        setChanged();
        sendData();
    }

    public boolean libre(int lado) {
        return platos[lado].isEmpty();
    }

    /** Cuántos platos vacíos hay para recoger. */
    public int sucios() {
        int n = 0;
        for (ItemStack s : platos)
            if (s.is(CocinaItems.PLATO.get()))
                n++;
        return n;
    }

    public int limpiar() {
        int n = sucios();
        for (int i = 0; i < 4; i++)
            if (platos[i].is(CocinaItems.PLATO.get()))
                platos[i] = ItemStack.EMPTY;
        if (n > 0) {
            level.playSound(null, worldPosition, CocinaRegistro.SON_PLATO.get(), SoundSource.BLOCKS, 0.7f, 1.3f);
            setChanged();
            sendData();
        }
        return n;
    }

    void recoger(Player p) {
        Manos.dar(p, new ItemStack(CocinaItems.PLATO.get(), limpiar()));
    }

    /** Alguien trae un plato: se lo queda quien lo haya pedido en esta mesa. */
    void servir(Player p, ItemStack mano) {
        for (ClienteEntity c : level.getEntitiesOfClass(ClienteEntity.class, new AABB(worldPosition).inflate(2), c -> worldPosition.equals(c.mesa())))
            if (c.quiere(mano)) {
                c.servir(Manos.uno(p, mano), p);
                return;
            }
        Manos.di(p, "Aquí nadie ha pedido " + ((PlatoItem) mano.getItem()).plato.nombre.toLowerCase(java.util.Locale.ROOT), ChatFormatting.YELLOW);
    }

    /** Por qué lado de la mesa está esa silla. */
    public static int lado(BlockPos mesa, BlockPos silla) {
        return Direction.getNearest(silla.getX() - mesa.getX(), 0, silla.getZ() - mesa.getZ()).get2DDataValue();
    }

    void soltar() {
        int n = 0;
        for (ItemStack s : platos)
            if (!s.isEmpty())
                n++;
        if (n > 0)
            Block.popResource(level, worldPosition, new ItemStack(CocinaItems.PLATO.get(), n));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.write(tag, r, cliente);
        tag.putInt("Numero", numero);
        for (int i = 0; i < 4; i++)
            tag.put("Plato" + i, platos[i].saveOptional(r));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.read(tag, r, cliente);
        numero = tag.getInt("Numero");
        for (int i = 0; i < 4; i++)
            platos[i] = ItemStack.parseOptional(r, tag.getCompound("Plato" + i));
    }
}
