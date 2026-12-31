package com.voltaje.planeta;

import java.util.List;

import com.voltaje.VoltajeBlocks;
import com.voltaje.planeta.desastre.Costa;
import com.voltaje.planeta.desastre.Desastre;
import com.voltaje.planeta.desastre.Desastres;
import com.voltaje.planeta.desastre.OlaEntity;
import com.voltaje.planeta.desastre.Proteccion;
import com.voltaje.planeta.desastre.Terremoto;
import com.voltaje.planeta.desastre.Tipo;
import com.voltaje.planeta.desastre.Tornado;
import com.voltaje.planeta.desastre.TornadoEntity;
import com.voltaje.planeta.estacion.EstacionBlock;
import com.voltaje.planeta.estacion.EstacionBlockEntity;
import com.voltaje.planeta.estacion.GeneradorDesastresBlockEntity;
import com.voltaje.planeta.estacion.SismografoBlockEntity;
import com.voltaje.planeta.item.SondaEntity;
import com.voltaje.planeta.refugio.EstabilizadorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Las pruebas de los desastres, en un mundo plano: tres casas en el camino del tornado, una meseta que tiembla y una playa. */
final class PruebaPlaneta {

    /** El suelo del mundo plano de pruebas, y las esquinas de cada sitio. */
    private static final int Y = -60;
    private static final BlockPos CAMPO = new BlockPos(1160, Y, 1130), MESETA = new BlockPos(1120, Y, 1184), PLAYA = new BlockPos(1200, Y, 1200);
    private static Terremoto temblor;
    private static int maderaAntes, aguaVista, vacaAntes;
    /** Lo cerca que estaba el tornado grande al romperse el cristal del pequeño, o -1. */
    private static double grandeCerca = -1;
    private static double masAlto = -1000, vacaCerca = 999;
    /** Lo último que se ha visto de ella, para entender los fallos. */
    private static String vacaVista = "no se ha visto";
    private static boolean hecho, datos;

    private PruebaPlaneta() {
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack(), "say " + (bien ? "OK " : "FALLO ") + que);
    }

    private static void caja(ServerLevel l, BlockPos a, int lado, int alto, BlockState st, boolean hueca) {
        for (int x = 0; x < lado; x++)
            for (int y = 0; y < alto; y++)
                for (int z = 0; z < lado; z++)
                    if (!hueca || x == 0 || z == 0 || x == lado - 1 || z == lado - 1 || y == alto - 1)
                        l.setBlock(a.offset(x, y, z), st, Block.UPDATE_CLIENTS);
    }

    private static int cuenta(ServerLevel l, Block que, BlockPos a, int dx, int dy, int dz) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(a, a.offset(dx, dy, dz)))
            if (l.getBlockState(p).is(que))
                n++;
        return n;
    }

    private static Mob pon(ServerLevel l, EntityType<? extends Mob> t, Vec3 p) {
        Mob m = t.create(l);
        m.moveTo(p.x, p.y, p.z);
        m.setPersistenceRequired();
        m.addTag("planeta");
        m.addTag("luna");
        l.addFreshEntity(m);
        return m;
    }

    private static <T> T be(ServerLevel l, BlockPos p, Block b, Class<T> c) {
        l.setBlockAndUpdate(p, b.defaultBlockState());
        T t = c.cast(l.getBlockEntity(p));
        if (t instanceof AparatoBlockEntity a)
            a.llenar();
        return t;
    }

    static int preparar(ServerLevel l) {
        // las tres casas: la de madera, la de hormigón armado y otra de madera con su estabilizador
        caja(l, CAMPO.offset(-3, 0, -3), 7, 5, Blocks.OAK_PLANKS.defaultBlockState(), true);
        caja(l, CAMPO.offset(-3, 0, 10), 6, 4, PlanetaBlocks.HORMIGON.getDefaultState(), true);
        caja(l, CAMPO.offset(-3, 0, -24), 6, 4, Blocks.OAK_PLANKS.defaultBlockState(), true);
        be(l, CAMPO.offset(0, 4, -21), PlanetaBlocks.ESTABILIZADOR.get(), EstabilizadorBlockEntity.class).ajustar(null, 0, 8);
        maderaAntes = cuenta(l, Blocks.OAK_PLANKS, CAMPO.offset(-3, 0, -3), 6, 4, 6);
        be(l, CAMPO.offset(-34, 0, 30), PlanetaBlocks.ESTACION.get(), EstacionBlockEntity.class);
        be(l, CAMPO.offset(-30, 0, 30), PlanetaBlocks.SISMOGRAFO.get(), SismografoBlockEntity.class);
        l.setBlockAndUpdate(CAMPO.offset(-26, 0, 30), VoltajeBlocks.SIRENA.getDefaultState());
        Mob vaca = pon(l, EntityType.COW, Vec3.atBottomCenterOf(CAMPO.offset(-6, 0, 0)));
        vacaAntes = vaca.getBlockY();
        SondaEntity s = PlanetaRegistro.SONDA.get().create(l);
        s.moveTo(CAMPO.getX() + 8, Y, CAMPO.getZ() + 0.5);
        s.addTag("luna");
        s.addTag("planeta");
        l.addFreshEntity(s);
        Desastres d = Desastres.de(l);
        Vec3 meta = CAMPO.getCenter();
        Tornado t = new Tornado(4, 140, meta.subtract(46, 0.5, 0), meta, 0);
        t.cerca();
        t.seco = true;
        d.poner(t);
        // la meseta: piedra maciza con una casa encima
        for (BlockPos p : BlockPos.betweenClosed(MESETA, MESETA.offset(40, 19, 40)))
            l.setBlock(p, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
        caja(l, MESETA.offset(27, 20, 27), 9, 5, Blocks.OAK_PLANKS.defaultBlockState(), true);
        for (int i = 0; i < 9; i++)
            for (int y = 1; y < 4; y++)
                l.setBlock(MESETA.offset(27, 20 + y, 27 + i), Blocks.GLASS.defaultBlockState(), Block.UPDATE_CLIENTS);
        temblor = new Terremoto(3, 200, Vec3.atBottomCenterOf(MESETA.offset(15, 20, 15)), Vec3.atBottomCenterOf(MESETA.offset(15, 20, 15)), 0.6);
        d.poner(temblor);
        // la playa: una caja cerrada, flores y una valla
        caja(l, PLAYA, 5, 4, PlanetaBlocks.HORMIGON.getDefaultState(), true);
        for (int i = 0; i < 8; i++)
            l.setBlock(PLAYA.offset(-4, 0, i - 2), Blocks.POPPY.defaultBlockState(), Block.UPDATE_CLIENTS);
        Desastre ola = Costa.hacia(l, 1, 60, PLAYA.getCenter(), Direction.EAST, 0);
        ola.sitio = new Vec3(ola.sitio.x, Y, ola.sitio.z);
        d.poner(ola);
        // el pequeño, con un zombi cerca
        Mob z = pon(l, EntityType.HUSK, Vec3.atBottomCenterOf(CAMPO.offset(20, 0, -46)));
        z.addTag("planetaz");
        caja(l, CAMPO.offset(17, 0, -43), 2, 2, Blocks.GLASS.defaultBlockState(), false);
        TornadoEntity.soltar(l, Vec3.atBottomCenterOf(CAMPO.offset(12, 0, -46)), 0, null);
        l.getEntitiesOfClass(TornadoEntity.class, new AABB(CAMPO).inflate(60)).forEach(x -> x.addTag("luna"));
        return 1;
    }

    /** A los pocos segundos: el aviso, y el agua que llega. */
    static int mirar(ServerLevel l) {
        aguaVista = Math.max(aguaVista, cuenta(l, PlanetaBlocks.AGUA.get(), PLAYA.offset(-20, 0, -20), 60, 6, 45));
        for (Entity e : l.getEntities((Entity) null, new AABB(CAMPO).inflate(130, 90, 130), e -> true)) {
            if (e.getType() == EntityType.COW && e.getTags().contains("planeta")) {
                masAlto = Math.max(masAlto, e.getY());
                vacaVista = "vida " + (int) ((net.minecraft.world.entity.LivingEntity) e).getHealth() + " en " + e.blockPosition().subtract(CAMPO).toShortString();
                for (Desastre d : Desastres.de(l).todos)
                    if (d instanceof Tornado x)
                        vacaCerca = Math.min(vacaCerca, x.sitio.subtract(e.position()).horizontalDistance());
            }
            datos |= e instanceof ItemEntity i && i.getItem().is(PlanetaItems.DATOS.get());
            // otras pruebas hacen limpieza por todo el mundo, y se salvan los que llevan esta marca
            if (e instanceof TornadoEntity || e instanceof OlaEntity || e instanceof ItemEntity i && i.getItem().is(PlanetaItems.DATOS.get()))
                e.addTag("luna");
        }
        // por dónde va cada cosa, para entender los fallos
        StringBuilder t = new StringBuilder("TRAZA PLANETA");
        for (Entity e : l.getEntities((Entity) null, new AABB(CAMPO).inflate(130, 90, 130), e -> e instanceof TornadoEntity || e instanceof SondaEntity))
            t.append(String.format(java.util.Locale.ROOT, " %s(%.0f %.0f %.0f)%s", e instanceof SondaEntity ? "sonda" : ((TornadoEntity) e).mini() ? "mini" : "tornado", e.getX() - CAMPO.getX(), e.getY() - Y, e.getZ() - CAMPO.getZ(),
                    e instanceof SondaEntity x ? " mide " + x.midiendo() + (x.volando() ? " dentro" : "") : ""));
        int vidrio = cuenta(l, Blocks.GLASS, CAMPO.offset(17, 0, -43), 1, 1, 1);
        VoltajePlaneta.LOG.info("{} vidrio {}", t, vidrio);
        // si se rompe, a qué distancia estaba el tornado grande: el pequeño no rompe nada, pero el otro a veces se acerca
        if (vidrio < 8 && grandeCerca < 0) {
            grandeCerca = 999;
            for (Desastre d : Desastres.de(l).todos)
                if (d instanceof Tornado x)
                    grandeCerca = Math.min(grandeCerca, x.sitio.subtract(CAMPO.offset(17, 0, -43).getCenter()).horizontalDistance());
        }
        BlockPos p = CAMPO.offset(-34, 0, 30);
        if (l.getBlockEntity(p) instanceof EstacionBlockEntity e && !hecho) {
            hecho = true;
            decir(l, e.enMarcha() && e.sismografo(), "la estación de alertas funciona y ve su sismógrafo");
            decir(l, e.alerta() && l.getBlockState(p).getValue(EstacionBlock.ALERTA) && l.hasSignal(p, Direction.UP), "avisa del tornado y da señal de redstone");
            decir(l, Proteccion.cubre(l, CAMPO.offset(0, 0, -21)) && !Proteccion.cubre(l, CAMPO), "el estabilizador protege su zona y no más");
        }
        return 1;
    }

    static int fin(ServerLevel l) {
        int madera = cuenta(l, Blocks.OAK_PLANKS, CAMPO.offset(-3, 0, -3), 6, 4, 6);
        decir(l, madera < maderaAntes * 0.6, "el tornado se lleva la casa de madera (" + madera + " de " + maderaAntes + " bloques)");
        decir(l, cuenta(l, PlanetaBlocks.HORMIGON.get(), CAMPO.offset(-3, 0, 10), 5, 3, 5) == 6 * 6 + 20 * 3, "y no puede con el hormigón armado");
        decir(l, cuenta(l, Blocks.OAK_PLANKS, CAMPO.offset(-3, 0, -24), 5, 3, 5) == 6 * 6 + 20 * 3, "ni con la casa del estabilizador");
        decir(l, masAlto > vacaAntes + 5, "la vaca vuela (" + (int) (masAlto - vacaAntes) + " bloques; " + vacaVista + "; el tornado a " + (int) vacaCerca + ")");
        decir(l, datos, "la sonda deja sus datos al tragársela el tornado");
        int hueco = cuenta(l, Blocks.AIR, MESETA, 40, 19, 40), cristal = cuenta(l, PlanetaBlocks.CUMULO.get(), MESETA, 40, 19, 40);
        decir(l, hueco > 250, "el terremoto abre grietas (" + hueco + " huecos)");
        decir(l, cristal > 0, "con cristales sísmicos en las paredes (" + cristal + ")");
        int vidrio = cuenta(l, Blocks.GLASS, MESETA.offset(27, 20, 27), 9, 5, 9), techo = cuenta(l, Blocks.OAK_PLANKS, MESETA.offset(28, 24, 28), 6, 0, 6);
        for (int i = 0; i < 500; i++)
            temblor.techos(l, MESETA.offset(31, 21, 31), l.getRandom());
        decir(l, cuenta(l, Blocks.GLASS, MESETA.offset(27, 20, 27), 9, 5, 9) < Math.max(1, vidrio), "saltan los cristales");
        decir(l, cuenta(l, Blocks.OAK_PLANKS, MESETA.offset(28, 24, 28), 6, 0, 6) < techo, "y se cae el techo");
        decir(l, aguaVista > 300, "llega el tsunami (" + aguaVista + " bloques de agua)");
        decir(l, cuenta(l, PlanetaBlocks.AGUA.get(), PLAYA.offset(-90, 0, -40), 170, 8, 80) == 0, "y luego se retira del todo");
        decir(l, cuenta(l, Blocks.POPPY, PLAYA.offset(-4, 0, -2), 0, 0, 7) == 0, "arrancando las flores");
        boolean vivo = false;
        for (Entity e : l.getEntities((Entity) null, new AABB(CAMPO).inflate(120, 60, 120), e -> e.getTags().contains("planetaz")))
            vivo |= e instanceof Mob m && m.getHealth() >= m.getMaxHealth();
        decir(l, !vivo, "el tornado embotellado ataca al zombi");
        decir(l, cuenta(l, Blocks.GLASS, CAMPO.offset(17, 0, -43), 1, 1, 1) == 8 || grandeCerca >= 0 && grandeCerca < 32, "y no rompe nada" + (grandeCerca < 0 ? "" : " (el cristal lo ha roto el tornado grande, a " + (int) grandeCerca + " bloques)"));
        // el generador
        BlockPos g = CAMPO.offset(-40, 0, 36);
        GeneradorDesastresBlockEntity b = be(l, g, PlanetaBlocks.GENERADOR.get(), GeneradorDesastresBlockEntity.class);
        int antes = b.fe(), habia = Desastres.de(l).todos.size();
        b.ajustar(null, 0, Tipo.TERREMOTO.ordinal());
        b.ajustar(null, 1, 2);
        boolean lanzado = b.lanzar(l);
        decir(l, lanzado && Desastres.de(l).todos.size() == habia + 1 && b.fe() == antes - GeneradorDesastresBlockEntity.cuesta(2), "el generador lanza un terremoto y gasta su energía");
        b.ajustar(null, 0, Tipo.TSUNAMI.ordinal());
        decir(l, !b.lanzar(l), "sin mar cerca no hay tsunami");
        Desastres.de(l).parar(l);
        for (BlockPos p : List.of(CAMPO.offset(-34, 0, 30), CAMPO.offset(-30, 0, 30), CAMPO.offset(0, 4, -21), g))
            l.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
        for (Entity e : l.getAllEntities())
            if (e.getTags().contains("planeta"))
                e.discard();
        return 1;
    }
}
