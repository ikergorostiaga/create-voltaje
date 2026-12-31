package com.voltaje.infeccion.cura;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.infeccion.LogrosInfeccion;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.bicho.MutadoEntity;
import com.voltaje.infeccion.foco.Foco;
import com.voltaje.infeccion.foco.Focos;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.red.Red;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** El escáner biológico: en la mano dice dónde está el corazón más cercano y cómo de enfermo está al que apuntas. */
public class EscanerItem extends Item implements ObjetoConEnergia {

    public static final int GASTO = 40, ALCANCE = 400, BUSCAR = 2_000;
    public static final TagKey<Structure> LABORATORIO = TagKey.create(Registries.STRUCTURE, VoltajeInfeccion.rl("laboratorio"));

    public EscanerItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return 100_000;
    }

    @Override
    public int getMaxTransferencia() {
        return 2_000;
    }

    /** Clic derecho: busca el laboratorio abandonado más cercano; el panel lleva hasta él mientras no haya un corazón despierto cerca. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!(level instanceof ServerLevel l))
            return InteractionResultHolder.success(s);
        if (!p.isCreative() && ObjetoConEnergia.energia(s) < BUSCAR) {
            p.displayClientMessage(Component.literal("El escáner no tiene energía").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(s);
        }
        if (!p.isCreative())
            ObjetoConEnergia.setEnergia(s, ObjetoConEnergia.energia(s) - BUSCAR);
        p.getCooldowns().addCooldown(this, 40);
        BlockPos hay = l.findNearestMapStructure(LABORATORIO, p.blockPosition(), 100, false);
        if (hay == null) {
            s.remove(VoltajeComponents.OBJETIVO.get());
            p.displayClientMessage(Component.literal("No hay ningún laboratorio cerca en esta dimensión").withStyle(ChatFormatting.RED), true);
            l.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.PLAYERS, 0.6f, 0.6f);
        } else {
            s.set(VoltajeComponents.OBJETIVO.get(), GlobalPos.of(l.dimension(), hay));
            p.displayClientMessage(Component.literal("Laboratorio X-13: " + com.voltaje.escaner.EscanerItem.texto(p, hay)).withStyle(ChatFormatting.GREEN), true);
            l.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.6f, 1.4f);
        }
        return InteractionResultHolder.success(s);
    }

    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int hueco, boolean elegido) {
        if (!(e instanceof ServerPlayer p) || p.connection == null || p.tickCount % 5 != 0 || !elegido && p.getOffhandItem() != s)
            return;
        int hay = ObjetoConEnergia.energia(s);
        if (!p.isCreative()) {
            if (hay < GASTO)
                return;
            ObjetoConEnergia.setEnergia(s, hay - GASTO);
        }
        PacketDistributor.sendToPlayer(p, leer(p));
    }

    public static Red.Lectura leer(ServerPlayer p) {
        Foco f = Focos.de(p.serverLevel()).cerca(p.blockPosition(), ALCANCE);
        LivingEntity v = apunta(p);
        float n = v == null ? 0 : v instanceof MutadoEntity m ? 100 - m.cura() : v instanceof Mutado ? 100 : Contagio.nivel(v);
        if (f != null)
            LogrosInfeccion.dar(p, "escaner");
        return new Red.Lectura(f == null ? BlockPos.ZERO : f.centro, f == null ? 0 : f.etapa(), f == null ? 0 : f.bloques(), f == null ? 0 : Math.round(f.avance() * 100), v == null ? -1 : v.getId(), n);
    }

    /** A quién mira, hasta 24 bloques. */
    private static LivingEntity apunta(ServerPlayer p) {
        Vec3 a = p.getEyePosition(), d = p.getLookAngle().scale(24), b = a.add(d);
        EntityHitResult h = ProjectileUtil.getEntityHitResult(p, a, b, p.getBoundingBox().expandTowards(d).inflate(1), e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator(), 24 * 24);
        return h != null && h.getEntity() instanceof LivingEntity v && p.hasLineOfSight(v) ? v : null;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean otro) {
        return otro || !a.is(b.getItem());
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
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        energyTooltip(s, t);
        t.add(Component.literal("En la mano: te lleva al corazón más cercano").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("y dice cómo de infectado está al que apuntas").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Clic derecho: busca un laboratorio abandonado (" + BUSCAR + " FE)").withStyle(ChatFormatting.DARK_GRAY));
    }
}
