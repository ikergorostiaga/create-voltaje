package com.voltaje.espacio.europa;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** El batiscafo guardado. Se pone encima del hielo o en el agua. */
public class BatiscafoItem extends Item implements ObjetoConEnergia {

    public BatiscafoItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return BatiscafoEntity.CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        BlockHitResult r = getPlayerPOVHitResult(level, p, ClipContext.Fluid.ANY);
        if (r.getType() != HitResult.Type.BLOCK)
            return InteractionResultHolder.pass(s);
        if (level.isClientSide)
            return InteractionResultHolder.success(s);
        BatiscafoEntity b = EspacioRegistro.BATISCAFO.get().create(level);
        if (b == null)
            return InteractionResultHolder.fail(s);
        Vec3 donde = r.getLocation();
        b.moveTo(donde.x, donde.y + (level.getFluidState(r.getBlockPos()).isEmpty() ? 0.01 : -1.2), donde.z, p.getYRot(), 0);
        if (!level.noCollision(b)) {
            p.displayClientMessage(Component.literal("Aquí no cabe: necesita 3x3 bloques libres").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        b.setEnergia(ObjetoConEnergia.energia(s));
        b.setAire(s.getOrDefault(EspacioRegistro.OXIGENO.get(), BatiscafoEntity.AIRE));
        b.setVida(BatiscafoEntity.CASCO - s.getOrDefault(EspacioRegistro.CASCO_ROTO.get(), 0));
        if (s.has(DataComponents.CUSTOM_NAME))
            b.setCustomName(s.getHoverName());
        level.addFreshEntity(b);
        level.playSound(null, donde.x, donde.y, donde.z, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 1, 0.8f);
        if (!p.isCreative())
            s.shrink(1);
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
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        int roto = s.getOrDefault(EspacioRegistro.CASCO_ROTO.get(), 0);
        if (roto > 0)
            t.add(Component.literal("Casco: " + (BatiscafoEntity.CASCO - roto) + "%").withStyle(ChatFormatting.RED));
        t.add(Component.literal("Dos plazas con aire. Aguanta cualquier presión y funde el hielo que le estorbe").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Saltar: subir · Correr (Ctrl): bajar · Clic izquierdo: arpón eléctrico").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Se carga en un Poste de carga o encima de una fumarola · Se arregla con titanio").withStyle(ChatFormatting.DARK_GRAY));
    }
}
