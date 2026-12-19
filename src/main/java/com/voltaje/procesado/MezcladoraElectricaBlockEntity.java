package com.voltaje.procesado;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.mixer.MixingRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Mezcladora eléctrica: hace las recetas de mezcla de Create (latón, aleación de andesita...) con energía, sin
 * rotación y sin quemador: el calor lo pone ella (gastando el doble con calor y el cuádruple con supercalor).
 * Hace las recetas que dan objetos; las que dan líquidos no. Tiene un depósito para un líquido (tuberías o una
 * fuente de agua pegada). Huecos: 0-8 los ingredientes, 9-17 lo hecho.
 */
public class MezcladoraElectricaBlockEntity extends MaquinaGranja {

    public static final int TANQUE = 4000;
    private final FluidTank liquido = new FluidTank(TANQUE) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    private static RecipeManager cacheDe;
    private static List<RecipeHolder<MixingRecipe>> recetas = List.of();

    private RecipeHolder<MixingRecipe> actual;
    private int progreso = 0;
    private int buscarTimer = 0;
    private int liquidoCliente = 0;
    private String liquidoNombre = "";
    private String recetaCliente = "";

    public MezcladoraElectricaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 9, 9);
    }

    public IFluidHandler getFluidHandler() {
        return liquido;
    }

    /** Las recetas de mezcla que sabe hacer (solo dan objetos, como mucho un líquido de ingrediente), las de más ingredientes primero. */
    private static List<RecipeHolder<MixingRecipe>> recetas(Level level) {
        RecipeManager rm = level.getRecipeManager();
        if (rm != cacheDe) {
            RecipeType<MixingRecipe> tipo = AllRecipeTypes.MIXING.getType();
            List<RecipeHolder<MixingRecipe>> l = new ArrayList<>();
            for (RecipeHolder<MixingRecipe> h : rm.getAllRecipesFor(tipo)) {
                MixingRecipe r = h.value();
                if (r.getIngredients().isEmpty() || r.getFluidIngredients().size() > 1 || r.getRollableResults().isEmpty())
                    continue;
                boolean daLiquido = false;
                for (FluidStack f : r.getFluidResults())
                    if (!f.isEmpty())
                        daLiquido = true;
                if (!daLiquido)
                    l.add(h);
            }
            l.sort(Comparator.comparingInt((RecipeHolder<MixingRecipe> h) -> h.value().getIngredients().size()
                    + h.value().getFluidIngredients().size()).reversed());
            recetas = l;
            cacheDe = rm;
        }
        return recetas;
    }

    /** Qué hueco de entrada da cada ingrediente, o null si falta alguno. */
    private int[] casar(MixingRecipe r) {
        int[] usados = new int[entradas];
        List<Ingredient> ings = r.getIngredients();
        int[] de = new int[ings.size()];
        for (int k = 0; k < ings.size(); k++) {
            Ingredient ing = ings.get(k);
            int hueco = -1;
            for (int i = 0; i < entradas; i++) {
                ItemStack s = items.getStackInSlot(i);
                if (s.getCount() > usados[i] && ing.test(s)) {
                    hueco = i;
                    break;
                }
            }
            if (hueco < 0)
                return null;
            usados[hueco]++;
            de[k] = hueco;
        }
        for (SizedFluidIngredient f : r.getFluidIngredients())
            if (!f.test(liquido.getFluid()) || liquido.getFluidAmount() < f.amount())
                return null;
        return de;
    }

    private static int multiplicador(HeatCondition calor) {
        return calor == HeatCondition.SUPERHEATED ? 4 : calor == HeatCondition.HEATED ? 2 : 1;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        // Agua de una fuente pegada, como la hormigonera
        if (level.getGameTime() % 10 == 0 && (liquido.isEmpty() || liquido.getFluid().getFluid().isSame(Fluids.WATER))
                && liquido.getFluidAmount() <= TANQUE - 250)
            for (Direction d : Direction.values())
                if (level.getFluidState(worldPosition.relative(d)).isSourceOfType(Fluids.WATER)) {
                    liquido.fill(new FluidStack(Fluids.WATER, 250), IFluidHandler.FluidAction.EXECUTE);
                    break;
                }
        trabajando = false;
        if (actual == null || casar(actual.value()) == null) {
            progreso = 0;
            actual = null;
            if (--buscarTimer > 0)
                return;
            buscarTimer = 10;
            for (RecipeHolder<MixingRecipe> h : recetas(level))
                if (casar(h.value()) != null) {
                    actual = h;
                    break;
                }
            String n = actual == null ? "" : actual.value().getResultItem(level.registryAccess()).getHoverName().getString();
            if (!n.equals(recetaCliente)) {
                recetaCliente = n;
                sendData();
            }
            if (actual == null)
                return;
        }
        MixingRecipe r = actual.value();
        if (!gastar(VoltajeConfig.get(VoltajeConfig.MEZCLADORA_FE) * multiplicador(r.getRequiredHeat())))
            return;
        trabajando = true;
        if (level.getGameTime() % 5 == 0)
            level.sendParticles(r.getRequiredHeat() == HeatCondition.NONE ? ParticleTypes.BUBBLE_POP : ParticleTypes.FLAME,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5, 2, 0.25, 0.05, 0.25, 0.01);
        if (level.getGameTime() % 25 == 0)
            level.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.2f, 0.7f);
        if (++progreso < Math.max(VoltajeConfig.get(VoltajeConfig.MEZCLADORA_TICKS), r.getProcessingDuration()))
            return;
        progreso = 0;
        int[] de = casar(r);
        if (de == null)
            return;
        List<ItemStack> res = r.rollResults(level.random);
        if (!caben(res))
            return;
        for (int hueco : de)
            items.extractItem(hueco, 1, false);
        for (SizedFluidIngredient f : r.getFluidIngredients())
            liquido.drain(f.amount(), IFluidHandler.FluidAction.EXECUTE);
        guardar(res);
        setChanged();
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return actual == null ? VoltajeConfig.get(VoltajeConfig.MEZCLADORA_TICKS)
                : Math.max(VoltajeConfig.get(VoltajeConfig.MEZCLADORA_TICKS), actual.value().getProcessingDuration());
    }

    @Override
    public int getTanqueGui() {
        return liquido.getFluidAmount() * 1000 / TANQUE;
    }

    @Override
    protected String nombre() {
        return "Mezcladora eléctrica";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (liquidoCliente > 0)
            tooltip.add(Component.literal("    " + liquidoNombre + ": " + liquidoCliente + " / " + TANQUE + " mB").withStyle(ChatFormatting.BLUE));
        if (!recetaCliente.isEmpty())
            tooltip.add(Component.literal("    Haciendo: " + recetaCliente).withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
        tag.put("Liquido", liquido.writeToNBT(registries, new CompoundTag()));
        if (clientPacket) {
            tag.putInt("LiquidoCliente", liquido.getFluidAmount());
            tag.putString("LiquidoNombre", liquido.isEmpty() ? "" : liquido.getFluid().getHoverName().getString());
            tag.putString("Receta", recetaCliente);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
        liquido.readFromNBT(registries, tag.getCompound("Liquido"));
        if (clientPacket) {
            liquidoCliente = tag.getInt("LiquidoCliente");
            liquidoNombre = tag.getString("LiquidoNombre");
            recetaCliente = tag.getString("Receta");
        }
    }
}
