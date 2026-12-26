package com.voltaje.espacio.asteroides;

import java.util.List;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.gravedad.Gravedad;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** La nave minera guardada, con su carga. Se pone encima de cualquier sitio, o flotando si no hay nada delante. */
public class NaveMineraItem extends Item implements ObjetoConEnergia {

    public NaveMineraItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return NaveMineraEntity.CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        BlockHitResult r = getPlayerPOVHitResult(level, p, ClipContext.Fluid.NONE);
        boolean vacio = r.getType() != HitResult.Type.BLOCK;
        if (vacio && Gravedad.en(level, p.position()) > 0)
            return InteractionResultHolder.pass(s);
        if (level.isClientSide)
            return InteractionResultHolder.success(s);
        NaveMineraEntity b = EspacioRegistro.NAVE_MINERA.get().create(level);
        if (b == null)
            return InteractionResultHolder.fail(s);
        // sin gravedad se puede dejar flotando delante
        Vec3 donde = vacio ? p.getEyePosition().add(p.getLookAngle().scale(3.5)).subtract(0, 1, 0) : r.getLocation();
        b.moveTo(donde.x, donde.y + 0.01, donde.z, p.getYRot(), 0);
        if (!level.noCollision(b)) {
            p.displayClientMessage(Component.literal("Aquí no cabe: necesita 3x3 bloques libres").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        b.setEnergia(ObjetoConEnergia.energia(s));
        b.setAire(s.getOrDefault(EspacioRegistro.OXIGENO.get(), NaveMineraEntity.AIRE));
        b.setVida(NaveMineraEntity.CASCO - s.getOrDefault(EspacioRegistro.CASCO_ROTO.get(), 0));
        if (s.has(DataComponents.CUSTOM_NAME))
            b.setCustomName(s.getHoverName());
        b.llenar(s.get(DataComponents.CONTAINER));
        level.addFreshEntity(b);
        level.playSound(null, donde.x, donde.y, donde.z, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 1, 0.8f);
        if (!p.isCreative())
            s.shrink(1);
        return InteractionResultHolder.consume(s);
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
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        energyTooltip(s, t);
        int roto = s.getOrDefault(EspacioRegistro.CASCO_ROTO.get(), 0);
        if (roto > 0)
            t.add(Component.literal("Casco: " + (NaveMineraEntity.CASCO - roto) + "%").withStyle(ChatFormatting.RED));
        ItemContainerContents c = s.get(DataComponents.CONTAINER);
        if (c != null) {
            long n = c.nonEmptyStream().count();
            t.add(Component.literal("Bodega: " + n + " de " + NaveMineraEntity.HUECOS + " huecos").withStyle(ChatFormatting.YELLOW));
        }
        t.add(Component.literal("Una plaza con aire, para volar donde no se pesa: el cinturón de asteroides, la órbita y las lunas").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Mantén el clic izquierdo: láseres de 3x3 · Agachado y clic derecho: la bodega").withStyle(ChatFormatting.DARK_GRAY));
        t.add(Component.literal("Su escáner ve los minerales a través de la roca · Se carga al sol o en un Poste de carga").withStyle(ChatFormatting.DARK_GRAY));
    }
}
