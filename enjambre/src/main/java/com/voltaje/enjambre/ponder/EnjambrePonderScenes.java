package com.voltaje.enjambre.ponder;

import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.base.DefensaBlockEntity;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.base.TronoBlockEntity;
import com.voltaje.enjambre.colmena.CorazonBlock;
import com.voltaje.enjambre.colmena.RivalEntity;
import com.voltaje.enjambre.nido.AndanteEntity;
import com.voltaje.enjambre.nido.Plano;
import com.voltaje.enjambre.ser.HijaEntity;
import com.voltaje.enjambre.base.EstomagoBlockEntity;
import com.voltaje.enjambre.base.HormigueroBlockEntity;
import com.voltaje.enjambre.base.MuroBlock;
import com.voltaje.enjambre.base.PuertaBlock;
import com.voltaje.enjambre.base.Rastro;
import net.minecraft.core.particles.ParticleTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.ExtractorBlockEntity;
import com.voltaje.enjambre.base.FabricaBlockEntity;
import com.voltaje.enjambre.base.ManantialBlockEntity;
import com.voltaje.enjambre.base.Mineral;
import com.voltaje.enjambre.base.Recetario;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.caza.CazadorEntity;
import com.voltaje.enjambre.client.EfectosCliente;
import com.voltaje.enjambre.colmena.CorazonBlockEntity;
import com.voltaje.enjambre.colmena.ReinaEntity;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.CriaEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

    private static ElementLink<EntityElement> cria(CreateSceneBuilder scene, double x, double z, float giro, int trabajo) {
        return scene.world().createEntity(l -> {
            CriaEntity e = new CriaEntity(EnjambreRegistro.CRIA.get(), l);
            e.setNoGravity(true);
            e.setPos(x, 1, z);
            e.setOldPosAndRot();
            girar(e, giro);
            e.escena(trabajo, false, null, ItemStack.EMPTY);
            return e;
        });
    }

    private static void cria(CreateSceneBuilder scene, ElementLink<EntityElement> q, java.util.function.Consumer<CriaEntity> que) {
        scene.world().modifyEntity(q, e -> que.accept((CriaEntity) e));
    }

    /** Las crías y sus trabajos. */
    public static void crias(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("crias", "Las crías");
        scene.configureBasePlate(0, 0, 7);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        Vec3 cuerpo = util.vector().of(4.8, 2.3, 0.9);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(4.8, 1, 0.9), 25, true);
        con(scene, e, x -> x.cuerpo.masa = 160);
        scene.idle(25);
        ElementLink<EntityElement> a = cria(scene, 2.4, 2.4, 0, CriaEntity.SEGUIR), b = cria(scene, 3.6, 2.2, 0, CriaEntity.SEGUIR), c = cria(scene, 5.4, 2.6, 0, CriaEntity.SEGUIR);
        for (int i = 0; i < 3; i++) {
            double x0 = 2.4 + 1.4 * i;
            con(scene, e, x -> EfectosCliente.enEscena(x, Red.SALPICA, new Vec3(x0, 1, 2.4), 0.5f));
        }
        con(scene, e, x -> x.cuerpo.masa = 110);
        texto(scene, "Cuando aprendes a tener crías, las sacas de tu propia masa: mantén la C y elige Crías", cuerpo, true);
        texto(scene, "Te siguen y te defienden. En esa misma pantalla le das un trabajo a cada una, o el mismo a todas", util.vector().of(3.6, 1.5, 2.2), false);
        BlockPos veta = util.grid().at(5, 1, 5);
        cria(scene, c, x -> x.escena(CriaEntity.MINAR, false, null, ItemStack.EMPTY));
        cria(scene, c, x -> girar(x, 0));
        andar(scene, c, 0, 1.5, 20);
        cria(scene, c, x -> x.escena(CriaEntity.MINAR, false, veta, ItemStack.EMPTY));
        texto(scene, "Minar: buscan mineral por los alrededores, se lo comen y te traen la masa y las materias", util.vector().centerOf(veta), true);
        scene.world().setBlock(veta, Blocks.AIR.defaultBlockState(), true);
        cria(scene, c, x -> x.escena(CriaEntity.MINAR, false, null, ItemStack.EMPTY));
        ElementLink<EntityElement> cosa = scene.world().createItemEntity(util.vector().of(1.5, 1.2, 5.3), Vec3.ZERO, new ItemStack(Items.DIAMOND));
        cria(scene, a, x -> girar(x, 20));
        cria(scene, a, x -> x.escena(CriaEntity.RECOGER, false, null, ItemStack.EMPTY));
        andar(scene, a, -0.9, 2.7, 30);
        scene.world().modifyEntity(cosa, x -> x.discard());
        cria(scene, a, x -> {
            x.escena(CriaEntity.RECOGER, false, null, new ItemStack(Items.DIAMOND));
            girar(x, 205);
        });
        andar(scene, a, 1.2, -2.9, 30);
        texto(scene, "Recoger: te traen todo lo que haya tirado por el suelo", util.vector().of(2.7, 1.5, 2.1), true);
        ElementLink<EntityElement> z = bicho(scene, EntityType.HUSK, util.vector().of(3.5, 1, 5.5), 180);
        scene.idle(15);
        cria(scene, b, x -> x.escena(CriaEntity.LUCHAR, true, null, ItemStack.EMPTY));
        andar(scene, b, -0.1, 2.3, 12);
        cria(scene, b, x -> x.escena(CriaEntity.LUCHAR, false, null, ItemStack.EMPTY));
        scene.world().modifyEntity(z, x -> ((LivingEntity) x).hurtTime = 10);
        texto(scene, "Luchar: van a por los monstruos. Si algo les corta el paso, se deshacen en una nube y lo atraviesan", util.vector().of(3.5, 2, 5.5), true);
        scene.world().modifyEntity(z, x -> x.discard());
        texto(scene, "Y si las mandas adentro, recuperas casi toda su masa", cuerpo, false);
        scene.markAsFinished();
    }

    private static void nivel(CreateSceneBuilder scene, BlockPos q, int n, float masa) {
        scene.world().modifyBlockEntity(q, NidoBlockEntity.class, be -> {
            be.nivel = n;
            be.masa = masa;
        });
    }

    /** El nido: masa con energía, refinar, defender y crecer. */
    public static void nido(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("nido", "El nido");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.8f);
        BlockPos q = util.grid().at(4, 1, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().position(q), Direction.DOWN);
        scene.idle(60);
        Vec3 centro = util.vector().of(4.5, 2.2, 5.5);
        texto(scene, "El nido es tu casa. Haz clic en él una vez y será tuyo", centro, true);
        scene.world().showSection(util.select().fromTo(5, 1, 5, 8, 1, 5), Direction.WEST);
        scene.idle(20);
        nivel(scene, q, 1, 190);
        texto(scene, "Con la energía de un cable fabrica masa, y te recarga cuando estás cerca", util.vector().of(6.5, 1.5, 5.5), true);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(1.6, 1, 7.4), -124, true);
        con(scene, e, x -> x.cuerpo.masa = 30);
        scene.idle(25);
        for (int i = 0; i < 4; i++) {
            float m = 60 + 40 * i;
            con(scene, e, x -> {
                EfectosCliente.enEscena(x, Red.TRAGA, new Vec3(4.5, 2.2, 5.5), 0.5f);
                x.cuerpo.masa = m;
            });
            scene.idle(12);
        }
        scene.overlay().showControls(util.vector().of(4.5, 3.4, 5.5), Pointing.DOWN, 50).withItem(new ItemStack(Items.RAW_IRON));
        scene.world().modifyBlockEntity(q, NidoBlockEntity.class, be -> {
            be.entra.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 8));
            be.avance = 1;
        });
        texto(scene, "Refina mineral: de cada uno saca dos lingotes, y tres cuando ha crecido. Se le puede meter y sacar con tubos", centro, true);
        scene.world().modifyBlockEntity(q, NidoBlockEntity.class, be -> {
            be.entra.setStackInSlot(0, ItemStack.EMPTY);
            be.avance = 0;
        });
        nivel(scene, q, 2, 200);
        scene.world().showSection(util.select().layer(1).substract(util.select().fromTo(4, 1, 5, 8, 1, 5)), Direction.UP);
        scene.idle(50);
        ElementLink<EntityElement> z = bicho(scene, EntityType.HUSK, util.vector().of(6.5, 1, 2.5), 90);
        scene.idle(15);
        con(scene, e, x -> EfectosCliente.enEscena(x, Red.PINCHO, new Vec3(6.5, 1, 2.5), 1.3f));
        scene.world().modifyEntity(z, x -> ((LivingEntity) x).hurtTime = 10);
        texto(scene, "Ábrelo para hacerlo crecer. Con el segundo nivel se defiende con pinchos, y vuelves aquí si mueres", util.vector().of(6.5, 2, 2.5), true);
        scene.world().modifyEntity(z, x -> x.discard());
        nivel(scene, q, 3, 700);
        scene.idle(60);
        texto(scene, "Y completo nota dónde se esconde la otra colmena", util.vector().of(4.5, 5, 5.5), true);
        scene.markAsFinished();
    }

    /** Lo cambia en un edificio de la escena. */
    private static void edificio(CreateSceneBuilder scene, BlockPos q, java.util.function.Consumer<EdificioBlockEntity> que) {
        scene.world().modifyBlockEntity(q, EdificioBlockEntity.class, que);
    }

    private static long[] camino(BlockPos... q) {
        return java.util.Arrays.stream(q).mapToLong(BlockPos::asLong).toArray();
    }

    /** La base: el manto que une, los edificios que crecen, el extractor y el manantial. */
    public static void base(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("base", "Una base viva");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.8f);
        BlockPos casa = util.grid().at(6, 1, 6), mina = util.grid().at(2, 1, 6), fuente = util.grid().at(6, 1, 2), tanque = util.grid().at(7, 1, 2);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        nivel(scene, casa, 1, 160);
        scene.world().showSection(util.select().position(casa), Direction.DOWN);
        scene.idle(55);
        scene.world().showSection(util.select().fromTo(5, 1, 5, 7, 1, 7).substract(util.select().position(casa)), Direction.UP);
        scene.idle(12);
        scene.world().showSection(util.select().fromTo(4, 1, 4, 8, 1, 8).substract(util.select().fromTo(5, 1, 5, 7, 1, 7)), Direction.UP);
        texto(scene, "El nido extiende su manto por el suelo. Lo que plantes encima queda unido, sin cables ni tuberías", util.vector().topOf(4, 0, 5), true);
        scene.overlay().showControls(util.vector().of(3.5, 1.2, 6.5), Pointing.DOWN, 60).rightClick().withItem(EnjambreItems.NANITES.asStack());
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(1, 1, 5, 3, 1, 7).substract(util.select().position(mina)), Direction.EAST);
        texto(scene, "Para llevarlo más lejos, haz clic derecho con Nanites en el borde", util.vector().topOf(2, 0, 6), false);
        edificio(scene, mina, e -> {
            e.crecido = 0;
            e.camino = camino(mina, mina.east(), mina.east(2), mina.east(3), casa);
            ((ExtractorBlockEntity) e).mineral = ((ExtractorBlockEntity) e).ahora = Mineral.HIERRO;
        });
        scene.world().showSection(util.select().position(mina), Direction.DOWN);
        texto(scene, "Los edificios se compran en el nido, en la pestaña Edificios. Plántalo en el manto y crece solo", util.vector().of(2.5, 2.5, 6.5), true);
        scene.idle(30);
        edificio(scene, mina, e -> e.trabaja = true);
        for (int i = 0; i < 3; i++) {
            edificio(scene, mina, e -> e.llega(Mineral.HIERRO.color, true));
            scene.idle(14);
        }
        for (int i = 0; i < 6; i++) {
            scene.idle(1);
            edificio(scene, mina, e -> e.llega(Mineral.HIERRO.color, true));
        }
        texto(scene, "El extractor baja su raíz y trae el mineral que elijas. Llega al nido por la vena", util.vector().of(2.5, 2, 6.5), true);
        scene.world().modifyBlockEntity(casa, NidoBlockEntity.class, be -> {
            be.entra.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 8));
            be.avance = 1;
        });
        texto(scene, "El nido lo refina y lo guarda en su despensa. Todo gasta la energía del nido", util.vector().of(6.5, 2.2, 6.5), false);
        scene.world().modifyBlockEntity(casa, NidoBlockEntity.class, be -> {
            be.entra.setStackInSlot(0, ItemStack.EMPTY);
            be.avance = 0;
        });
        edificio(scene, fuente, e -> {
            e.crecido = 0;
            e.camino = camino(fuente, fuente.south(), fuente.south(2), fuente.south(3), casa);
            ((ManantialBlockEntity) e).tanque.setFluid(FluidStack.EMPTY);
        });
        scene.world().showSection(util.select().fromTo(5, 1, 1, 6, 1, 3), Direction.DOWN);
        scene.world().showSection(util.select().position(tanque), Direction.WEST);
        scene.idle(100);
        edificio(scene, fuente, e -> {
            e.trabaja = true;
            ((ManantialBlockEntity) e).tanque.setFluid(new FluidStack(Fluids.WATER, 14_000));
        });
        scene.idle(15);
        scene.world().modifyBlockEntity(tanque, FluidTankBlockEntity.class, be -> be.getTankInventory().setFluid(new FluidStack(Fluids.WATER, 7_000)));
        texto(scene, "El manantial saca agua, lava o petróleo, y llena los tanques y tuberías que toque", util.vector().of(6.5, 2, 2.5), true);
        scene.markAsFinished();
    }

    private static void chispas(CreateSceneBuilder scene, Vec3 donde, int cuantas) {
        scene.effects().emitParticles(donde, scene.effects().simpleParticleEmitter(ParticleTypes.CRIT, new Vec3(0, 0.15, 0)), cuantas, 2);
    }

    /** El estómago y las filas de hormigas. */
    public static void hormigas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hormigas", "El estómago y el hormiguero");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.8f);
        BlockPos casa = util.grid().at(7, 1, 7), tripa = util.grid().at(3, 1, 7), nido = util.grid().at(7, 1, 3), de = util.grid().at(1, 1, 4), a = util.grid().at(5, 1, 0);
        edificio(scene, tripa, e -> {
            e.crecido = EdificioBlockEntity.CRECER;
            e.camino = camino(tripa, tripa.east(), tripa.east(2), tripa.east(3), casa);
        });
        edificio(scene, nido, e -> {
            e.crecido = EdificioBlockEntity.CRECER;
            e.camino = camino(nido, nido.south(), nido.south(2), nido.south(3), casa);
        });
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(2, 1, 6, 8, 2, 8), Direction.DOWN);
        scene.idle(25);
        Vec3 boca = util.vector().of(3.5, 2.5, 7.5);
        for (ItemStack s : new ItemStack[] { new ItemStack(Items.ROTTEN_FLESH), new ItemStack(Items.COBBLESTONE), new ItemStack(Items.IRON_INGOT) }) {
            ElementLink<EntityElement> cosa = scene.world().createItemEntity(boca.add(0, 1.6, 0), Vec3.ZERO, s);
            scene.idle(9);
            scene.world().modifyEntity(cosa, net.minecraft.world.entity.Entity::discard);
            edificio(scene, tripa, e -> {
                ((EstomagoBlockEntity) e).entra.setStackInSlot(0, s);
                ((EstomagoBlockEntity) e).mordiscos++;
                e.trabaja = true;
            });
            scene.idle(12);
        }
        texto(scene, "El estómago se come lo que caiga cerca: da masa y energía al nido, y las materias te las guarda a ti", boca, true);
        edificio(scene, tripa, e -> e.llega(0xA8FF60, true));
        texto(scene, "También puedes llenarlo con tubos. Y si un monstruo se arrima, le pega un mordisco", boca, false);
        edificio(scene, tripa, e -> {
            ((EstomagoBlockEntity) e).entra.setStackInSlot(0, ItemStack.EMPTY);
            e.trabaja = false;
        });
        scene.world().showSection(util.select().fromTo(6, 1, 2, 8, 2, 5), Direction.DOWN);
        scene.idle(8);
        scene.world().showSection(util.select().fromTo(0, 1, 0, 5, 3, 4), Direction.DOWN);
        scene.idle(20);
        texto(scene, "El hormiguero lleva cosas de un sitio a otro sin tubos", util.vector().of(7.5, 2.2, 3.5), true);
        scene.overlay().showControls(util.vector().topOf(de), Pointing.DOWN, 60).rightClick().withItem(EnjambreItems.FEROMONA.asStack());
        texto(scene, "Con la Feromona, haz clic derecho en el cofre de donde cogen las cosas...", util.vector().topOf(de), false);
        scene.overlay().showControls(util.vector().topOf(a), Pointing.DOWN, 60).rightClick().withItem(EnjambreItems.FEROMONA.asStack());
        texto(scene, "... y otro clic en el cofre o la máquina donde lo dejan", util.vector().topOf(a), false);
        edificio(scene, nido, e -> {
            HormigueroBlockEntity h = (HormigueroBlockEntity) e;
            h.nivel = 2;
            HormigueroBlockEntity.Ruta r = new HormigueroBlockEntity.Ruta(de, Direction.UP, a, Direction.UP);
            r.camino = Rastro.busca(h.getLevel(), de, a, nido, 16);
            h.rutas.add(r);
            h.trabaja = true;
            for (int i = 0; i < 9; i++) {
                HormigueroBlockEntity.Hormiga x = new HormigueroBlockEntity.Hormiga();
                x.ruta = r;
                x.sale = h.ticks + i * 2L * h.tarda(r) / 9;
                x.lleva = new ItemStack(i % 3 == 0 ? Items.RAW_COPPER : i % 3 == 1 ? Items.COAL : Items.RAW_GOLD);
                h.hormigas.add(x);
            }
        });
        scene.idle(60);
        texto(scene, "Ellas solas encuentran el camino: suben paredes y rodean lo que haya en medio", util.vector().of(3.5, 2.5, 2.5), true);
        texto(scene, "En su pantalla eliges qué lleva cada fila, la paras o le das la vuelta", util.vector().of(7.5, 2.2, 3.5), false);
        scene.markAsFinished();
    }

    /** Lo que protege la base: los muros que se curan, la puerta, el tentáculo y el escupidor. */
    public static void defensas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("defensas", "Defender la base");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.8f);
        BlockPos casa = util.grid().at(6, 1, 6), brazo = util.grid().at(3, 1, 5), tira = util.grid().at(6, 1, 3);
        for (BlockPos q : new BlockPos[] { brazo, tira })
            edificio(scene, q, e -> {
                e.crecido = EdificioBlockEntity.CRECER;
                e.camino = camino(q, casa);
            });
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(4, 1, 4, 8, 2, 8), Direction.DOWN);
        scene.idle(20);
        var muro = util.select().fromTo(0, 1, 1, 8, 3, 1);
        ElementLink<net.createmod.ponder.api.element.WorldSectionElement> pared = scene.world().showIndependentSection(muro, Direction.DOWN);
        scene.idle(25);
        texto(scene, "El muro vivo se compra en el nido. Ponlo donde quieras, cerca de él", util.vector().of(1.5, 2.5, 1), true);
        BlockPos[] rotos = { util.grid().at(1, 2, 1), util.grid().at(2, 2, 1), util.grid().at(1, 1, 1), util.grid().at(2, 3, 1), util.grid().at(0, 2, 1) };
        scene.effects().emitParticles(util.vector().of(1.5, 2.5, 0.5), scene.effects().simpleParticleEmitter(ParticleTypes.EXPLOSION, Vec3.ZERO), 3, 3);
        for (BlockPos q : rotos)
            scene.world().destroyBlock(q);
        scene.idle(35);
        for (int i = 0; i < 4; i++) {
            int b = i;
            for (BlockPos q : rotos)
                scene.world().setBlock(q, EnjambreBlocks.MURO.getDefaultState().setValue(MuroBlock.BROTE, b), i == 0);
            scene.idle(12);
        }
        texto(scene, "Si alguien lo rompe, el nido se acuerda y vuelve a crecer solo. Cada trozo gasta un poco de masa", util.vector().of(1.5, 2.5, 1), true);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(5, 1, -0.6), 0, true);
        scene.idle(10);
        var puerta = util.select().fromTo(4, 1, 1, 5, 2, 1);
        scene.world().modifyBlocks(puerta, st -> st.setValue(PuertaBlock.ABIERTA, true), false);
        scene.idle(14);
        andar(scene, e, 0, 3.4, 26);
        scene.idle(8);
        scene.world().modifyBlocks(puerta, st -> st.setValue(PuertaBlock.ABIERTA, false), false);
        texto(scene, "La puerta viva solo se abre para ti y para tus crías. Varias juntas hacen una puerta grande", util.vector().of(5, 2.5, 1), true);
        scene.overlay().showControls(util.vector().of(5, 2, 1), Pointing.RIGHT, 50).rightClick();
        texto(scene, "Con un clic derecho la dejas siempre abierta, o cerrada para todos", util.vector().of(5, 2.5, 1), false);
        scene.world().hideIndependentSection(pared, Direction.UP);
        andar(scene, e, 3.1, 1.2, 20);
        scene.world().showSection(util.select().fromTo(2, 1, 2, 7, 3, 3).add(util.select().fromTo(2, 1, 4, 3, 3, 6)), Direction.DOWN);
        scene.idle(25);
        Vec3 sitio = util.vector().of(2.5, 1, 1.8);
        ElementLink<EntityElement> malo = bicho(scene, EntityType.HUSK, sitio, 0);
        scene.idle(15);
        edificio(scene, brazo, x -> {
            ((DefensaBlockEntity) x).apunta(sitio.add(0, 1, 0));
            ((DefensaBlockEntity) x).serie++;
            x.trabaja = true;
        });
        scene.idle(12);
        scene.world().modifyEntity(malo, x -> ((LivingEntity) x).hurtTime = ((LivingEntity) x).hurtDuration = 10);
        chispas(scene, sitio.add(0, 1, 0), 10);
        scene.idle(25);
        texto(scene, "El tentáculo sale del suelo y aplasta a los monstruos que se acerquen", util.vector().of(3.5, 2.5, 5.5), true);
        for (int i = 0; i < 2; i++) {
            edificio(scene, tira, x -> {
                ((DefensaBlockEntity) x).apunta(sitio.add(0, 1, 0));
                ((DefensaBlockEntity) x).serie++;
                x.trabaja = true;
            });
            scene.idle(13);
            scene.world().modifyEntity(malo, x -> ((LivingEntity) x).hurtTime = ((LivingEntity) x).hurtDuration = 10);
            chispas(scene, sitio.add(0, 1.2, 0), 8);
            scene.idle(22);
        }
        scene.world().modifyEntity(malo, net.minecraft.world.entity.Entity::discard);
        scene.effects().emitParticles(sitio.add(0, 0.8, 0), scene.effects().simpleParticleEmitter(ParticleTypes.POOF, new Vec3(0, 0.05, 0)), 8, 3);
        texto(scene, "El escupidor acierta desde lejos, y a quien le da lo deja lento. Pide un nido de nivel 2", util.vector().of(6.5, 2.5, 3.5), true);
        texto(scene, "En la pestaña Mapa del nido ves toda la base, y desde ahí mandas a cada edificio", util.vector().of(6.5, 2.6, 6.5), false);
        scene.markAsFinished();
    }

    private static void fabricando(CreateSceneBuilder scene, BlockPos q, Recetario.Modo modo, ItemStack sale, ItemStack... entra) {
        scene.world().modifyBlockEntity(q, FabricaBlockEntity.class, f -> {
            f.pasos.clear();
            f.pasos.add(new FabricaBlockEntity.Vista(sale, 1, modo));
            f.paso = f.avance = 0;
            f.tarda = 50;
            f.mesa.clear();
            f.mesa.add(sale);
            f.mesa.addAll(java.util.List.of(entra));
            f.trabaja = true;
        });
        scene.idle(50);
    }

    /** La fábrica viva: pedir, los pasos, los líquidos y lo que falta. */
    public static void fabrica(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fabrica", "La fábrica viva");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.8f);
        BlockPos q = util.grid().at(3, 1, 3), casa = util.grid().at(7, 1, 7);
        Vec3 mesa = util.vector().of(3.5, 2.2, 3.5);
        nivel(scene, casa, 2, 300);
        edificio(scene, q, e -> {
            e.crecido = 0;
            e.camino = camino(q, q.south(), q.south(2), q.south(3), q.south(4), q.south(4).east(), q.south(4).east(2), q.south(4).east(3), casa);
        });
        scene.world().showSection(util.select().layersFrom(0), Direction.UP);
        scene.idle(70);
        texto(scene, "La fábrica viva hace lo que le pidas con lo que haya en la despensa del nido", mesa, true);
        scene.overlay().showControls(util.vector().of(3.5, 4.2, 3.5), Pointing.DOWN, 50).rightClick();
        edificio(scene, q, e -> e.llega(0xFFFFFF, false));
        texto(scene, "Ábrela, busca el objeto y di cuántos. Ella sola saca los pasos: fundir, prensar, mezclar, montar", mesa, true);
        fabricando(scene, q, Recetario.Modo.HORNO, new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.RAW_GOLD));
        fabricando(scene, q, Recetario.Modo.PRENSA, AllItems.GOLDEN_SHEET.asStack(), new ItemStack(Items.GOLD_INGOT));
        fabricando(scene, q, Recetario.Modo.SERIE, AllItems.PRECISION_MECHANISM.asStack(), AllItems.GOLDEN_SHEET.asStack(), AllBlocks.COGWHEEL.asStack(), AllBlocks.LARGE_COGWHEEL.asStack(), new ItemStack(Items.IRON_NUGGET));
        edificio(scene, q, e -> e.llega(0xFFD84A, true));
        fabricando(scene, q, Recetario.Modo.MEZCLA, new ItemStack(AllItems.BRASS_INGOT.get(), 2), new ItemStack(Items.COPPER_INGOT), AllItems.ZINC_INGOT.asStack());
        edificio(scene, q, e -> e.trabaja = false);
        texto(scene, "También se sabe las recetas de Create. Si alguna pide agua o lava, planta un manantial cerca", mesa, true);
        scene.overlay().showControls(util.vector().of(3.5, 4.2, 3.5), Pointing.DOWN, 60).withItem(new ItemStack(Items.NETHER_STAR));
        texto(scene, "Si le falta algo, te dice en rojo qué y cuánto. Lo que hace lo guarda en el nido", mesa, true);
        fabricando(scene, q, Recetario.Modo.MESA, new ItemStack(Items.TORCH), new ItemStack(Items.COAL), new ItemStack(Items.STICK));
        edificio(scene, q, e -> e.trabaja = false);
        texto(scene, "Con Mantener, hace más cada vez que queden pocos", mesa, false);
        scene.markAsFinished();
    }

    private static ElementLink<EntityElement> cazador(CreateSceneBuilder scene, int tipo, double x, double z, float giro) {
        ElementLink<EntityElement> e = scene.world().createEntity(l -> {
            CazadorEntity c = new CazadorEntity(EnjambreRegistro.CAZADOR.get(), l);
            c.tipo(tipo);
            c.setNoGravity(true);
            c.setPos(x, 6, z);
            c.setOldPosAndRot();
            girar(c, giro);
            c.cae(true);
            return c;
        });
        return e;
    }

    /** Los cazadores, la red y el módulo. */
    public static void cazadores(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cazadores", "Los cazadores");
        scene.configureBasePlate(0, 0, 9);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(15);
        Vec3 cuerpo = util.vector().of(4.5, 2.3, 2);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(4.5, 1, 2), 0, true);
        con(scene, e, x -> {
            x.cuerpo.masa = 140;
            x.cuerpo.niveles[Habilidad.FILO.ordinal()] = 2;
        });
        scene.idle(25);
        texto(scene, "Cuanto más comes, más se te nota: es el ojo que sale junto a la masa. Bajo tierra se nota menos", cuerpo, true);
        ElementLink<EntityElement> r = cazador(scene, CazadorEntity.RIFLE, 2, 7, 205), k = cazador(scene, CazadorEntity.CAPITAN, 6.5, 6.5, 157);
        for (int i = 0; i < 20; i++) {
            for (var q : java.util.List.of(r, k))
                scene.world().modifyEntity(q, x -> {
                    x.yo = x.yOld = x.getY();
                    x.setPos(x.getX(), x.getY() - 0.25, x.getZ());
                });
            scene.idle(1);
        }
        for (var q : java.util.List.of(r, k))
            scene.world().modifyEntity(q, x -> {
                x.setOldPosAndRot();
                ((CazadorEntity) x).cae(false);
            });
        scene.idle(5);
        texto(scene, "Cuando se llena, los cazadores caen del cielo. Sus armas son eléctricas, y eso es lo que más nos duele", util.vector().of(6.5, 2.4, 6.5), true);
        scene.world().modifyEntity(r, x -> ((CazadorEntity) x).posa = new Vec3(4.5, 2, 2));
        scene.idle(CazadorEntity.CARGA + 8);
        scene.world().modifyEntity(r, x -> {
            CazadorEntity z = (CazadorEntity) x;
            TIRA[0] = z;
        });
        con(scene, e, x -> {
            if (TIRA[0] != null)
                EfectosCliente.disparaEnEscena(x, TIRA[0], x.position().add(0, 1, 0));
            TIRA[0] = null;
            x.hurtTime = 10;
            x.cuerpo.masa = 100;
        });
        scene.idle(12);
        texto(scene, "El del rifle avisa antes de disparar: se le enciende una línea. Ponte detrás de algo", util.vector().of(2, 2.4, 7), false);
        con(scene, e, x -> x.cuerpo.calambre = 110);
        texto(scene, "El capitán lanza una red que te deja clavado. Hecho un charco te escapas de ella", cuerpo, true);
        con(scene, e, x -> {
            x.cuerpo.calambre = 0;
            x.cuerpo.piel = Materia.COBRE.ordinal();
            x.cuerpo.muda = 0;
        });
        texto(scene, "La piel de cobre se lleva la electricidad al suelo. Y con la forma de un animal te pierden el rastro", cuerpo, true);
        scene.world().modifyEntity(k, x -> x.discard());
        scene.world().createItemEntity(util.vector().of(6.5, 1.3, 6.5), Vec3.ZERO, EnjambreItems.MODULO.asStack());
        scene.idle(10);
        texto(scene, "El capitán suelta su módulo de radio. Úsalo y borras tu rastro durante un día", util.vector().of(6.5, 1.5, 6.5), true);
        scene.markAsFinished();
    }

    /** El cazador que dispara, para pasarlo de un paso de la escena al siguiente. */
    private static final CazadorEntity[] TIRA = new CazadorEntity[1];

    /** La otra colmena, su reina y el titán. */
    public static void reina(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("reina", "La reina y el titán");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.62f);
        BlockPos q = util.grid().at(7, 2, 8);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(25);
        texto(scene, "La otra colmena está lejos. Tu nido completo te pone la marca. En el centro late su corazón", util.vector().of(7.5, 4, 8.5), true);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(2.2, 1, 6.5), -103, true);
        con(scene, e, x -> {
            x.cuerpo.masa = 300;
            x.cuerpo.niveles[Habilidad.FILO.ordinal()] = 3;
        });
        scene.idle(20);
        for (int i = 0; i < 55; i++) {
            int n = i + 1;
            scene.world().modifyBlockEntity(q, CorazonBlockEntity.class, be -> be.despierta = n);
            scene.idle(1);
        }
        scene.world().modifyBlockEntity(q, CorazonBlockEntity.class, be -> be.despierta = 0);
        ElementLink<EntityElement> r = scene.world().createEntity(l -> {
            ReinaEntity x = new ReinaEntity(EnjambreRegistro.REINA.get(), l);
            x.setNoGravity(true);
            x.setPos(6, 1, 5.6);
            x.setOldPosAndRot();
            x.setOnGround(true);
            girar(x, 115);
            return x;
        });
        scene.idle(20);
        texto(scene, "Si te acercas o lo golpeas, sale su reina. Ve lleno de masa: pega fuerte, salta y saca crías", util.vector().of(6, 4, 5.6), true);
        scene.world().modifyEntity(r, x -> ((ReinaEntity) x).atacar(ReinaEntity.TAJO));
        scene.idle(ReinaEntity.DURA[ReinaEntity.TAJO]);
        scene.world().modifyEntity(r, x -> ((ReinaEntity) x).atacar(ReinaEntity.NADA));
        texto(scene, "Los rayos y la electricidad le duelen el doble, igual que a ti", util.vector().of(6, 4, 5.6), false);
        con(scene, e, x -> EfectosCliente.enEscena(x, Red.REVIENTA, new Vec3(6, 2.6, 5.6), 50));
        scene.world().modifyEntity(r, x -> x.discard());
        scene.world().createItemEntity(util.vector().of(6, 1.4, 5.6), Vec3.ZERO, EnjambreItems.NUCLEO_REINA.asStack());
        scene.idle(30);
        texto(scene, "Al caer suelta su núcleo. Absórbelo con el botón derecho y podrás aprender a ser un titán", util.vector().of(6, 1.8, 5.6), true);
        con(scene, e, x -> {
            x.cuerpo.titan = true;
            EfectosCliente.enEscena(x, Red.ONDA, x.position(), 5);
        });
        scene.idle(35);
        texto(scene, "Con 160 de masa, elígelo en la rueda de la C. Creces hasta casi seis metros y tus golpes levantan el suelo", util.vector().of(2.2, 6, 6.5), true);
        con(scene, e, x -> x.cuerpo.golpe = 1);
        scene.idle(Cuerpo.PEGA);
        con(scene, e, x -> EfectosCliente.enEscena(x, Red.MARTILLO, new Vec3(5.6, 1, 5.7), 5));
        scene.idle(25);
        texto(scene, "Gasta masa todo el rato: cuando queda poca, vuelves a tu tamaño", util.vector().of(2.2, 4, 6.5), false);
        scene.markAsFinished();
    }

    private static ElementLink<EntityElement> hija(CreateSceneBuilder scene, Vec3 donde, float giro, int casta) {
        return scene.world().createEntity(l -> {
            HijaEntity e = new HijaEntity(EnjambreRegistro.HIJA.get(), l);
            e.setNoGravity(true);
            e.casta(casta);
            e.setPos(donde);
            e.setOldPosAndRot();
            girar(e, giro);
            return e;
        });
    }

    private static ElementLink<EntityElement> rival(CreateSceneBuilder scene, double x, double z, float giro, boolean bruta) {
        return scene.world().createEntity(l -> {
            RivalEntity e = new RivalEntity(EnjambreRegistro.RIVAL.get(), l);
            e.setNoGravity(true);
            if (bruta)
                e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(2.1);
            e.setPos(x, 1, z);
            e.setOldPosAndRot();
            girar(e, giro);
            return e;
        });
    }

    private static void fuera(CreateSceneBuilder scene, ElementLink<EntityElement> e) {
        scene.world().modifyEntity(e, x -> {
            for (int i = 0; i < 14; i++)
                x.level().addParticle(i % 3 == 0 ? ParticleTypes.POOF : EnjambreRegistro.CHISPA.get(), x.getX() + Math.cos(i * 2.4) * 0.4, x.getY() + 0.3 + i * 0.04, x.getZ() + Math.sin(i * 2.4) * 0.4, Math.cos(i * 2.4) * 0.06, 0.05, Math.sin(i * 2.4) * 0.06);
            x.discard();
        });
    }

    /** La reina propia y los tres oficios de sus hijas. */
    public static void trono(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trono", "Tu propia reina");
        scene.configureBasePlate(0, 0, 11);
        scene.scaleSceneView(0.68f);
        BlockPos casa = util.grid().at(8, 1, 8), q = util.grid().at(5, 1, 5);
        nivel(scene, casa, 3, 600);
        edificio(scene, q, e -> {
            e.crecido = 0;
            e.camino = camino(q, q.south(), q.south(2), q.south(3), q.south(3).east(), q.south(3).east(2), casa);
        });
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(80);
        Vec3 ella = util.vector().of(5.5, 3.6, 5.5);
        texto(scene, "El trono se compra en el nido. Pide un nido de nivel 3 y el núcleo de una reina vencida", ella, true);
        scene.overlay().showControls(util.vector().of(5.5, 4.6, 5.5), Pointing.DOWN, 60).rightClick();
        texto(scene, "En su pantalla le dices cuántas hijas quieres de cada oficio. Cada una gasta masa del nido", ella, false);
        edificio(scene, q, e -> {
            ((TronoBlockEntity) e).pone = HijaEntity.MINERA;
            e.trabaja = true;
        });
        scene.idle(60);
        edificio(scene, q, e -> ((TronoBlockEntity) e).puestas++);
        ElementLink<EntityElement> a = hija(scene, util.vector().of(4.2, 1, 4.2), 150, HijaEntity.MINERA);
        andar(scene, a, -1.4, -2.2, 24);
        scene.world().modifyEntity(a, x -> ((CriaEntity) x).escena(CriaEntity.MINAR, false, util.grid().at(2, 1, 0), ItemStack.EMPTY));
        scene.idle(30);
        scene.world().setBlock(util.grid().at(2, 1, 0), Blocks.STONE.defaultBlockState(), true);
        scene.world().modifyEntity(a, x -> ((CriaEntity) x).escena(CriaEntity.MINAR, false, null, new ItemStack(Items.RAW_IRON)));
        texto(scene, "Las mineras buscan vetas debajo de la base y traen el mineral al nido", util.vector().of(2.8, 1.8, 2), true);
        edificio(scene, q, e -> ((TronoBlockEntity) e).puestas++);
        ElementLink<EntityElement> b = hija(scene, util.vector().of(6.8, 1, 4.2), 210, HijaEntity.CONSTRUCTORA);
        andar(scene, b, 1, -1.6, 18);
        for (int i = 0; i < 4; i++) {
            int k = i;
            for (int y = 1; y < 3; y++)
                scene.world().setBlock(util.grid().at(9, y, 1), EnjambreBlocks.MURO.getDefaultState().setValue(MuroBlock.BROTE, k), false);
            chispas(scene, util.vector().of(9.5, 2, 1.5), 6);
            scene.idle(10);
        }
        texto(scene, "Las constructoras hacen crecer antes las obras y los edificios, y extienden el manto", util.vector().of(7.8, 1.6, 2.6), true);
        edificio(scene, q, e -> {
            ((TronoBlockEntity) e).puestas++;
            e.trabaja = false;
        });
        ElementLink<EntityElement> c = hija(scene, util.vector().of(5.5, 1, 3.6), 180, HijaEntity.SOLDADO), malo = bicho(scene, EntityType.HUSK, util.vector().of(5.5, 1, 0.4), 0);
        scene.idle(12);
        andar(scene, c, 0, -1.9, 10);
        scene.world().modifyEntity(malo, x -> ((LivingEntity) x).hurtTime = ((LivingEntity) x).hurtDuration = 10);
        chispas(scene, util.vector().of(5.5, 2, 0.6), 12);
        scene.idle(12);
        scene.world().modifyEntity(malo, net.minecraft.world.entity.Entity::discard);
        scene.effects().emitParticles(util.vector().of(5.5, 1.8, 0.4), scene.effects().simpleParticleEmitter(ParticleTypes.POOF, new Vec3(0, 0.05, 0)), 8, 3);
        texto(scene, "Las soldados patrullan y se lanzan a por cualquier monstruo que se acerque", util.vector().of(5.5, 2, 1.8), true);
        texto(scene, "Si cae alguna, la reina pone otra. Cuanto más nivel tenga el nido, más hijas caben", ella, false);
        scene.markAsFinished();
    }

    private static void piezas(CreateSceneBuilder scene, java.util.List<Plano.Pieza> l, int cada) {
        for (int i = 0; i < l.size(); i++) {
            Plano.Pieza z = l.get(i);
            BlockState st = Plano.estado(z.que());
            if (z.que() != Plano.HUECO)
                scene.world().setBlock(z.sitio(), st.hasProperty(MuroBlock.BROTE) ? st.setValue(MuroBlock.BROTE, 3) : st, false);
            if (i % cada == cada - 1)
                scene.idle(1);
        }
    }

    /** El nido en sus últimos niveles, la colmena gigante por fuera y por dentro, y la muralla. */
    public static void gigante(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("gigante", "La colmena gigante");
        scene.configureBasePlate(0, 0, 27);
        scene.scaleSceneView(0.34f);
        scene.setSceneOffsetY(-3);
        BlockPos casa = util.grid().at(13, 1, 13);
        nivel(scene, casa, 4, 1_200);
        scene.world().showSection(util.select().layersFrom(0), Direction.UP);
        scene.idle(40);
        texto(scene, "En el nivel 4 al nido le salen costillas, y en el 5 su corona. Caben hasta 3200 de masa", util.vector().of(13.5, 5, 13.5), true);
        nivel(scene, casa, 5, 2_500);
        scene.idle(50);
        texto(scene, "Con el nivel 5, en la pestaña Edificios puedes levantar la colmena gigante", util.vector().of(13.5, 6, 13.5), false);
        piezas(scene, Plano.cupula(casa), 18);
        scene.idle(20);
        texto(scene, "Crece ella sola, pieza a pieza, y va gastando masa. Con constructoras tarda mucho menos", util.vector().of(8, 11, 8), true);
        ElementLink<EntityElement> e = alien(scene, util.vector().of(13.5, 1, -1.5), 0, true);
        con(scene, e, x -> x.cuerpo.masa = 300);
        scene.idle(20);
        texto(scene, "Tiene cuatro puertas vivas, que solo se abren a los tuyos", util.vector().of(13.5, 3, 1), false);
        scene.world().hideSection(util.select().fromTo(0, 1, 0, 26, 15, 9), Direction.UP);
        andar(scene, e, 0, 7, 40);
        scene.idle(10);
        texto(scene, "Dentro hay sitio para vivir, con una rampa y una galería arriba. El nido y tus edificios se quedan en medio", util.vector().of(13.5, 4, 13.5), true);
        texto(scene, "Es de muro vivo: si alguien la rompe, vuelve a crecer. Con el mismo botón se recoge", util.vector().of(20, 7, 12), false);
        texto(scene, "La muralla se levanta igual, pero alrededor de toda la base. Tú eliges el radio, y pide nivel 2", util.vector().of(13.5, 3, 11), false);
        scene.markAsFinished();
    }

    /** La guerra con la otra colmena: los ataques, las brutas, los brotes y la conquista. */
    public static void guerra(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("guerra", "La guerra de las colmenas");
        scene.configureBasePlate(0, 0, 13);
        scene.scaleSceneView(0.58f);
        BlockPos casa = util.grid().at(9, 1, 9), brote = util.grid().at(3, 1, 3), corazon = util.grid().at(4, 2, 9);
        nivel(scene, casa, 3, 600);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(6, 1, 5, 12, 4, 12), Direction.DOWN);
        scene.idle(30);
        texto(scene, "Desde que encuentras la otra colmena, ella también sabe dónde vives, y cada cierto tiempo ataca tu nido", util.vector().of(9.5, 4, 9.5), true);
        java.util.List<ElementLink<EntityElement>> van = new java.util.ArrayList<>();
        for (int i = 0; i < 4; i++)
            van.add(rival(scene, 1.2 + i * 1.5, 1 + i % 2, -35, false));
        scene.idle(15);
        for (int i = 0; i < 30; i++) {
            for (ElementLink<EntityElement> v : van)
                scene.world().modifyEntity(v, x -> {
                    x.setOldPosAndRot();
                    x.setPos(x.getX() + 0.1, x.getY(), x.getZ() + 0.12);
                });
            scene.idle(1);
        }
        for (ElementLink<EntityElement> v : van)
            scene.world().modifyEntity(v, net.minecraft.world.entity.Entity::setOldPosAndRot);
        texto(scene, "Suena una alarma un minuto antes. Vienen a comerse la masa del nido: si se la acaban, pierdes", util.vector().of(5.5, 2, 5), true);
        ElementLink<EntityElement> s = hija(scene, util.vector().of(7.6, 1, 7.2), 140, HijaEntity.SOLDADO);
        scene.idle(10);
        andar(scene, s, -1, -1.2, 8);
        for (ElementLink<EntityElement> v : van) {
            fuera(scene, v);
            scene.idle(9);
        }
        ElementLink<EntityElement> b = rival(scene, 2, 2.4, -40, true);
        scene.idle(10);
        andar(scene, b, 2, 2.3, 34);
        texto(scene, "Desde el segundo ataque vienen brutas: son enormes y se comen los muros a bocados", util.vector().of(4.2, 3, 4.8), true);
        fuera(scene, b);
        scene.idle(20);
        scene.world().showSection(util.select().fromTo(0, 1, 0, 5, 4, 5), Direction.DOWN);
        scene.idle(25);
        texto(scene, "Después plantan un brote cerca, que tiñe el suelo de rojo. Arráncalo: mientras viva, vendrán más", util.vector().of(3.5, 2.5, 3.5), true);
        scene.world().destroyBlock(brote);
        scene.idle(20);
        scene.world().hideSection(util.select().fromTo(0, 1, 0, 5, 4, 5), Direction.DOWN);
        scene.idle(15);
        scene.world().showSection(util.select().fromTo(1, 1, 7, 5, 6, 12), Direction.DOWN);
        scene.idle(25);
        scene.overlay().showControls(util.vector().of(4.5, 4, 9.5), Pointing.DOWN, 60).rightClick();
        texto(scene, "La guerra acaba en su casa. Vence a su reina y haz clic derecho en el corazón apagado", util.vector().of(4.5, 3, 9.5), true);
        scene.world().modifyBlock(corazon, st -> st.setValue(CorazonBlock.LATE, true).setValue(CorazonBlock.NUESTRO, true), false);
        scene.world().modifyBlockEntity(corazon, CorazonBlockEntity.class, x -> x.color = Cuerpo.COLORES[0]);
        for (int r = 1; r < 7; r++) {
            for (BlockPos p : BlockPos.betweenClosed(util.grid().at(1, 1, 7), util.grid().at(5, 6, 12))) {
                BlockPos k = p.immutable();
                if (Math.round(Math.sqrt(k.distSqr(corazon))) == r)
                    scene.world().modifyBlock(k, st -> st.is(EnjambreBlocks.COSTRA.get()) ? EnjambreBlocks.MURO.getDefaultState() : st.is(EnjambreBlocks.VENA.get()) ? EnjambreBlocks.MEMBRANA.getDefaultState() : st, false);
            }
            chispas(scene, util.vector().of(4.5, 2.5, 9.5), 10);
            scene.idle(7);
        }
        texto(scene, "Ahora es tuya. Cada minuto manda mineral, masa y energía a tu nido, estés donde estés", util.vector().of(4.5, 3, 9.5), true);
        scene.markAsFinished();
    }

    /** La base que se levanta y anda. */
    public static void andante(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("andante", "La base andante");
        scene.configureBasePlate(0, 0, 23);
        scene.scaleSceneView(0.4f);
        scene.setSceneOffsetY(-2);
        BlockPos casa = util.grid().at(11, 1, 13), ext = util.grid().at(7, 1, 13), esc = util.grid().at(15, 1, 13);
        nivel(scene, casa, 4, 900);
        for (BlockPos q : new BlockPos[] { ext, esc })
            edificio(scene, q, e -> {
                e.crecido = EdificioBlockEntity.CRECER;
                e.camino = camino(q, casa);
            });
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        ElementLink<net.createmod.ponder.api.element.WorldSectionElement> todo = scene.world().showIndependentSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(40);
        texto(scene, "Con el nido en el nivel 4, su pantalla tiene un botón nuevo: Echar a andar", util.vector().of(11.5, 5, 13.5), true);
        scene.world().hideIndependentSection(todo, Direction.UP);
        ElementLink<EntityElement> b = scene.world().createEntity(l -> {
            AndanteEntity x = new AndanteEntity(EnjambreRegistro.ANDANTE.get(), l);
            x.setNoGravity(true);
            x.setPos(11.5, 1, 13.5);
            x.setYRot(180);
            x.setOldPosAndRot();
            x.escena(false, 4, Cuerpo.COLORES[0], Edificio.EXTRACTOR.ordinal(), Edificio.ESCUPIDOR.ordinal());
            return x;
        });
        scene.idle(20);
        scene.world().modifyEntity(b, x -> ((AndanteEntity) x).escena(true, 4, Cuerpo.COLORES[0], Edificio.EXTRACTOR.ordinal(), Edificio.ESCUPIDOR.ordinal()));
        scene.idle(60);
        texto(scene, "La base entera se sube a seis patas y te lleva encima, con todo lo que hay dentro de los edificios", util.vector().of(11.5, 8, 13.5), true);
        andar(scene, b, 0, -5, 60);
        scene.idle(15);
        texto(scene, "Se mueve con las teclas de andar, y pasa por encima de casas, ríos y barrancos", util.vector().of(11.5, 7, 8.5), true);
        ElementLink<EntityElement> malo = bicho(scene, EntityType.HUSK, util.vector().of(13.5, 1, 1.5), 0);
        scene.idle(20);
        scene.overlay().showControls(util.vector().of(13.5, 3.4, 1.5), Pointing.DOWN, 40).leftClick();
        scene.idle(15);
        scene.world().modifyEntity(b, x -> ((AndanteEntity) x).golpea(new Vec3(13.5, 1, 1.5)));
        scene.idle(8);
        scene.world().modifyEntity(malo, net.minecraft.world.entity.Entity::discard);
        scene.effects().emitParticles(util.vector().of(13.5, 1.3, 1.5), scene.effects().simpleParticleEmitter(ParticleTypes.EXPLOSION, Vec3.ZERO), 2, 2);
        scene.idle(15);
        texto(scene, "Con un clic pega un pisotón donde miras. Los escupidores disparan y el extractor va sacando mineral", util.vector().of(13.5, 2, 1.5), true);
        andar(scene, b, 0, 5, 60);
        scene.world().modifyEntity(b, x -> ((AndanteEntity) x).escena(false, 4, Cuerpo.COLORES[0], Edificio.EXTRACTOR.ordinal(), Edificio.ESCUPIDOR.ordinal()));
        scene.idle(55);
        scene.overlay().showControls(util.vector().of(11.5, 6, 13.5), Pointing.DOWN, 50).rightClick().whileSneaking();
        texto(scene, "Bájate, y con agachado y clic derecho se planta ahí mismo", util.vector().of(11.5, 4, 13.5), true);
        scene.world().modifyEntity(b, net.minecraft.world.entity.Entity::discard);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(30);
        texto(scene, "Andar gasta energía del nido y, si no hay, masa. La muralla no se viene: se queda donde estaba", util.vector().of(11.5, 5, 13.5), false);
        scene.markAsFinished();
    }
}
