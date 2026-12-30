package com.voltaje.jurasico.parque;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.jurasico.dino.Dieta;
import com.voltaje.jurasico.dino.DinoEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public class ComederoBlockEntity extends SmartBlockEntity {

    private final SimpleContainer comida = new SimpleContainer(9) {
        @Override
        public boolean canPlaceItem(int i, ItemStack s) {
            return vale(s);
        }

        @Override
        public boolean stillValid(Player p) {
            return !isRemoved() && p.distanceToSqr(worldPosition.getCenter()) < 64;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (level != null && !level.isClientSide) {
                ComederoBlockEntity.this.setChanged();
                sendData();
            }
        }
    };
    private final IItemHandler tubos = new InvWrapper(comida);

    public ComederoBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st);
        setLazyTickRate(20);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    /** Lo que se come alguno de ellos. */
    public static boolean vale(ItemStack s) {
        for (Dieta d : Dieta.values())
            if (d.llena(s) > 0)
                return true;
        return false;
    }

    public IItemHandler objetos() {
        return tubos;
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            Vallas.apuntarComedero(level, worldPosition);
    }

    boolean tiene(DinoEntity d) {
        return !cual(d).isEmpty();
    }

    private ItemStack cual(DinoEntity d) {
        for (int i = 0; i < comida.getContainerSize(); i++)
            if (d.isFood(comida.getItem(i)))
                return comida.getItem(i);
        return ItemStack.EMPTY;
    }

    /** Come hasta que se llena o se acaba. */
    void servir(DinoEntity d) {
        for (int i = 0; i < 8 && d.saciado() < 95; i++) {
            ItemStack s = cual(d);
            if (s.isEmpty())
                break;
            d.comer(s);
        }
        comida.setChanged();
    }

    void meter(Player p, InteractionHand mano) {
        ItemStack resto = comida.addItem(p.getItemInHand(mano).copy());
        if (resto.getCount() == p.getItemInHand(mano).getCount())
            return;
        if (!p.isCreative())
            p.setItemInHand(mano, resto);
        level.playSound(null, worldPosition, SoundEvents.COMPOSTER_FILL, SoundSource.BLOCKS, 1, 0.8f);
    }

    void abrir(Player p) {
        p.openMenu(new SimpleMenuProvider((id, inv, q) -> new ChestMenu(MenuType.GENERIC_9x1, id, inv, comida, 1), Component.translatable("block.voltaje_jurasico.comedero_dinos")));
    }

    void soltar() {
        if (level != null)
            Containers.dropContents(level, worldPosition, comida);
    }

    /** Lo que se ve encima: los primeros cuatro montones. */
    public ItemStack visto(int i) {
        return comida.getItem(i);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.write(t, reg, cliente);
        net.minecraft.world.ContainerHelper.saveAllItems(t, comida.getItems(), reg);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.read(t, reg, cliente);
        comida.getItems().clear();
        net.minecraft.world.ContainerHelper.loadAllItems(t, comida.getItems(), reg);
    }
}
