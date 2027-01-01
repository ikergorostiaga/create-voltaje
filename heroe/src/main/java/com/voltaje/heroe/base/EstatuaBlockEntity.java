package com.voltaje.heroe.base;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.traje.Modelo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** La estatua dorada que le ponen a un héroe local. Con clic derecho cambia de postura, y agachado, de traje. */
public class EstatuaBlockEntity extends SmartBlockEntity implements com.voltaje.generador.BloqueConBE.Usable {

    public static final int POSTURAS = 4;
    public int postura = 0;
    public Modelo modelo = Modelo.CLASICO;

    public EstatuaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    @Override
    public void usar(Player p, boolean agachado) {
        if (agachado)
            modelo = Modelo.TODOS[(modelo.ordinal() + 1) % Modelo.TODOS.length];
        else
            postura = (postura + 1) % POSTURAS;
        level.playSound(null, worldPosition, HeroeRegistro.SON_PIEZA.get(), SoundSource.BLOCKS, 0.6f, 0.8f);
        setChanged();
        sendData();
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1, 0, 1).expandTowards(0, 2, 0);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putInt("Postura", postura);
        t.putInt("Modelo", modelo.ordinal());
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        postura = Math.floorMod(t.getInt("Postura"), POSTURAS);
        modelo = Modelo.TODOS[t.contains("Modelo") ? Math.floorMod(t.getInt("Modelo"), Modelo.TODOS.length) : 1];
    }
}
