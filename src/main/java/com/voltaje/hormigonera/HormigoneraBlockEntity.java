package com.voltaje.hormigonera;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Hormigonera: convierte el polvo de hormigón en hormigón a montones, con agua de su depósito (por tuberías o de
 * una fuente de agua pegada). Huecos: 0-8 el polvo, 9-17 el hormigón.
 */
public class HormigoneraBlockEntity extends MaquinaGranja {

    public static final int TANQUE = 4000;
    private final FluidTank agua = new FluidTank(TANQUE, f -> f.getFluid().is(FluidTags.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private int progreso = 0;
    private int aguaCliente = 0;

    public HormigoneraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 9, 9);
    }

    public IFluidHandler getFluidHandler() {
        return agua;
    }

    /** El hormigón que sale de ese polvo, o null si no es polvo de hormigón. */
    public static Item hormigon(ItemStack s) {
        if (!(s.getItem() instanceof BlockItem bi) || !(bi.getBlock() instanceof ConcretePowderBlock))
            return null;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(s.getItem());
        if (!id.getPath().endsWith("_concrete_powder"))
            return null;
        ResourceLocation r = ResourceLocation.fromNamespaceAndPath(id.getNamespace(),
                id.getPath().substring(0, id.getPath().length() - "_powder".length()));
        Item it = BuiltInRegistries.ITEM.get(r);
        return it == Items.AIR ? null : it;
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return hormigon(stack) != null;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (agua.getSpace() > 0 && level.getGameTime() % 10 == 0)
            for (Direction d : Direction.values())
                if (level.getFluidState(worldPosition.relative(d)).isSourceOfType(Fluids.WATER)) {
                    agua.fill(new FluidStack(Fluids.WATER, 250), IFluidHandler.FluidAction.EXECUTE);
                    break;
                }
        trabajando = false;
        int i = -1;
        Item sale = null;
        for (int k = 0; k < entradas; k++) {
            ItemStack s = items.getStackInSlot(k);
            if (!s.isEmpty() && (sale = hormigon(s)) != null) {
                i = k;
                break;
            }
        }
        int mb = VoltajeConfig.get(VoltajeConfig.HORMIGONERA_AGUA);
        if (i < 0 || agua.getFluidAmount() < mb || !meterEnSalidasSimulado(new ItemStack(sale))) {
            progreso = 0;
            return;
        }
        if (!gastar(VoltajeConfig.get(VoltajeConfig.HORMIGONERA_FE)))
            return;
        trabajando = true;
        if (level.getGameTime() % 6 == 0)
            level.sendParticles(ParticleTypes.SPLASH, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                    worldPosition.getZ() + 0.5, 4, 0.25, 0.05, 0.25, 0.1);
        if (level.getGameTime() % 20 == 0)
            level.playSound(null, worldPosition, SoundEvents.GRAVEL_HIT, SoundSource.BLOCKS, 0.3f, 0.7f);
        if (++progreso < VoltajeConfig.get(VoltajeConfig.HORMIGONERA_TICKS))
            return;
        progreso = 0;
        items.extractItem(i, 1, false);
        agua.drain(mb, IFluidHandler.FluidAction.EXECUTE);
        guardar(new ItemStack(sale));
        setChanged();
    }

    private boolean meterEnSalidasSimulado(ItemStack s) {
        ItemStack resto = s.copy();
        for (int k = entradas; k < entradas + salidas && !resto.isEmpty(); k++)
            resto = items.insertItem(k, resto, true);
        return resto.isEmpty();
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.HORMIGONERA_TICKS);
    }

    @Override
    public int getTanqueGui() {
        return agua.getFluidAmount() * 1000 / TANQUE;
    }

    @Override
    protected String nombre() {
        return "Hormigonera";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Agua: " + aguaCliente + " / " + TANQUE + " mB").withStyle(ChatFormatting.BLUE));
        if (aguaCliente < VoltajeConfig.get(VoltajeConfig.HORMIGONERA_AGUA))
            tooltip.add(Component.literal("    Necesita agua: tuberías o una fuente de agua pegada").withStyle(ChatFormatting.RED));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
        tag.put("Agua", agua.writeToNBT(registries, new CompoundTag()));
        if (clientPacket)
            tag.putInt("AguaCliente", agua.getFluidAmount());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
        agua.readFromNBT(registries, tag.getCompound("Agua"));
        if (clientPacket)
            aguaCliente = tag.getInt("AguaCliente");
    }
}
