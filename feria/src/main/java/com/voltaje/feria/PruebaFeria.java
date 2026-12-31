package com.voltaje.feria;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.feria.choque.AutoChoqueEntity;
import com.voltaje.feria.choque.ChoqueBlockEntity;
import com.voltaje.feria.gente.TaquillaBlockEntity;
import com.voltaje.feria.gente.VisitanteEntity;
import com.voltaje.feria.montana.EstacionBlockEntity;
import com.voltaje.feria.montana.Ficha;
import com.voltaje.feria.montana.Modelo;
import com.voltaje.feria.montana.Motor;
import com.voltaje.feria.montana.Pieza;
import com.voltaje.feria.montana.Tramo;
import com.voltaje.feria.montana.Tren;
import com.voltaje.feria.montana.VagonEntity;
import com.voltaje.feria.noria.CabinaEntity;
import com.voltaje.feria.noria.NoriaBlockEntity;
import com.voltaje.feria.puesto.AlgodonBlockEntity;
import com.voltaje.feria.puesto.MartilloBlockEntity;
import com.voltaje.feria.puesto.PosteBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Las pruebas del parque: la montaña que se construye y da la vuelta, la noria, los coches, los puestos y los visitantes. */
final class PruebaFeria {

    private static final int Y = -60;
    private static final BlockPos MONTANA = new BlockPos(1850, Y, 1120), OBRA = new BlockPos(1850, Y, 1180), NORIA = new BlockPos(1820, Y, 1165), TAPADA = new BlockPos(1960, Y, 1180), CHOQUE = new BlockPos(1809, Y, 1092),
            TAQUILLA = new BlockPos(1850, Y, 1106), CARA = new BlockPos(1950, Y, 1106), ALGODON = new BlockPos(1858, Y, 1106), MARTILLO = new BlockPos(1842, Y, 1106), POSTE = new BlockPos(1864, Y, 1100);
    private static Villager pasajero, enNoria;
    private static double corre, arriba, altoNoria;
    private static boolean peluche, volvio, bajan;
    private static String gana = "";
    private static VisitanteEntity cliente, tacano;

    private PruebaFeria() {
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack(), "say " + (bien ? "OK " : "FALLO ") + que);
    }

    private static <T extends BlockEntity & com.voltaje.TieneEnergia> T maquina(ServerLevel l, BlockPos p, BlockState st, Class<T> c) {
        l.setBlockAndUpdate(p, st);
        T be = c.cast(l.getBlockEntity(p));
        if (be instanceof AparatoBlockEntity a)
            a.llenar();
        return be;
    }

    private static <T extends BlockEntity> T en(ServerLevel l, BlockPos p, Class<T> c) {
        BlockEntity be = l.getBlockEntity(p);
        return c.isInstance(be) ? c.cast(be) : null;
    }

    private static Villager aldeano(ServerLevel l, Vec3 p) {
        Villager v = EntityType.VILLAGER.create(l);
        v.moveTo(p);
        v.setPersistenceRequired();
        v.addTag("luna");
        v.addTag("feria");
        l.addFreshEntity(v);
        return v;
    }

    private static VisitanteEntity visitante(ServerLevel l, BlockPos taquilla) {
        VisitanteEntity v = FeriaRegistro.VISITANTE.get().create(l);
        v.moveTo(taquilla.getX() + 0.5, Y, taquilla.getZ() - 6.5, 0, 0);
        v.addTag("luna");
        v.addTag("feria");
        v.de(taquilla);
        l.addFreshEntity(v);
        return v;
    }

    private static int tramos(FakePlayer p) {
        return p.getInventory().countItem(FeriaItems.TRAMO.get());
    }

    static int preparar(ServerLevel l) {
        BlockState est = FeriaBlocks.ESTACION.getDefaultState().setValue(AparatoBlock.FRENTE, Direction.NORTH);
        // las tres montañas ya hechas
        for (Modelo m : Modelo.values()) {
            EstacionBlockEntity e = maquina(l, MONTANA, est, EstacionBlockEntity.class);
            e.demo(m.tramos());
            Ficha f = e.ficha();
            decir(l, e.cerrada() && f.completa(), "la montaña " + m.nombre + " da la vuelta entera, a " + Ficha.kmh(f.maxima()) + " km/h y con " + String.format("%.1f", f.emocion()) + " de emoción");
            e.demo(List.of());
            decir(l, e.pega(new com.voltaje.feria.montana.Via(e.giro(), m.tramos()), 1, false) == null, "la montaña " + m.nombre + " cabe en un llano (" + e.pega(new com.voltaje.feria.montana.Via(e.giro(), m.tramos()), 1, false) + ")");
        }
        // construir pieza a pieza, pagando
        FakePlayer p = FakePlayerFactory.getMinecraft(l);
        p.moveTo(OBRA.getX(), Y, OBRA.getZ() - 3);
        p.getInventory().clearContent();
        p.getInventory().add(FeriaItems.TRAMO.asStack(20));
        EstacionBlockEntity o = maquina(l, OBRA, est, EstacionBlockEntity.class);
        o.obra(p, EstacionBlockEntity.PONER, new Tramo(Pieza.RECTA, Motor.IMPULSO).numero(), false);
        decir(l, o.tramos().size() == 1 && tramos(p) == 19, "una recta con impulso cuesta un tramo de vía (quedan " + tramos(p) + ")");
        o.obra(p, EstacionBlockEntity.PONER, new Tramo(Pieza.LOOPING, Motor.NADA).numero(), false);
        decir(l, o.tramos().size() == 2 && tramos(p) == 12, "un looping cuesta siete (quedan " + tramos(p) + ")");
        o.obra(p, EstacionBlockEntity.QUITAR, 0, false);
        decir(l, o.tramos().size() == 1 && tramos(p) == 19, "al quitarlo te los devuelve");
        Vec3 fin = o.enMundo(o.via().largo() + 0).p();
        BlockPos muro = BlockPos.containing(fin.x + 2, Y + 1, fin.z);
        l.setBlockAndUpdate(muro, Blocks.STONE.defaultBlockState());
        o.obra(p, EstacionBlockEntity.PONER, new Tramo(Pieza.RECTA, Motor.NADA).numero(), false);
        decir(l, o.tramos().size() == 1 && l.getBlockState(muro).is(Blocks.STONE), "con una piedra en medio no deja poner la pieza");
        o.obra(p, EstacionBlockEntity.PONER, new Tramo(Pieza.RECTA, Motor.NADA).numero(), true);
        decir(l, o.tramos().size() == 2 && l.getBlockState(muro).isAir(), "con Excavar la quita y la pone");
        o.obra(p, EstacionBlockEntity.MODELO, 0, false);
        decir(l, o.tramos().size() == 2, "sin tramos de sobra no monta un modelo");
        o.obra(p, EstacionBlockEntity.VACIAR, 0, false);
        p.getInventory().add(FeriaItems.TRAMO.asStack(64));
        int habia = tramos(p);
        o.obra(p, EstacionBlockEntity.MODELO, 0, false);
        decir(l, o.cerrada() && tramos(p) == habia - Modelo.ORUGA.cuesta(), "La Oruga se monta de golpe y cobra sus " + Modelo.ORUGA.cuesta() + " tramos");
        // al romper la estación se recupera todo
        l.destroyBlock(OBRA, false);
        int caen = l.getEntitiesOfClass(ItemEntity.class, new AABB(OBRA).inflate(4)).stream().map(ItemEntity::getItem).filter(s -> s.is(FeriaItems.TRAMO.get())).mapToInt(ItemStack::getCount).sum();
        decir(l, caen == Modelo.ORUGA.cuesta(), "al romper la estación caen todos sus tramos (" + caen + ")");
        // el que va a dar la vuelta con un aldeano dentro
        EstacionBlockEntity e = maquina(l, MONTANA, est, EstacionBlockEntity.class);
        e.demo(Modelo.DRAGON.tramos());
        pasajero = aldeano(l, new Vec3(MONTANA.getX() + 3, Y, MONTANA.getZ() - 2));
        corre = altoNoria = 0;
        volvio = bajan = false;
        gana = "";
        arriba = Y;
        peluche = false;

        // la noria pequeña, y otra tapada por una pared
        BlockState nor = FeriaBlocks.NORIA.getDefaultState().setValue(AparatoBlock.FRENTE, Direction.NORTH);
        maquina(l, NORIA, nor, NoriaBlockEntity.class).talla = 0;
        maquina(l, TAPADA, nor, NoriaBlockEntity.class).talla = 0;
        NoriaBlockEntity t = en(l, TAPADA, NoriaBlockEntity.class);
        l.setBlockAndUpdate(BlockPos.containing(t.centro().add(0, t.radio() - 1, 0)), Blocks.STONE.defaultBlockState());
        enNoria = aldeano(l, new Vec3(NORIA.getX() + 0.5, Y, NORIA.getZ() - 1.5));

        // los coches de choque: 12 x 10 de pista y cuatro coches
        for (BlockPos q : BlockPos.betweenClosed(CHOQUE.offset(-6, -1, 1), CHOQUE.offset(5, -1, 10)))
            l.setBlockAndUpdate(q, FeriaBlocks.PISTA.getDefaultState());
        maquina(l, CHOQUE, FeriaBlocks.CHOQUE.getDefaultState().setValue(AparatoBlock.FRENTE, Direction.NORTH), ChoqueBlockEntity.class).dura = 30;
        for (int i = 0; i < 4; i++) {
            AutoChoqueEntity a = FeriaRegistro.AUTO.get().create(l);
            a.moveTo(CHOQUE.getX() - 3 + (i % 2) * 6, Y, CHOQUE.getZ() + 3 + (i / 2) * 5, i * 90, 0);
            a.addTag("luna");
            a.addTag("feria");
            a.pintar(new int[] { 14, 11, 4, 5 }[i]);
            l.addFreshEntity(a);
        }

        // los puestos y la taquilla
        BlockState al = FeriaBlocks.ALGODON.getDefaultState().setValue(AparatoBlock.FRENTE, Direction.NORTH);
        AlgodonBlockEntity g = maquina(l, ALGODON, al, AlgodonBlockEntity.class);
        p.getInventory().clearContent();
        p.getInventory().add(new ItemStack(Items.SUGAR, 10));
        g.ajustar(p, AlgodonBlockEntity.SABOR, 1);
        g.ajustar(p, AlgodonBlockEntity.METER, 0);
        decir(l, g.azucar == 10 && p.getInventory().countItem(Items.SUGAR) == 0, "el puesto se queda con el azúcar (" + g.azucar + ")");
        MartilloBlockEntity m = maquina(l, MARTILLO, FeriaBlocks.MARTILLO.getDefaultState().setValue(AparatoBlock.FRENTE, Direction.NORTH), MartilloBlockEntity.class);
        m.tocar(p);
        int espera = 0;
        for (m.desde = 7; m.luz(0) < 0.97f && espera < 200; espera++)
            m.desde++;
        m.tocar(p);
        decir(l, m.fase == MartilloBlockEntity.SUBE && m.fuerza100 == 100, "con la luz arriba del todo el golpe es de " + m.fuerza100);
        for (int i = 0; i < 2; i++)
            for (int y = 0; y < 3; y++)
                l.setBlockAndUpdate(POSTE.offset(i * 10, y, 0), FeriaBlocks.POSTE.getDefaultState());
        for (int i = 0; i < 2; i++)
            decir(l, l.getBlockState(POSTE.offset(i * 10, 2, 0)).getValue(PosteBlock.PUNTA) && !l.getBlockState(POSTE.offset(i * 10, 1, 0)).getValue(PosteBlock.PUNTA), "solo el poste de arriba lleva farol");
        BlockState taq = FeriaBlocks.TAQUILLA.getDefaultState().setValue(AparatoBlock.FRENTE, Direction.NORTH);
        maquina(l, TAQUILLA, taq, TaquillaBlockEntity.class).precio = 1;
        maquina(l, CARA, taq, TaquillaBlockEntity.class).precio = TaquillaBlockEntity.CARO;
        cliente = visitante(l, TAQUILLA);
        tacano = visitante(l, CARA);

        // el globo: caer despacio
        ItemStack globo = FeriaItems.GLOBO.asStack();
        p.getInventory().clearContent();
        p.getInventory().selected = 0;
        p.getInventory().setItem(0, globo);
        p.setDeltaMovement(0, -1.2, 0);
        p.fallDistance = 20;
        p.getMainHandItem().getItem().inventoryTick(p.getMainHandItem(), l, p, 0, true);
        decir(l, p.getDeltaMovement().y > -0.2 && p.fallDistance == 0, "con un globo se cae despacio (" + p.getDeltaMovement().y + ")");
        p.setDeltaMovement(Vec3.ZERO);
        p.getInventory().clearContent();
        List<String> faltan = new ArrayList<>();
        for (String r : List.of("estacion_montana", "tramo_via", "noria", "cabina_choque", "pista_choque", "coche_choque", "taquilla", "puesto_algodon", "martillo_feria", "poste_luces", "globo_red"))
            if (l.getRecipeManager().byKey(VoltajeFeria.rl(r)).isEmpty())
                faltan.add(r);
        decir(l, faltan.isEmpty(), "las recetas de la feria cargan " + faltan);
        return 1;
    }

    /** A los pocos segundos: todo montado. Suben los pasajeros y empieza la ronda. */
    static int subir(ServerLevel l) {
        EstacionBlockEntity e = en(l, MONTANA, EstacionBlockEntity.class);
        List<VagonEntity> v = l.getEntitiesOfClass(VagonEntity.class, new AABB(MONTANA).inflate(20));
        decir(l, v.size() == 3, "en la estación esperan tres vagones (" + v.size() + ")");
        decir(l, e.lista() && e.subir(pasajero) && pasajero.getVehicle() instanceof VagonEntity, "un aldeano se sienta en el tren");
        NoriaBlockEntity n = en(l, NORIA, NoriaBlockEntity.class), t = en(l, TAPADA, NoriaBlockEntity.class);
        int c = l.getEntitiesOfClass(CabinaEntity.class, new AABB(NORIA).inflate(24)).size();
        decir(l, c == 8 && n.angulo > 0, "la noria pequeña tiene ocho cabinas y gira (" + c + ")");
        decir(l, !t.cabe() && t.giro == 0, "la noria tapada no gira");
        ChoqueBlockEntity q = en(l, CHOQUE, ChoqueBlockEntity.class);
        decir(l, q.losetas() == 120 && q.cuantos() == 4, "la pista tiene 120 bloques y cuatro coches (" + q.losetas() + ", " + q.cuantos() + ")");
        String no = q.empezar();
        decir(l, no == null && q.coches().stream().allMatch(a -> a.conductor() instanceof VisitanteEntity), "empieza la ronda con cuatro pilotos (" + no + ")");
        AlgodonBlockEntity g = en(l, ALGODON, AlgodonBlockEntity.class);
        decir(l, g.hechos >= 1, "el puesto ya ha hecho un algodón (" + g.hechos + ")");
        FakePlayer p = FakePlayerFactory.getMinecraft(l);
        g.ajustar(p, AlgodonBlockEntity.COGER, 0);
        ItemStack s = p.getInventory().items.stream().filter(i -> i.is(FeriaItems.ALGODON.get())).findFirst().orElse(ItemStack.EMPTY);
        decir(l, s.getOrDefault(FeriaRegistro.COLOR.get(), 0) == 1, "el algodón sale del sabor elegido");
        decir(l, peluche, "al sonar la campana cae un peluche");
        return 1;
    }

    /** Cada poco, mientras el tren da la vuelta. */
    static int seguir(ServerLevel l) {
        EstacionBlockEntity e = en(l, MONTANA, EstacionBlockEntity.class);
        if (e != null && e.tren.estado == Tren.VIAJE) {
            corre = Math.max(corre, e.tren.v);
            if (pasajero.isPassenger())
                arriba = Math.max(arriba, pasajero.getY());
        } else if (e != null && corre > 0)
            volvio = true;
        // los visitantes montan otra ronda en cuanto pueden: se mira al acabar la primera
        ChoqueBlockEntity q = en(l, CHOQUE, ChoqueBlockEntity.class);
        if (q != null && q.queda() == 0 && !q.gana().isEmpty()) {
            gana = q.gana();
            bajan |= q.coches().stream().anyMatch(a -> a.conductor() == null);
        }
        peluche |= l.getEntitiesOfClass(ItemEntity.class, new AABB(MARTILLO).inflate(4)).stream().anyMatch(i -> i.getItem().getDescriptionId().contains("peluche"));
        // las demás pruebas limpian el mundo de bichos sin esta marca
        for (Entity x : l.getEntitiesOfClass(Entity.class, new AABB(MONTANA).inflate(130), x -> x instanceof VagonEntity || x instanceof CabinaEntity || x instanceof VisitanteEntity)) {
            x.addTag("luna");
            x.addTag("feria");
        }
        NoriaBlockEntity n = en(l, NORIA, NoriaBlockEntity.class);
        if (n != null && !enNoria.isPassenger() && altoNoria == 0)
            n.subir(enNoria);
        if (enNoria.isPassenger())
            altoNoria = Math.max(altoNoria, enNoria.getY() - Y);
        return 1;
    }

    static int mirar(ServerLevel l) {
        ChoqueBlockEntity q = en(l, CHOQUE, ChoqueBlockEntity.class);
        List<AutoChoqueEntity> c = q.coches();
        decir(l, c.size() == 4 && c.stream().mapToInt(AutoChoqueEntity::puntos).sum() > 0, "los cuatro coches siguen en la pista y ya hay puntos (" + c.size() + " coches, " + c.stream().map(a -> "" + a.puntos()).toList() + ")");
        TaquillaBlockEntity cara = en(l, CARA, TaquillaBlockEntity.class);
        decir(l, cara.caja() == 0 && cara.dicen().stream().anyMatch(s -> s.contains("caro")), "si la entrada es muy cara, no paga " + cara.dicen());
        TaquillaBlockEntity t = en(l, TAQUILLA, TaquillaBlockEntity.class);
        decir(l, t.caja() > 0, "el visitante paga su entrada (" + t.caja() + ")");
        decir(l, t.estrellas() > 2, "con montaña, noria, coches y puestos el parque tiene " + String.format("%.1f", t.estrellas()) + " estrellas");
        return 1;
    }

    static int fin(ServerLevel l) {
        EstacionBlockEntity e = en(l, MONTANA, EstacionBlockEntity.class);
        decir(l, corre > 0 && Ficha.kmh(corre) > 60 && arriba > Y + 15, "el tren corre a " + Ficha.kmh(corre) + " km/h y sube al aldeano " + Math.round(arriba - Y) + " bloques");
        decir(l, volvio, "el tren vuelve a la estación (" + e.tren.estado + ", en " + Math.round(e.tren.s) + " de " + Math.round(e.via().largo()) + ")");
        decir(l, pasajero.isAlive() && pasajero.getHealth() == pasajero.getMaxHealth(), "el aldeano baja sin un rasguño (" + pasajero.getHealth() + ", " + pasajero.position() + ")");
        decir(l, altoNoria > 13, "en la noria se sube a " + Math.round(altoNoria) + " bloques");
        decir(l, !gana.isEmpty(), "la ronda acaba y gana " + gana);
        decir(l, bajan, "los pilotos se bajan al acabar");
        decir(l, !cliente.isAlive() || cliente.tickCount > 200, "el visitante ha pasado un buen rato en el parque: " + en(l, TAQUILLA, TaquillaBlockEntity.class).dicen());
        l.destroyBlock(MONTANA, false);
        l.destroyBlock(NORIA, false);
        decir(l, l.getEntitiesOfClass(VagonEntity.class, new AABB(MONTANA).inflate(40), Entity::isAlive).isEmpty() && l.getEntitiesOfClass(CabinaEntity.class, new AABB(NORIA).inflate(30), Entity::isAlive).isEmpty(), "al romperlas desaparecen los vagones y las cabinas");
        for (LivingEntity x : List.of(pasajero, enNoria, cliente, tacano))
            x.discard();
        return 1;
    }
}
