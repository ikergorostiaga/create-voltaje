package com.voltaje.seguridad;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** La mitad de abajo de la puerta con código guarda el dueño y el código. */
public class PuertaCodigoBlockEntity extends SmartBlockEntity implements ConCodigo, IHaveGoggleInformation {

    private final Datos datos = new Datos();

    public PuertaCodigoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public Datos datos() {
        return datos;
    }

    @Override
    public BlockPos posicion() {
        return worldPosition;
    }

    @Override
    public void cambiado() {
        setChanged();
        sendData();
    }

    /** El dueño la abre o la cierra; con el código se abre un momento y se cierra sola. */
    @Override
    public void abrirPara(ServerPlayer player) {
        if (level == null || !(getBlockState().getBlock() instanceof PuertaCodigoBlock puerta))
            return;
        BlockState st = getBlockState();
        boolean dueno = datos.esDueno(player);
        boolean abrir = !dueno || !st.getValue(PuertaCodigoBlock.OPEN);
        puerta.setOpen(player, level, st, worldPosition, abrir);
        if (abrir && !dueno)
            level.scheduleTick(worldPosition, puerta, 60);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Puerta con código").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Dueño: " + (datos.nombre.isEmpty() ? "nadie" : datos.nombre)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(datos.codigo.isEmpty() ? "    Sin código: solo la abre su dueño" : "    Con código")
                .withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        datos.escribir(tag, clientPacket);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        datos.leer(tag, clientPacket);
    }
}
