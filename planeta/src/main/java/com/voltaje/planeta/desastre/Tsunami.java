package com.voltaje.planeta.desastre;

import org.jetbrains.annotations.Nullable;

import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Un tsunami: una pared de agua que sale del mar, entra tierra adentro y luego se retira. El agua que deja es de mentira: cada bloque sabe
 * cuándo tiene que irse, así que nunca se queda el mundo inundado.
 */
public class Tsunami extends Desastre {

    /** De cuántos bloques mar adentro sale. */
    public static final int SALE = 46;
    public static final double RAPIDEZ = 0.42;

    /** Lo que ha avanzado desde donde salió. */
    private double avance = 0;
    @Nullable
    private OlaEntity ola;
    private int cajas = 0;

    public Tsunami(int fuerza, int espera, Vec3 sitio, Vec3 meta, double rumbo) {
        super(Tipo.TSUNAMI, fuerza, espera, sitio, meta, rumbo);
    }

    public static int ancho(int fuerza) {
        return 52 + fuerza * 9;
    }

    /** Lo que entra tierra adentro. */
    public static int entra(int fuerza) {
        return 50 + fuerza * 24;
    }

    @Override
    public double alcance() {
        return ancho(fuerza) / 2.0;
    }

    private Direction hacia() {
        return Direction.getNearest(Math.cos(rumbo), 0, Math.sin(rumbo));
    }

    /** Lo que levanta la ola sobre el mar cuando lleva ese camino hecho: crece al llegar a la orilla y luego se va quedando en nada. */
    public double alto(double hecho) {
        double h = Tipo.ola(fuerza);
        if (hecho < SALE)
            return h * (0.35 + 0.65 * Mth.clamp(hecho / SALE, 0, 1));
        return h * Math.pow(Math.max(0, 1 - (hecho - SALE) / entra(fuerza)), 0.7);
    }

    @Override
    protected void empezar(ServerLevel l) {
        l.playSound(null, sitio.x, sitio.y + 4, sitio.z, PlanetaRegistro.SON_OLA.get(), SoundSource.AMBIENT, 12, 0.8f);
    }

    @Override
    protected boolean seguir(ServerLevel l) {
        int antes = Mth.floor(avance);
        avance += RAPIDEZ;
        Direction d = hacia();
        sitio = sitio.add(d.getStepX() * RAPIDEZ, 0, d.getStepZ() * RAPIDEZ);
        double alto = alto(avance);
        if (Mth.floor(avance) != antes)
            fila(l, Mth.floor(avance), d);
        if (edad % 4 == 0)
            empujar(l, d, alto);
        if (edad % 20 == 0) {
            Red.temblar(l, sitio, 0.25f + 0.1f * fuerza, 30, 90);
            l.playSound(null, sitio.x, sitio.y + 3, sitio.z, PlanetaRegistro.SON_OLA.get(), SoundSource.AMBIENT, 9, 0.85f + l.random.nextFloat() * 0.2f);
        }
        boolean acaba = alto < 0.8;
        if (!acaba && (ola == null || ola.isRemoved()) && l.isPositionEntityTicking(BlockPos.containing(sitio))) {
            ola = PlanetaRegistro.OLA.get().create(l);
            ola.moveTo(sitio.x, sitio.y, sitio.z, d.toYRot(), 0);
            l.addFreshEntity(ola);
        }
        if (ola != null && !ola.isRemoved())
            ola.poner(sitio, ancho(fuerza), (float) alto);
        if (acaba) {
            quitar(l);
            for (ServerPlayer p : l.players())
                if (p.isAlive() && !p.isSpectator() && p.position().subtract(meta).horizontalDistance() < 120)
                    LogrosPlaneta.dar(p, "tsunami");
        }
        return acaba;
    }

    @Override
    public void quitar(ServerLevel l) {
        if (ola != null)
            ola.discard();
        ola = null;
    }

    /** Llena de agua la fila a la que acaba de llegar, de arriba abajo, hasta donde haya techo o suelo. */
    private void fila(ServerLevel l, int hecho, Direction d) {
        RandomSource r = l.getRandom();
        Direction lado = d.getClockWise();
        int medio = ancho(fuerza) / 2, mar = Mth.floor(sitio.y) - 1;
        double alto = alto(hecho);
        // cuando la ola llega a lo más hondo, el agua empieza a volver al mar: se va primero la de más adentro
        int falta = Math.max(0, SALE + entra(fuerza) - hecho), queda = 60 + (int) (falta / RAPIDEZ + falta);
        boolean rompe = Proteccion.rompe(l);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int u = -medio; u <= medio; u++) {
            double borde = 1 - Math.pow(Math.abs(u) / (medio + 1.0), 4);
            int arriba = mar + (int) Math.round(alto * borde);
            int x = Mth.floor(sitio.x) + lado.getStepX() * u, z = Mth.floor(sitio.z) + lado.getStepZ() * u;
            p.set(x, arriba, z);
            if (!l.isLoaded(p))
                continue;
            int suelo = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            // los troncos y las casas asoman, así que se baja desde arriba del todo; el monte más alto que la ola se queda seco
            for (int y = arriba; y > mar - 12; y--) {
                p.setY(y);
                BlockState st = l.getBlockState(p);
                if (!st.getFluidState().isEmpty()) {
                    if (st.is(PlanetaBlocks.AGUA.get()))
                        continue;
                    break;
                }
                if (Proteccion.cubre(l, p))
                    continue;
                if (!st.isAir()) {
                    boolean cede = rompe && Proteccion.tocable(l, p, st) && (Proteccion.flojo(l, p, st) || arrastra(l, p, st, r));
                    if (!cede) {
                        if (st.getCollisionShape(l, p).isEmpty() || !st.isCollisionShapeFullBlock(l, p))
                            // vallas, carteles, mitades: el agua pasa por los lados
                            continue;
                        break;
                    }
                    if (r.nextInt(4) == 0)
                        l.levelEvent(2001, p.immutable(), Block.getId(st));
                }
                BlockPos q = p.immutable();
                l.setBlock(q, PlanetaBlocks.AGUA.getDefaultState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                l.scheduleTick(q, PlanetaBlocks.AGUA.get(), Math.max(20, queda + (arriba - y < 2 ? 0 : (arriba - y) * 2) + r.nextInt(14)));
            }
            // tierra adentro va dejando lo que traía
            if (hecho > SALE + 8 && cajas < 3 + fuerza * 2 && suelo <= arriba && r.nextInt(170) == 0) {
                BlockPos q = new BlockPos(x, suelo, z);
                if (l.getBlockState(q).is(PlanetaBlocks.AGUA.get()) && l.getBlockState(q.below()).isFaceSturdy(l, q.below(), Direction.UP)) {
                    l.setBlock(q, PlanetaBlocks.CAJA.getDefaultState(), Block.UPDATE_ALL);
                    cajas++;
                }
            }
        }
    }

    /** Las olas grandes también se llevan la madera y la lana. */
    private boolean arrastra(ServerLevel l, BlockPos p, BlockState st, RandomSource r) {
        float d = st.getDestroySpeed(l, p);
        if (st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) || st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_SHOVEL))
            return false;
        return fuerza >= 3 && d <= 3.1f && r.nextInt(10) < (fuerza - 2) * 2;
    }

    private void empujar(ServerLevel l, Direction d, double alto) {
        int medio = ancho(fuerza) / 2;
        Vec3 a = sitio.add(d.getStepX() * 3 - Math.abs(d.getStepZ()) * medio, -3, d.getStepZ() * 3 - Math.abs(d.getStepX()) * medio);
        Vec3 b = sitio.add(-d.getStepX() * 22 + Math.abs(d.getStepZ()) * medio, alto + 2, -d.getStepZ() * 22 + Math.abs(d.getStepX()) * medio);
        for (Entity e : l.getEntities((Entity) null, new AABB(a, b), e -> !(e instanceof OlaEntity) && !(e instanceof TornadoEntity) && !e.isPassenger() && !e.isSpectator())) {
            if (e instanceof Player p && (p.isCreative() || p.getAbilities().flying) || Proteccion.cubre(l, e.blockPosition()))
                continue;
            double detras = (sitio.x - e.getX()) * d.getStepX() + (sitio.z - e.getZ()) * d.getStepZ();
            boolean frente = detras < 4;
            if (!frente && !e.isInWater())
                continue;
            if (frente && e.getY() > sitio.y + alto || frente && e.isInWater() && detras > 2)
                frente = false;
            double f = frente ? 0.55 + 0.05 * fuerza : 0.09;
            if (Proteccion.aCubierto(e, e.position().add(-d.getStepX() * 6, 0, -d.getStepZ() * 6)))
                continue;
            e.setDeltaMovement(e.getDeltaMovement().scale(frente ? 0.4 : 1).add(d.getStepX() * f, frente ? 0.22 : 0, d.getStepZ() * f));
            if (e instanceof ServerPlayer)
                e.hurtMarked = true;
            e.hasImpulse = true;
            if (frente && detras > -1 && e instanceof net.minecraft.world.entity.LivingEntity)
                e.hurt(e.damageSources().source(TornadoEntity.DANO), 1 + fuerza * 1.5f);
        }
    }
}
