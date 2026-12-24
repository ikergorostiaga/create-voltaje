package com.voltaje.espacio.pistola;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.red.Red;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que lleva cogido cada jugador con la pistola de gravedad, y lo que va volando después de lanzarlo. Solo en el servidor. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Agarre {

    private static final double ALCANCE = 14;
    private static final float FUERZA = 2.3f;
    private static final Map<ServerPlayer, Agarre> COGIDO = new WeakHashMap<>();
    private static final String LANZADO = "voltaje_espacio:lanzado";

    private final Entity que;
    private final boolean sinGravedad;
    private double lejos;

    private Agarre(Entity que, double lejos) {
        this.que = que;
        this.sinGravedad = que.isNoGravity();
        this.lejos = lejos;
    }

    /** En cada tick con el botón pulsado: coge lo que tenga delante o arrastra lo que ya lleva. */
    static void llevar(ServerPlayer p, ItemStack pistola) {
        Agarre a = COGIDO.get(p);
        if (a == null || a.que.isRemoved() || a.que.level() != p.level()) {
            a = p.getTicksUsingItem() % 4 == 1 ? coger(p) : null;
            if (a == null) {
                COGIDO.remove(p);
                return;
            }
            COGIDO.put(p, a);
            p.level().playSound(null, a.que, EspacioRegistro.SON_GRAVITON.get(), SoundSource.PLAYERS, 0.8f, 1.2f);
        }
        if (!gastar(p, pistola, PistolaGravedadItem.LLEVAR)) {
            soltar(p);
            p.stopUsingItem();
            return;
        }
        Entity e = a.que;
        a.lejos += (3.2 + e.getBbWidth() - a.lejos) * 0.12;
        Vec3 meta = p.getEyePosition().add(p.getLookAngle().scale(a.lejos)).subtract(0, e.getBbHeight() / 2, 0), d = meta.subtract(e.position());
        if (d.lengthSqr() > 20 * 20) {
            soltar(p);
            return;
        }
        e.setNoGravity(true);
        e.setDeltaMovement(d.scale(0.35));
        e.fallDistance = 0;
        e.hurtMarked = true;
        if (e instanceof FallingBlockEntity f)
            f.time = 1;
        if (p.tickCount % 2 == 0)
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Red.Rayo(p.getId(), e.getId()));
        if (p.tickCount % 12 == 0)
            p.level().playSound(null, p, EspacioRegistro.SON_GRAVITON.get(), SoundSource.PLAYERS, 0.4f, 1);
    }

    private static boolean gastar(ServerPlayer p, ItemStack s, int n) {
        if (p.isCreative())
            return true;
        int hay = ObjetoConEnergia.energia(s);
        if (hay < n)
            return false;
        ObjetoConEnergia.setEnergia(s, hay - n);
        return true;
    }

    private static Agarre coger(ServerPlayer p) {
        Vec3 ojo = p.getEyePosition(), lejos = ojo.add(p.getLookAngle().scale(ALCANCE));
        BlockHitResult b = p.level().clip(new ClipContext(ojo, lejos, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
        Vec3 fin = b.getType() == HitResult.Type.MISS ? lejos : b.getLocation();
        EntityHitResult g = ProjectileUtil.getEntityHitResult(p.level(), p, ojo, fin, new AABB(ojo, fin).inflate(1), Agarre::sePuede, 0.35f);
        if (g != null)
            return new Agarre(g.getEntity(), ojo.distanceTo(g.getLocation()));
        return b.getType() == HitResult.Type.MISS ? null : arrancar(p, b.getBlockPos(), ojo.distanceTo(fin));
    }

    /** Ni jugadores, ni jefes, ni cosas enormes. */
    private static boolean sePuede(Entity e) {
        return e.isAlive() && !(e instanceof Player) && !e.isSpectator() && !e.isPassenger() && e.getBbWidth() < 2.2f && e.getBbHeight() < 3
                && (e instanceof ItemEntity || e.isPickable()) && !(e instanceof LivingEntity v && v.getMaxHealth() > 120);
    }

    /** Arranca un bloque: sin nada dentro, no demasiado duro, y si se puede romper ahí. */
    private static Agarre arrancar(ServerPlayer p, BlockPos pos, double lejos) {
        ServerLevel level = p.serverLevel();
        BlockState st = level.getBlockState(pos);
        float dureza = st.getDestroySpeed(level, pos);
        if (st.isAir() || st.hasBlockEntity() || dureza < 0 || dureza > 25 || st.is(BlockTags.WITHER_IMMUNE) || !p.mayBuild() || !level.mayInteract(p, pos)
                || !st.isCollisionShapeFullBlock(level, pos) || NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, st, p)).isCanceled())
            return null;
        FallingBlockEntity f = FallingBlockEntity.fall(level, pos, st);
        f.dropItem = true;
        return new Agarre(f, lejos);
    }

    /** Lo deja caer donde está. */
    static void soltar(ServerPlayer p) {
        Agarre a = COGIDO.remove(p);
        if (a == null || a.que.isRemoved())
            return;
        a.que.setNoGravity(a.sinGravedad);
        a.que.hurtMarked = true;
    }

    /** Con clic izquierdo sale disparado hacia donde mira. */
    public static void lanzar(ServerPlayer p) {
        ItemStack s = p.getUseItem();
        Agarre a = COGIDO.get(p);
        if (!(s.getItem() instanceof PistolaGravedadItem) || a == null || a.que.isRemoved() || !gastar(p, s, PistolaGravedadItem.LANZAR))
            return;
        soltar(p);
        p.stopUsingItem();
        p.getCooldowns().addCooldown(s.getItem(), 8);
        Vec3 d = p.getLookAngle();
        a.que.setDeltaMovement(d.scale(FUERZA).add(0, 0.12, 0));
        a.que.hurtMarked = true;
        a.que.getPersistentData().putUUID(LANZADO, p.getUUID());
        a.que.getPersistentData().putInt(LANZADO + "_t", 50);
        if (a.que instanceof FallingBlockEntity f)
            f.setHurtsEntities(2, 30);
        ServerLevel level = p.serverLevel();
        level.playSound(null, p, EspacioRegistro.SON_LANZAR.get(), SoundSource.PLAYERS, 1.2f, 1);
        Vec3 b = a.que.getBoundingBox().getCenter();
        for (int i = 0; i < 24; i++) {
            double g = i * Math.PI / 12;
            Vec3 lado = new Vec3(Math.cos(g), Math.sin(g), 0).xRot(-p.getXRot() * net.minecraft.util.Mth.DEG_TO_RAD).yRot(-p.getYRot() * net.minecraft.util.Mth.DEG_TO_RAD);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, b.x, b.y, b.z, 0, lado.x + d.x, lado.y + d.y, lado.z + d.z, 0.35);
        }
        Logro.dar(p, "pistola_gravedad");
    }

    /** Lo que va volando hace daño a lo que se encuentra; si es un bicho y se estampa, también se lo hace él. */
    @SubscribeEvent
    public static void volando(EntityTickEvent.Post event) {
        Entity e = event.getEntity();
        if (e.level().isClientSide || !e.getPersistentData().hasUUID(LANZADO))
            return;
        var datos = e.getPersistentData();
        int queda = datos.getInt(LANZADO + "_t");
        UUID quien = datos.getUUID(LANZADO);
        double v = e.getDeltaMovement().length();
        ServerLevel level = (ServerLevel) e.level();
        Player p = level.getPlayerByUUID(quien);
        boolean choca = e.horizontalCollision || e.verticalCollision;
        if (queda % 2 == 0)
            level.sendParticles(ParticleTypes.PORTAL, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 4, 0.2, 0.2, 0.2, 0.1);
        if (v > 0.5)
            for (LivingEntity o : level.getEntitiesOfClass(LivingEntity.class, e.getBoundingBox().inflate(0.35), o -> o != e && o != p && o.isAlive())) {
                o.hurt(p != null ? level.damageSources().playerAttack(p) : level.damageSources().generic(), (float) (4 + v * 6));
                o.push(e.getDeltaMovement().x * 0.5, 0.25, e.getDeltaMovement().z * 0.5);
            }
        if (choca && e instanceof Mob m && queda < 48)
            m.hurt(p != null ? level.damageSources().playerAttack(p) : level.damageSources().flyIntoWall(), 8);
        if (choca && queda < 48 || queda <= 0) {
            datos.remove(LANZADO);
            datos.remove(LANZADO + "_t");
        } else
            datos.putInt(LANZADO + "_t", queda - 1);
    }
}
