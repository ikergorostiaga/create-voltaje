package com.voltaje.proyector;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class ProyectorBlockEntity extends SmartBlockEntity {

    private int plano = 0;
    private boolean encendido = true;

    public ProyectorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public Planos.Plano plano() {
        List<Planos.Plano> t = Planos.todos();
        return t.get(Math.floorMod(plano, t.size()));
    }

    public boolean encendido() {
        return encendido;
    }

    public void usar(Player player, boolean agachado) {
        if (agachado)
            encendido = !encendido;
        else {
            plano = Math.floorMod(plano + 1, Planos.todos().size());
            encendido = true;
        }
        level.playSound(null, worldPosition, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.BLOCKS, 0.4f, encendido ? 1.4f : 0.8f);
        player.displayClientMessage(Component.literal(encendido ? "Plano: " + plano().nombre() : "Proyector apagado"), true);
        setChanged();
        sendData();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Plano", plano);
        tag.putBoolean("Apagado", !encendido);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        plano = tag.getInt("Plano");
        encendido = !tag.getBoolean("Apagado");
    }
}
