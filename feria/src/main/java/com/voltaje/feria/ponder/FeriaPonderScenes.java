package com.voltaje.feria.ponder;

import java.util.List;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.carrera.BolidoEntity;
import com.voltaje.feria.carrera.MetaBlockEntity;
import com.voltaje.feria.carrera.MetaBlockEntity.Estado;
import com.voltaje.feria.carrera.TallerBlockEntity;
import com.voltaje.feria.choque.AutoChoqueEntity;
import com.voltaje.feria.choque.ChoqueBlockEntity;
import com.voltaje.feria.gente.TaquillaBlockEntity;
import com.voltaje.feria.gente.VisitanteEntity;
import com.voltaje.feria.montana.EstacionBlockEntity;
import com.voltaje.feria.montana.Modelo;
import com.voltaje.feria.montana.Tramo;
import com.voltaje.feria.noria.NoriaBlockEntity;
import com.voltaje.feria.puesto.AlgodonBlockEntity;
import com.voltaje.feria.puesto.MartilloBlockEntity;
import com.voltaje.generador.BloqueConBE;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Feria. Cada texto tiene su traducción en assets/voltaje_feria/lang/*.json, con la clave
 * voltaje_feria.ponder.escena.text_N (las escribe herramientas/datos_feria.py leyendo este archivo).
 */
public class FeriaPonderScenes {

    /** Una montaña pequeña, con looping y sacacorchos, que cabe en la escena. */
    private static final List<Tramo> PEQUENA = Modelo.leer("!RR.LDDRRCD_DX");

    private static void texto(CreateSceneBuilder scene, String text, Vec3 donde, boolean clave) {
        var t = scene.overlay().showText(90).text(text).placeNearTarget().pointAt(donde);
        if (clave)
            t.attachKeyFrame();
        scene.idle(100);
    }

    private static void clic(CreateSceneBuilder scene, Vec3 donde, ItemStack con) {
        var c = scene.overlay().showControls(donde, Pointing.DOWN, 50).rightClick();
        if (!con.isEmpty())
            c.withItem(con);
        scene.idle(12);
    }

    private static void encender(CreateSceneBuilder scene, BlockPos p) {
        scene.world().modifyBlock(p, st -> st.setValue(BloqueConBE.ACTIVA, true), false);
    }

    /** La montaña rusa, pieza a pieza. */
    public static void montana(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("montana", "Tu propia montaña rusa");
        scene.configureBasePlate(16, 0, 25);
        scene.scaleSceneView(0.26f);
        scene.setSceneOffsetY(-1);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos es = util.grid().at(24, 1, 2);
        scene.world().modifyBlockEntity(es, EstacionBlockEntity.class, be -> be.demo(List.of()));
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        texto(scene, "La estación sale detrás del cuadro de mandos: 14 bloques de andén. Déjale sitio libre alrededor", util.vector().topOf(es), true);
        clic(scene, util.vector().topOf(es), FeriaItems.TRAMO.asStack());
        for (int i = 1; i <= PEQUENA.size() - 1; i++) {
            List<Tramo> l = PEQUENA.subList(0, i);
            scene.world().modifyBlockEntity(es, EstacionBlockEntity.class, be -> be.demo(l));
            scene.idle(i < 5 ? 14 : 7);
        }
        texto(scene, "Con clic se abre el constructor. Vas poniendo piezas una detrás de otra: rectas, curvas, subidas, loopings y sacacorchos. Cada una gasta Tramos de vía", util.vector().of(34, 3, 6), true);
        texto(scene, "Las piezas pueden llevar motor: la cadena sube el tren despacio, el impulso lo dispara y el freno lo para", util.vector().of(33, 2, 5.5), true);
        scene.world().modifyBlockEntity(es, EstacionBlockEntity.class, be -> be.demo(PEQUENA));
        scene.idle(10);
        texto(scene, "Con Cerrar circuito, la vía vuelve sola a la estación. También puedes montar de golpe una de las tres montañas ya hechas", util.vector().of(12, 2, 14), true);
        encender(scene, es);
        scene.world().modifyBlockEntity(es, EstacionBlockEntity.class, be -> be.demo(true));
        texto(scene, "Dale energía, súbete a un vagón y a los ocho segundos sale. Verás la velocidad, la altura y la fuerza que te aprieta", util.vector().of(27, 2, 5), true);
        scene.idle(60);
        texto(scene, "Cuanta más emoción tenga la montaña, más visitantes vienen al parque. Pero si aprieta demasiado, se marean", util.vector().of(40, 8, 7), true);
        scene.idle(60);
        scene.markAsFinished();
    }

    /** La noria y sus ajustes. */
    public static void noria(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("noria", "La noria");
        scene.configureBasePlate(0, 0, 21);
        scene.scaleSceneView(0.42f);
        scene.setSceneOffsetY(-6);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos n = util.grid().at(10, 1, 7);
        scene.world().modifyBlockEntity(n, NoriaBlockEntity.class, be -> be.talla = 0);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        texto(scene, "La noria se monta sola detrás del cuadro de mandos. Necesita el hueco libre de bloques", util.vector().topOf(n), true);
        encender(scene, n);
        scene.world().modifyBlockEntity(n, NoriaBlockEntity.class, be -> be.demo(true));
        scene.idle(40);
        texto(scene, "Con energía da vueltas. Clic en una cabina cuando pase por abajo para subir, y agáchate abajo para bajarte", util.vector().of(10.5, 3, 10.5), true);
        clic(scene, util.vector().topOf(n), ItemStack.EMPTY);
        scene.world().modifyBlockEntity(n, NoriaBlockEntity.class, be -> {
            be.luces = 1;
            be.color = 10;
        });
        texto(scene, "En su pantalla eliges el tamaño, la velocidad, el color y el dibujo que hacen las luces", util.vector().of(10.5, 10, 10.5), true);
        scene.world().modifyBlockEntity(n, NoriaBlockEntity.class, be -> be.luces = 2);
        scene.idle(80);
        scene.markAsFinished();
    }

    /** Los coches de choque. */
    public static void choque(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("choque", "Los coches de choque");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.72f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layer(1), Direction.DOWN);
        scene.idle(10);
        texto(scene, "Pon Pista de choque en el suelo, 25 bloques como poco, y un borde para que no se salgan", util.vector().topOf(5, 1, 6), true);
        BlockPos c = util.grid().at(1, 2, 1);
        scene.world().showSection(util.select().fromTo(0, 2, 0, 10, 3, 10), Direction.DOWN);
        scene.idle(15);
        texto(scene, "La cabina va al lado de la pista y necesita energía", util.vector().topOf(c), true);
        clic(scene, util.vector().topOf(4, 1, 5), FeriaItems.AUTO.asStack());
        ElementLink<EntityElement> a = coche(scene, util.vector().topOf(4, 1, 5), 14), b = coche(scene, util.vector().topOf(7, 1, 7), 11);
        texto(scene, "Coloca los coches encima. Con un tinte cambian de color, y con un golpe de la mano se recogen", util.vector().topOf(4, 2, 5), true);
        encender(scene, c);
        scene.world().modifyBlockEntity(c, ChoqueBlockEntity.class, be -> be.demo(true));
        scene.addKeyframe();
        scene.overlay().showText(90).text("Dale a Empezar la ronda y conduce con W, A, S y D. Embestir de frente a otro da puntos").placeNearTarget().pointAt(util.vector().topOf(6, 2, 6));
        Vec3 ca = util.vector().topOf(4, 1, 5), cb = util.vector().topOf(7, 1, 7);
        for (int i = 0; i < 100; i++) {
            float t = i / 50f, k = Mth.abs(Mth.sin(t * Mth.PI));
            boolean golpe = i % 50 == 25;
            mueve(scene, a, ca.add(0.75 * k, 0, 0.45 * k), -58, golpe);
            mueve(scene, b, cb.add(-0.75 * k, 0, -0.45 * k), 122, golpe);
            scene.idle(1);
        }
        texto(scene, "Con Pilotos puesto, los coches vacíos los llevan pilotos de la feria. Así siempre hay a quien embestir", util.vector().topOf(7, 2, 7), true);
        scene.markAsFinished();
    }

    private static ElementLink<EntityElement> coche(CreateSceneBuilder scene, Vec3 donde, int color) {
        return scene.world().createEntity(w -> {
            AutoChoqueEntity e = FeriaRegistro.AUTO.get().create(w);
            e.setPos(donde);
            e.pintar(color);
            e.setYRot(color == 14 ? -58 : 122);
            e.setOldPosAndRot();
            return e;
        });
    }

    private static void mueve(CreateSceneBuilder scene, ElementLink<EntityElement> cual, Vec3 a, float mira, boolean golpe) {
        scene.world().modifyEntity(cual, e -> {
            e.setPos(a);
            e.setYRot(mira);
            ((AutoChoqueEntity) e).demo(golpe);
        });
    }

    /** La taquilla, los puestos y las luces: el parque entero. */
    public static void parque(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("parque", "Un parque con visitantes");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(0.66f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos taq = util.grid().at(6, 1, 3), alg = util.grid().at(3, 1, 7), mar = util.grid().at(9, 1, 7);
        scene.world().showSection(util.select().position(taq), Direction.DOWN);
        scene.idle(10);
        encender(scene, taq);
        scene.world().modifyBlockEntity(taq, TaquillaBlockEntity.class, be -> be.demo(3.4f));
        texto(scene, "Con la Taquilla abierta empieza a venir gente. Cada uno paga su entrada en esmeraldas, y tú las recoges", util.vector().topOf(taq.above()), true);
        gente(scene, util.vector().topOf(5, 0, 1), -20);
        gente(scene, util.vector().topOf(7, 0, 1), 15);
        scene.idle(10);
        texto(scene, "Las estrellas suben con atracciones distintas, emocionantes y con lo que opina la gente. Con más estrellas vienen más, y pagan más", util.vector().topOf(taq.above()), true);
        scene.world().showSection(util.select().position(alg), Direction.DOWN);
        scene.idle(8);
        encender(scene, alg);
        scene.world().modifyBlockEntity(alg, AlgodonBlockEntity.class, be -> {
            be.demo(true);
            be.azucar = 20;
            be.hechos = 4;
        });
        texto(scene, "El Puesto de algodón hace nubes con azúcar. Los visitantes las compran, y a ti te dan velocidad", util.vector().topOf(alg), true);
        scene.world().showSection(util.select().fromTo(mar, mar.above()), Direction.DOWN);
        scene.idle(8);
        encender(scene, mar);
        scene.world().modifyBlockEntity(mar, MartilloBlockEntity.class, be -> be.demo(MartilloBlockEntity.LUZ, 0));
        texto(scene, "En el Martillo de fuerza hay que pegar cuando la luz está arriba del todo. Si suena la campana, te llevas un peluche", util.vector().topOf(mar.above(3)), true);
        scene.world().modifyBlockEntity(mar, MartilloBlockEntity.class, be -> be.demo(MartilloBlockEntity.SUBE, 100));
        scene.idle(13);
        scene.effects().emitParticles(util.vector().topOf(mar.above(3)), scene.effects().simpleParticleEmitter(ParticleTypes.FIREWORK, new Vec3(0, 0.05, 0)), 10, 6);
        scene.idle(30);
        scene.world().showSection(util.select().fromTo(1, 1, 1, 1, 4, 11).add(util.select().fromTo(11, 1, 1, 11, 4, 11)), Direction.DOWN);
        scene.idle(30);
        texto(scene, "Los Postes de luces se unen solos con guirnaldas a los que tengan cerca. Cuentan para lo bonito que está el parque", util.vector().topOf(1, 3, 1), true);
        scene.markAsFinished();
    }

    // ------------------------------------------------------------------ las carreras

    /** El anillo de las escenas: un punto de la pista, con el ángulo contado desde la meta. */
    private static Vec3 anillo(double a, double r) {
        return new Vec3(12.5 + r * Math.sin(a), 1, 12.5 - r * Math.cos(a));
    }

    private static ElementLink<EntityElement> bolido(CreateSceneBuilder scene, Vec3 donde, float mira, int color, int dorsal, boolean piloto) {
        return scene.world().createEntity(w -> {
            BolidoEntity e = FeriaRegistro.BOLIDO.get().create(w);
            e.rival(piloto);
            e.pintar(color);
            e.dorsal(dorsal);
            e.setPos(donde);
            e.setYRot(mira);
            e.setOldPosAndRot();
            if (piloto) {
                VisitanteEntity v = FeriaRegistro.VISITANTE.get().create(w);
                v.piloto();
                v.setPos(donde);
                w.addFreshEntity(v);
                v.startRiding(e, true);
                e.positionRider(v);
                v.setOldPosAndRot();
            }
            return e;
        });
    }

    private static void corre(CreateSceneBuilder scene, ElementLink<EntityElement> cual, double a, double r) {
        Vec3 p = anillo(a, r);
        scene.world().modifyEntity(cual, e -> {
            e.setPos(p);
            e.setYRot((float) Math.toDegrees(Math.atan2(-Math.cos(a), Math.sin(a))));
            e.getPassengers().forEach(e::positionRider);
        });
    }

    /** Grabar un circuito y que la torre lo asfalte. */
    public static void circuito(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("circuito", "Tu propio circuito");
        scene.configureBasePlate(0, 0, 25);
        scene.scaleSceneView(0.36f);
        scene.setSceneOffsetY(-2);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos m = util.grid().at(12, 1, 1);
        scene.world().modifyBlockEntity(m, MetaBlockEntity.class, be -> be.ancho = 5);
        scene.world().showSection(util.select().fromTo(12, 1, 1, 12, 8, 1), Direction.DOWN);
        scene.idle(20);
        texto(scene, "La Torre de meta levanta un arco por encima de la pista. En su pantalla eliges lo ancha que es", util.vector().topOf(m), true);
        encender(scene, m);
        scene.world().modifyBlockEntity(m, MetaBlockEntity.class, be -> be.demo(Estado.ESPERA, 0, false));
        ElementLink<EntityElement> b = bolido(scene, anillo(-0.5, 8), -61, 14, 7, true);
        scene.addKeyframe();
        scene.overlay().showText(110).text("Dale a Grabar circuito, súbete a un vehículo y da una vuelta entera. Por donde pases, esa será la pista").placeNearTarget().pointAt(util.vector().of(12.5, 6, 4.5));
        scene.idle(30);
        for (int i = 0; i <= 120; i++) {
            if (i == 10)
                scene.world().modifyBlockEntity(m, MetaBlockEntity.class, be -> be.demo(Estado.GRABANDO, 0, false));
            corre(scene, b, -0.5 + i * (2 * Math.PI + 1) / 120, 8);
            scene.idle(1);
        }
        scene.world().modifyBlockEntity(m, MetaBlockEntity.class, be -> be.demo(Estado.LIBRE, 0, true));
        scene.idle(10);
        scene.world().showSection(util.select().position(11, 1, 1), Direction.DOWN);
        scene.idle(10);
        scene.addKeyframe();
        scene.overlay().showText(110).text("Con Asfaltar, la torre cambia sola la hierba por Asfalto, con Pianos en los bordes de las curvas. Coge los bloques de los cofres que la toquen").placeNearTarget().pointAt(util.vector().topOf(11, 1, 1));
        scene.idle(20);
        for (int k = 0; k < 30; k++) {
            for (int x = 1; x < 24; x++)
                for (int z = 1; z < 24; z++) {
                    double dx = x + 0.5 - 12.5, dz = z + 0.5 - 12.5, r = Math.hypot(dx, dz), a = Math.atan2(dx, -dz);
                    if (r < 5.5 || r > 10.6 || Mth.floor((a < 0 ? a + 2 * Math.PI : a) / (2 * Math.PI) * 30) != k)
                        continue;
                    scene.world().setBlock(util.grid().at(x, 0, z), (x == 12 && z < 12 ? FeriaBlocks.LINEA_META : r < 6.3 || r > 9.8 ? FeriaBlocks.PIANO : FeriaBlocks.ASFALTO).get().defaultBlockState(), false);
                }
            scene.idle(3);
        }
        scene.idle(20);
        scene.addKeyframe();
        scene.overlay().showText(120).text("Desde entonces cronometra a todo el que cruza la meta. El coche transparente que verás correr contigo es el de la mejor vuelta").placeNearTarget().pointAt(util.vector().of(12.5, 6, 4.5));
        for (int i = 0; i <= 130; i++) {
            corre(scene, b, 0.5 + i * (2 * Math.PI) * 1.3 / 130, 8);
            scene.idle(1);
        }
        scene.markAsFinished();
    }

    /** La carrera: la parrilla, el semáforo y los premios. */
    public static void carrera(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("carrera", "A correr");
        scene.configureBasePlate(0, 0, 25);
        scene.scaleSceneView(0.36f);
        scene.setSceneOffsetY(-2);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos m = util.grid().at(12, 1, 1);
        encender(scene, m);
        scene.world().modifyBlockEntity(m, MetaBlockEntity.class, be -> {
            be.ancho = 5;
            be.demo(Estado.LIBRE, 0, true);
        });
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        List<ElementLink<EntityElement>> l = new java.util.ArrayList<>();
        int[] color = { 14, 11, 4, 5 };
        for (int i = 0; i < 4; i++) {
            double a = -0.3 - i * 0.42;
            l.add(bolido(scene, anillo(a, i % 2 == 0 ? 9 : 7), (float) Math.toDegrees(Math.atan2(-Math.cos(a), Math.sin(a))), color[i], 7 + i * 13, true));
            scene.idle(4);
        }
        scene.world().modifyBlockEntity(m, MetaBlockEntity.class, be -> be.demo(Estado.PARRILLA, 0, true));
        texto(scene, "Con Empezar la carrera salen los rivales, y tienes diez segundos para colocarte detrás de la línea. Vale cualquier vehículo", anillo(-0.3, 8), true);
        scene.addKeyframe();
        scene.overlay().showText(110).text("Se encienden las cinco luces y, cuando se apagan, a correr. Si te adelantas, cinco segundos de castigo").placeNearTarget().pointAt(util.vector().of(12.5, 6, 4.5));
        for (int i = 1; i <= 5; i++) {
            int n = i;
            scene.idle(16);
            scene.world().modifyBlockEntity(m, MetaBlockEntity.class, be -> be.demo(Estado.PARRILLA, n, true));
        }
        scene.idle(20);
        scene.world().modifyBlockEntity(m, MetaBlockEntity.class, be -> be.demo(Estado.CARRERA, 0, true));
        for (int i = 0; i <= 260; i++) {
            if (i == 20) {
                scene.addKeyframe();
                scene.overlay().showText(100).text("Pegado detrás de otro coges su rebufo y corres más. Con un turbo del Taller, la tecla de correr te da el empujón").placeNearTarget().pointAt(anillo(Math.PI, 8));
            }
            if (i == 140) {
                scene.addKeyframe();
                scene.overlay().showText(110).text("Los tres primeros se llevan copa y esmeraldas. Cuanto más difícil, más larga y con más rivales, más premio").placeNearTarget().pointAt(util.vector().of(12.5, 6, 4.5));
            }
            double t = i < 25 ? i * i / 50.0 : i - 12.5;
            for (int k = 0; k < 4; k++)
                corre(scene, l.get(k), -0.3 - k * 0.42 + t * (0.062 + (k == 2 ? 0.0022 : k == 0 ? 0.0006 : 0)), (k % 2 == 0 ? 9 : 7));
            scene.idle(1);
        }
        scene.markAsFinished();
    }

    /** El taller y sus brazos. */
    public static void taller(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("taller", "El Taller de carreras");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos t = util.grid().at(4, 1, 6);
        scene.world().showSection(util.select().fromTo(4, 1, 6, 4, 3, 6), Direction.DOWN);
        scene.idle(15);
        ElementLink<EntityElement> b = bolido(scene, new Vec3(4.5, 1, 3.3), 90, 11, 7, false);
        scene.idle(10);
        texto(scene, "Aparca delante del Taller el coche, la moto, el rover o el bólido, y dale energía", util.vector().topOf(t), true);
        encender(scene, t);
        scene.world().modifyBlockEntity(t, TallerBlockEntity.class, be -> be.demo(0, 0));
        texto(scene, "Motor, turbo, ruedas y batería, con tres niveles cada una. Las piezas salen de tu inventario y los brazos las montan", new Vec3(4.5, 1.8, 3.3), true);
        scene.world().modifyBlockEntity(t, TallerBlockEntity.class, be -> be.demo(-1, 0));
        scene.effects().emitParticles(new Vec3(4.5, 1.8, 3.3), scene.effects().simpleParticleEmitter(ParticleTypes.HAPPY_VILLAGER, new Vec3(0, 0.05, 0)), 8, 5);
        scene.world().modifyEntity(b, e -> {
            ((BolidoEntity) e).pintar(4);
            ((BolidoEntity) e).dorsal(24);
        });
        texto(scene, "Al bólido le cambia también el color y el número. Y las mejoras se quedan puestas aunque lo recojas", new Vec3(4.5, 1.8, 3.3), true);
        scene.markAsFinished();
    }

    private static void gente(CreateSceneBuilder scene, Vec3 donde, float mira) {
        scene.world().createEntity(w -> {
            LivingEntity e = FeriaRegistro.VISITANTE.get().create(w);
            e.setPos(donde);
            e.setYRot(mira);
            e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = e.yRotO = mira;
            e.setOldPosAndRot();
            return e;
        });
    }
}
