package com.voltaje.cromo.ciudad;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El aerocoche guardado: cuál es, de qué color y con cuánta batería. */
public class AerococheItem extends Item implements ObjetoConEnergia {

    public AerococheItem(Properties p) {
        super(p.stacksTo(1));
    }

    public static int modelo(ItemStack s) {
        return Mth.clamp(s.getOrDefault(VoltajeComponents.MODO.get(), 0), 0, 2);
    }

    public static DyeColor color(ItemStack s) {
        return s.getOrDefault(DataComponents.BASE_COLOR, DyeColor.WHITE);
    }

    @Override
    public int getCapacidad() {
        return AerococheEntity.CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        Level level = c.getLevel();
        AerococheEntity e = com.voltaje.cromo.CromoRegistro.AEROCOCHE.get().create(level);
        if (e == null)
            return InteractionResult.PASS;
        Vec3 v = c.getClickLocation();
        e.moveTo(v.x, v.y + (c.getClickedFace() == net.minecraft.core.Direction.DOWN ? -2 : 0.05), v.z, c.getRotation(), 0);
        if (!level.noCollision(e)) {
            if (c.getPlayer() != null && !level.isClientSide)
                c.getPlayer().displayClientMessage(Component.literal("Aquí no cabe").withStyle(ChatFormatting.RED), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!level.isClientSide) {
            ItemStack s = c.getItemInHand();
            e.de(modelo(s), color(s));
            e.setEnergia(ObjetoConEnergia.energia(s));
            e.llenar(s.get(DataComponents.CONTAINER));
            if (s.has(DataComponents.CUSTOM_NAME))
                e.setCustomName(s.get(DataComponents.CUSTOM_NAME));
            level.addFreshEntity(e);
            s.consume(1, c.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Component getName(ItemStack s) {
        return Component.translatable(getDescriptionId(s)).append(": " + AerococheEntity.MODELOS[modelo(s)].toLowerCase());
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
        return 0x45E0FF;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        t.add(Component.literal(modelo(s) == 0 ? "Dos plazas, el más rápido" : modelo(s) == 1 ? "Cuatro plazas" : "Dos plazas y un maletero de 27 huecos").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Espacio sube y la tecla de correr baja").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Con un tinte cambia de color. Golpéalo para recogerlo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
