package com.voltaje.feria.carrera;

import java.util.List;

import com.voltaje.feria.FeriaRegistro;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.vehiculo.Mejorable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El bólido guardado, con su color, su dorsal, su batería y sus mejoras. */
public class BolidoItem extends Item implements ObjetoConEnergia {

    public BolidoItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return BolidoEntity.CAPACIDAD;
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
        BolidoEntity b = FeriaRegistro.BOLIDO.get().create(level);
        if (b == null)
            return InteractionResult.FAIL;
        ItemStack s = ctx.getItemInHand();
        Vec3 donde = ctx.getClickedPos().relative(ctx.getClickedFace()).getBottomCenter();
        b.moveTo(donde.x, donde.y, donde.z, ctx.getRotation(), 0);
        b.mejoras(Mejorable.de(s));
        b.setEnergia(ObjetoConEnergia.energia(s));
        b.pintar(s.getOrDefault(FeriaRegistro.COLOR.get(), 14));
        b.dorsal(s.getOrDefault(FeriaRegistro.DORSAL.get(), 1 + level.random.nextInt(99)));
        if (s.has(DataComponents.CUSTOM_NAME))
            b.setCustomName(s.get(DataComponents.CUSTOM_NAME));
        level.addFreshEntity(b);
        level.playSound(null, donde.x, donde.y, donde.z, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 1, 0.9f);
        s.consume(1, ctx.getPlayer());
        return InteractionResult.CONSUME;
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
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        Mejorable.ayuda(s, t);
        t.add(Component.literal("Rapidísimo en el asfalto, y se queda sin agarre en la hierba").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Con un tinte cambia de color, y agachado cambia de número").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Se carga en un Poste de carga. Golpéalo para recogerlo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
