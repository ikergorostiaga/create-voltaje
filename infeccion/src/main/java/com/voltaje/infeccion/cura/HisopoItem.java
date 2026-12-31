package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.bicho.Cepa;
import com.voltaje.infeccion.bicho.Mutado;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** El kit de muestras: se le pasa el hisopo a un infectado (vivo) y se guarda en un tubo. */
public class HisopoItem extends Item implements ConBicho {

    public HisopoItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResult usarEn(ItemStack s, Player p, LivingEntity e) {
        if (!(e instanceof Mutado m) || !e.isAlive())
            return InteractionResult.PASS;
        if (!p.level().isClientSide)
            coger(s, p, m.cepa());
        p.getCooldowns().addCooldown(this, 20);
        return InteractionResult.sidedSuccess(p.level().isClientSide);
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        BlockState st = c.getLevel().getBlockState(c.getClickedPos());
        Player p = c.getPlayer();
        // las pústulas y los sacos también valen, y no muerden
        if (p == null || p.getCooldowns().isOnCooldown(this) || !st.is(InfeccionBlocks.PUSTULA.get()) && !st.is(InfeccionBlocks.SACO.get()))
            return InteractionResult.PASS;
        if (!c.getLevel().isClientSide)
            coger(c.getItemInHand(), p, Cepa.HINCHADO);
        p.getCooldowns().addCooldown(this, 20);
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }

    private static void coger(ItemStack s, Player p, Cepa c) {
        s.consume(1, p);
        ItemHandlerHelper.giveItemToPlayer(p, MuestraItem.de(c, 1));
        p.level().playSound(null, p.blockPosition(), SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1, 1.3f);
        p.displayClientMessage(Component.literal("Muestra: " + c.nombre).withColor(c.color), true);
        if (p instanceof ServerPlayer j)
            LogrosInfeccion.dar(j, "muestra");
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Clic derecho en un infectado: le coges una muestra").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Cada clase de infectado tiene su cepa").withStyle(ChatFormatting.GRAY));
    }
}
