package com.voltaje.espacio.rover;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.vehiculo.Mejorable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El rover guardado, con su batería, su aire y lo que lleve en el maletero. Clic derecho en el suelo para ponerlo. */
public class RoverItem extends Item implements ObjetoConEnergia {

    public RoverItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return RoverEntity.CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        Player p = ctx.getPlayer();
        ItemStack s = ctx.getItemInHand();
        RoverEntity r = EspacioRegistro.ROVER.get().create(level);
        if (r == null)
            return InteractionResult.FAIL;
        Vec3 donde = ctx.getClickedPos().relative(ctx.getClickedFace()).getBottomCenter();
        r.moveTo(donde.x, donde.y, donde.z, ctx.getHorizontalDirection().toYRot(), 0);
        if (!level.noCollision(r)) {
            if (p != null)
                p.displayClientMessage(Component.literal("Aquí no cabe: necesita 3x3 bloques libres").withStyle(ChatFormatting.GOLD), true);
            return InteractionResult.CONSUME;
        }
        r.mejoras(Mejorable.de(s));
        r.setEnergia(ObjetoConEnergia.energia(s));
        // recién hecho sale con el aire de la Tierra
        r.setAire(s.getOrDefault(EspacioRegistro.OXIGENO.get(), RoverEntity.AIRE));
        r.llenarMaletero(s.get(DataComponents.CONTAINER));
        if (s.has(DataComponents.CUSTOM_NAME))
            r.setCustomName(s.getHoverName());
        level.addFreshEntity(r);
        level.playSound(null, donde.x, donde.y, donde.z, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 1, 0.8f);
        if (p == null || !p.isCreative())
            s.shrink(1);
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
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        Mejorable.ayuda(s, t);
        t.add(Component.literal("Aire: " + Oxigeno.reloj(s.getOrDefault(EspacioRegistro.OXIGENO.get(), RoverEntity.AIRE)) + " / " + Oxigeno.reloj(RoverEntity.AIRE)).withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Dos plazas con aire dentro: no hace falta el traje").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("W/S y A/D: conducir · Saltar: impulso · Agachado + clic derecho: maletero").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Se carga con el sol o en un Poste de carga · Golpéalo para recogerlo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
