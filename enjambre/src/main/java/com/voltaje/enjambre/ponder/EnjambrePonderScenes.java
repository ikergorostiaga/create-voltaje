package com.voltaje.enjambre.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.client.EfectosCliente;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Materia;
import com.voltaje.enjambre.ser.NubeEntity;
import com.voltaje.enjambre.ser.ReplicaEntity;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Enjambre. Cada texto tiene su traducción en assets/voltaje_enjambre/lang/*.json, con la clave
 * voltaje_enjambre.ponder.escena.text_N (las escribe herramientas/datos_enjambre.py leyendo este archivo).
 */
public class EnjambrePonderScenes {

    private static void texto(CreateSceneBuilder scene, String text, Vec3 donde, boolean clave) {
        var t = scene.overlay().showText(90).text(text).placeNearTarget().pointAt(donde);
        if (clave)
            t.attachKeyFrame();
        scene.idle(100);
    }

    private static void girar(LivingEntity c, float g) {
        c.setYRot(g);
        c.yRotO = c.yBodyRot = c.yBodyRotO = c.yHeadRot = c.yHeadRotO = g;
    }

    private static ElementLink<EntityElement> alien(CreateSceneBuilder scene, Vec3 donde, float giro, boolean formado) {
        return scene.world().createEntity(l -> {
            ReplicaEntity e = new ReplicaEntity(EnjambreRegistro.REPLICA.get(), l);
            e.setNoGravity(true);
            e.setPos(donde);
            e.setOldPosAndRot();
            girar(e, giro);
            e.cuerpo.forma = formado ? Cuerpo.FORMAR : 0;
            return e;
        });
    }

    private static void con(CreateSceneBuilder scene, ElementLink<EntityElement> q, java.util.function.Consumer<ReplicaEntity> que) {
        scene.world().modifyEntity(q, e -> que.accept((ReplicaEntity) e));
    }

    /** La cápsula, la semilla y el cuerpo que se junta. */
    public static void despertar(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("despertar", "Ser un enjambre");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(25);
        Vec3 capsula = util.vector().of(3.5, 2.2, 4.5), cuerpo = util.vector().of(2.5, 2.4, 1.5);
        texto(scene, "Si al empezar un mundo eliges ser el alien, llegas en esta cápsula. Guarda masa: cógela con la mano vacía", capsula, true);
        texto(scene, "Si le das energía con un cable, fabrica más masa ella sola", capsula, false);
        scene.overlay().showControls(util.vector().of(2.5, 2.6, 1.5), Pointing.DOWN, 40).rightClick().withItem(EnjambreItems.SEMILLA.asStack());
        scene.idle(20);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(2.5, 1, 1.5), 180, false);
        scene.idle(75);
        texto(scene, "En un mundo ya empezado, mantén pulsada la Semilla de nanites y te conviertes. Úsala otra vez para volver a ser humano", cuerpo, true);
        con(scene, e, x -> x.cuerpo.masa = 15);
        for (int i = 0; i < 25; i++) {
            con(scene, e, x -> x.cuerpo.masa = 15);
            scene.idle(1);
        }
        texto(scene, "La masa es tu vida, tu comida y tu munición. Si te queda poca, encoges", cuerpo, true);
        con(scene, e, x -> x.cuerpo.masa = 400);
        texto(scene, "Y cuanta más tienes, más grande eres y más golpes aguantas", cuerpo, false);
        scene.markAsFinished();
    }

    private static void comer(CreateSceneBuilder scene, ElementLink<EntityElement> e, BlockPos q, BlockState st, Materia m, int ticks) {
        con(scene, e, x -> {
            x.cuerpo.blanco = q;
            x.cuerpo.cara = Direction.NORTH.get3DDataValue();
            x.cuerpo.avance = 0;
            x.cuerpo.total = ticks;
        });
        scene.idle(ticks);
        con(scene, e, x -> {
            x.cuerpo.blanco = null;
            x.cuerpo.masa += 25;
            x.cuerpo.vistas |= m.bit();
            EfectosCliente.comeEnEscena(x, q, st);
        });
        scene.world().setBlock(q, Blocks.AIR.defaultBlockState(), false);
        scene.idle(20);
    }

    /** Deshacer bloques y aprender de ellos. */
    public static void absorber(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("absorber", "Absorber y evolucionar");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(15);
        Vec3 cuerpo = util.vector().of(2.5, 2.2, 1.2);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(2.5, 1, 1.2), 0, true);
        con(scene, e, x -> x.cuerpo.masa = 60);
        scene.idle(20);
        BlockPos medio = util.grid().at(2, 2, 3), lado = util.grid().at(2, 1, 3);
        texto(scene, "Con la mano vacía, mantén la R mirando un bloque: las nanites lo cubren y lo deshacen", util.vector().centerOf(medio), true);
        comer(scene, e, medio, Blocks.IRON_BLOCK.defaultBlockState(), Materia.HIERRO, 60);
        texto(scene, "Cada bloque te da masa y una materia. Las materias se te notan en el cuerpo", cuerpo, true);
        comer(scene, e, lado, Blocks.GOLD_BLOCK.defaultBlockState(), Materia.ORO, 45);
        texto(scene, "También puedes absorber lo que lleves en la mano y lo que haya tirado en el suelo", cuerpo, false);
        texto(scene, "Con un toque a la C abres el árbol de evolución y gastas las materias en aprender", cuerpo, true);
        con(scene, e, x -> {
            x.cuerpo.niveles[Habilidad.DENSIDAD.ordinal()] = 3;
            x.cuerpo.niveles[Habilidad.PINCHOS.ordinal()] = 1;
            x.cuerpo.masa = 300;
        });
        texto(scene, "Hay modos para comerse de una vez un hueco de tres por tres, una veta, un árbol o un túnel. Se cambian manteniendo la C", cuerpo, true);
        scene.markAsFinished();
    }

    /** Los pinchos, el tentáculo y el martillo. */
    public static void ataques(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("ataques", "Atacar con el cuerpo");
        scene.configureBasePlate(0, 0, 9);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(15);
        Vec3 cuerpo = util.vector().of(4.5, 2.3, 1.5), malo = util.vector().of(4.5, 2, 6.5);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(4.5, 1, 1.5), 0, true);
        con(scene, e, x -> {
            x.cuerpo.masa = 120;
            x.cuerpo.niveles[Habilidad.FILO.ordinal()] = 2;
            x.cuerpo.niveles[Habilidad.PINCHOS.ordinal()] = 1;
        });
        ElementLink<EntityElement> z = scene.world().createEntity(l -> {
            var h = EntityType.HUSK.create(l);
            h.setNoGravity(true);
            h.setPos(malo.x, 1, malo.z);
            h.setOldPosAndRot();
            girar(h, 180);
            return h;
        });
        scene.idle(20);
        texto(scene, "Con la mano vacía, el botón derecho lanza el ataque que tengas puesto. Cada uno gasta un poco de masa", cuerpo, true);
        for (int i = 0; i < 5; i++) {
            double zz = 2.9 + i * 0.95;
            float t = 0.75f + 0.09f * i;
            con(scene, e, x -> EfectosCliente.enEscena(x, Red.PINCHO, new Vec3(4.5, 1, zz), t));
            scene.idle(2);
        }
        scene.world().modifyEntity(z, x -> x.hurtMarked = true);
        scene.idle(10);
        texto(scene, "Los pinchos salen del suelo en fila, hacia donde mires", malo, true);
        con(scene, e, x -> x.cuerpo.agarre = malo);
        scene.idle(12);
        for (int i = 0; i < 20; i++) {
            scene.world().modifyEntity(z, x -> {
                x.xo = x.xOld = x.getX();
                x.yo = x.yOld = x.getY();
                x.zo = x.zOld = x.getZ();
                x.setPos(x.getX(), 1.35, x.getZ() - 0.15);
            });
            con(scene, e, x -> x.cuerpo.agarre = x.cuerpo.agarre.subtract(0, 0, 0.15));
            scene.idle(1);
        }
        scene.world().modifyEntity(z, x -> x.setOldPosAndRot());
        texto(scene, "El tentáculo coge a un enemigo y te lo trae. Púlsalo otra vez para lanzarlo por los aires", util.vector().of(4.5, 2.4, 3.5), true);
        con(scene, e, x -> x.cuerpo.agarre = null);
        scene.world().modifyEntity(z, x -> {
            x.setPos(x.getX(), 1, x.getZ());
            x.setOldPosAndRot();
        });
        scene.idle(10);
        con(scene, e, x -> x.cuerpo.golpe = 1);
        scene.idle(Cuerpo.PEGA);
        con(scene, e, x -> EfectosCliente.enEscena(x, Red.MARTILLO, new Vec3(4.5, 1, 3.7), 3.4f));
        scene.idle(25);
        texto(scene, "El brazo martillo aplasta y empuja a todos los que haya alrededor", cuerpo, true);
        texto(scene, "Mantén la C para elegir el ataque en la rueda", cuerpo, false);
        scene.markAsFinished();
    }

    private static void andar(CreateSceneBuilder scene, ElementLink<EntityElement> e, double x, double z, int ticks) {
        for (int i = 0; i < ticks; i++) {
            scene.world().modifyEntity(e, q -> {
                q.setOldPosAndRot();
                q.setPos(q.getX() + x / ticks, q.getY(), q.getZ() + z / ticks);
            });
            scene.idle(1);
        }
        scene.world().modifyEntity(e, q -> q.setOldPosAndRot());
    }

    private static ElementLink<EntityElement> bicho(CreateSceneBuilder scene, EntityType<? extends LivingEntity> t, Vec3 donde, float giro) {
        return scene.world().createEntity(l -> {
            LivingEntity h = t.create(l);
            h.setNoGravity(true);
            h.setPos(donde);
            h.setOldPosAndRot();
            girar(h, giro);
            return h;
        });
    }

    /** La piel, el charco y las criaturas. */
    public static void formas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("formas", "Cambiar de forma");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        Vec3 cuerpo = util.vector().of(3.5, 2.3, 1.5), rendija = util.vector().of(3.5, 1.3, 4);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(3.5, 1, 1.5), 0, true);
        con(scene, e, x -> {
            x.cuerpo.masa = 120;
            x.cuerpo.niveles[Habilidad.PIEL.ordinal()] = 2;
        });
        scene.idle(20);
        con(scene, e, x -> {
            x.cuerpo.piel = Materia.OBSIDIANA.ordinal();
            x.cuerpo.muda = 0;
        });
        texto(scene, "Con Piel adaptable te cubres de una materia: abre la evolución y haz clic en ella", cuerpo, true);
        con(scene, e, x -> {
            x.cuerpo.pielAntes = x.cuerpo.piel;
            x.cuerpo.piel = Materia.FUEGO.ordinal();
            x.cuerpo.muda = 0;
        });
        texto(scene, "Cada una hace algo: la obsidiana aguanta las explosiones, la de slime las caídas y la de fuego quema a quien te pega", cuerpo, false);
        con(scene, e, x -> {
            x.cuerpo.pielAntes = x.cuerpo.piel;
            x.cuerpo.piel = -1;
            x.cuerpo.muda = 0;
            x.cuerpo.liquido = true;
        });
        scene.idle(15);
        texto(scene, "Agáchate dos veces seguidas y te vuelves líquido. Así cabes por media rendija", util.vector().of(3.5, 1.2, 1.5), true);
        andar(scene, e, 0, 4, 40);
        texto(scene, "También subes por las paredes. Y con el segundo nivel te cuelas por puertas, vallas y rejas", rendija, false);
        con(scene, e, x -> x.cuerpo.liquido = false);
        ElementLink<EntityElement> g = bicho(scene, EntityType.BLAZE, util.vector().of(5.5, 1, 1.5), 0);
        scene.idle(20);
        texto(scene, "Con Copiar criaturas, mantén la R mirando a un animal o a un monstruo y aprendes a ser como él", util.vector().of(5.5, 2.2, 1.5), true);
        scene.world().modifyEntity(g, x -> x.discard());
        con(scene, e, x -> {
            x.cuerpo.criatura = "minecraft:blaze";
            x.cuerpo.cambia = 0;
        });
        scene.idle(20);
        texto(scene, "Mantén la C y elige en cuál convertirte. Vuelas, trepas o nadas como ella, y el botón derecho hace lo suyo", util.vector().of(3.5, 2.2, 5.5), true);
        scene.markAsFinished();
    }

    /** La nube que come sola y el cuerpo que se rehace. */
    public static void nube(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("nube", "La nube y el segundo núcleo");
        scene.configureBasePlate(0, 0, 9);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(15);
        Vec3 cuerpo = util.vector().of(2.5, 2.3, 2.5), malo = util.vector().of(6.5, 2, 6.5);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(2.5, 1, 2.5), -45, true);
        con(scene, e, x -> x.cuerpo.masa = 120);
        ElementLink<EntityElement> z = bicho(scene, EntityType.HUSK, util.vector().of(6.5, 1, 6.5), 135);
        scene.idle(20);
        ElementLink<EntityElement> n = scene.world().createEntity(l -> {
            NubeEntity x = new NubeEntity(EnjambreRegistro.NUBE.get(), l);
            x.setPos(2.5, 2, 2.5);
            x.setOldPosAndRot();
            return x;
        });
        for (int i = 1; i <= 24; i++) {
            double k = i / 24.0;
            scene.world().modifyEntity(n, x -> ((NubeEntity) x).escena(NubeEntity.IR, 0, new Vec3(2.5 + 4 * k, 1.9 - 0.9 * k * k + Math.sin(k * Math.PI) * 1.2, 2.5 + 4 * k)));
            scene.idle(1);
        }
        scene.world().modifyEntity(n, x -> ((NubeEntity) x).escena(NubeEntity.COMER, 0, new Vec3(6.5, 1, 6.5)));
        texto(scene, "La nube de nanites sale de tu cuerpo, va sola a por el enemigo y se lo come", malo, true);
        scene.world().modifyEntity(z, x -> x.discard());
        scene.idle(10);
        for (int i = 1; i <= 30; i++) {
            double k = i / 30.0;
            scene.world().modifyEntity(n, x -> ((NubeEntity) x).escena(NubeEntity.VOLVER, 30, new Vec3(6.5 - 4 * k, 1.2 + 0.6 * k + Math.sin(k * Math.PI) * 0.8, 6.5 - 4 * k)));
            scene.idle(1);
        }
        scene.world().modifyEntity(n, x -> x.discard());
        con(scene, e, x -> x.cuerpo.masa = 170);
        texto(scene, "Luego vuelve con su masa. Mejorada, salta de un enemigo a otro", cuerpo, false);
        texto(scene, "Con Segundo núcleo, lo que te sobra por encima del 60% de la barra se guarda aparte", cuerpo, true);
        con(scene, e, x -> {
            EfectosCliente.enEscena(x, Red.REVIENTA, x.position().add(0, 0.9, 0), 90);
            x.cuerpo.nucleo = 110;
        });
        scene.idle(15);
        texto(scene, "Si te destrozan, no mueres: queda el núcleo, puedes moverte y el cuerpo se rehace con esa reserva", util.vector().of(2.5, 1.5, 2.5), true);
        con(scene, e, x -> {
            x.cuerpo.nucleo = 0;
            x.cuerpo.forma = Cuerpo.FORMAR / 4;
            x.cuerpo.masa = 60;
        });
        scene.idle(60);
        scene.markAsFinished();
    }
}
