package com.voltaje.cromo.ponder;

import java.util.List;
import com.voltaje.cromo.ciudad.AerococheEntity;
import com.voltaje.cromo.ciudad.CiudadItems;
import com.voltaje.cromo.ciudad.CiudadanoEntity;
import com.voltaje.cromo.gente.CirujanoEntity;
import com.voltaje.cromo.gente.PandilleroEntity;
import com.voltaje.cromo.moto.MotoEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import java.util.function.Consumer;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.ciber.CiberItems;
import com.voltaje.cromo.ciber.CuerpoRedEntity;
import com.voltaje.cromo.ciber.DaemonEntity;
import com.voltaje.cromo.ciber.NodoBlock;
import com.voltaje.cromo.ciber.Programa;
import com.voltaje.cromo.ciber.ProgramaItem;
import com.voltaje.cromo.ciber.SillonRedBlockEntity;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.gente.VoluntarioEntity;
import com.voltaje.cromo.item.ImplanteItem;
import com.voltaje.cromo.sillon.AsientoSillonEntity;
import com.voltaje.cromo.sillon.SillonBlockEntity;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.PonderPalette;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Cromo. Cada texto tiene su traducción en assets/voltaje_cromo/lang/*.json, con la clave
 * voltaje_cromo.ponder.escena.text_N (las escribe herramientas/datos_cromo.py leyendo este archivo).
 */
public class CromoPonderScenes {

    // ---------------------------------------------------------------- ayudas

    private static CreateSceneBuilder empezar(SceneBuilder builder) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 5);
        return scene;
    }

    private static void mostrar(CreateSceneBuilder scene, SceneBuildingUtil util) {
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
    }

    private static void texto(CreateSceneBuilder scene, String text, Vec3 donde, boolean clave) {
        var t = scene.overlay().showText(80).text(text).placeNearTarget().pointAt(donde);
        if (clave)
            t.attachKeyFrame();
        scene.idle(90);
    }

    private static void clic(CreateSceneBuilder scene, Vec3 donde, ItemStack con) {
        scene.overlay().showControls(donde, Pointing.DOWN, 60).rightClick().withItem(con);
    }

    private static void particulas(CreateSceneBuilder scene, Vec3 donde, ParticleOptions tipo, Vec3 hacia, float cuantas, int ticks) {
        scene.effects().emitParticles(donde, scene.effects().simpleParticleEmitter(tipo, hacia), cuantas, ticks);
    }

    /** El voluntario, de pie. */
    private static ElementLink<EntityElement> voluntario(CreateSceneBuilder scene, Vec3 donde, float giro, Consumer<Cuerpo> cromo) {
        return scene.world().createEntity(w -> {
            VoluntarioEntity b = CromoRegistro.VOLUNTARIO.get().create(w);
            b.setPos(donde);
            b.setOldPosAndRot();
            b.setYRot(giro);
            b.yRotO = b.yBodyRot = b.yBodyRotO = b.yHeadRot = b.yHeadRotO = giro;
            b.setNoGravity(true);
            b.setNoAi(true);
            cromo.accept(Cuerpo.de(b));
            return b;
        });
    }

    /** Lo mismo, pero tumbado en el sillón. */
    private static ElementLink<EntityElement> paciente(CreateSceneBuilder scene, BlockPos sillon, Consumer<Cuerpo> cromo) {
        return scene.world().createEntity(w -> {
            VoluntarioEntity b = CromoRegistro.VOLUNTARIO.get().create(w);
            b.setNoGravity(true);
            b.setNoAi(true);
            cromo.accept(Cuerpo.de(b));
            AsientoSillonEntity a = CromoRegistro.ASIENTO.get().create(w);
            if (w.getBlockEntity(sillon) instanceof SillonBlockEntity s) {
                float giro = s.hacia().getOpposite().toYRot();
                Vec3 v = s.sitio();
                a.setPos(v);
                a.setYRot(giro);
                a.en(sillon);
                b.setPos(v);
                b.setYRot(giro);
                b.setOldPosAndRot();
                b.yRotO = b.yBodyRot = b.yBodyRotO = b.yHeadRot = b.yHeadRotO = giro;
                b.startRiding(a, true);
            }
            return b;
        });
    }

    private static void cuerpo(CreateSceneBuilder scene, ElementLink<EntityElement> quien, Consumer<Cuerpo> como) {
        scene.world().modifyEntity(quien, e -> {
            if (e instanceof VoluntarioEntity v)
                como.accept(Cuerpo.de(v));
        });
    }

    private static void pecho(CreateSceneBuilder scene, ElementLink<EntityElement> quien, ItemStack s) {
        scene.world().modifyEntity(quien, e -> {
            if (e instanceof VoluntarioEntity v)
                v.setItemSlot(EquipmentSlot.CHEST, s);
        });
    }

    private static Consumer<Cuerpo> con(Object... huecos) {
        return c -> {
            for (int i = 0; i < huecos.length; i += 3)
                c.poner((Hueco) huecos[i], new Cuerpo.Puesto((Implante) huecos[i + 1], (Calidad) huecos[i + 2]));
            c.ponerEnergia(c.capacidad());
        };
    }

    private static void sillon(CreateSceneBuilder scene, BlockPos pos, int ticks, Hueco h, ItemStack s) {
        scene.world().modifyBlockEntity(pos, SillonBlockEntity.class, be -> be.demo(ticks, h, s));
    }

    private static ElementLink<EntityElement> bicho(CreateSceneBuilder scene, EntityType<? extends Mob> tipo, Vec3 donde, float giro) {
        return scene.world().createEntity(w -> {
            Mob b = tipo.create(w);
            b.setPos(donde);
            b.setOldPosAndRot();
            b.setYRot(giro);
            b.yRotO = b.yBodyRot = b.yBodyRotO = b.yHeadRot = b.yHeadRotO = giro;
            b.setNoGravity(true);
            b.setNoAi(true);
            return b;
        });
    }

    /** Un golpe con el brazo. */
    private static void golpe(CreateSceneBuilder scene, ElementLink<EntityElement> quien) {
        scene.world().modifyEntity(quien, e -> {
            if (e instanceof LivingEntity v) {
                v.swinging = false;
                v.swing(InteractionHand.MAIN_HAND);
            }
        });
    }

    private static void dolor(CreateSceneBuilder scene, ElementLink<EntityElement> quien) {
        scene.world().modifyEntity(quien, e -> {
            if (e instanceof LivingEntity v)
                v.hurtTime = v.hurtDuration = 10;
        });
    }

    private static void adios(CreateSceneBuilder scene, ElementLink<EntityElement> quien, Vec3 donde) {
        scene.world().modifyEntity(quien, Entity::discard);
        particulas(scene, donde.add(0, 0.9, 0), ParticleTypes.POOF, new Vec3(0, 0.03, 0), 8, 2);
    }

    /** Un arco de chispas delante de alguien que mira hacia el este. */
    private static void arco(CreateSceneBuilder scene, Vec3 centro, double radio, ParticleOptions tipo) {
        for (int i = -4; i <= 4; i++) {
            double a = i * 0.24;
            scene.effects().emitParticles(centro.add(Math.cos(a) * radio, 0, Math.sin(a) * radio), scene.effects().simpleParticleEmitter(tipo, Vec3.ZERO), 3, 1);
        }
    }

    private static void mover(CreateSceneBuilder scene, ElementLink<EntityElement> quien, Vec3 a) {
        scene.world().modifyEntity(quien, e -> {
            e.xo = e.xOld = e.getX();
            e.yo = e.yOld = e.getY();
            e.zo = e.zOld = e.getZ();
            e.setPos(a);
        });
    }

    // ---------------------------------------------------------------- escenas

    public static void sillon(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("sillon_operaciones", "Cromarse en el Sillón de operaciones");
        BlockPos s = util.grid().at(2, 1, 1);
        Vec3 encima = util.vector().of(2.5, 1.9, 1.7);
        mostrar(scene, util);
        texto(scene, "El Sillón de operaciones ocupa dos bloques: los pies van donde haces clic y la cabecera, detrás", util.vector().topOf(s), true);
        texto(scene, "Necesita energía: 10.000 FE por operación. El cable se engancha en cualquiera de los dos bloques", util.vector().blockSurface(util.grid().at(3, 1, 2), Direction.UP), true);
        clic(scene, util.vector().of(2.5, 2.4, 1.6), ItemStack.EMPTY);
        scene.idle(12);
        paciente(scene, s, con(Hueco.PIERNAS, Implante.PIERNAS_RESORTE, Calidad.COMUN));
        sillon(scene, s, 0, null, ItemStack.EMPTY);
        texto(scene, "Haz clic derecho para tumbarte. Se abre la pantalla con las partes de tu cuerpo", encima, true);
        sillon(scene, s, SillonBlockEntity.DURACION, Hueco.CORAZON, ImplanteItem.con(Implante.SEGUNDO_CORAZON, Calidad.LEGENDARIO));
        texto(scene, "Elige una parte y el implante que quieras de tu inventario. Los brazos robot hacen el resto", encima, true);
        particulas(scene, util.vector().of(2.5, 1.9, 2.2), ParticleTypes.ELECTRIC_SPARK, new Vec3(0, 0.12, 0), 5, 6);
        scene.world().modifyEntities(VoluntarioEntity.class, v -> con(Hueco.CORAZON, Implante.SEGUNDO_CORAZON, Calidad.LEGENDARIO).accept(Cuerpo.de(v)));
        scene.overlay().showText(80).text("El implante se ve en tu cuerpo: plateado si es común, azul si es raro y dorado si es legendario").colored(PonderPalette.GREEN)
                .placeNearTarget().pointAt(encima).attachKeyFrame();
        scene.idle(90);
        texto(scene, "Para quitártelo o cambiarlo, lo mismo: el viejo vuelve a tu inventario", encima, false);
        texto(scene, "Y mientras estás tumbado, el sillón llena la batería de tu cuerpo", encima, true);
        scene.markAsFinished();
    }

    public static void cuerpo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("vivir_con_cromo", "Vivir con cromo");
        Vec3 sitio = util.vector().of(2.5, 1, 2.5), pecho = util.vector().of(2.5, 2.3, 2.5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        ElementLink<EntityElement> v = voluntario(scene, sitio, 150, con(Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.RARO, Hueco.PULMONES, Implante.BRANQUIAS, Calidad.COMUN, Hueco.PIEL_DENTRO,
                Implante.PIEL_BLINDADA, Calidad.LEGENDARIO, Hueco.SANGRE, Implante.NANOBOTS, Calidad.RARO, Hueco.PIERNAS, Implante.PIERNAS_TITANIO, Calidad.LEGENDARIO));
        scene.idle(15);
        texto(scene, "Los implantes funcionan con la batería de tu cuerpo. Le caben 25.000 FE, y muchos más con la Columna de baterías", pecho, true);
        clic(scene, util.vector().of(2.5, 3.1, 2.5), CromoItems.inyectorLleno());
        particulas(scene, pecho, ParticleTypes.ELECTRIC_SPARK, new Vec3(0, 0.1, 0), 3, 10);
        texto(scene, "Se recarga en el sillón, al lado de un Poste de carga, o donde estés con un Inyector de energía", pecho, true);
        texto(scene, "Con la tecla K ves tu cuerpo y su batería, y puedes apagar lo que no estés usando", pecho, true);
        texto(scene, "Con un Ojo táctico, mantén la Z: ves de cerca, y a los enemigos y los cofres a través de las paredes", util.vector().of(2.5, 2.7, 2.5), true);
        pecho(scene, v, new ItemStack(Items.IRON_CHESTPLATE));
        texto(scene, "Los implantes no ocupan los huecos de la armadura: puedes llevar las dos cosas", pecho, true);
        pecho(scene, v, ItemStack.EMPTY);
        cuerpo(scene, v, con(Hueco.PIEL_FUERA, Implante.CAMUFLAJE, Calidad.RARO));
        particulas(scene, pecho, ParticleTypes.END_ROD, new Vec3(0, 0.05, 0), 4, 8);
        scene.idle(6);
        scene.world().modifyEntity(v, e -> e.setInvisible(true));
        texto(scene, "Con el Camuflaje óptico, pulsa la V: desapareces unos segundos y los monstruos te pierden de vista", pecho, true);
        scene.world().modifyEntity(v, e -> e.setInvisible(false));
        scene.idle(20);
        scene.markAsFinished();
    }

    public static void piernas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("piernas_titanio", "Saltar y correr con las Piernas de titanio");
        Vec3 sitio = util.vector().of(1.5, 1, 1.5);
        mostrar(scene, util);
        ElementLink<EntityElement> v = voluntario(scene, sitio, 180, con(Hueco.PIERNAS, Implante.PIERNAS_TITANIO, Calidad.LEGENDARIO));
        scene.idle(10);
        scene.world().modifyEntity(v, e -> e.setShiftKeyDown(true));
        texto(scene, "Agáchate un segundo para cargar las piernas, y salta", util.vector().of(1.5, 2, 1.5), true);
        scene.world().modifyEntity(v, e -> e.setShiftKeyDown(false));
        particulas(scene, sitio, ParticleTypes.CLOUD, new Vec3(0, 0.05, 0), 10, 3);
        scene.overlay().showText(70).text("Subes hasta 20 bloques, según la calidad").placeNearTarget().pointAt(util.vector().of(1.5, 3.5, 1.5));
        double alto = 4.5;
        for (int i = 1; i <= 44; i++) {
            double t = i / 44d * 2 - 1;
            mover(scene, v, sitio.add(0, alto * (1 - t * t), 0));
            scene.idle(1);
        }
        particulas(scene, sitio, ParticleTypes.ELECTRIC_SPARK, new Vec3(0, 0.15, 0), 12, 3);
        particulas(scene, sitio, ParticleTypes.CLOUD, new Vec3(0, 0.05, 0), 10, 3);
        scene.idle(30);
        texto(scene, "Al caer no te haces daño: las piernas se lo comen con energía, y si caes de muy alto empujas a los que tengas cerca", sitio, true);
        // corre por la pared de atrás
        scene.world().modifyEntity(v, e -> {
            e.setYRot(-90);
            e.setYHeadRot(-90);
            e.setYBodyRot(-90);
        });
        scene.overlay().showText(80).text("Corre pegado a una pared y te subes a ella. Salta para impulsarte, y mira hacia arriba para trepar").placeNearTarget()
                .pointAt(util.vector().of(2.5, 3, 3.6)).attachKeyFrame();
        for (int vuelta = 0; vuelta < 2; vuelta++) {
            cuerpo(scene, v, c -> c.pared = Cuerpo.PARED_DERECHA);
            for (int i = 0; i <= 36; i++) {
                double k = i / 36d;
                mover(scene, v, util.vector().of(0.4 + 4.2 * k, 1 + 1.7 * Math.sin(Math.PI * Math.min(1, k * 1.15)), 3.62));
                scene.idle(1);
            }
            cuerpo(scene, v, c -> c.pared = Cuerpo.PARED_NO);
            scene.idle(8);
        }
        scene.idle(10);
        texto(scene, "Las Piernas de resorte son más sencillas: siempre saltas de uno a tres bloques más", util.vector().of(4, 2, 3.5), true);
        scene.markAsFinished();
    }

    public static void calidades(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("calidades", "Implantes raros y legendarios");
        BlockPos mesa = util.grid().at(2, 1, 2);
        Vec3 encima = util.vector().topOf(mesa);
        mostrar(scene, util);
        clic(scene, encima, ImplanteItem.con(Implante.OJO_NOCTURNO, Calidad.COMUN));
        texto(scene, "Todos los implantes se fabrican comunes. Los hay de tres calidades, y cada una mejora sus números", encima, true);
        clic(scene, encima, CromoItems.FIRMWARE_RARO.asStack());
        texto(scene, "En una mesa de herrería, junta un Firmware raro, el implante y una placa de cromo: sale el implante raro", encima, true);
        clic(scene, encima, CromoItems.FIRMWARE_LEGENDARIO.asStack());
        texto(scene, "Con un Firmware legendario y el implante raro, sale el legendario: el mejor de todos", encima, true);
        texto(scene, "Pasa el ratón por encima de un implante para ver lo que hace con su calidad", encima, false);
        scene.markAsFinished();
    }

    public static void brazos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("armas_brazos", "Cuchillas, puños, látigo y misiles");
        Vec3 yo = util.vector().of(1.2, 1, 2.5), uno = util.vector().of(2.9, 1, 2.0), dos = util.vector().of(2.9, 1, 3.2), pecho = yo.add(0, 1.3, 0);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        ElementLink<EntityElement> v = voluntario(scene, yo, -90, con(Hueco.BRAZOS, Implante.CUCHILLAS_MANTIS, Calidad.LEGENDARIO));
        scene.idle(10);
        texto(scene, "Las armas de los brazos se usan con la mano vacía. Pega con el clic izquierdo, como siempre", pecho, true);
        ElementLink<EntityElement> a = bicho(scene, EntityType.ZOMBIE, uno, 90), b = bicho(scene, EntityType.ZOMBIE, dos, 90);
        scene.idle(10);
        cuerpo(scene, v, c -> c.armas = 200);
        scene.idle(10);
        golpe(scene, v);
        arco(scene, pecho, 1.5, ParticleTypes.CRIT);
        dolor(scene, a);
        dolor(scene, b);
        texto(scene, "Las Cuchillas mantis cortan a todos los de alrededor. Con el clic derecho saltas sobre tu presa", uno.add(0, 1.6, 0), true);
        adios(scene, a, uno);
        adios(scene, b, dos);
        cuerpo(scene, v, c -> c.armas = 0);
        scene.idle(15);
        // los puños
        cuerpo(scene, v, con(Hueco.BRAZOS, Implante.BRAZOS_GORILA, Calidad.RARO));
        BlockPos piedra = util.grid().at(3, 1, 2);
        scene.world().showSection(util.select().fromTo(3, 1, 2, 3, 2, 2), Direction.DOWN);
        scene.idle(20);
        for (int i = 2; i >= 1; i--) {
            golpe(scene, v);
            scene.idle(3);
            scene.world().destroyBlock(piedra.above(i - 1));
            scene.idle(12);
        }
        texto(scene, "Los Brazos de gorila rompen la piedra a puñetazos y la recogen, sin pico", util.vector().centerOf(piedra), true);
        ElementLink<EntityElement> z = bicho(scene, EntityType.ZOMBIE, yo.add(1.3, 0.35, 0), 90);
        texto(scene, "Con el clic derecho agarras a un enemigo, y con otro lo lanzas contra los demás", yo.add(1.3, 1.6, 0), true);
        golpe(scene, v);
        for (int i = 1; i <= 16; i++) {
            mover(scene, z, yo.add(1.3 + i * 0.42, 0.35 + i * 0.12 - i * i * 0.007, 0));
            scene.idle(1);
        }
        adios(scene, z, yo.add(8, 0.4, 0));
        particulas(scene, yo.add(0.5, 0.1, 0), ParticleTypes.CLOUD, new Vec3(0, 0.08, 0), 14, 2);
        texto(scene, "Agachado, el clic derecho golpea el suelo y levanta por el aire a todos los de alrededor", yo, false);
        // el látigo
        cuerpo(scene, v, con(Hueco.BRAZOS, Implante.LATIGO_ENERGIA, Calidad.LEGENDARIO));
        Vec3 l1 = util.vector().of(4.2, 1, 1.4), l2 = util.vector().of(4.4, 1, 2.6), l3 = util.vector().of(4.0, 1, 3.8);
        var h1 = bicho(scene, EntityType.HUSK, l1, 90);
        var h2 = bicho(scene, EntityType.HUSK, l2, 90);
        var h3 = bicho(scene, EntityType.HUSK, l3, 90);
        scene.idle(15);
        golpe(scene, v);
        arco(scene, pecho, 1.4, ParticleTypes.ELECTRIC_SPARK);
        arco(scene, pecho, 2.2, ParticleTypes.ELECTRIC_SPARK);
        arco(scene, pecho, 3.0, ParticleTypes.ELECTRIC_SPARK);
        dolor(scene, h1);
        dolor(scene, h2);
        dolor(scene, h3);
        texto(scene, "El Látigo de energía corta a todos los que tengas delante, hasta a 8 bloques. Con el clic derecho enganchas a uno y te lo traes", l2.add(0, 1.6, 0), true);
        // los misiles
        cuerpo(scene, v, con(Hueco.ANTEBRAZO, Implante.LANZAMISILES, Calidad.LEGENDARIO));
        scene.idle(10);
        texto(scene, "El Lanzamisiles va aparte, en el antebrazo. Mantén la G para apuntar y suéltala para disparar", pecho, true);
        Vec3[] blancos = { l1, l2, l3 };
        for (int i = 0; i <= 8; i++) {
            double k = i / 8d;
            for (Vec3 x : blancos) {
                Vec3 q = pecho.lerp(x.add(0, 1, 0), k).add(0, Math.sin(k * Math.PI) * 0.8, 0);
                particulas(scene, q, ParticleTypes.FLAME, Vec3.ZERO, 3, 1);
                particulas(scene, q, ParticleTypes.SMOKE, Vec3.ZERO, 2, 1);
            }
            scene.idle(1);
        }
        for (Vec3 x : blancos)
            particulas(scene, x.add(0, 1, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 1, 1);
        adios(scene, h1, l1);
        adios(scene, h2, l2);
        adios(scene, h3, l3);
        texto(scene, "Cada misil persigue a su blanco. Tarda unos segundos en volver a cargarse", l2.add(0, 1, 0), false);
        scene.markAsFinished();
    }

    public static void cerebro(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("cerebro", "Implantes en el cerebro");
        Vec3 yo = util.vector().of(1.0, 1, 1.2), pecho = yo.add(0, 1.4, 0);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        ElementLink<EntityElement> v = voluntario(scene, yo, -90, con(Hueco.CEREBRO, Implante.ACELERADOR, Calidad.LEGENDARIO, Hueco.PIERNAS, Implante.PIERNAS_TITANIO, Calidad.RARO));
        scene.idle(10);
        texto(scene, "En la cabeza te caben dos de estos tres: el Acelerador, el Berserker y la Cubierta de hackeo", yo.add(0, 1.8, 0), true);
        ElementLink<EntityElement> flecha = scene.world().createEntity(w -> {
            Arrow f = new Arrow(EntityType.ARROW, w);
            f.setNoGravity(true);
            f.setPos(4.6, 2.3, 1.2);
            f.setOldPosAndRot();
            f.setYRot(-90);
            f.yRotO = -90;
            return f;
        });
        scene.overlay().showText(110).text("Con el Acelerador, pulsa la X: cámara lenta. Los monstruos, las flechas y todo lo que cae se frena menos tú").placeNearTarget().pointAt(util.vector().of(3.4, 2.3, 1.2)).attachKeyFrame();
        for (int i = 0; i <= 50; i++) {
            double k = i / 50d;
            mover(scene, flecha, util.vector().of(4.6 - 1.8 * k, 2.3, 1.2));
            // él corre alrededor
            double g = -Math.PI / 2 + k * Math.PI * 2;
            Vec3 q = util.vector().of(2.4 + 1.4 * Math.cos(g + Math.PI / 2 + Math.PI), 1, 2.2 + 1.2 * Math.sin(g + Math.PI / 2 + Math.PI));
            if (i > 8) {
                mover(scene, v, i == 50 ? yo : q);
                float giro = (float) Math.toDegrees(g + Math.PI / 2 + Math.PI);
                scene.world().modifyEntity(v, e -> {
                    e.setYRot(giro);
                    e.setYHeadRot(giro);
                    e.setYBodyRot(giro);
                });
                particulas(scene, q.add(0, 1, 0), i % 2 == 0 ? ParticleTypes.GLOW : ParticleTypes.END_ROD, Vec3.ZERO, 2, 1);
            }
            scene.idle(2);
        }
        scene.world().modifyEntity(flecha, Entity::discard);
        scene.world().modifyEntity(v, e -> {
            e.setYRot(-90);
            e.setYHeadRot(-90);
            e.setYBodyRot(-90);
        });
        scene.idle(15);
        cuerpo(scene, v, con(Hueco.CEREBRO, Implante.BERSERKER, Calidad.LEGENDARIO));
        particulas(scene, pecho, ParticleTypes.ANGRY_VILLAGER, new Vec3(0, 0.02, 0), 2, 4);
        texto(scene, "Con el Berserker, pulsa la N: pegas y corres mucho más, y cada golpe te cura. Al acabarse te quedas flojo un rato", pecho, true);
        cuerpo(scene, v, con(Hueco.CEREBRO, Implante.CUBIERTA_HACKEO, Calidad.LEGENDARIO));
        Vec3 uno = util.vector().of(3.4, 1, 0.9), dos = util.vector().of(4.4, 1, 0.9);
        ElementLink<EntityElement> a = bicho(scene, EntityType.ZOMBIE, uno, 90), b = bicho(scene, EntityType.ZOMBIE, dos, 90);
        scene.idle(15);
        scene.overlay().showText(110).text("Con la Cubierta de hackeo, mira a un monstruo y pulsa la H: se vuelve contra los suyos, y su virus puede contagiarse").placeNearTarget().pointAt(uno.add(0, 1.7, 0)).attachKeyFrame();
        for (int i = 0; i <= 10; i++) {
            particulas(scene, pecho.add(0, 0.2, 0).lerp(uno.add(0, 1.5, 0), i / 10d), ParticleTypes.COMPOSTER, Vec3.ZERO, 2, 1);
            scene.idle(2);
        }
        particulas(scene, uno.add(0, 1.6, 0), ParticleTypes.ELECTRIC_SPARK, new Vec3(0, 0.05, 0), 6, 6);
        scene.world().modifyEntity(a, e -> {
            e.setYRot(-90);
            e.setYHeadRot(-90);
            e.setYBodyRot(-90);
        });
        for (int i = 0; i < 4; i++) {
            scene.idle(12);
            golpe(scene, a);
            dolor(scene, b);
        }
        adios(scene, b, dos);
        scene.idle(35);
        adios(scene, a, uno);
        scene.world().showSection(util.select().fromTo(0, 1, 4, 4, 3, 4), Direction.NORTH);
        scene.idle(20);
        BlockPos puerta = util.grid().at(2, 1, 4);
        scene.world().modifyBlock(puerta, s -> s.setValue(DoorBlock.OPEN, true), false);
        scene.world().modifyBlock(puerta.above(), s -> s.setValue(DoorBlock.OPEN, true), false);
        particulas(scene, util.vector().of(2.5, 2, 3.9), ParticleTypes.ELECTRIC_SPARK, new Vec3(0, 0.05, 0), 6, 4);
        texto(scene, "También abre las puertas de hierro y apaga un rato las torretas de otros", util.vector().of(2.5, 2.4, 4), true);
        scene.markAsFinished();
    }

    public static void psicosis(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("ciberpsicosis", "Humanidad y ciberpsicosis");
        Vec3 yo = util.vector().of(2.5, 1, 2.5), cabeza = yo.add(0, 1.8, 0);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        ElementLink<EntityElement> v = voluntario(scene, yo, 150, con(Hueco.PIERNAS, Implante.PIERNAS_TITANIO, Calidad.COMUN, Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.COMUN));
        scene.idle(10);
        texto(scene, "Empiezas con 100 de humanidad, y cada implante se lleva un poco. La ves en la pantalla de tu cuerpo, con la K", cabeza, true);
        cuerpo(scene, v, con(Hueco.BRAZOS, Implante.BRAZOS_GORILA, Calidad.COMUN, Hueco.PIEL_DENTRO, Implante.PIEL_BLINDADA, Calidad.COMUN, Hueco.CORAZON, Implante.SEGUNDO_CORAZON, Calidad.COMUN));
        texto(scene, "Por debajo de 50 te vuelves inestable: ves y oyes cosas que no están ahí", cabeza, true);
        cuerpo(scene, v, con(Hueco.CEREBRO, Implante.BERSERKER, Calidad.COMUN));
        golpe(scene, v);
        texto(scene, "Por debajo de 25 los brazos se te escapan, y pegan a quien tengas delante", cabeza, true);
        cuerpo(scene, v, con(Hueco.ANTEBRAZO, Implante.LANZAMISILES, Calidad.COMUN, Hueco.COLUMNA, Implante.COLUMNA_BATERIA, Calidad.COMUN));
        ElementLink<EntityElement> vaca = bicho(scene, EntityType.PIG, util.vector().of(3.6, 1, 1.6), 200);
        scene.idle(5);
        for (int i = 0; i < 3; i++) {
            golpe(scene, v);
            dolor(scene, vaca);
            particulas(scene, cabeza, ParticleTypes.ANGRY_VILLAGER, new Vec3(0, 0.02, 0), 1, 1);
            scene.idle(10);
        }
        texto(scene, "Y por debajo de 8 te dan ataques de ciberpsicosis: pierdes el control y vas a por el más cercano, sea quien sea", cabeza, true);
        clic(scene, yo.add(0, 2.3, 0), CromoItems.INHIBIDOR.asStack());
        particulas(scene, cabeza, ParticleTypes.HEART, new Vec3(0, 0.05, 0), 2, 3);
        texto(scene, "Un Inhibidor te calma durante 20 minutos, lleves el cromo que lleves", cabeza, true);
        texto(scene, "Los implantes raros y legendarios se llevan menos humanidad que los comunes", cabeza, false);
        scene.markAsFinished();
    }

    /** La moto, con alguien encima. */
    private static ElementLink<EntityElement> moto(CreateSceneBuilder scene, Vec3 donde, float giro, boolean conPiloto) {
        return scene.world().createEntity(w -> {
            MotoEntity m = CromoRegistro.MOTO.get().create(w);
            m.setPos(donde);
            m.setYRot(giro);
            m.setOldPosAndRot();
            m.setEnergia(MotoEntity.CAPACIDAD);
            m.setColor(DyeColor.MAGENTA);
            if (conPiloto) {
                VoluntarioEntity b = CromoRegistro.VOLUNTARIO.get().create(w);
                b.setNoGravity(true);
                b.setNoAi(true);
                b.setPos(donde);
                b.setYRot(giro);
                b.setOldPosAndRot();
                b.yBodyRot = b.yBodyRotO = b.yHeadRot = b.yHeadRotO = giro;
                con(Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.RARO).accept(Cuerpo.de(b));
                w.addFreshEntity(b);
                b.startRiding(m, true);
                m.positionRider(b);
            }
            return m;
        });
    }

    /** Un paso de la moto, con su piloto. */
    private static void rodar(CreateSceneBuilder scene, ElementLink<EntityElement> moto, Vec3 a, float giro, boolean turbo) {
        scene.world().modifyEntity(moto, e -> {
            if (!(e instanceof MotoEntity m))
                return;
            m.xo = m.xOld = m.getX();
            m.yo = m.yOld = m.getY();
            m.zo = m.zOld = m.getZ();
            m.yRotO = m.getYRot();
            m.setPos(a);
            m.setYRot(m.yRotO + Mth.wrapDegrees(giro - m.yRotO));
            m.pedirTurbo(turbo);
            for (Entity p : m.getPassengers()) {
                p.xo = p.xOld = p.getX();
                p.yo = p.yOld = p.getY();
                p.zo = p.zOld = p.getZ();
                p.yRotO = p.getYRot();
                m.positionRider(p);
                p.setYRot(m.getYRot());
                p.setYHeadRot(m.getYRot());
            }
        });
    }

    /** Vueltas a la pista. Devuelve por dónde va, en radianes. */
    private static double vueltas(CreateSceneBuilder scene, ElementLink<EntityElement> moto, Vec3 centro, double radio, double g, double hasta, double paso, boolean turbo) {
        for (; g < hasta; g += paso) {
            rodar(scene, moto, centro.add(Math.cos(g) * radio, 0, Math.sin(g) * radio), (float) Math.toDegrees(g), turbo);
            scene.idle(1);
        }
        return g;
    }

    public static void motoNeon(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.8f);
        scene.title("moto_neon", "La moto de neón");
        Vec3 centro = util.vector().of(4.5, 1, 4.5);
        double r = 3.1;
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        ElementLink<EntityElement> m = moto(scene, centro.add(r, 0, 0), 0, false);
        scene.idle(15);
        texto(scene, "Ponla en el suelo y móntate con clic derecho. Detrás cabe otra persona", centro.add(r, 1, 0), true);
        clic(scene, centro.add(r, 1.4, 0), new ItemStack(Items.CYAN_DYE));
        scene.idle(10);
        scene.world().modifyEntity(m, e -> {
            if (e instanceof MotoEntity x)
                x.setColor(DyeColor.CYAN);
        });
        texto(scene, "Con un tinte cambias el color de la pintura y de los neones", centro.add(r, 1, 0), true);
        scene.world().modifyEntity(m, Entity::discard);
        m = moto(scene, centro.add(r, 0, 0), 0, true);
        scene.world().modifyEntity(m, e -> {
            if (e instanceof MotoEntity x)
                x.setColor(DyeColor.CYAN);
        });
        scene.idle(10);
        scene.overlay().showText(80).text("Se conduce con las teclas de moverte. Corre mucho, y sube sola los escalones de un bloque").placeNearTarget().pointAt(centro).attachKeyFrame();
        double g = vueltas(scene, m, centro, r, 0, Math.PI * 4, 0.13, false);
        ElementLink<EntityElement> z1 = bicho(scene, EntityType.ZOMBIE, centro.add(0.5, 0, -0.6), 60), z2 = bicho(scene, EntityType.ZOMBIE, centro.add(-0.6, 0, 0.5), 200);
        scene.overlay().showText(90).text("Mantén el espacio: turbo. Va dejando un muro de luz detrás").placeNearTarget().pointAt(centro.add(0, 1, 0)).attachKeyFrame();
        g = vueltas(scene, m, centro, r, g, Math.PI * 8.7, 0.165, true);
        scene.overlay().showText(80).text("El muro dura unos segundos y corta a los monstruos que lo tocan").placeNearTarget().pointAt(centro.add(0, 1, 0)).attachKeyFrame();
        // uno se acerca demasiado
        for (int i = 0; i < 26; i++) {
            double k = i / 25d;
            mover(scene, z1, centro.add(0.5 + 1.95 * k, 0, -0.6 - 1.1 * k));
            g = vueltas(scene, m, centro, r, g, g + 0.16, 0.165, true);
        }
        Vec3 pared = centro.add(2.45, 0, -1.7);
        dolor(scene, z1);
        particulas(scene, pared.add(0, 0.8, 0), ParticleTypes.ELECTRIC_SPARK, new Vec3(0, 0.08, 0), 12, 4);
        g = vueltas(scene, m, centro, r, g, g + 1.2, 0.165, true);
        adios(scene, z1, pared);
        g = vueltas(scene, m, centro, r, g, g + 5, 0.165, true);
        for (int i = 0; i < 30; i++) {
            g += 0.165 * (1 - i / 30d);
            rodar(scene, m, centro.add(Math.cos(g) * r, 0, Math.sin(g) * r), (float) Math.toDegrees(g), false);
            scene.idle(1);
        }
        scene.idle(10);
        texto(scene, "También puedes atropellarlos: cuanto más deprisa vayas, más lejos salen", centro.add(-0.6, 1.5, 0.5), true);
        texto(scene, "Se recarga junto a un Poste de carga. Para recogerla, pégale un golpe", centro, false);
        scene.markAsFinished();
    }

    private static ElementLink<EntityElement> pandillero(CreateSceneBuilder scene, Vec3 donde, float giro, int banda, int clase) {
        return scene.world().createEntity(w -> {
            PandilleroEntity b = CromoRegistro.PANDILLERO.get().create(w);
            b.setPos(donde);
            b.setYRot(giro);
            b.setOldPosAndRot();
            b.yBodyRot = b.yBodyRotO = b.yHeadRot = b.yHeadRotO = giro;
            b.setNoGravity(true);
            b.setNoAi(true);
            b.de(banda, clase);
            b.setItemSlot(EquipmentSlot.MAINHAND, clase == PandilleroEntity.PISTOLA ? CromoItems.PISTOLA.asStack() : clase == PandilleroEntity.KATANA ? CromoItems.KATANA.asStack() : ItemStack.EMPTY);
            return b;
        });
    }

    public static void calle(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("calle", "La calle: clínica, bandas y ciberpsicópatas");
        Vec3 yo = util.vector().of(1.0, 1, 2.5), cabeza = yo.add(0, 1.8, 0), otro = util.vector().of(3.8, 1, 2.5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        ElementLink<EntityElement> v = voluntario(scene, yo, -90, con(Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.RARO));
        scene.idle(10);
        clic(scene, yo.add(0, 2.3, 0), CromoItems.CONTACTO.asStack());
        texto(scene, "Un Contacto te dice dónde está la clínica clandestina más cercana. Agachado cambias la pregunta: también sabe dónde se esconden las bandas", cabeza, true);
        ElementLink<EntityElement> medico = scene.world().createEntity(w -> {
            CirujanoEntity b = CromoRegistro.CIRUJANO.get().create(w);
            b.setPos(otro);
            b.setYRot(90);
            b.setOldPosAndRot();
            b.yBodyRot = b.yBodyRotO = b.yHeadRot = b.yHeadRotO = 90;
            b.setNoGravity(true);
            b.setNoAi(true);
            return b;
        });
        scene.idle(10);
        texto(scene, "Debajo de un puesto de fideos hay un cirujano. Compra piezas y vende implantes por esmeraldas, y cada tres días trae otros", otro.add(0, 1.8, 0), true);
        scene.world().modifyEntity(medico, Entity::discard);
        ElementLink<EntityElement> a = pandillero(scene, otro.add(0, 0, -1.2), 90, PandilleroEntity.NEONES, PandilleroEntity.KATANA), b = pandillero(scene, otro.add(0.4, 0, 1.2), 90, PandilleroEntity.OXIDADOS, PandilleroEntity.PISTOLA);
        scene.idle(10);
        texto(scene, "Los Neones y los Oxidados se odian entre ellos, y a ti también. Cada banda tiene su guarida, con un jefe que suelta implantes raros", otro.add(0, 1.8, 0), true);
        scene.world().modifyEntity(a, Entity::discard);
        scene.world().modifyEntity(b, Entity::discard);
        clic(scene, yo.add(0, 2.3, 0), CromoItems.CONTRATO.asStack());
        scene.idle(20);
        ElementLink<EntityElement> loco = bicho(scene, CromoRegistro.CIBERPSICOPATA.get(), otro, 90);
        cuerpo(scene, v, con(Hueco.BRAZOS, Implante.CUCHILLAS_MANTIS, Calidad.RARO));
        particulas(scene, otro.add(0, 1.8, 0), ParticleTypes.ANGRY_VILLAGER, new Vec3(0, 0.02, 0), 2, 3);
        texto(scene, "Con un Contrato, un ciberpsicópata viene a por ti. Si le ganas, te quedas con el cromo que lleve puesto", otro.add(0, 2.2, 0), true);
        for (int i = 0; i < 4; i++) {
            golpe(scene, v);
            dolor(scene, loco);
            golpe(scene, loco);
            scene.idle(9);
        }
        adios(scene, loco, otro);
        ElementLink<EntityElement> premio = scene.world().createItemEntity(otro.add(0, 0.6, 0), new Vec3(0, 0.12, 0), ImplanteItem.con(Implante.BRAZOS_GORILA, Calidad.LEGENDARIO));
        scene.idle(25);
        texto(scene, "Si ya llevas cromo, algunas noches vienen solos: un ciberpsicópata, o una patrulla con un motorista", cabeza, false);
        scene.markAsFinished();
    }

    // ------------------------------------------------------------------ la ciudad

    private static ElementLink<EntityElement> coche(CreateSceneBuilder scene, Vec3 donde, float giro, int modelo, DyeColor color, int modo) {
        return scene.world().createEntity(w -> {
            AerococheEntity c = CromoRegistro.AEROCOCHE.get().create(w);
            c.setPos(donde);
            c.setYRot(giro);
            c.setOldPosAndRot();
            c.muestra(modelo, color, modo);
            return c;
        });
    }

    /** Lo lleva de un sitio a otro, con suavidad. */
    private static void volar(CreateSceneBuilder scene, ElementLink<EntityElement> coche, Vec3 de, Vec3 a, float giro0, float giro1, int ticks) {
        for (int i = 1; i <= ticks; i++) {
            double k = i / (double) ticks, u = k * k * (3 - 2 * k);
            Vec3 p = de.lerp(a, u);
            float g = Mth.lerp((float) u, giro0, giro1);
            scene.world().modifyEntity(coche, e -> {
                e.setOldPosAndRot();
                e.setPos(p);
                e.setYRot(g);
            });
            scene.idle(1);
        }
    }

    private static ElementLink<EntityElement> vecino(CreateSceneBuilder scene, Vec3 donde, float giro, int oficio) {
        return scene.world().createEntity(w -> {
            CiudadanoEntity b = CromoRegistro.CIUDADANO.get().create(w);
            b.setPos(donde);
            b.setYRot(giro);
            b.setOldPosAndRot();
            b.yBodyRot = b.yBodyRotO = b.yHeadRot = b.yHeadRotO = giro;
            b.setNoGravity(true);
            b.setNoAi(true);
            b.de(oficio);
            return b;
        });
    }

    public static void aerocoche(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("aerocoche", "El aerocoche");
        Vec3 centro = util.vector().of(4.5, 1.25, 4.5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        ElementLink<EntityElement> c = coche(scene, centro, 130, AerococheEntity.DEPORTIVO, DyeColor.RED, AerococheEntity.LIBRE);
        scene.idle(15);
        texto(scene, "Ponlo en el suelo y móntate con clic derecho. El deportivo es el más rápido, y tiene dos plazas", centro.add(0, 1.2, 0), true);
        clic(scene, centro.add(0, 1.6, 0), new ItemStack(Items.MAGENTA_DYE));
        scene.idle(10);
        scene.world().modifyEntity(c, e -> ((AerococheEntity) e).muestra(AerococheEntity.DEPORTIVO, DyeColor.MAGENTA, AerococheEntity.LIBRE));
        texto(scene, "Con un tinte lo pintas del color que quieras", centro.add(0, 1.2, 0), true);
        scene.overlay().showText(90).text("Se conduce con las teclas de moverte y va hacia donde mires. Mantén el espacio para subir, y la tecla de correr para bajar").placeNearTarget().pointAt(centro.add(0, 2, 0)).attachKeyFrame();
        Vec3 alto = centro.add(0, 2.1, 0);
        volar(scene, c, centro, alto, 130, 200, 30);
        volar(scene, c, alto, centro.add(0, 1.2, 0), 200, 320, 34);
        volar(scene, c, centro.add(0, 1.2, 0), centro, 320, 490, 36);
        scene.idle(10);
        scene.world().modifyEntity(c, Entity::discard);
        c = coche(scene, centro, 130, AerococheEntity.BERLINA, DyeColor.CYAN, AerococheEntity.LIBRE);
        scene.idle(10);
        texto(scene, "En la berlina caben cuatro", centro.add(0, 1.9, 0), true);
        scene.world().modifyEntity(c, Entity::discard);
        c = coche(scene, centro, 130, AerococheEntity.FURGON, DyeColor.BLUE, AerococheEntity.LIBRE);
        scene.idle(10);
        texto(scene, "Y el furgón tiene maletero: ábrelo con clic derecho agachado", centro.add(0, 2, 0), true);
        particulas(scene, centro.add(0.4, 0.9, 0.4), ParticleTypes.SMOKE, new Vec3(0, 0.04, 0), 4, 30);
        clic(scene, centro.add(0, 2.4, 0), new ItemStack(Items.IRON_INGOT));
        texto(scene, "Los golpes lo estropean. Se arregla con lingotes de hierro, y se recarga junto a un Poste de carga", centro.add(0, 1.4, 0), true);
        texto(scene, "Para recogerlo, bájate y dale un golpe", centro.add(0, 1.4, 0), false);
        scene.markAsFinished();
    }

    public static void ciudad(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("ciudad_neon", "La Ciudad de Neón");
        Vec3 yo = util.vector().of(6.6, 1, 2.2), acera = util.vector().of(5.9, 1, 5.6);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(8);
        for (int y = 1; y <= 6; y++) {
            scene.world().showSection(util.select().layer(y), Direction.DOWN);
            scene.idle(3);
        }
        ElementLink<EntityElement> v = voluntario(scene, yo, 90, con(Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.RARO));
        scene.idle(10);
        clic(scene, yo.add(0, 2.3, 0), CiudadItems.TELEFONO.asStack());
        texto(scene, "Con un Teléfono pides un taxi volador desde cualquier sitio al aire libre. Te lleva a la Ciudad de Neón, y la primera carrera es gratis", yo.add(0, 1.8, 0), true);
        Vec3 lejos = util.vector().of(2.4, 5.2, 9.5), aqui = util.vector().of(2.6, 1.25, 3.2);
        ElementLink<EntityElement> taxi = coche(scene, lejos, 180, AerococheEntity.BERLINA, DyeColor.YELLOW, AerococheEntity.TAXI);
        volar(scene, taxi, lejos, aqui, 180, 180, 44);
        texto(scene, "Allí el taxi te lleva de un barrio a otro, y también a casa: esa es gratis siempre", aqui.add(0, 1.9, 0), true);
        volar(scene, taxi, aqui, util.vector().of(2.6, 6, -3), 180, 180, 30);
        scene.world().modifyEntity(taxi, Entity::discard);
        texto(scene, "Se paga con créditos. Un cajero te los cambia por esmeraldas, y al revés", util.vector().of(7.5, 2, 6.5), true);
        ElementLink<EntityElement> n = vecino(scene, acera, 160, CiudadanoEntity.JEFE_NEON);
        scene.idle(10);
        texto(scene, "En el Teléfono te salen encargos: entregas, robos, escoltas, ajustes de cuentas y coches para robar. Dan créditos y fama con una banda", acera.add(0, 1.8, 0), true);
        texto(scene, "Con fama te hacen regalos y no te atacan. Pero la banda contraria se entera de todo", acera.add(0, 1.8, 0), false);
        scene.world().modifyEntity(n, Entity::discard);
        ElementLink<EntityElement> poli = coche(scene, util.vector().of(2.4, 5, 9.5), 180, AerococheEntity.BERLINA, DyeColor.BLACK, AerococheEntity.POLICIA);
        volar(scene, poli, util.vector().of(2.4, 5, 9.5), aqui, 180, 180, 30);
        texto(scene, "Si robas, haces daño o fuerzas una caja, te busca la policía: de una a cinco estrellas", aqui.add(0, 2, 0), true);
        texto(scene, "Escóndete hasta que se olviden de ti, o paga la multa desde el Teléfono", yo.add(0, 1.8, 0), false);
        scene.world().modifyEntity(v, Entity::discard);
        scene.markAsFinished();
    }

    // ---------------------------------------------------------------- el ciberespacio

    public static void inmersion(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("sillon_inmersion", "Conectarse a la red");
        BlockPos s = util.grid().at(2, 1, 1);
        Vec3 encima = util.vector().of(2.5, 2, 1.9);
        mostrar(scene, util);
        texto(scene, "El Sillón de inmersión te duerme y mete tu mente en la red. Ocupa dos bloques y necesita energía", util.vector().topOf(s), true);
        clic(scene, util.vector().of(2.5, 2.5, 1.7), ItemStack.EMPTY);
        texto(scene, "Haz clic derecho y elige un servidor. Conectarse cuesta 40.000 FE, y más cuanto mejor es. Dentro gasta 150 FE por tick", encima, true);
        ElementLink<EntityElement> yo = scene.world().createEntity(w -> {
            CuerpoRedEntity c = CromoRegistro.CUERPO_RED.get().create(w);
            c.recostar();
            if (w.getBlockEntity(s) instanceof SillonRedBlockEntity b) {
                float giro = b.hacia().getOpposite().toYRot();
                c.setPos(b.sitio());
                c.setOldPosAndRot();
                c.setYRot(giro);
                c.yRotO = c.yBodyRot = c.yBodyRotO = c.yHeadRot = c.yHeadRotO = giro;
            }
            return c;
        });
        scene.world().modifyBlockEntity(s, SillonRedBlockEntity.class, b -> b.demo(true));
        scene.idle(20);
        texto(scene, "Tu cuerpo se queda aquí, y tus cosas también: dentro solo llevas los cuatro programas", encima, true);
        Vec3 de = util.vector().of(0.4, 1, 4.4), a = util.vector().of(1.3, 1, 2.3);
        ElementLink<EntityElement> z = bicho(scene, EntityType.ZOMBIE, de, 200);
        for (int i = 1; i <= 24; i++) {
            mover(scene, z, de.lerp(a, i / 24.0));
            scene.idle(1);
        }
        scene.world().modifyEntity(z, e -> e.setYRot(280));
        golpe(scene, z);
        dolor(scene, yo);
        particulas(scene, encima, ParticleTypes.CRIT, new Vec3(0, 0.1, 0), 8, 3);
        texto(scene, "Protégelo. Si alguien lo golpea, vuelves de golpe y pierdes casi todo lo robado", encima, true);
        adios(scene, z, a);
        scene.world().modifyEntity(yo, Entity::discard);
        scene.world().modifyBlockEntity(s, SillonRedBlockEntity.class, b -> b.demo(false));
        texto(scene, "Con los datos que saques mejoras los programas en la pantalla del sillón, o los grabas en discos que se abren con premio", encima, true);
        clic(scene, util.vector().of(0.8, 2.2, 3.5), CiberItems.CUBIERTA.asStack());
        texto(scene, "Con una Cubierta de inmersión te conectas en cualquier parte. Pero tu cuerpo se queda tirado en el suelo", util.vector().of(0.8, 1.2, 3.5), true);
        scene.markAsFinished();
    }

    public static void servidor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder);
        scene.title("servidor_red", "Dentro de un servidor");
        BlockPos nodo = util.grid().at(7, 1, 5), salida = util.grid().at(2, 1, 6);
        Vec3 muro = util.vector().of(4.5, 2.5, 8);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(0, 1, 7, 8, 5, 8), Direction.DOWN);
        scene.idle(15);
        texto(scene, "Un servidor es una fila de salas colgadas en el vacío. Un muro de fuego cierra cada una hasta que la limpias", muro, true);
        Vec3 v1 = util.vector().of(3, 1, 4.5), v2 = util.vector().of(5.4, 1, 3.4);
        ElementLink<EntityElement> a = bicho(scene, CromoRegistro.VIRUS.get(), v1, 150), b = bicho(scene, CromoRegistro.VIRUS.get(), v2, 130);
        scene.idle(10);
        scene.overlay().showControls(v2.add(0, 1.4, 0), Pointing.DOWN, 60).leftClick().withItem(ProgramaItem.de(Programa.FILO, 0));
        texto(scene, "En unas hay que acabar con los virus: el Filo corta, el Pulso dispara y el Salto te quita de en medio", v2.add(0, 0.8, 0), true);
        for (ElementLink<EntityElement> e : List.of(a, b)) {
            adios(scene, e, e == a ? v1 : v2);
            scene.idle(6);
        }
        scene.world().showSection(util.select().position(nodo), Direction.DOWN);
        scene.idle(15);
        clic(scene, util.vector().of(7.5, 3, 5.5), ItemStack.EMPTY);
        texto(scene, "En otras hay nodos. Haz clic derecho y rompe su código: se elige una casilla de la fila, luego una de su columna, y así", util.vector().of(7.5, 2, 5.5), true);
        scene.world().modifyBlock(nodo, st -> st.setValue(NodoBlock.VACIO, true), false);
        scene.world().setBlocks(util.select().fromTo(3, 1, 8, 5, 3, 8), Blocks.AIR.defaultBlockState(), false);
        particulas(scene, muro, ParticleTypes.END_ROD, new Vec3(0, 0.04, 0), 10, 4);
        texto(scene, "Con la sala limpia, el muro cae y puedes seguir", muro, false);
        ElementLink<EntityElement> r = bicho(scene, CromoRegistro.RASTREADOR.get(), util.vector().of(4.5, 1, 6.4), 160);
        scene.idle(10);
        texto(scene, "Cuanto más tardas, más sube el rastro. Si llega al 100 %%, los rastreadores no paran de venir a por ti", util.vector().of(4.5, 2.4, 6.4), true);
        adios(scene, r, util.vector().of(4.5, 1, 6.4));
        Vec3 alto = util.vector().of(4.5, 3.4, 4.5);
        ElementLink<EntityElement> d = bicho(scene, CromoRegistro.DAEMON.get(), alto, 150), n1 = bicho(scene, CromoRegistro.ANCLA.get(), util.vector().of(1.5, 1, 3.5), 0), n2 = bicho(scene, CromoRegistro.ANCLA.get(), util.vector().of(7.5, 1, 2.5), 0);
        scene.world().modifyEntity(d, e -> ((DaemonEntity) e).posar(2, 0, Vec3.ZERO, 1));
        scene.idle(10);
        texto(scene, "En la última sala espera el Daemon. Rompe sus anclas para quitarle el escudo, y entonces ve a por él", alto.add(0, 1, 0), true);
        for (ElementLink<EntityElement> e : List.of(n1, n2, d)) {
            adios(scene, e, e == n1 ? util.vector().of(1.5, 1, 3.5) : e == n2 ? util.vector().of(7.5, 1, 2.5) : alto);
            scene.idle(6);
        }
        scene.world().showSection(util.select().position(salida), Direction.DOWN);
        scene.idle(10);
        texto(scene, "Sal por el círculo de luz y te lo llevas todo, con un premio. Si caes antes, solo te queda la tercera parte de los datos", util.vector().of(2.5, 2, 6.5), true);
        scene.markAsFinished();
    }
}
