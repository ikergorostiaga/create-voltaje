package com.voltaje.defensa.guerra;

import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Las reglas de la guerra de bases: qué pasa con los que caen, las explosiones y los compañeros. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID)
public class GuerraEventos {

    @SubscribeEvent
    public static void cadaTick(ServerTickEvent.Post event) {
        Guerras.get(event.getServer()).tick(event.getServer());
    }

    /** En plena batalla no se pierde lo que se lleva encima. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void alMorir(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && Guerras.get(p.server).batalla(p.getUUID()) != null)
            Guerras.get(p.server).caido(p);
    }

    /** Y se reaparece al lado del núcleo propio. */
    @SubscribeEvent
    public static void dondeReaparece(PlayerRespawnPositionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || event.isFromEndFight())
            return;
        Guerras gs = Guerras.get(p.server);
        if (gs.batalla(p.getUUID()) == null)
            return;
        GlobalPos n = gs.de(p.getUUID()).sitio;
        ServerLevel level = p.server.getLevel(n.dimension());
        if (level == null)
            return;
        Vec3 v = sitio(level, n.pos(), p);
        Vec3 mira = n.pos().getCenter().subtract(v);
        event.setDimensionTransition(new DimensionTransition(level, v, Vec3.ZERO, (float) Math.toDegrees(Math.atan2(-mira.x, mira.z)) + 180, 0, DimensionTransition.DO_NOTHING));
    }

    /** Un hueco cerca del núcleo, mejor a su misma altura. */
    private static Vec3 sitio(ServerLevel level, BlockPos n, ServerPlayer p) {
        for (int r = 2; r <= 5; r++)
            for (int dy = 1; dy >= -2; dy--)
                for (int i = 0; i < 8; i++) {
                    BlockPos b = n.offset((int) Math.round(Math.cos(i * Math.PI / 4) * r), dy, (int) Math.round(Math.sin(i * Math.PI / 4) * r));
                    if (level.getBlockState(b.below()).isFaceSturdy(level, b.below(), net.minecraft.core.Direction.UP)
                            && level.noCollision(p.getType().getDimensions().makeBoundingBox(b.getBottomCenter())) && level.getFluidState(b).isEmpty())
                        return b.getBottomCenter();
                }
        return new Vec3(n.getX() + 2.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING, n.getX() + 2, n.getZ()), n.getZ() + 0.5);
    }

    /** Unos segundos de respiro al volver. */
    @SubscribeEvent
    public static void alReaparecer(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && Guerras.get(p.server).batalla(p.getUUID()) != null)
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 3));
    }

    /** Entre compañeros no hay daño durante la batalla. */
    @SubscribeEvent
    public static void alRecibirDano(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getSource().getEntity() instanceof Player q && p != q
                && Guerras.companeros(p.level(), p.getUUID(), q.getUUID()) && Guerras.get(p.server).batalla(p.getUUID()) != null)
            event.setCanceled(true);
    }

    /** La dinamita y los zapadores también le quitan vida. */
    @SubscribeEvent
    public static void alExplotar(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel server))
            return;
        var quien = event.getExplosion().getIndirectSourceEntity();
        for (NucleoGuerraBlockEntity n : NucleoGuerraBlockEntity.cerca(server, event.getExplosion().center(), 6))
            n.golpe(server, 20, quien instanceof Player p ? p.getUUID() : null);
    }

    /** En creativo se rompería de un toque: en guerra, tampoco. */
    @SubscribeEvent
    public static void alRomper(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel server && server.getBlockEntity(event.getPos()) instanceof NucleoGuerraBlockEntity n && n.getFase() != Guerra.PAZ)
            event.setCanceled(true);
    }
}
