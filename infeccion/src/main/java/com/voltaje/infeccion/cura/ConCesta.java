package com.voltaje.infeccion.cura;

import com.voltaje.infeccion.AparatoBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Una máquina con cosas dentro: se meten con clic derecho, con los botones de su pantalla o con tubos. */
public abstract class ConCesta extends AparatoBlockEntity {

    /** Los botones de meter y sacar que tienen todas. */
    public static final int METER = 100, SACAR = 101, SACAR_TODO = 102;

    public final Cesta cesta;
    private final int salidas;

    protected ConCesta(BlockEntityType<?> t, BlockPos p, BlockState st, int capacidad, int entra, int huecos, int salidas, int tope) {
        super(t, p, st, capacidad, entra);
        this.salidas = salidas;
        cesta = new Cesta(huecos, salidas, tope, this::vale, () -> {
            setChanged();
            if (level != null && !level.isClientSide)
                sendData();
        });
    }

    protected abstract boolean vale(int hueco, ItemStack s);

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == METER)
            cesta.cargar(p);
        else if (campo == SACAR)
            cesta.sacar(p, cesta.getSlots() - salidas, cesta.getSlots());
        else if (campo == SACAR_TODO)
            cesta.sacar(p, 0, cesta.getSlots());
    }

    /** Si la rompen, suelta lo que tenía. */
    @Override
    public void destroy() {
        super.destroy();
        for (int i = 0; i < cesta.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), cesta.getStackInSlot(i));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.write(t, r, red);
        t.put("Cesta", cesta.serializeNBT(r));
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean red) {
        super.read(t, r, red);
        if (t.contains("Cesta")) {
            CompoundTag c = t.getCompound("Cesta");
            c.putInt("Size", cesta.getSlots());
            cesta.deserializeNBT(r, c);
        }
    }
}
