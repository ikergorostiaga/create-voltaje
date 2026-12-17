package com.voltaje.congelador;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Congelador: con agua (de una fuente pegada o por tuberías) hace hielo. Lo que se mete en su hueco lo congela más:
 * hielo → hielo compacto → hielo azul, cubo de agua → cubo de nieve en polvo, cubo de lava → obsidiana (y devuelve el cubo).
 */
public class CongeladorBlockEntity extends MaquinaGranja {

    public static final int TANQUE = 8000;
    private int progreso = 0;

    private final FluidTank agua = new FluidTank(TANQUE, f -> f.getFluid().is(FluidTags.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    public CongeladorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 1, 9);
    }

    public IFluidHandler getFluidHandler() {
        return agua;
    }

    /** Qué sale al congelar ese objeto (vacío si no se puede congelar). */
    public static ItemStack resultado(Item entrada) {
        if (entrada == Items.ICE) return new ItemStack(Items.PACKED_ICE);
        if (entrada == Items.PACKED_ICE) return new ItemStack(Items.BLUE_ICE);
        if (entrada == Items.WATER_BUCKET) return new ItemStack(Items.POWDER_SNOW_BUCKET);
        if (entrada == Items.LAVA_BUCKET) return new ItemStack(Items.OBSIDIAN);
        if (entrada == Items.SNOWBALL) return new ItemStack(Items.SNOW_BLOCK);
        return ItemStack.EMPTY;
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return !resultado(stack.getItem()).isEmpty();
    }

    @Override
    protected String nombre() {
        return "Congelador";
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return tipo != MejoraItem.Tipo.AREA;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        // Agua gratis de las fuentes que tenga pegadas
        for (Direction d : Direction.values())
            if (agua.getSpace() > 0 && level.getFluidState(worldPosition.relative(d)).isSourceOfType(Fluids.WATER))
                agua.fill(new FluidStack(Fluids.WATER, 100), IFluidHandler.FluidAction.EXECUTE);
        ItemStack entrada = items.getStackInSlot(0);
        int mb = VoltajeConfig.get(VoltajeConfig.CONGELADOR_MB_HIELO);
        boolean puede = entrada.isEmpty() ? agua.getFluidAmount() >= mb : valeParaEntrada(entrada);
        int fe = VoltajeConfig.get(VoltajeConfig.CONGELADOR_FE_PER_TICK);
        if (!puede || !hayHueco() || !gastar(fe)) {
            trabajando = false;
            return;
        }
        trabajando = true;
        if (level.random.nextInt(10) == 0)
            level.sendParticles(ParticleTypes.SNOWFLAKE, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                    worldPosition.getZ() + 0.5, 2, 0.25, 0.05, 0.25, 0.01);
        if (++progreso < VoltajeConfig.get(VoltajeConfig.CONGELADOR_TICKS))
            return;
        progreso = 0;
        if (entrada.isEmpty()) {
            agua.drain(mb, IFluidHandler.FluidAction.EXECUTE);
            guardar(new ItemStack(Items.ICE));
        } else {
            Item cual = entrada.getItem();
            items.extractItem(0, 1, false);
            guardar(resultado(cual));
            if (cual == Items.LAVA_BUCKET)
                guardar(new ItemStack(Items.BUCKET));
        }
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.CONGELADOR_TICKS);
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Agua: " + agua.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.BLUE));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
        tag.put("Agua", agua.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
        agua.readFromNBT(registries, tag.getCompound("Agua"));
    }
}
