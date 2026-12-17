package com.voltaje.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Caja de chatarra: clic derecho para abrirla y sacar un material al azar. */
public class CajaChatarraItem extends Item {

    /** (objeto, cuántos como mucho, peso) */
    private record Premio(String id, int max, int peso) {}

    private static final List<Premio> PREMIOS = List.of(
            new Premio("minecraft:iron_ingot", 3, 20),
            new Premio("minecraft:copper_ingot", 5, 20),
            new Premio("create:zinc_ingot", 3, 14),
            new Premio("minecraft:gold_ingot", 2, 10),
            new Premio("minecraft:redstone", 8, 16),
            new Premio("minecraft:coal", 6, 16),
            new Premio("create:andesite_alloy", 4, 14),
            new Premio("create:brass_ingot", 2, 8),
            new Premio("minecraft:lapis_lazuli", 6, 8),
            new Premio("voltaje:lingote_litio", 2, 8),
            new Premio("minecraft:quartz", 4, 8),
            new Premio("minecraft:emerald", 1, 3),
            new Premio("minecraft:diamond", 1, 2),
            new Premio("minecraft:netherite_scrap", 1, 1));

    public CajaChatarraItem(Properties properties) {
        super(properties);
    }

    public static ItemStack sorteo(RandomSource random) {
        int total = PREMIOS.stream().mapToInt(Premio::peso).sum();
        int t = random.nextInt(total);
        for (Premio p : PREMIOS) {
            t -= p.peso();
            if (t < 0) {
                Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(p.id()));
                if (item == Items.AIR)
                    return new ItemStack(Items.IRON_INGOT);
                return new ItemStack(item, 1 + random.nextInt(p.max()));
            }
        }
        return new ItemStack(Items.IRON_INGOT);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            ItemStack premio = sorteo(level.random);
            if (!player.getInventory().add(premio))
                player.drop(premio, false);
            level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.6f, 1.2f);
            if (!player.isCreative())
                stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Clic derecho: abrir (sale un material al azar)").withStyle(ChatFormatting.DARK_GRAY));
    }
}
