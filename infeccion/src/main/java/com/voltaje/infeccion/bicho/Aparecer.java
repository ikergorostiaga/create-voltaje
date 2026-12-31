package com.voltaje.infeccion.bicho;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.foco.Foco;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.AABB;

/** Los que salen de los focos: cuantos más bloques tiene, más y peores. */
public final class Aparecer {

    private Aparecer() {
    }

    /** De vez en cuando, si hay un jugador cerca y no hay ya demasiados. */
    public static void intentar(ServerLevel l, Foco f) {
        if (l.getDifficulty() == Difficulty.PEACEFUL || !l.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING))
            return;
        ServerPlayer cerca = null;
        for (ServerPlayer p : l.players())
            if (!p.isSpectator() && p.blockPosition().distSqr(f.centro) < 80 * 80)
                cerca = p;
        if (cerca == null)
            return;
        AABB zona = new AABB(f.centro).inflate(f.radio(l) + 20, 40, f.radio(l) + 20);
        int hay = l.getEntitiesOfClass(MutadoEntity.class, zona).size(), tope = Math.min(22, 3 + f.etapa() * 4);
        if (hay >= tope)
            return;
        // el guardián del corazón, a partir de la tercera etapa
        if (f.etapa() >= 3 && !f.defiende && l.random.nextInt(9) == 0 && l.getEntitiesOfClass(MutanteEntity.class, zona).size() < f.etapa() - 2) {
            BlockPos p = f.sitio(l);
            if (p != null && lejos(l, p, 12) && l.noCollision(InfeccionRegistro.MUTANTE.get().getSpawnAABB(p.getX() + 0.5, p.getY(), p.getZ() + 0.5))) {
                sacar(l, InfeccionRegistro.MUTANTE.get(), p, MobSpawnType.NATURAL);
                return;
            }
        }
        for (int i = 0; i < 1 + l.random.nextInt(f.etapa() > 2 ? 3 : 2) && hay + i < tope; i++) {
            BlockPos p = f.sitio(l);
            if (p == null || !lejos(l, p, 8))
                continue;
            int s = l.random.nextInt(100);
            EntityType<? extends Mob> que = s < 50 ? InfeccionRegistro.INFECTADO.get() : s < 68 ? InfeccionRegistro.BESTIA.get() : s < 86 || f.etapa() < 2 ? InfeccionRegistro.TREPADOR.get() : InfeccionRegistro.HINCHADO.get();
            Mob m = sacar(l, que, p, MobSpawnType.NATURAL);
            // si ha salido junto a un saco, el saco revienta
            if (m != null)
                for (BlockPos q : BlockPos.betweenClosed(p.offset(-2, -1, -2), p.offset(2, 1, 2)))
                    if (l.getBlockState(q).is(InfeccionBlocks.SACO.get())) {
                        l.destroyBlock(q.immutable(), false);
                        break;
                    }
        }
    }

    private static boolean lejos(ServerLevel l, BlockPos p, double d) {
        return l.getNearestPlayer(p.getX(), p.getY(), p.getZ(), d, false) == null;
    }

    /** Sale uno del suelo, con su charco de esporas. */
    @Nullable
    public static <T extends Mob> T sacar(ServerLevel l, EntityType<T> que, BlockPos p, MobSpawnType como) {
        T m = que.create(l);
        if (m == null)
            return null;
        BlockPos.MutableBlockPos q = p.mutable();
        for (int i = 0; i < 5 && !l.getBlockState(q).getCollisionShape(l, q).isEmpty(); i++)
            q.move(0, 1, 0);
        m.moveTo(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, l.random.nextFloat() * 360, 0);
        m.finalizeSpawn(l, l.getCurrentDifficultyAt(p), como, null);
        if (m instanceof BestiaEntity b)
            b.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(0.75 + l.random.nextDouble() * 0.6);
        l.addFreshEntity(m);
        l.sendParticles(Enfermedad.VERDE, m.getX(), m.getY(0.4), m.getZ(), 26, 0.5, 0.6, 0.5, 0.02);
        l.playSound(null, q, SoundEvents.SCULK_BLOCK_BREAK, SoundSource.HOSTILE, 1.4f, 0.6f);
        return m;
    }

    /** La onda que cura un foco: por donde pasa, los infectados vuelven a ser quienes eran. */
    public static void onda(ServerLevel l, Foco f) {
        double r = f.onda();
        if (r > 60)
            return;
        // el anillo de luz que se ve avanzar
        int n = (int) Math.min(90, 12 + r * 3);
        for (int i = 0; i < n; i++) {
            if (l.random.nextInt(3) != 0)
                continue;
            double a = i * Math.PI * 2 / n + l.random.nextDouble() * 0.2;
            double x = f.centro.getX() + 0.5 + Math.cos(a) * r, z = f.centro.getZ() + 0.5 + Math.sin(a) * r;
            int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
            if (Math.abs(y - f.centro.getY()) < 14)
                l.sendParticles(ParticleTypes.END_ROD, x, y + 0.3, z, 1, 0.1, 0.2, 0.1, 0.02);
        }
        if (l.getGameTime() % 5 != 0)
            return;
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(f.centro).inflate(r, 30, r), e -> e.isAlive() && e.position().distanceTo(f.centro.getCenter()) < r)) {
            if (e instanceof MutadoEntity m)
                m.recibirCura(l, 100);
            else if (e instanceof MutanteEntity m)
                m.recibirCura(l, 100);
            else if (!(e instanceof Mutado) && Contagio.nivel(e) > 0)
                Contagio.curar(e, 1200);
        }
    }
}
