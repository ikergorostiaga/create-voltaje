package com.voltaje.cromo.ciudad;

import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.ciudad.Plano.Barrio;
import com.voltaje.cromo.ciudad.Plano.Manzana;
import com.voltaje.cromo.gente.PandilleroEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Llena la calle alrededor de cada jugador: gente por las aceras, coches en los carriles y gente de las bandas en las esquinas de su barrio. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class Vida {

    private static final int GENTE = 22, COCHES = 6, VOLANDO = 9;
    /** A qué altura van los carriles del aire: en las calles de norte a sur (por debajo y por encima de las pasarelas) y en las otras. */
    private static final int[] ALTO_Z = { 17, 38 }, ALTO_X = { 13, 45 };

    private Vida() {
    }

    @SubscribeEvent
    public static void alTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !Ciudad.es(level) || level.getGameTime() % 10 != 0)
            return;
        Plano plano = Ciudad.plano(level);
        if (plano == null)
            return;
        for (ServerPlayer p : level.players())
            if (p.isAlive()) {
                poblar(level, plano, p);
                Ficha f = Ficha.de(p);
                int b = plano.en(p.getX(), p.getZ()).barrio().ordinal();
                // al cruzar la calle no se cambia de barrio: hay que entrar de verdad
                if (b != f.barrio && (f.barrio < 0 || plano.en(p.getX() - 9, p.getZ()).barrio().ordinal() == b && plano.en(p.getX() + 9, p.getZ()).barrio().ordinal() == b)) {
                    f.barrio = b;
                    f.avisar(p);
                }
            }
    }

    /** Su juego tiene que saber lo que lleva: al entrar, al cambiar de mundo y al revivir. */
    @SubscribeEvent
    public static void alEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        decir(event.getEntity());
    }

    @SubscribeEvent
    public static void alCambiar(PlayerEvent.PlayerChangedDimensionEvent event) {
        decir(event.getEntity());
    }

    @SubscribeEvent
    public static void alRevivir(PlayerEvent.PlayerRespawnEvent event) {
        decir(event.getEntity());
    }

    private static void decir(Player p) {
        if (p instanceof ServerPlayer sp) {
            Ficha f = Ficha.de(sp);
            f.barrio = -1;
            f.avisar(sp);
        }
    }

    private static void poblar(ServerLevel level, Plano plano, ServerPlayer p) {
        RandomSource r = level.random;
        AABB caja = new AABB(p.getX() - 72, 0, p.getZ() - 72, p.getX() + 72, 256, p.getZ() + 72);
        List<CiudadanoEntity> gente = level.getEntitiesOfClass(CiudadanoEntity.class, caja, c -> !c.isPersistenceRequired());
        for (int i = 0; i < 2 && gente.size() + i < GENTE; i++) {
            BlockPos s = acera(level, p, r, 26, 64);
            if (s != null)
                poner(level, CromoRegistro.CIUDADANO.get().create(level), s);
        }
        List<AerococheEntity> coches = level.getEntitiesOfClass(AerococheEntity.class, caja.inflate(40), c -> c.modo() == AerococheEntity.TRAFICO);
        long abajo = coches.stream().filter(c -> c.getY() < Ciudad.CALLE + 6).count();
        if (abajo < COCHES)
            coche(level, p, r, true);
        if (coches.size() - abajo < VOLANDO)
            coche(level, p, r, false);
        if (level.getGameTime() % 100 != 0 || level.getDifficulty() == Difficulty.PEACEFUL)
            return;
        Barrio b = plano.en(p.getX(), p.getZ()).barrio();
        if (b == Barrio.NEON || b == Barrio.DESGUACE) {
            int banda = b == Barrio.NEON ? PandilleroEntity.NEONES : PandilleroEntity.OXIDADOS;
            if (level.getEntitiesOfClass(PandilleroEntity.class, caja, x -> !x.isPersistenceRequired()).size() < 4) {
                BlockPos s = acera(level, p, r, 34, 64);
                for (int i = 0; i < 2 && s != null; i++)
                    poner(level, CromoRegistro.PANDILLERO.get().create(level).de(banda, r.nextInt(3)), s.offset(i, 0, 0));
            }
        } else if (level.getEntitiesOfClass(AgenteEntity.class, caja, x -> !x.isPersistenceRequired()).size() < (b == Barrio.CENTRO ? 3 : 1)) {
            BlockPos s = acera(level, p, r, 34, 64);
            if (s != null)
                poner(level, CromoRegistro.AGENTE.get().create(level), s);
        }
    }

    private static void poner(ServerLevel level, Mob e, BlockPos s) {
        e.moveTo(s.getX() + 0.5, s.getY(), s.getZ() + 0.5, level.random.nextFloat() * 360, 0);
        if (level.noCollision(e))
            level.addFreshEntity(e);
    }

    /** Un punto cualquiera de una acera, a esa distancia. */
    static BlockPos acera(ServerLevel level, ServerPlayer p, RandomSource r, int minimo, int maximo) {
        for (int i = 0; i < 10; i++) {
            double a = r.nextDouble() * Mth.TWO_PI, d = minimo + r.nextDouble() * (maximo - minimo);
            int x = Mth.floor(p.getX() + Math.cos(a) * d), z = Mth.floor(p.getZ() + Math.sin(a) * d);
            // se lleva a la línea de acera más cercana, a lo ancho o a lo largo
            int linea = r.nextBoolean() ? 1 : 12;
            if (r.nextBoolean()) {
                x = Math.floorDiv(x, Plano.MANZANA) * Plano.MANZANA + linea;
                if (Math.floorMod(z, Plano.MANZANA) < Plano.CALLE)
                    z += Plano.CALLE;
            } else {
                z = Math.floorDiv(z, Plano.MANZANA) * Plano.MANZANA + linea;
                if (Math.floorMod(x, Plano.MANZANA) < Plano.CALLE)
                    x += Plano.CALLE;
            }
            BlockPos s = new BlockPos(x, Ciudad.CALLE, z);
            if (s.distToCenterSqr(p.getX(), s.getY(), p.getZ()) > (minimo - 8) * (minimo - 8) && level.isPositionEntityTicking(s) && level.getBlockState(s).getCollisionShape(level, s).isEmpty())
                return s;
        }
        return null;
    }

    private static void coche(ServerLevel level, ServerPlayer p, RandomSource r, boolean calle) {
        Direction d = Direction.from2DDataValue(r.nextInt(4));
        boolean alZ = d.getAxis() == Direction.Axis.Z;
        // por su derecha
        double carril = (d == Direction.SOUTH || d == Direction.WEST ? 5 : 9.5);
        int cual = Mth.floor((alZ ? p.getX() : p.getZ()) / Plano.MANZANA) + r.nextInt(3) - 1 + (r.nextInt(3) == 0 ? 1 : 0);
        carril += cual * Plano.MANZANA;
        double y = calle ? Ciudad.CALLE + 0.25 : Ciudad.CALLE + (alZ ? ALTO_Z : ALTO_X)[r.nextInt(2)];
        // sale por detrás, para pasar por delante de él
        double atras = 58 + r.nextDouble() * 34, u = (alZ ? p.getZ() - d.getStepZ() * atras : p.getX() - d.getStepX() * atras);
        double x = alZ ? carril : u, z = alZ ? u : carril;
        if (!level.isPositionEntityTicking(BlockPos.containing(x, y, z)) || !level.getEntitiesOfClass(AerococheEntity.class, new AABB(x - 7, y - 3, z - 7, x + 7, y + 3, z + 7)).isEmpty())
            return;
        AerococheEntity c = CromoRegistro.AEROCOCHE.get().create(level);
        c.de(new int[] { 0, 1, 1, 2 }[r.nextInt(4)], DyeColor.byId(r.nextInt(16)));
        c.trafico(d, carril, y, calle ? 0.34 + r.nextDouble() * 0.12 : 0.75 + r.nextDouble() * 0.4);
        c.moveTo(x, y, z, d.toYRot(), 0);
        level.addFreshEntity(c);
    }

    /** Lo que ve quien pregunta: para las pruebas. */
    public static String cuenta(ServerLevel level, ServerPlayer p) {
        Manzana m = Ciudad.plano(level).en(p.getX(), p.getZ());
        AABB caja = p.getBoundingBox().inflate(110, 200, 110);
        return m.barrio() + " " + m.solar() + ": gente " + level.getEntitiesOfClass(CiudadanoEntity.class, caja).size() + ", coches " + level.getEntitiesOfClass(AerococheEntity.class, caja).size()
                + ", bandas " + level.getEntitiesOfClass(PandilleroEntity.class, caja).size() + ", agentes " + level.getEntitiesOfClass(AgenteEntity.class, caja).size();
    }
}
