package com.voltaje.cromo.ponder;

import java.util.function.Consumer;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.CromoRegistro;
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
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
        texto(scene, "Haz clic derecho para tumbarte. Se abre la pantalla con las diez partes de tu cuerpo", encima, true);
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
}
