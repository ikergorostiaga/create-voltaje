package com.voltaje.espacio.helio;

import java.util.List;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Generador de helio-3: un cristal de la Luna da muchísima energía, sin humo ni radiación. */
public class GeneradorHelioBlockEntity extends AparatoBlockEntity {

    /** Lo que da por tick y lo que dura cada cristal: 3 millones de FE. */
    public static final int FE = 2_500, DURA = 1_200, SALIDA = 10_000;

    private final ItemStackHandler cristales = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack s) {
            return s.is(EspacioItems.HELIO3.get());
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Los ticks que le quedan al cristal que está usando. */
    private int queda = 0;

    public GeneradorHelioBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 4_000_000, 0);
    }

    public IItemHandler objetos() {
        return cristales;
    }

    public int cristales() {
        return cristales.getStackInSlot(0).getCount();
    }

    /** De 0 a 100: lo que queda del cristal. */
    public int queda() {
        return Math.round(100f * queda / DURA);
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        repartir(server);
        if (energia.getEnergyStored() + FE > energia.getMaxEnergyStored())
            return false;
        if (queda <= 0) {
            if (cristales.extractItem(0, 1, false).isEmpty())
                return false;
            queda = DURA;
        }
        queda--;
        energia.setEnergy(energia.getEnergyStored() + FE);
        setChanged();
        VoltajeSonidos.cada(server, worldPosition, EspacioRegistro.SON_HELIO, 60, 0.4f, 1);
        return true;
    }

    private void repartir(ServerLevel server) {
        for (Direction d : Direction.values()) {
            if (fe() <= 0)
                return;
            IEnergyStorage otro = server.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(d), d.getOpposite());
            if (otro != null && otro.canReceive())
                energia.consume(otro.receiveEnergy(Math.min(SALIDA, fe()), false));
        }
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        if (!stack.is(EspacioItems.HELIO3.get()))
            return false;
        if (!level.isClientSide) {
            ItemStack resto = cristales.insertItem(0, stack.copy(), false);
            if (!p.isCreative())
                p.setItemInHand(mano, resto);
            sendData();
        }
        return true;
    }

    @Override
    public void alRomper() {
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), cristales.getStackInSlot(0));
    }

    @Override
    public String nombre() {
        return "Generador de helio-3";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Cristales: " + cristales() + "   El de ahora: " + queda() + "%").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (marcha)
            t.add(Component.literal("    Genera " + FE + " FE/t").withStyle(ChatFormatting.GREEN));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Cristales", cristales.serializeNBT(registries));
        tag.putInt("Queda", queda);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Cristales"))
            cristales.deserializeNBT(registries, tag.getCompound("Cristales"));
        queda = tag.getInt("Queda");
    }
}
