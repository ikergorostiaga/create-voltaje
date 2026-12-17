package com.voltaje.torre;

import java.util.List;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Bobina de alta tensión: clic derecho en una torre y luego en otra para tender un cable entre las dos.
 * Cada cable gasta una bobina. Agachado + clic derecho al aire olvida la primera torre.
 */
public class BobinaItem extends Item {

    public BobinaItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    private static BlockPos primera(ItemStack stack) {
        CompoundTag t = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return t.contains("Torre") ? BlockPos.of(t.getLong("Torre")) : null;
    }

    private static String dimension(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString("Dimension");
    }

    private static void olvidar(ItemStack stack) {
        stack.remove(DataComponents.CUSTOM_DATA);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        BlockPos pos = ctx.getClickedPos();
        if (!(level.getBlockEntity(pos) instanceof TorreBlockEntity torre))
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack stack = ctx.getItemInHand();
        BlockPos a = primera(stack);
        String dim = level.dimension().location().toString();
        if (a == null || !dim.equals(dimension(stack))) {
            if (torre.lleno()) {
                aviso(player, "Esta torre ya tiene todos sus cables", ChatFormatting.RED);
                return InteractionResult.SUCCESS;
            }
            CompoundTag t = new CompoundTag();
            t.putLong("Torre", pos.asLong());
            t.putString("Dimension", dim);
            CustomData.set(DataComponents.CUSTOM_DATA, stack, t);
            aviso(player, "Primera torre elegida: ahora haz clic derecho en la otra", ChatFormatting.YELLOW);
            return InteractionResult.SUCCESS;
        }
        if (a.equals(pos)) {
            aviso(player, "Elige otra torre distinta", ChatFormatting.RED);
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(a) instanceof TorreBlockEntity otra)) {
            olvidar(stack);
            aviso(player, "La primera torre ya no está. Empieza otra vez", ChatFormatting.RED);
            return InteractionResult.SUCCESS;
        }
        int alcance = VoltajeConfig.get(VoltajeConfig.TORRE_ALCANCE);
        if (a.distSqr(pos) > (double) alcance * alcance) {
            aviso(player, "Demasiado lejos (máximo " + alcance + " bloques)", ChatFormatting.RED);
            return InteractionResult.SUCCESS;
        }
        if (torre.unidaA(a)) {
            aviso(player, "Esas dos torres ya están unidas", ChatFormatting.RED);
            olvidar(stack);
            return InteractionResult.SUCCESS;
        }
        if (torre.lleno() || otra.lleno()) {
            aviso(player, "Una de las torres ya tiene todos sus cables", ChatFormatting.RED);
            return InteractionResult.SUCCESS;
        }
        torre.anadir(a);
        otra.anadir(pos);
        olvidar(stack);
        if (player == null || !player.isCreative())
            stack.shrink(1);
        level.playSound(null, pos, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1f, 0.8f);
        aviso(player, "Cable tendido (" + (int) Math.sqrt(a.distSqr(pos)) + " bloques)", ChatFormatting.GREEN);
        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && primera(stack) != null) {
            if (!level.isClientSide) {
                olvidar(stack);
                aviso(player, "Torre olvidada", ChatFormatting.GRAY);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    private static void aviso(Player player, String texto, ChatFormatting color) {
        if (player != null)
            player.displayClientMessage(Component.literal(texto).withStyle(color), true);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return primera(stack) != null;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        BlockPos a = primera(stack);
        if (a != null)
            tooltip.add(Component.literal("Primera torre: " + a.getX() + ", " + a.getY() + ", " + a.getZ()).withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("Clic derecho en una torre y luego en otra").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Hasta " + VoltajeConfig.get(VoltajeConfig.TORRE_ALCANCE) + " bloques de distancia").withStyle(ChatFormatting.DARK_GRAY));
    }
}
