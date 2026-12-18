package com.voltaje.mochila;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

/** Las mochilas con "recoger" encendido se quedan lo que coges del suelo antes que tu inventario. */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class MochilaEventos {

    @SubscribeEvent
    public static void alRecoger(ItemEntityPickupEvent.Pre event) {
        Player p = event.getPlayer();
        ItemEntity ie = event.getItemEntity();
        if (p.level().isClientSide || ie.hasPickUpDelay() || !ie.isAlive() || p.isSpectator())
            return;
        ItemStack item = ie.getItem();
        if (item.isEmpty() || !item.getItem().canFitInsideContainerItems())
            return;
        int fe = VoltajeConfig.get(VoltajeConfig.MOCHILA_FE_POR_OBJETO);
        Inventory inv = p.getInventory();
        ItemStack resto = item.copy();
        for (int i = 0; i < inv.getContainerSize() && !resto.isEmpty(); i++) {
            ItemStack m = inv.getItem(i);
            if (!(m.getItem() instanceof MochilaItem mi) || MochilaItem.modo(m) == MochilaItem.NADA)
                continue;
            // La que tienes abierta no (se guardaría encima lo de la pantalla)
            if (p.containerMenu instanceof MochilaMenu abierta && abierta.esDe(m))
                continue;
            if (!p.isCreative() && ObjetoConEnergia.energia(m) < fe)
                continue;
            int antes = resto.getCount();
            resto = mi.meter(m, resto, MochilaItem.modo(m) == MochilaItem.LO_QUE_LLEVA);
            if (resto.getCount() < antes && !p.isCreative())
                ObjetoConEnergia.setEnergia(m, ObjetoConEnergia.energia(m) - fe);
        }
        int metidos = item.getCount() - resto.getCount();
        if (metidos <= 0)
            return;
        p.take(ie, metidos);
        p.awardStat(Stats.ITEM_PICKED_UP.get(item.getItem()), metidos);
        if (resto.isEmpty()) {
            ie.discard();
            event.setCanPickup(TriState.FALSE);
        } else {
            ie.setItem(resto);
        }
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f,
                (p.getRandom().nextFloat() - p.getRandom().nextFloat()) * 1.4f + 2f);
    }
}
