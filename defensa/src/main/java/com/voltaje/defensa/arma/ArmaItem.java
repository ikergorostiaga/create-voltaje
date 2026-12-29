package com.voltaje.defensa.arma;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.camuflaje.Camuflaje;
import com.voltaje.defensa.ovni.PlasmaEntity;
import com.voltaje.defensa.vehiculo.CoheteEntity;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Un arma de mano: clic izquierdo dispara, clic derecho apunta y la tecla de recargar mete munición del inventario. Los clics
 * los lleva el juego de cada jugador (ArmasCliente), que avisa al servidor con {@link ArmaPayload}.
 */
public class ArmaItem extends Item {

    /** En qué tick disparó cada uno por última vez, para que nadie dispare más deprisa de la cuenta. */
    private static final Map<UUID, Integer> ULTIMO = new HashMap<>();

    public final TipoArma tipo;
    private final String[] lineas;

    public ArmaItem(Properties p, TipoArma tipo, String... lineas) {
        super(p.stacksTo(1));
        this.tipo = tipo;
        this.lineas = lineas;
    }

    public static int balas(ItemStack s) {
        return s.getItem() instanceof FusilPlasmaItem ? ObjetoConEnergia.energia(s) / FusilPlasmaItem.FE : s.getOrDefault(DefensaRegistro.MUNICION.get(), 0);
    }

    // ------------------------------------------------------------------ en el servidor

    static void disparar(ServerPlayer p, boolean apunta) {
        ItemStack s = p.getMainHandItem();
        if (!(s.getItem() instanceof ArmaItem a) || p.isSpectator() || !p.isAlive() || p.getCooldowns().isOnCooldown(a))
            return;
        int ahora = p.server.getTickCount();
        Integer antes = ULTIMO.get(p.getUUID());
        // un tick de margen: los avisos no siempre llegan a compás
        if (antes != null && ahora >= antes && ahora - antes < a.tipo.cadencia - 1)
            return;
        if (balas(s) <= 0) {
            recargar(p);
            return;
        }
        ULTIMO.put(p.getUUID(), ahora);
        if (!p.isCreative())
            gastar(s);
        a.fuego(p.serverLevel(), p, apunta);
        Camuflaje.descubrir(p, 100);
    }

    private static void gastar(ItemStack s) {
        if (s.getItem() instanceof FusilPlasmaItem)
            ObjetoConEnergia.setEnergia(s, ObjetoConEnergia.energia(s) - FusilPlasmaItem.FE);
        else
            s.set(DefensaRegistro.MUNICION.get(), balas(s) - 1);
    }

    private void fuego(ServerLevel server, ServerPlayer p, boolean apunta) {
        Vec3 ojo = p.getEyePosition();
        // el que dispara ya lo ha oído en su juego
        server.playSound(p, p.getX(), p.getEyeY(), p.getZ(), tipo.sonido(), SoundSource.PLAYERS, tipo == TipoArma.ESCOPETA ? 1.4f : 1.1f, 0.95f + server.random.nextFloat() * 0.1f);
        if (tipo == TipoArma.LANZACOHETES) {
            Vec3 d = p.getViewVector(1), lado = d.cross(new Vec3(0, 1, 0)).normalize().scale(0.28);
            BlockHitResult b = server.clip(new ClipContext(ojo, ojo.add(d.scale(tipo.alcance)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            CoheteEntity c = new CoheteEntity(DefensaRegistro.COHETE.get(), server);
            c.lanzar(ojo.add(d.scale(0.9)).add(lado), b.getLocation(), p, tipo.dano);
            server.addFreshEntity(c);
            Vec3 atras = ojo.subtract(d.scale(0.9)).add(lado);
            server.sendParticles(ParticleTypes.CLOUD, atras.x, atras.y, atras.z, 14, 0.15, 0.1, 0.15, 0.08);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new TiroPayload(p.getId(), List.of(), tipo.ordinal()));
            return;
        }
        if (tipo == TipoArma.PLASMA) {
            Vec3 d = Vec3.directionFromRotation(p.getXRot() + (float) server.random.nextGaussian() * (apunta ? 0.1f : 0.5f), p.getYRot() + (float) server.random.nextGaussian() * (apunta ? 0.1f : 0.5f));
            BlockHitResult b = server.clip(new ClipContext(ojo, ojo.add(d.scale(tipo.alcance)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            Vec3 lado = d.cross(new Vec3(0, 1, 0)).normalize().scale(apunta ? 0 : 0.22);
            PlasmaEntity.lanzar(server, p, ojo.add(d.scale(0.8)).add(lado).add(0, -0.12, 0), b.getLocation(), 3, tipo.dano, 1.3f, true);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new TiroPayload(p.getId(), List.of(), tipo.ordinal()));
            return;
        }
        float abre = tipo.dispersion * (apunta ? 0.3f : p.isCrouching() ? 0.7f : p.isSprinting() ? 1.6f : 1);
        Map<LivingEntity, Float> dados = new HashMap<>();
        List<Vec3> fines = new java.util.ArrayList<>();
        for (int i = 0; i < tipo.perdigones; i++) {
            Vec3 d = Vec3.directionFromRotation(p.getXRot() + (float) server.random.nextGaussian() * abre * 0.5f, p.getYRot() + (float) server.random.nextGaussian() * abre * 0.5f);
            Vec3 fin = ojo.add(d.scale(tipo.alcance));
            BlockHitResult b = server.clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            if (b.getType() != HitResult.Type.MISS)
                fin = b.getLocation();
            EntityHitResult dado = ProjectileUtil.getEntityHitResult(server, p, ojo, fin, new AABB(ojo, fin).inflate(1), e -> vale(p, e), 0.15f);
            Entity blanco = dado == null ? null : dado.getEntity();
            if (blanco instanceof net.neoforged.neoforge.entity.PartEntity<?> parte)
                blanco.hurt(server.damageSources().source(Danos.DISPARO, p), tipo.dano);
            else if (blanco instanceof LivingEntity e) {
                fin = dado.getLocation();
                // de lejos, los perdigones pierden fuerza; a la cabeza hace más
                float k = tipo.perdigones > 1 ? (float) Math.max(0.4, 1.2 - ojo.distanceTo(fin) / tipo.alcance) : 1;
                boolean cabeza = e.getBbHeight() < 3 && fin.y > e.getY() + e.getBbHeight() * 0.8;
                dados.merge(e, tipo.dano * k * (cabeza ? 1.6f : 1), Float::sum);
            } else if (b.getType() != HitResult.Type.MISS) {
                BlockState st = server.getBlockState(BlockPos.containing(b.getBlockPos().getCenter()));
                Danos.enBloque(server, fin, d, tipo.dano, p.getUUID());
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), fin.x, fin.y, fin.z, 3, 0.03, 0.03, 0.03, 0.05);
            }
            fines.add(fin);
        }
        dados.forEach((e, dano) -> {
            Danos.disparo(server, e, dano, p);
            if (tipo == TipoArma.ESCOPETA || tipo == TipoArma.TRABUCO)
                e.knockback(tipo == TipoArma.TRABUCO ? 1.6 : 0.7, p.getX() - e.getX(), p.getZ() - e.getZ());
            PacketDistributor.sendToPlayer(p, new ImpactoPayload(!e.isAlive()));
        });
        if (tipo == TipoArma.TRABUCO) {
            Vec3 d = p.getViewVector(1), b = ojo.add(d.scale(1.3)).add(0, -0.2, 0);
            server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, b.x, b.y, b.z, 4, 0.12, 0.1, 0.12, 0.015);
            server.sendParticles(ParticleTypes.LARGE_SMOKE, b.x, b.y, b.z, 12, 0.2, 0.15, 0.2, 0.05);
            // el culatazo empuja al que dispara
            p.push(-d.x * 0.35, 0.06, -d.z * 0.35);
            p.hurtMarked = true;
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new TiroPayload(p.getId(), fines, tipo.ordinal()));
    }

    private static boolean vale(Player p, Entity e) {
        if (e == p || !e.isAlive() || !e.isPickable() || e.isPassengerOfSameVehicle(p))
            return false;
        return e instanceof net.neoforged.neoforge.entity.PartEntity<?> || e instanceof LivingEntity && !(e instanceof Player o && (o.isSpectator() || !p.canHarmPlayer(o)));
    }

    /** Llena el cargador con la munición que lleve encima. */
    static void recargar(ServerPlayer p) {
        ItemStack s = p.getMainHandItem();
        if (!(s.getItem() instanceof ArmaItem a) || p.getCooldowns().isOnCooldown(a))
            return;
        if (a instanceof FusilPlasmaItem f) {
            if (p.isCreative())
                ObjetoConEnergia.setEnergia(s, f.getCapacidad());
            else if (balas(s) <= 0) {
                p.displayClientMessage(Component.literal("Sin batería: ponlo en un cargador").withStyle(ChatFormatting.RED), true);
                p.playNotifySound(SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6f, 1.5f);
                p.getCooldowns().addCooldown(a, 8);
            }
            return;
        }
        TipoArma t = a.tipo;
        int tiene = balas(s), cajas = (t.cargador - tiene + t.porCaja - 1) / t.porCaja;
        if (cajas <= 0)
            return;
        int cogidas = p.isCreative() ? cajas : 0;
        for (int i = 0; i < p.getInventory().getContainerSize() && cogidas < cajas; i++) {
            ItemStack m = p.getInventory().getItem(i);
            if (!m.is(t.municion()))
                continue;
            int n = Math.min(m.getCount(), cajas - cogidas);
            m.shrink(n);
            cogidas += n;
        }
        if (cogidas == 0) {
            p.displayClientMessage(Component.literal("Sin munición: necesitas ").append(t.municion().getDescription()).withStyle(ChatFormatting.RED), true);
            p.playNotifySound(SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6f, 1.5f);
            p.getCooldowns().addCooldown(a, 8);
            return;
        }
        s.set(DefensaRegistro.MUNICION.get(), Math.min(t.cargador, tiene + cogidas * t.porCaja));
        p.getCooldowns().addCooldown(a, t.recarga);
        p.serverLevel().playSound(null, p.getX(), p.getY(), p.getZ(), DefensaRegistro.SON_RECARGA.get(), SoundSource.PLAYERS, 0.8f, 24f / t.recarga * 0.3f + 0.75f);
    }

    // ------------------------------------------------------------------ el objeto

    /** Con un arma en la mano los clics no rompen bloques ni dan puñetazos. */
    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return true;
    }

    /** Al gastar balas no hace el gesto de sacarla otra vez. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack antes, ItemStack ahora, boolean cambiaHueco) {
        return cambiaHueco || antes.getItem() != ahora.getItem();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return balas(stack) < tipo.cargador;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13f * balas(stack) / tipo.cargador);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xF0B030;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Cargador: " + balas(stack) + " / " + tipo.cargador).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Daño: " + (tipo.perdigones > 1 ? tipo.perdigones + " x " : "") + Math.round(tipo.dano)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Munición: ").append(tipo.municion().getDescription()).withStyle(ChatFormatting.GRAY));
        for (String l : lineas)
            tooltip.add(Component.literal(l).withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Clic izquierdo dispara y clic derecho apunta").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Recargar: ").append(Component.keybind("key.voltaje_defensa.recargar")).withStyle(ChatFormatting.DARK_GRAY));
    }
}
