package com.voltaje.cocina.sala;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.cocina.robot.PaseBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** La pantalla de pedidos: enseña lo que está esperando la gente. La caja más cercana le da la señal y la luz. */
public class PantallaBlockEntity extends SmartBlockEntity {

    @Nullable
    private BlockPos caja;
    /** Para las escenas de ayuda, donde no hay clientes de verdad. */
    @Nullable
    public List<CajaBlockEntity.Pedido> demo;
    private int reloj = 0;

    public PantallaBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> b) {
    }

    @Nullable
    public CajaBlockEntity caja() {
        return caja != null && level != null && level.isLoaded(caja) && level.getBlockEntity(caja) instanceof CajaBlockEntity c ? c : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel l) || ++reloj % 40 != 1)
            return;
        CajaBlockEntity c = PaseBlockEntity.caja(l, worldPosition, 28);
        BlockPos n = c == null ? null : c.getBlockPos();
        if (!java.util.Objects.equals(n, caja)) {
            caja = n;
            setChanged();
            sendData();
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.write(tag, r, cliente);
        if (caja != null)
            tag.put("LaCaja", NbtUtils.writeBlockPos(caja));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.read(tag, r, cliente);
        caja = NbtUtils.readBlockPos(tag, "LaCaja").orElse(null);
    }
}
