package com.voltaje.cromo.ciudad;

import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Los objetos de la ciudad: el dinero, el teléfono, lo que se come por la calle y el aerocoche. */
public final class CiudadItems {

    public static final ItemEntry<TelefonoItem> TELEFONO = VoltajeCromo.REGISTRATE.item("telefono", TelefonoItem::new).register();
    public static final ItemEntry<Item> CREDITO = VoltajeCromo.REGISTRATE.item("credito", Item::new).register();
    public static final ItemEntry<AerococheItem> AEROCOCHE = VoltajeCromo.REGISTRATE.item("aerocoche", AerococheItem::new).register();
    public static final ItemEntry<ParaguasItem> PARAGUAS = VoltajeCromo.REGISTRATE.item("paraguas_neon", ParaguasItem::new).register();
    public static final ItemEntry<Item> FIDEOS = VoltajeCromo.REGISTRATE.item("fideos_neon", Item::new).properties(p -> p.stacksTo(16).food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.8f)
            .usingConvertsTo(Items.BOWL).effect(() -> new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 45), 1).effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 20 * 6), 1).build())).register();
    public static final ItemEntry<RefrescoItem> REFRESCO = VoltajeCromo.REGISTRATE.item("refresco", RefrescoItem::new).properties(p -> p.stacksTo(16).food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2f)
            .alwaysEdible().fast().effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 40, 1), 1).effect(() -> new MobEffectInstance(MobEffects.DIG_SPEED, 20 * 40), 1).build())).register();
    public static final ItemEntry<Item> PAQUETE = VoltajeCromo.REGISTRATE.item("paquete", Item::new).properties(p -> p.stacksTo(1)).register();
    public static final ItemEntry<Item> CHIP_DATOS = VoltajeCromo.REGISTRATE.item("chip_datos", Item::new).properties(p -> p.stacksTo(16)).register();

    private CiudadItems() {
    }

    public static ItemStack coche(int modelo, DyeColor color, int energia) {
        ItemStack s = AEROCOCHE.asStack();
        s.set(com.voltaje.VoltajeComponents.MODO.get(), modelo);
        s.set(DataComponents.BASE_COLOR, color);
        ObjetoConEnergia.setEnergia(s, energia);
        return s;
    }

    /** Los créditos que lleva encima. */
    public static int cuenta(Player p) {
        int n = 0;
        for (ItemStack s : p.getInventory().items)
            if (s.is(CREDITO.get()))
                n += s.getCount();
        return n + (p.getOffhandItem().is(CREDITO.get()) ? p.getOffhandItem().getCount() : 0);
    }

    /** Le quita esos créditos. Si no le llegan, no le quita nada y dice que no. */
    public static boolean pagar(Player p, int cuantos) {
        if (p.isCreative())
            return true;
        if (cuenta(p) < cuantos)
            return false;
        p.getInventory().clearOrCountMatchingItems(s -> s.is(CREDITO.get()), cuantos, p.inventoryMenu.getCraftSlots());
        return true;
    }

    /** Lo mismo, y si no le llegan los créditos tira de esmeraldas (y le da la vuelta). */
    public static boolean pagarComoSea(Player p, int cuantos) {
        if (pagar(p, cuantos))
            return true;
        int hay = cuenta(p), hacen = (cuantos - hay + com.voltaje.cromo.ciudad.bloque.CajeroBlock.CAMBIO - 1) / com.voltaje.cromo.ciudad.bloque.CajeroBlock.CAMBIO;
        if (p.getInventory().countItem(Items.EMERALD) < hacen)
            return false;
        p.getInventory().clearOrCountMatchingItems(s -> s.is(Items.EMERALD), hacen, p.inventoryMenu.getCraftSlots());
        dar(p, CREDITO.get(), hacen * com.voltaje.cromo.ciudad.bloque.CajeroBlock.CAMBIO);
        return pagar(p, cuantos);
    }

    public static void dar(Player p, Item i, int cuantos) {
        for (int n = cuantos; n > 0;) {
            int k = Math.min(n, i.getDefaultMaxStackSize());
            n -= k;
            dar(p, new ItemStack(i, k));
        }
    }

    public static void dar(Player p, ItemStack s) {
        if (!p.getInventory().add(s) && !s.isEmpty())
            p.drop(s, false);
    }

    public static void register() {
    }
}
