package com.voltaje.modulos;

import java.util.List;
import java.util.function.Supplier;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ArmaduraElectricaItem;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Módulos que se instalan en la armadura eléctrica con la pieza puesta (clic derecho):
 * el visor va en el casco (ves a los bichos a través de las paredes) y el doble salto en los pantalones.
 */
@EventBusSubscriber(modid = com.voltaje.Voltaje.MOD_ID)
public class ModuloArmaduraItem extends Item {

    private final ArmorItem.Type pieza;
    private final Supplier<DataComponentType<Boolean>> componente;
    private final String nombre, explicacion;

    public ModuloArmaduraItem(Properties properties, ArmorItem.Type pieza, Supplier<DataComponentType<Boolean>> componente,
            String nombre, String explicacion) {
        super(properties.stacksTo(16));
        this.pieza = pieza;
        this.componente = componente;
        this.nombre = nombre;
        this.explicacion = explicacion;
    }

    private static EquipmentSlot hueco(ArmorItem.Type t) {
        return t == ArmorItem.Type.HELMET ? EquipmentSlot.HEAD : t == ArmorItem.Type.LEGGINGS ? EquipmentSlot.LEGS
                : t == ArmorItem.Type.BOOTS ? EquipmentSlot.FEET : EquipmentSlot.CHEST;
    }

    private static String nombrePieza(ArmorItem.Type t) {
        return t == ArmorItem.Type.HELMET ? "el casco eléctrico" : t == ArmorItem.Type.LEGGINGS ? "los pantalones eléctricos"
                : t == ArmorItem.Type.BOOTS ? "las botas eléctricas" : "la pechera eléctrica";
    }

    /** Si esa pieza puesta tiene el módulo y energía. */
    public static boolean activo(Player p, ArmorItem.Type t, Supplier<DataComponentType<Boolean>> comp, int fe) {
        ItemStack s = p.getItemBySlot(hueco(t));
        return s.getItem() instanceof ArmaduraElectricaItem a && a.getType() == t && s.getOrDefault(comp.get(), false)
                && (p.isCreative() || ObjetoConEnergia.energia(s) >= Math.max(1, fe));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack puesta = player.getItemBySlot(hueco(pieza));
        if (!(puesta.getItem() instanceof ArmaduraElectricaItem a) || a.getType() != pieza) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Ponte " + nombrePieza(pieza) + " para instalarlo").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }
        if (puesta.getOrDefault(componente.get(), false)) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.literal("Ya tiene el " + nombre.toLowerCase()).withStyle(ChatFormatting.YELLOW), true);
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            puesta.set(componente.get(), true);
            if (!player.isCreative())
                stack.shrink(1);
            player.displayClientMessage(Component.literal(nombre + " instalado").withStyle(ChatFormatting.GREEN), true);
            level.playSound(null, player.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.PLAYERS, 0.8f, 1.3f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal(explicacion).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Con " + nombrePieza(pieza) + " puesto, clic derecho para instalarlo").withStyle(ChatFormatting.DARK_GRAY));
    }

    /** El visor gasta energía del casco mientras está encendido. */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide || p.tickCount % 20 != 0 || p.isCreative())
            return;
        ItemStack casco = p.getItemBySlot(EquipmentSlot.HEAD);
        if (!casco.getOrDefault(VoltajeComponents.VISOR.get(), false) || !(casco.getItem() instanceof ArmaduraElectricaItem))
            return;
        int e = ObjetoConEnergia.energia(casco);
        if (e > 0)
            ObjetoConEnergia.setEnergia(casco, Math.max(0, e - VoltajeConfig.get(VoltajeConfig.VISOR_FE)));
    }
}
