package com.voltaje.enjambre.llegada;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Evolucion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** La llegada del alien: la cápsula cae del cielo, abre un cráter y de ella sale el enjambre. */
public final class Llegada {

    private static final int RADIO = 7;

    private Llegada() {
    }

    public static void empezar(ServerPlayer p, Cuerpo c) {
        ServerLevel l = p.serverLevel();
        if (l.dimensionType().hasCeiling()) {
            Evolucion.convertir(p, c);
            return;
        }
        float rumbo = p.getRandom().nextFloat() * 360;
        caer(p, c, buscar(l, p.blockPosition(), p.getRandom()), rumbo);
    }

    public static void caer(ServerPlayer p, Cuerpo c, BlockPos q, float rumbo) {
        ServerLevel l = p.serverLevel();
        c.llega = q;
        c.perdido = 0;
        c.masa = Cuerpo.AL_NACER;
        c.avisar();
        CapsulaEntity e = new CapsulaEntity(l, q, rumbo);
        p.teleportTo(l, e.getX(), e.getY(), e.getZ(), rumbo, 52);
        l.addFreshEntity(e);
        p.startRiding(e, true);
    }

    /** Un sitio llano, al aire libre, sin agua ni casas cerca. */
    private static BlockPos buscar(ServerLevel l, BlockPos de, RandomSource r) {
        for (int i = 0; i < 60; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 14 + r.nextDouble() * (20 + i);
            BlockPos q = alto(l, Mth.floor(de.getX() + Math.cos(a) * d), Mth.floor(de.getZ() + Math.sin(a) * d));
            if (vale(l, q))
                return q;
        }
        return alto(l, de.getX() + 6, de.getZ() + 6);
    }

    private static BlockPos alto(ServerLevel l, int x, int z) {
        l.getChunk(x >> 4, z >> 4);
        return new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static boolean vale(ServerLevel l, BlockPos q) {
        if (q.getY() <= l.getMinBuildHeight() + 6 || l.isVillage(q))
            return false;
        int bajo = q.getY(), sube = q.getY();
        for (int x = -RADIO; x <= RADIO; x += RADIO)
            for (int z = -RADIO; z <= RADIO; z += RADIO) {
                BlockPos s = alto(l, q.getX() + x, q.getZ() + z);
                if (!l.getBlockState(s.below()).getFluidState().isEmpty() || !l.getBlockState(s).getFluidState().isEmpty())
                    return false;
                bajo = Math.min(bajo, s.getY());
                sube = Math.max(sube, s.getY());
            }
        if (sube - bajo > 4)
            return false;
        for (BlockPos x : BlockPos.betweenClosed(q.offset(-RADIO, -4, -RADIO), q.offset(RADIO, 5, RADIO)))
            if (l.getBlockState(x).hasBlockEntity())
                return false;
        return true;
    }

    // ------------------------------------------------------------------ el golpe

    public static void estrellar(ServerLevel l, BlockPos q, @Nullable ServerPlayer p) {
        int fondo = crater(l, q);
        BlockPos base = new BlockPos(q.getX(), fondo, q.getZ());
        Direction cara = Direction.Plane.HORIZONTAL.getRandomDirection(l.random);
        l.setBlockAndUpdate(base, EnjambreBlocks.CAPSULA.getDefaultState().setValue(CapsulaBlock.FRENTE, cara));
        if (l.getBlockEntity(base) instanceof CapsulaBlockEntity be) {
            be.caliente = 1_200;
            be.sendData();
        }
        Vec3 m = base.getCenter();
        l.playSound(null, base, EnjambreRegistro.SON_IMPACTO.get(), SoundSource.PLAYERS, 5, 1);
        l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, m.x, m.y + 1, m.z, 3, 1, 0.5, 1, 0);
        l.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, m.x, m.y + 1, m.z, 40, 2.5, 1, 2.5, 0.03);
        l.sendParticles(ParticleTypes.LAVA, m.x, m.y + 1, m.z, 40, 2, 0.5, 2, 0);
        if (p == null)
            return;
        Cuerpo c = Cuerpo.de(p);
        c.llega = null;
        if (p.getVehicle() != null)
            p.stopRiding();
        // delante de la cápsula, mirándola
        BlockPos pie = alto(l, base.getX() + cara.getStepX() * 3, base.getZ() + cara.getStepZ() * 3);
        p.teleportTo(l, pie.getX() + 0.5, pie.getY(), pie.getZ() + 0.5, cara.getOpposite().toYRot(), 8);
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        Evolucion.convertir(p, c);
        c.masa = Cuerpo.AL_NACER;
        p.setRespawnPosition(l.dimension(), pie, cara.toYRot(), true, false);
        Red.efecto(l, Red.IMPACTO, p, m, 14, c.color);
        c.decir(80, "Hemos caído. Somos muchos, y somos uno");
        c.decir(190, "Nos falta masa. Mantén la R mirando un bloque para absorberlo");
        c.decir(330, "Los trozos que brillan en el cráter son de nuestra nave. Empieza por esos");
        c.decir(520, "La cápsula guarda un poco de masa. Tócala con la mano vacía");
    }

    /** Un cuenco quemado, con el borde levantado. Devuelve la altura del fondo, donde se posa la cápsula. */
    private static int crater(ServerLevel l, BlockPos q) {
        RandomSource r = l.random;
        List<BlockState> tierra = new ArrayList<>();
        List<BlockPos> forro = new ArrayList<>();
        int fondo = q.getY();
        for (int x = -RADIO - 2; x <= RADIO + 2; x++)
            for (int z = -RADIO - 2; z <= RADIO + 2; z++) {
                double d = Math.sqrt(x * x + z * z) + (r.nextDouble() - 0.5) * 0.9;
                int cx = q.getX() + x, cz = q.getZ() + z;
                if (d > RADIO) {
                    // el borde, con la tierra que ha saltado
                    BlockPos b = alto(l, cx, cz);
                    if (d < RADIO + 1.8 && r.nextInt(3) > 0 && l.getBlockState(b.below()).isFaceSturdy(l, b.below(), Direction.UP) && l.getBlockState(b).canBeReplaced())
                        l.setBlock(b, (r.nextBoolean() ? Blocks.COARSE_DIRT : Blocks.BLACKSTONE).defaultBlockState(), Block.UPDATE_CLIENTS);
                    continue;
                }
                int hondo = (int) Math.round(3.6 * (1 - d * d / (RADIO * RADIO)) + 0.4), piso = q.getY() - hondo;
                for (int y = q.getY() + 14; y >= piso; y--) {
                    BlockPos b = new BlockPos(cx, y, cz);
                    BlockState st = l.getBlockState(b);
                    if (st.isAir() || st.hasBlockEntity() || st.getDestroySpeed(l, b) < 0)
                        continue;
                    if (y < q.getY() && tierra.size() < 60)
                        tierra.add(st);
                    l.setBlock(b, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
                BlockPos s = new BlockPos(cx, piso - 1, cz);
                BlockState bajo = l.getBlockState(s);
                if (bajo.hasBlockEntity() || bajo.getDestroySpeed(l, s) < 0)
                    continue;
                double k = d / RADIO + (r.nextDouble() - 0.5) * 0.35;
                l.setBlock(s, (k < 0.28 ? r.nextInt(3) == 0 ? Blocks.BLACKSTONE : Blocks.MAGMA_BLOCK : k < 0.62 ? r.nextBoolean() ? Blocks.BLACKSTONE : Blocks.SMOOTH_BASALT : k < 0.85 ? r.nextBoolean() ? Blocks.TUFF : Blocks.COBBLED_DEEPSLATE : Blocks.COARSE_DIRT)
                        .defaultBlockState(), Block.UPDATE_ALL);
                if (x == 0 && z == 0)
                    fondo = piso;
                else if (d > 2.4 && d < RADIO - 0.8)
                    forro.add(s);
            }
        // los trozos de la nave, clavados en las paredes
        for (int i = 0; i < 9 && !forro.isEmpty(); i++) {
            BlockPos b = forro.remove(r.nextInt(forro.size()));
            l.setBlock(i % 3 == 0 ? b.above() : b, EnjambreBlocks.ALEACION.getDefaultState(), Block.UPDATE_ALL);
        }
        // y lo que sale volando
        for (int i = 0; i < 22 && !tierra.isEmpty(); i++) {
            double a = r.nextDouble() * Math.PI * 2, f = 0.25 + r.nextDouble() * 0.4;
            BlockState st = tierra.get(r.nextInt(tierra.size()));
            if (!st.getFluidState().isEmpty() || !st.isCollisionShapeFullBlock(l, q))
                continue;
            FallingBlockEntity e = FallingBlockEntity.fall(l, q.offset((int) Math.round(Math.cos(a) * 2), 3, (int) Math.round(Math.sin(a) * 2)), st);
            e.dropItem = false;
            e.setDeltaMovement(Math.cos(a) * f, 0.6 + r.nextDouble() * 0.5, Math.sin(a) * f);
            e.hurtMarked = true;
        }
        return fondo;
    }

    /** Para las pruebas: ¿está viajando? */
    public static boolean cayendo(Entity e) {
        return e.getVehicle() instanceof CapsulaEntity;
    }
}
