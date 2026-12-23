package com.voltaje.defensa.cuartel;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.ItemConTexto;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Plano de patrulla: se marcan los puntos con clic derecho en el suelo y luego se le da al cuartel. */
public class PlanoPatrullaItem extends ItemConTexto {

    public static final int PUNTOS = 8, LEJOS = 48;

    public PlanoPatrullaItem(Properties p) {
        super(p.stacksTo(1), "Clic derecho en el suelo: marca un punto de la patrulla (hasta " + PUNTOS + ")",
                "Clic derecho en un cuartel: se lo da a sus soldados", "Agachado y clic derecho: lo borra");
    }

    public static List<BlockPos> puntos(ItemStack s) {
        List<BlockPos> l = new ArrayList<>();
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        if (d != null)
            for (long p : d.copyTag().getLongArray("Puntos"))
                l.add(BlockPos.of(p));
        return l;
    }

    private static void guardar(ItemStack s, List<BlockPos> puntos) {
        CompoundTag t = new CompoundTag();
        t.putLongArray("Puntos", puntos.stream().mapToLong(BlockPos::asLong).toArray());
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        Player p = ctx.getPlayer();
        if (p == null || level.getBlockState(ctx.getClickedPos()).is(DefensaBlocks.CUARTEL.get()))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            List<BlockPos> l = puntos(ctx.getItemInHand());
            if (p.isSecondaryUseActive()) {
                l.clear();
                decir(p, "Plano borrado", ChatFormatting.GOLD);
            } else if (l.size() >= PUNTOS)
                decir(p, "Ya tiene " + PUNTOS + " puntos, que es el máximo", ChatFormatting.RED);
            else {
                l.add(ctx.getClickedPos().immutable());
                decir(p, "Punto " + l.size() + " marcado", ChatFormatting.GREEN);
                level.playSound(null, ctx.getClickedPos(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.8f, 0.8f + l.size() * 0.1f);
            }
            guardar(ctx.getItemInHand(), l);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!p.isSecondaryUseActive())
            return InteractionResultHolder.pass(s);
        if (!level.isClientSide) {
            guardar(s, List.of());
            decir(p, "Plano borrado", ChatFormatting.GOLD);
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }

    /** Con el plano en la mano se ve la ruta. */
    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int hueco, boolean enMano) {
        if (!enMano || !(level instanceof ServerLevel server) || !(e instanceof ServerPlayer p) || level.getGameTime() % 8 != 0)
            return;
        List<BlockPos> l = puntos(s);
        for (int i = 0; i < l.size(); i++) {
            Vec3 a = Vec3.atBottomCenterOf(l.get(i).above()), b = Vec3.atBottomCenterOf(l.get((i + 1) % l.size()).above());
            server.sendParticles(p, ParticleTypes.END_ROD, true, a.x, a.y + 0.4, a.z, 3, 0.02, 0.35, 0.02, 0);
            int n = (int) Math.min(40, a.distanceTo(b) * 1.2);
            if (l.size() > 1)
                for (int k = 1; k < n; k++) {
                    Vec3 c = a.lerp(b, k / (double) n);
                    server.sendParticles(p, ParticleTypes.ELECTRIC_SPARK, true, c.x, c.y + 0.2, c.z, 1, 0, 0, 0, 0);
                }
        }
    }

    private static void decir(Player p, String texto, ChatFormatting color) {
        p.displayClientMessage(Component.literal(texto).withStyle(color), true);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        int n = puntos(s).size();
        if (n > 0)
            tooltip.add(Component.literal("Puntos marcados: " + n).withStyle(ChatFormatting.AQUA));
        super.appendHoverText(s, context, tooltip, flag);
    }
}
