package com.voltaje.defensa.vehiculo;

import java.util.List;
import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Un vehículo guardado. Clic derecho en el suelo para ponerlo; agachado y clic derecho en él para recogerlo. */
public class VehiculoItem extends Item implements ObjetoConEnergia {

    private final Supplier<? extends EntityType<? extends VehiculoBlindado>> tipo;
    private final int capacidad;
    private boolean agua = false;
    private final String[] lineas;

    public VehiculoItem(Properties p, Supplier<? extends EntityType<? extends VehiculoBlindado>> tipo, int capacidad, String... lineas) {
        super(p.stacksTo(1));
        this.tipo = tipo;
        this.capacidad = capacidad;
        this.lineas = lineas;
    }

    /** Se puede poner directamente en el agua. */
    public VehiculoItem acuatico() {
        agua = true;
        return this;
    }

    @Override
    public int getCapacidad() {
        return capacidad;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    /** Mirando al agua: solo se pone el submarino. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!agua)
            return InteractionResultHolder.pass(s);
        BlockHitResult hit = getPlayerPOVHitResult(level, p, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK || level.getFluidState(hit.getBlockPos()).isEmpty())
            return InteractionResultHolder.pass(s);
        if (!level.isClientSide)
            poner(level, hit.getLocation().add(0, -1.2, 0), p.getYRot(), s, p);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        return poner(level, ctx.getClickLocation(), ctx.getRotation(), ctx.getItemInHand(), ctx.getPlayer());
    }

    private InteractionResult poner(Level level, Vec3 c, float giro, ItemStack s, @Nullable Player p) {
        VehiculoBlindado v = tipo.get().create(level);
        if (v == null)
            return InteractionResult.FAIL;
        v.moveTo(c.x, c.y + 0.02, c.z, giro, 0);
        // si no cabe justo ahí, un poco más arriba (por si hay hierba o un escalón al lado)
        if (!level.noCollision(v)) {
            v.setPos(c.x, c.y + 1.02, c.z);
            if (!level.noCollision(v)) {
                if (p != null)
                    p.displayClientMessage(Component.literal("Aquí no cabe: necesita más sitio").withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
        }
        v.desdeObjeto(s);
        level.addFreshEntity(v);
        if (p == null || !p.isCreative())
            s.shrink(1);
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
