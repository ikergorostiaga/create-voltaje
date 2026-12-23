package com.voltaje.defensa.tren;

import java.util.Comparator;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.nucleo.GusanoEntity;
import com.voltaje.defensa.torreta.AmetralladoraBlockEntity;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * La torreta montada en un tren, un carro o cualquier estructura que se mueva de Create. No gasta energía: coge las cajas de
 * balas de los cofres y barriles que lleve la propia estructura.
 */
public class TorretaTrenMovimiento implements MovementBehaviour {

    /** Altura a la que gira la cabeza, desde el centro del bloque. */
    static final double PIVOTE = 13 / 16.0 - 0.5;
    private static final int CADENCIA = 4;
    private static final float DANO = 4;

    /** Lo que recuerda cada torreta mientras se mueve: a quién apunta y, en el juego del jugador, hacia dónde mira. */
    public static class Mira {
        @Nullable
        public LivingEntity objetivo;
        int espera = 0;
        public int reloj = 0, ultimo = -100;
        public float giro, giroAntes, incl, inclAntes;
    }

    public static Mira mira(MovementContext c) {
        if (!(c.temporaryData instanceof Mira))
            c.temporaryData = new Mira();
        return (Mira) c.temporaryData;
    }

    @Override
    public boolean disableBlockEntityRendering() {
        return true;
    }

    @Override
    public void tick(MovementContext c) {
        if (c.world == null || c.position == null || c.contraption.entity == null)
            return;
        Mira m = mira(c);
        m.reloj++;
        Vec3 aqui = c.position.add(0, PIVOTE, 0);
        if (m.objetivo != null && !vale(c, aqui, m.objetivo))
            m.objetivo = null;
        if (m.objetivo == null && m.reloj % 5 == 0)
            m.objetivo = c.world.getEntitiesOfClass(LivingEntity.class, new AABB(aqui, aqui).inflate(TorretaTrenBlockEntity.ALCANCE), e -> vale(c, aqui, e)).stream()
                    .min(Comparator.comparingDouble(e -> e.distanceToSqr(aqui))).orElse(null);
        if (c.world.isClientSide) {
            girar(c, m, aqui);
            return;
        }
        if (m.espera > 0)
            m.espera--;
        if (m.objetivo == null || m.espera > 0 || !(c.world instanceof ServerLevel server) || !gastarBala(c))
            return;
        m.espera = CADENCIA;
        LivingEntity e = m.objetivo;
        CompoundTag datos = c.blockEntityData;
        UUID dueno = datos != null && datos.hasUUID("Dueno") ? datos.getUUID("Dueno") : null;
        Danos.golpear(server, e, DANO * (1 + 0.25f * (datos == null ? 0 : datos.getInt("MejDano"))), dueno);
        Vec3 a = e.getBoundingBox().getCenter(), d = a.subtract(aqui).normalize(), boca = aqui.add(d.scale(0.9));
        server.sendParticles(ParticleTypes.CRIT, a.x, a.y, a.z, 3, 0.15, 0.2, 0.15, 0.1);
        server.sendParticles(ParticleTypes.SMALL_FLAME, boca.x, boca.y, boca.z, 2, 0.03, 0.03, 0.03, 0.02);
        // la trazadora
        double largo = a.distanceTo(boca);
        for (double x = 1.5; x < largo; x += 2.5)
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, boca.x + d.x * x, boca.y + d.y * x, boca.z + d.z * x, 1, 0, 0, 0, 0);
        server.playSound(null, aqui.x, aqui.y, aqui.z, DefensaRegistro.SON_BALA.get(), SoundSource.BLOCKS, 0.6f, 0.95f + server.random.nextFloat() * 0.1f);
    }

    private static boolean vale(MovementContext c, Vec3 aqui, LivingEntity e) {
        if (!e.isAlive() || e.isRemoved() || !(e instanceof Enemy) || e instanceof NeutralMob n && !n.isAngry() || e instanceof GusanoEntity g && g.enterrado())
            return false;
        Vec3 a = e.getBoundingBox().getCenter();
        if (a.distanceToSqr(aqui) > TorretaTrenBlockEntity.ALCANCE * TorretaTrenBlockEntity.ALCANCE)
            return false;
        return c.world.clip(new ClipContext(aqui, a, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    /** Una bala de la caja abierta; si no queda, abre otra de las que llevan los cofres del tren o de las que tenía dentro. */
    private static boolean gastarBala(MovementContext c) {
        int quedan = c.data.getInt("Balas");
        if (quedan <= 0) {
            if (!cogerCaja(c))
                return false;
            quedan = AmetralladoraBlockEntity.POR_CAJA;
        }
        c.data.putInt("Balas", quedan - 1);
        return true;
    }

    private static boolean cogerCaja(MovementContext c) {
        IItemHandler cofres = c.contraption.getStorage().getAllItems();
        for (int i = 0; i < cofres.getSlots(); i++)
            if (cofres.getStackInSlot(i).is(DefensaItems.BALAS.get()) && !cofres.extractItem(i, 1, false).isEmpty())
                return true;
        CompoundTag datos = c.blockEntityData;
        if (datos != null && datos.getInt("Cargador") > 0) {
            // las que quedaban sueltas en la torreta
            c.data.putInt("Balas", datos.getInt("Cargador"));
            datos.putInt("Cargador", 0);
            return true;
        }
        // y las cajas que llevara dentro al montarla
        ListTag dentro = datos == null ? new ListTag() : datos.getCompound("Items").getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < dentro.size(); i++) {
            CompoundTag caja = dentro.getCompound(i);
            if (!caja.getString("id").equals(DefensaItems.BALAS.getId().toString()) || caja.getInt("count") <= 0)
                continue;
            caja.putInt("count", caja.getInt("count") - 1);
            if (caja.getInt("count") <= 0)
                dentro.remove(i);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ en el juego de cada uno

    /** Gira la cabeza hacia el enemigo, contando con hacia dónde va el tren. */
    private static void girar(MovementContext c, Mira m, Vec3 aqui) {
        m.giroAntes = m.giro;
        m.inclAntes = m.incl;
        float giro = m.giro + 0.03f, incl = 0;
        if (m.objetivo != null) {
            Vec3 d = c.contraption.entity.reverseRotation(m.objetivo.getBoundingBox().getCenter().subtract(aqui), 1);
            giro = (float) Mth.atan2(-d.x, -d.z);
            incl = (float) Mth.atan2(d.y, d.horizontalDistance());
        }
        float dif = giro - m.giro;
        while (dif > Math.PI)
            dif -= Mth.TWO_PI;
        while (dif < -Math.PI)
            dif += Mth.TWO_PI;
        m.giro += Mth.clamp(dif, -0.4f, 0.4f);
        m.incl += Mth.clamp(incl - m.incl, -0.2f, 0.2f);
        if (Math.abs(m.giro) > Math.PI) {
            float v = m.giro > 0 ? -Mth.TWO_PI : Mth.TWO_PI;
            m.giro += v;
            m.giroAntes += v;
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderInContraption(MovementContext c, VirtualRenderWorld mundo, ContraptionMatrices matrices, MultiBufferSource buffer) {
        com.voltaje.defensa.client.TorretaTrenDibujo.dibujar(c, mundo, matrices, buffer);
    }
}
