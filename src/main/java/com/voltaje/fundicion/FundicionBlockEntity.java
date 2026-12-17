package com.voltaje.fundicion;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.hidrogeno.VoltajeFluidos;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;
import com.voltaje.multibloque.ControladorMultibloque;
import com.voltaje.multibloque.Cuboide;
import com.voltaje.multibloque.Enlaces;
import com.voltaje.multibloque.Parte;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Fundición industrial: funde minerales (el doble de metal que un lingote), lingotes y bloques, y hace aleaciones:
 * hierro + carbón = acero, cobre + zinc = latón. El metal fundido se saca con tuberías por cualquier pared.
 */
public class FundicionBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, ControladorMultibloque {

    public static final int CAPACIDAD = 16_000;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(200_000, 20_000);
    private final ItemStackHandler items = new ItemStackHandler(9) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return Metales.fusion(stack) != null || Metales.esCarbon(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Por fuera solo se mete (no se saca lo que está por fundir). */
    private final IItemHandler entrada = new IItemHandler() {
        public int getSlots() { return items.getSlots(); }
        public ItemStack getStackInSlot(int slot) { return items.getStackInSlot(slot); }
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return items.insertItem(slot, stack, simulate); }
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        public int getSlotLimit(int slot) { return items.getSlotLimit(slot); }
        public boolean isItemValid(int slot, ItemStack stack) { return items.isItemValid(slot, stack); }
    };
    private final List<FluidStack> metales = new ArrayList<>();
    private final IFluidHandler salida = new IFluidHandler() {
        public int getTanks() { return Math.max(1, metales.size()); }
        public FluidStack getFluidInTank(int tank) { return tank < metales.size() ? metales.get(tank) : FluidStack.EMPTY; }
        public int getTankCapacity(int tank) { return CAPACIDAD; }
        public boolean isFluidValid(int tank, FluidStack stack) { return false; }
        public int fill(FluidStack resource, FluidAction action) { return 0; }

        public FluidStack drain(FluidStack resource, FluidAction action) {
            for (FluidStack f : metales)
                if (FluidStack.isSameFluidSameComponents(f, resource))
                    return sacar(f, resource.getAmount(), action);
            return FluidStack.EMPTY;
        }

        public FluidStack drain(int maxDrain, FluidAction action) {
            return metales.isEmpty() ? FluidStack.EMPTY : sacar(metales.get(0), maxDrain, action);
        }
    };

    private boolean formado = false, trabajando = false;
    private String fallo = "";
    private int progreso = 0, timer = 0;
    private List<BlockPos> paredes = new ArrayList<>();

    public FundicionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    private FluidStack sacar(FluidStack f, int cuanto, IFluidHandler.FluidAction action) {
        int n = Math.min(cuanto, f.getAmount());
        FluidStack out = f.copyWithAmount(n);
        if (action.execute() && n > 0) {
            f.shrink(n);
            metales.removeIf(FluidStack::isEmpty);
            setChanged();
            sendData();
        }
        return out;
    }

    private int total() {
        int t = 0;
        for (FluidStack f : metales)
            t += f.getAmount();
        return t;
    }

    private int cantidad(Fluid fl) {
        for (FluidStack f : metales)
            if (f.getFluid().isSame(fl))
                return f.getAmount();
        return 0;
    }

    private void anadir(Fluid fl, int mb) {
        for (FluidStack f : metales)
            if (f.getFluid().isSame(fl)) {
                f.grow(mb);
                return;
            }
        metales.add(new FluidStack(fl, mb));
    }

    private void quitar(Fluid fl, int mb) {
        for (FluidStack f : metales)
            if (f.getFluid().isSame(fl))
                f.shrink(mb);
        metales.removeIf(FluidStack::isEmpty);
    }

    // ------------------------------------------------------------ la estructura
    public static boolean esPared(BlockState st) {
        return st.is(VoltajeBlocks.CARCASA_FUNDICION.get());
    }

    public void comprobar() {
        if (level == null || level.isClientSide)
            return;
        Direction fuera = getBlockState().getValue(FundicionBlock.FACING);
        Cuboide c = Cuboide.buscar(level, worldPosition, fuera, 3, 3, FundicionBlockEntity::esPared, BlockState::isAir);
        boolean ok = c.ok();
        fallo = c.error;
        if (ok && (!formado || !c.paredes.equals(paredes))) {
            List<BlockPos> sobran = new ArrayList<>(paredes);
            sobran.removeAll(c.paredes);
            Parte.soltar(level, sobran);
            Enlaces.quitar(level, sobran, worldPosition);
            paredes = new ArrayList<>(c.paredes);
            Parte.marcar(level, paredes, c.min, c.max);
            Enlaces.poner(level, paredes, worldPosition);
        } else if (!ok && !paredes.isEmpty()) {
            Parte.soltar(level, paredes);
            Enlaces.quitar(level, paredes, worldPosition);
            paredes = new ArrayList<>();
        }
        if (ok != formado) {
            formado = ok;
            level.setBlock(worldPosition, getBlockState().setValue(FundicionBlock.FORMADO, ok), Block.UPDATE_ALL);
            sendData();
        }
    }

    public void deshacer() {
        if (level == null || level.isClientSide)
            return;
        Parte.soltar(level, paredes);
        Enlaces.quitar(level, paredes, worldPosition);
        paredes = new ArrayList<>();
        formado = false;
        for (int i = 0; i < items.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                    items.getStackInSlot(i));
    }

    /** Clic derecho con algo fundible en la mano. */
    public void meter(Player player, ItemStack stack) {
        ItemStack resto = stack.copy();
        for (int i = 0; i < items.getSlots() && !resto.isEmpty(); i++)
            resto = items.insertItem(i, resto, false);
        int metido = stack.getCount() - resto.getCount();
        if (!player.isCreative())
            stack.shrink(metido);
        if (metido > 0)
            level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6f, 0.8f);
    }

    // ------------------------------------------------------------ trabajo
    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (++timer == 1 || timer % 40 == 0)
            comprobar();
        boolean antes = trabajando;
        trabajando = false;
        int fe = VoltajeConfig.get(VoltajeConfig.FUNDICION_FE_PER_TICK);
        if (formado && !level.hasNeighborSignal(worldPosition) && energy.getEnergyStored() >= fe) {
            // aleaciones
            int l = Metales.LINGOTE;
            Fluid hierro = VoltajeFluidos.HIERRO_FUNDIDO.quieto().get(), cobre = VoltajeFluidos.COBRE_FUNDIDO.quieto().get(),
                    zinc = VoltajeFluidos.ZINC_FUNDIDO.quieto().get();
            if (cantidad(cobre) >= l && cantidad(zinc) >= l) {
                quitar(cobre, l);
                quitar(zinc, l);
                anadir(VoltajeFluidos.LATON_FUNDIDO.quieto().get(), l * 2);
            }
            if (cantidad(hierro) >= l)
                for (int i = 0; i < items.getSlots(); i++)
                    if (Metales.esCarbon(items.getStackInSlot(i))) {
                        items.extractItem(i, 1, false);
                        quitar(hierro, l);
                        anadir(VoltajeFluidos.ACERO_FUNDIDO.quieto().get(), l);
                        break;
                    }
            // fundir lo siguiente
            int hueco = -1;
            Metales.Fusion fu = null;
            for (int i = 0; i < items.getSlots() && hueco < 0; i++) {
                Metales.Fusion f = Metales.fusion(items.getStackInSlot(i));
                if (f != null && total() + f.mb() <= CAPACIDAD) {
                    hueco = i;
                    fu = f;
                }
            }
            if (fu != null) {
                trabajando = true;
                energy.consume(fe);
                if (++progreso >= VoltajeConfig.get(VoltajeConfig.FUNDICION_TICKS)) {
                    progreso = 0;
                    items.extractItem(hueco, 1, false);
                    anadir(fu.metal().quieto().get(), fu.mb());
                    level.playSound(null, worldPosition, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.7f, 0.8f);
                    sendData();
                }
            } else
                progreso = 0;
        }
        if (antes != trabajando)
            BloqueConBE.activa(level, worldPosition, trabajando);
        if (formado && timer % 10 == 5)
            verter();
        if (timer % 20 == 0)
            sendData();
        setChanged();
    }

    /** Echa el metal a las mesas de colada que toquen la fundición por fuera, un lingote cada vez. */
    private void verter() {
        if (metales.isEmpty())
            return;
        java.util.Set<BlockPos> vistas = new java.util.HashSet<>();
        List<BlockPos> todas = new ArrayList<>(paredes);
        todas.add(worldPosition);
        for (BlockPos p : todas)
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                if (!vistas.add(q) || !(level.getBlockEntity(q) instanceof MesaColadaBlockEntity mesa))
                    continue;
                IFluidHandler h = mesa.getFluidHandler();
                // se llena el molde poco a poco (30 mB cada medio segundo) hasta tener un lingote
                int falta = Metales.LINGOTE - mesa.getFluido().getAmount();
                if (falta <= 0)
                    continue;
                for (FluidStack f : new ArrayList<>(metales)) {
                    int cabe = h.fill(f.copyWithAmount(Math.min(f.getAmount(), Math.min(30, falta))), IFluidHandler.FluidAction.SIMULATE);
                    if (cabe > 0) {
                        h.fill(sacar(f, cabe, IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE);
                        mesa.chorro(d.getOpposite());
                        break;
                    }
                }
                if (metales.isEmpty())
                    return;
            }
    }

    public String estadoTexto() {
        if (!formado)
            return "Fundición sin montar: " + (fallo.isEmpty() ? "falta la estructura de 3x3x3" : fallo);
        return "Fundición: " + total() + " / " + CAPACIDAD + " mB de metal fundido";
    }

    @Override
    public IItemHandler objetos() {
        return entrada;
    }

    @Override
    public IFluidHandler fluidos() {
        return salida;
    }

    @Override
    public IEnergyStorage energia() {
        return energy;
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Fundición industrial").withStyle(ChatFormatting.WHITE));
        if (!formado) {
            tooltip.add(Component.literal("    Sin montar").withStyle(ChatFormatting.RED));
            if (!fallo.isEmpty())
                tooltip.add(Component.literal("    " + fallo).withStyle(ChatFormatting.DARK_GRAY));
            return true;
        }
        if (metales.isEmpty())
            tooltip.add(Component.literal("    Vacía").withStyle(ChatFormatting.DARK_GRAY));
        for (FluidStack f : metales)
            tooltip.add(Component.literal("    ").append(f.getHoverName()).append(": " + f.getAmount() + " mB").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.put("Objetos", items.serializeNBT(registries));
        ListTag l = new ListTag();
        for (FluidStack f : metales)
            l.add(f.save(registries));
        tag.put("Metales", l);
        tag.putInt("Progreso", progreso);
        if (clientPacket) {
            tag.putBoolean("Formado", formado);
            tag.putString("Fallo", fallo);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        items.deserializeNBT(registries, tag.getCompound("Objetos"));
        metales.clear();
        for (Tag t : tag.getList("Metales", Tag.TAG_COMPOUND))
            FluidStack.parse(registries, t).ifPresent(metales::add);
        progreso = tag.getInt("Progreso");
        if (clientPacket) {
            formado = tag.getBoolean("Formado");
            fallo = tag.getString("Fallo");
        }
    }
}
