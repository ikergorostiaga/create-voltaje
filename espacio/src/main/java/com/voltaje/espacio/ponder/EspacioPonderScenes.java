package com.voltaje.espacio.ponder;

import java.util.List;
import java.util.Comparator;
import java.util.ArrayList;
import java.util.function.IntConsumer;

import com.voltaje.espacio.portal.PortalEstelarBlockEntity.Fase;
import com.voltaje.espacio.portal.PortalEstelarBlockEntity;
import com.voltaje.espacio.marte.TerraformadorBlockEntity;
import com.voltaje.espacio.asteroides.NaveMineraEntity;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.cohete.PlataformaBlock;
import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.carga.TorreCargaBlockEntity;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.esclusa.CompuertaBlockEntity;
import com.voltaje.espacio.europa.BalizaSonarBlock;
import com.voltaje.espacio.europa.BatiscafoEntity;
import com.voltaje.espacio.europa.GeiserBlockEntity;
import com.voltaje.espacio.europa.LeviatanEntity;
import com.voltaje.espacio.gravedad.GeneradorGravedadBlockEntity;
import com.voltaje.espacio.huerto.HuertoBlockEntity;
import com.voltaje.espacio.oxigeno.GeneradorOxigenoBlockEntity;
import com.voltaje.espacio.rover.RoverEntity;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.multibloque.Parte;

import net.minecraft.world.level.block.Blocks;
import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Espacio. Cada texto tiene su traducción en assets/voltaje_espacio/lang/*.json, con la clave
 * voltaje_espacio.ponder.escena.text_N (las escribe herramientas/datos_espacio.py leyendo este archivo).
 */
public class EspacioPonderScenes {

    // ---------------------------------------------------------------- ayudas

    private static CreateSceneBuilder empezar(SceneBuilder builder) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 5);
        return scene;
    }

    /** Muestra el suelo y luego todo lo que hay encima. */
    private static void mostrar(CreateSceneBuilder scene, SceneBuildingUtil util) {
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
    }

    private static void texto(CreateSceneBuilder scene, String text, Vec3 donde, boolean clave) {
        var t = scene.overlay().showText(70).text(text).placeNearTarget().pointAt(donde);
        if (clave)
            t.attachKeyFrame();
        scene.idle(80);
    }

    private static void textoMoviendo(CreateSceneBuilder scene, String text, Vec3 donde, IntConsumer cadaTick) {
        scene.overlay().showText(70).text(text).placeNearTarget().pointAt(donde).attachKeyFrame();
        for (int i = 0; i < 80; i++) {
            cadaTick.accept(i);
            scene.idle(1);
        }
    }

    private static void clic(CreateSceneBuilder scene, Vec3 donde, ItemStack con) {
        scene.overlay().showControls(donde, Pointing.DOWN, 60).rightClick().withItem(con);
    }

    private static void marcha(CreateSceneBuilder scene, BlockPos pos, boolean encendida) {
        scene.world().modifyBlockEntity(pos, AparatoBlockEntity.class, be -> be.demo(encendida));
        scene.world().modifyBlock(pos, st -> st.setValue(BloqueConBE.ACTIVA, encendida), false);
    }

    private static void particulas(CreateSceneBuilder scene, Vec3 donde, ParticleOptions tipo, Vec3 hacia, float cuantas, int ticks) {
        scene.effects().emitParticles(donde, scene.effects().simpleParticleEmitter(tipo, hacia), cuantas, ticks);
    }

    /** Un astronauta (un soporte de armadura con el traje puesto). */
    private static ElementLink<EntityElement> astronauta(CreateSceneBuilder scene, Vec3 donde, float giro) {
        return scene.world().createEntity(w -> {
            ArmorStand a = EntityType.ARMOR_STAND.create(w);
            a.setPos(donde);
            a.setOldPosAndRot();
            a.setYRot(giro);
            a.yRotO = giro;
            a.setNoGravity(true);
            a.setShowArms(true);
            a.setNoBasePlate(true);
            a.setItemSlot(EquipmentSlot.HEAD, EspacioItems.CASCO.asStack());
            a.setItemSlot(EquipmentSlot.CHEST, EspacioItems.PECHERA.asStack());
            a.setItemSlot(EquipmentSlot.LEGS, EspacioItems.PANTALONES.asStack());
            a.setItemSlot(EquipmentSlot.FEET, EspacioItems.BOTAS.asStack());
            return a;
        });
    }

    private static void poner(CreateSceneBuilder scene, ElementLink<EntityElement> quien, Vec3 donde) {
        scene.world().modifyEntity(quien, e -> e.setPos(donde));
    }

    /** Lo alto que está alguien que salta con esa gravedad, a los t ticks (0 cuando ya ha caído). */
    private static double salto(double t, double gravedad) {
        return Math.max(0, 0.42 * t - 0.04 * gravedad * t * t);
    }

    // ---------------------------------------------------------------- escenas

    public static void cohete(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("cohete_lunar", "A la Luna en cohete");
        scene.scaleSceneView(0.45f);
        scene.setSceneOffsetY(-3.5f);
        mostrar(scene, util);
        BlockPos pad = util.grid().at(2, 1, 2);
        formarPista(scene, util, pad);
        texto(scene, "El cohete sale de la Plataforma de lanzamiento de Voltaje: la de los satélites, con 3x3 bloques", util.vector().topOf(pad), true);
        Vec3 sitio = util.vector().topOf(pad);
        clic(scene, sitio, EspacioItems.COHETE.asStack());
        scene.idle(10);
        var c = scene.world().createEntity(w -> {
            CoheteLunarEntity e = EspacioRegistro.COHETE.get().create(w);
            e.setPos(sitio);
            e.setOldPosAndRot();
            e.setYRot(180);
            e.yRotO = 180;
            return e;
        });
        particulas(scene, sitio.add(0, 0.2, 0), ParticleTypes.CLOUD, Vec3.ZERO, 6, 3);
        texto(scene, "Clic derecho con el cohete para ponerlo encima. Hace falta que se vea el cielo", sitio.add(0, 5, 0), true);
        texto(scene, "Se llena solo de la gasolina de la plataforma. Caben 12.000 mB, y cada viaje gasta 5.000", sitio.add(0, 2, 0), true);
        texto(scene, "Clic derecho para subirte: hay dos plazas. Con izquierda y derecha eliges la Luna o la estación espacial, y con la tecla de saltar empieza la cuenta atrás", sitio.add(0, 6, 0), true);
        scene.world().modifyEntity(c, e -> ((CoheteLunarEntity) e).demo(CoheteLunarEntity.CUENTA));
        scene.idle(95);
        scene.world().modifyEntity(c, e -> ((CoheteLunarEntity) e).demo(CoheteLunarEntity.SUBIENDO));
        scene.idle(70);
        scene.world().modifyEntity(c, Entity::discard);
        texto(scene, "Aparta: el fuego de los motores quema. Arriba del todo, el cohete llega a la Luna", sitio, true);
        texto(scene, "Al bajar frena solo, y con las teclas de andar eliges dónde posarse. Para volver, dale otra vez a saltar", sitio, true);
        texto(scene, "Agachado y clic derecho lo guarda en el inventario con su gasolina", sitio, false);
    }

    /** La plataforma de 3x3 ya montada, con su centro ahí. */
    private static void formarPista(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos pad) {
        scene.world().modifyBlock(pad, st -> st.setValue(PlataformaBlock.FORMADO, true), false);
        BlockPos min = pad.offset(-1, 0, -1), max = pad.offset(1, 0, 1);
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            int parte = Parte.indice(p, min, max);
            scene.world().modifyBlock(p.immutable(), st -> st.hasProperty(Parte.PARTE) ? st.setValue(Parte.PARTE, parte) : st, false);
        }
    }

    private static ElementLink<EntityElement> cohete(CreateSceneBuilder scene, EntityType<? extends CoheteLunarEntity> tipo, Vec3 sitio) {
        return scene.world().createEntity(w -> {
            CoheteLunarEntity e = tipo.create(w);
            e.setPos(sitio);
            e.setOldPosAndRot();
            e.setYRot(180);
            e.yRotO = 180;
            return e;
        });
    }

    public static void marciano(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("cohete_marciano", "A Marte en el cohete grande");
        scene.scaleSceneView(0.34f);
        scene.setSceneOffsetY(-6);
        mostrar(scene, util);
        BlockPos pad = util.grid().at(2, 1, 2);
        formarPista(scene, util, pad);
        Vec3 sitio = util.vector().topOf(pad);
        clic(scene, sitio, EspacioItems.COHETE_MARCIANO.asStack());
        scene.idle(10);
        var c = cohete(scene, EspacioRegistro.COHETE_MARCIANO.get(), sitio);
        texto(scene, "El cohete marciano también sale de la Plataforma de lanzamiento. Caben 40.000 mB de gasolina", sitio.add(0, 3, 0), true);
        texto(scene, "Tiene cuatro plazas. Dentro, con izquierda y derecha se elige adónde ir: a la estación, a la Luna o a Marte", sitio.add(0, 9.5, 0), true);
        scene.world().modifyEntity(c, e -> ((CoheteLunarEntity) e).demo(CoheteLunarEntity.CUENTA));
        scene.idle(95);
        scene.world().modifyEntity(c, e -> ((CoheteLunarEntity) e).demo(CoheteLunarEntity.SUBIENDO));
        scene.idle(75);
        scene.world().modifyEntity(c, Entity::discard);
        texto(scene, "Para salir de la Tierra lleva dos propulsores, que se sueltan a mitad de camino. Al volver, la plataforma le pone otros", sitio, true);
        texto(scene, "Agachado y clic derecho abre la bodega, de 54 huecos. Dale un golpe para guardarlo con todo lo que lleva", sitio, false);
    }

    private static void torre(CreateSceneBuilder scene, BlockPos pos, boolean conCohete, boolean trabajando, String como) {
        scene.world().modifyBlockEntity(pos, TorreCargaBlockEntity.class, be -> be.demo(conCohete, trabajando, como));
    }

    public static void carga(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("torre_carga", "Mandar objetos solos con el cohete de carga");
        scene.scaleSceneView(0.55f);
        scene.setSceneOffsetY(-2.5f);
        mostrar(scene, util);
        BlockPos pad = util.grid().at(2, 1, 2), torre = util.grid().at(4, 1, 2);
        formarPista(scene, util, pad);
        Vec3 sitio = util.vector().topOf(pad), arriba = util.vector().topOf(torre.above(3));
        clic(scene, sitio, EspacioItems.COHETE_CARGA.asStack());
        scene.idle(10);
        var c = cohete(scene, EspacioRegistro.COHETE_CARGA.get(), sitio);
        torre(scene, torre, true, false, "Listo");
        texto(scene, "Pon la Torre de carga pegada a una Plataforma de lanzamiento, con el cohete de carga encima", arriba, true);
        torre(scene, torre, true, true, "Cargando");
        texto(scene, "Lo que le metas, a mano, con tolvas o con tubos, lo sube al cohete. Gasta energía", util.vector().topOf(util.grid().at(4, 2, 1)), true);
        texto(scene, "En su pantalla le pones nombre, y eliges a qué otra torre va y cuándo sale", util.vector().blockSurface(torre, Direction.NORTH), true);
        torre(scene, torre, true, false, "Despegando");
        scene.world().modifyEntity(c, e -> ((CoheteLunarEntity) e).demo(CoheteLunarEntity.CUENTA));
        scene.idle(95);
        scene.world().modifyEntity(c, e -> ((CoheteLunarEntity) e).demo(CoheteLunarEntity.SUBIENDO));
        scene.idle(65);
        scene.world().modifyEntity(c, Entity::discard);
        texto(scene, "Va él solo, aunque no haya nadie allí. La otra torre lo descarga, y las tolvas se lo llevan", arriba, true);
        texto(scene, "Hace falta una torre y una plataforma en cada sitio, y gasolina para la vuelta", sitio, false);
    }

    public static void marte(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("marte", "Qué hay en Marte");
        mostrar(scene, util);
        Vec3 sitio = util.vector().topOf(util.grid().at(1, 0, 1));
        var quien = astronauta(scene, sitio, 180);
        textoMoviendo(scene, "Allí pesas la tercera parte que en la Tierra, y tampoco hay aire: no te olvides del traje", sitio.add(0, 1.6, 0),
                i -> poner(scene, quien, sitio.add(0, salto(i % 40, 0.38) * 0.6, 0)));
        BlockPos wolframio = util.grid().at(1, 1, 3);
        scene.overlay().showOutlineWithText(util.select().position(wolframio), 70).colored(PonderPalette.WHITE)
                .text("El wolframio solo está allí: en lo hondo y en los volcanes. También hay olivino y mucho hierro").placeNearTarget()
                .pointAt(util.vector().centerOf(wolframio)).attachKeyFrame();
        scene.idle(80);
        clic(scene, util.vector().topOf(util.grid().at(3, 1, 1)), EspacioItems.LINGOTE_WOLFRAMIO.asStack());
        scene.world().modifyEntity(quien, e -> {
            for (EquipmentSlot h : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET })
                ((ArmorStand) e).getItemBySlot(h).set(EspacioRegistro.BLINDADO.get(), true);
        });
        texto(scene, "Con olivino y wolframio blindas el traje en una mesa de herrería: protege como la netherita", util.vector().topOf(util.grid().at(3, 1, 1)), true);
        for (int i = 0; i < 6; i++)
            particulas(scene, util.vector().of(-0.5, 1.2 + i * 0.4, (i * 2) % 5 + 0.5), EspacioRegistro.POLVO.get(), new Vec3(0.28, 0, 0.05), 1, 80);
        texto(scene, "Cada poco llega una tormenta de polvo: casi no se ve, el viento empuja y los paneles solares se paran", sitio.add(0, 1.8, 0), true);
        texto(scene, "Busca la colonia abandonada y las sondas estrelladas. Y bajo la arena hay hielo para el oxígeno", util.vector().topOf(util.grid().at(2, 0, 2)), false);
    }

    public static void traje(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("traje_espacial", "El traje espacial y el oxígeno");
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(20);
        Vec3 sitio = util.vector().topOf(util.grid().at(2, 0, 2));
        var quien = astronauta(scene, sitio, 180);
        scene.idle(10);
        texto(scene, "En la Luna no hay aire. Para respirar hacen falta las cuatro piezas del traje", sitio.add(0, 1.6, 0), true);
        texto(scene, "La mochila lleva 15 minutos de oxígeno. Lo que te queda sale en la pantalla, y te avisa cuando hay poco", sitio.add(0, 1.2, 0), true);
        scene.overlay().showControls(sitio.add(0, 2.2, 0), Pointing.DOWN, 60).rightClick().withItem(EspacioItems.BOMBONA.asStack());
        particulas(scene, sitio.add(0, 1.2, 0.4), ParticleTypes.CLOUD, new Vec3(0, 0.05, 0), 2, 12);
        texto(scene, "Una Bombona de oxígeno da 10 minutos más: clic derecho con ella en la mano", sitio.add(0, 1.2, 0), true);
        for (int s = 0; s < 2; s++) {
            for (int t = 0; t < 63; t++) {
                Vec3 p = sitio.add(0, salto(t, 0.17), 0);
                poner(scene, quien, p);
                scene.idle(1);
            }
            if (s == 0)
                scene.overlay().showText(70).text("Allí pesas seis veces menos: saltas muy alto y caes despacio, sin hacerte daño").placeNearTarget().pointAt(sitio.add(0, 2, 0))
                        .attachKeyFrame();
        }
        scene.idle(20);
        texto(scene, "También sirve debajo del agua. Se vuelve a llenar donde llegue el aire de un Generador de oxígeno", sitio.add(0, 1.2, 0), false);
    }

    public static void oxigeno(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("generador_oxigeno", "Respirar en la base con el Generador de oxígeno");
        scene.scaleSceneView(0.95f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        BlockPos gen = util.grid().at(2, 1, 3), puerta = util.grid().at(1, 1, 0);
        Vec3 arriba = util.vector().topOf(gen);
        scene.world().showSection(util.select().fromTo(2, 1, 3, 3, 1, 3), Direction.DOWN);
        scene.idle(15);
        clic(scene, arriba, EspacioBlocks.HIELO_LUNAR.asStack());
        texto(scene, "Necesita energía, y agua o hielo. En la Luna hay hielo en las cuevas y en el fondo de los cráteres hondos", arriba, true);
        scene.world().modifyBlockEntityNBT(util.select().position(gen), GeneradorOxigenoBlockEntity.class, nbt -> nbt.putInt("Radio", 3));
        marcha(scene, gen, true);
        scene.idle(30);
        texto(scene, "Al aire libre solo hace una burbuja pequeña, de hasta 6 bloques", arriba.add(0, 1.5, 0), true);
        // las paredes, el techo y la puerta
        marcha(scene, gen, false);
        scene.idle(15);
        scene.world().showSection(util.select().layers(1, 3).substract(util.select().fromTo(1, 1, 1, 3, 3, 3)), Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(util.select().layer(4), Direction.DOWN);
        scene.idle(20);
        LongOpenHashSet aire = new LongOpenHashSet();
        for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 3, 3, 3))
            if (p.getY() > 1 || p.getZ() < 3 || p.getX() == 1)
                aire.add(p.asLong());
        aire.add(puerta.asLong());
        aire.add(puerta.above().asLong());
        scene.world().modifyBlockEntity(gen, GeneradorOxigenoBlockEntity.class, be -> be.demoSala(true, aire));
        marcha(scene, gen, true);
        texto(scene, "En un sitio cerrado llena de aire todo el hueco, tenga la forma que tenga", util.vector().of(2.5, 3, 1.5), true);
        astronauta(scene, util.vector().topOf(util.grid().at(3, 0, 1)), 150);
        texto(scene, "Dentro se respira sin el traje, y los trajes y las bombonas que lleves encima se llenan solos", util.vector().of(3.5, 2.4, 1.5), false);
        texto(scene, "Cada generador llena 200 bloques de aire. Si la base es más grande, pon más: se la reparten entre todos", arriba, true);
        texto(scene, "Las habitaciones unidas por puertas cerradas cuentan juntas. Los cables y los tubos pueden cruzar las paredes", util.vector().of(1.5, 2.5, 0.5), false);
        // se abre la puerta
        scene.world().modifyBlocks(util.select().fromTo(puerta, puerta.above()), st -> st.setValue(DoorBlock.OPEN, true), false);
        particulas(scene, util.vector().of(1.5, 2, 0.3), ParticleTypes.CLOUD, new Vec3(0, 0.04, -0.14), 1.5f, 70);
        texto(scene, "Si dejas abierta una puerta al exterior, o hay un agujero, el aire se escapa en 10 segundos. Para salir sin perderlo están las Compuertas de esclusa", util.vector().of(1.5, 2.5, 0.5), true);
        scene.world().modifyBlocks(util.select().fromTo(puerta, puerta.above()), st -> st.setValue(DoorBlock.OPEN, false), false);
        texto(scene, "Su pantalla dice cuántos bloques hay que llenar, cuántos generadores faltan y por dónde se escapa el aire", arriba, true);
        texto(scene, "Además protege la base de los meteoritos: se deshacen al acercarse", util.vector().of(2.5, 5, 2.5), false);
    }

    public static void gravedad(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("generador_gravedad", "Cambiar lo que pesas con el Generador de gravedad");
        scene.scaleSceneView(0.7f);
        mostrar(scene, util);
        BlockPos gen = util.grid().at(2, 1, 2);
        Vec3 arriba = util.vector().topOf(gen), sitio = util.vector().topOf(util.grid().at(3, 0, 0));
        var quien = astronauta(scene, sitio, 180);
        scene.world().modifyBlockEntityNBT(util.select().position(gen), GeneradorGravedadBlockEntity.class, nbt -> nbt.putInt("Radio", 4));
        marcha(scene, gen, true);
        texto(scene, "Con energía cambia la gravedad en toda la habitación cerrada donde está, hasta las esquinas. Fuera no se nota", arriba, true);
        texto(scene, "Al aire libre, o si eliges Esfera en su pantalla, llega hasta 24 bloques a su alrededor. Puedes elegir entre cuatro", arriba.add(0, 1, 0), true);
        textoMoviendo(scene, "Normal: en la Luna, para andar por la base como en casa", sitio.add(0, 1, 0), i -> poner(scene, quien, sitio.add(0, salto(i % 24, 1), 0)));
        modo(scene, util, gen, 1);
        textoMoviendo(scene, "Lunar: en la Tierra, para saltar muy alto", sitio.add(0, 2, 0), i -> poner(scene, quien, sitio.add(0, salto(i, 0.17), 0)));
        modo(scene, util, gen, 2);
        textoMoviendo(scene, "Cero: flotas. Saltar te sube y agacharte te baja", sitio.add(0, 2, 0),
                i -> poner(scene, quien, sitio.add(0, 1.3 * Math.min(1, i / 40.0) + 0.1 * Math.sin(i * 0.15), 0)));
        modo(scene, util, gen, 3);
        textoMoviendo(scene, "Pesada: nadie salta, y los que caen se hacen más daño. Los monstruos también", sitio.add(0, 1, 0),
                i -> poner(scene, quien, sitio.add(0, Math.max(0, 1.3 - 0.06 * i * i), 0)));
    }

    private static void modo(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos gen, int cual) {
        scene.world().modifyBlockEntityNBT(util.select().position(gen), GeneradorGravedadBlockEntity.class, nbt -> nbt.putInt("Modo", cual));
    }

    public static void esclusa(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("compuerta_esclusa", "Salir de la base sin perder aire: la esclusa");
        scene.scaleSceneView(0.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(15);
        BlockPos una = util.grid().at(1, 1, 0), otra = util.grid().at(1, 1, 4);
        compuerta(scene, una, false, CompuertaBlockEntity.LIBRE);
        compuerta(scene, otra, false, CompuertaBlockEntity.LIBRE);
        scene.world().showSection(util.select().fromTo(una, util.grid().at(3, 3, 0)), Direction.DOWN);
        scene.idle(20);
        Vec3 puerta = util.vector().of(2.5, 2.5, 0.3);
        texto(scene, "Pon las Compuertas de esclusa como un muro: un rectángulo de 2 a 5 bloques de alto y hasta 5 de ancho. Todas juntas son una sola puerta", puerta, true);
        scene.world().showSection(util.select().fromTo(otra, util.grid().at(3, 3, 4)), Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(util.select().layersFrom(1).substract(util.select().fromTo(una, util.grid().at(3, 3, 0))).substract(util.select().fromTo(otra, util.grid().at(3, 3, 4))), Direction.DOWN);
        scene.idle(20);
        texto(scene, "Pon otra enfrente, a 10 bloques como mucho, con la cámara bien cerrada en medio", util.vector().of(2.5, 2.5, 4), true);
        Vec3 fuera = util.vector().of(2.5, 1, -1.2), dentro = util.vector().of(2.5, 1, 2.5), lejos = util.vector().of(2.5, 1, 6);
        var quien = astronauta(scene, fuera, 0);
        scene.idle(10);
        compuerta(scene, una, true, CompuertaBlockEntity.LIBRE);
        compuerta(scene, otra, false, CompuertaBlockEntity.OCUPADA);
        scene.idle(16);
        textoMoviendo(scene, "Se abren solas al acercarte: entra en la cámara", puerta, i -> poner(scene, quien, fuera.lerp(dentro, Math.min(1, i / 45.0))));
        compuerta(scene, una, false, CompuertaBlockEntity.ESPERA);
        scene.idle(16);
        for (int x = 0; x < 2; x++)
            for (int z = 0; z < 2; z++)
                particulas(scene, util.vector().of(1.3 + x * 2.4, 3.7, 1.3 + z * 2.4), ParticleTypes.CLOUD, new Vec3(0, -0.14, 0), 0.6f, 30);
        compuerta(scene, otra, false, CompuertaBlockEntity.ESPERA);
        scene.idle(32);
        compuerta(scene, otra, true, CompuertaBlockEntity.LIBRE);
        compuerta(scene, una, false, CompuertaBlockEntity.OCUPADA);
        textoMoviendo(scene, "La primera se cierra, sale vapor y solo entonces se abre la otra. Nunca están abiertas las dos", util.vector().of(2.5, 2.5, 4),
                i -> poner(scene, quien, dentro.lerp(lejos, Math.max(0, Math.min(1, (i - 14) / 55.0)))));
        scene.world().modifyEntity(quien, Entity::discard);
        compuerta(scene, otra, false, CompuertaBlockEntity.LIBRE);
        texto(scene, "La luz de encima te dice cómo está: verde, libre; ámbar, espera; roja, la otra está abierta", util.vector().of(2.5, 3.8, 0), true);
        texto(scene, "Agachado y clic derecho eliges: que se abra sola, solo con un clic o con redstone, con llave, o Interior: una puerta normal entre dos salas con aire", puerta, false);
    }

    private static void compuerta(CreateSceneBuilder scene, BlockPos esquina, boolean abierta, int luz) {
        scene.world().modifyBlockEntity(esquina, CompuertaBlockEntity.class, be -> be.demo(3, 3, abierta, luz));
    }

    public static void huerto(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("huerto_espacial", "Oxígeno con plantas: el Huerto espacial");
        mostrar(scene, util);
        BlockPos uno = util.grid().at(1, 1, 2), dos = util.grid().at(3, 1, 2);
        Vec3 arriba = util.vector().topOf(uno);
        clic(scene, arriba, new ItemStack(Items.CARROT));
        scene.idle(10);
        planta(scene, uno, Items.CARROT, 0);
        texto(scene, "Clic derecho con semillas de trigo, zanahorias, patatas o semillas de remolacha para plantarlas", arriba, true);
        marcha(scene, uno, true);
        textoMoviendo(scene, "Con energía y una planta da aire a 100 bloques de la habitación cerrada donde está. No gasta agua", arriba,
                i -> planta(scene, uno, Items.CARROT, i / 79f));
        planta(scene, dos, Items.WHEAT_SEEDS, 0.6f);
        marcha(scene, dos, true);
        texto(scene, "Se suma a los demás huertos y a los Generadores de oxígeno", util.vector().topOf(dos), true);
        planta(scene, uno, Items.CARROT, 0);
        texto(scene, "Cuando la planta madura, la cosecha y la vuelve a plantar él solo. Recógela en su pantalla o con una tolva", arriba, true);
    }

    private static void planta(CreateSceneBuilder scene, BlockPos pos, Item semilla, float crecida) {
        scene.world().modifyBlockEntity(pos, HuertoBlockEntity.class, be -> be.demo(new ItemStack(semilla), crecida));
    }

    public static void rover(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("rover", "Conducir por la Luna con el Rover");
        scene.scaleSceneView(0.8f);
        mostrar(scene, util);
        Vec3 sitio = util.vector().of(2.5, 1, 3.4), lejos = util.vector().of(2.5, 1, 1.4);
        var r = scene.world().createEntity(w -> {
            RoverEntity e = EspacioRegistro.ROVER.get().create(w);
            e.setPos(sitio);
            e.setOldPosAndRot();
            e.setYRot(180);
            e.yRotO = 180;
            return e;
        });
        scene.idle(15);
        texto(scene, "El Rover lleva a dos personas y tiene aire dentro: no hace falta el traje", sitio.add(0, 1.8, -0.5), true);
        textoMoviendo(scene, "Sube solo los escalones de un bloque, y la tecla de saltar le da un impulso para pasar los cráteres", sitio.add(0, 1.2, -1), i -> {
            double a = Math.min(1, i / 40.0), salta = i < 45 ? 0 : Math.max(0, 0.13 * (i - 45) - 0.0037 * (i - 45) * (i - 45));
            poner(scene, r, sitio.lerp(lejos, a).add(0, salta, 0));
        });
        texto(scene, "El panel del techo lo carga con la luz del sol. También el Poste de carga de Voltaje", lejos.add(0, 2.3, 0), true);
        clic(scene, lejos.add(0, 2.4, 0), EspacioItems.BOMBONA.asStack());
        texto(scene, "El aire dura media hora para uno. Se rellena donde lo haya, o con una Bombona de oxígeno", lejos.add(0, 1.6, 0.9), true);
        texto(scene, "Agachado y clic derecho abre el maletero. Dale un golpe para guardarlo con todo lo que lleva", lejos.add(0, 1, 1.4), false);
    }

    public static void propulsores(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("propulsores", "Volar por el espacio con los propulsores del traje");
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(20);
        Vec3 sitio = util.vector().topOf(util.grid().at(2, 0, 2));
        var quien = astronauta(scene, sitio, 0);
        scene.idle(10);
        clic(scene, sitio.add(0, 2.2, 0), EspacioItems.PROPULSORES.asStack());
        scene.idle(15);
        scene.world().modifyEntity(quien, e -> ((ArmorStand) e).getItemBySlot(EquipmentSlot.CHEST).set(EspacioRegistro.PROPULSORES.get(), true));
        texto(scene, "Con la mochila espacial puesta, dale clic derecho a los propulsores para montarlos en ella", sitio.add(0, 1.2, 0), true);
        texto(scene, "La mochila ahora guarda energía: cárgala como cualquier objeto eléctrico", sitio.add(0, 1.2, 0), true);
        for (int i = 0; i < 6; i++)
            particulas(scene, sitio.add(i % 2 == 0 ? -0.4 : 0.4, 0.8 + i * 0.25, -0.4), ParticleTypes.POOF, new Vec3(i % 2 == 0 ? -0.05 : 0.05, -0.1, -0.05), 0.7f, 70);
        textoMoviendo(scene, "Salta dos veces para volar. Con poca gravedad gastan cuatro veces menos", sitio.add(0, 2, 0),
                i -> poner(scene, quien, sitio.add(0.8 * Math.sin(i * 0.04), 1.5 * Math.min(1, i / 35.0) + 0.1 * Math.sin(i * 0.12), 0)));
    }

    public static void helio(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("generador_helio", "Mucha energía con el helio-3");
        mostrar(scene, util);
        BlockPos gen = util.grid().at(2, 1, 2), cristal = util.grid().at(0, 2, 3);
        texto(scene, "El helio-3 crece en cristales, dentro de las geodas turquesa que hay bajo el suelo de la Luna", util.vector().centerOf(cristal), true);
        clic(scene, util.vector().topOf(gen), EspacioItems.HELIO3.asStack());
        scene.idle(20);
        marcha(scene, gen, true);
        texto(scene, "Un cristal da 2.500 FE/t durante un minuto: 3 millones de FE. También se los pueden meter las tolvas", util.vector().topOf(gen), true);
        texto(scene, "Reparte la energía a los cables y a lo que tenga pegado, y guarda 4 millones", util.vector().blockSurface(util.grid().at(3, 1, 2), Direction.UP), true);
        texto(scene, "Ni humo ni radiación. Si su batería está llena, no gasta cristales", util.vector().topOf(gen), false);
    }

    public static void luna(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("la_luna", "Qué hay en la Luna");
        mostrar(scene, util);
        BlockPos titanio = util.grid().at(1, 1, 3), litio = util.grid().at(3, 1, 3), hierro = util.grid().at(2, 1, 3);
        scene.overlay().showOutlineWithText(util.select().position(titanio), 70).colored(PonderPalette.BLUE)
                .text("El titanio solo se encuentra allí. Da herramientas mejores que las de diamante, y piezas para las máquinas del espacio").placeNearTarget()
                .pointAt(util.vector().centerOf(titanio)).attachKeyFrame();
        scene.idle(80);
        texto(scene, "También hay hierro y litio, y mucho más que en la Tierra", util.vector().topOf(litio).lerp(util.vector().topOf(hierro), 0.5), true);
        Vec3 choque = util.vector().topOf(util.grid().at(1, 0, 1));
        scene.world().createEntity(w -> {
            var m = EspacioRegistro.METEORITO.get().create(w);
            m.setPos(choque.add(5, 12, 0));
            m.setOldPosAndRot();
            m.setDeltaMovement(new Vec3(-5, -12, 0).scale(1 / 24.0));
            return m;
        });
        scene.idle(23);
        scene.world().modifyEntities(com.voltaje.espacio.luna.MeteoritoLunarEntity.class, Entity::discard);
        particulas(scene, choque, ParticleTypes.EXPLOSION, Vec3.ZERO, 4, 3);
        particulas(scene, choque, ParticleTypes.LAVA, Vec3.ZERO, 6, 3);
        scene.world().setBlock(util.grid().at(1, 1, 1), EspacioBlocks.METEORITO.getDefaultState(), false);
        texto(scene, "De vez en cuando llueven meteoritos: ponte a cubierto. Donde caen dejan una roca con minerales", choque.add(0, 1, 0), true);
        texto(scene, "Y no te vayas sin plantar tu bandera. Con un tinte le cambias el color", util.vector().topOf(util.grid().at(3, 1, 1)), true);
        texto(scene, "Busca las bases abandonadas: guardan trajes, oxígeno y titanio", util.vector().topOf(util.grid().at(2, 0, 2)), false);
    }

    // ---------------------------------------------------------------- la estación y los selenitas

    public static void estacion(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("estacion", "Construir tu estación espacial");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.62f);
        scene.setSceneOffsetY(-2);
        // el final del núcleo, y luego el nudo, rebanada a rebanada
        scene.world().showSection(util.select().fromTo(2, 1, 7, 8, 7, 10), Direction.UP);
        scene.idle(25);
        BlockPos puerto = util.grid().at(5, 4, 7);
        texto(scene, "La estación te espera en órbita: en el cohete, elige con izquierda y derecha ir allí. Tiene aire, corriente y una plataforma", util.vector().topOf(5, 7, 9), true);
        texto(scene, "Se agranda por los Puertos de acoplamiento. También puedes poner puertos nuevos en cualquier pared", util.vector().blockSurface(puerto, Direction.NORTH), true);
        clic(scene, util.vector().blockSurface(puerto, Direction.NORTH), EspacioItems.MODULO_NUDO.asStack());
        scene.idle(40);
        for (int z = 6; z >= 0; z--) {
            scene.world().showSection(util.select().fromTo(2, 1, z, 8, 7, z), Direction.SOUTH);
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3;
                particulas(scene, new Vec3(5.5 + 3.8 * Math.cos(a), 4.5 + 3.8 * Math.sin(a), z + 0.5), ParticleTypes.POOF, new Vec3(0.08 * Math.cos(a), 0.08 * Math.sin(a), 0), 1, 2);
            }
            scene.idle(6);
        }
        scene.idle(10);
        texto(scene, "Dale clic derecho con un módulo y se despliega solo hacia fuera. Al acabar, se abre el paso", util.vector().topOf(5, 7, 3), true);
        texto(scene, "Cada módulo trae su oxígeno, y coge la corriente del anterior por un cable que va por debajo", util.vector().blockSurface(util.grid().at(5, 1, 0), Direction.NORTH), true);
        texto(scene, "Este es el nudo, con tres puertos más. Hay otros cinco: vivienda, invernadero, paneles solares, cúpula y atraque", util.vector().blockSurface(util.grid().at(2, 4, 3), Direction.WEST), true);
        texto(scene, "Allí no pesas nada: la tecla de saltar te sube y la de agacharte te baja. Un Generador de gravedad lo arregla", util.vector().topOf(5, 7, 5), false);
        texto(scene, "Si te alejas hacia abajo, la Tierra tira de ti: atraviesas la atmósfera ardiendo y caes desde el cielo", util.vector().blockSurface(util.grid().at(5, 1, 0), Direction.DOWN), false);
    }

    private static <T extends net.minecraft.world.entity.LivingEntity> ElementLink<EntityElement> bicho(CreateSceneBuilder scene, EntityType<T> tipo, Vec3 donde, float giro) {
        return scene.world().createEntity(w -> {
            T b = tipo.create(w);
            b.setPos(donde);
            b.setOldPosAndRot();
            b.setYRot(giro);
            b.yRotO = b.yBodyRot = b.yBodyRotO = b.yHeadRot = b.yHeadRotO = giro;
            b.setNoGravity(true);
            if (b instanceof net.minecraft.world.entity.Mob m)
                m.setNoAi(true);
            return b;
        });
    }

    public static void selenitas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("selenitas", "Los habitantes de la Luna");
        scene.scaleSceneView(0.8f);
        mostrar(scene, util);
        Vec3 aqui = util.vector().topOf(1, 0, 2), alli = util.vector().topOf(3, 0, 1);
        var larva = bicho(scene, EspacioRegistro.LARVA.get(), aqui, 160);
        var grande = bicho(scene, EspacioRegistro.SELENITA.get(), alli, 200);
        scene.idle(15);
        texto(scene, "En las cuevas de la Luna viven los selenitas. Las larvas saltan a morder, y los grandes dan zarpazos y escupen ácido", alli.add(0, 1.8, 0), true);
        texto(scene, "Sus nidos están forrados de resina y tienen algún barril. Si rompes un huevo sin toque de seda, puede salir una larva", util.vector().topOf(util.grid().at(4, 1, 3)), true);
        texto(scene, "Dejan quitina y gelatina lunar: comerla te deja ver a oscuras y caer despacio", aqui.add(0, 0.5, 0), false);
        scene.world().modifyEntity(larva, Entity::discard);
        scene.world().modifyEntity(grande, Entity::discard);
        scene.idle(10);
        BlockPos capullo = util.grid().at(2, 1, 2);
        scene.world().setBlock(capullo, EspacioBlocks.CAPULLO.getDefaultState(), true);
        scene.idle(10);
        texto(scene, "En algunos cráteres hay un nido enorme con un capullo real en medio. Si te acercas, despierta", util.vector().topOf(capullo).add(0, 1.5, 0), true);
        for (int i = 0; i < 3; i++) {
            particulas(scene, util.vector().centerOf(capullo).add(0, 0.6, 0), ParticleTypes.ITEM_SLIME, Vec3.ZERO, 8, 4);
            scene.idle(12);
        }
        scene.world().setBlock(capullo, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), true);
        particulas(scene, util.vector().centerOf(capullo), ParticleTypes.EXPLOSION, Vec3.ZERO, 4, 3);
        bicho(scene, EspacioRegistro.REINA.get(), util.vector().topOf(2, 0, 2), 180);
        scene.idle(15);
        texto(scene, "¡La reina! Salta, llama a sus larvas y escupe ráfagas de ácido. Con media vida se enfurece: lleva el traje blindado", util.vector().topOf(2, 3, 2), true);
        texto(scene, "Suelta el Corazón de la reina, con el que se hace la Pistola de gravedad", util.vector().topOf(2, 1, 1), false);
    }

    public static void pistola(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("pistola_gravedad", "Levantar cosas con la Pistola de gravedad");
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(20);
        Vec3 yo = util.vector().topOf(1, 0, 1), donde = util.vector().topOf(3, 0, 3);
        var quien = astronauta(scene, yo, -45);
        scene.world().modifyEntity(quien, e -> ((ArmorStand) e).setItemSlot(EquipmentSlot.MAINHAND, EspacioItems.PISTOLA_GRAVEDAD.asStack()));
        var vaca = bicho(scene, EntityType.COW, donde, 135);
        scene.idle(10);
        scene.overlay().showControls(donde.add(0, 1.6, 0), Pointing.DOWN, 60).rightClick().withItem(EspacioItems.PISTOLA_GRAVEDAD.asStack());
        textoMoviendo(scene, "Mantén clic derecho para levantar un bicho, un objeto o un bloque, y llévalo por el aire", donde.add(0, 1.4, 0), i -> {
            poner(scene, vaca, donde.add(0, 1.3 * Math.min(1, i / 25.0) + 0.08 * Math.sin(i * 0.15), 0));
            if (i % 4 == 0)
                particulas(scene, yo.lerp(donde, 0.3).add(0, 1.2, 0), ParticleTypes.WITCH, new Vec3(0.12, 0.02, 0.12), 2, 2);
        });
        scene.overlay().showControls(donde.add(0, 2.9, 0), Pointing.DOWN, 40).leftClick().withItem(EspacioItems.PISTOLA_GRAVEDAD.asStack());
        textoMoviendo(scene, "Con clic izquierdo sale disparado. Los bloques también: contra un monstruo hacen mucho daño", donde.add(0, 2, 0), i -> {
            if (i >= 15 && i < 45)
                poner(scene, vaca, donde.add((i - 15) * 0.5, 1.3 + (i - 15) * 0.22, (i - 15) * 0.5));
            if (i == 45)
                scene.world().modifyEntity(vaca, Entity::discard);
        });
        texto(scene, "Gasta energía mientras sujeta algo: cárgala como cualquier objeto eléctrico", yo.add(0, 1.2, 0), false);
    }

    public static void europa(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("europa", "Europa, la luna de hielo");
        mostrar(scene, util);
        BlockPos geiser = util.grid().at(2, 1, 2);
        Vec3 boca = util.vector().topOf(geiser);
        texto(scene, "Europa es una luna de Júpiter hecha de hielo. Se llega con el Cohete marciano: gasta 20.000 mB, así que llévalo lleno para poder volver", util.vector().topOf(3, 0, 1), true);
        texto(scene, "Al lado de las grietas rojizas hay géiseres. Cuando echan humo, están a punto de reventar", boca, true);
        var quien = astronauta(scene, boca.add(0, 0.02, 0), 200);
        scene.world().modifyBlockEntity(geiser, GeiserBlockEntity.class, GeiserBlockEntity::saltar);
        scene.idle(45);
        textoMoviendo(scene, "Ponte encima y saldrás volando. Con tan poca gravedad, no te harás daño al caer", boca.add(0, 1.5, 0), i -> poner(scene, quien, boca.add(0, 4.5 * Math.sin(Math.PI * Math.min(1, i / 78.0)), 0)));
        texto(scene, "El hielo tiene unos 30 bloques, y debajo hay un océano entero. Se entra por las grietas abiertas, fundiéndolo con el batiscafo o picando", util.vector().topOf(1, 0, 3), true);
        texto(scene, "También hay bases abandonadas: una caseta con un pozo que baja hasta el agua. El escáner de exploración las encuentra", util.vector().topOf(4, 1, 4), false);
    }

    public static void batiscafo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("batiscafo", "Bajar al océano en batiscafo");
        scene.scaleSceneView(0.8f);
        mostrar(scene, util);
        Vec3 sitio = util.vector().of(2.5, 2.2, 3.1), delante = util.vector().of(2.5, 2.2, 1.9);
        var b = scene.world().createEntity(w -> {
            BatiscafoEntity e = EspacioRegistro.BATISCAFO.get().create(w);
            e.setPos(sitio);
            e.setOldPosAndRot();
            e.setYRot(180);
            e.yRotO = 180;
            return e;
        });
        scene.idle(15);
        texto(scene, "El Batiscafo lleva a dos personas con aire dentro, y aguanta cualquier presión", sitio.add(0, 1.6, 0), true);
        textoMoviendo(scene, "Se conduce hacia donde miras. La tecla de saltar sube y la de correr baja", sitio.add(0, 1.2, -1), i -> {
            double a = Math.sin(i * Math.PI / 80);
            poner(scene, b, sitio.lerp(delante, a).add(0, 1.1 * Math.sin(i * Math.PI / 40), 0));
        });
        BlockPos hielo = util.grid().at(2, 3, 0);
        scene.world().setBlock(hielo, EspacioBlocks.HIELO_EUROPEO.getDefaultState(), true);
        scene.idle(15);
        particulas(scene, util.vector().centerOf(hielo), ParticleTypes.CLOUD, Vec3.ZERO, 3, 30);
        scene.idle(25);
        scene.world().setBlock(hielo, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), true);
        texto(scene, "Funde el hielo que tenga delante: así se atraviesa la corteza hasta el mar", util.vector().centerOf(hielo), true);
        texto(scene, "Con clic izquierdo dispara un arpón eléctrico, y su sónar enseña lo que nada a 64 bloques", sitio.add(0, 1.4, -1), true);
        BlockPos fumarola = util.grid().at(2, 1, 2);
        particulas(scene, util.vector().topOf(fumarola), ParticleTypes.CAMPFIRE_COSY_SMOKE, new Vec3(0, 0.06, 0), 0.5f, 60);
        texto(scene, "Se carga en un Poste de carga de Voltaje, o encima de una fumarola", util.vector().topOf(fumarola), true);
        clic(scene, sitio.add(0, 2, 0), EspacioItems.LINGOTE_TITANIO.asStack());
        texto(scene, "Si le muerden se le raja el casco: arréglalo con lingotes de titanio. Dale un golpe para guardarlo", sitio.add(0, 1.4, 0), false);
    }

    public static void hidrotermal(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("generador_hidrotermal", "Energía del fondo del mar");
        mostrar(scene, util);
        BlockPos boca = util.grid().at(2, 2, 2), gen = boca.above();
        particulas(scene, util.vector().topOf(boca), ParticleTypes.CAMPFIRE_COSY_SMOKE, new Vec3(0, 0.07, 0), 0.6f, 80);
        texto(scene, "En el fondo de Europa hay fumarolas: chimeneas de agua hirviendo, rodeadas de gusanos de tubo. Queman, y no se pueden llevar", util.vector().topOf(boca), true);
        scene.world().setBlock(gen, EspacioBlocks.GENERADOR_HIDROTERMAL.getDefaultState(), true);
        scene.idle(15);
        marcha(scene, gen, true);
        texto(scene, "Pon encima un Generador hidrotermal: con agua pegada da 800 FE/t para siempre, sin gastar nada. En seco, 200", util.vector().topOf(gen), true);
        texto(scene, "La energía sale por los cables, y guarda un poco por si acaso", util.vector().blockSurface(gen, Direction.WEST), false);
        texto(scene, "En el barro hay nódulos metálicos: al picarlos sueltan hierro, cobre, oro, titanio y hasta wolframio", util.vector().topOf(1, 1, 1), true);
        texto(scene, "Y en la roca, cristales abisales. Se ven de lejos porque brillan", util.vector().topOf(4, 1, 3), false);
    }

    public static void oceano(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("oceano_europa", "Los peligros del océano de Europa");
        scene.scaleSceneView(0.85f);
        mostrar(scene, util);
        Vec3 aqui = util.vector().topOf(1, 0, 1), alli = util.vector().topOf(3, 0, 3);
        var quien = astronauta(scene, aqui, 200);
        scene.idle(10);
        texto(scene, "La presión aplasta. Sin traje aguantas 10 bloques por debajo del hielo, y con el traje espacial, 45", aqui.add(0, 1.6, 0), true);
        clic(scene, aqui.add(0, 2.2, 0), EspacioItems.VISOR.asStack());
        scene.idle(15);
        scene.world().modifyEntity(quien, e -> ((ArmorStand) e).getItemBySlot(EquipmentSlot.HEAD).set(EspacioRegistro.VISOR.get(), true));
        texto(scene, "Con el Visor abisal en el casco bajas hasta el fondo, y además ves a oscuras. El traje blindado también aguanta", aqui.add(0, 1.6, 0), true);
        scene.world().modifyEntity(quien, Entity::discard);
        var medusa = bicho(scene, EspacioRegistro.MEDUSA.get(), aqui.add(0, 1.2, 0), 160);
        var rape = bicho(scene, EspacioRegistro.RAPE.get(), alli.add(0, 0.8, 0), 160);
        scene.idle(10);
        textoMoviendo(scene, "Las medusas sueltan esencia luminosa, pero pican si las tocas sin traje. El rape abisal muerde, y fuerte", aqui.add(0, 2, 0), i -> {
            poner(scene, medusa, aqui.add(0, 1.2 + 0.3 * Math.sin(i * 0.1), 0));
            poner(scene, rape, alli.add(0.2 * Math.sin(i * 0.08), 0.8, 0));
        });
        scene.world().modifyEntity(medusa, Entity::discard);
        scene.world().modifyEntity(rape, Entity::discard);
        BlockPos baliza = util.grid().at(3, 1, 1);
        scene.world().setBlock(baliza, EspacioBlocks.BALIZA_SONAR.getDefaultState(), true);
        scene.idle(10);
        clic(scene, util.vector().topOf(baliza), EspacioItems.CRISTAL_ABISAL.asStack());
        scene.idle(10);
        for (int i = 1; i <= 5; i++) {
            int n = i;
            scene.world().modifyBlock(baliza, st -> st.setValue(BalizaSonarBlock.PITIDOS, n), false);
            particulas(scene, util.vector().topOf(baliza), ParticleTypes.END_ROD, Vec3.ZERO, 5, 3);
            scene.idle(10);
        }
        texto(scene, "En mar abierto, dale un cristal abisal a una Baliza de sónar. Al quinto pitido contesta el dueño del océano", util.vector().topOf(baliza), true);
        scene.world().modifyBlock(baliza, st -> st.setValue(BalizaSonarBlock.PITIDOS, 0), false);
        var l = scene.world().createEntity(w -> {
            LeviatanEntity e = EspacioRegistro.LEVIATAN.get().create(w);
            e.setEscala(0.3f);
            e.setNoAi(true);
            e.setPos(util.vector().of(1, 2.6, 0.4));
            e.setOldPosAndRot();
            e.setYRot(60);
            e.yRotO = e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = 60;
            return e;
        });
        scene.idle(15);
        texto(scene, "¡El leviatán! Embiste, suelta descargas y abre remolinos. Avisa abriendo la boca: ahí es donde más le duele", util.vector().of(1.5, 3, 0.8), true);
        texto(scene, "Suelta su corazón, sus escamas y un tridente que te lanza por el agua", util.vector().of(2.5, 2.6, 2), false);
        scene.world().modifyEntity(l, Entity::discard);
    }

    // ---------------------------------------------------------------- 0.7: el cinturón, el terraformador y el portal

    public static void cinturon(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("cinturon", "El cinturón de asteroides");
        mostrar(scene, util);
        Vec3 sitio = util.vector().topOf(1, 0, 1);
        var quien = astronauta(scene, sitio.add(0, 0.5, 0), 200);
        textoMoviendo(scene, "Más allá de Marte hay miles de rocas flotando. El Cohete marciano te deja en un puesto minero por 12.000 mB. No hay aire ni gravedad", sitio.add(0, 2, 0),
                i -> poner(scene, quien, sitio.add(0.25 * Math.sin(i * 0.06), 0.6 + 0.3 * Math.sin(i * 0.09), 0)));
        scene.overlay().showOutlineWithText(util.select().fromTo(2, 1, 4, 4, 3, 4), 70).colored(PonderPalette.WHITE)
                .text("Los hay de carbono, con diamantes; de metal, con hierro, oro y platino; y de hielo, con agua y helio-3").placeNearTarget().pointAt(util.vector().centerOf(3, 2, 4)).attachKeyFrame();
        scene.idle(80);
        for (BlockPos p : new BlockPos[] { util.grid().at(2, 1, 3), util.grid().at(3, 1, 3), util.grid().at(3, 2, 3) }) {
            scene.world().destroyBlock(p);
            scene.idle(6);
        }
        texto(scene, "En el centro de los más grandes está el iridio, el metal más raro de todos. Pide un pico de diamante", util.vector().centerOf(3, 1, 4), true);
        scene.world().modifyEntity(quien, Entity::discard);
        Vec3 aire = util.vector().of(1.4, 2.2, 1.4);
        var dron = bicho(scene, EspacioRegistro.DRON_MINERO.get(), aire, 200);
        textoMoviendo(scene, "Cuidado con los drones mineros: siguen trabajando y no quieren a nadie en su mina. Cuando su ojo se pone rojo, van a disparar", aire.add(0, 0.8, 0),
                i -> poner(scene, dron, aire.add(0.2 * Math.sin(i * 0.07), 0.15 * Math.sin(i * 0.11), 0)));
        texto(scene, "El escáner de exploración encuentra también un carguero partido, lleno de platino", util.vector().topOf(3, 3, 4), false);
        scene.world().modifyEntity(dron, Entity::discard);
    }

    public static void naveMinera(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("nave_minera", "Picar asteroides con la nave minera");
        scene.scaleSceneView(0.8f);
        mostrar(scene, util);
        Vec3 sitio = util.vector().of(1.1, 1.5, 2.5);
        var nave = scene.world().createEntity(w -> {
            NaveMineraEntity e = EspacioRegistro.NAVE_MINERA.get().create(w);
            e.setPos(sitio);
            e.setOldPosAndRot();
            e.setYRot(-90);
            e.yRotO = -90;
            return e;
        });
        scene.idle(15);
        texto(scene, "La Nave minera vuela hacia donde miras, y lleva su aire dentro. Saltar sube y correr baja", sitio.add(0, 1.6, 0), true);
        scene.overlay().showControls(sitio.add(0, 2.2, 0), Pointing.DOWN, 60).leftClick();
        scene.overlay().showText(70).text("Con clic izquierdo dispara dos láseres que abren un túnel de 3x3. Todo va directo a su bodega de 54 huecos").placeNearTarget()
                .pointAt(util.vector().blockSurface(util.grid().at(3, 2, 2), Direction.WEST)).attachKeyFrame();
        int n = 0;
        for (int x = 3; x <= 4; x++)
            for (int y = 1; y <= 3; y++)
                for (int z = 1; z <= 3; z++) {
                    BlockPos p = util.grid().at(x, y, z);
                    particulas(scene, util.vector().blockSurface(p, Direction.WEST), ParticleTypes.ELECTRIC_SPARK, new Vec3(-0.1, 0.05, 0), 4, 2);
                    scene.world().destroyBlock(p);
                    scene.idle(n++ < 9 ? 5 : 3);
                }
        scene.idle(20);
        texto(scene, "Su escáner marca los minerales que tiene cerca, aunque estén dentro de la roca", util.vector().centerOf(4, 1, 0), true);
        texto(scene, "También funciona en la Tierra, pero lejos del espacio gasta más y sube despacio. Se carga en un Poste de carga", sitio.add(0, 1.2, 0), false);
        clic(scene, sitio.add(0, 2, 0), EspacioItems.LINGOTE_TITANIO.asStack());
        texto(scene, "Se arregla con lingotes de titanio, y con un golpe se guarda con todo lo que lleve", sitio.add(0, 1.4, 0), false);
        scene.world().modifyEntity(nave, Entity::discard);
    }

    public static void venus(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("venus", "Venus, el horno");
        scene.scaleSceneView(0.85f);
        mostrar(scene, util);
        Vec3 aqui = util.vector().topOf(1, 0, 1);
        texto(scene, "A Venus se llega con el Cohete marciano: gasta 18.000 mB y te deja en una ciudad que flota por encima de las nubes. Allí se respira", util.vector().topOf(2, 0, 2), true);
        var quien = astronauta(scene, aqui, 200);
        particulas(scene, aqui.add(0, 0.2, 0), ParticleTypes.SMOKE, new Vec3(0, 0.05, 0), 2, 150);
        texto(scene, "Abajo hay 465 grados. Con el traje espacial aguantas medio minuto, y encima de la roca cuarteada, bastante menos", aqui.add(0, 1.6, 0), true);
        BlockPos mesa = util.grid().at(3, 1, 1);
        clic(scene, util.vector().topOf(mesa), EspacioItems.PLACA_TERMICA.asStack());
        scene.idle(15);
        scene.world().modifyEntity(quien, e -> {
            for (EquipmentSlot h : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET })
                ((ArmorStand) e).getItemBySlot(h).set(EspacioRegistro.TERMICO.get(), true);
        });
        texto(scene, "En una mesa de herrería ponle a cada pieza una Placa térmica, con un cristal de bismuto. Con las cuatro aguantas diez minutos", util.vector().topOf(mesa), true);
        texto(scene, "Los cristales salen de las drusas y de la mena de bismuto. En las ciudades se paga con ellos", util.vector().topOf(3, 1, 3), true);
        scene.world().modifyEntity(quien, Entity::discard);
        var cangrejo = bicho(scene, EspacioRegistro.CANGREJO.get(), aqui, 160);
        scene.world().modifyEntity(cangrejo, e -> ((com.voltaje.espacio.venus.CangrejoEntity) e).hacerse(true));
        texto(scene, "Algunas piedras tienen patas: los cangrejos de escoria se abren cuando te acercas", aqui.add(0, 0.8, 0), true);
        scene.world().modifyEntity(cangrejo, e -> ((com.voltaje.espacio.venus.CangrejoEntity) e).hacerse(false));
        clic(scene, aqui.add(0, 1.6, 0), EspacioItems.CAPSULA_FRIO.asStack());
        particulas(scene, aqui.add(0, 0.6, 0), ParticleTypes.SNOWFLAKE, new Vec3(0, 0.03, 0), 6, 30);
        texto(scene, "Una Cápsula de frío les hace mucho daño, enfría tu traje y apaga la lava de alrededor", aqui.add(0, 0.8, 0), false);
    }

    public static void cabrestante(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("cabrestante", "Bajar en góndola");
        scene.scaleSceneView(0.6f);
        mostrar(scene, util);
        BlockPos grua = util.grid().at(2, 7, 3);
        Vec3 arriba = util.vector().of(2.5, 7, 0.5), abajo = util.vector().of(2.5, 1, 0.5);
        texto(scene, "El Cabrestante se pone en un borde, con al menos 4 bloques de caída delante", util.vector().topOf(grua), true);
        var g = scene.world().createEntity(w -> {
            com.voltaje.espacio.venus.GondolaEntity e = EspacioRegistro.GONDOLA.get().create(w);
            e.preparar(new BlockPos(2, 7, 3), 7 + com.voltaje.espacio.venus.CabrestanteBlockEntity.POLEA);
            e.fondo(1);
            e.setPos(arriba);
            e.setOldPosAndRot();
            e.setYRot(180);
            e.yRotO = 180;
            return e;
        });
        scene.idle(10);
        texto(scene, "Él solo cuelga su góndola. Dentro caben cuatro, y es un sitio cerrado: ni ácido ni calor", arriba.add(0, 1.5, -0.8), true);
        marcha(scene, grua, true);
        textoMoviendo(scene, "La tecla de saltar la pone en marcha, y otra vez la para. También se maneja desde la pantalla del cabrestante", arriba.add(0, 1.5, -0.8), i -> {
            double a = Math.min(1, i / 76.0);
            poner(scene, g, arriba.lerp(abajo, a * a * (3 - 2 * a)));
        });
        marcha(scene, grua, false);
        texto(scene, "El cable llega hasta el suelo, aunque esté a 200 bloques. Moviéndose gasta 120 FE/t", abajo.add(0, 2, -0.8), true);
        texto(scene, "Funciona en cualquier mundo: sirve de ascensor para un barranco o una mina", util.vector().blockSurface(util.grid().at(1, 4, 3), Direction.NORTH), false);
        scene.world().modifyEntity(g, Entity::discard);
    }

    public static void corazonCiudad(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("corazon_ciudad", "Una ciudad en las nubes");
        mostrar(scene, util);
        BlockPos corazon = util.grid().at(1, 1, 2), nubes = util.grid().at(3, 2, 2);
        marcha(scene, corazon, true);
        texto(scene, "El Corazón de ciudad da aire y buena temperatura a su alrededor, sin paredes y en cualquier planeta", util.vector().topOf(corazon), true);
        texto(scene, "En su pantalla eliges hasta dónde llega: 64 bloques como mucho. Cuanto más lejos, más energía", util.vector().blockSurface(corazon, Direction.WEST), true);
        marcha(scene, nubes, true);
        particulas(scene, util.vector().topOf(nubes).add(0, 0.6, 0), ParticleTypes.CLOUD, new Vec3(0, -0.05, 0), 1, 160);
        texto(scene, "El Condensador de nubes, al aire libre en lo alto de Venus, saca agua, azufre y a veces plancton", util.vector().topOf(nubes), true);
        texto(scene, "El agua baja sola al depósito que tenga debajo, o sale por las tuberías. El azufre, por tolvas o tubos", util.vector().blockSurface(nubes.below(), Direction.NORTH), true);
        texto(scene, "En la Tierra también saca agua, entre las alturas 180 y 210", util.vector().blockSurface(nubes, Direction.NORTH), false);
    }

    public static void globo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("globo_venusiano", "Pasear por las nubes");
        scene.scaleSceneView(0.5f);
        mostrar(scene, util);
        Vec3 suelo = util.vector().topOf(2, 0, 2);
        var g = scene.world().createEntity(w -> {
            com.voltaje.espacio.venus.GloboEntity e = EspacioRegistro.GLOBO.get().create(w);
            e.setPos(suelo);
            e.setEnergia(400_000);
            e.setOldPosAndRot();
            e.setYRot(200);
            e.yRotO = 200;
            return e;
        });
        scene.idle(15);
        texto(scene, "En el Globo caben dos. Se carga en un Poste de carga, y con un golpe se guarda", suelo.add(0, 1, -1), true);
        textoMoviendo(scene, "Saltar enciende el quemador y sube; la tecla de correr lo baja. Las teclas de andar lo llevan hacia donde miras", suelo.add(0, 2, -1), i -> poner(scene, g, suelo.add(0, 2.4 * Math.sin(Math.min(1, i / 70.0) * Math.PI / 2), 0)));
        texto(scene, "El aire de Venus es tan espeso que flota solo, aunque se quede sin energía. En la Tierra, no", suelo.add(0, 4, -1), true);
        scene.world().modifyEntity(g, Entity::discard);
        Vec3 cielo = suelo.add(0, 3, 0);
        var manta = bicho(scene, EspacioRegistro.MANTA.get(), cielo, 200);
        scene.idle(10);
        clic(scene, cielo.add(0, 1.4, 0), EspacioItems.PLANCTON.asStack());
        textoMoviendo(scene, "Por encima de las nubes planean las mantas. Dales plancton hasta que se fíen de ti", cielo.add(0, 0.6, 0), i -> poner(scene, manta, cielo.add(0, 0.4 * Math.sin(i * Math.PI / 40), 0)));
        clic(scene, cielo.add(0, 1.4, 0), new ItemStack(Items.SADDLE));
        scene.idle(10);
        scene.world().modifyEntity(manta, e -> ((com.voltaje.espacio.venus.MantaEntity) e).silla(true));
        texto(scene, "Y con una silla las montas: vuelan hacia donde miras y no gastan nada", cielo.add(0, 0.6, 0), true);
    }

    public static void terraformador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 9);
        scene.title("terraformador", "Volver verde Marte");
        scene.scaleSceneView(0.62f);
        scene.setSceneOffsetY(-2);
        mostrar(scene, util);
        BlockPos torre = util.grid().at(4, 1, 4);
        Vec3 medio = util.vector().of(4.5, 4, 4.5);
        texto(scene, "El Terraformador ocupa 3x3 y 7 de alto, y solo funciona en Marte. Se pone de una vez", medio, true);
        clic(scene, util.vector().topOf(4, 3, 3), new ItemStack(Items.WATER_BUCKET));
        texto(scene, "Pide energía, agua (o hielo) y plantas: hojas, semillas, comida o harina de hueso. Los cables, tuberías y tolvas valen por cualquier lado", medio.add(0, -1, -1.5), true);
        marcha(scene, torre, true);
        List<BlockPos> suelo = new ArrayList<>();
        for (int x = 0; x < 9; x++)
            for (int z = 0; z < 9; z++)
                suelo.add(new BlockPos(x, 0, z));
        suelo.sort(Comparator.comparingDouble(p -> p.distSqr(torre)));
        scene.overlay().showText(90).text("Va cambiando el suelo de dentro afuera: sale hierba, flores, árboles y lagos, y llegan animales. Llega hasta 48 bloques a la redonda").placeNearTarget()
                .pointAt(util.vector().topOf(1, 0, 2)).attachKeyFrame();
        for (int i = 0; i < suelo.size(); i++) {
            BlockPos p = suelo.get(i);
            int n = i;
            boolean agua = p.getX() >= 6 && p.getZ() <= 2;
            scene.world().setBlock(p, (agua ? Blocks.WATER : Blocks.GRASS_BLOCK).defaultBlockState(), false);
            if (!agua && i > 9 && (i * 7) % 5 == 0)
                scene.world().setBlock(p.above(), (i % 4 == 0 ? Blocks.POPPY : i % 4 == 1 ? Blocks.CORNFLOWER : Blocks.SHORT_GRASS).defaultBlockState(), false);
            if (i % 9 == 0)
                scene.world().modifyBlockEntity(torre, TerraformadorBlockEntity.class, be -> be.demoAvance(n * 80));
            scene.idle(1);
        }
        var vaca = bicho(scene, EntityType.SHEEP, util.vector().topOf(1, 0, 2), 200);
        scene.idle(20);
        texto(scene, "En la zona verde se respira sin traje mientras tenga energía: 500 FE/t. Si se para, lo verde se queda, pero el aire no", util.vector().topOf(1, 0, 2).add(0, 1.2, 0), true);
        texto(scene, "En su pantalla eliges hasta dónde llega, y si quieres lagos y árboles. Tus casas ni las toca", medio, false);
        scene.world().modifyEntity(vaca, Entity::discard);
    }

    public static void portal(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 9);
        scene.title("portal_estelar", "De un mundo a otro andando");
        scene.scaleSceneView(0.62f);
        scene.setSceneOffsetY(-2);
        mostrar(scene, util);
        BlockPos p = util.grid().at(4, 1, 4);
        Vec3 centro = util.vector().of(4.5, 4.5, 4.3), delante = util.vector().of(4.5, 1, 0.8);
        texto(scene, "El Portal estelar une dos sitios, estén en el mundo que estén. Pon uno en cada lado: la receta da dos", centro, true);
        texto(scene, "Ábrelo desde su pantalla: ponle nombre, elige el destino y dale a Abrir. También se abre y se cierra con redstone", util.vector().topOf(4, 1, 3), true);
        String marte = "voltaje_espacio:marte";
        scene.world().modifyBlock(p, st -> st.setValue(BloqueConBE.ACTIVA, true), false);
        scene.world().modifyBlockEntity(p, PortalEstelarBlockEntity.class, be -> be.demo(Fase.MARCANDO, marte));
        scene.overlay().showText(110).text("Abrirlo cuesta 5 millones de FE, y luego 5.000 FE/t. Lo paga todo el que llama: al otro no le hace falta energía").placeNearTarget().pointAt(centro.add(0, 3, 0)).attachKeyFrame();
        scene.idle(PortalEstelarBlockEntity.MARCAR);
        scene.world().modifyBlockEntity(p, PortalEstelarBlockEntity.class, be -> be.demo(Fase.OLA, marte));
        scene.idle(PortalEstelarBlockEntity.OLA);
        scene.world().modifyBlockEntity(p, PortalEstelarBlockEntity.class, be -> be.demo(Fase.ABIERTO, marte));
        texto(scene, "Al abrirse sale una ola que hace mucho daño: no te pongas delante", centro.add(0, 0, -1.5), true);
        var quien = astronauta(scene, delante, 0);
        scene.idle(10);
        textoMoviendo(scene, "Crúzalo andando, montado en algo o lanzando objetos: todo sale por delante del otro. El agua es del color del mundo que hay detrás", centro, i -> {
            double z = Math.min(1, i / 45.0);
            poner(scene, quien, delante.add(0, z < 0.45 ? 0 : z < 0.7 ? 0.5 : 1, 3.4 * z));
            if (i == 46)
                scene.world().modifyEntity(quien, Entity::discard);
        });
        scene.world().modifyBlockEntity(p, PortalEstelarBlockEntity.class, be -> be.demo(Fase.CERRANDO, marte));
        scene.idle(PortalEstelarBlockEntity.CERRAR);
        scene.world().modifyBlockEntity(p, PortalEstelarBlockEntity.class, be -> be.demo(Fase.CERRADO, ""));
        scene.world().modifyBlock(p, st -> st.setValue(BloqueConBE.ACTIVA, false), false);
        texto(scene, "Se cierra solo a los 45 segundos, o cuando tú quieras. Si llevas a alguien a un mundo sin aire, que se ponga el traje", centro, false);
    }
}
