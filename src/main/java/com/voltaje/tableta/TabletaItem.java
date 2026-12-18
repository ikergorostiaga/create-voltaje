package com.voltaje.tableta;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * Tableta: agachado + clic derecho en una máquina, batería, generador o terminal la añade a la lista (o la quita).
 * Clic derecho en el aire enseña cómo están todas, estés donde estés: energía, si trabajan o están paradas, y
 * cuántas cosas hay en la red. Desde ella también se abre una terminal de la red, como con el mando.
 */
public class TabletaItem extends Item implements ObjetoConEnergia {

    public static final int MAX = 24;

    public TabletaItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 100_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    public static List<GlobalPos> enlaces(ItemStack stack) {
        return stack.getOrDefault(VoltajeComponents.ENLACES.get(), List.of());
    }

    public static void ponerEnlaces(ItemStack stack, List<GlobalPos> l) {
        stack.set(VoltajeComponents.ENLACES.get(), List.copyOf(l));
    }

    /** Si la tableta puede vigilar ese bloque. */
    public static boolean vigilable(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null)
            return false;
        if (be instanceof MaquinaGranja)
            return true;
        if (level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, null) != null)
            return true;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values())
            if (level.getCapability(Capabilities.EnergyStorage.BLOCK, pos, d) != null)
                return true;
        return false;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null || !player.isShiftKeyDown())
            return InteractionResult.PASS;
        Level level = ctx.getLevel();
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        BlockPos pos = ctx.getClickedPos();
        if (!vigilable(level, pos)) {
            player.displayClientMessage(Component.literal("La tableta solo vigila máquinas, baterías y generadores").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        ItemStack stack = ctx.getItemInHand();
        List<GlobalPos> l = new ArrayList<>(enlaces(stack));
        GlobalPos gp = GlobalPos.of(level.dimension(), pos.immutable());
        Component nombre = level.getBlockState(pos).getBlock().getName();
        if (l.remove(gp)) {
            player.displayClientMessage(Component.literal("Quitado de la tableta: ").append(nombre).withStyle(ChatFormatting.YELLOW), true);
        } else if (l.size() >= MAX) {
            player.displayClientMessage(Component.literal("La tableta ya vigila " + MAX + " cosas").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        } else {
            l.add(gp);
            player.displayClientMessage(Component.literal("Añadido a la tableta: ").append(nombre).append(" (" + l.size() + "/" + MAX + ")")
                    .withStyle(ChatFormatting.GREEN), true);
        }
        ponerEnlaces(stack, l);
        level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.4f, 1.6f);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp)
            TabletaMenu.abrir(sp, hand);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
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
        tooltip.add(Component.literal("Vigila " + enlaces(stack).size() + " / " + MAX).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("Agachado + clic derecho en una máquina: añadirla o quitarla").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Clic derecho: ver cómo están").withStyle(ChatFormatting.DARK_GRAY));
    }
}
