package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.foco.Focos;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El pulverizador: un lanzallamas, pero de cura. Con cada dosis echa veinte segundos. */
public class PulverizadorItem extends Item implements ObjetoConEnergia {

    public static final int GASTO = 60, DOSIS = 400;
    public static final double ALCANCE = 9;

    public PulverizadorItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 200_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    public static int carga(ItemStack s) {
        return s.getOrDefault(InfeccionRegistro.CARGA.get(), 0);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (carga(s) <= 0 && !recargar(p, s)) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal("Al pulverizador le hace falta cura: llévala en el inventario").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        if (!p.isCreative() && ObjetoConEnergia.energia(s) < GASTO) {
            if (!level.isClientSide)
                p.displayClientMessage(Component.literal("El pulverizador no tiene energía").withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.fail(s);
        }
        p.startUsingItem(mano);
        return InteractionResultHolder.consume(s);
    }

    /** Mete una dosis del inventario. */
    private static boolean recargar(Player p, ItemStack s) {
        if (p.isCreative()) {
            s.set(InfeccionRegistro.CARGA.get(), DOSIS);
            return true;
        }
        for (ItemStack c : p.getInventory().items)
            if (c.is(InfeccionItems.CURA.get())) {
                if (!p.level().isClientSide) {
                    c.shrink(1);
                    s.set(InfeccionRegistro.CARGA.get(), DOSIS);
                    p.level().playSound(null, p.blockPosition(), SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1, 0.8f);
                }
                return true;
            }
        return false;
    }

    @Override
    public int getUseDuration(ItemStack s, LivingEntity e) {
        return 72_000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack s) {
        return UseAnim.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity e, ItemStack s, int quedan) {
        Vec3 d = e.getLookAngle(), ojo = e.getEyePosition();
        Vec3 boca = ojo.add(d.scale(0.9)).add(d.cross(new Vec3(0, 1, 0)).normalize().scale(0.28)).add(0, -0.25, 0);
        if (level.isClientSide) {
            for (int i = 0; i < 7; i++) {
                Vec3 v = d.scale(0.55 + e.getRandom().nextDouble() * 0.25).add(e.getRandom().nextGaussian() * 0.05, e.getRandom().nextGaussian() * 0.05, e.getRandom().nextGaussian() * 0.05);
                level.addParticle(i % 3 == 0 ? ParticleTypes.CLOUD : ParticleTypes.SPLASH, boca.x, boca.y, boca.z, v.x, v.y, v.z);
                double t = 1 + e.getRandom().nextDouble() * 7;
                level.addParticle(GranadaEntity.AZUL, boca.x + d.x * t + e.getRandom().nextGaussian() * t * 0.09, boca.y + d.y * t + e.getRandom().nextGaussian() * t * 0.09, boca.z + d.z * t + e.getRandom().nextGaussian() * t * 0.09, 0, 0, 0);
            }
            return;
        }
        ServerLevel l = (ServerLevel) level;
        boolean gratis = e instanceof Player p && p.isCreative();
        if (!gratis) {
            int hay = ObjetoConEnergia.energia(s), c = carga(s);
            if (hay < GASTO || c <= 0 && !(e instanceof Player p && recargar(p, s))) {
                e.stopUsingItem();
                return;
            }
            ObjetoConEnergia.setEnergia(s, hay - GASTO);
            s.set(InfeccionRegistro.CARGA.get(), Math.max(0, carga(s) - 1));
        }
        if (quedan % 6 == 0)
            l.playSound(null, e.blockPosition(), InfeccionRegistro.SON_ROCIO.get(), SoundSource.PLAYERS, 0.8f, 1);
        if (quedan % 3 == 0)
            rociar(l, e, ojo, d);
    }

    /** Un cono por delante: cura a quien haya y el suelo al que llega. Dice cuántos bloques. */
    public static int rociar(ServerLevel l, LivingEntity e, Vec3 ojo, Vec3 d) {
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(ojo, ojo.add(d.scale(ALCANCE))).inflate(1.5), v -> v != e && v.isAlive())) {
            Vec3 a = v.getBoundingBox().getCenter().subtract(ojo);
            double lejos = a.length();
            if (lejos > ALCANCE + 1 || a.normalize().dot(d) < 0.86 && lejos > 2.2 || !e.hasLineOfSight(v))
                continue;
            if (v instanceof Mutado m)
                m.recibirCura(l, 5);
            else
                Contagio.bajar(v, 3, 0);
            v.clearFire();
        }
        var h = l.clip(new ClipContext(ojo, ojo.add(d.scale(ALCANCE)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, e));
        BlockPos c = h.getBlockPos();
        return Focos.de(l).limpiar(l, c, 2.4, 16);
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
    public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean otro) {
        return otro || !a.is(b.getItem());
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        energyTooltip(s, t);
        t.add(Component.literal("Cura dentro: " + carga(s) * 100 / DOSIS + " %").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Mantén el clic derecho: echa un chorro de cura").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Se recarga solo con la cura del inventario").withStyle(ChatFormatting.GRAY));
    }
}
