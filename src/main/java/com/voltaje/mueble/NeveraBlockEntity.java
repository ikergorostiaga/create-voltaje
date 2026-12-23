package com.voltaje.mueble;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.Logros;
import com.voltaje.TieneEnergia;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Guarda 36 montones de comida y bebida. Con energía está fría, y lo que comes directamente de ella llena más. */
public class NeveraBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, BloqueConBE.Usable {

    public static final int HUECOS = 36, GASTO = 2;
    /** Cuánta saturación de más da la comida fría. */
    private static final float FRESCA = 0.5f;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(20_000, 500);
    private final ItemStackHandler items = new ItemStackHandler(HUECOS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return esComida(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            cambio = true;
        }
    };
    private boolean cambio = false;
    /** Cuántos la tienen abierta, y cuánto lo está la puerta (solo en el cliente). */
    private int abierta = 0;
    private float puerta, puertaAntes;

    public NeveraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public ItemStackHandler items() {
        return items;
    }

    public boolean fria() {
        return getBlockState().getValue(BloqueConBE.ACTIVA);
    }

    public float puerta(float pt) {
        return Mth.lerp(pt, puertaAntes, puerta);
    }

    /** Comida, bebida, y lo que se cocina con ello (huevos, azúcar, trigo...). */
    public static boolean esComida(ItemStack s) {
        return s.has(DataComponents.FOOD) || s.has(DataComponents.POTION_CONTENTS) || s.is(Items.MILK_BUCKET) || s.is(Items.CAKE) || s.is(Items.EGG) || s.is(Items.SUGAR) || s.is(Items.WHEAT)
                || s.is(Items.PUMPKIN) || s.is(Items.MELON) || s.is(Items.COCOA_BEANS) || s.is(Items.BROWN_MUSHROOM) || s.is(Items.RED_MUSHROOM) || s.is(Items.GLASS_BOTTLE) || s.is(Items.BOWL)
                || s.is(net.neoforged.neoforge.common.Tags.Items.DRINKS) || s.is(net.neoforged.neoforge.common.Tags.Items.CROPS)
                || s.getItem() instanceof BlockItem b && b.getBlock() instanceof net.minecraft.world.level.block.CakeBlock;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            puertaAntes = puerta;
            puerta = Mth.clamp(puerta + (abierta > 0 ? 0.12f : -0.1f), 0, 1);
            return;
        }
        boolean on = energy.getEnergyStored() >= GASTO;
        if (on)
            energy.consume(GASTO);
        if (fria() != on) {
            BloqueConBE.activa(level, worldPosition, on);
            BloqueConBE.activa(level, worldPosition.above(), on);
        }
        if (level.getGameTime() % 20 == 0 || cambio) {
            cambio = false;
            sendData();
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    private void abrir(int cuantos) {
        int antes = abierta;
        abierta = Math.max(0, abierta + cuantos);
        if (antes == 0 != (abierta == 0)) {
            level.playSound(null, worldPosition, abierta > 0 ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.4f, 1.6f);
            sendData();
        }
    }

    @Override
    public void usar(Player p, boolean agachado) {
        if (agachado) {
            picar(p);
            return;
        }
        p.openMenu(new SimpleMenuProvider((id, inv, j) -> new Menu(id, inv, new Contenido()), Component.literal("Nevera")));
    }

    /** Agachado: coge lo que mejor te viene, y te lo comes sin abrirla. */
    private void picar(Player p) {
        if (!p.canEat(false)) {
            p.displayClientMessage(Component.literal("No tienes hambre").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        int falta = 20 - p.getFoodData().getFoodLevel(), mejor = -1;
        float nota = -999;
        for (int i = 0; i < HUECOS; i++) {
            FoodProperties f = items.getStackInSlot(i).getFoodProperties(p);
            // nada que siente mal, y que se desperdicie lo menos posible
            if (f == null || f.effects().stream().anyMatch(e -> !e.effect().getEffect().value().isBeneficial()))
                continue;
            float n = Math.min(falta, f.nutrition()) * 2 - Math.max(0, f.nutrition() - falta) + f.saturation() * 0.1f;
            if (n > nota) {
                nota = n;
                mejor = i;
            }
        }
        if (mejor < 0) {
            p.displayClientMessage(Component.literal("No queda nada de comer").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        ItemStack s = items.extractItem(mejor, 1, false);
        FoodProperties f = s.getFoodProperties(p);
        Component nombre = s.getHoverName();
        ItemStack resto = p.eat(level, s, f);
        if (fria())
            p.getFoodData().setSaturation(Math.min(p.getFoodData().getFoodLevel(), p.getFoodData().getSaturationLevel() + f.saturation() * FRESCA));
        if (!resto.isEmpty() && !p.getInventory().add(resto))
            p.drop(resto, false);
        level.playSound(null, worldPosition, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.4f, 1.1f);
        p.displayClientMessage(Component.literal("Te has comido: ").append(nombre).withStyle(fria() ? ChatFormatting.AQUA : ChatFormatting.WHITE), true);
        if (p instanceof ServerPlayer sp)
            Logros.dar(sp, "nevera");
    }

    void soltar() {
        for (int i = 0; i < HUECOS; i++) {
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(i));
            items.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    /** La pantalla es la de un cofre de cuatro filas: el juego la dibuja solo. */
    private static class Menu extends ChestMenu {
        Menu(int id, Inventory inv, Contenido c) {
            super(MenuType.GENERIC_9x4, id, inv, c, 4);
            for (int i = 0; i < HUECOS; i++) {
                Slot viejo = slots.get(i), nuevo = new Slot(c, i, viejo.x, viejo.y) {
                    @Override
                    public boolean mayPlace(ItemStack stack) {
                        return esComida(stack);
                    }
                };
                nuevo.index = i;
                slots.set(i, nuevo);
            }
        }
    }

    private class Contenido implements Container {
        @Override
        public int getContainerSize() {
            return HUECOS;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < HUECOS; i++)
                if (!items.getStackInSlot(i).isEmpty())
                    return false;
            return true;
        }

        @Override
        public ItemStack getItem(int i) {
            return items.getStackInSlot(i);
        }

        @Override
        public ItemStack removeItem(int i, int n) {
            return items.extractItem(i, n, false);
        }

        @Override
        public ItemStack removeItemNoUpdate(int i) {
            ItemStack s = items.getStackInSlot(i);
            items.setStackInSlot(i, ItemStack.EMPTY);
            return s;
        }

        @Override
        public void setItem(int i, ItemStack s) {
            items.setStackInSlot(i, s);
        }

        @Override
        public void setChanged() {
            NeveraBlockEntity.this.setChanged();
            cambio = true;
        }

        @Override
        public boolean stillValid(Player p) {
            return !isRemoved() && p.distanceToSqr(worldPosition.getCenter()) < 64;
        }

        @Override
        public boolean canPlaceItem(int i, ItemStack s) {
            return esComida(s);
        }

        @Override
        public void startOpen(Player p) {
            abrir(1);
        }

        @Override
        public void stopOpen(Player p) {
            abrir(-1);
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < HUECOS; i++)
                items.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Nevera").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(fria() ? "    Fría: lo que comas de ella llena más" : "    Sin energía: no enfría").withStyle(fria() ? ChatFormatting.AQUA : ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.put("Items", items.serializeNBT(registries));
        if (clientPacket)
            tag.putInt("Abierta", abierta);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        items.deserializeNBT(registries, tag.getCompound("Items"));
        if (tag.contains("Abierta"))
            abierta = tag.getInt("Abierta");
    }
}
