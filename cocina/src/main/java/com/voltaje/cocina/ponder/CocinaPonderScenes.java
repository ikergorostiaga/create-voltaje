package com.voltaje.cocina.ponder;

import java.util.List;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.cocina.CocinaBlocks;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.carta.Ing;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.carta.Receta;
import com.voltaje.cocina.fogon.EncimeraBlockEntity;
import com.voltaje.cocina.fogon.FuegoBlockEntity;
import com.voltaje.cocina.robot.CamareroEntity;
import com.voltaje.cocina.robot.ChefBlockEntity;
import com.voltaje.cocina.robot.PaseBlockEntity;
import com.voltaje.cocina.sala.AsientoEntity;
import com.voltaje.cocina.sala.CajaBlockEntity;
import com.voltaje.cocina.sala.ClienteEntity;
import com.voltaje.cocina.sala.MesaBlockEntity;
import com.voltaje.cocina.sala.PantallaBlockEntity;
import com.voltaje.generador.BloqueConBE;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Cocina. Cada texto tiene su traducción en assets/voltaje_cocina/lang/*.json, con la clave
 * voltaje_cocina.ponder.escena.text_N (las escribe herramientas/datos_cocina.py leyendo este archivo).
 */
public class CocinaPonderScenes {

    private static void texto(CreateSceneBuilder scene, String text, Vec3 donde, boolean clave) {
        var t = scene.overlay().showText(90).text(text).placeNearTarget().pointAt(donde);
        if (clave)
            t.attachKeyFrame();
        scene.idle(100);
    }

    private static void clic(CreateSceneBuilder scene, Vec3 donde, ItemStack con) {
        var c = scene.overlay().showControls(donde, Pointing.DOWN, 22).rightClick();
        if (!con.isEmpty())
            c.withItem(con);
        scene.idle(8);
    }

    private static void encender(CreateSceneBuilder scene, BlockPos p, boolean si) {
        scene.world().modifyBlock(p, st -> st.setValue(BloqueConBE.ACTIVA, si), false);
    }

    private static ItemStack cosa(String id) {
        return new Ing(id).muestra();
    }

    /** Cortar y montar un plato frío. */
    public static void encimera(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("encimera", "Cortar y montar platos");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos e = util.grid().at(2, 1, 2);
        Vec3 encima = util.vector().topOf(e);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        clic(scene, encima, cosa("tomate"));
        scene.world().modifyBlockEntity(e, EncimeraBlockEntity.class, be -> be.encima.add(cosa("tomate")));
        scene.idle(18);
        texto(scene, "Pon algo en la tabla y dale con el cuchillo. Con unos cuantos golpes está cortado", encima, true);
        for (int i = 0; i < 3; i++) {
            clic(scene, encima, CocinaItems.CUCHILLO.asStack());
            scene.world().modifyBlockEntity(e, EncimeraBlockEntity.class, be -> {
                be.golpes++;
                be.ultimo = be.getLevel().getGameTime();
            });
            scene.effects().emitParticles(encima, scene.effects().simpleParticleEmitter(ParticleTypes.CRIT, new Vec3(0, 0.1, 0)), 4, 1);
            scene.idle(14);
        }
        scene.world().modifyBlockEntity(e, EncimeraBlockEntity.class, be -> {
            be.encima.clear();
            be.golpes = 0;
        });
        scene.idle(15);
        for (String s : new String[] { "lechuga_troceada", "tomate_rodajas", "cebolla_picada" }) {
            clic(scene, encima, cosa(s));
            scene.world().modifyBlockEntity(e, EncimeraBlockEntity.class, be -> be.encima.add(cosa(s)));
            scene.idle(18);
        }
        texto(scene, "Aquí también se montan los platos fríos: ensalada, hamburguesa, tacos, sushi y helado. Pon los ingredientes uno a uno", encima, true);
        clic(scene, encima, CocinaItems.PLATO.asStack());
        scene.world().modifyBlockEntity(e, EncimeraBlockEntity.class, be -> be.encima.clear());
        scene.idle(18);
        texto(scene, "Cuando esté todo, clic con un plato vacío. En el Recetario tienes lo que lleva cada uno", encima, true);
        scene.markAsFinished();
    }

    private static void echar(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos p, String que) {
        clic(scene, util.vector().topOf(p), cosa(que));
        scene.world().modifyBlockEntity(p, FuegoBlockEntity.class, be -> be.dentro.add(cosa(que)));
        scene.idle(18);
    }

    private static void arrancar(CreateSceneBuilder scene, BlockPos p, Plato que, int avance) {
        encender(scene, p, true);
        scene.world().modifyBlockEntity(p, FuegoBlockEntity.class, be -> {
            be.dentro.clear();
            que.lleva.forEach(i -> be.dentro.add(i.muestra()));
            be.receta = Receta.de(que.id);
            be.avance = avance;
            be.demo(true);
        });
    }

    /** La cocina, la freidora y el horno, con su punto y su quemado. */
    public static void fuego(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fuego", "Los fogones");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos c = util.grid().at(3, 1, 3), f = util.grid().at(1, 1, 3), h = util.grid().at(5, 1, 3);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        clic(scene, util.vector().topOf(c), CocinaItems.SARTEN.asStack());
        scene.world().modifyBlockEntity(c, FuegoBlockEntity.class, be -> be.util = 1);
        scene.idle(18);
        texto(scene, "A la cocina eléctrica hay que ponerle encima una sartén o una olla. Gasta energía solo mientras cocina", util.vector().topOf(c), true);
        for (String s : new String[] { "patatas_cortadas", "cebolla_picada", "minecraft:egg" })
            echar(scene, util, c, s);
        arrancar(scene, c, Plato.TORTILLA, 40);
        texto(scene, "Echa los ingredientes uno a uno. Al echar el último, empieza sola", util.vector().topOf(c), true);
        scene.world().modifyBlockEntity(c, FuegoBlockEntity.class, be -> be.avance = Plato.TORTILLA.tarda);
        scene.effects().indicateSuccess(c);
        texto(scene, "Cuando suena el timbre está en su punto. Sírvelo ya con un plato y sale con tres estrellas", util.vector().topOf(c), true);
        scene.world().modifyBlockEntity(c, FuegoBlockEntity.class, be -> be.avance = Plato.TORTILLA.tarda + FuegoBlockEntity.QUEMA + 1);
        scene.effects().emitParticles(util.vector().topOf(c), scene.effects().simpleParticleEmitter(ParticleTypes.LARGE_SMOKE, new Vec3(0, 0.08, 0)), 3, 60);
        texto(scene, "Si te despistas se va pasando, y a los diecisiete segundos se quema. Con el Gorro de chef puesto tienes el doble de tiempo", util.vector().topOf(c), true);
        scene.world().modifyBlockEntity(c, FuegoBlockEntity.class, be -> {
            be.dentro.clear();
            be.receta = null;
            be.demo(false);
        });
        encender(scene, c, false);
        arrancar(scene, f, Plato.CHURROS, 60);
        arrancar(scene, h, Plato.PIZZA, 60);
        texto(scene, "La freidora y el horno de pizza funcionan igual, cada uno con sus platos", util.vector().topOf(f), true);
        scene.idle(20);
        scene.markAsFinished();
    }

    private static ElementLink<EntityElement> cliente(CreateSceneBuilder scene, BlockPos silla, Direction mira, int cara, int globo, Plato p, int paciencia) {
        return scene.world().createEntity(w -> {
            AsientoEntity a = CocinaRegistro.ASIENTO.get().create(w);
            a.setPos(silla.getX() + 0.5, silla.getY() + 0.28, silla.getZ() + 0.5);
            a.setYRot(mira.toYRot());
            a.setOldPosAndRot();
            w.addFreshEntity(a);
            ClienteEntity e = CocinaRegistro.CLIENTE.get().create(w);
            e.setPos(silla.getX() + 0.5, silla.getY() + 0.28, silla.getZ() + 0.5);
            e.setYRot(mira.toYRot());
            e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = e.yRotO = mira.toYRot();
            e.setOldPosAndRot();
            e.posar(cara, globo, p, paciencia, false);
            e.setNoAi(true);
            e.startRiding(a, true);
            return e;
        });
    }

    private static void posar(CreateSceneBuilder scene, ElementLink<EntityElement> cual, int cara, int globo, Plato p, int paciencia, boolean come) {
        scene.world().modifyEntity(cual, e -> ((ClienteEntity) e).posar(cara, globo, p, paciencia, come));
    }

    /** La caja, las mesas, los pedidos y el crítico. */
    public static void restaurante(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("restaurante", "Tu propio restaurante");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos caja = util.grid().at(1, 1, 2), mesa = util.grid().at(5, 1, 3), otra = util.grid().at(5, 1, 6), pantalla = util.grid().at(1, 3, 7);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        texto(scene, "Pon mesas con sillas que las miren a menos de 20 bloques de la caja. En cada mesa caben cuatro", util.vector().topOf(mesa), true);
        encender(scene, caja, true);
        scene.world().modifyBlockEntity(caja, CajaBlockEntity.class, be -> be.demo(3.4f, List.of()));
        scene.world().modifyBlockEntity(mesa, MesaBlockEntity.class, be -> be.numero = 1);
        scene.world().modifyBlockEntity(otra, MesaBlockEntity.class, be -> be.numero = 2);
        texto(scene, "En la caja eliges la carta y los precios, y abres. Marca solo platos para los que tengas ingredientes", util.vector().topOf(caja), true);
        List<CajaBlockEntity.Pedido> piden = List.of(new CajaBlockEntity.Pedido(Plato.HAMBURGUESA, 1, 90, false), new CajaBlockEntity.Pedido(Plato.PATATAS, 1, 62, false), new CajaBlockEntity.Pedido(Plato.PIZZA, 2, 30, false));
        var a = cliente(scene, util.grid().at(4, 1, 3), Direction.EAST, 0, ClienteEntity.PIDE, Plato.HAMBURGUESA, 90);
        scene.idle(8);
        var b = cliente(scene, util.grid().at(6, 1, 3), Direction.WEST, 1, ClienteEntity.PIDE, Plato.PATATAS, 62);
        scene.idle(8);
        var d = cliente(scene, util.grid().at(4, 1, 6), Direction.EAST, 2, ClienteEntity.PIDE, Plato.PIZZA, 30);
        scene.world().modifyBlockEntity(pantalla, PantallaBlockEntity.class, be -> be.demo = piden);
        texto(scene, "Vienen clientes, se sientan y piden. La barra es la paciencia que les queda: si se acaba, se van sin pagar", util.vector().of(4.5, 3, 3.5), true);
        texto(scene, "La pantalla de pedidos enseña lo mismo en la cocina, con el número de la mesa", util.vector().centerOf(pantalla), true);
        clic(scene, util.vector().of(4.5, 2.6, 3.5), Plato.HAMBURGUESA.hecho(3));
        scene.world().modifyBlockEntity(mesa, MesaBlockEntity.class, be -> be.platos[MesaBlockEntity.lado(mesa, mesa.west())] = Plato.HAMBURGUESA.hecho(3));
        posar(scene, a, 0, ClienteEntity.NADA, Plato.HAMBURGUESA, 80, true);
        texto(scene, "Dale el plato con un clic. Cuantas más estrellas tenga y antes llegue, más paga y mejor habla de ti", util.vector().topOf(mesa), true);
        scene.world().modifyBlockEntity(mesa, MesaBlockEntity.class, be -> be.platos[MesaBlockEntity.lado(mesa, mesa.west())] = CocinaItems.PLATO.asStack());
        posar(scene, a, 0, ClienteEntity.ENCANTADO, Plato.HAMBURGUESA, 80, false);
        scene.idle(30);
        posar(scene, b, ClienteEntity.CRITICO, ClienteEntity.PIDE, Plato.ALITAS, 85, false);
        posar(scene, d, 2, ClienteEntity.PIDE, Plato.PIZZA, 20, false);
        texto(scene, "Cada diez clientes viene un crítico, de traje. Si su plato es perfecto y llega a tiempo, te da una Estrella Voltaje. Puedes ganar tres", util.vector().of(6.5, 3, 3.5), true);
        scene.idle(20);
        scene.markAsFinished();
    }

    /** El robot cocinero, el pase y el robot camarero. */
    public static void robots(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("robots", "La cocina automática");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos chef = util.grid().at(3, 1, 5), pase = util.grid().at(5, 1, 5), cofre = util.grid().at(2, 1, 5), mesa = util.grid().at(4, 1, 1);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        texto(scene, "El robot cocinero coge los ingredientes y los platos de los cofres y las neveras que tenga a menos de 3 bloques", util.vector().topOf(cofre), true);
        encender(scene, chef, true);
        encender(scene, pase, true);
        scene.world().modifyBlockEntity(pase, PaseBlockEntity.class, be -> be.demo(true));
        scene.world().modifyBlockEntity(chef, ChefBlockEntity.class, be -> be.demo(Plato.HAMBURGUESA, 20));
        texto(scene, "Los corta, los cocina y lo monta todo él. En su pantalla eliges si hace lo que vayan pidiendo o siempre el mismo plato", util.vector().topOf(chef), true);
        scene.world().modifyBlockEntity(chef, ChefBlockEntity.class, be -> be.demo(Plato.HAMBURGUESA, 130));
        scene.idle(60);
        encender(scene, chef, false);
        scene.world().modifyBlockEntity(chef, ChefBlockEntity.class, be -> {
            be.demo(false);
            be.haciendo = -1;
        });
        scene.world().modifyBlockEntity(pase, PaseBlockEntity.class, be -> be.platos[1] = Plato.HAMBURGUESA.hecho(2));
        texto(scene, "Deja el plato en el pase, que lo mantiene caliente. Tú también puedes dejar ahí los tuyos", util.vector().topOf(pase), true);
        var robot = scene.world().createEntity(w -> {
            CamareroEntity e = CocinaRegistro.CAMARERO.get().create(w);
            e.setPos(5.5, 1, 3.6);
            mirar(e, 0);
            e.color(9);
            e.setNoAi(true);
            e.posar(CamareroEntity.FELIZ, ItemStack.EMPTY, 0);
            return e;
        });
        var c = cliente(scene, util.grid().at(3, 1, 1), Direction.EAST, 4, ClienteEntity.PIDE, Plato.HAMBURGUESA, 70);
        texto(scene, "El robot camarero coge del pase lo que alguien está esperando...", util.vector().of(5.5, 2.6, 3.6), true);
        scene.world().modifyBlockEntity(pase, PaseBlockEntity.class, be -> be.platos[1] = ItemStack.EMPTY);
        scene.world().modifyEntity(robot, e -> ((CamareroEntity) e).posar(CamareroEntity.LLEVA, Plato.HAMBURGUESA.hecho(2), 0));
        scene.idle(12);
        for (int i = 1; i <= 36; i++) {
            float k = i / 36f;
            scene.world().modifyEntity(robot, e -> {
                e.setPos(5.5 - 1.7 * Math.max(0, k - 0.5) * 2 * 0.6, 1, 3.6 - 1.1 * Math.min(1, k * 1.4));
                mirar((CamareroEntity) e, k < 0.55f ? 180 : 160);
            });
            scene.idle(1);
        }
        scene.world().modifyEntity(robot, e -> ((CamareroEntity) e).posar(CamareroEntity.FELIZ, ItemStack.EMPTY, 0));
        scene.world().modifyBlockEntity(mesa, MesaBlockEntity.class, be -> be.platos[MesaBlockEntity.lado(mesa, mesa.west())] = Plato.HAMBURGUESA.hecho(2));
        posar(scene, c, 4, ClienteEntity.NADA, Plato.HAMBURGUESA, 70, true);
        texto(scene, "...y se lo lleva a la mesa. De vuelta recoge los platos vacíos, y cuando le falta batería se carga solo junto al pase", util.vector().topOf(mesa), true);
        scene.idle(20);
        scene.markAsFinished();
    }

    private static void mirar(CamareroEntity e, float a) {
        e.setYRot(a);
        e.yRotO = e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = a;
    }
}
