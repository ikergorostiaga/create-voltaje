package com.voltaje.configurador;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.voltaje.VoltajeComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Configurador: agachado + clic derecho copia los ajustes de un bloque (las caras de un tubo, hacia dónde mira una
 * batería, un medidor o una bomba...) y clic derecho los pega en otro bloque igual.
 */
public class ConfiguradorItem extends Item {

    /** Propiedades que no son ajustes (cambian solas o romperían el bloque). */
    private static final Set<String> NO = Set.of("activa", "powered", "waterlogged", "parte", "lit", "open", "triggered",
            "enabled", "occupied", "half", "part", "type", "age", "honey_level", "level", "moisture", "distance", "persistent",
            "opaco", "attached", "disarmed", "extended", "short", "has_book", "has_record", "power", "rotation", "hinge");

    public ConfiguradorItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** Antes que el clic del bloque, para que la batería o las máquinas no abran su pantalla. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player player = ctx.getPlayer();
        BlockPos pos = ctx.getClickedPos();
        BlockState st = level.getBlockState(pos);
        if (player == null)
            return InteractionResult.PASS;
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        String id = BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString();
        if (player.isShiftKeyDown()) {
            CompoundTag props = new CompoundTag();
            for (Property<?> p : st.getProperties())
                if (!NO.contains(p.getName()))
                    props.putString(p.getName(), valor(st, p));
            if (props.isEmpty()) {
                player.displayClientMessage(Component.literal("Ese bloque no tiene ajustes que copiar").withStyle(ChatFormatting.YELLOW), true);
                return InteractionResult.CONSUME;
            }
            CompoundTag tag = new CompoundTag();
            tag.putString("Bloque", id);
            tag.put("Props", props);
            stack.set(VoltajeComponents.AJUSTES.get(), CustomData.of(tag));
            player.displayClientMessage(Component.literal("Ajustes copiados de " + st.getBlock().getName().getString())
                    .withStyle(ChatFormatting.AQUA), true);
            level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.4f, 1.6f);
            return InteractionResult.CONSUME;
        }
        CustomData datos = stack.get(VoltajeComponents.AJUSTES.get());
        if (datos == null) {
            player.displayClientMessage(Component.literal("Primero copia: agachado + clic derecho en un bloque").withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.CONSUME;
        }
        CompoundTag tag = datos.copyTag();
        if (!tag.getString("Bloque").equals(id)) {
            player.displayClientMessage(Component.literal("Solo se pegan en un bloque igual que el copiado").withStyle(ChatFormatting.RED), true);
            return InteractionResult.CONSUME;
        }
        CompoundTag props = tag.getCompound("Props");
        BlockState nuevo = st;
        for (Property<?> p : st.getProperties())
            if (props.contains(p.getName()))
                nuevo = poner(nuevo, p, props.getString(p.getName()));
        if (nuevo != st) {
            level.setBlock(pos, nuevo, Block.UPDATE_ALL);
            level.invalidateCapabilities(pos);
        }
        player.displayClientMessage(Component.literal("Ajustes pegados").withStyle(ChatFormatting.GREEN), true);
        level.playSound(null, pos, SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.4f, 1.2f);
        return InteractionResult.CONSUME;
    }

    private static <T extends Comparable<T>> String valor(BlockState st, Property<T> p) {
        return p.getName(st.getValue(p));
    }

    private static <T extends Comparable<T>> BlockState poner(BlockState st, Property<T> p, String valor) {
        Optional<T> v = p.getValue(valor);
        return v.isPresent() ? st.setValue(p, v.get()) : st;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(VoltajeComponents.AJUSTES.get());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CustomData d = stack.get(VoltajeComponents.AJUSTES.get());
        if (d != null) {
            String id = d.copyTag().getString("Bloque");
            var b = BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.tryParse(id));
            tooltip.add(Component.literal("Copiado de: " + b.getName().getString()).withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.literal("Agachado + clic derecho: copiar los ajustes de un bloque").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Clic derecho: pegarlos en otro igual").withStyle(ChatFormatting.DARK_GRAY));
    }
}
