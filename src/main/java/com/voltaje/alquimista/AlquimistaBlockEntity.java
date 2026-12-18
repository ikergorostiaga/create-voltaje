package com.voltaje.alquimista;

import java.util.List;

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
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Alquimista eléctrico: hace pociones solo, de tres en tres. Arriba van hasta cuatro ingredientes que se echan en
 * orden, de izquierda a derecha (por ejemplo: verruga del Nether, polvo de blaze, piedra luminosa y pólvora para
 * una poción arrojadiza de fuerza II). Abajo, los frascos: de agua, pociones, o frascos vacíos que llena solo con
 * el agua de su depósito (entra por tuberías o de una fuente de agua pegada).
 * Huecos: 0-3 ingredientes, 4-6 frascos que se están haciendo, 7-9 pociones terminadas.
 */
public class AlquimistaBlockEntity extends MaquinaGranja {

    public static final int TANQUE = 4000, MB_FRASCO = 250;
    private final FluidTank agua = new FluidTank(TANQUE, f -> f.getFluid().is(FluidTags.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    /** Por qué ingrediente va (0-3; 4 = terminado) y cuánto lleva del paso actual. */
    private int paso = 0, progreso = 0;
    /** Ticks esperando a que lleguen más frascos antes de empezar con los que haya. */
    private int espera = 0;

    public AlquimistaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 7, 3);
    }

    public IFluidHandler getFluidHandler() {
        return agua;
    }

    private static boolean esFrasco(ItemStack s) {
        return s.is(Items.GLASS_BOTTLE) || s.is(Items.POTION) || s.is(Items.SPLASH_POTION) || s.is(Items.LINGERING_POTION);
    }

    private PotionBrewing alquimia() {
        return level.potionBrewing();
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        if (slot < 4)
            return level == null || alquimia().isIngredient(stack);
        // Los frascos solo entran antes de empezar una tanda
        return esFrasco(stack) && paso == 0 && progreso == 0;
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot >= 4 ? 1 : 64;
    }

    @Override
    protected void alCambiarHueco(int slot) {
        if (slot >= 4 && slot < 7)
            espera = 0;
    }

    private boolean tandaVacia() {
        for (int i = 4; i < 7; i++)
            if (!items.getStackInSlot(i).isEmpty())
                return false;
        return true;
    }

    private boolean tandaLlena() {
        for (int i = 4; i < 7; i++)
            if (items.getStackInSlot(i).isEmpty())
                return false;
        return true;
    }

    private boolean hayMezcla(ItemStack ing) {
        for (int i = 4; i < 7; i++) {
            ItemStack b = items.getStackInSlot(i);
            if (!b.isEmpty() && alquimia().hasMix(b, ing))
                return true;
        }
        return false;
    }

    private boolean ingredienteDespues(int desde) {
        for (int i = desde + 1; i < 4; i++)
            if (!items.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        // Agua gratis de una fuente pegada
        if (agua.getSpace() > 0 && level.getGameTime() % 10 == 0)
            for (Direction d : Direction.values())
                if (level.getFluidState(worldPosition.relative(d)).isSourceOfType(Fluids.WATER)) {
                    agua.fill(new FluidStack(Fluids.WATER, 250), IFluidHandler.FluidAction.EXECUTE);
                    break;
                }
        trabajando = false;
        if (tandaVacia()) {
            paso = 0;
            progreso = 0;
            return;
        }
        if (paso == 0 && progreso == 0) {
            // Llenar de agua los frascos vacíos
            for (int i = 4; i < 7; i++)
                if (items.getStackInSlot(i).is(Items.GLASS_BOTTLE)) {
                    if (agua.getFluidAmount() < MB_FRASCO)
                        return;
                    agua.drain(MB_FRASCO, IFluidHandler.FluidAction.EXECUTE);
                    items.setStackInSlot(i, PotionContents.createItemStack(Items.POTION, Potions.WATER));
                    level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.4f, 1f);
                }
            // Espera un poco a que lleguen los tres frascos
            if (!tandaLlena() && ++espera < 40)
                return;
        }
        // Buscar el siguiente ingrediente que sirva
        while (paso < 4) {
            ItemStack ing = items.getStackInSlot(paso);
            if (ing.isEmpty()) {
                if (ingredienteDespues(paso))
                    return; // falta este ingrediente: esperar a que lo pongan
                paso = 4;
                break;
            }
            if (hayMezcla(ing))
                break;
            paso++;
            progreso = 0;
        }
        if (paso >= 4) {
            // Terminado: a la salida
            for (int i = 4; i < 7; i++) {
                ItemStack b = items.getStackInSlot(i);
                if (b.isEmpty())
                    continue;
                ItemStack resto = meterEnSalidas(b);
                items.setStackInSlot(i, resto);
                if (!resto.isEmpty())
                    return;
            }
            paso = 0;
            progreso = 0;
            espera = 0;
            return;
        }
        if (!gastar(VoltajeConfig.get(VoltajeConfig.ALQUIMISTA_FE)))
            return;
        trabajando = true;
        if (level.getGameTime() % 6 == 0)
            level.sendParticles(ParticleTypes.EFFECT, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5,
                    1, 0.2, 0.05, 0.2, 0.02);
        if (++progreso < Math.max(1, VoltajeConfig.get(VoltajeConfig.ALQUIMISTA_TICKS)))
            return;
        progreso = 0;
        ItemStack ing = items.getStackInSlot(paso);
        for (int i = 4; i < 7; i++) {
            ItemStack b = items.getStackInSlot(i);
            if (!b.isEmpty() && alquimia().hasMix(b, ing))
                items.setStackInSlot(i, alquimia().mix(ing, b));
        }
        ItemStack resto = ing.getCraftingRemainingItem();
        items.extractItem(paso, 1, false);
        if (!resto.isEmpty())
            guardar(resto);
        level.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6f, 1f);
        paso++;
    }

    @Override
    public int getProgresoGui() {
        return paso >= 4 ? 0 : (paso * 1000 + (int) ((long) progreso * 1000 / Math.max(1, VoltajeConfig.get(VoltajeConfig.ALQUIMISTA_TICKS)))) / 4;
    }

    @Override
    public int getProgresoMaxGui() {
        return 1000;
    }

    /** En la pantalla: por qué ingrediente va. */
    @Override
    public int getExtraGui(int i) {
        return i == 0 ? paso : 0;
    }

    @Override
    public int getTanqueGui() {
        return agua.getFluidAmount() * 1000 / TANQUE;
    }

    @Override
    protected String nombre() {
        return "Alquimista eléctrico";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Agua: " + agua.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.BLUE));
        if (!tandaVacia() && paso < 4)
            tooltip.add(Component.literal("    Echando el ingrediente " + (paso + 1)).withStyle(ChatFormatting.LIGHT_PURPLE));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Paso", paso);
        tag.putInt("Progreso", progreso);
        tag.put("Agua", agua.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        paso = tag.getInt("Paso");
        progreso = tag.getInt("Progreso");
        agua.readFromNBT(registries, tag.getCompound("Agua"));
    }
}
