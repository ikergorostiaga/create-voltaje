package com.voltaje.heroe.traje;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Un traje plegado en su maleta: con clic derecho se abre y se monta encima, pieza a pieza. Aquí dentro van su batería, su chapa, sus colores y sus módulos. */
public class TrajeItem extends Item implements ObjetoConEnergia {

    public final Modelo modelo;

    public TrajeItem(Properties p, Modelo modelo) {
        super(p.stacksTo(1));
        this.modelo = modelo;
    }

    // ------------------------------------------------------------------ lo que lleva guardado

    @Nullable
    public static Modelo modelo(ItemStack s) {
        return s.getItem() instanceof TrajeItem t ? t.modelo : null;
    }

    public static int chapa(ItemStack s) {
        Modelo m = modelo(s);
        return m == null ? 0 : s.getOrDefault(HeroeRegistro.CHAPA.get(), m.chapa);
    }

    public static void chapa(ItemStack s, int n) {
        Modelo m = modelo(s);
        if (m != null)
            s.set(HeroeRegistro.CHAPA.get(), Math.clamp(n, 0, m.chapa));
    }

    /** 0 el principal, 1 el secundario y 2 la luz. */
    public static int color(ItemStack s, int cual) {
        Modelo m = modelo(s);
        if (m == null)
            return 0xFFFFFF;
        return s.getOrDefault(HeroeRegistro.COLORES.get(cual).get(), cual == 0 ? m.principal : cual == 1 ? m.secundario : m.luz);
    }

    public static void color(ItemStack s, int cual, int rgb) {
        s.set(HeroeRegistro.COLORES.get(cual).get(), rgb & 0xFFFFFF);
    }

    public static boolean tiene(ItemStack s, Modulo m) {
        return (s.getOrDefault(HeroeRegistro.MODULOS.get(), 0) & m.bit()) != 0;
    }

    public static void poner(ItemStack s, Modulo m, boolean si) {
        int hay = s.getOrDefault(HeroeRegistro.MODULOS.get(), 0);
        s.set(HeroeRegistro.MODULOS.get(), si ? hay | m.bit() : hay & ~m.bit());
    }

    public static int cuantos(ItemStack s) {
        return Integer.bitCount(s.getOrDefault(HeroeRegistro.MODULOS.get(), 0));
    }

    /** Recién hecho: con la batería llena y la chapa nueva. */
    public ItemStack lleno() {
        ItemStack s = new ItemStack(this);
        ObjetoConEnergia.setEnergia(s, modelo.capacidad);
        return s;
    }

    // ------------------------------------------------------------------ el objeto

    @Override
    public int getCapacidad() {
        return modelo.capacidad;
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (p.isPassenger())
            return InteractionResultHolder.pass(s);
        if (p instanceof ServerPlayer sp) {
            if (Puesto.si(p) != null && Puesto.si(p).lleva()) {
                sp.displayClientMessage(Component.literal("Ya llevas un traje puesto").withStyle(ChatFormatting.YELLOW), true);
                return InteractionResultHolder.fail(s);
            }
            if (chapa(s) <= 0) {
                sp.displayClientMessage(Component.literal("Está destrozado. Arréglalo en una Plataforma de montaje").withStyle(ChatFormatting.RED), true);
                return InteractionResultHolder.fail(s);
            }
            Puesto.de(p).poner(sp, s.copy(), Puesto.MALETA, null);
            p.setItemInHand(mano, ItemStack.EMPTY);
            return InteractionResultHolder.consume(ItemStack.EMPTY);
        }
        return InteractionResultHolder.consume(s);
    }

    @Override
    public boolean isBarVisible(ItemStack s) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return barWidth(s);
    }

    @Override
    public int getBarColor(ItemStack s) {
        return barColor(s);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        energyTooltip(s, t);
        int ch = chapa(s);
        t.add(Component.literal("Chapa: " + ch + " / " + modelo.chapa).withStyle(ch <= 0 ? ChatFormatting.RED : ch < modelo.chapa / 3 ? ChatFormatting.GOLD : ChatFormatting.GRAY));
        for (Modulo m : Modulo.TODOS)
            if (tiene(s, m))
                t.add(Component.literal("+ " + m.nombre).withStyle(ChatFormatting.AQUA));
        t.add(Component.literal(modelo.cuenta).withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Clic derecho para ponértelo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
