package com.voltaje.cromo.item;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.escaner.EscanerItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Un contacto de la red negra: te dice dónde está la clínica más cercana, o la guarida de una banda, y te va guiando. */
public class ContactoItem extends Item {

    private static final String[] MODOS = { "Clínica clandestina", "Guarida de una banda" }, ETIQUETAS = { "clinica", "guarida" };

    public ContactoItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    private static int modo(ItemStack s) {
        return Math.clamp(s.getOrDefault(VoltajeComponents.MODO.get(), 0), 0, MODOS.length - 1);
    }

    public static ItemStack de(ItemStack s, int modo) {
        s.set(VoltajeComponents.MODO.get(), modo);
        return s;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!(level instanceof ServerLevel server))
            return InteractionResultHolder.success(s);
        if (p.isShiftKeyDown()) {
            de(s, (modo(s) + 1) % MODOS.length);
            s.remove(VoltajeComponents.OBJETIVO.get());
            p.displayClientMessage(Component.literal("Preguntar por: " + MODOS[modo(s)]).withStyle(ChatFormatting.AQUA), true);
            level.playSound(null, p.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.4f, 1.5f);
            return InteractionResultHolder.success(s);
        }
        BlockPos sitio = server.findNearestMapStructure(TagKey.create(Registries.STRUCTURE, VoltajeCromo.rl(ETIQUETAS[modo(s)])), p.blockPosition(), 100, false);
        p.getCooldowns().addCooldown(this, 60);
        if (sitio == null) {
            s.remove(VoltajeComponents.OBJETIVO.get());
            p.displayClientMessage(Component.literal("«Por aquí no hay nada de eso. Prueba en otro sitio.»").withStyle(ChatFormatting.RED), true);
            level.playSound(null, p.blockPosition(), CromoRegistro.SON_HACKEO_FALLO.get(), SoundSource.PLAYERS, 0.6f, 1);
        } else {
            s.set(VoltajeComponents.OBJETIVO.get(), GlobalPos.of(level.dimension(), sitio));
            p.displayClientMessage(Component.literal(MODOS[modo(s)] + ": " + EscanerItem.texto(p, sitio)).withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, p.blockPosition(), CromoRegistro.SON_HACKEADO.get(), SoundSource.PLAYERS, 0.5f, 1.3f);
        }
        return InteractionResultHolder.success(s);
    }

    /** Con él en la mano, encima de la barra dice hacia dónde ir. */
    @Override
    public void inventoryTick(ItemStack s, Level level, Entity quien, int casilla, boolean enMano) {
        if (!level.isClientSide || !(quien instanceof Player p) || level.getGameTime() % 5 != 0 || p.getMainHandItem() != s && p.getOffhandItem() != s)
            return;
        GlobalPos g = s.get(VoltajeComponents.OBJETIVO.get());
        if (g != null && g.dimension().equals(level.dimension()))
            p.displayClientMessage(Component.literal(MODOS[modo(s)] + ": " + EscanerItem.texto(p, g.pos())).withStyle(ChatFormatting.AQUA), true);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack antes, ItemStack ahora, boolean cambia) {
        return cambia || antes.getItem() != ahora.getItem();
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Pregunta por: " + MODOS[modo(s)]).withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Clic derecho: te dice dónde está la más cercana").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Agachado + clic derecho: cambia la pregunta").withStyle(ChatFormatting.DARK_GRAY));
    }
}
