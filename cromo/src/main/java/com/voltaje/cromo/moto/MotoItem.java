package com.voltaje.cromo.moto;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.vehiculo.Mejorable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** La moto guardada, con su batería y su color. */
public class MotoItem extends Item implements ObjetoConEnergia {

    public MotoItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static DyeColor color(ItemStack s) {
        return s.getOrDefault(DataComponents.BASE_COLOR, DyeColor.MAGENTA);
    }

    @Override
    public int getCapacidad() {
        return MotoEntity.CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide) {
            ItemStack s = ctx.getItemInHand();
            MotoEntity m = MotoEntity.poner(level, ctx.getClickedPos().relative(ctx.getClickedFace()), ctx.getRotation());
            m.mejoras(Mejorable.de(s));
            m.setEnergia(ObjetoConEnergia.energia(s));
            m.setColor(color(s));
            if (s.has(DataComponents.CUSTOM_NAME))
                m.setCustomName(s.get(DataComponents.CUSTOM_NAME));
            level.addFreshEntity(m);
            s.consume(1, ctx.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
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
        return MotoEntity.neon(color(s));
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        Mejorable.ayuda(s, t);
        t.add(Component.literal("Clic derecho en el suelo para ponerla y otra vez para subirte").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Espacio: turbo, y deja un muro de luz que corta a los enemigos").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Con un tinte cambia de color. Golpéala para recogerla").withStyle(ChatFormatting.DARK_GRAY));
    }
}
