package com.voltaje.cromo.ciber;

import java.util.List;

import com.voltaje.cromo.CromoRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;

/** El disco donde vive el virus domesticado. */
public class MascotaItem extends Item {

    public MascotaItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Player p = ctx.getPlayer();
        if (p == null)
            return InteractionResult.PASS;
        if (ctx.getLevel() instanceof ServerLevel server) {
            MascotaEntity m = CromoRegistro.MASCOTA.get().create(server);
            if (m == null)
                return InteractionResult.FAIL;
            BlockPos b = ctx.getClickedPos().relative(ctx.getClickedFace());
            m.moveTo(b.getX() + 0.5, b.getY() + 0.6, b.getZ() + 0.5, p.getYRot() + 180, 0);
            m.tame(p);
            m.setPersistenceRequired();
            ItemStack s = ctx.getItemInHand();
            if (s.has(DataComponents.CUSTOM_NAME))
                m.setCustomName(s.getHoverName());
            server.addFreshEntity(m);
            server.sendParticles(ProgramaMalo.polvo(0x38F0FF, 1.1f), m.getX(), m.getY() + 0.3, m.getZ(), 24, 0.3, 0.3, 0.3, 0.1);
            server.playSound(null, b, CromoRegistro.SON_ENCENDER.get(), SoundSource.NEUTRAL, 0.8f, 1.3f);
            s.shrink(1);
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Clic derecho en el suelo: soltarlo").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Clic derecho en él: que se quede o que te siga").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Agachado: volver a guardarlo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
