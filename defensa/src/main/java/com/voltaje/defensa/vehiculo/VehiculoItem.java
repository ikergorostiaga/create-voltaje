package com.voltaje.defensa.vehiculo;

import java.util.List;
import java.util.function.Supplier;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El mecha o el tanque guardado. Clic derecho en el suelo para ponerlo; agachado y clic derecho en él para recogerlo. */
public class VehiculoItem extends Item implements ObjetoConEnergia {

    private final Supplier<? extends EntityType<? extends VehiculoBlindado>> tipo;
    private final int capacidad;
    private final String[] lineas;

    public VehiculoItem(Properties p, Supplier<? extends EntityType<? extends VehiculoBlindado>> tipo, int capacidad, String... lineas) {
        super(p.stacksTo(1));
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.lineas = lineas;
    }

    @Override
    public int getCapacidad() {
        return capacidad;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        VehiculoBlindado v = tipo.get().create(level);
        if (v == null)
            return InteractionResult.FAIL;
        Vec3 c = ctx.getClickLocation();
        v.moveTo(c.x, c.y + 0.02, c.z, ctx.getRotation(), 0);
        // si no cabe justo ahí, un poco más arriba (por si hay hierba o un escalón al lado)
        if (!level.noCollision(v)) {
            v.setPos(c.x, c.y + 1.02, c.z);
            if (!level.noCollision(v)) {
                if (ctx.getPlayer() != null)
                    ctx.getPlayer().displayClientMessage(Component.literal("Aquí no cabe: necesita más sitio").withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
        }
        v.desdeObjeto(ctx.getItemInHand());
        level.addFreshEntity(v);
        if (ctx.getPlayer() == null || !ctx.getPlayer().isCreative())
            ctx.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return barWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return barColor(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        CustomData d = stack.get(DataComponents.CUSTOM_DATA);
        if (d != null) {
            var t = d.copyTag();
            tooltip.add(Component.literal("Blindaje: " + t.getInt("Vida") + "   Balas: " + t.getInt("Balas") + "   Munición pesada: " + t.getInt("Pesada"))
                    .withStyle(ChatFormatting.GRAY));
        }
        for (String l : lineas)
            tooltip.add(Component.literal(l).withStyle(ChatFormatting.DARK_GRAY));
    }
}
