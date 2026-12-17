package com.voltaje.autocrafteo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Autocrafteo eléctrico. Huecos 0-8: ingredientes (los meten tubos y embudos). 9-17: la receta (uno de
 * cada, como en una mesa de crafteo). 18: el resultado. Fabrica solo mientras tenga los ingredientes.
 */
public class AutocrafteoBlockEntity extends MaquinaGranja {

    public static final int INGREDIENTES = 0, RECETA = 9, RESULTADO = 18;
    private int timer = 0;
    private ItemStack vistaPrevia = ItemStack.EMPTY;
    private boolean recetaCambiada = true;

    public AutocrafteoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 18, 1);
    }

    @Override
    protected boolean exteriorPuedeMeter(int slot) {
        return slot < RECETA;
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot >= RECETA && slot < RESULTADO ? 1 : 64;
    }

    @Override
    protected void alCambiarHueco(int slot) {
        if (slot >= RECETA && slot < RESULTADO)
            recetaCambiada = true;
    }

    private CraftingInput entradaReceta() {
        List<ItemStack> l = new ArrayList<>(9);
        for (int i = 0; i < 9; i++)
            l.add(items.getStackInSlot(RECETA + i).copyWithCount(1));
        return CraftingInput.of(3, 3, l);
    }

    private Optional<RecipeHolder<CraftingRecipe>> receta(ServerLevel level, CraftingInput in) {
        if (in.isEmpty())
            return Optional.empty();
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, in, level);
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (recetaCambiada) {
            recetaCambiada = false;
            CraftingInput in = entradaReceta();
            vistaPrevia = receta(level, in).map(r -> r.value().assemble(in, level.registryAccess())).orElse(ItemStack.EMPTY);
        }
        if (++timer < VoltajeConfig.get(VoltajeConfig.AUTOCRAFTEO_TICKS))
            return;
        timer = 0;
        trabajando = intentar(level);
    }

    private boolean intentar(ServerLevel level) {
        if (vistaPrevia.isEmpty())
            return false;
        int fe = VoltajeConfig.get(VoltajeConfig.AUTOCRAFTEO_FE);
        if (!tieneEnergia(fe))
            return false;
        ItemStack salida = items.getStackInSlot(RESULTADO);
        if (!salida.isEmpty() && (!ItemStack.isSameItemSameComponents(salida, vistaPrevia)
                || salida.getCount() + vistaPrevia.getCount() > salida.getMaxStackSize()))
            return false;
        // ¿Hay ingredientes para cada hueco de la receta?
        int[] usar = new int[9];
        int[] quedan = new int[9];
        for (int i = 0; i < 9; i++)
            quedan[i] = items.getStackInSlot(INGREDIENTES + i).getCount();
        List<ItemStack> reales = new ArrayList<>(9);
        for (int r = 0; r < 9; r++) {
            ItemStack patron = items.getStackInSlot(RECETA + r);
            if (patron.isEmpty()) {
                reales.add(ItemStack.EMPTY);
                continue;
            }
            int encontrado = -1;
            for (int i = 0; i < 9; i++) {
                ItemStack s = items.getStackInSlot(INGREDIENTES + i);
                if (quedan[i] > 0 && ItemStack.isSameItemSameComponents(s, patron)) {
                    encontrado = i;
                    break;
                }
            }
            if (encontrado < 0)
                return false;
            quedan[encontrado]--;
            usar[encontrado]++;
            reales.add(items.getStackInSlot(INGREDIENTES + encontrado).copyWithCount(1));
        }
        CraftingInput in = CraftingInput.of(3, 3, reales);
        Optional<RecipeHolder<CraftingRecipe>> receta = receta(level, in);
        if (receta.isEmpty())
            return false;
        ItemStack hecho = receta.get().value().assemble(in, level.registryAccess());
        if (hecho.isEmpty())
            return false;
        NonNullList<ItemStack> sobras = receta.get().value().getRemainingItems(in);
        gastar(fe);
        for (int i = 0; i < 9; i++)
            if (usar[i] > 0)
                items.extractItem(INGREDIENTES + i, usar[i], false);
        ItemStack resto = items.insertItem(RESULTADO, hecho, false);
        if (!resto.isEmpty())
            guardar(resto);
        // Lo que sobra (cubos vacíos...) vuelve a los ingredientes
        for (ItemStack s : sobras) {
            ItemStack r2 = s;
            for (int i = 0; i < 9 && !r2.isEmpty(); i++)
                r2 = items.insertItem(INGREDIENTES + i, r2, false);
            if (!r2.isEmpty())
                Block.popResource(level, worldPosition.above(), r2);
        }
        return true;
    }

    @Override
    protected String nombre() {
        return "Autocrafteo eléctrico";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (vistaPrevia.isEmpty())
            tooltip.add(Component.literal("    Sin receta (ponla en los huecos de la izquierda)").withStyle(ChatFormatting.DARK_GRAY));
        else
            tooltip.add(Component.literal("    Fabrica: ").withStyle(ChatFormatting.GRAY)
                    .append(vistaPrevia.getHoverName().copy().withStyle(ChatFormatting.AQUA)));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket && !vistaPrevia.isEmpty())
            tag.put("Fabrica", vistaPrevia.save(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            vistaPrevia = tag.contains("Fabrica") ? ItemStack.parseOptional(registries, tag.getCompound("Fabrica")) : ItemStack.EMPTY;
        else
            recetaCambiada = true;
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }
}
