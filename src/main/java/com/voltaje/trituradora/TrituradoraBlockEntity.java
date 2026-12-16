package com.voltaje.trituradora;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.crusher.AbstractCrushingRecipe;
import com.simibubi.create.content.kinetics.crusher.CrushingRecipe;
import com.simibubi.create.content.kinetics.millstone.MillingRecipe;
import net.neoforged.neoforge.items.ItemHandlerHelper;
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
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class TrituradoraBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, MaquinaConGui {

    public static final int CAPACITY = 20_000;
    public static final int MAX_INPUT = 1_000;
    private static final int IN = 0, OUT_START = 1, OUT_COUNT = 9;

    private final TrituradoraEnergy energy = new TrituradoraEnergy(CAPACITY, MAX_INPUT);
    private final ItemStackHandler items = new ItemStackHandler(10) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot != IN || canCrush(stack);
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

    /** Por abajo solo se puede sacar lo triturado. */
    private final IItemHandler extractOnly = new IItemHandler() {
        public int getSlots() { return OUT_COUNT; }
        public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(OUT_START + slot); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return stack; }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return items.extractItem(OUT_START + slot, amount, simulate); }
        public int getSlotLimit(int slot) { return 64; }
        public boolean isItemValid(int slot, ItemStack stack) { return false; }
    };

    private int progress = 0;
    private int syncTimer = 0;

    public TrituradoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        return VoltajeConfig.get(VoltajeConfig.TRITURADORA_TICKS_PER_ITEM);
    }

    @Override
    public IItemHandlerModifiable getItemsGui() {
        return items;
    }


    public IItemHandler getItemHandler(@Nullable Direction side) {
        return side == Direction.DOWN ? extractOnly : insertOnly;
    }

    /** Busca la receta de las ruedas trituradoras; si no hay, la de la piedra de molino. */
    private Optional<? extends AbstractCrushingRecipe> findRecipe(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return Optional.empty();
        net.minecraft.world.item.crafting.RecipeInput input = new SingleRecipeInput(stack);
        Optional<RecipeHolder<CrushingRecipe>> crushing = AllRecipeTypes.CRUSHING.find(input, level);
        if (crushing.isPresent())
            return Optional.of(crushing.get().value());
        Optional<RecipeHolder<MillingRecipe>> milling = AllRecipeTypes.MILLING.find(input, level);
        return milling.map(RecipeHolder::value);
    }

    private boolean canCrush(ItemStack stack) {
        return findRecipe(stack).isPresent();
    }

    /** ¿Caben todos estos objetos en los huecos de salida? */
    private boolean fits(List<ItemStack> results) {
        ItemStackHandler copy = new ItemStackHandler(OUT_COUNT);
        for (int i = 0; i < OUT_COUNT; i++)
            copy.setStackInSlot(i, items.getStackInSlot(OUT_START + i).copy());
        for (ItemStack r : results)
            if (!ItemHandlerHelper.insertItemStacked(copy, r.copy(), false).isEmpty())
                return false;
        return true;
    }



    public void dropContents() {
        if (level == null)
            return;
        for (int i = 0; i < items.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    items.getStackInSlot(i));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        boolean working = false;
        ItemStack input = items.getStackInSlot(IN);
        Optional<? extends AbstractCrushingRecipe> recipe = findRecipe(input);
        int cost = VoltajeConfig.get(VoltajeConfig.TRITURADORA_FE_PER_TICK);
        if (recipe.isPresent()) {
            if (energy.getEnergyStored() >= cost && fits(maxResults(recipe.get()))) {
                energy.consume(cost);
                working = true;
                if (++progress >= VoltajeConfig.get(VoltajeConfig.TRITURADORA_TICKS_PER_ITEM)) {
                    progress = 0;
                    items.extractItem(IN, 1, false);
                    for (ItemStack r : recipe.get().rollResults(level.random)) {
                        ItemStack rest = r.copy();
                        for (int i = 0; i < OUT_COUNT && !rest.isEmpty(); i++)
                            rest = items.insertItem(OUT_START + i, rest, false);
                    }
                }
            }
        } else {
            progress = 0;
        }

        BlockState state = getBlockState();
        if (state.getValue(TrituradoraBlock.LIT) != working)
            level.setBlockAndUpdate(worldPosition, state.setValue(TrituradoraBlock.LIT, working));
        setChanged();
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
    }

    /** Todos los resultados posibles de la receta (para comprobar que caben). */
    private static List<ItemStack> maxResults(AbstractCrushingRecipe recipe) {
        return recipe.getRollableResultsAsItemStacks();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Trituradora eléctrica").withStyle(ChatFormatting.WHITE));
        ItemStack in = items.getStackInSlot(IN);
        if (!in.isEmpty()) {
            int pct = 100 * progress / VoltajeConfig.get(VoltajeConfig.TRITURADORA_TICKS_PER_ITEM);
            tooltip.add(Component.literal("    Triturando: " + in.getCount() + "x ").append(in.getHoverName())
                    .append(" (" + pct + "%)").withStyle(ChatFormatting.GOLD));
        }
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
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        items.deserializeNBT(registries, compound.getCompound("Items"));
        progress = compound.getInt("Progress");
    }

    public static class TrituradoraEnergy extends EnergyStorage {
        public TrituradoraEnergy(int capacity, int maxReceive) {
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
