package com.voltaje.comedero;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.mochila.MochilaItem;
import com.voltaje.mochila.MochilaMenu;

import net.minecraft.core.NonNullList;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * El módulo comedero del casco: cuando tienes hambre, te da de comer lo que mejor encaje sin desperdiciar (primero de
 * las mochilas, luego del inventario). No come cosas que hacen daño (carne podrida, ojos de araña...), ni manzanas de
 * oro, ni frutas coral, ni estofados sospechosos.
 */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class ComederoEventos {

    /** Dónde está la comida elegida: en una mochila (hueco de la mochila) o en el inventario. */
    private record Sitio(int huecoInv, int huecoMochila, int nutricion) {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide || p.tickCount % 40 != 0)
            return;
        ItemStack casco = p.getItemBySlot(EquipmentSlot.HEAD);
        if (!ModuloComederoItem.tiene(casco))
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.COMEDERO_FE);
        if (!p.isCreative() && ObjetoConEnergia.energia(casco) < fe)
            return;
        int nivel = p.getFoodData().getFoodLevel();
        int hambre = 20 - nivel;
        if (hambre <= 0)
            return;
        boolean urgente = nivel <= 6;
        Inventory inv = p.getInventory();

        Sitio mejor = null;
        // Primero en las mochilas
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!(s.getItem() instanceof MochilaItem m))
                continue;
            if (p.containerMenu instanceof MochilaMenu mm && mm.esDe(s))
                continue;
            NonNullList<ItemStack> l = m.contenido(s);
            for (int j = 0; j < l.size(); j++)
                mejor = elegir(mejor, l.get(j), p, i, j, hambre, urgente);
        }
        // Luego en el inventario
        if (mejor == null)
            for (int i = 0; i < inv.getContainerSize(); i++)
                mejor = elegir(mejor, inv.getItem(i), p, i, -1, hambre, urgente);
        if (mejor == null)
            return;

        ItemStack uno;
        ItemStack mochila = null;
        NonNullList<ItemStack> contenido = null;
        if (mejor.huecoMochila() >= 0) {
            mochila = inv.getItem(mejor.huecoInv());
            contenido = ((MochilaItem) mochila.getItem()).contenido(mochila);
            uno = contenido.get(mejor.huecoMochila()).split(1);
        } else {
            uno = inv.getItem(mejor.huecoInv()).split(1);
        }
        ItemStack resto = uno.finishUsingItem(p.level(), p);
        if (mochila != null) {
            if (!resto.isEmpty() && contenido.get(mejor.huecoMochila()).isEmpty()) {
                contenido.set(mejor.huecoMochila(), resto);
                resto = ItemStack.EMPTY;
            }
            MochilaItem.guardar(mochila, contenido);
        }
        if (!resto.isEmpty() && !inv.add(resto))
            p.drop(resto, false);
        if (!p.isCreative())
            ObjetoConEnergia.setEnergia(casco, Math.max(0, ObjetoConEnergia.energia(casco) - fe));
    }

    private static Sitio elegir(Sitio mejor, ItemStack s, Player p, int huecoInv, int huecoMochila, int hambre, boolean urgente) {
        if (s.isEmpty())
            return mejor;
        FoodProperties fp = s.getFoodProperties(p);
        if (fp == null || fp.canAlwaysEat() || s.is(Items.SUSPICIOUS_STEW) || s.is(Items.CHORUS_FRUIT))
            return mejor;
        for (FoodProperties.PossibleEffect e : fp.effects())
            if (e.effect().getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                return mejor;
        int n = fp.nutrition();
        if (n <= 0)
            return mejor;
        if (n > hambre && !urgente)
            return mejor; // se desperdiciaría: espera a tener más hambre
        if (mejor == null)
            return new Sitio(huecoInv, huecoMochila, n);
        // Lo que más llena sin pasarse; si es urgente y todo se pasa, lo que menos se pase
        boolean cabeNueva = n <= hambre, cabeMejor = mejor.nutricion() <= hambre;
        if (cabeNueva != cabeMejor)
            return cabeNueva ? new Sitio(huecoInv, huecoMochila, n) : mejor;
        if (cabeNueva ? n > mejor.nutricion() : n < mejor.nutricion())
            return new Sitio(huecoInv, huecoMochila, n);
        return mejor;
    }
}
