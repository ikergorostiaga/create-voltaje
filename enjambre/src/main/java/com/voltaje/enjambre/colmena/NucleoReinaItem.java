package com.voltaje.enjambre.colmena;

import java.util.List;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Alimento;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.Materia;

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

/** El núcleo de una reina. Al absorberlo se aprende cómo se hace un cuerpo enorme. */
public class NucleoReinaItem extends Item {

    public NucleoReinaItem(Properties p) {
        super(p);
    }

    public static boolean absorber(ServerPlayer p, Cuerpo c) {
        boolean primera = !c.reina;
        c.reina = true;
        Evolucion.recibir(p, c, new Alimento.Da(150, Materia.NETHERITA, 3), 1);
        Evolucion.recibir(p, c, new Alimento.Da(0, Materia.ALEACION, 12), 1);
        Red.efecto(p.serverLevel(), Red.ONDA, p, p.position(), 7, c.color);
        Ataques.sonar(p, EnjambreRegistro.SON_EVOLUCION.get(), 1.3f, 0.6f);
        Cuerpo.decir(p, primera ? "Ahora sabemos lo que ella sabía. En la evolución hay algo nuevo: el titán" : "Otra reina menos. Su masa nos viene bien");
        c.avisar();
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        Cuerpo c = Cuerpo.alien(p);
        if (c == null)
            return InteractionResultHolder.pass(s);
        if (p instanceof ServerPlayer sp && absorber(sp, c))
            s.consume(1, p);
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack s) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.voltaje_enjambre.nucleo_reina").withStyle(ChatFormatting.GRAY));
    }
}
