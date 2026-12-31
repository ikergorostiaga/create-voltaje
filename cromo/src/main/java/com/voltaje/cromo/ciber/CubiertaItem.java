package com.voltaje.cromo.ciber;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Un sillón de bolsillo: te conectas en cualquier sitio, pero tu cuerpo se queda tirado en el suelo. */
public class CubiertaItem extends Item implements ObjetoConEnergia {

    /** Lo que cuesta de más conectarse sin sillón. */
    public static final int FE_CONEXION = 2 * Sesiones.FE_CONEXION;

    public CubiertaItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 1_000_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (p instanceof ServerPlayer q)
            CiberPayload.panel(q, null, ObjetoConEnergia.energia(s), getCapacidad(), true);
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    /** La paga la que lleve en la mano. */
    public static void conectar(ServerPlayer p, int nivel, @Nullable Sesion amigo) {
        ItemStack s = p.getMainHandItem().getItem() instanceof CubiertaItem ? p.getMainHandItem() : p.getOffhandItem();
        if (!(s.getItem() instanceof CubiertaItem))
            return;
        int cuesta = FE_CONEXION * (nivel + 1);
        if (ObjetoConEnergia.energia(s) < cuesta) {
            p.displayClientMessage(Component.literal("A la cubierta le falta energía: " + cuesta + " FE").withStyle(ChatFormatting.RED), true);
            return;
        }
        if (Sesiones.conectar(p, null, nivel, amigo))
            ObjetoConEnergia.setEnergia(s, ObjetoConEnergia.energia(s) - cuesta);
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
        t.add(Component.literal("Clic derecho: conectarse a la red desde cualquier sitio").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Tu cuerpo se queda en el suelo: escóndelo bien").withStyle(ChatFormatting.DARK_GRAY));
    }
}
