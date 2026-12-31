package com.voltaje.planeta.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaItems;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.desastre.Tipo;
import com.voltaje.planeta.desastre.TornadoEntity;
import com.voltaje.planeta.estacion.EstacionBlock;
import com.voltaje.planeta.estacion.EstacionBlockEntity;
import com.voltaje.planeta.estacion.GeneradorDesastresBlockEntity;
import com.voltaje.planeta.estacion.SismografoBlockEntity;
import com.voltaje.planeta.item.SondaEntity;
import com.voltaje.planeta.refugio.EstabilizadorBlockEntity;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Planeta. Cada texto tiene su traducción en assets/voltaje_planeta/lang/*.json, con la clave
 * voltaje_planeta.ponder.escena.text_N (las escribe herramientas/datos_planeta.py leyendo este archivo).
 */
public class PlanetaPonderScenes {

    private static void texto(CreateSceneBuilder scene, String text, Vec3 donde, boolean clave) {
        var t = scene.overlay().showText(90).text(text).placeNearTarget().pointAt(donde);
        if (clave)
            t.attachKeyFrame();
        scene.idle(100);
    }

    private static void clic(CreateSceneBuilder scene, Vec3 donde, ItemStack con) {
        scene.overlay().showControls(donde, Pointing.DOWN, 50).rightClick().withItem(con);
        scene.idle(12);
    }

    private static void particulas(CreateSceneBuilder scene, Vec3 donde, ParticleOptions tipo, Vec3 sale, float cuantas, int ticks) {
        scene.effects().emitParticles(donde, scene.effects().particleEmitterWithinBlockSpace(tipo, sale), cuantas, ticks);
    }

    private static ElementLink<EntityElement> tornado(CreateSceneBuilder scene, Vec3 donde) {
        return scene.world().createEntity(w -> {
            TornadoEntity t = PlanetaRegistro.TORNADO.get().create(w);
            t.preparar(1, true);
            t.setPos(donde);
            t.setOldPosAndRot();
            return t;
        });
    }

    private static void mover(CreateSceneBuilder scene, ElementLink<EntityElement> quien, Vec3 paso, int ticks) {
        for (int i = 0; i < ticks; i++) {
            scene.world().modifyEntity(quien, e -> {
                e.setOldPosAndRot();
                e.setPos(e.position().add(paso));
            });
            scene.idle(1);
        }
    }

    private static void encender(CreateSceneBuilder scene, BlockPos p, boolean si) {
        scene.world().modifyBlock(p, st -> st.setValue(BloqueConBE.ACTIVA, si), false);
    }

    /** La estación, el sismógrafo y la sirena. */
    public static void alertas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("alertas", "Saber lo que viene");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        BlockPos est = util.grid().at(4, 1, 2), sis = util.grid().at(2, 1, 2), sir = util.grid().at(5, 1, 5), lamp = util.grid().at(3, 1, 5);
        scene.idle(10);
        scene.world().showSection(util.select().position(est), Direction.DOWN);
        scene.idle(15);
        encender(scene, est, true);
        scene.world().modifyBlockEntity(est, EstacionBlockEntity.class, be -> be.demo(true));
        texto(scene, "La Estación de alertas avisa de tornados, terremotos y tsunamis antes de que lleguen. Necesita energía", util.vector().topOf(est), true);
        texto(scene, "Los desastres naturales solo pasan cerca de una estación encendida. En su pantalla puedes apagarlos o cambiar cada cuánto vienen", util.vector().topOf(est), true);
        scene.world().showSection(util.select().fromTo(3, 1, 5, 5, 1, 5), Direction.DOWN);
        scene.idle(15);
        scene.world().modifyBlock(est, st -> st.setValue(EstacionBlock.ALERTA, true), false);
        scene.world().modifyBlockEntity(est, EstacionBlockEntity.class, be -> be.alertaDemo(true));
        encender(scene, sir, true);
        scene.world().modifyBlock(lamp, st -> st.setValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT, true), false);
        texto(scene, "Cuando viene uno, hace sonar todas las sirenas a 64 bloques o menos y da señal de redstone", util.vector().topOf(sir), true);
        encender(scene, sir, false);
        scene.world().modifyBlock(lamp, st -> st.setValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT, false), false);
        scene.world().modifyBlock(est, st -> st.setValue(EstacionBlock.ALERTA, false), false);
        scene.world().modifyBlockEntity(est, EstacionBlockEntity.class, be -> be.alertaDemo(false));
        scene.world().showSection(util.select().position(sis), Direction.DOWN);
        scene.idle(15);
        encender(scene, sis, true);
        scene.world().modifyBlockEntity(sis, SismografoBlockEntity.class, be -> be.demo(true));
        texto(scene, "Con un Sismógrafo al lado, sabrás de los terremotos desde mucho más lejos", util.vector().topOf(sis), true);
        scene.world().modifyBlockEntity(sis, SismografoBlockEntity.class, be -> be.temblorDemo(75));
        particulas(scene, util.vector().topOf(0, 0, 4), new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DIRT.defaultBlockState()), new Vec3(0, 0.15, 0), 3, 80);
        texto(scene, "Dibuja cada temblor y cada explosión, y un comparador lee lo fuerte que es", util.vector().topOf(sis), false);
        scene.markAsFinished();
    }

    /** La sonda y el tornado embotellado. */
    public static void cazatornados(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cazatornados", "Cazar tornados");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.6f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        Vec3 medio = util.vector().topOf(4, 0, 4);
        clic(scene, medio, PlanetaItems.SONDA.asStack());
        ElementLink<EntityElement> sonda = scene.world().createEntity(w -> {
            SondaEntity s = PlanetaRegistro.SONDA.get().create(w);
            s.setPos(medio);
            s.setOldPosAndRot();
            return s;
        });
        texto(scene, "Deja la Sonda de tornados en el suelo, en el camino de un tornado, y aléjate", medio.add(0, 1, 0), true);
        ElementLink<EntityElement> t = tornado(scene, util.vector().topOf(8, 0, 4));
        scene.idle(25);
        mover(scene, t, new Vec3(-0.1, 0, 0), 40);
        for (int i = 0; i < 40; i++) {
            double a = i * 0.35, r = 0.3 + i * 0.03, y = i * 0.09;
            scene.world().modifyEntity(sonda, e -> {
                e.setOldPosAndRot();
                e.setPos(medio.add(Math.cos(a) * r, y, Math.sin(a) * r));
                e.setDeltaMovement(Vec3.ZERO);
            });
            scene.idle(1);
        }
        scene.world().modifyEntity(sonda, net.minecraft.world.entity.Entity::discard);
        particulas(scene, medio.add(0, 3, 0), ParticleTypes.FIREWORK, new Vec3(0, 0.05, 0), 12, 4);
        texto(scene, "Cuando lleva unos segundos dentro, te manda sus datos. Cuanto más fuerte el tornado, más datos", medio.add(0, 3, 0), true);
        mover(scene, t, new Vec3(-0.12, 0, 0), 35);
        scene.world().modifyEntity(t, net.minecraft.world.entity.Entity::discard);
        clic(scene, medio.add(0, 1, 0), PlanetaItems.TORNADO.asStack());
        ElementLink<EntityElement> z = scene.world().createEntity(w -> {
            var h = net.minecraft.world.entity.EntityType.HUSK.create(w);
            h.setNoAi(true);
            h.setNoGravity(true);
            h.setPos(util.vector().topOf(6, 0, 4));
            h.setOldPosAndRot();
            h.setYRot(90);
            h.yRotO = h.yBodyRot = h.yBodyRotO = h.yHeadRot = h.yHeadRotO = 90;
            return h;
        });
        ElementLink<EntityElement> m = tornado(scene, util.vector().topOf(1, 0, 4));
        texto(scene, "Con datos de tormenta se fabrica un Tornado embotellado: lánzalo, y saldrá uno pequeño", util.vector().topOf(1, 0, 4).add(0, 2, 0), true);
        mover(scene, m, new Vec3(0.12, 0, 0), 42);
        for (int i = 0; i < 50; i++) {
            double a = i * 0.3, r = 0.3 + i * 0.02, y = i * 0.07;
            scene.world().modifyEntity(z, e -> {
                e.setOldPosAndRot();
                e.setPos(util.vector().topOf(6, 0, 4).add(Math.cos(a) * r, y, Math.sin(a) * r));
                e.setYRot((float) Math.toDegrees(a));
            });
            scene.idle(1);
        }
        scene.world().modifyEntity(z, net.minecraft.world.entity.Entity::discard);
        texto(scene, "Persigue a los monstruos y los lanza por los aires, y no rompe ningún bloque", util.vector().topOf(6, 0, 4).add(0, 2, 0), true);
        scene.markAsFinished();
    }

    /** El hormigón armado y el estabilizador. */
    public static void refugio(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("refugio", "Un sitio seguro");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.55f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        Selection casa = util.select().fromTo(6, 1, 1, 9, 4, 4), bunker = util.select().fromTo(1, 1, 1, 4, 4, 4);
        BlockPos e = util.grid().at(5, 1, 8);
        scene.world().showSection(casa, Direction.DOWN);
        scene.idle(10);
        scene.world().showSection(bunker, Direction.DOWN);
        scene.idle(15);
        ElementLink<EntityElement> t = tornado(scene, util.vector().topOf(10, 0, 5));
        scene.idle(20);
        for (int i = 0; i < 16; i++) {
            BlockPos p = util.grid().at(9 - i % 4, 4, 1 + i / 4);
            scene.world().destroyBlock(p);
            mover(scene, t, new Vec3(-0.12, 0, -0.03), 2);
        }
        texto(scene, "Un tornado arranca los tejados, los cristales y todo lo que sea flojo", util.vector().topOf(8, 3, 2), true);
        mover(scene, t, new Vec3(-0.12, 0, 0), 30);
        texto(scene, "El Hormigón armado aguanta cualquier desastre: es lo mejor para un refugio", util.vector().topOf(3, 4, 2), true);
        scene.world().modifyEntity(t, net.minecraft.world.entity.Entity::discard);
        scene.world().showSection(util.select().position(e), Direction.DOWN);
        scene.idle(15);
        encender(scene, e, true);
        scene.world().modifyBlockEntity(e, EstabilizadorBlockEntity.class, be -> be.demo(true, false, 4));
        texto(scene, "El Estabilizador protege todo lo que hay en su zona. En su pantalla se cambia el radio, de 8 a 48 bloques", util.vector().topOf(e).add(0, 0.5, 0), true);
        scene.world().modifyBlockEntity(e, EstabilizadorBlockEntity.class, be -> be.demo(true, true, 4));
        texto(scene, "Mientras para un desastre gasta seis veces más. Ten una batería cerca", util.vector().topOf(e).add(0, 0.5, 0), false);
        scene.markAsFinished();
    }

    /** Llamar a un desastre, y lo que se saca de él. */
    public static void generador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("generador_desastres", "Llamar a un desastre");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.7f);
        scene.world().showSection(util.select().layersFrom(0).substract(util.select().layersFrom(3)), Direction.UP);
        BlockPos g = util.grid().at(4, 3, 6), palanca = util.grid().at(3, 3, 6);
        scene.idle(10);
        scene.world().showSection(util.select().position(g), Direction.DOWN);
        scene.idle(15);
        encender(scene, g, true);
        scene.world().modifyBlockEntity(g, GeneradorDesastresBlockEntity.class, be -> be.demo(Tipo.TERREMOTO, 2, false));
        texto(scene, "El Generador de desastres guarda 6.000.000 FE. Elige en su pantalla cuál quieres, su fuerza y lo lejos que empieza", util.vector().topOf(g), true);
        scene.world().showSection(util.select().position(palanca), Direction.EAST);
        scene.idle(10);
        scene.world().toggleRedstonePower(util.select().position(palanca));
        scene.effects().indicateRedstone(palanca);
        scene.world().modifyBlockEntity(g, GeneradorDesastresBlockEntity.class, be -> be.demo(Tipo.TERREMOTO, 2, true));
        texto(scene, "Se lanza con su botón, o con un pulso de redstone", util.vector().topOf(g), true);
        for (int x = 0; x < 9; x++) {
            BlockPos a = util.grid().at(x, 2, 2);
            scene.world().destroyBlock(a);
            scene.world().destroyBlock(a.below());
            scene.world().destroyBlock(a.north());
            if (x > 1 && x < 7)
                scene.world().destroyBlock(a.north().below());
            scene.idle(3);
        }
        for (int[] p : new int[][] { { 2, 2 }, { 5, 2 }, { 6, 1 } })
            scene.world().setBlock(util.grid().at(p[0], 1, p[1]), PlanetaBlocks.CUMULO.getDefaultState().setValue(net.minecraft.world.level.block.AmethystClusterBlock.FACING, Direction.UP), true);
        scene.idle(10);
        texto(scene, "Los terremotos abren grietas. En sus paredes asoman cristales sísmicos, que sirven para fabricar estas máquinas", util.vector().centerOf(5, 1, 2), true);
        texto(scene, "Un tsunami necesita mar abierto cerca, y al retirarse deja cajas en la orilla", util.vector().topOf(g), true);
        scene.markAsFinished();
    }
}
