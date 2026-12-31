package com.voltaje.espacio.venus;

import java.util.List;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.mundo.Astro;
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
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * El condensador de nubes: unas aspas que tragan nube y la separan. De las de Venus salen agua, azufre y, a veces, plancton; de las de la
 * Tierra, agua. Tiene que estar alto, donde haya nubes.
 */
public class CondensadorBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 200_000, GASTO = 160, TANQUE = 16_000, HUECOS = 3;
    /** Agua por tick en Venus y en la Tierra, y los ticks de cada azufre. */
    public static final int VENUS = 40, TIERRA = 15, AZUFRE = 160;
    /** Las nubes de la Tierra, que están siempre a la misma altura. */
    public static final int BAJO = 180, ALTO = 210;

    private final FluidTank agua = new FluidTank(TANQUE, f -> f.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final ItemStackHandler cosas = new ItemStackHandler(HUECOS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Por las tuberías solo sale. */
    private final IFluidHandler salida = new IFluidHandler() {
        public int getTanks() { return 1; }
        public FluidStack getFluidInTank(int i) { return agua.getFluid(); }
        public int getTankCapacity(int i) { return TANQUE; }
        public boolean isFluidValid(int i, FluidStack f) { return false; }
        public int fill(FluidStack f, FluidAction a) { return 0; }
        public FluidStack drain(FluidStack f, FluidAction a) { return agua.drain(f, a); }
        public FluidStack drain(int n, FluidAction a) { return agua.drain(n, a); }
    };
    private final IItemHandler tuberia = new IItemHandler() {
        public int getSlots() { return HUECOS; }
        public ItemStack getStackInSlot(int i) { return cosas.getStackInSlot(i); }
        public ItemStack insertItem(int i, ItemStack s, boolean prueba) { return s; }
        public ItemStack extractItem(int i, int n, boolean prueba) { return cosas.extractItem(i, n, prueba); }
        public int getSlotLimit(int i) { return 64; }
        public boolean isItemValid(int i, ItemStack s) { return false; }
    };
    private int avance = 0;

    public CondensadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, 4_000);
    }

    /** Lo que hay a esta altura: 0 nada, 1 las nubes de la Tierra, 2 las de Venus. */
    public int nubes() {
        int y = worldPosition.getY();
        if (Venus.es(level))
            return y >= Venus.NUBES && y <= Venus.CIUDAD + 30 ? 2 : 0;
        return y >= BAJO && y <= ALTO && (Astro.de(level) == null || Astro.de(level) == Astro.TIERRA) && level != null && level.dimensionType().hasSkyLight() ? 1 : 0;
    }

    public boolean alAire() {
        if (level != null)
            for (Direction d : Direction.Plane.HORIZONTAL)
                if (level.getBlockState(worldPosition.relative(d)).isAir())
                    return true;
        return false;
    }

    public int agua() {
        return agua.getFluidAmount();
    }

    public ItemStack cosa(int i) {
        return cosas.getStackInSlot(i);
    }

    public IFluidHandler fluidos() {
        return salida;
    }

    public IItemHandler objetos() {
        return tuberia;
    }

    private boolean lleno() {
        boolean sitio = false;
        for (int i = 0; i < HUECOS; i++)
            sitio |= cosas.getStackInSlot(i).getCount() < 64;
        return agua.getSpace() == 0 && (nubes() < 2 || !sitio);
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        // el agua se va a la tubería o al depósito que tenga debajo
        if (agua() > 0) {
            IFluidHandler abajo = server.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.below(), Direction.UP);
            if (abajo != null)
                FluidUtil.tryFluidTransfer(abajo, agua, 400, true);
        }
        int n = nubes();
        if (n == 0 || !alAire() || lleno() || !gastar(GASTO))
            return false;
        agua.fill(new FluidStack(Fluids.WATER, n == 2 ? VENUS : TIERRA), IFluidHandler.FluidAction.EXECUTE);
        if (n == 2 && ++avance >= AZUFRE) {
            avance = 0;
            ItemHandlerHelper.insertItemStacked(cosas, EspacioItems.AZUFRE.asStack(), false);
            if (server.random.nextInt(6) == 0)
                ItemHandlerHelper.insertItemStacked(cosas, EspacioItems.PLANCTON.asStack(), false);
        }
        VoltajeSonidos.cada(server, worldPosition, EspacioRegistro.SON_CONDENSADOR, 60, 0.4f, 1);
        return true;
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == 0)
            for (int i = 0; i < HUECOS; i++) {
                ItemStack s = cosas.extractItem(i, 64, false);
                if (!s.isEmpty())
                    ItemHandlerHelper.giveItemToPlayer(p, s);
            }
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        return FluidUtil.getFluidHandler(stack).isPresent() && (p.level().isClientSide || FluidUtil.interactWithFluidHandler(p, mano, salida));
    }

    @Override
    public void alRomper() {
        if (level != null)
            for (int i = 0; i < HUECOS; i++)
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), cosas.getStackInSlot(i));
    }

    @Override
    public String nombre() {
        return "Condensador de nubes";
    }

    /** Por qué no va, o lo que saca. */
    public String que() {
        int n = nubes();
        if (n == 0)
            return Venus.es(level) ? "Está muy bajo: súbelo a las nubes" : "Aquí no hay nubes: en la Tierra, entre Y " + BAJO + " y " + ALTO;
        if (!alAire())
            return "Tapado: necesita aire en algún lado";
        return n == 2 ? "Saca " + VENUS + " mB/t de agua, y azufre" : "Saca " + TIERRA + " mB/t de agua";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + que()).withStyle(nubes() == 0 || !alAire() ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        t.add(Component.literal("    Agua: " + agua() + " / " + TANQUE + " mB").withStyle(ChatFormatting.BLUE));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Agua", agua.writeToNBT(registries, new CompoundTag()));
        tag.put("Cosas", cosas.serializeNBT(registries));
        tag.putInt("Avance", avance);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        agua.readFromNBT(registries, tag.getCompound("Agua"));
        if (tag.contains("Cosas"))
            cosas.deserializeNBT(registries, tag.getCompound("Cosas"));
        avance = tag.getInt("Avance");
    }
}
