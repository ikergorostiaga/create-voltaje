package com.voltaje.jurasico.ponder;

import java.util.function.Consumer;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.dino.DinoEntity;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.AdnDinoItem;
import com.voltaje.jurasico.item.HuevoItem;
import com.voltaje.jurasico.laboratorio.IncubadoraBlockEntity;
import com.voltaje.jurasico.laboratorio.LimpiadoraBlockEntity;
import com.voltaje.jurasico.laboratorio.SecuenciadorBlockEntity;
import com.voltaje.jurasico.parque.CableVallaBlock;
import com.voltaje.jurasico.parque.PuertaParqueBlockEntity;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Jurásico. Cada texto tiene su traducción en assets/voltaje_jurasico/lang/*.json, con la clave
 * voltaje_jurasico.ponder.escena.text_N (las escribe herramientas/datos_jurasico.py leyendo este archivo).
 */
public class JurasicoPonderScenes {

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

    private static void particulas(CreateSceneBuilder scene, Vec3 donde, ParticleOptions tipo, float cuantas, int ticks) {
        scene.effects().emitParticles(donde, scene.effects().simpleParticleEmitter(tipo, new Vec3(0, 0.06, 0)), cuantas, ticks);
    }

    private static ElementLink<EntityElement> dino(CreateSceneBuilder scene, Especie e, Vec3 donde, float giro, Consumer<DinoEntity> como) {
        return scene.world().createEntity(w -> {
            DinoEntity d = JurasicoRegistro.DINOS.get(e).get().create(w);
            d.setNoAi(true);
            d.setNoGravity(true);
            como.accept(d);
            d.setPos(donde);
            d.setYRot(giro);
            d.setOldPosAndRot();
            d.yRotO = d.yBodyRot = d.yBodyRotO = d.yHeadRot = d.yHeadRotO = giro;
            return d;
        });
    }

    private static void cambiar(CreateSceneBuilder scene, ElementLink<EntityElement> quien, Consumer<DinoEntity> como) {
        scene.world().modifyEntity(quien, e -> {
            if (e instanceof DinoEntity d)
                como.accept(d);
        });
    }

    private static void encender(CreateSceneBuilder scene, BlockPos p, boolean si) {
        scene.world().modifyBlock(p, st -> st.setValue(MaquinaGranjaBlock.ACTIVA, si), false);
    }

    /** Del fósil a la cría. */
    public static void laboratorio(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("laboratorio_dinos", "Del fósil al huevo");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.85f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        BlockPos lim = util.grid().at(5, 1, 1), sec = util.grid().at(2, 1, 1), inc = util.grid().at(3, 1, 5);
        scene.idle(10);
        scene.world().showSection(util.select().position(lim), Direction.DOWN);
        scene.idle(15);
        clic(scene, util.vector().topOf(lim), JurasicoItems.FOSIL.asStack());
        encender(scene, lim, true);
        for (int i = 0; i < 9; i++) {
            float k = i / 9f;
            scene.world().modifyBlockEntity(lim, LimpiadoraBlockEntity.class, be -> be.demo(JurasicoItems.FOSIL.asStack(), k));
            if (i == 0)
                texto(scene, "La Limpiadora de fósiles saca el ADN de los fósiles y del ámbar. Necesita energía", util.vector().topOf(lim), true);
            else
                scene.idle(6);
        }
        encender(scene, lim, false);
        scene.world().modifyBlockEntity(lim, LimpiadoraBlockEntity.class, be -> be.demo(ItemStack.EMPTY, 0));
        scene.world().showSection(util.select().position(sec), Direction.DOWN);
        scene.idle(15);
        clic(scene, util.vector().topOf(sec).add(0, 0.5, 0), AdnDinoItem.de(Especie.RAPTOR, 30));
        encender(scene, sec, true);
        scene.world().modifyBlockEntity(sec, SecuenciadorBlockEntity.class, be -> be.demo(Especie.RAPTOR, 35));
        texto(scene, "El Secuenciador junta muestras de una misma especie hasta completar el genoma", util.vector().topOf(sec), true);
        clic(scene, util.vector().topOf(sec).add(0, 0.5, 0), new ItemStack(com.voltaje.VoltajeItems.JERINGUILLA.get()));
        scene.world().modifyBlockEntity(sec, SecuenciadorBlockEntity.class, be -> be.demo(Especie.RAPTOR, 70));
        texto(scene, "Lo que falta, hasta un 40 %, se rellena con muestras de otros animales, sacadas con una Jeringuilla", util.vector().topOf(sec), false);
        scene.world().modifyBlockEntity(sec, SecuenciadorBlockEntity.class, be -> be.demo(Especie.RAPTOR, 100));
        clic(scene, util.vector().topOf(sec).add(0, 0.5, 0), new ItemStack(Items.EGG));
        texto(scene, "Al 100 %, pon un huevo de gallina, de tortuga o de olfateador y sale el del dinosaurio", util.vector().topOf(sec), true);
        encender(scene, sec, false);
        scene.world().showSection(util.select().fromTo(2, 1, 4, 4, 3, 6), Direction.DOWN);
        scene.idle(20);
        clic(scene, util.vector().topOf(inc).add(0, 2, 0), HuevoItem.de(Especie.RAPTOR, 0));
        encender(scene, inc, true);
        scene.world().modifyBlockEntity(inc, IncubadoraBlockEntity.class, be -> {
            be.demo(0, HuevoItem.de(Especie.RAPTOR, 0), 0.8f);
            be.demo(1, HuevoItem.de(Especie.TRICERATOPS, 1), 0.5f);
            be.demo(2, HuevoItem.de(Especie.RAPTOR, 2), 0.95f);
        });
        texto(scene, "La Incubadora calienta hasta tres huevos a la vez. A los cuatro minutos, nacen", util.vector().topOf(inc).add(0, 1, 0), true);
        particulas(scene, util.vector().centerOf(1, 1, 3), ParticleTypes.HEART, 0.4f, 20);
        scene.world().modifyBlockEntity(inc, IncubadoraBlockEntity.class, be -> be.demo(2, ItemStack.EMPTY, 0));
        dino(scene, Especie.RAPTOR, util.vector().topOf(1, 0, 3), 150, d -> d.ponerCrecido(12));
        texto(scene, "La cría es tuya. Dale de comer, y crecerá", util.vector().centerOf(1, 1, 3), true);
        scene.markAsFinished();
    }

    /** Las vallas, la puerta y el comedero. */
    public static void recinto(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("recinto", "Vallas que no se pueden quedar sin corriente");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.5f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        var cables = util.select().fromTo(2, 1, 2, 8, 5, 2);
        var valla = util.select().fromTo(1, 1, 2, 9, 5, 2);
        scene.world().showSection(util.select().fromTo(9, 1, 2, 9, 5, 2), Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(util.select().fromTo(1, 1, 2, 1, 5, 2), Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(cables, Direction.EAST);
        texto(scene, "Pon Postes de contención en línea, a nueve bloques como mucho: los cables se tienden solos", util.vector().centerOf(5, 4, 2), true);
        ElementLink<EntityElement> d = dino(scene, Especie.TREX, util.vector().topOf(5, 0, 7), 180, x -> x.ponerCrecido(100));
        scene.idle(20);
        texto(scene, "Con corriente, ningún dinosaurio se atreve a tocarlos. La corriente pasa de un poste a otro", util.vector().centerOf(1, 5, 2), true);
        scene.world().modifyBlocks(valla, st -> st.hasProperty(CableVallaBlock.VIVA) ? st.setValue(CableVallaBlock.VIVA, false) : st, false);
        texto(scene, "Sin corriente, uno grande acabará por tirarlos, y suena la alarma", util.vector().centerOf(1, 5, 2), true);
        cambiar(scene, d, x -> x.handleEntityEvent(DinoEntity.ESPECIAL));
        particulas(scene, util.vector().centerOf(5, 3, 2), ParticleTypes.ELECTRIC_SPARK, 8, 10);
        scene.world().setBlocks(cables, Blocks.AIR.defaultBlockState(), true);
        scene.idle(70);
        clic(scene, util.vector().centerOf(1, 3, 2), new ItemStack(Items.CHAIN));
        scene.world().restoreBlocks(valla);
        texto(scene, "Para arreglar un tramo roto, clic derecho en el poste con cable de cobre o una cadena", util.vector().centerOf(1, 3, 2), true);
        scene.world().modifyEntity(d, net.minecraft.world.entity.Entity::discard);
        scene.world().hideSection(valla, Direction.UP);
        scene.idle(20);
        scene.world().showSection(util.select().fromTo(2, 1, 8, 9, 9, 8), Direction.DOWN);
        scene.idle(25);
        BlockPos puerta = util.grid().at(9, 1, 8);
        scene.world().modifyBlockEntity(puerta, PuertaParqueBlockEntity.class, be -> be.demo(true));
        texto(scene, "La Puerta del parque se abre con clic derecho o con redstone. Necesita energía para moverse", util.vector().centerOf(5, 5, 8), true);
        scene.world().showSection(util.select().position(3, 1, 4), Direction.DOWN);
        scene.idle(15);
        dino(scene, Especie.TRICERATOPS, util.vector().topOf(6, 0, 4), 90, x -> x.ponerCrecido(100));
        texto(scene, "Llena el Comedero: vienen solos cuando tienen hambre", util.vector().topOf(3, 1, 4), true);
        scene.markAsFinished();
    }

    /** Dormirlo, darle de comer, ponerle la silla y montarlo. */
    public static void domar(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("domar_dinos", "Domar y montar uno salvaje");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.8f);
        scene.world().showSection(util.select().everywhere(), Direction.UP);
        scene.idle(15);
        Vec3 en = util.vector().topOf(3, 0, 3), cima = en.add(0, 3, 0);
        ElementLink<EntityElement> d = dino(scene, Especie.TRICERATOPS, en, 125, x -> x.ponerCrecido(100));
        scene.idle(15);
        scene.overlay().showControls(cima, Pointing.DOWN, 50).rightClick().withItem(JurasicoItems.RIFLE.asStack());
        texto(scene, "El Rifle de dardos los duerme. Cuanto más grande, más dardos hacen falta: de 2 a 9", cima, true);
        cambiar(scene, d, x -> x.dormir(20_000));
        scene.idle(25);
        clic(scene, cima, new ItemStack(Items.HAY_BLOCK));
        particulas(scene, en.add(0, 1.5, 0), ParticleTypes.HEART, 0.5f, 30);
        texto(scene, "Mientras duerme, dale lo que le gusta hasta que se fíe de ti", en.add(0, 1.5, 0), true);
        cambiar(scene, d, DinoEntity::despertar);
        scene.idle(25);
        clic(scene, cima, JurasicoItems.SILLA.asStack());
        cambiar(scene, d, x -> x.ponerSilla(true));
        texto(scene, "Con una Silla te puedes montar en cualquier adulto que sea tuyo", cima, true);
        cambiar(scene, d, x -> x.handleEntityEvent(DinoEntity.ESPECIAL));
        texto(scene, "Clic izquierdo para morder, y espacio para su poder especial", cima, true);
        clic(scene, cima, new ItemStack(com.voltaje.VoltajeItems.SILBATO.get()));
        texto(scene, "Clic derecho agachado abre su ficha: libre, que te siga o quieto. El Silbato también los llama", cima, true);
        scene.markAsFinished();
    }
}
