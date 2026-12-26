package com.voltaje.espacio.europa;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Cuándo salta un géiser. Sale de la hora del mundo y del sitio, así que en el servidor y en cada juego salta a la vez sin avisarse. */
public class GeiserBlockEntity extends BlockEntity {

    /** Cada cuánto salta, lo que dura y con cuánto tiempo avisa, en ticks. */
    public static final int CADA = 620, DURA = 120, AVISO = 50;
    /** Hasta dónde empuja, y a cuánto como mucho. */
    private static final double ALTO = 14, EMPUJE = 1.05;
    /** El reloj, cuando el del mundo está parado (en Ponder). */
    private int demo = -1;

    public GeiserBlockEntity(BlockEntityType<?> tipo, BlockPos pos, BlockState st) {
        super(tipo, pos, st);
    }

    /** En qué momento está: de 0 a DURA saltando, y a partir de CADA - AVISO, a punto. */
    public int fase() {
        if (demo >= 0)
            return demo;
        long mezcla = worldPosition.asLong() * 0x9E3779B97F4A7C15L;
        return (int) Math.floorMod(level.getGameTime() + (mezcla >>> 40), (long) CADA);
    }

    /** Para que salte ahora (en Ponder y en las pruebas). */
    public void saltar() {
        demo = CADA - AVISO;
    }

    void tick() {
        if (level == null)
            return;
        if (demo >= 0 && ++demo >= CADA)
            demo = 0;
        else if (demo == DURA)
            demo = -1;
        int f = fase();
        boolean salta = f < DURA, avisa = f >= CADA - AVISO;
        if (!salta && !avisa)
            return;
        Vec3 c = Vec3.atBottomCenterOf(worldPosition).add(0, 1, 0);
        if (level.isClientSide) {
            dibujar(c, salta, f);
            return;
        }
        if (f == 0)
            level.playSound(null, worldPosition, EspacioRegistro.SON_GEISER.get(), SoundSource.BLOCKS, 3, 0.9f + level.random.nextFloat() * 0.2f);
        if (!salta || f > DURA - 15)
            return;
        for (Entity e : level.getEntitiesOfClass(Entity.class, new AABB(worldPosition).move(0, 1, 0).inflate(0.45, 0, 0.45).expandTowards(0, ALTO, 0), e -> !e.isSpectator() && e.isPushable() || e.getType() == net.minecraft.world.entity.EntityType.ITEM)) {
            Vec3 v = e.getDeltaMovement();
            if (v.y < EMPUJE)
                e.setDeltaMovement(v.x, Math.min(EMPUJE, Math.max(v.y, 0) + 0.24), v.z);
            e.fallDistance = 0;
            e.hurtMarked = true;
            e.clearFire();
            if (e instanceof ServerPlayer p)
                Logro.dar(p, "geiser");
        }
    }

    private void dibujar(Vec3 c, boolean salta, int f) {
        RandomSource r = level.random;
        if (!salta) {
            level.addParticle(ParticleTypes.CLOUD, true, c.x + (r.nextDouble() - 0.5) * 0.7, c.y, c.z + (r.nextDouble() - 0.5) * 0.7, 0, 0.05 + r.nextDouble() * 0.08, 0);
            return;
        }
        // más fuerte al principio, y se va apagando
        double k = Math.min(1, (DURA - f) / 60.0);
        for (int i = 0; i < 4 + 12 * k; i++) {
            double a = r.nextDouble() * Math.PI * 2, abre = 0.03 + 0.05 * r.nextDouble(), sube = (0.7 + r.nextDouble() * 1.5) * (0.35 + 0.65 * k);
            level.addParticle(r.nextInt(3) == 0 ? ParticleTypes.SNOWFLAKE : ParticleTypes.CLOUD, true, c.x + Math.cos(a) * 0.25, c.y + r.nextDouble() * 1.5, c.z + Math.sin(a) * 0.25, Math.cos(a) * abre, sube, Math.sin(a) * abre);
        }
        // y lo que cae alrededor, ya helado
        for (int i = 0; i < 3; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 1 + r.nextDouble() * 6;
            level.addParticle(ParticleTypes.SNOWFLAKE, true, c.x + Math.cos(a) * d, c.y + 8 + r.nextDouble() * 10 * k, c.z + Math.sin(a) * d, 0, -0.05, 0);
        }
    }
}
