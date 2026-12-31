package com.voltaje.planeta.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaItems;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.centro.EscorpionEntity;
import com.voltaje.planeta.centro.PuaEntity;
import com.voltaje.planeta.centro.TuneladoraEntity;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.createmod.ponder.api.scene.Selection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Las escenas de ayuda del Centro de la Tierra. Las traducciones las escribe herramientas/datos_centro.py leyendo este archivo. */
public class CentroPonderScenes {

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

    private static ElementLink<EntityElement> tuneladora(CreateSceneBuilder scene, Vec3 donde, float pitch) {
        return scene.world().createEntity(w -> {
            TuneladoraEntity t = PlanetaRegistro.TUNELADORA.get().create(w);
            t.demo(false, false);
            t.setPos(donde);
            t.setYRot(0);
            t.setXRot(pitch);
            t.setOldPosAndRot();
            return t;
        });
    }

    /** La mueve ese paso en cada tick, y la va inclinando hasta ese ángulo. */
    private static void mover(CreateSceneBuilder scene, ElementLink<EntityElement> quien, Vec3 paso, float pitch, int ticks) {
        for (int i = 0; i < ticks; i++) {
            scene.world().modifyEntity(quien, e -> {
                e.setOldPosAndRot();
                e.setXRot(e.getXRot() + net.minecraft.util.Mth.clamp(pitch - e.getXRot(), -4, 4));
                e.setPos(e.position().add(paso));
            });
            scene.idle(1);
        }
    }

    private static void taladra(CreateSceneBuilder scene, ElementLink<EntityElement> quien, boolean si, boolean tela) {
        scene.world().modifyEntity(quien, e -> ((TuneladoraEntity) e).demo(si, tela));
    }

    private static void rompe(CreateSceneBuilder scene, Selection s) {
        scene.world().setBlocks(s, Blocks.AIR.defaultBlockState(), true);
    }

    public static void tuneladora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("tuneladora", "La Tuneladora");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.62f);
        scene.showBasePlate();
        scene.world().showSection(util.select().layers(1, 3), Direction.UP);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(4, 4, 5, 10, 9, 10), Direction.DOWN);
        scene.world().showSection(util.select().fromTo(1, 4, 1, 1, 6, 1), Direction.DOWN);
        scene.idle(10);
        Vec3 sale = new Vec3(5.5, 4, 1.7);
        ElementLink<EntityElement> t = tuneladora(scene, sale, 0);
        scene.idle(15);
        texto(scene, "La Tuneladora tiene dos plazas y se carga en un Poste de carga. Agachado y clic derecho abre su bodega", sale.add(0, 2.5, 0), true);
        taladra(scene, t, true, false);
        for (int z = 5; z <= 8; z++) {
            mover(scene, t, new Vec3(0, 0, 0.05), 0, 14);
            rompe(scene, util.select().fromTo(4, 4, z, 6, 6, z));
            mover(scene, t, new Vec3(0, 0, 0.05), 0, 6);
        }
        texto(scene, "Va hacia donde miras y se come la roca, de tres en tres bloques. Lo que sale se guarda en la bodega", util.vector().topOf(5, 6, 5), true);
        // hacia abajo
        rompe(scene, util.select().fromTo(4, 2, 6, 6, 3, 8));
        mover(scene, t, new Vec3(0, -0.02, 0.01), 50, 30);
        rompe(scene, util.select().fromTo(4, 1, 7, 6, 1, 10));
        rompe(scene, util.select().fromTo(4, 2, 9, 6, 4, 10));
        mover(scene, t, new Vec3(0, -0.03, 0.03), 50, 25);
        texto(scene, "Mira hacia abajo y sigue: dentro de la roca se agarra a las paredes. La lava no le hace nada", util.vector().topOf(4, 3, 6), true);
        taladra(scene, t, false, false);
        scene.world().modifyEntity(t, Entity::discard);
        scene.idle(5);
        ElementLink<EntityElement> g = tuneladora(scene, sale, 0);
        scene.idle(10);
        clic(scene, sale.add(0, 3, 0), PlanetaItems.BROCA.asStack());
        scene.world().modifyEntity(g, e -> ((TuneladoraEntity) e).ponerCarbonado(true));
        scene.effects().indicateSuccess(util.grid().at(5, 5, 3));
        texto(scene, "Con una Broca de carbonado abre túneles de cinco por cinco bloques, y el triple de deprisa", sale.add(0, 1.2, 2), true);
        scene.markAsFinished();
    }

    public static void centro(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("centro_tierra", "Viaje al centro de la Tierra");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.42f);
        scene.setSceneOffsetY(-2);
        Selection techo = util.select().fromTo(2, 11, 2, 8, 13, 8);
        scene.world().showSection(techo, Direction.DOWN);
        scene.idle(15);
        Vec3 arriba = new Vec3(5.5, 14, 5.5);
        ElementLink<EntityElement> t = tuneladora(scene, arriba, 0);
        scene.idle(10);
        texto(scene, "La Tuneladora es lo único que atraviesa la piedra base del fondo del mundo", util.vector().topOf(2, 13, 2), true);
        taladra(scene, t, true, false);
        mover(scene, t, Vec3.ZERO, 78, 20);
        for (int y = 13; y >= 11; y--) {
            rompe(scene, util.select().fromTo(4, y, 4, 6, y, 6));
            mover(scene, t, new Vec3(0, -0.07, 0), 78, 15);
        }
        scene.world().showSection(util.select().layers(0, 10), Direction.UP);
        taladra(scene, t, false, true);
        mover(scene, t, new Vec3(0, -0.12, 0), 0, 30);
        scene.world().hideSection(techo, Direction.UP);
        texto(scene, "Debajo está el Centro de la Tierra: cavernas enormes, con bosques que brillan, cristales gigantes y un mar de magma", util.vector().topOf(8, 4, 8), true);
        mover(scene, t, new Vec3(0, -0.07, 0), 0, 40);
        texto(scene, "Si sales por el techo de una caverna, tranquilo: abre un paracaídas", new Vec3(5.5, 9, 5.5), true);
        mover(scene, t, new Vec3(0, -0.07, 0), 0, 30);
        taladra(scene, t, false, false);
        scene.idle(20);
        texto(scene, "Para volver a casa, taladra hacia arriba hasta atravesar el techo", new Vec3(5.5, 4, 5.5), true);
        scene.markAsFinished();
    }

    public static void escorpion(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("escorpion", "El Escorpión de cristal");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(0.52f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(15);
        BlockPos capullo = util.grid().at(6, 1, 6);
        clic(scene, util.vector().topOf(capullo), ItemStack.EMPTY);
        texto(scene, "En las cavernas de cristal hay nidos con un Capullo de cristal. Clic derecho para despertar lo que hay dentro", util.vector().topOf(capullo), true);
        scene.world().destroyBlock(capullo);
        Vec3 medio = util.vector().topOf(6, 0, 6);
        ElementLink<EntityElement> e = scene.world().createEntity(w -> {
            EscorpionEntity s = PlanetaRegistro.ESCORPION.get().create(w);
            s.setPos(medio);
            s.setYRot(-60);
            s.yBodyRot = s.yBodyRotO = s.yHeadRot = s.yHeadRotO = -60;
            s.setOldPosAndRot();
            return s;
        });
        scene.idle(50);
        // hacia el cristal azul del fondo, para que rebote
        scene.world().modifyEntity(e, x -> ((EscorpionEntity) x).demo(EscorpionEntity.RAYO, new Vec3(5.2, -2.6, 1.4)));
        scene.idle(25);
        texto(scene, "Su coraza para casi todo. El rayo de su aguijón rebota en los cristales: cuidado con la espalda", util.vector().topOf(11, 3, 8), true);
        scene.world().modifyEntity(e, x -> ((EscorpionEntity) x).demo(EscorpionEntity.AGOTADO, new Vec3(1, 0, 0)));
        scene.idle(15);
        scene.effects().emitParticles(medio.add(0, 1.8, 0), scene.effects().simpleParticleEmitter(ParticleTypes.CRIT, new Vec3(0, 0.2, 0)), 6, 60);
        texto(scene, "Después del rayo se queda agotado unos segundos. Ese es el momento de darle", medio.add(0, 1.5, 0), true);
        scene.effects().emitParticles(medio.add(0, 1, 0), scene.effects().particleEmitterWithinBlockSpace(new BlockParticleOption(ParticleTypes.BLOCK, PlanetaBlocks.CRISTALES.get(0).getDefaultState()), new Vec3(0, 0.3, 0)), 40, 4);
        scene.world().modifyEntity(e, Entity::discard);
        scene.idle(20);
        clic(scene, util.vector().topOf(2, 0, 2).add(0, 1, 0), PlanetaItems.GUANTE.asStack());
        for (int i = 0; i < 9; i++) {
            int n = i;
            scene.world().createEntity(w -> {
                PuaEntity p = PlanetaRegistro.PUA.get().create(w);
                p.demo(4, 0.8f + n * 0.06f, n * 2);
                p.setPos(util.vector().topOf(2, 0, 2).add(n * 0.8, 0, n * 0.8));
                p.setYRot(n * 77);
                p.setXRot((n % 3 - 1) * 12);
                p.setOldPosAndRot();
                return p;
            });
        }
        texto(scene, "Con su aguijón se fabrica el Guante de la Tierra: filas de púas y, agachado, un muro de roca", util.vector().topOf(5, 0, 5).add(0, 1, 0), true);
        scene.markAsFinished();
    }
}
