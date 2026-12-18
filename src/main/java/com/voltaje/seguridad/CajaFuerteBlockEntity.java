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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Caja fuerte: 54 huecos que solo abre su dueño, o quien sepa el código. Ni tolvas ni tubos pueden sacar nada. */
public class CajaFuerteBlockEntity extends SmartBlockEntity implements ConCodigo, IHaveGoggleInformation {

    private final Datos datos = new Datos();
    private final SimpleContainer contenido = new SimpleContainer(54) {
        @Override
        public void setChanged() {
            super.setChanged();
            CajaFuerteBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return !isRemoved() && Container.stillValidBlockEntity(CajaFuerteBlockEntity.this, player);
        }

        @Override
        public void startOpen(Player player) {
            if (level != null && !player.isSpectator())
                level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.7f, 0.7f);
        }

        @Override
        public void stopOpen(Player player) {
            if (level != null && !player.isSpectator())
                level.playSound(null, worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.7f, 0.7f);
        }
    };

    public CajaFuerteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

    @Override
    public void abrirPara(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> ChestMenu.sixRows(id, inv, contenido),
                Component.translatable(getBlockState().getBlock().getDescriptionId())));
    }

    public void soltar() {
        if (level != null)
            Containers.dropContents(level, worldPosition, contenido);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Caja fuerte").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Dueño: " + (datos.nombre.isEmpty() ? "nadie" : datos.nombre)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(datos.codigo.isEmpty() ? "    Sin código: solo la abre su dueño" : "    Con código")
                .withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        datos.escribir(tag, clientPacket);
        if (!clientPacket)
            ContainerHelper.saveAllItems(tag, contenido.getItems(), registries);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        datos.leer(tag, clientPacket);
        if (!clientPacket) {
            contenido.getItems().replaceAll(s -> net.minecraft.world.item.ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag, contenido.getItems(), registries);
        }
    }
}
