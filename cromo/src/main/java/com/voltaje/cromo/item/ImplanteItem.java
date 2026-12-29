package com.voltaje.cromo.item;

import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Implante;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Un implante fuera del cuerpo. Se mete en el sillón de operaciones. */
public class ImplanteItem extends Item {

    public final Implante implante;

    public ImplanteItem(Properties properties, Implante implante) {
        super(properties.component(CromoRegistro.CALIDAD.get(), Calidad.COMUN));
        this.implante = implante;
    }

    public static Calidad calidad(ItemStack s) {
        return s.getOrDefault(CromoRegistro.CALIDAD.get(), Calidad.COMUN);
    }

    public static ItemStack con(Implante i, Calidad c) {
        ItemStack s = new ItemStack(i.item());
        s.set(CromoRegistro.CALIDAD.get(), c);
        return s;
    }

    public static ItemStack con(Cuerpo.Puesto p) {
        return con(p.implante, p.calidad);
    }

    @Override
    public Component getName(ItemStack s) {
        return Component.translatable(getDescriptionId(s)).withStyle(st -> st.withColor(calidad(s).color));
    }

    @Override
    public boolean isFoil(ItemStack s) {
        return calidad(s) == Calidad.LEGENDARIO;
    }

    /** En la mano no hace nada: dice dónde se mete. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        if (level.isClientSide)
            p.displayClientMessage(Component.literal("Túmbate en un Sillón de operaciones para ponértelo").withStyle(ChatFormatting.AQUA), true);
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(mano), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        Calidad c = calidad(s);
        t.add(Component.literal(c.nombre + " · " + implante.tipo.nombre).withStyle(st -> st.withColor(c.color)));
        t.add(Component.literal(implante.resumen).withStyle(ChatFormatting.GRAY));
        for (String d : implante.datos(c))
            t.add(Component.literal(" " + d).withStyle(ChatFormatting.DARK_AQUA));
    }
}
