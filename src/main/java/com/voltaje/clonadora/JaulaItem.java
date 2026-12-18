package com.voltaje.clonadora;

import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import com.voltaje.Voltaje;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;

/**
 * Jaula de captura: clic derecho en un bicho para meterlo dentro (desaparece del mundo). Clic derecho en el
 * suelo para soltarlo otra vez. Con un bicho dentro, va en la Clonadora para hacer copias.
 */
public class JaulaItem extends Item {

    /** Bichos que no se pueden atrapar (los jefes, por ejemplo). */
    public static final TagKey<EntityType<?>> NO_ATRAPABLE = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "no_atrapable"));

    public JaulaItem(Properties properties) {
        super(properties.stacksTo(16));
    }

    @Nullable
    public static EntityType<?> bicho(ItemStack stack) {
        CompoundTag t = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!t.contains("Bicho"))
            return null;
        Optional<EntityType<?>> tipo = EntityType.byString(t.getString("Bicho"));
        return tipo.orElse(null);
    }

    /** Cómo era el bicho atrapado (vacío en las jaulas de antes de la v0.17). */
    public static CompoundTag datos(ItemStack stack) {
        CompoundTag t = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return t.getCompound("Datos");
    }

    /** Guarda otra vez cómo es el bicho (el comerciante guarda los tratos nuevos del aldeano). */
    public static void ponerDatos(ItemStack stack, CompoundTag datos) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.put("Datos", datos));
    }

    public static boolean llena(ItemStack stack) {
        return bicho(stack) != null;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (llena(stack) || !(target instanceof Mob mob) || !target.isAlive())
            return InteractionResult.PASS;
        if (target.getType().is(NO_ATRAPABLE) || !target.getType().canSerialize()) {
            if (!player.level().isClientSide)
                player.displayClientMessage(Component.literal("Ese bicho no cabe en la jaula").withStyle(ChatFormatting.RED), true);
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        if (player.level().isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack llenaStack = new ItemStack(this);
        CompoundTag t = new CompoundTag();
        t.putString("Bicho", BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()).toString());
        // v0.17: también se guarda cómo es (el oficio y los tratos del aldeano, el nombre, la edad...)
        CompoundTag datos = new CompoundTag();
        mob.saveWithoutId(datos);
        for (String k : new String[] { "Pos", "Motion", "Rotation", "UUID", "FallDistance", "Fire", "Air", "OnGround",
                "PortalCooldown", "Leash", "Brain", "HurtTime", "DeathTime", "HurtByTimestamp" })
            datos.remove(k);
        t.put("Datos", datos);
        CustomData.set(DataComponents.CUSTOM_DATA, llenaStack, t);
        llenaStack.set(DataComponents.MAX_STACK_SIZE, 1);
        mob.discard();
        player.level().playSound(null, target.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1f, 1.2f);
        stack.shrink(1);
        if (stack.isEmpty())
            player.setItemInHand(hand, llenaStack);
        else if (!player.getInventory().add(llenaStack))
            player.drop(llenaStack, false);
        player.displayClientMessage(Component.literal("Atrapado: ").append(target.getType().getDescription()).withStyle(ChatFormatting.GREEN), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        ItemStack stack = ctx.getItemInHand();
        EntityType<?> tipo = bicho(stack);
        if (tipo == null)
            return InteractionResult.PASS;
        if (ctx.getLevel() instanceof ServerLevel sl) {
            BlockPos p = ctx.getClickedPos().relative(ctx.getClickedFace());
            CompoundTag datos = datos(stack);
            net.minecraft.world.entity.Entity e = null;
            if (!datos.isEmpty()) {
                e = tipo.create(sl);
                if (e != null) {
                    e.load(datos);
                    e.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, ctx.getRotation() + 180f, 0f);
                    if (!sl.addFreshEntity(e))
                        e = null;
                }
            } else
                e = tipo.spawn(sl, p, MobSpawnType.SPAWN_EGG);
            if (e != null) {
                stack.remove(DataComponents.CUSTOM_DATA);
                stack.set(DataComponents.MAX_STACK_SIZE, 16);
            }
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return llena(stack);
    }

    @Override
    public Component getName(ItemStack stack) {
        EntityType<?> tipo = bicho(stack);
        return tipo == null ? super.getName(stack)
                : Component.translatable(getDescriptionId()).append(": ").append(tipo.getDescription());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (llena(stack))
            tooltip.add(Component.literal("Clic derecho en el suelo para soltarlo, o ponla en la Clonadora").withStyle(ChatFormatting.DARK_GRAY));
        else
            tooltip.add(Component.literal("Clic derecho en un bicho para atraparlo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
