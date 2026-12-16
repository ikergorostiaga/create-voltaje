package com.voltaje.horno;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;
import com.voltaje.gui.MaquinaConGui;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class HornoBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, MaquinaConGui {

    public static final int CAPACITY = 20_000;
    public static final int MAX_INPUT = 1_000;
    private static final int IN = 0, OUT = 1;

    private final HornoEnergy energy = new HornoEnergy(CAPACITY, MAX_INPUT);
    private final ItemStackHandler items = new ItemStackHandler(2) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == OUT || canSmelt(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    /** Por arriba y los lados solo se puede meter en la entrada. */
    private final IItemHandler insertOnly = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(IN); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return items.insertItem(IN, stack, simulate); }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return items.isItemValid(IN, stack); }
    };

    /** Por abajo solo se puede sacar lo fundido. */
    private final IItemHandler extractOnly = new IItemHandler() {
        public int getSlots() { return 1; }
        public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(OUT); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return items.extractItem(OUT, amount, simulate); }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return false; }
    };

    private int progress = 0;
    private float storedXp = 0;
    private int syncTimer = 0;

    public HornoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    // --- Pantalla ---
    @Override
    public int getEnergiaGui() {
        return energy.getEnergyStored();
    }

    @Override
    public int getCapacidadGui() {
        return energy.getMaxEnergyStored();
    }

    @Override
    public int getProgresoGui() {
        return progress;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.HORNO_TICKS_PER_ITEM);
    }

    @Override
    public IItemHandlerModifiable getItemsGui() {
        return items;
    }

    @Override
    public void onSalidaRecogida(Player player) {
        dropXp(player.position());
    }

    public IItemHandler getItemHandler(@Nullable Direction side) {
        return side == Direction.DOWN ? extractOnly : insertOnly;
    }

    private Optional<RecipeHolder<SmeltingRecipe>> findRecipe(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return Optional.empty();
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(stack), level);
    }

    private boolean canSmelt(ItemStack stack) {
        return findRecipe(stack).isPresent();
    }

    public ItemStack insertFromPlayer(ItemStack stack) {
        return items.insertItem(IN, stack.copy(), false);
    }

    public void giveOutputTo(Player player) {
        ItemStack out = items.extractItem(OUT, 64, false);
        if (out.isEmpty()) {
            out = items.extractItem(IN, 64, false); // si no hay nada fundido, devuelve lo de la entrada
        }
        if (!out.isEmpty())
            player.getInventory().placeItemBackInInventory(out);
        dropXp(player.position());
    }

    private void dropXp(Vec3 where) {
        if (level instanceof ServerLevel server && storedXp >= 1) {
            int xp = (int) storedXp;
            storedXp -= xp;
            ExperienceOrb.award(server, where, xp);
        }
    }

    public void dropContents() {
        if (level == null)
            return;
        for (int i = 0; i < items.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    items.getStackInSlot(i));
        dropXp(Vec3.atCenterOf(worldPosition));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean working = false;
        ItemStack input = items.getStackInSlot(IN);
        Optional<RecipeHolder<SmeltingRecipe>> recipe = findRecipe(input);
        int cost = VoltajeConfig.get(VoltajeConfig.HORNO_FE_PER_TICK);
        if (recipe.isPresent()) {
            ItemStack result = recipe.get().value().getResultItem(level.registryAccess());
            boolean fits = items.insertItem(OUT, result.copy(), true).isEmpty();
            if (fits && energy.getEnergyStored() >= cost) {
                energy.consume(cost);
                working = true;
                if (++progress >= VoltajeConfig.get(VoltajeConfig.HORNO_TICKS_PER_ITEM)) {
                    progress = 0;
                    items.extractItem(IN, 1, false);
                    items.insertItem(OUT, result.copy(), false);
                    storedXp += recipe.get().value().getExperience();
                }
            }
        } else {
            progress = 0;
        }

        BlockState state = getBlockState();
        if (state.getValue(HornoBlock.LIT) != working)
            level.setBlockAndUpdate(worldPosition, state.setValue(HornoBlock.LIT, working));
        setChanged();
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Horno eléctrico").withStyle(ChatFormatting.WHITE));
        ItemStack in = items.getStackInSlot(IN), out = items.getStackInSlot(OUT);
        if (!in.isEmpty()) {
            int pct = 100 * progress / VoltajeConfig.get(VoltajeConfig.HORNO_TICKS_PER_ITEM);
            tooltip.add(Component.literal("    Fundiendo: " + in.getCount() + "x ").append(in.getHoverName())
                    .append(" (" + pct + "%)").withStyle(ChatFormatting.GOLD));
        }
        if (!out.isEmpty())
            tooltip.add(Component.literal("    Listo: " + out.getCount() + "x ").append(out.getHoverName())
                    .withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.put("Items", items.serializeNBT(registries));
        compound.putInt("Progress", progress);
        compound.putFloat("Xp", storedXp);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        items.deserializeNBT(registries, compound.getCompound("Items"));
        progress = compound.getInt("Progress");
        storedXp = compound.getFloat("Xp");
    }

    public static class HornoEnergy extends EnergyStorage {
        public HornoEnergy(int capacity, int maxReceive) {
            super(capacity, maxReceive, 0);
        }

        public void consume(int amount) {
            energy = Math.max(0, energy - amount);
        }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }
}
