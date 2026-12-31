package com.voltaje.cocina.carta;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.LogrosCocina;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Un plato hecho. Cuanto mejor te ha salido, más dura lo que hace. */
public class PlatoItem extends Item {

    public final Plato plato;

    public PlatoItem(Properties p, Plato plato) {
        super(p);
        this.plato = plato;
    }

    /** De 1 (pasable) a 3 (perfecto). */
    public static int estrellas(ItemStack s) {
        return Math.clamp(s.getOrDefault(CocinaRegistro.ESTRELLAS.get(), 2), 1, 3);
    }

    public static void estrellas(ItemStack s, int n) {
        s.set(CocinaRegistro.ESTRELLAS.get(), Math.clamp(n, 1, 3));
    }

    public static float dura(int estrellas) {
        return estrellas >= 3 ? 1.5f : estrellas == 2 ? 1 : 0.5f;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack s, Level l, LivingEntity e) {
        int n = estrellas(s);
        if (!l.isClientSide) {
            if (plato == Plato.ENSALADA)
                for (MobEffectInstance m : new ArrayList<>(e.getActiveEffects()))
                    if (m.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                        e.removeEffect(m.getEffect());
            // o gigante o diminuto: los dos a la vez no
            if (plato == Plato.HAMBURGUESA)
                e.removeEffect(com.voltaje.cocina.efecto.Efectos.DIMINUTO);
            if (plato == Plato.MACARONS)
                e.removeEffect(com.voltaje.cocina.efecto.Efectos.GIGANTE);
            plato.efecto.accept((ef, seg, nivel) -> e.addEffect(new MobEffectInstance(ef, Math.round(seg * 20 * dura(n)), nivel, false, false, true)));
            if (e instanceof ServerPlayer p)
                LogrosCocina.comido(p, plato);
        }
        return super.finishUsingItem(s, l, e);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        int n = estrellas(s);
        t.add(Component.literal("★".repeat(n) + "☆".repeat(3 - n)).withStyle(ChatFormatting.GOLD).append(Component.literal(n == 3 ? "  Perfecto" : n == 2 ? "  Bien hecho" : "  Pasable").withStyle(ChatFormatting.GRAY)));
        t.add(Component.literal(plato.hace).withStyle(ChatFormatting.GRAY));
        plato.efecto.accept((ef, seg, nivel) -> t.add(linea(ef, Math.round(seg * dura(n)), nivel)));
        t.add(Component.literal("Un cliente paga " + plato.vale(n) + " esmeraldas").withStyle(ChatFormatting.GREEN));
    }

    private static MutableComponent linea(Holder<MobEffect> ef, int seg, int nivel) {
        return Component.literal(" ").append(Component.translatable(ef.value().getDescriptionId())).append(nivel > 0 ? " " + (nivel + 1) : "").append(String.format(" (%d:%02d)", seg / 60, seg % 60)).withStyle(ChatFormatting.BLUE);
    }
}
