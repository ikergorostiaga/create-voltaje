package com.voltaje.defensa.orbital;

import java.util.List;

import com.voltaje.cohete.SatelitesData;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Mando orbital: clic derecho mirando a un sitio al aire libre, y un satélite de los que has lanzado dispara allí desde el cielo. */
public class MandoOrbitalItem extends Item implements ObjetoConEnergia {

    public static final int FE = 250_000;
    private static final int ALCANCE = 160, ESPERA = 20 * 30;

    public MandoOrbitalItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 500_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 25_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server))
            return InteractionResultHolder.success(stack);
        if (player.isSecondaryUseActive()) {
            boolean rompe = !rompe(stack);
            CustomData.update(DataComponents.CUSTOM_DATA, stack, t -> t.putBoolean("SinRomper", !rompe));
            player.displayClientMessage(Component.literal(rompe ? "Rayo orbital: abre un cráter" : "Rayo orbital: no rompe bloques")
                    .withStyle(rompe ? ChatFormatting.GOLD : ChatFormatting.AQUA), true);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5f, rompe ? 0.8f : 1.3f);
            return InteractionResultHolder.consume(stack);
        }
        String fallo = null;
        BlockHitResult hit = null;
        if (!player.isCreative() && ObjetoConEnergia.energia(stack) < FE)
            fallo = "Al mando le falta energía: necesita " + FE + " FE por disparo";
        else if (!player.isCreative() && SatelitesData.get(server.getServer()).lanzados() == 0)
            fallo = "No tienes ningún satélite en órbita: lanza uno con el cohete";
        else if (!level.dimensionType().hasSkyLight() || level.dimensionType().hasCeiling())
            fallo = "Aquí no llega la señal del satélite";
        else {
            Vec3 ojo = player.getEyePosition();
            hit = level.clip(new ClipContext(ojo, ojo.add(player.getLookAngle().scale(ALCANCE)), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.ANY, player));
            if (hit.getType() == HitResult.Type.MISS)
                fallo = "Apunta a un sitio del suelo (a menos de " + ALCANCE + " bloques)";
        }
        if (fallo != null) {
            player.displayClientMessage(Component.literal(fallo).withStyle(ChatFormatting.RED), true);
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.6f, 0.7f);
            return InteractionResultHolder.fail(stack);
        }
        // el rayo viene de arriba: da en lo primero que encuentra (un tejado, la copa de un árbol...)
        BlockPos p = hit.getBlockPos().relative(hit.getDirection());
        double y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ());
        RayoOrbitalEntity r = new RayoOrbitalEntity(DefensaRegistro.RAYO_ORBITAL.get(), level);
        r.setPos(p.getX() + 0.5, y, p.getZ() + 0.5);
        r.setDueno(player.getUUID());
        r.setRompe(rompe(stack));
        level.addFreshEntity(r);
        if (!player.isCreative())
            ObjetoConEnergia.setEnergia(stack, ObjetoConEnergia.energia(stack) - FE);
        player.getCooldowns().addCooldown(this, player.isCreative() ? 40 : ESPERA);
        player.displayClientMessage(Component.literal("Satélite en posición. ¡Apártate!").withStyle(ChatFormatting.AQUA), true);
        level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 0.8f, 1.6f);
        if (player instanceof ServerPlayer sp)
            DefensaLogros.dar(sp, "orbital");
        return InteractionResultHolder.success(stack);
    }

    /** Si el rayo se lleva los bloques por delante (de fábrica, sí). */
    private static boolean rompe(ItemStack stack) {
        return !stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("SinRomper");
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

    /** La energía cambia muy a menudo: que no haga el gesto de sacarlo de nuevo. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack antes, ItemStack ahora, boolean cambiaHueco) {
        return cambiaHueco || !antes.is(ahora.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Clic derecho: tu satélite dispara desde el cielo a donde miras").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal(rompe(stack) ? "Abre un cráter (agachado y clic derecho: no romper bloques)"
                : "No rompe bloques (agachado y clic derecho: abrir un cráter)").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Necesita un satélite en órbita (se lanza con el cohete)").withStyle(ChatFormatting.DARK_GRAY));
        energyTooltip(stack, tooltip);
    }
}
