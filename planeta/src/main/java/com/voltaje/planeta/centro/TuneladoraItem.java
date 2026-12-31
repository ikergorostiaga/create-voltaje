package com.voltaje.planeta.centro;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.planeta.PlanetaRegistro;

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

/** La Tuneladora guardada, con su carga y su broca. */
public class TuneladoraItem extends Item implements ObjetoConEnergia {

    public TuneladoraItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return TuneladoraEntity.CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        BlockHitResult r = getPlayerPOVHitResult(level, p, ClipContext.Fluid.NONE);
        if (r.getType() != HitResult.Type.BLOCK)
            return InteractionResultHolder.pass(s);
        if (level.isClientSide)
            return InteractionResultHolder.success(s);
        TuneladoraEntity t = PlanetaRegistro.TUNELADORA.get().create(level);
        if (t == null)
            return InteractionResultHolder.fail(s);
        Vec3 donde = r.getLocation();
        t.moveTo(donde.x, donde.y + 0.01, donde.z, p.getYRot(), 0);
        // se prueba un poco más lejos, para que no caiga encima del que la pone
        for (int i = 0; i < 6 && (!level.noCollision(t) || t.getBoundingBox().intersects(p.getBoundingBox())); i++)
            t.setPos(t.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(0.4)));
        if (!level.noCollision(t)) {
            p.displayClientMessage(Component.literal("Aquí no cabe: necesita 3x3 bloques libres").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        t.setEnergia(ObjetoConEnergia.energia(s));
        t.ponerCarbonado(s.getOrDefault(PlanetaRegistro.CON_BROCA.get(), false));
        if (s.has(DataComponents.CUSTOM_NAME))
            t.setCustomName(s.getHoverName());
        t.llenar(s.get(DataComponents.CONTAINER));
        level.addFreshEntity(t);
        level.playSound(null, donde.x, donde.y, donde.z, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 1, 0.6f);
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
        if (s.getOrDefault(PlanetaRegistro.CON_BROCA.get(), false))
            t.add(Component.literal("Con la broca de carbonado").withStyle(ChatFormatting.LIGHT_PURPLE));
        ItemContainerContents c = s.get(DataComponents.CONTAINER);
        if (c != null)
            t.add(Component.literal("Bodega: " + c.nonEmptyStream().count() + " de " + TuneladoraEntity.HUECOS + " huecos").withStyle(ChatFormatting.YELLOW));
        t.add(Component.literal("Dos plazas. Avanza hacia donde miras y se come la roca, también hacia abajo").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Aguanta la lava y atraviesa la piedra base: es la manera de llegar al Centro de la Tierra").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Agachado y clic derecho: la bodega · Se carga en un Poste de carga").withStyle(ChatFormatting.DARK_GRAY));
    }
}
