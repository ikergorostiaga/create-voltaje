package com.voltaje.infeccion.ponder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.bicho.Cepa;
import com.voltaje.infeccion.cura.BiorreactorBlockEntity;
import com.voltaje.infeccion.cura.CentrifugadoraBlockEntity;
import com.voltaje.infeccion.cura.DifusorBlockEntity;
import com.voltaje.infeccion.cura.GranadaEntity;
import com.voltaje.infeccion.cura.Mezcla;
import com.voltaje.infeccion.cura.MicroscopioBlockEntity;
import com.voltaje.infeccion.cura.MuestraItem;
import com.voltaje.infeccion.foco.CorazonBlockEntity;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Infección. Cada texto tiene su traducción en assets/voltaje_infeccion/lang/*.json, con la clave
 * voltaje_infeccion.ponder.escena.text_N (las escribe herramientas/datos_infeccion.py leyendo este archivo).
 */
public class InfeccionPonderScenes {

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

    private static void encender(CreateSceneBuilder scene, BlockPos p, boolean si) {
        scene.world().modifyBlock(p, st -> st.setValue(BloqueConBE.ACTIVA, si), false);
    }

    private static ElementLink<EntityElement> bicho(CreateSceneBuilder scene, EntityType<? extends LivingEntity> tipo, Vec3 donde, float mira) {
        return scene.world().createEntity(w -> {
            LivingEntity e = tipo.create(w);
            e.setPos(donde);
            e.setYRot(mira);
            e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = e.yRotO = mira;
            e.setOldPosAndRot();
            return e;
        });
    }

    /** Las casillas de esa capa, de la más cercana al centro a la más lejana. */
    private static List<BlockPos> casillas(SceneBuildingUtil util, BlockPos centro, int lado, int alto, double hasta) {
        List<BlockPos> r = new ArrayList<>();
        for (int x = 0; x < lado; x++)
            for (int z = 0; z < lado; z++)
                if (Math.sqrt((x - centro.getX()) * (x - centro.getX()) + (z - centro.getZ()) * (z - centro.getZ())) <= hasta + (x * 7 + z * 5) % 3 * 0.4)
                    r.add(util.grid().at(x, alto, z));
        r.sort(Comparator.comparingDouble(p -> p.distSqr(centro) + (p.getX() * 7 + p.getZ() * 5) % 4));
        return r;
    }

    /** Cambia esas casillas una detrás de otra, unas cuantas en cada tick. */
    private static void extender(CreateSceneBuilder scene, List<BlockPos> donde, Function<BlockPos, BlockState> en, int cada) {
        for (int i = 0; i < donde.size(); i++) {
            BlockState st = en.apply(donde.get(i));
            if (st != null)
                scene.world().setBlock(donde.get(i), st, false);
            if (i % cada == cada - 1)
                scene.idle(1);
        }
    }

    /** El corazón, lo que se come y lo que te hace. */
    public static void infeccion(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("infeccion", "La infección mutante");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(15);
        BlockPos cor = util.grid().at(5, 1, 5);
        clic(scene, util.vector().topOf(5, 0, 5), InfeccionItems.VIAL.asStack());
        scene.world().setBlock(cor, InfeccionBlocks.CORAZON.getDefaultState(), true);
        scene.world().modifyBlockEntity(cor, CorazonBlockEntity.class, be -> be.demo(1));
        extender(scene, casillas(util, util.grid().at(5, 0, 5), 11, 0, 2.6), p -> InfeccionBlocks.BIOMASA.getDefaultState(), 1);
        texto(scene, "Todo sale de un Corazón mutante. Hay uno dormido en cada laboratorio abandonado, y también se puede plantar uno con un Vial mutante", util.vector().topOf(cor), true);
        extender(scene, casillas(util, util.grid().at(5, 0, 5), 11, 0, 6.4), p -> InfeccionBlocks.BIOMASA.getDefaultState(), 2);
        for (int y = 1; y < 8; y++)
            for (int x = 6; x <= 10; x++)
                for (int z = 6; z <= 10; z++)
                    scene.world().modifyBlock(util.grid().at(x, y, z), InfeccionPonderScenes::enfermo, false);
        scene.world().setBlock(util.grid().at(3, 1, 7), InfeccionBlocks.PUSTULA.getDefaultState(), true);
        scene.world().setBlock(util.grid().at(7, 1, 3), InfeccionBlocks.SACO.getDefaultState(), true);
        scene.world().setBlock(util.grid().at(2, 1, 4), InfeccionBlocks.VENAS.getDefaultState(), true);
        scene.world().setBlock(util.grid().at(4, 1, 8), InfeccionBlocks.VENAS.getDefaultState(), true);
        scene.world().modifyBlockEntity(cor, CorazonBlockEntity.class, be -> be.demo(3));
        texto(scene, "La infección se come la hierba, la tierra, la arena y los árboles. Cuanto más crece, más infectados salen y más fuertes. Lo que tú construyes no lo toca", util.vector().topOf(8, 3, 8), true);
        ElementLink<EntityElement> a = bicho(scene, InfeccionRegistro.INFECTADO.get(), util.vector().topOf(2, 0, 2), 130), b = bicho(scene, InfeccionRegistro.BESTIA.get(), util.vector().topOf(8, 0, 1), 60);
        texto(scene, "Un mordisco o una nube de esporas te contagian. A la derecha de tu barra verás cuánto. Si llegas al 100 %, te conviertes en uno de ellos", util.vector().topOf(2, 2, 2), true);
        particulas(scene, util.vector().topOf(3, 1, 7), ParticleTypes.CRIMSON_SPORE, new Vec3(0, 0.03, 0), 8, 60);
        clic(scene, util.vector().topOf(3, 1, 7), InfeccionItems.MASCARA.asStack());
        texto(scene, "Con la Máscara de gas las esporas no te hacen nada. Se va gastando y se arregla con carbón", util.vector().topOf(3, 1, 7), true);
        clic(scene, util.vector().topOf(cor), InfeccionItems.ESCANER.asStack());
        texto(scene, "El Escáner biológico señala el corazón más cercano, y dice lo enfermo que está quien tengas delante", util.vector().topOf(cor), true);
        scene.world().modifyEntity(a, Entity::discard);
        scene.world().modifyEntity(b, Entity::discard);
        scene.markAsFinished();
    }

    private static BlockState enfermo(BlockState st) {
        return st.is(Blocks.OAK_LOG) ? InfeccionBlocks.MADERA.getDefaultState().setValue(RotatedPillarBlock.AXIS, st.getValue(RotatedPillarBlock.AXIS)) : st.is(Blocks.OAK_LEAVES) ? InfeccionBlocks.MEMBRANA.getDefaultState() : st;
    }

    /** De la muestra a la jeringa. */
    public static void cura(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hacer_cura", "Fabricar la cura");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.9f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        BlockPos mic = util.grid().at(5, 1, 3), cen = util.grid().at(3, 1, 3), bio = util.grid().at(1, 1, 3);
        scene.idle(10);
        Vec3 sitio = util.vector().topOf(3, 0, 3);
        ElementLink<EntityElement> z = bicho(scene, InfeccionRegistro.INFECTADO.get(), sitio, 160);
        scene.idle(15);
        clic(scene, sitio.add(0, 2, 0), InfeccionItems.HISOPO.asStack());
        texto(scene, "Pásale el Kit de muestras a un infectado vivo y tendrás una muestra de su cepa. Necesitas la humana, la animal, la trepadora y la de esporas", sitio.add(0, 1.6, 0), true);
        scene.world().modifyEntity(z, Entity::discard);
        scene.world().showSection(util.select().fromTo(5, 1, 3, 5, 2, 3), Direction.DOWN);
        scene.idle(15);
        clic(scene, util.vector().topOf(mic), MuestraItem.de(Cepa.INFECTADO, 1));
        encender(scene, mic, true);
        scene.world().modifyBlockEntity(mic, MicroscopioBlockEntity.class, be -> {
            be.demo(true);
            be.demoMuestra(Cepa.INFECTADO);
        });
        texto(scene, "Mira la muestra en el Microscopio y caza todos los virus con el ratón antes de que se acabe el tiempo. Cuidado con las células sanas", util.vector().topOf(mic), true);
        scene.world().modifyBlockEntity(mic, MicroscopioBlockEntity.class, be -> {
            be.demoMuestra(null);
            be.demoCepas(15);
        });
        clic(scene, util.vector().topOf(mic), InfeccionItems.FORMULA.asStack());
        texto(scene, "Con las cuatro cepas aisladas, imprime la Fórmula de la cura", util.vector().topOf(mic), true);
        scene.world().showSection(util.select().fromTo(3, 1, 3, 3, 2, 3), Direction.DOWN);
        scene.idle(15);
        encender(scene, cen, true);
        scene.world().modifyBlockEntity(cen, CentrifugadoraBlockEntity.class, be -> be.demo(true));
        texto(scene, "La Centrifugadora saca dos Anticuerpos de cada muestra, sea de la cepa que sea", util.vector().topOf(cen), true);
        scene.world().showSection(util.select().fromTo(1, 1, 3, 1, 2, 3), Direction.DOWN);
        scene.idle(15);
        encender(scene, bio, true);
        scene.world().modifyBlockEntity(bio, BiorreactorBlockEntity.class, be -> {
            be.demoMezcla(Mezcla.ANTIVIRAL);
            be.demo(true);
        });
        texto(scene, "El Biorreactor los convierte en medicinas. El antiviral no necesita fórmula: baja la infección y la para cinco minutos", util.vector().topOf(1, 2, 3), true);
        scene.world().modifyBlockEntity(bio, BiorreactorBlockEntity.class, be -> be.demoMezcla(Mezcla.CURA));
        texto(scene, "Con la fórmula puesta hace la cura, que también devuelve a los infectados a lo que eran, y la vacuna, que protege tres días", util.vector().topOf(1, 2, 3), true);
        scene.markAsFinished();
    }

    /** El difusor, el pulverizador, las granadas y el arco. */
    public static void limpiar(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("limpiar_zona", "Limpiar una zona");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.7f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        BlockPos dif = util.grid().at(5, 1, 6), arc = util.grid().at(3, 1, 1);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(5, 1, 6, 5, 3, 6), Direction.DOWN);
        scene.idle(15);
        clic(scene, util.vector().topOf(dif).add(0, 1.4, 0), InfeccionItems.CURA.asStack());
        encender(scene, dif, true);
        scene.world().modifyBlockEntity(dif, DifusorBlockEntity.class, be -> be.demo(true));
        scene.idle(20);
        extender(scene, casillas(util, util.grid().at(5, 0, 6), 11, 0, 5.2), p -> Blocks.GRASS_BLOCK.defaultBlockState(), 1);
        texto(scene, "El Difusor echa niebla de cura: limpia el terreno, mejora a los enfermos y cura a los infectados que pillen dentro", util.vector().topOf(5, 2, 6), true);
        texto(scene, "Gasta una cura cada cinco minutos. En su pantalla se cambia hasta dónde llega, de 8 a 40 bloques", util.vector().topOf(5, 2, 6), true);
        Vec3 cae = util.vector().topOf(9, 0, 1);
        clic(scene, cae.add(0, 1, 0), InfeccionItems.GRANADA.asStack());
        ElementLink<EntityElement> g = scene.world().createEntity(w -> {
            GranadaEntity e = InfeccionRegistro.GRANADA.get().create(w);
            e.setPos(cae.add(0, 0.1, 0));
            e.setOldPosAndRot();
            e.setNoGravity(true);
            return e;
        });
        scene.idle(10);
        scene.world().modifyEntity(g, Entity::discard);
        particulas(scene, cae.add(0, 0.6, 0), GranadaEntity.AZUL, new Vec3(0, 0.03, 0), 14, 70);
        extender(scene, casillas(util, util.grid().at(9, 0, 1), 11, 0, 3.2), p -> Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        texto(scene, "Para lo que quede suelto están el Pulverizador de cura y las Granadas de cura", cae.add(0, 0.5, 0), true);
        scene.world().showSection(util.select().fromTo(3, 1, 1, 3, 3, 1), Direction.DOWN);
        scene.idle(15);
        encender(scene, arc, true);
        scene.world().modifyBlockEntity(arc, com.voltaje.infeccion.cura.ArcoBlockEntity.class, be -> be.demo(true));
        texto(scene, "El Arco de descontaminación te rocía al pasar y te quita la infección reciente, hasta un 40 %. Ponlo en la entrada de tu base", util.vector().topOf(3, 2, 1), true);
        scene.markAsFinished();
    }

    /** Acabar con el corazón y con lo que sale de él. */
    public static void corazon(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("matar_corazon", "Acabar con el corazón");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(0.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        BlockPos cor = util.grid().at(6, 1, 6);
        scene.world().modifyBlockEntity(cor, CorazonBlockEntity.class, be -> be.demo(4));
        scene.idle(20);
        clic(scene, util.vector().topOf(cor).add(0, 0.5, 0), InfeccionItems.CONCENTRADA.asStack());
        texto(scene, "Al corazón solo lo mata una Cura concentrada. Para hacerla hace falta Masa mutante, que suelta el Mutante", util.vector().topOf(cor), true);
        texto(scene, "Si el foco es pequeño, muere al momento. Si ya va por la tercera etapa, se defiende: sale el Paciente Cero", util.vector().topOf(cor), true);
        Vec3 delante = util.vector().topOf(5, 0, 4);
        ElementLink<EntityElement> c = bicho(scene, InfeccionRegistro.CERO.get(), delante, 160);
        scene.idle(70);
        texto(scene, "Con las costillas cerradas, los golpes casi no le hacen nada. Échale cura con el pulverizador, granadas o jeringas", delante.add(0, 3.5, 0), true);
        particulas(scene, delante.add(0, 2.5, 0), GranadaEntity.AZUL, new Vec3(0, 0.05, 0), 16, 40);
        texto(scene, "Cuando esté lleno de cura se le abre el pecho unos segundos. Dale entonces en el corazón", delante.add(0, 3.5, 0), true);
        particulas(scene, delante.add(0, 2, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 4, 10);
        scene.world().modifyEntity(c, Entity::discard);
        scene.world().destroyBlock(cor);
        extender(scene, casillas(util, util.grid().at(6, 0, 6), 13, 0, 20), p -> Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        texto(scene, "Al caer sale una onda de cura que lo deja todo como estaba, y los infectados vuelven a ser quienes eran", util.vector().topOf(6, 0, 6), true);
        clic(scene, util.vector().topOf(6, 0, 6).add(0, 1, 0), InfeccionItems.BRAZO.asStack());
        texto(scene, "Con su corazón se fabrica el Brazo mutante: un látigo que engancha y un puñetazo que levanta el suelo", util.vector().topOf(6, 0, 6).add(0, 1, 0), true);
        scene.markAsFinished();
    }
}
