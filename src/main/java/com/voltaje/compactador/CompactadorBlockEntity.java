package com.voltaje.compactador;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compactador: pasa solo 9 lingotes a un bloque, 9 pepitas a un lingote, 9 trigos a una bala de heno... (modo
 * compactar) o al revés (modo separar). Solo usa las recetas que se pueden deshacer, para no gastar cosas en crafteos
 * raros. Lo que no se puede compactar (o separar) pasa tal cual a la salida.
 * Huecos: 0-8 lo que entra, 9-17 lo que sale.
 */
public class CompactadorBlockEntity extends MaquinaGranja {

    /** Recetas ya buscadas (para no buscar cada vez): objeto -> resultado (vacío si no hay). */
    private static final Map<Item, Optional<ItemStack>> COMPACTAR = new HashMap<>(), SEPARAR = new HashMap<>();
    private static Object gestorCache = null;

    private boolean separar = false;
    private int timer = 0;

    public CompactadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 9, 9);
    }

    private static ItemStack craftear(Level level, ItemStack s, int n) {
        NonNullList<ItemStack> l = NonNullList.withSize(n == 9 ? 9 : 1, ItemStack.EMPTY);
        for (int i = 0; i < l.size(); i++)
            l.set(i, s.copyWithCount(1));
        CraftingInput in = n == 9 ? CraftingInput.of(3, 3, l) : CraftingInput.of(1, 1, l);
        return level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, in, level)
                .map(r -> r.value().assemble(in, level.registryAccess())).orElse(ItemStack.EMPTY);
    }

    private static void revisarCache(Level level) {
        if (gestorCache != level.getRecipeManager()) {
            gestorCache = level.getRecipeManager();
            COMPACTAR.clear();
            SEPARAR.clear();
        }
    }

    /** 9 de ese objeto -> 1 de algo que se vuelve a separar en esos 9. */
    public static Optional<ItemStack> compactar(Level level, ItemStack s) {
        revisarCache(level);
        if (s.isComponentsPatchEmpty())
            return COMPACTAR.computeIfAbsent(s.getItem(), it -> buscarCompactar(level, s));
        return Optional.empty();
    }

    private static Optional<ItemStack> buscarCompactar(Level level, ItemStack s) {
        ItemStack r = craftear(level, s, 9);
        if (r.isEmpty() || r.getCount() != 1)
            return Optional.empty();
        ItemStack vuelta = craftear(level, r, 1);
        return vuelta.is(s.getItem()) && vuelta.getCount() == 9 ? Optional.of(r) : Optional.empty();
    }

    /** 1 de ese objeto -> 9 de algo que se vuelve a compactar en ese. */
    public static Optional<ItemStack> separar(Level level, ItemStack s) {
        revisarCache(level);
        if (s.isComponentsPatchEmpty())
            return SEPARAR.computeIfAbsent(s.getItem(), it -> buscarSeparar(level, s));
        return Optional.empty();
    }

    private static Optional<ItemStack> buscarSeparar(Level level, ItemStack s) {
        ItemStack r = craftear(level, s, 1);
        if (r.isEmpty() || r.getCount() != 9)
            return Optional.empty();
        ItemStack vuelta = craftear(level, r.copyWithCount(1), 9);
        return vuelta.is(s.getItem()) && vuelta.getCount() == 1 ? Optional.of(r) : Optional.empty();
    }

    private boolean cabe(ItemStack s) {
        ItemStack resto = s.copy();
        for (int k = entradas; k < entradas + salidas && !resto.isEmpty(); k++)
            resto = items.insertItem(k, resto, true);
        return resto.isEmpty();
    }

    private int cuantos(Item it) {
        int n = 0;
        for (int k = 0; k < entradas; k++) {
            ItemStack s = items.getStackInSlot(k);
            if (s.is(it) && s.isComponentsPatchEmpty())
                n += s.getCount();
        }
        return n;
    }

    private void quitar(Item it, int n) {
        for (int k = 0; k < entradas && n > 0; k++) {
            ItemStack s = items.getStackInSlot(k);
            if (s.is(it) && s.isComponentsPatchEmpty())
                n -= items.extractItem(k, n, false).getCount();
        }
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (++timer < VoltajeConfig.get(VoltajeConfig.COMPACTADOR_TICKS))
            return;
        timer = 0;
        trabajando = false;
        for (int k = 0; k < entradas; k++) {
            ItemStack s = items.getStackInSlot(k);
            if (s.isEmpty())
                continue;
            Optional<ItemStack> r = separar ? separar(level, s) : compactar(level, s);
            if (r.isEmpty()) {
                // No tiene receta: pasa tal cual
                ItemStack resto = s.copy();
                for (int o = entradas; o < entradas + salidas && !resto.isEmpty(); o++)
                    resto = items.insertItem(o, resto, false);
                items.setStackInSlot(k, resto);
                continue;
            }
            int hace = separar ? 1 : 9;
            if (cuantos(s.getItem()) < hace || !cabe(r.get()))
                continue;
            if (!gastar(VoltajeConfig.get(VoltajeConfig.COMPACTADOR_FE)))
                return;
            quitar(s.getItem(), hace);
            guardar(r.get().copy());
            trabajando = true;
            level.playSound(null, worldPosition, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.25f, 1.4f);
            setChanged();
            return;
        }
    }

    @Override
    public void botonGui(Player player, int id) {
        separar = !separar;
        setChanged();
        sendData();
    }

    @Override
    public int getExtraGui(int i) {
        return separar ? 1 : 0;
    }

    @Override
    protected String nombre() {
        return "Compactador";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal(separar ? "    Modo: separar (1 → 9)" : "    Modo: compactar (9 → 1)").withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Separar", separar);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        separar = tag.getBoolean("Separar");
    }
}
