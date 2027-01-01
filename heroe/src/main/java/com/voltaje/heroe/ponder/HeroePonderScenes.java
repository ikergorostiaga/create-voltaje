package com.voltaje.heroe.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.VoltajeItems;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.heroe.HeroeItems;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.base.PlataformaBlockEntity;
import com.voltaje.heroe.traje.CentinelaEntity;
import com.voltaje.heroe.traje.EnTrajeEntity;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Modulo;
import com.voltaje.heroe.villano.CentralBlockEntity;
import com.voltaje.heroe.villano.Emergencia;
import com.voltaje.heroe.villano.VillanoEntity;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Héroe. Cada texto tiene su traducción en assets/voltaje_heroe/lang/*.json, con la clave
 * voltaje_heroe.ponder.escena.text_N (las escribe herramientas/datos_heroe.py leyendo este archivo).
 */
public class HeroePonderScenes {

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

    private static ElementLink<EntityElement> traje(CreateSceneBuilder scene, Modelo m, Vec3 donde, float giro) {
        return scene.world().createEntity(l -> {
            CentinelaEntity c = new CentinelaEntity(HeroeRegistro.CENTINELA.get(), l);
            c.traje(HeroeItems.TRAJES.get(m).get().lleno());
            c.setNoGravity(true);
            c.setPos(donde);
            c.setOldPosAndRot();
            girar(c, giro);
            return c;
        });
    }

    private static void girar(LivingEntity c, float g) {
        c.setYRot(g);
        c.yRotO = c.yBodyRot = c.yBodyRotO = c.yHeadRot = c.yHeadRotO = g;
    }

    private static void mover(CreateSceneBuilder scene, ElementLink<EntityElement> q, Vec3 cuanto, int ticks) {
        Vec3 paso = cuanto.scale(1.0 / ticks);
        for (int i = 0; i < ticks; i++) {
            scene.world().modifyEntity(q, e -> {
                e.xo = e.xOld = e.getX();
                e.yo = e.yOld = e.getY();
                e.zo = e.zOld = e.getZ();
                e.setPos(e.position().add(paso));
            });
            scene.idle(1);
        }
        // quieto: si no, seguiría moviendo las piernas
        scene.world().modifyEntity(q, e -> e.setOldPosAndRot());
    }

    private static void poner(CreateSceneBuilder scene, ElementLink<EntityElement> q, int cosa, boolean si) {
        scene.world().modifyEntity(q, e -> ((EnTrajeEntity) e).demo(cosa, si));
    }

    /** Guardar el traje, arreglarlo y montárselo. */
    public static void plataforma(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("plataforma", "La Plataforma de montaje");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos p = util.grid().at(2, 1, 2);
        Vec3 encima = util.vector().of(2.5, 1.4, 2.5), pecho = util.vector().of(2.5, 2.5, 2.5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(25);
        ItemStack t = HeroeItems.TRAJES.get(Modelo.CLASICO).get().lleno();
        clic(scene, encima, t);
        scene.world().modifyBlockEntity(p, PlataformaBlockEntity.class, be -> be.trajes.set(0, t.copy()));
        scene.idle(20);
        texto(scene, "Guarda aquí hasta cuatro trajes. La plataforma los carga con la energía que le llegue por cable", pecho, true);
        clic(scene, encima, new ItemStack(VoltajeItems.LINGOTE_ACERO.get()));
        scene.world().modifyBlockEntity(p, PlataformaBlockEntity.class, be -> be.suelda = true);
        encender(scene, p, true);
        texto(scene, "Si la chapa está dañada, échale lingotes de acero y los brazos la sueldan", pecho, true);
        scene.world().modifyBlockEntity(p, PlataformaBlockEntity.class, be -> be.suelda = false);
        scene.idle(5);
        clic(scene, pecho, ItemStack.EMPTY);
        scene.idle(15);
        texto(scene, "Con la mano vacía se abre su pantalla: pinta el traje, ponle módulos y pulsa Ponérmelo", pecho, true);
        scene.world().modifyBlockEntity(p, PlataformaBlockEntity.class, be -> {
            be.demo = 0;
            be.demoPaso = 1 / 130f;
        });
        for (int i = 0; i < 130; i++) {
            scene.world().modifyBlockEntity(p, PlataformaBlockEntity.class, be -> be.demo = Math.min(1, be.demo + 1 / 130f));
            scene.idle(1);
        }
        scene.world().modifyBlockEntity(p, PlataformaBlockEntity.class, be -> {
            be.demo = -1;
            be.demoPaso = 0;
        });
        texto(scene, "Los brazos te montan las piezas una a una. Para quitártelo, súbete y pulsa la tecla de llamar al traje (Y)", pecho, true);
        texto(scene, "Con el Brazalete encima, esa misma tecla lo llama desde lejos: las piezas llegan volando", pecho, true);
        scene.markAsFinished();
    }

    /** Flotar, volar deprisa, disparar y aterrizar. */
    public static void traje(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("traje", "Volar y disparar");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        ElementLink<EntityElement> q = traje(scene, Modelo.CLASICO, util.vector().of(3.5, 1, 3.5), 135);
        scene.idle(25);
        texto(scene, "El traje no ocupa los huecos de la armadura: su chapa se lleva los golpes hasta que se acaba", util.vector().of(3.5, 2, 3.5), true);
        poner(scene, q, EnTrajeEntity.VUELA, true);
        mover(scene, q, new Vec3(0, 1.5, 0), 25);
        texto(scene, "Pulsa dos veces la barra espaciadora para echar a volar. Flotando gasta poca energía", util.vector().of(3.5, 3.5, 3.5), true);
        poner(scene, q, EnTrajeEntity.RAPIDO, true);
        mover(scene, q, new Vec3(-2.2, 0, -2.2), 30);
        texto(scene, "Corriendo hacia delante se tumba y va a toda velocidad hacia donde mires", util.vector().of(1.3, 3.3, 1.3), true);
        poner(scene, q, EnTrajeEntity.RAPIDO, false);
        mover(scene, q, new Vec3(2.2, -0.6, 2.2), 30);
        poner(scene, q, EnTrajeEntity.APUNTA, true);
        scene.idle(12);
        for (int i = 0; i < 3; i++) {
            scene.effects().emitParticles(util.vector().of(2.4 - i * 0.5, 3.2, 2.4 - i * 0.5), scene.effects().simpleParticleEmitter(ParticleTypes.END_ROD, new Vec3(-0.25, 0, -0.25)), 8, 2);
            scene.idle(6);
        }
        texto(scene, "Con la mano vacía, el botón derecho lanza un rayo. Mantenlo pulsado para cargarlo: a tope, además estalla", util.vector().of(3.5, 3, 3.5), true);
        poner(scene, q, EnTrajeEntity.APUNTA, false);
        poner(scene, q, EnTrajeEntity.VUELA, false);
        mover(scene, q, new Vec3(0, -0.9, 0), 4);
        poner(scene, q, EnTrajeEntity.ATERRIZA, true);
        scene.effects().emitParticles(util.vector().of(3.5, 1.1, 3.5), scene.effects().simpleParticleEmitter(ParticleTypes.CLOUD, new Vec3(0.12, 0.05, 0.12)), 14, 1);
        scene.idle(20);
        poner(scene, q, EnTrajeEntity.ATERRIZA, false);
        texto(scene, "Las caídas no hacen daño: si vienes de alto, aterrizas de rodillas y tiras a los monstruos que haya cerca", util.vector().of(3.5, 2, 3.5), true);
        scene.markAsFinished();
    }

    /** Lo que hace cada módulo. */
    public static void modulos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("modulos", "Los módulos del traje");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        ElementLink<EntityElement> q = traje(scene, Modelo.COLOSO, util.vector().of(3.5, 1, 4.2), 180);
        scene.idle(25);
        Vec3 pecho = util.vector().of(3.5, 2.3, 4.2);
        texto(scene, "Los módulos se ponen en la pantalla de la plataforma. Al de chatarra solo le cabe uno; al Relámpago y al Coloso, cuatro", pecho, true);
        scene.overlay().showControls(pecho, Pointing.RIGHT, 60).withItem(HeroeItems.MODULOS.get(Modulo.UNIRRAYO).asStack());
        scene.world().modifyEntity(q, e -> ((EnTrajeEntity) e).demoPecho(true));
        scene.idle(20);
        texto(scene, "Unirrayo (mantén la U): carga un segundo y suelta un chorro por el pecho que atraviesa a todos", pecho, true);
        scene.world().modifyEntity(q, e -> ((EnTrajeEntity) e).demoPecho(false));
        scene.overlay().showControls(pecho, Pointing.RIGHT, 60).withItem(HeroeItems.MODULOS.get(Modulo.MISILES).asStack());
        texto(scene, "Micromisiles (I): salen seis de los hombros, cada uno a por un monstruo de los que tengas delante", util.vector().of(3.5, 2.8, 4.2), true);
        scene.overlay().showControls(pecho, Pointing.RIGHT, 60).withItem(HeroeItems.MODULOS.get(Modulo.CENTINELA).asStack());
        texto(scene, "Centinela (O): te bajas y el traje lucha solo. Clic derecho para volver a entrar", pecho, true);
        texto(scene, "Escudo, turbo y nanorreparación funcionan solos: agáchate, vuela deprisa o espera", pecho, true);
        scene.markAsFinished();
    }

    /** La central y lo que llega con ella. */
    public static void emergencias(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("emergencias", "La Central de emergencias");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        BlockPos c = util.grid().at(3, 1, 4);
        Vec3 encima = util.vector().topOf(c);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        texto(scene, "Dale energía y enciéndela en su pantalla. Apagada, no pasa nada", encima, true);
        encender(scene, c, true);
        scene.world().modifyBlockEntity(c, CentralBlockEntity.class, be -> be.demo(true));
        scene.idle(30);
        scene.world().modifyBlockEntity(c, CentralBlockEntity.class, be -> {
            be.activa = Emergencia.ATRACO;
            be.queda = 3600;
            be.sitio = new Vec3(-30, 0, -40);
        });
        scene.idle(10);
        texto(scene, "De vez en cuando sonará la sirena: meteoritos, aviones en apuros o atracos, siempre a más de 50 bloques", encima, true);
        ElementLink<EntityElement> q = scene.world().createEntity(l -> {
            VillanoEntity v = new VillanoEntity(HeroeRegistro.VILLANO.get(), l);
            v.preparar(VillanoEntity.LADRON);
            v.setNoGravity(true);
            v.setPos(util.vector().of(1.4, 1, 1.6));
            v.setOldPosAndRot();
            girar(v, 200);
            return v;
        });
        scene.idle(15);
        texto(scene, "Con el traje puesto, el casco te marca el sitio y el tiempo que queda", util.vector().of(1.4, 2.4, 1.6), true);
        scene.world().modifyEntity(q, net.minecraft.world.entity.Entity::discard);
        scene.world().modifyBlockEntity(c, CentralBlockEntity.class, be -> be.activa = null);
        scene.idle(10);
        texto(scene, "Cada una que resuelvas te da fama, y la fama trae regalos: hasta una estatua", encima, true);
        texto(scene, "Con fama 40 puedes retar al Doctor Cortocircuito. Suelta Núcleos inestables, que hacen falta para el Coloso", encima, true);
        scene.markAsFinished();
    }
}
