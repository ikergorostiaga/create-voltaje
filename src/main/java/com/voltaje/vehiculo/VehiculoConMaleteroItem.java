package com.voltaje.vehiculo;

import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** El coche o la avioneta guardados: clic derecho en el suelo para ponerlos. */
public class VehiculoConMaleteroItem extends Item implements ObjetoConEnergia {

    private final Supplier<? extends EntityType<? extends VehiculoConMaletero>> tipo;
    private final IntSupplier capacidad;
    private final String[] ayuda;

    public VehiculoConMaleteroItem(Properties properties, Supplier<? extends EntityType<? extends VehiculoConMaletero>> tipo, IntSupplier capacidad, String... ayuda) {
        super(properties.stacksTo(1));
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.ayuda = ayuda;
    }

    @Override
    public int getCapacidad() {
        return capacidad.getAsInt();
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide) {
            BlockPos p = ctx.getClickedPos().relative(ctx.getClickedFace());
            VehiculoConMaletero e = tipo.get().create(level);
            if (e == null)
                return InteractionResult.FAIL;
            e.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            e.setYRot(ctx.getPlayer() != null ? ctx.getPlayer().getYRot() : 0);
            if (!level.noCollision(e, e.getBoundingBox())) {
                if (ctx.getPlayer() != null)
                    ctx.getPlayer().displayClientMessage(Component.literal("No cabe aquí").withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            if (e instanceof Mejorable m)
                m.mejoras(Mejorable.de(ctx.getItemInHand()));
            e.setEnergia(ObjetoConEnergia.energia(ctx.getItemInHand()));
            e.cargarMaletero(ctx.getItemInHand().get(DataComponents.CONTAINER));
            level.addFreshEntity(e);
            if (ctx.getPlayer() == null || !ctx.getPlayer().isCreative())
                ctx.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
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
        Mejorable.ayuda(stack, tooltip);
        for (String linea : ayuda)
            tooltip.add(Component.literal(linea).withStyle(ChatFormatting.DARK_GRAY));
    }
}
