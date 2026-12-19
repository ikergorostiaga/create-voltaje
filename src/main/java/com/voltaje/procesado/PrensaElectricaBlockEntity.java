package com.voltaje.procesado;

import java.util.List;
import java.util.Optional;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Prensa eléctrica: hace las recetas de prensa de Create (lingotes a láminas, etc.) con energía y sin rotación.
 * Huecos: 0-8 lo que entra, 9-17 lo prensado.
 */
public class PrensaElectricaBlockEntity extends MaquinaGranja {

    private int progreso = 0;

    public PrensaElectricaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 9, 9);
    }

    public static Optional<RecipeHolder<PressingRecipe>> receta(ItemStack s, net.minecraft.world.level.Level level) {
        if (s.isEmpty())
            return Optional.empty();
        return AllRecipeTypes.PRESSING.find(new SingleRecipeInput(s.copyWithCount(1)), level);
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return slot >= entradas || level == null || receta(stack, level).isPresent();
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = false;
        int slot = -1;
        Optional<RecipeHolder<PressingRecipe>> r = Optional.empty();
        for (int i = 0; i < entradas; i++) {
            r = receta(items.getStackInSlot(i), level);
            if (r.isPresent()) {
                slot = i;
                break;
            }
        }
        if (slot < 0) {
            progreso = 0;
            return;
        }
        if (!gastar(VoltajeConfig.get(VoltajeConfig.PRENSA_FE)))
            return;
        trabajando = true;
        if (++progreso < VoltajeConfig.get(VoltajeConfig.PRENSA_TICKS))
            return;
        progreso = 0;
        List<ItemStack> res = r.get().value().rollResults(level.random);
        if (!caben(res))
            return;
        items.extractItem(slot, 1, false);
        guardar(res);
        level.playSound(null, worldPosition, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.12f, 1.5f);
        level.sendParticles(ParticleTypes.CRIT, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5,
                5, 0.25, 0.05, 0.25, 0.05);
        setChanged();
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.PRENSA_TICKS);
    }

    @Override
    protected String nombre() {
        return "Prensa eléctrica";
    }

    @Override
    protected void info(List<Component> tooltip) {
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
    }
}
