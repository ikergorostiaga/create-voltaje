package com.voltaje.tumba;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Lo que guarda una tumba: las cosas del jugador que murió ahí, y de quién son. */
public class TumbaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private final List<ItemStack> objetos = new ArrayList<>();
    private UUID dueno;
    private String nombre = "";
    private int cuantos = 0;

    public TumbaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public void llenar(Player player, List<ItemStack> cosas) {
        dueno = player.getUUID();
        nombre = player.getGameProfile().getName();
        for (ItemStack s : cosas)
            if (!s.isEmpty())
                objetos.add(s.copy());
        cuantos = objetos.size();
        setChanged();
        sendData();
    }

    public boolean esDe(Player player) {
        return dueno == null || dueno.equals(player.getUUID());
    }

    public String nombre() {
        return nombre;
    }

    /** Le devuelve todo al jugador: la armadura puesta si tiene el hueco libre, lo demás al inventario. */
    public void devolver(ServerPlayer p) {
        for (ItemStack s : objetos) {
            EquipmentSlot slot = p.getEquipmentSlotForItem(s);
            if (slot.isArmor() && p.getItemBySlot(slot).isEmpty()) {
                p.setItemSlot(slot, s);
                continue;
            }
            if (!p.getInventory().add(s))
                p.drop(s, false);
        }
        objetos.clear();
        cuantos = 0;
        setChanged();
        level.playSound(null, worldPosition, SoundEvents.ARMOR_EQUIP_GENERIC.value(), SoundSource.PLAYERS, 1f, 0.8f);
        level.setBlock(worldPosition, Blocks.AIR.defaultBlockState(), 3);
        p.displayClientMessage(Component.literal("Has recuperado tus cosas").withStyle(ChatFormatting.GREEN), true);
    }

    /** Si se rompe la tumba, todo cae al suelo. */
    public void soltar() {
        if (level == null)
            return;
        for (ItemStack s : objetos)
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, s);
        objetos.clear();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Tumba de " + (nombre.isEmpty() ? "alguien" : nombre)).withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Guarda " + cuantos + " montones").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Su dueño la abre con clic derecho").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (dueno != null)
            tag.putUUID("Dueno", dueno);
        tag.putString("Nombre", nombre);
        tag.putInt("Cuantos", objetos.size());
        if (!clientPacket) {
            ListTag l = new ListTag();
            for (ItemStack s : objetos)
                if (!s.isEmpty())
                    l.add(s.save(registries));
            tag.put("Objetos", l);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
        nombre = tag.getString("Nombre");
        cuantos = tag.getInt("Cuantos");
        if (!clientPacket && tag.contains("Objetos", Tag.TAG_LIST)) {
            objetos.clear();
            ListTag l = tag.getList("Objetos", Tag.TAG_COMPOUND);
            for (int i = 0; i < l.size(); i++) {
                ItemStack s = ItemStack.parseOptional(registries, l.getCompound(i));
                if (!s.isEmpty())
                    objetos.add(s);
            }
        }
    }
}
