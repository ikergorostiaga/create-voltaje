package com.voltaje.ponder;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.calentador.CalentadorBlock;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.WorldSectionElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda. Cada texto de .text("...") tiene su traducción en
 * assets/voltaje/lang/*.json con la clave voltaje.ponder.<escena>.text_N
 */
public class VoltajePonderScenes {

    /** Muestra el suelo y luego los bloques de la fila z=2, de x=desde a x=hasta. */
    private static void intro(CreateSceneBuilder scene, SceneBuildingUtil util, int from, int to, int y) {
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        for (int x = from; x <= to; x++) {
            scene.world().showSection(util.select().position(x, y, 2), Direction.DOWN);
            scene.idle(5);
        }
        scene.idle(10);
    }

    public static void dinamo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("dinamo", "Generar energía con el Dínamo");
        intro(scene, util, 0, 4, 1);
        BlockPos dinamo = util.grid().at(2, 1, 2);
        BlockPos cable = util.grid().at(1, 1, 2);

        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 4, 1, 2), 32);
        scene.effects().rotationSpeedIndicator(dinamo);
        scene.overlay().showText(70)
                .text("El Dínamo convierte la rotación de Create en energía FE")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(dinamo));
        scene.idle(80);

        scene.overlay().showText(70)
                .text("Por cada RPM consume 8 SU de estrés y genera 1 FE por tick")
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(dinamo, Direction.EAST));
        scene.idle(80);

        scene.overlay().showText(70)
                .text("La energía sale sola por las demás caras hacia cables y máquinas")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(cable));
        scene.idle(80);

        scene.overlay().showText(70)
                .text("Los cables de cobre se conectan solos y reparten la energía entre todas las máquinas de la red")
                .placeNearTarget()
                .pointAt(util.vector().topOf(util.grid().at(0, 1, 2)));
        scene.idle(80);
    }

    public static void motor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("motor_electrico", "Generar rotación con el Motor eléctrico");
        intro(scene, util, 0, 4, 1);
        BlockPos motor = util.grid().at(2, 1, 2);

        scene.overlay().showText(70)
                .text("El Motor eléctrico hace lo contrario que el dínamo: gasta FE y genera rotación")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(motor));
        scene.idle(30);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 4, 1, 2), 32);
        scene.effects().rotationSpeedIndicator(motor);
        scene.idle(50);

        Vec3 side = util.vector().blockSurface(motor, Direction.NORTH);
        scene.overlay().showControls(side, Pointing.DOWN, 60).rightClick();
        scene.overlay().showText(70)
                .text("La velocidad se elige en sus laterales, igual que en el motor creativo")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(side);
        scene.idle(80);
        scene.world().modifyKineticSpeed(util.select().fromTo(2, 1, 2, 4, 1, 2), f -> 2 * f);
        scene.effects().rotationSpeedIndicator(motor);
        scene.idle(20);

        scene.overlay().showText(70)
                .text("Gasta 2 FE por tick por cada RPM. Si se queda sin energía, se para")
                .placeNearTarget()
                .pointAt(util.vector().topOf(util.grid().at(0, 1, 2)));
        scene.idle(80);
    }

    public static void calentador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("calentador", "Calentar cubetas con el Calentador eléctrico");
        intro(scene, util, 0, 2, 1);
        BlockPos heater = util.grid().at(2, 1, 2);
        BlockPos basin = util.grid().at(2, 2, 2);

        scene.overlay().showText(70)
                .text("El Calentador eléctrico usa FE para dar calor, como un quemador de blaze")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(heater));
        scene.idle(30);
        scene.world().modifyBlock(heater, s -> s.setValue(CalentadorBlock.HEAT_LEVEL, HeatLevel.KINDLED), false);
        scene.idle(50);

        scene.world().showSection(util.select().position(basin), Direction.DOWN);
        scene.idle(10);
        scene.overlay().showText(70)
                .text("Pon una cubeta encima y podrás hacer las recetas que necesitan calor")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(basin));
        scene.idle(80);

        Vec3 face = util.vector().blockSurface(heater, Direction.NORTH);
        scene.overlay().showControls(face, Pointing.DOWN, 60).rightClick();
        scene.overlay().showText(70)
                .text("Clic derecho con la mano vacía cambia a supercalentado, que gasta 4 veces más")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(face);
        scene.idle(30);
        scene.world().modifyBlock(heater, s -> s.setValue(CalentadorBlock.HEAT_LEVEL, HeatLevel.SEETHING), false);
        scene.idle(50);
    }

    public static void bateriaYMedidor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bateria_medidor", "Guardar y medir energía");
        intro(scene, util, 1, 4, 1);
        BlockPos battery = util.grid().at(1, 1, 2);
        BlockPos meter = util.grid().at(2, 1, 2);

        scene.overlay().showText(70)
                .text("La Batería guarda la energía que sobra. Entra por cualquier cara...")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(battery));
        scene.idle(80);
        scene.overlay().showText(70)
                .text("...y sale por la cara del borne de cobre, que apunta hacia donde miras al colocarla")
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(battery, Direction.EAST));
        scene.idle(80);
        scene.overlay().showText(70)
                .text("Al romperla, la batería se guarda la energía que tenía")
                .placeNearTarget()
                .pointAt(util.vector().topOf(battery));
        scene.idle(80);

        scene.overlay().showText(70)
                .text("El Medidor se pone en medio del cable: la energía entra por detrás y sale por la flecha")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(meter));
        scene.idle(80);
        scene.overlay().showText(70)
                .text("Su aguja y las gafas del ingeniero muestran cuántos FE/t pasan, y un comparador da señal de redstone")
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(meter, Direction.NORTH));
        scene.idle(80);
    }

    public static void horno(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("horno_electrico", "Fundir con el Horno eléctrico");
        intro(scene, util, 1, 4, 1);
        BlockPos furnace = util.grid().at(4, 1, 2);

        scene.overlay().showText(70)
                .text("El Horno eléctrico funde cualquier cosa de un horno normal, pero con FE y el doble de rápido")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(furnace));
        scene.idle(30);
        scene.world().modifyBlock(furnace, s -> s.setValue(com.voltaje.horno.HornoBlock.LIT, true), false);
        scene.idle(50);

        Vec3 front = util.vector().blockSurface(furnace, Direction.SOUTH);
        scene.overlay().showControls(front, Pointing.DOWN, 60).rightClick();
        scene.overlay().showText(70)
                .text("Clic derecho con un objeto para meterlo, y con la mano vacía para sacar lo fundido")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(front);
        scene.idle(80);
        scene.overlay().showText(70)
                .text("Las tolvas, embudos y brazos de Create meten por arriba y los lados, y sacan por abajo")
                .placeNearTarget()
                .pointAt(util.vector().topOf(furnace));
        scene.idle(80);
    }

    public static void tesla(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bobina_tesla", "Defender la base con la Bobina Tesla");
        intro(scene, util, 2, 2, 1);
        scene.world().showSection(util.select().position(2, 2, 2), Direction.DOWN);
        scene.idle(15);
        BlockPos coil = util.grid().at(2, 2, 2);

        scene.overlay().showText(70)
                .text("La Bobina Tesla lanza rayos a los monstruos que se acercan, gastando mucha energía")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().topOf(coil));
        scene.idle(80);
        scene.overlay().showText(70)
                .text("También carga los objetos eléctricos de otros mods que lleven los jugadores cercanos")
                .placeNearTarget()
                .pointAt(util.vector().topOf(coil));
        scene.idle(80);
        scene.overlay().showText(70)
                .text("Con una señal de redstone se apaga")
                .attachKeyFrame()
                .placeNearTarget()
                .pointAt(util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.NORTH));
        scene.idle(80);
    }

    /** Muestra el suelo y luego todo lo que hay encima de golpe. */
    private static void introTodo(CreateSceneBuilder scene, SceneBuildingUtil util) {
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
    }

    private static void texto(CreateSceneBuilder scene, String text, Vec3 donde, boolean clave) {
        var t = scene.overlay().showText(70).text(text).placeNearTarget().pointAt(donde);
        if (clave)
            t.attachKeyFrame();
        scene.idle(80);
    }

    public static void panelSolar(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("panel_solar", "Energía gratis con el Panel solar");
        introTodo(scene, util);
        BlockPos panel = util.grid().at(2, 1, 2);
        texto(scene, "El Panel solar genera un poco de energía gratis durante el día", util.vector().topOf(panel), true);
        texto(scene, "Necesita ver el cielo: de noche, con lluvia o con un techo encima no genera nada", util.vector().topOf(panel), false);
        texto(scene, "Suelta la energía por abajo y por los lados, a cables o máquinas", util.vector().topOf(util.grid().at(1, 1, 2)), true);
    }

    public static void generador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("generador_combustion", "Quemar combustible con el Generador");
        introTodo(scene, util);
        BlockPos gen = util.grid().at(2, 1, 2);
        texto(scene, "El Generador de combustión quema lo mismo que un horno y lo convierte en FE", util.vector().topOf(gen), true);
        scene.world().modifyBlock(gen, st -> st.setValue(com.voltaje.generador.GeneradorBlock.LIT, true), false);
        Vec3 front = util.vector().blockSurface(gen, Direction.SOUTH);
        scene.overlay().showControls(front, Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho para abrir su pantalla y meter el combustible. Mientras arde da 40 FE/t", front, true);
        texto(scene, "Suelta la energía por todas sus caras menos la de delante", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void electroiman(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("electroiman", "Juntar animales y monstruos con el Electroimán");
        introTodo(scene, util);
        BlockPos iman = util.grid().at(2, 1, 2);
        var vaca = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.COW, util.vector().topOf(util.grid().at(0, 0, 0)), 315));
        var oveja = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.SHEEP, util.vector().topOf(util.grid().at(4, 0, 4)), 135));
        var zombi = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.ZOMBIE, util.vector().topOf(util.grid().at(4, 0, 0)), 45));
        scene.idle(10);
        texto(scene, "Con energía, el Electroimán atrae hacia él a los animales y monstruos que haya a 6 bloques", util.vector().topOf(iman), true);
        for (int k = 0; k < 10; k++) {
            scene.world().modifyEntity(vaca, e -> acercar(e, 1.6, 1.6));
            scene.world().modifyEntity(oveja, e -> acercar(e, 3.4, 3.4));
            scene.world().modifyEntity(zombi, e -> acercar(e, 3.4, 1.6));
            scene.idle(3);
        }
        texto(scene, "Sirve para juntar animales en un corral o llevar monstruos hasta el matadero. A los jugadores y a las mascotas no les hace nada", util.vector().topOf(iman), false);
        scene.overlay().showControls(util.vector().topOf(iman), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho cambia a quién atrae: a todos, solo a los animales o solo a los monstruos", util.vector().topOf(iman), true);
        texto(scene, "Gasta 10 FE/t. Con una señal de redstone se apaga", util.vector().topOf(iman), false);
    }

    /** Mueve un bicho de la escena un trozo hacia (x, z). */
    private static void acercar(net.minecraft.world.entity.Entity e, double x, double z) {
        e.setPos(e.getX() + (x - e.getX()) * 0.25, e.getY(), e.getZ() + (z - e.getZ()) * 0.25);
    }

    public static void trituradora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trituradora", "Triturar con la Trituradora eléctrica");
        introTodo(scene, util);
        BlockPos tri = util.grid().at(2, 1, 2);
        texto(scene, "La Trituradora hace las recetas de las ruedas trituradoras de Create en un solo bloque", util.vector().topOf(tri), true);
        scene.world().modifyBlock(tri, st -> st.setValue(com.voltaje.trituradora.TrituradoraBlock.LIT, true), false);
        texto(scene, "Gasta 40 FE/t. Clic derecho abre su pantalla, con 9 huecos de salida", util.vector().blockSurface(tri, Direction.SOUTH), false);
        texto(scene, "Los embudos y tolvas meten por arriba y los lados, y sacan por abajo", util.vector().topOf(tri), true);
    }

    public static void antena(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("antena", "Mandar energía sin cables con las Antenas");
        introTodo(scene, util);
        BlockPos emisora = util.grid().at(1, 1, 1);
        BlockPos receptora = util.grid().at(3, 1, 3);
        texto(scene, "Las antenas emisoras (luz roja) reciben energía y la mandan sin cables...", util.vector().topOf(emisora), true);
        texto(scene, "...a todas las antenas receptoras (luz verde) del mismo canal, hasta a 256 bloques", util.vector().topOf(receptora), false);
        scene.overlay().showControls(util.vector().topOf(emisora), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho cambia el canal (del 1 al 16). Agachado + clic derecho cambia entre emisora y receptora", util.vector().topOf(emisora), true);
    }

    public static void cargador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cargador", "Cargar herramientas con el Cargador");
        introTodo(scene, util);
        BlockPos c = util.grid().at(2, 1, 2);
        texto(scene, "Pon el taladro o la batería portátil en el hueco del Cargador y se cargarán solos", util.vector().topOf(c), true);
        texto(scene, "Necesita que le llegue energía, por cable o pegado a una batería", util.vector().topOf(util.grid().at(1, 1, 2)), false);
    }

    public static void cables(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cables_niveles", "Cables de cobre, oro y superconductores");
        introTodo(scene, util);
        texto(scene, "Hay tres cables y todos se unen entre sí. El de cobre deja pasar hasta 10.000 FE/t", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        texto(scene, "El de oro, hasta 50.000 FE/t. Se hace rodeando una lámina de oro con 8 cables de cobre", util.vector().topOf(util.grid().at(2, 1, 2)), true);
        texto(scene, "El superconductor, hasta 1.000.000 FE/t. Se hace en la mezcladora de Create", util.vector().topOf(util.grid().at(3, 1, 2)), true);
        texto(scene, "El límite que cuenta es el del cable por el que entra la energía", util.vector().topOf(util.grid().at(2, 1, 2)), false);
    }

    public static void motorPotente(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("motor_potente", "Mucha más fuerza con el Motor potente");
        intro(scene, util, 0, 4, 1);
        BlockPos motor = util.grid().at(2, 1, 2);
        scene.world().setKineticSpeed(util.select().fromTo(2, 1, 2, 4, 1, 2), 64);
        scene.effects().rotationSpeedIndicator(motor);
        texto(scene, "El Motor potente es la versión grande del Motor eléctrico: aguanta 4 veces más carga (32 SU por RPM)", util.vector().topOf(motor), true);
        texto(scene, "A cambio gasta 6 FE por tick por cada RPM, así que necesita una buena fuente de energía", util.vector().topOf(util.grid().at(0, 1, 2)), false);
        Vec3 side = util.vector().blockSurface(motor, Direction.NORTH);
        scene.overlay().showControls(side, Pointing.DOWN, 60).rightClick();
        texto(scene, "La velocidad se elige igual que en el Motor eléctrico, desde sus laterales", side, true);
    }

    public static void bomba(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bomba_electrica", "Mover fluidos con la Bomba eléctrica");
        introTodo(scene, util);
        BlockPos bomba = util.grid().at(2, 1, 2);
        texto(scene, "La Bomba eléctrica mueve fluidos por las tuberías de Create como una bomba mecánica, pero sin rotación", util.vector().topOf(bomba), true);
        scene.world().modifyBlock(bomba, st -> st.setValue(com.voltaje.bomba.BombaElectricaBlock.ACTIVA, true), false);
        texto(scene, "Con energía empuja el fluido hacia la cara de la flecha, como una bomba girando a 128 RPM. Gasta 60 FE/t", util.vector().blockSurface(bomba, Direction.EAST), true);
        texto(scene, "La energía le entra por los lados. Con una señal de redstone se para", util.vector().topOf(util.grid().at(2, 1, 1)), false);
        Vec3 top = util.vector().topOf(bomba);
        scene.overlay().showControls(top, Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho con la mano vacía abre una pantalla para elegir por dónde aspira y por dónde empuja: la bomba gira sola", top, false);
    }

    public static void pararrayos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("pararrayos_electrico", "Cazar rayos con el Pararrayos eléctrico");
        introTodo(scene, util);
        BlockPos para = util.grid().at(2, 1, 2);
        BlockPos rod = util.grid().at(2, 2, 2);
        texto(scene, "Pon un pararrayos normal justo encima del Pararrayos eléctrico", util.vector().topOf(rod), true);
        scene.world().modifyBlock(rod, st -> st.setValue(net.minecraft.world.level.block.LightningRodBlock.POWERED, true), false);
        scene.world().modifyBlock(para, st -> st.setValue(com.voltaje.pararrayos.PararrayosBlock.CARGADO, true), false);
        texto(scene, "Cada vez que le cae un rayo, guarda 500.000 FE de golpe", util.vector().topOf(para), true);
        scene.world().modifyBlock(rod, st -> st.setValue(net.minecraft.world.level.block.LightningRodBlock.POWERED, false), false);
        texto(scene, "En las tormentas, si ve el cielo, él mismo atrae rayos cada cierto tiempo", util.vector().topOf(rod), false);
        texto(scene, "Suelta la energía poco a poco por abajo y por los lados", util.vector().topOf(util.grid().at(3, 1, 2)), true);
    }

    public static void geotermico(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("generador_geotermico", "Energía de la lava con el Generador geotérmico");
        introTodo(scene, util);
        BlockPos geo = util.grid().at(2, 1, 2);
        scene.world().modifyBlock(geo, st -> st.setValue(com.voltaje.geotermico.GeotermicoBlock.LIT, true), false);
        scene.world().modifyBlock(util.grid().at(2, 1, 4), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "El Generador geotérmico saca energía del calor de la lava que lo toca, sin gastar nada", util.vector().topOf(geo), true);
        texto(scene, "Cada fuente de lava pegada da 15 FE/t. La lava que corre y los bloques de magma dan menos", util.vector().topOf(util.grid().at(1, 1, 2)), false);
        texto(scene, "Cuantas más caras tenga con lava, más genera. Suelta la energía por todas sus caras", util.vector().topOf(util.grid().at(2, 1, 3)), true);
    }

    public static void valla(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("valla_electrica", "Proteger tu base con la Valla eléctrica");
        introTodo(scene, util);
        BlockPos centro = util.grid().at(2, 1, 2);
        texto(scene, "La Valla eléctrica se une como una valla normal, y la energía pasa sola de un tramo a otro", util.vector().topOf(centro), true);
        for (int x = 0; x <= 4; x++)
            scene.world().modifyBlock(util.grid().at(x, 1, 2), st -> st.setValue(com.voltaje.valla.VallaElectricaBlock.ACTIVA, true), false);
        texto(scene, "Con energía, sus cables se iluminan y dan descargas a los monstruos que la tocan", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        texto(scene, "Cada descarga gasta 200 FE. A los jugadores no les hace daño (se puede cambiar en la configuración)", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    // ------------------------------------------------------------ v0.9: granjas, tubos y más

    private static void activar(CreateSceneBuilder scene, BlockPos pos) {
        scene.world().modifyBlock(pos, st -> st.setValue(com.voltaje.granja.MaquinaGranjaBlock.ACTIVA, true), false);
    }

    private static net.minecraft.world.entity.Entity animal(net.minecraft.world.level.Level w,
            net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Entity> tipo, Vec3 donde, float giro) {
        net.minecraft.world.entity.Entity e = tipo.create(w);
        if (e != null) {
            e.setPos(donde);
            e.setYRot(giro);
            e.setYHeadRot(giro);
            e.yRotO = giro;
        }
        return e;
    }

    public static void cosechadora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cosechadora", "Cosechar solo con la Cosechadora");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "La Cosechadora recoge los cultivos maduros que tiene alrededor, en un cuadrado de 9x9", util.vector().topOf(util.grid().at(0, 1, 0)), true);
        activar(scene, maq);
        for (int x = 0; x < 5; x++)
            for (int z = 0; z < 5; z++)
                if (x != 2 || z != 2)
                    scene.world().modifyBlock(util.grid().at(x, 1, z),
                            st -> st.hasProperty(net.minecraft.world.level.block.CropBlock.AGE) ? st.setValue(net.minecraft.world.level.block.CropBlock.AGE, 0) : st, false);
        texto(scene, "Después vuelve a plantar con una de las semillas que saca, así que el campo nunca se queda vacío", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        texto(scene, "Lo recogido lo mete en el cofre o inventario que tenga pegado. Si no hay, lo guarda dentro", util.vector().topOf(util.grid().at(2, 2, 2)), true);
        texto(scene, "Gasta 100 FE por planta. Vale para trigo, zanahorias, patatas, remolacha, verrugas, cacao, bayas, calabazas, sandías, caña, cactus y bambú", util.vector().topOf(maq), false);
    }

    public static void acelerador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("acelerador_cultivos", "Hacer crecer las plantas más rápido");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Acelerador de cultivos hace que las plantas de su alrededor (9x9) crezcan mucho más rápido", util.vector().topOf(maq), true);
        activar(scene, maq);
        for (int x = 0; x < 5; x++)
            for (int z = 0; z < 5; z++)
                if (x != 2 || z != 2)
                    scene.world().modifyBlock(util.grid().at(x, 1, z),
                            st -> st.hasProperty(net.minecraft.world.level.block.CropBlock.AGE) ? st.setValue(net.minecraft.world.level.block.CropBlock.AGE, 5) : st, false);
        texto(scene, "Funciona con cultivos, brotes de árbol, caña, cactus y verrugas. Gasta 40 FE/t mientras trabaja", util.vector().topOf(util.grid().at(3, 1, 3)), true);
        texto(scene, "Ponlo junto a una Cosechadora y tendrás una granja que no para", util.vector().topOf(maq), false);
    }

    public static void criadora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("criadora", "Criar animales con la Criadora");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.COW, util.vector().topOf(util.grid().at(0, 0, 1)), 90));
        scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.COW, util.vector().topOf(util.grid().at(0, 0, 3)), 120));
        scene.idle(10);
        texto(scene, "Mete en la Criadora la comida de los animales: trigo para vacas y ovejas, zanahorias para cerdos, semillas para gallinas...", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Cada poco tiempo da de comer a dos animales iguales que tenga cerca (9x9) para que tengan una cría", util.vector().topOf(util.grid().at(0, 1, 2)), true);
        scene.world().createEntity(w -> {
            net.minecraft.world.entity.Entity e = animal(w, net.minecraft.world.entity.EntityType.COW, util.vector().topOf(util.grid().at(1, 0, 2)), 90);
            if (e instanceof net.minecraft.world.entity.AgeableMob m)
                m.setAge(-24000);
            return e;
        });
        texto(scene, "Gasta 200 FE por cada animal que alimenta, y se para sola si ya hay 16 animales o más", util.vector().topOf(maq), false);
    }

    public static void esquiladora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("esquiladora", "Lana y leche con la Esquiladora");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        var oveja = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.SHEEP, util.vector().topOf(util.grid().at(0, 0, 2)), 270));
        scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.COW, util.vector().topOf(util.grid().at(4, 0, 2)), 90));
        scene.idle(10);
        texto(scene, "La Esquiladora esquila sola a las ovejas que tiene cerca (9x9)", util.vector().topOf(util.grid().at(0, 1, 2)), true);
        activar(scene, maq);
        scene.world().modifyEntity(oveja, e -> {
            if (e instanceof net.minecraft.world.entity.animal.Sheep s)
                s.setSheared(true);
        });
        scene.world().createItemEntity(util.vector().topOf(util.grid().at(1, 0, 2)), Vec3.ZERO,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WHITE_WOOL, 2));
        texto(scene, "Si le metes cubos vacíos, también ordeña a las vacas y te da cubos de leche", util.vector().topOf(util.grid().at(4, 1, 2)), true);
        texto(scene, "Recoge la lana y los huevos que haya por el suelo y lo mete todo en el cofre de al lado. Gasta 150 FE cada vez", util.vector().topOf(util.grid().at(2, 2, 2)), false);
    }

    public static void taladora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("taladora", "Madera sin parar con la Taladora");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(1, 1, 2);
        texto(scene, "Pon brotes en la Taladora: los planta a su alrededor, uno cada 3 bloques, a su misma altura", util.vector().topOf(util.grid().at(1, 1, 0)), true);
        texto(scene, "Usa el acelerador de cultivos o polvo de hueso para que crezcan antes", util.vector().topOf(maq), false);
        activar(scene, maq);
        texto(scene, "Cuando un árbol ha crecido, lo tala entero de golpe: troncos y hojas", util.vector().topOf(util.grid().at(3, 4, 2)), true);
        scene.world().hideSection(util.select().fromTo(2, 1, 1, 4, 5, 3), Direction.UP);
        scene.idle(15);
        texto(scene, "La madera, las manzanas y los brotes van al cofre de al lado. Gasta 40 FE por bloque cortado", util.vector().topOf(util.grid().at(1, 2, 2)), false);
    }

    public static void tubos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("tubos_objetos", "Mover objetos con los Tubos");
        introTodo(scene, util);
        BlockPos saca = util.grid().at(1, 1, 2);
        texto(scene, "Los Tubos de objetos llevan objetos de un inventario a otro, como los cables llevan energía", util.vector().topOf(util.grid().at(2, 1, 2)), true);
        texto(scene, "La cara azul (con el aro) saca objetos del cofre pegado. Las demás caras que tocan un inventario meten objetos en él", util.vector().blockSurface(saca, Direction.WEST), true);
        scene.overlay().showControls(util.vector().topOf(saca), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho con la mano vacía abre la pantalla de caras: cada clic cambia esa cara entre meter, sacar o nada", util.vector().topOf(saca), true);
        texto(scene, "Hay tres niveles: cobre (8 objetos cada segundo), oro (32 cada medio segundo) y superrápido (64 cada 2 ticks)", util.vector().topOf(util.grid().at(3, 1, 2)), true);
        texto(scene, "El Tubo con filtro solo deja pasar lo que diga el filtro de Create que le pongas dentro (clic derecho para abrirlo)", util.vector().topOf(util.grid().at(2, 1, 2)), false);
    }

    public static void antenaObjetos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("antena_objetos", "Mandar objetos sin tubos con la Antena de objetos");
        introTodo(scene, util);
        BlockPos emisora = util.grid().at(2, 1, 1);
        BlockPos receptora = util.grid().at(2, 1, 3);
        texto(scene, "Lo que entre en una Antena de objetos emisora (con un tubo, una tolva o un embudo)...", util.vector().topOf(emisora), true);
        texto(scene, "...aparece en las antenas receptoras del mismo canal, que lo meten en el inventario que tengan pegado", util.vector().topOf(receptora), true);
        scene.overlay().showControls(util.vector().topOf(emisora), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho: cambiar de canal. Agachado + clic derecho: cambiar entre emisora y receptora", util.vector().topOf(emisora), true);
        texto(scene, "No importa la distancia, pero gasta 10 FE por cada objeto que manda", util.vector().topOf(receptora), false);
    }

    public static void excavadora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("excavadora", "Cavar una mina entera con la Excavadora");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 2, 2);
        texto(scene, "La Excavadora cava todo lo que tiene debajo, en un cuadrado de 9x9, capa a capa hasta abajo del todo", util.vector().topOf(maq), true);
        activar(scene, maq);
        for (int x = 0; x < 5; x++) {
            scene.world().destroyBlock(util.grid().at(x, 1, 0));
            scene.idle(4);
        }
        for (int x = 4; x >= 0; x--) {
            scene.world().destroyBlock(util.grid().at(x, 1, 1));
            scene.idle(4);
        }
        scene.world().hideSection(util.select().fromTo(0, 1, 2, 4, 1, 4), Direction.DOWN);
        scene.idle(15);
        texto(scene, "Todo lo que saca va al cofre de encima. Se salta los líquidos, la roca madre y los bloques con inventario", util.vector().topOf(util.grid().at(2, 3, 2)), true);
        texto(scene, "Gasta 200 FE por bloque. Con una señal de redstone se para", util.vector().topOf(maq), false);
    }

    public static void molino(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("molino_viento", "Energía del viento con el Molino");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 2, 2);
        texto(scene, "El Molino de viento genera energía gratis con el viento", util.vector().topOf(maq), true);
        scene.world().modifyBlockEntityNBT(util.select().position(maq), com.voltaje.molino.MolinoBlockEntity.class,
                nbt -> nbt.putInt("Generando", 40));
        scene.world().modifyBlock(util.grid().at(2, 1, 0), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "Cuanto más alto lo pongas, más genera: nada por debajo de Y=64 y el máximo (60 FE/t) a partir de Y=160", util.vector().topOf(maq), true);
        texto(scene, "Necesita aire alrededor: los bloques que tenga cerca le quitan viento. Con lluvia y tormenta genera más", util.vector().blockSurface(maq, Direction.EAST), true);
        texto(scene, "Las aspas salen por delante. La energía sale por todas las demás caras", util.vector().topOf(util.grid().at(2, 1, 1)), false);
    }

    // ------------------------------------------------------------ v0.10

    public static void cargadorChunks(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cargador_chunks", "Mantener chunks cargados");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        scene.world().modifyBlock(maq, st -> st.setValue(com.voltaje.chunks.CargadorChunksBlock.ACTIVA, true), false);
        texto(scene, "El Cargador de chunks mantiene cargados los chunks de su alrededor aunque no haya nadie cerca, así las máquinas y granjas siguen funcionando", util.vector().topOf(maq), true);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho con la mano vacía: cambiar el tamaño, desde solo su chunk hasta 5x5 chunks", util.vector().topOf(maq), true);
        texto(scene, "Gasta 10 FE/t por cada chunk cargado (un 5x5 son 250 FE/t). Sin energía o con una señal de redstone se apaga", util.vector().topOf(util.grid().at(2, 1, 3)), false);
    }

    public static void enriquecedora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("enriquecedora", "Más lingotes con la Enriquecedora");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "La Enriquecedora lava los minerales y saca muchos más lingotes que un horno", util.vector().blockSurface(maq, Direction.WEST), true);
        activar(scene, maq);
        texto(scene, "Cada bloque de mineral da 3 lingotes, y cada mineral en bruto (hierro en bruto, oro en bruto...) da 2", util.vector().blockSurface(maq, Direction.WEST), true);
        texto(scene, "Mete los minerales con un tubo, una tolva o a mano. Los lingotes van al inventario que tenga pegado. Gasta 60 FE/t", util.vector().topOf(util.grid().at(2, 2, 2)), false);
    }

    public static void cargadorInalambrico(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cargador_inalambrico", "Cargar sin cables");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        activar(scene, maq);
        texto(scene, "El Cargador inalámbrico carga las cosas eléctricas de los jugadores que estén a 16 bloques o menos", util.vector().topOf(maq), true);
        texto(scene, "Carga la armadura eléctrica, el taladro, la motosierra, el jetpack, el lanzarrayos... hasta 1.000 FE/t a cada uno", util.vector().topOf(maq), false);
    }

    public static void autocrafteo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("autocrafteo", "Fabricar solo con el Autocrafteo");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Autocrafteo fabrica solo cualquier receta de la mesa de crafteo", util.vector().topOf(maq), true);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick();
        texto(scene, "En su pantalla pon la receta en la cuadrícula de la izquierda (uno de cada, no se gastan)", util.vector().topOf(maq), true);
        texto(scene, "Los ingredientes van en los huecos de la derecha: mételos a mano o con tubos, tolvas y embudos", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        activar(scene, maq);
        texto(scene, "Fabrica cada medio segundo mientras tenga ingredientes. El resultado va al inventario pegado. 200 FE por crafteo", util.vector().topOf(util.grid().at(2, 2, 2)), false);
    }

    public static void almacen(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("almacen", "Guardar mucho con el Almacén");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        activar(scene, maq);
        texto(scene, "El Almacén eléctrico guarda hasta 64 objetos distintos, con 32.768 de cada uno", util.vector().topOf(maq), true);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho abre su pantalla, con un buscador arriba. Clic: coger un montón. Clic derecho: coger uno. Mayúsculas + clic: al inventario", util.vector().topOf(maq), true);
        texto(scene, "Los tubos, tolvas y embudos también meten y sacan cosas. Necesita 5 FE/t para funcionar", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        texto(scene, "Al romperlo no pierdes nada: se lleva todo dentro", util.vector().topOf(maq), false);
    }

    public static void matadero(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("matadero", "Granja de monstruos con el Matadero");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.ZOMBIE, util.vector().topOf(maq), 180));
        scene.idle(10);
        activar(scene, maq);
        texto(scene, "El Matadero golpea a los monstruos que tiene encima (5x5) como si fuera un jugador, así sueltan todo y dan experiencia", util.vector().topOf(maq).add(0, 1, 0), true);
        texto(scene, "Recoge lo que sueltan y lo mete en el inventario pegado, o lo guarda dentro", util.vector().topOf(util.grid().at(2, 1, 3)), true);
        scene.overlay().showControls(util.vector().blockSurface(maq, Direction.WEST), Pointing.LEFT, 60).rightClick();
        texto(scene, "También guarda la experiencia: clic derecho para cogerla. Gasta 300 FE por golpe", util.vector().blockSurface(maq, Direction.WEST), false);
    }

    public static void hidrogeno(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hidrogeno", "Energía con hidrógeno");
        introTodo(scene, util);
        BlockPos elec = util.grid().at(1, 1, 2);
        BlockPos gen = util.grid().at(2, 1, 2);
        activar(scene, elec);
        texto(scene, "El Electrolizador convierte agua en hidrógeno gastando 100 FE/t", util.vector().topOf(elec), true);
        texto(scene, "El agua le puede llegar por tuberías de Create, o ponle una fuente de agua al lado y la coge sola", util.vector().topOf(util.grid().at(0, 1, 2)), true);
        activar(scene, gen);
        scene.world().modifyBlock(util.grid().at(3, 1, 2), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "El hidrógeno sale solo al Generador de hidrógeno que tenga pegado, o a tuberías y tanques de Create", util.vector().topOf(gen), true);
        texto(scene, "El Generador lo quema y da 120 FE/t. Sirve para guardar energía en tanques y llevarla lejos por tuberías", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void teletransportador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("teletransportador", "Viajar con el Teletransportador");
        introTodo(scene, util);
        BlockPos a = util.grid().at(1, 1, 1);
        BlockPos b = util.grid().at(3, 1, 3);
        activar(scene, a);
        activar(scene, b);
        scene.overlay().showControls(util.vector().topOf(a), Pointing.DOWN, 60).rightClick();
        texto(scene, "Pon dos Teletransportadores en el mismo canal y haz clic derecho en uno para viajar al otro", util.vector().topOf(a), true);
        texto(scene, "Agachado + clic derecho: cambiar de canal (hay 16). Si hay más de dos en un canal, vas al siguiente", util.vector().topOf(b), true);
        texto(scene, "Cada viaje gasta 5.000 FE más 20 FE por bloque. A otra dimensión cuesta 100.000 FE", util.vector().topOf(util.grid().at(1, 1, 2)), false);
    }
    // ------------------------------------------------------------------ v0.11

    public static void ascensor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("ascensor", "Montar un ascensor");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        scene.world().showSection(util.select().fromTo(0, 1, 3, 4, 5, 4), Direction.DOWN);
        scene.idle(20);
        BlockPos rail = util.grid().at(2, 5, 3);
        texto(scene, "Pon el Raíl de ascensor en una pared, de abajo arriba, por toda la altura que tenga que subir", util.vector().blockSurface(rail, Direction.NORTH), true);
        ElementLink<WorldSectionElement> cabina = scene.world().showIndependentSection(util.select().fromTo(1, 1, 0, 3, 2, 2), Direction.DOWN);
        scene.idle(20);
        BlockPos motor = util.grid().at(2, 1, 2);
        texto(scene, "Delante del raíl va el Motor de ascensor, y a su alrededor se monta la cabina", util.vector().topOf(motor), true);
        texto(scene, "Une la cabina al motor con el Pegamento de Create: todo lo pegado viaja con el motor arriba y abajo", util.vector().topOf(util.grid().at(1, 1, 1)), true);
        BlockPos sensorAbajo = util.grid().at(1, 1, 3);
        BlockPos sensorArriba = util.grid().at(1, 4, 3);
        texto(scene, "En cada piso pon un Sensor de piso al lado del raíl, a la altura a la que tiene que parar el motor", util.vector().blockSurface(sensorArriba, Direction.NORTH), true);
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(0, 4, 3), Direction.WEST), Pointing.LEFT, 40).rightClick();
        texto(scene, "Un botón, una palanca o cualquier señal de redstone en el sensor llama al ascensor a ese piso", util.vector().blockSurface(sensorArriba, Direction.NORTH), true);
        scene.world().modifyBlock(sensorAbajo, st -> st.setValue(com.voltaje.ascensor.SensorPisoBlock.ACTIVO, false), false);
        scene.world().moveSection(cabina, util.vector().of(0, 3, 0), 60);
        scene.idle(65);
        scene.world().modifyBlock(sensorArriba, st -> st.setValue(com.voltaje.ascensor.SensorPisoBlock.ACTIVO, true), false);
        texto(scene, "Al llegar, el sensor de ese piso da señal de redstone: sirve para abrir puertas o encender luces", util.vector().blockSurface(sensorArriba, Direction.NORTH), true);
        texto(scene, "En la cabina va la Botonera: clic derecho sube un piso y agachado + clic derecho baja uno", util.vector().topOf(util.grid().at(3, 4, 0)), true);
        texto(scene, "Cada viaje gasta 500 FE más 50 FE por bloque. El motor se recarga por cable mientras está parado", util.vector().topOf(util.grid().at(2, 4, 2)), false);
    }

    public static void reactor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("reactor", "El reactor de fusión");
        introTodo(scene, util);
        BlockPos ctrl = util.grid().at(2, 2, 1);
        texto(scene, "El Reactor de fusión es un cubo hueco de 3x3x3 hecho de Carcasa del reactor (o Cristal del reactor)", util.vector().topOf(util.grid().at(2, 3, 2)), true);
        texto(scene, "En el centro de una cara va el Controlador, mirando hacia fuera. El hueco del centro tiene que quedar vacío", util.vector().blockSurface(ctrl, Direction.NORTH), true);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.reactor.ReactorControladorBlock.FORMADO, true), false);
        formar(scene, util.grid().at(1, 1, 1), util.grid().at(3, 3, 3));
        texto(scene, "Al montarse bien, todos sus bloques cambian de aspecto y se ven como una sola máquina grande", util.vector().topOf(util.grid().at(2, 3, 2)), true);
        texto(scene, "Para encenderlo necesita una chispa: 1.000.000 FE guardados, que le llegan por cables a cualquier carcasa", util.vector().blockSurface(ctrl, Direction.NORTH), true);
        activar(scene, util.grid().at(0, 2, 2));
        texto(scene, "El hidrógeno entra por la carcasa: de un Electrolizador pegado o con tuberías de Create", util.vector().topOf(util.grid().at(0, 2, 2)), true);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.reactor.ReactorControladorBlock.ACTIVA, true), false);
        texto(scene, "Encendido quema 20 mB de hidrógeno por tick y da 4.000 FE/t, que salen por todos sus lados a cables y máquinas", util.vector().topOf(util.grid().at(4, 2, 2)), true);
        texto(scene, "Si se queda sin hidrógeno o le llega una señal de redstone, se apaga y hay que darle la chispa otra vez", util.vector().blockSurface(ctrl, Direction.NORTH), false);
    }

    public static void invernadero(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("invernadero", "Cultivar con el Invernadero");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Invernadero eléctrico cultiva sin tierra ni sol: pon semillas, brotes o plantas en sus 3 huecos", util.vector().blockSurface(maq, Direction.WEST), true);
        activar(scene, maq);
        texto(scene, "No se gastan: cada 30 segundos da la cosecha de cada una (trigo, zanahorias, calabazas, madera de los brotes...)", util.vector().blockSurface(maq, Direction.WEST), true);
        texto(scene, "La cosecha va al inventario pegado. Gasta 40 FE/t y acepta mejoras de velocidad y eficiencia", util.vector().topOf(util.grid().at(2, 2, 2)), false);
    }

    public static void reciclador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("reciclador", "Reciclar la basura");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        activar(scene, maq);
        texto(scene, "El Reciclador se come cualquier objeto que le sobre: tierra, piedra, flechas, carne podrida...", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        texto(scene, "De cada objeto hay un 50% de sacar Chatarra. Con 9 de chatarra se fabrica una Caja de chatarra", util.vector().topOf(util.grid().at(2, 2, 2)), true);
        texto(scene, "Clic derecho con la Caja de chatarra en la mano para abrirla: sale un material al azar (hierro, cobre, oro... ¡y a veces un diamante!)", util.vector().topOf(maq), false);
    }

    public static void escudo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("escudo", "Protegerse con el Escudo de energía");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        activar(scene, maq);
        texto(scene, "Mientras tiene energía, el Escudo de energía no deja que aparezcan monstruos a 16 bloques de él", util.vector().topOf(maq), true);
        var zombi = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.ZOMBIE, util.vector().topOf(util.grid().at(1, 0, 1)), 135));
        scene.idle(20);
        scene.world().modifyEntity(zombi, e -> e.setPos(e.getX() - 0.8, e.getY(), e.getZ() - 0.8));
        texto(scene, "Y a los que entran los echa a empujones (50 FE cada uno). Encendido gasta 50 FE/t", util.vector().topOf(util.grid().at(1, 1, 1)), true);
        texto(scene, "Con mejoras de área llega más lejos. Una señal de redstone lo apaga", util.vector().topOf(maq), false);
    }

    public static void terminal(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("terminal", "Vigilar la energía con el Terminal");
        introTodo(scene, util);
        BlockPos t = util.grid().at(1, 1, 2);
        texto(scene, "El Terminal de energía se pone pegado a un cable y te enseña toda esa red", util.vector().blockSurface(t, Direction.NORTH), true);
        scene.overlay().showControls(util.vector().blockSurface(t, Direction.NORTH), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho: una pantalla con la carga de las baterías, lo que entra y sale, y cuánto falta para llenarse o vaciarse", util.vector().blockSurface(t, Direction.NORTH), true);
        texto(scene, "Con las gafas de Create también ves el resumen", util.vector().topOf(t), false);
    }

    public static void mejoras(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("mejoras", "Mejoras para las máquinas");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick()
                .withItem(new net.minecraft.world.item.ItemStack(com.voltaje.VoltajeItems.MEJORA_VELOCIDAD.get()));
        texto(scene, "Las mejoras se ponen haciendo clic derecho con ellas en una máquina (hasta 4 de cada tipo)", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Velocidad: trabaja una vez más por tick. Área: amplía su zona de trabajo. Eficiencia: gasta un 20% menos de energía", util.vector().topOf(maq), true);
        texto(scene, "Al romper la máquina recuperas las mejoras. Con las gafas ves cuáles tiene puestas", util.vector().topOf(maq), false);
    }
    // ---- v0.12 ----

    public static void hornoArco(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("horno_arco", "Hacer acero en el Horno de arco");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Horno de arco funde hierro con carbón usando un arco eléctrico", util.vector().blockSurface(maq, Direction.WEST), true);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick()
                .withItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT));
        texto(scene, "Arriba va el lingote de hierro y abajo el carbón (o carbón vegetal). Cada pareja da un Lingote de acero", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Gasta 80 FE/t y tarda 10 segundos por lingote. Los embudos y tubos meten cada cosa en su hueco", util.vector().topOf(util.grid().at(2, 2, 2)), true);
        texto(scene, "El acero se usa para las máquinas más avanzadas: torreta, replicador, drones...", util.vector().topOf(maq), false);
    }

    public static void interruptores(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("interruptores", "Controlar los cables: relé y disyuntor");
        introTodo(scene, util);
        BlockPos rele = util.grid().at(2, 1, 1);
        BlockPos palanca = util.grid().at(2, 1, 0);
        BlockPos lampara1 = util.grid().at(4, 1, 1);
        BlockPos dis = util.grid().at(2, 1, 3);
        BlockPos lampara2 = util.grid().at(4, 1, 3);
        texto(scene, "El Relé y el Disyuntor se ponen en medio de un cable. La energía entra por detrás y sale por delante", util.vector().topOf(rele), true);
        scene.world().modifyBlock(palanca, st -> st.setValue(net.minecraft.world.level.block.LeverBlock.POWERED, true), false);
        scene.world().modifyBlock(rele, st -> st.setValue(com.voltaje.interruptor.InterruptorBlock.CERRADO, true), false);
        scene.world().modifyBlock(lampara1, st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "El Relé solo deja pasar la energía mientras le llega una señal de redstone", util.vector().topOf(palanca), true);
        scene.overlay().showControls(util.vector().topOf(dis), Pointing.DOWN, 60).rightClick();
        texto(scene, "El Disyuntor deja pasar hasta un límite. Clic derecho para cambiarlo (de 100 a 1.000.000 FE/t)", util.vector().topOf(dis), true);
        scene.world().modifyBlock(dis, st -> st.setValue(com.voltaje.interruptor.InterruptorBlock.CERRADO, false), false);
        scene.world().modifyBlock(lampara2, st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, false), false);
        texto(scene, "Si se le pide más que el límite durante 2 segundos, salta y corta. Clic derecho para rearmarlo", util.vector().topOf(dis), false);
    }

    public static void torreta(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("torreta", "Defenderse con la Torreta láser");
        introTodo(scene, util);
        BlockPos t = util.grid().at(2, 1, 2);
        var zombi = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.ZOMBIE, util.vector().topOf(util.grid().at(0, 0, 0)), 135));
        texto(scene, "La Torreta láser dispara a los monstruos que ve a menos de 16 bloques", util.vector().topOf(t), true);
        scene.world().modifyEntity(zombi, net.minecraft.world.entity.Entity::discard);
        texto(scene, "Cada disparo gasta 400 FE y quita 3 corazones. Nunca dispara a jugadores ni animales", util.vector().topOf(t), true);
        texto(scene, "Necesita ver al monstruo: las paredes la tapan. Con una señal de redstone se apaga", util.vector().topOf(t), false);
    }

    public static void congelador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("congelador", "Hacer hielo con el Congelador");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        activar(scene, maq);
        texto(scene, "El Congelador hace hielo con agua: de una fuente de agua pegada o por tuberías de Create", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick()
                .withItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ICE));
        texto(scene, "Lo que pongas en su hueco lo congela más: hielo → hielo compacto → hielo azul", util.vector().topOf(maq), true);
        texto(scene, "También: cubo de agua → cubo de nieve en polvo, bola de nieve → bloque de nieve y cubo de lava → obsidiana", util.vector().topOf(util.grid().at(2, 2, 2)), false);
    }

    public static void replicador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("replicador", "Copiar objetos con el Replicador");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick()
                .withItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
        texto(scene, "El Replicador copia el objeto de su hueco de muestra, que no se gasta", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Cada copia de un objeto normal cuesta 500.000 FE. Los raros cuestan 4, 10 o 40 veces más", util.vector().topOf(util.grid().at(2, 1, 3)), true);
        texto(scene, "Copia el objeto limpio: sin encantamientos ni contenido. Lo creativo no se puede copiar", util.vector().topOf(util.grid().at(2, 2, 2)), false);
    }

    public static void drones(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("drones", "Repartir con Drones de transporte");
        introTodo(scene, util);
        BlockPos emi = util.grid().at(0, 1, 2);
        BlockPos rec = util.grid().at(4, 1, 2);
        texto(scene, "Pon una Plataforma de drones emisora (luz roja) al lado de un cofre con lo que quieras mandar", util.vector().topOf(emi), true);
        scene.overlay().showControls(util.vector().topOf(rec), Pointing.DOWN, 60).rightClick().whileSneaking();
        texto(scene, "Y una receptora (luz verde) donde lo quieras recibir. Agachado + clic derecho cambia entre las dos", util.vector().topOf(rec), true);
        scene.overlay().showControls(util.vector().topOf(rec), Pointing.DOWN, 60).rightClick();
        texto(scene, "Las dos tienen que estar en el mismo canal: clic derecho para cambiarlo (1 a 16)", util.vector().topOf(rec), true);
        texto(scene, "Un dron sale volando con hasta 64 objetos, los deja en la receptora y vuelve. Cuesta 200 FE más 10 FE por bloque", util.vector().topOf(util.grid().at(2, 1, 2)), false);
    }

    public static void neon(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("neon", "Decorar con Tubos de neón");
        introTodo(scene, util);
        texto(scene, "Los Tubos de neón se encienden con energía: 1 FE/t cada uno", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        BlockPos[] tubos = {util.grid().at(1, 1, 2), util.grid().at(2, 1, 2), util.grid().at(3, 1, 2),
                util.grid().at(4, 1, 2), util.grid().at(4, 2, 2), util.grid().at(4, 3, 2)};
        for (BlockPos p : tubos) {
            scene.world().modifyBlock(p, st -> st.setValue(com.voltaje.neon.NeonBlock.ENCENDIDO, true), false);
            scene.idle(4);
        }
        texto(scene, "Se pasan la energía de uno a otro, así que un letrero entero se enciende con un solo cable", util.vector().topOf(util.grid().at(4, 3, 2)), true);
        texto(scene, "Hay 16 colores, y un tubo se puede teñir de otro color en la mesa de trabajo", util.vector().topOf(util.grid().at(2, 1, 2)), false);
    }

    // ---- v0.13 ----

    private static net.minecraft.world.item.ItemStack pila(net.minecraft.world.level.ItemLike i) {
        return new net.minecraft.world.item.ItemStack(i);
    }

    public static void torre(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("torre", "Llevar energía lejos con Torres de alta tensión");
        introTodo(scene, util);
        BlockPos a = util.grid().at(0, 3, 0);
        BlockPos b = util.grid().at(4, 3, 4);
        BlockPos lampara = util.grid().at(3, 1, 4);
        texto(scene, "Las Torres de alta tensión llevan la energía por el aire, con cables colgantes de hasta 32 bloques", util.vector().topOf(a), true);
        scene.overlay().showControls(util.vector().topOf(a), Pointing.DOWN, 40).rightClick()
                .withItem(pila(com.voltaje.VoltajeItems.BOBINA_ALTA_TENSION.get()));
        scene.idle(30);
        scene.overlay().showControls(util.vector().topOf(b), Pointing.DOWN, 40).rightClick()
                .withItem(pila(com.voltaje.VoltajeItems.BOBINA_ALTA_TENSION.get()));
        scene.world().modifyBlockEntityNBT(util.select().position(a), com.voltaje.torre.TorreBlockEntity.class,
                nbt -> nbt.putLongArray("Enlaces", new long[] { b.asLong() }));
        scene.world().modifyBlockEntityNBT(util.select().position(b), com.voltaje.torre.TorreBlockEntity.class,
                nbt -> nbt.putLongArray("Enlaces", new long[] { a.asLong() }));
        texto(scene, "Haz clic derecho en una torre con la Bobina de cable y luego en otra: se tiende un cable entre las dos", util.vector().topOf(b), true);
        scene.world().modifyBlock(lampara, st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "La energía que entra en una torre sale por las demás torres de la línea, hacia lo que tengan pegado", util.vector().topOf(lampara), true);
        texto(scene, "Ponlas encima de Celosías de acero para hacerlas altas. Agachado + clic derecho con la mano vacía quita sus cables", util.vector().blockSurface(util.grid().at(0, 2, 0), Direction.EAST), false);
    }

    public static void turbina(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("turbina", "Energía del agua con la Turbina hidráulica");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        activar(scene, maq);
        scene.world().modifyBlock(util.grid().at(3, 1, 2), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "La Turbina hidráulica genera energía con el agua que corre a su lado", util.vector().topOf(maq), true);
        texto(scene, "Cada lado con agua corriendo da 8 FE/t, y con agua cayendo (una cascada) da 24 FE/t", util.vector().blockSurface(util.grid().at(1, 2, 2), Direction.EAST), true);
        texto(scene, "Las fuentes de agua quietas no cuentan: tiene que moverse", util.vector().topOf(util.grid().at(1, 3, 2)), false);
    }

    public static void encantadora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("encantadora", "Elegir encantamientos con la Mesa de encantar eléctrica");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "La Mesa de encantar eléctrica deja elegir exactamente qué encantamiento poner", util.vector().topOf(maq), true);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick()
                .withItem(pila(net.minecraft.world.item.Items.DIAMOND_SWORD));
        texto(scene, "Pon el objeto (o un libro) y lapislázuli. Con las flechas eliges el encantamiento y el nivel", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "No gasta experiencia: gasta 60.000 FE y un lapislázuli por cada nivel", util.vector().topOf(util.grid().at(2, 1, 3)), false);
    }

    public static void clonadora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("clonadora", "Clonar monstruos con la Clonadora");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        Vec3 sitio = util.vector().topOf(util.grid().at(0, 0, 1));
        var cerdo = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.PIG, sitio, 90));
        scene.idle(10);
        scene.overlay().showControls(sitio.add(0, 1, 0), Pointing.DOWN, 40).rightClick()
                .withItem(pila(com.voltaje.VoltajeItems.JAULA.get()));
        scene.idle(20);
        scene.world().modifyEntity(cerdo, net.minecraft.world.entity.Entity::discard);
        texto(scene, "Con la Jaula de captura haz clic derecho en un bicho para guardarlo dentro", sitio, true);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 40).rightClick()
                .withItem(pila(com.voltaje.VoltajeItems.JAULA.get()));
        scene.idle(20);
        activar(scene, maq);
        scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.PIG, util.vector().topOf(util.grid().at(2, 0, 1)), 200));
        texto(scene, "Mete la jaula llena en la Clonadora: cada 20 segundos crea una copia del bicho por 40.000 FE", util.vector().topOf(maq), true);
        texto(scene, "Para cuando ya hay 6 iguales cerca, así no se llena el mundo. Con redstone se apaga", util.vector().topOf(maq), false);
    }

    public static void clima(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("clima", "Mandar en el tiempo con el Controlador del clima");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        activar(scene, maq);
        texto(scene, "El Controlador del clima cambia el tiempo o la hora del día", util.vector().topOf(maq), true);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho para elegir: despejar, lluvia, tormenta, hacer de día o hacer de noche", util.vector().topOf(maq), true);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick().whileSneaking();
        texto(scene, "Agachado + clic derecho (o una señal de redstone) lo hace. El tiempo cuesta 500.000 FE y la hora 1.000.000 FE", util.vector().topOf(maq), false);
    }

    public static void alarma(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("alarma", "Montar una alarma: sensor y sirena");
        introTodo(scene, util);
        BlockPos sensor = util.grid().at(1, 1, 2);
        BlockPos sirena = util.grid().at(0, 1, 2);
        texto(scene, "El Sensor de movimiento da señal de redstone cuando algo se mueve delante de él (hasta 6 bloques)", util.vector().blockSurface(sensor, Direction.EAST), true);
        scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.ZOMBIE, util.vector().topOf(util.grid().at(3, 0, 2)), 90));
        scene.world().modifyBlock(sensor, st -> st.setValue(com.voltaje.alarma.SensorBlock.POWERED, true), false);
        scene.world().modifyBlock(sirena, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        scene.overlay().showControls(util.vector().topOf(sensor), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho cambia lo que detecta: todo, jugadores, monstruos o animales", util.vector().topOf(sensor), true);
        texto(scene, "La Sirena suena y se ilumina mientras le llega redstone. Los dos gastan un poco de energía", util.vector().topOf(sirena), true);
        BlockPos abajo = util.grid().at(4, 1, 0);
        BlockPos arriba = util.grid().at(4, 2, 0);
        scene.world().modifyBlock(abajo, st -> st.setValue(net.minecraft.world.level.block.DoorBlock.OPEN, true), false);
        scene.world().modifyBlock(arriba, st -> st.setValue(net.minecraft.world.level.block.DoorBlock.OPEN, true), false);
        texto(scene, "La Puerta automática se abre sola cuando te acercas, o con redstone. No gasta energía", util.vector().topOf(arriba), false);
    }

    public static void solarGigante(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("solar_gigante", "Más sol: paneles avanzado y gigante");
        introTodo(scene, util);
        BlockPos av = util.grid().at(0, 1, 4);
        BlockPos gig = util.grid().at(2, 2, 2);
        activar(scene, av);
        scene.world().modifyBlock(util.grid().at(0, 1, 3), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "El Panel solar avanzado da 80 FE/t a pleno sol, cuatro veces más que el normal", util.vector().topOf(av), true);
        activar(scene, gig);
        texto(scene, "El Panel solar gigante ocupa 3x3 bloques y da 300 FE/t. Necesita sitio libre alrededor para ponerlo", util.vector().topOf(gig), true);
        scene.world().modifyBlock(util.grid().at(2, 1, 2), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "La energía sale por debajo del poste del centro: pon el cable justo debajo", util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.WEST), false);
    }

    public static void biocombustible(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("biocombustible", "Energía de las plantas: el Biocombustible");
        introTodo(scene, util);
        BlockPos ferm = util.grid().at(1, 1, 2);
        BlockPos gen = util.grid().at(3, 1, 2);
        activar(scene, ferm);
        texto(scene, "El Fermentador convierte lo que se puede compostar (semillas, hojas, cultivos...) en Biocombustible", util.vector().topOf(util.grid().at(1, 2, 2)), true);
        texto(scene, "Saca el líquido solo al bloque de al lado, o se puede llevar con tuberías de Create", util.vector().topOf(util.grid().at(2, 1, 2)), true);
        activar(scene, gen);
        scene.world().modifyBlock(util.grid().at(4, 1, 2), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "El Generador de biocombustible lo quema: 2 mB por tick dan 120 FE/t", util.vector().topOf(gen), false);
    }

    // ------------------------------------------------------------------ v0.14: multibloques

    public static void bateriaGigante(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("bateria_gigante", "Guardar muchísima energía: la Batería gigante");
        introTodo(scene, util);
        BlockPos ctrl = util.grid().at(2, 2, 1);
        texto(scene, "La Batería gigante es una caja hueca de 3x3x3 hasta 9x9x9 hecha de Carcasa, Cristal y Puertos", util.vector().topOf(util.grid().at(2, 3, 2)), true);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.bateriagigante.BateriaGiganteBlock.FORMADO, true).setValue(com.voltaje.bateriagigante.BateriaGiganteBlock.CARGA, 5), false);
        formar(scene, util.grid().at(1, 1, 1), util.grid().at(3, 3, 3));
        texto(scene, "El Controlador va en una de las paredes, mirando hacia fuera. Al montarse, toda la caja se ve como una sola batería", util.vector().blockSurface(ctrl, Direction.NORTH), true);
        texto(scene, "Dentro van las Celdas: cada Celda de batería guarda 4.000.000 FE y cada Celda de antimateria 64.000.000 FE", util.vector().topOf(util.grid().at(2, 3, 2)), true);
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(3, 2, 2), Direction.EAST), Pointing.RIGHT, 60).rightClick();
        scene.world().modifyBlock(util.grid().at(4, 2, 2), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "La energía entra y sale por los Puertos. Clic derecho en un puerto lo cambia entre meter y sacar (hasta 1.000.000 FE/t)", util.vector().blockSurface(util.grid().at(3, 2, 2), Direction.EAST), true);
        texto(scene, "La pantalla del controlador enseña la carga. Si rompes el controlador, la energía se queda guardada en él", util.vector().blockSurface(ctrl, Direction.NORTH), false);
    }

    public static void torreSolar(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("torre_solar", "Concentrar el sol: la Torre solar");
        introTodo(scene, util);
        BlockPos rec = util.grid().at(2, 3, 2);
        texto(scene, "Pon el Receptor solar en alto, encima de una torre", util.vector().topOf(rec), true);
        for (BlockPos h : new BlockPos[] { util.grid().at(0, 1, 0), util.grid().at(4, 1, 0), util.grid().at(0, 1, 4), util.grid().at(4, 1, 4), util.grid().at(0, 1, 2), util.grid().at(4, 1, 2) })
            activar(scene, h);
        texto(scene, "Los Heliostatos giran sus espejos para mandarle la luz del sol al receptor que tengan cerca y más alto (hasta 16 bloques)", util.vector().topOf(util.grid().at(0, 1, 2)), true);
        texto(scene, "Necesitan ver el cielo y el receptor, de día y sin lluvia. Cada espejo da 40 FE/t (hasta 64 espejos)", util.vector().topOf(util.grid().at(4, 1, 4)), true);
        activar(scene, rec);
        scene.world().modifyBlock(util.grid().at(2, 4, 2), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "La energía sale del receptor hacia los bloques que tenga pegados", util.vector().topOf(util.grid().at(2, 4, 2)), false);
    }

    public static void aerogenerador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("aerogenerador", "Energía del viento: el Aerogenerador");
        introTodo(scene, util);
        BlockPos gon = util.grid().at(2, 9, 2);
        texto(scene, "Apila al menos 8 Mástiles de aerogenerador y pon la Góndola arriba del todo", util.vector().blockSurface(util.grid().at(2, 5, 2), Direction.WEST), true);
        texto(scene, "Las aspas miden 6 bloques: delante de la góndola tiene que haber sitio libre", util.vector().blockSurface(gon, Direction.NORTH), true);
        scene.world().modifyBlock(gon, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        texto(scene, "Cuanto más alto, más energía (hasta 600 FE/t a la altura 160). Con lluvia o tormenta da todavía más", util.vector().topOf(gon), true);
        scene.world().modifyBlock(util.grid().at(3, 1, 2), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "El mástil hace de cable: la energía baja por él hasta lo que pongas pegado abajo", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void presa(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("presa", "Energía del agua embalsada: la Presa");
        introTodo(scene, util);
        BlockPos ctrl = util.grid().at(2, 2, 2);
        texto(scene, "La Presa es un muro plano de 3x3 hasta 15x15 hecho de Muro de presa, con al menos una Compuerta", util.vector().blockSurface(util.grid().at(4, 2, 2), Direction.SOUTH), true);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.presa.PresaBlock.FORMADO, true), false);
        formar(scene, util.grid().at(0, 1, 2), util.grid().at(4, 3, 2));
        texto(scene, "El Controlador va metido en el muro, mirando hacia donde sale el agua. Al montarse, el muro se ve como una sola presa", util.vector().blockSurface(ctrl, Direction.SOUTH), true);
        texto(scene, "Detrás tiene que haber agua quieta (fuentes). Cada compuerta da 10 FE/t por cada bloque de agua que tenga detrás hacia arriba", util.vector().topOf(util.grid().at(1, 3, 1)), true);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        scene.world().modifyBlock(util.grid().at(2, 2, 3), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "Delante de las compuertas tiene que haber sitio libre. La energía sale por delante del controlador", util.vector().blockSurface(util.grid().at(2, 2, 3), Direction.SOUTH), false);
    }

    public static void fundicion(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("fundicion", "Fundir metal: la Fundición industrial");
        introTodo(scene, util);
        BlockPos ctrl = util.grid().at(2, 2, 1);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.fundicion.FundicionBlock.FORMADO, true), false);
        formar(scene, util.grid().at(1, 1, 1), util.grid().at(3, 3, 3));
        texto(scene, "La Fundición es un cubo hueco de 3x3x3 de Carcasa de fundición, con el Controlador en el centro de una cara", util.vector().blockSurface(ctrl, Direction.NORTH), true);
        scene.overlay().showControls(util.vector().blockSurface(ctrl, Direction.NORTH), Pointing.DOWN, 60).rightClick().withItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.RAW_IRON));
        texto(scene, "Mete minerales, metal en bruto, lingotes, pepitas o bloques de hierro, oro, cobre, zinc, acero o latón (clic derecho o con tolvas)", util.vector().blockSurface(ctrl, Direction.NORTH), true);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        texto(scene, "Los funde con 200 FE/t. Los minerales dan el doble de metal. Cobre y zinc se mezclan en latón, y hierro con carbón da acero", util.vector().topOf(util.grid().at(2, 3, 2)), true);
        texto(scene, "Pon una Mesa de colada pegada a la fundición: el metal cae en ella y se enfría en lingotes", util.vector().topOf(util.grid().at(4, 1, 2)), true);
        texto(scene, "Los lingotes caen al cofre de debajo de la mesa, o los coges con clic derecho", util.vector().blockSurface(util.grid().at(4, 0, 2), Direction.EAST), false);
    }

    public static void aceleradorParticulas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("acelerador", "Hacer antimateria: el Acelerador de partículas");
        introTodo(scene, util);
        BlockPos iny = util.grid().at(2, 1, 0);
        texto(scene, "Haz un anillo cerrado y plano de Imanes del acelerador (de 16 a 256 bloques) que pase por el Inyector", util.vector().topOf(util.grid().at(0, 1, 2)), true);
        scene.overlay().showControls(util.vector().topOf(iny), Pointing.DOWN, 60).rightClick();
        anillo(scene, util);
        texto(scene, "Clic derecho en el inyector para comprobar el anillo. Los imanes se unen en un tubo", util.vector().topOf(iny), true);
        activar(scene, iny);
        texto(scene, "Con 4.000 FE/t las partículas dan vueltas. Cuanto más grande el anillo, antes sale la Antimateria", util.vector().topOf(util.grid().at(4, 1, 2)), true);
        texto(scene, "La antimateria sale a un cofre pegado al inyector, o la coges con clic derecho", util.vector().topOf(util.grid().at(2, 2, 0)), false);
    }

    public static void teslaGigante(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("tesla_gigante", "Rayos por todas partes: la Bobina Tesla gigante");
        introTodo(scene, util);
        BlockPos base = util.grid().at(2, 1, 2);
        texto(scene, "Pon la Base, encima al menos 3 Espiras Tesla y arriba del todo el Toroide", util.vector().blockSurface(util.grid().at(2, 3, 2), Direction.WEST), true);
        texto(scene, "Cada espira más le da 4 bloques de alcance (8 + 4 por espira, hasta 8 espiras)", util.vector().topOf(util.grid().at(2, 5, 2)), true);
        for (int y = 1; y <= 5; y++)
            activar(scene, util.grid().at(2, y, 2));
        scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.ZOMBIE, util.vector().topOf(util.grid().at(4, 0, 4)), 200));
        texto(scene, "Lanza rayos a los monstruos cercanos (2.000 FE por rayo) y carga los objetos con energía de los jugadores", util.vector().topOf(util.grid().at(2, 5, 2)), true);
        texto(scene, "Con una señal de redstone se apaga", util.vector().topOf(base), false);
    }

    public static void cupula(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cupula", "Protegerlo todo: la Cúpula de fuerza");
        introTodo(scene, util);
        BlockPos gen = util.grid().at(2, 2, 2);
        activar(scene, gen);
        texto(scene, "El Generador de cúpula crea una cúpula azul que echa a los monstruos y para las flechas y bolas de fuego", util.vector().topOf(gen), true);
        texto(scene, "Mide 8 bloques de radio. Cada Amplificador pegado alrededor (en la misma altura) suma 2 bloques, hasta 8 amplificadores", util.vector().topOf(util.grid().at(1, 2, 1)), true);
        texto(scene, "Gasta 10 FE/t por cada bloque de radio. Sin energía o con redstone se apaga", util.vector().topOf(gen), false);
    }

    public static void petroleo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("petroleo", "Del petróleo a la gasolina");
        introTodo(scene, util);
        BlockPos bomba = util.grid().at(0, 1, 2);
        scene.overlay().showControls(util.vector().topOf(bomba), Pointing.DOWN, 60).rightClick();
        scene.world().modifyBlock(bomba, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        texto(scene, "La Bomba de petróleo saca petróleo del suelo (40 FE/t). Clic derecho dice cuánto hay en ese chunk: en algunos no hay nada", util.vector().topOf(bomba), true);
        scene.world().modifyBlock(util.grid().at(1, 2, 2), st -> st.setValue(com.voltaje.petroleo.SeccionBlock.TRAMO, 1), false);
        scene.world().modifyBlock(util.grid().at(1, 3, 2), st -> st.setValue(com.voltaje.petroleo.SeccionBlock.TRAMO, 3), false);
        texto(scene, "El petróleo pasa a la Torre de destilación: la base con 2 a 6 Secciones encima", util.vector().topOf(util.grid().at(1, 3, 2)), true);
        activar(scene, util.grid().at(1, 1, 2));
        texto(scene, "Cada sección destila 5 mB por tick. Sale Gasolina, y cada 1.000 mB de petróleo también un Plástico", util.vector().blockSurface(util.grid().at(1, 1, 3), Direction.SOUTH), true);
        activar(scene, util.grid().at(2, 1, 2));
        scene.world().modifyBlock(util.grid().at(3, 1, 2), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "El Generador de gasolina la quema: 2 mB por tick dan 300 FE/t", util.vector().topOf(util.grid().at(2, 1, 2)), false);
    }

    public static void proyector(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("proyector", "Construir sin equivocarse: el Proyector de planos");
        introTodo(scene, util);
        BlockPos pro = util.grid().at(2, 1, 0);
        texto(scene, "El Proyector de planos dibuja delante un holograma del multibloque que elijas", util.vector().topOf(pro), true);
        scene.overlay().showControls(util.vector().topOf(pro), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho cambia de plano (reactor, batería, fundición, presa, acelerador...). Agachado + clic derecho lo apaga", util.vector().topOf(pro), true);
        texto(scene, "Cada bloque que falta sale en azul, y en rojo si hay algo estorbando. Al ponerlo bien, desaparece del holograma", util.vector().topOf(util.grid().at(2, 1, 1)), false);
    }

    /** Pone cada pieza con su "parte", como hace el juego al formarse el multibloque (textura unida). */
    // ------------------------------------------------------------------ v0.15

    public static void reactorFision(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("reactor_fision", "Energía nuclear: el Reactor de fisión");
        introTodo(scene, util);
        BlockPos ctrl = util.grid().at(2, 2, 1);
        BlockPos barra = util.grid().at(2, 2, 2);
        texto(scene, "El Reactor de fisión es una caja hueca de 3x3x3 hasta 7x7x7 hecha de Carcasa del reactor de fisión y Cristal plomado", util.vector().topOf(util.grid().at(3, 3, 3)), true);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.fision.ReactorFisionBlock.FORMADO, true), false);
        formar(scene, util.grid().at(1, 1, 1), util.grid().at(3, 3, 3));
        texto(scene, "El Controlador va en una de las paredes, mirando hacia fuera. Dentro van las Barras de combustible y las Barras de control", util.vector().topOf(util.grid().at(2, 3, 2)), true);
        scene.overlay().showControls(util.vector().blockSurface(ctrl, Direction.NORTH), Pointing.DOWN, 60).rightClick()
                .withItem(new net.minecraft.world.item.ItemStack(com.voltaje.VoltajeItems.LINGOTE_URANIO.get()));
        texto(scene, "Mete lingotes de uranio con clic derecho en el controlador, o con tolvas y tubos por la carcasa", util.vector().blockSurface(ctrl, Direction.NORTH), true);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        scene.world().modifyBlock(barra, st -> st.setValue(com.voltaje.fision.BarraCombustibleBlock.ACTIVA, true), false);
        scene.world().modifyBlock(util.grid().at(4, 2, 2), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "Cada Barra de combustible da 300 FE/t, y un 50 % más por cada barra pegada a ella. Pero también calienta el reactor", util.vector().topOf(util.grid().at(2, 3, 2)), true);
        texto(scene, "Hay que enfriarlo con agua por tuberías a la carcasa (o con cubos en el controlador). Si pasa de 1000 °C se funde, explota y deja residuos", util.vector().blockSurface(util.grid().at(3, 2, 2), Direction.EAST), true);
        texto(scene, "Con redstone en el controlador bajan las Barras de control y frenan la reacción (15 = parado). Cada una frena 4 barras", util.vector().blockSurface(ctrl, Direction.NORTH), true);
        texto(scene, "Cada lingote gastado deja un Residuo nuclear que se saca por la carcasa. Cuidado: es radiactivo", util.vector().topOf(util.grid().at(3, 3, 1)), false);
    }

    public static void radiacion(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("radiacion", "La radiación, el Contador Geiger y el traje");
        introTodo(scene, util);
        texto(scene, "El uranio, las barras encendidas y los residuos son radiactivos: estar cerca o llevarlos encima hace daño", util.vector().topOf(util.grid().at(3, 1, 3)), true);
        scene.overlay().showControls(util.vector().topOf(util.grid().at(2, 1, 2)), Pointing.DOWN, 60)
                .withItem(new net.minecraft.world.item.ItemStack(com.voltaje.VoltajeItems.CONTADOR_GEIGER.get()));
        texto(scene, "Con el Contador Geiger en la mano oyes los clics: cuanto más rápido, más radiación. Clic derecho dice el nivel", util.vector().topOf(util.grid().at(2, 1, 2)), true);
        scene.overlay().showControls(util.vector().topOf(util.grid().at(1, 1, 1)), Pointing.DOWN, 60)
                .withItem(new net.minecraft.world.item.ItemStack(com.voltaje.VoltajeItems.TRAJE_PECHO.get()));
        texto(scene, "Cada pieza del Traje antirradiación quita una cuarta parte. Con el traje entero no te pasa nada", util.vector().topOf(util.grid().at(1, 1, 1)), false);
    }

    public static void plataformaLanzamiento(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("plataforma_lanzamiento", "Al espacio: el cohete y el satélite");
        introTodo(scene, util);
        BlockPos pad = util.grid().at(2, 1, 2);
        texto(scene, "La Plataforma de lanzamiento va en el centro de 8 bloques de Suelo de plataforma. Al montarse, se ve como una sola pieza", util.vector().topOf(pad), true);
        scene.world().modifyBlock(pad, st -> st.setValue(com.voltaje.cohete.PlataformaBlock.FORMADO, true), false);
        formar(scene, util.grid().at(1, 1, 1), util.grid().at(3, 1, 3));
        scene.overlay().showControls(util.vector().topOf(pad), Pointing.DOWN, 60).rightClick()
                .withItem(new net.minecraft.world.item.ItemStack(com.voltaje.VoltajeItems.COHETE.get()));
        scene.world().modifyBlockEntityNBT(util.select().position(pad), com.voltaje.cohete.PlataformaBlockEntity.class,
                nbt -> nbt.putBoolean("Cohete", true));
        texto(scene, "Clic derecho con un Cohete para ponerlo encima, y luego con un Satélite solar para cargarlo", util.vector().topOf(pad), true);
        texto(scene, "El cohete necesita 4.000 mB de gasolina, que entra por tuberías a cualquier bloque de la plataforma", util.vector().blockSurface(util.grid().at(1, 1, 2), Direction.WEST), true);
        texto(scene, "Con todo listo, clic derecho con la mano vacía o una señal de redstone empiezan la cuenta atrás de 10 segundos", util.vector().topOf(pad), true);
        scene.world().modifyBlockEntityNBT(util.select().position(pad), com.voltaje.cohete.PlataformaBlockEntity.class,
                nbt -> nbt.putBoolean("Cohete", false));
        BlockPos antena = util.grid().at(4, 1, 0);
        activar(scene, antena);
        scene.world().modifyBlock(util.grid().at(4, 1, 1), st -> st.setValue(com.voltaje.lampara.LamparaBlock.LIT, true), false);
        texto(scene, "El satélite se queda en órbita y manda 1.500 FE/t, de día y de noche, a una Antena de satélite que vea el cielo", util.vector().topOf(antena), true);
        texto(scene, "Cada satélite da energía a una antena. Para tener más antenas, lanza más satélites", util.vector().topOf(antena), false);
    }

    public static void coche(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("coche", "El Coche eléctrico y el Poste de carga");
        introTodo(scene, util);
        Vec3 sitio = util.vector().topOf(util.grid().at(3, 0, 2));
        scene.world().createEntity(w -> {
            var c = new com.voltaje.vehiculo.CocheEntity(com.voltaje.vehiculo.VehiculoRegistro.COCHE.get(), w);
            c.setPos(sitio);
            c.setYRot(0);
            c.yRotO = 0;
            return c;
        });
        scene.idle(10);
        texto(scene, "Pon el Coche eléctrico en el suelo con clic derecho. Caben dos personas: la primera que sube conduce", sitio.add(0, 1, 0), true);
        texto(scene, "Se conduce con W y S y se gira con A y D. De noche enciende los faros solo", sitio.add(0, 1, 1), true);
        texto(scene, "Agachado + clic derecho abre el maletero. Si le pegas sin nadie dentro, lo recoges con todo lo que lleve", sitio.add(0, 0.8, -1), true);
        BlockPos poste = util.grid().at(1, 1, 1);
        activar(scene, poste);
        texto(scene, "Para cargarlo, aparca a menos de 3 bloques de un Poste de carga con energía. También carga patinetes", util.vector().topOf(poste), false);
    }

    public static void impresora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("impresora_3d", "Fabricar piezas de Create con la Impresora 3D");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        scene.overlay().showControls(util.vector().topOf(maq), Pointing.DOWN, 60).rightClick()
                .withItem(new net.minecraft.world.item.ItemStack(com.voltaje.VoltajeItems.PLASTICO.get()));
        texto(scene, "La Impresora 3D hace piezas de Create con Plástico y energía", util.vector().topOf(maq), true);
        texto(scene, "En su pantalla, con los botones < y > eliges qué pieza imprimir: ruedas dentadas, ejes, tubos, mecanismos...", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Cada pieza gasta su plástico y 60 FE/t mientras se imprime. Lo que sale se puede sacar con tolvas o tubos", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void superordenador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("superordenador", "Minar esmeraldas con el Superordenador");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        activar(scene, maq);
        texto(scene, "El Superordenador minero gasta muchísima energía: 4.000 FE/t", util.vector().topOf(maq), true);
        texto(scene, "Cada 2.000.000 FE que gasta sale una esmeralda. Las mejoras de velocidad lo hacen ir más rápido", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void controladorLogico(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("controlador_logico", "Automatizar con el Controlador lógico");
        introTodo(scene, util);
        BlockPos ctrl = util.grid().at(2, 1, 2);
        texto(scene, "El Controlador lógico mira el bloque que tiene detrás: una batería, un cofre, un tanque...", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        scene.overlay().showControls(util.vector().topOf(ctrl), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho abre su pantalla: hasta 4 reglas del tipo \"si Energía < 20 %, da 15 de redstone\"", util.vector().topOf(ctrl), true);
        texto(scene, "Puede medir la energía, lo lleno de objetos o de fluido, la redstone que le llega por detrás o si es de día", util.vector().topOf(ctrl), true);
        scene.world().modifyBlock(ctrl, st -> st.setValue(com.voltaje.logica.LogicaBlock.ENCENDIDA, true), false);
        scene.world().modifyBlock(util.grid().at(3, 1, 2), st -> st.setValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT, true), false);
        texto(scene, "La señal sale por delante (la cara con el puerto rojo). Por ejemplo, para encender un generador cuando la batería se vacía", util.vector().blockSurface(ctrl, Direction.EAST), false);
    }

    // ------------------------------------------------------------------ v0.16: utilidades

    public static void terminalRed(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("terminal_red", "Todo a mano con la Red de almacenamiento");
        introTodo(scene, util);
        BlockPos term = util.grid().at(2, 1, 2);
        activar(scene, term);
        texto(scene, "La Terminal de almacenamiento junta en una sola pantalla todo lo que hay en los inventarios que tiene pegados", util.vector().topOf(term), true);
        texto(scene, "También llega a los cofres, barriles y almacenes eléctricos unidos con tubos de objetos, por lejos que estén", util.vector().topOf(util.grid().at(3, 1, 4)), true);
        scene.overlay().showControls(util.vector().topOf(term), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho abre su pantalla: busca, coge un montón (clic izquierdo) o uno (clic derecho), o guarda lo que lleves", util.vector().topOf(term), true);
        texto(scene, "Abajo tiene una mesa de crafteo que vuelve a coger los ingredientes de la red cada vez que fabricas algo", util.vector().topOf(term), false);
        texto(scene, "Con el Mando inalámbrico unido a la terminal (clic derecho en ella) la abres desde cualquier sitio. Gasta 4 FE/t", util.vector().topOf(util.grid().at(2, 1, 3)), false);
    }

    public static void reparador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("reparador", "Arreglar herramientas con el Reparador");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Reparador eléctrico arregla herramientas, armas y armaduras gastadas", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Solo gasta energía: 40 FE por cada punto de durabilidad. Ni experiencia ni materiales", util.vector().topOf(maq), true);
        texto(scene, "Cuando queda como nuevo pasa a la salida, y de ahí al cofre que tenga pegado", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void bancoXp(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("banco_experiencia", "Guardar niveles en el Banco de experiencia");
        introTodo(scene, util);
        BlockPos banco = util.grid().at(3, 1, 2);
        texto(scene, "El Banco de experiencia guarda tus niveles. En su pantalla guardas o sacas uno, o todos de golpe", util.vector().topOf(banco), true);
        texto(scene, "Con frascos vacíos hace frascos de experiencia. Al romperlo, la experiencia se queda dentro del bloque", util.vector().topOf(banco), true);
        activar(scene, util.grid().at(2, 1, 2));
        activar(scene, banco);
        texto(scene, "Un matadero o una aspiradora pegados le pasan solos toda la experiencia que recogen", util.vector().topOf(util.grid().at(2, 1, 2)), false);
    }

    public static void aspiradora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("aspiradora", "Recoger lo del suelo con la Aspiradora");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        var a = scene.world().createItemEntity(util.vector().topOf(util.grid().at(0, 0, 0)), Vec3.ZERO,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 12));
        var b = scene.world().createItemEntity(util.vector().topOf(util.grid().at(4, 0, 1)), Vec3.ZERO,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BONE, 3));
        var c = scene.world().createItemEntity(util.vector().topOf(util.grid().at(1, 0, 4)), Vec3.ZERO,
                new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW, 5));
        scene.idle(10);
        texto(scene, "La Aspiradora recoge todo lo que hay tirado por el suelo a 6 bloques a la redonda", util.vector().topOf(maq), true);
        activar(scene, maq);
        scene.world().modifyEntity(a, net.minecraft.world.entity.Entity::discard);
        scene.world().modifyEntity(b, net.minecraft.world.entity.Entity::discard);
        scene.world().modifyEntity(c, net.minecraft.world.entity.Entity::discard);
        scene.idle(10);
        texto(scene, "Lo guarda y lo pasa al cofre o tubo que tenga pegado. Las mejoras de área la hacen llegar más lejos", util.vector().topOf(util.grid().at(2, 1, 3)), true);
        texto(scene, "En el hueco de filtro puedes poner un objeto (solo coge ese) o un filtro de Create", util.vector().topOf(maq), false);
    }

    public static void generadorBloques(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("generador_bloques", "Piedra sin parar con el Generador de bloques");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Generador de bloques mezcla agua y lava por dentro y saca bloques sin gastarlas: solo energía", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "En su pantalla eliges cuál: roca, piedra, pizarra, andesita, granito, diorita, basalto, caliza... u obsidiana", util.vector().topOf(maq), true);
        texto(scene, "Los bloques van al cofre que tenga pegado. La obsidiana tarda mucho más y gasta más", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void inhibidor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("inhibidor_explosiones", "Proteger la base con el Inhibidor de explosiones");
        introTodo(scene, util);
        BlockPos inh = util.grid().at(2, 1, 2);
        texto(scene, "Mientras tiene energía, el Inhibidor de explosiones no deja que las explosiones rompan bloques a 16 bloques a la redonda", util.vector().topOf(inh), true);
        scene.world().modifyBlock(inh, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        texto(scene, "Vale para creepers, TNT, bolas de fuego de ghast... Las explosiones siguen haciendo daño, pero no rompen nada", util.vector().topOf(inh), true);
        texto(scene, "Gasta 5 FE/t y 2.000 FE por cada explosión que para. Con una señal de redstone se apaga", util.vector().topOf(util.grid().at(1, 1, 2)), false);
    }

    public static void alquimista(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("alquimista", "Pociones automáticas con el Alquimista");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Alquimista eléctrico hace pociones de tres en tres, sin soporte para pociones ni polvo de blaze", util.vector().topOf(maq), true);
        texto(scene, "Arriba van hasta 4 ingredientes, que se echan en orden de izquierda a derecha", util.vector().topOf(maq), true);
        texto(scene, "Por ejemplo: verruga del Nether, polvo de blaze, piedra luminosa y pólvora dan pociones arrojadizas de fuerza II", util.vector().topOf(maq), false);
        activar(scene, maq);
        texto(scene, "Abajo, los frascos. Los vacíos los llena con el agua de su depósito: por tuberías o con una fuente de agua pegada", util.vector().topOf(util.grid().at(1, 1, 2)), true);
        texto(scene, "Las pociones terminadas van al cofre que tenga pegado. Gasta 20 FE/t", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    // ------------------------------------------------------------------ v0.17
    public static void pescador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("pescador", "Pescar sin parar con el Pescador automático");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Pescador automático pesca solo si tiene agua alrededor: en un cuadrado de 5x5, a su altura o justo debajo", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Ponle una caña en su hueco. La va gastando; con Atracción pesca más rápido y con Suerte marina saca más tesoros", util.vector().topOf(maq), true);
        texto(scene, "Con 16 bloques de agua o más también saca tesoros, como en mar abierto. Lo que pesca va al cofre pegado", util.vector().topOf(util.grid().at(2, 1, 3)), false);
        texto(scene, "La experiencia va a un banco de experiencia si lo tiene pegado. Gasta 10 FE/t", util.vector().topOf(maq), false);
    }

    public static void desencantador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("desencantador", "Recuperar encantamientos con el Desencantador");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Desencantador quita los encantamientos de un objeto y los pasa a libros", util.vector().topOf(maq), true);
        texto(scene, "Arriba va el objeto encantado y abajo libros normales. Saca los encantamientos de uno en uno, cada uno a su libro", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Cuando no le queda ninguno, el objeto sale limpio y sin el coste de reparación acumulado", util.vector().topOf(util.grid().at(3, 1, 2)), false);
        texto(scene, "Un libro encantado con varios encantamientos también se separa en libros de uno solo", util.vector().topOf(maq), false);
    }

    public static void comerciante(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("comerciante", "Comerciar sin parar con el Comerciante automático");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Comerciante automático comercia con un aldeano guardado en una jaula de captura", util.vector().topOf(maq), true);
        texto(scene, "Captura un aldeano con la jaula y ponla en su hueco. Con las flechas de arriba eliges el trato", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Pon el pago en los huecos de la izquierda, o mételo con tubos. Cada trato tarda 2 segundos y nunca se agota", util.vector().topOf(maq), true);
        texto(scene, "Lo comprado va al cofre pegado. También vale el vendedor ambulante", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void autocrafteoRed(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("autocrafteo_red", "Fabricar desde la Terminal");
        introTodo(scene, util);
        BlockPos term = util.grid().at(2, 1, 2);
        texto(scene, "En la pantalla de la Terminal, el botón Fabricar enseña todo lo que se puede fabricar", util.vector().topOf(term), true);
        texto(scene, "Elige cuántos con el botón xN y pulsa lo que quieras: también fabrica las piezas intermedias con lo que haya en la red", util.vector().topOf(term), true);
        activar(scene, term);
        texto(scene, "Lo fabricado va a tu inventario, o a la red si pulsas con mayúsculas. Lo que se ve más oscuro no se puede fabricar", util.vector().topOf(term), false);
        texto(scene, "Gasta 20 FE por cada vez que craftea, de la energía de la terminal", util.vector().topOf(util.grid().at(2, 1, 3)), false);
    }

    public static void puertosRed(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("puertos_red", "Meter y sacar cosas de la red con el Importador y el Exportador");
        introTodo(scene, util);
        BlockPos imp = util.grid().at(1, 1, 2), exp = util.grid().at(3, 1, 2);
        texto(scene, "El Importador mete en la red todo lo que hay en el inventario al que mira: cofres, hornos, granjas...", util.vector().topOf(imp), true);
        activar(scene, imp);
        texto(scene, "Si le pones muestras en su pantalla, solo mete esos objetos", util.vector().topOf(imp), false);
        texto(scene, "El Exportador hace lo contrario: deja en el inventario al que mira una cantidad de cada muestra, sacándola de la red", util.vector().topOf(exp), true);
        activar(scene, exp);
        texto(scene, "Se unen a la terminal pegados a ella o por tubos de objetos. Gastan 2 FE por objeto", util.vector().topOf(util.grid().at(2, 1, 2)), false);
    }

    public static void seguridad(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("seguridad", "Guardar tus cosas con la Caja fuerte y la Puerta con código");
        introTodo(scene, util);
        BlockPos caja = util.grid().at(1, 1, 2), puerta = util.grid().at(3, 1, 2);
        texto(scene, "La Caja fuerte es como un cofre doble que solo abre su dueño... o quien sepa el código", util.vector().topOf(caja), true);
        scene.overlay().showControls(util.vector().topOf(caja), Pointing.DOWN, 60).rightClick();
        texto(scene, "Agáchate y haz clic derecho para ponerle un código de hasta 8 cifras. Los demás tendrán que teclearlo", util.vector().topOf(caja), true);
        texto(scene, "Solo su dueño puede romperla, y aguanta cualquier explosión", util.vector().topOf(caja), false);
        texto(scene, "La Puerta con código va igual: su dueño la abre y la cierra, y los demás con el código. Se cierra sola a los 3 segundos", util.vector().topOf(puerta.above()), true);
    }

    public static void mesaHolografica(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("mesa_holografica", "Ver el terreno con la Mesa holográfica");
        introTodo(scene, util);
        BlockPos mesa = util.grid().at(2, 1, 2);
        scene.world().modifyBlock(mesa, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        texto(scene, "La Mesa holográfica proyecta encima una maqueta de los alrededores, hecha con los mismos bloques, y todos los que andan por allí", util.vector().topOf(mesa), true);
        scene.overlay().showControls(util.vector().topOf(mesa), Pointing.DOWN, 60).rightClick();
        texto(scene, "Con clic derecho cambias de modo: Terreno, o Subsuelo, que enseña las cuevas, la lava, el agua y cuántos minerales hay de cada tipo", util.vector().topOf(mesa), true);
        texto(scene, "Agáchate y haz clic derecho para acercar o alejar: de 17 a 81 bloques de lado", util.vector().topOf(mesa), true);
        texto(scene, "Gasta 8 FE/t. Una señal de redstone la apaga", util.vector().topOf(util.grid().at(1, 1, 2)), false);
    }

    public static void iluminador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("iluminador", "Adiós a los monstruos con el Iluminador");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Iluminador pone antorchas solo en los sitios oscuros, donde podrían salir monstruos", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Mételas en su pantalla: antorchas o faroles de cualquier tipo. Llega a 16 bloques a la redonda y a 8 hacia arriba y hacia abajo", util.vector().topOf(maq), true);
        texto(scene, "Gasta 50 FE por cada luz que pone. Con mejoras de área llega más lejos", util.vector().topOf(maq), false);
    }

    // ------------------------------------------------------------------ v0.18
    public static void yunqueElectrico(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("yunque_electrico", "Encantar sin experiencia con el Yunque eléctrico");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Yunque eléctrico pone libros encantados en tus objetos sin gastar niveles de experiencia", util.vector().topOf(maq), true);
        texto(scene, "El objeto va en el primer hueco y el libro encantado en el segundo. Nunca dice «¡Demasiado caro!»", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Dos encantamientos iguales del mismo nivel suben uno, como en el yunque normal. Los que no se pueden juntar se quedan fuera", util.vector().topOf(maq), false);
        texto(scene, "Gasta 40 FE/t mientras trabaja. El resultado va al cofre pegado", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void apicultor(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("apicultor", "Miel sin picaduras con el Apicultor");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Apicultor recoge la miel de las colmenas y nidos de alrededor sin que las abejas se enfaden", util.vector().topOf(maq), true);
        texto(scene, "Llega a 5 bloques a la redonda. Solo vacía las colmenas que están llenas", util.vector().topOf(util.grid().at(0, 1, 0)), true);
        activar(scene, maq);
        for (BlockPos c : new BlockPos[] { util.grid().at(0, 1, 0), util.grid().at(4, 1, 0) }) {
            scene.idle(15);
            scene.world().modifyBlock(c, st -> st.hasProperty(net.minecraft.world.level.block.BeehiveBlock.HONEY_LEVEL)
                    ? st.setValue(net.minecraft.world.level.block.BeehiveBlock.HONEY_LEVEL, 0) : st, false);
        }
        texto(scene, "Con frascos vacíos en su hueco saca frascos de miel. Sin frascos saca panales", util.vector().topOf(maq), true);
        texto(scene, "Gasta 200 FE por cada colmena que vacía. Lo recogido va al cofre pegado", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void hormigonera(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("hormigonera", "Hormigón a montones con la Hormigonera");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "La Hormigonera convierte el cemento en polvo en hormigón, sin tener que echarlo al agua a mano", util.vector().topOf(maq), true);
        texto(scene, "Necesita agua: la saca sola de una fuente de agua pegada, o se la puedes meter con tuberías de Create", util.vector().topOf(util.grid().at(2, 1, 1)), true);
        activar(scene, maq);
        texto(scene, "Gasta 25 mB de agua por bloque y 10 FE/t mientras trabaja. El hormigón va al cofre pegado", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void compactador(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("compactador", "Ahorrar sitio con el Compactador");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Compactador junta 9 objetos iguales en su bloque: lingotes, pepitas, diamantes, redstone, trigo...", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Con el botón Modo de su pantalla hace lo contrario: separa cada bloque en 9 objetos", util.vector().topOf(maq), true);
        texto(scene, "Solo compacta lo que se puede volver a separar. Lo demás lo deja pasar tal cual", util.vector().topOf(maq), false);
        texto(scene, "Gasta 10 FE por cada vez. Lo hecho va al cofre pegado", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void cultivadorAmatista(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cultivador_amatista", "Amatista sin esperar con el Cultivador de amatista");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Cultivador de amatista hace crecer mucho más rápido los brotes de la amatista brotante", util.vector().topOf(maq), true);
        texto(scene, "Ponlo cerca de una geoda: llega a 4 bloques a la redonda", util.vector().topOf(util.grid().at(0, 1, 0)), true);
        activar(scene, maq);
        scene.idle(20);
        for (BlockPos c : new BlockPos[] { util.grid().at(0, 2, 0), util.grid().at(4, 2, 4) })
            scene.world().setBlock(c, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), true);
        texto(scene, "Cuando un racimo está entero lo recoge y lo guarda en sus huecos, sin romper la amatista brotante", util.vector().topOf(util.grid().at(0, 1, 0)), true);
        texto(scene, "Gasta 40 FE cada vez que hace crecer un brote", util.vector().topOf(maq), false);
    }

    public static void cristalInteligente(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("cristal_inteligente", "Ventanas que se oscurecen con el Cristal inteligente");
        introTodo(scene, util);
        BlockPos cristal = util.grid().at(2, 2, 2);
        BlockPos palanca = util.grid().at(0, 1, 2);
        texto(scene, "El Cristal inteligente se vuelve opaco con una señal de redstone, y entonces no deja pasar la luz", util.vector().topOf(cristal), true);
        scene.world().modifyBlock(palanca, st -> st.hasProperty(net.minecraft.world.level.block.LeverBlock.POWERED)
                ? st.setValue(net.minecraft.world.level.block.LeverBlock.POWERED, true) : st, false);
        opaco(scene, util, true);
        texto(scene, "Todos los cristales inteligentes que se tocan cambian a la vez: con una palanca oscureces una ventana entera", util.vector().topOf(cristal), true);
        scene.world().modifyBlock(palanca, st -> st.hasProperty(net.minecraft.world.level.block.LeverBlock.POWERED)
                ? st.setValue(net.minecraft.world.level.block.LeverBlock.POWERED, false) : st, false);
        opaco(scene, util, false);
        scene.overlay().showControls(util.vector().blockSurface(cristal, Direction.NORTH), Pointing.DOWN, 60).rightClick();
        scene.idle(10);
        opaco(scene, util, true);
        texto(scene, "También cambia con un clic derecho. No necesita energía", util.vector().topOf(cristal), false);
    }

    // ------------------------------------------------------------------ v0.19
    public static void ventiladorElectrico(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("ventilador_electrico", "Lavar, ahumar y fundir con el Ventilador eléctrico");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Ventilador eléctrico hace lo mismo que el ventilador de Create, pero con energía y dentro de la máquina", util.vector().topOf(maq), true);
        texto(scene, "Pega un bloque al lado: agua para lavar, fuego para ahumar, lava para fundir o fuego de almas para embrujar", util.vector().topOf(util.grid().at(2, 1, 1)), true);
        activar(scene, maq);
        texto(scene, "Su pantalla dice qué está haciendo. Trata un objeto por segundo gastando 20 FE/t", util.vector().topOf(maq), false);
        texto(scene, "Lo tratado va al cofre pegado", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void prensaElectrica(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("prensa_electrica", "Planchas sin rotación con la Prensa eléctrica");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "La Prensa eléctrica hace las recetas de la prensa mecánica de Create: lingotes en planchas y mucho más", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "No necesita rotación ni cinta: mete los lingotes en su pantalla o con un tubo", util.vector().topOf(maq), true);
        texto(scene, "Prensa una cosa por segundo gastando 20 FE/t. Las planchas van al cofre pegado", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void mezcladoraElectrica(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("mezcladora_electrica", "Mezclar sin cubeta con la Mezcladora eléctrica");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "La Mezcladora eléctrica hace las recetas de la mezcladora de Create que dan objetos: latón, masa, hormigón de Create...", util.vector().topOf(maq), true);
        texto(scene, "Si la receta lleva líquido, lo saca de una fuente de agua pegada o se lo metes con tuberías", util.vector().topOf(util.grid().at(2, 1, 1)), true);
        activar(scene, maq);
        texto(scene, "No necesita quemador: las recetas calentadas gastan el doble de energía y las supercalentadas el cuádruple", util.vector().topOf(maq), true);
        texto(scene, "Gasta 20 FE/t de base. Lo mezclado va al cofre pegado", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    public static void rompedorBloques(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("rompedor_bloques", "Minar sin manos con el Rompedor de bloques");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        BlockPos delante = util.grid().at(3, 1, 2);
        texto(scene, "El Rompedor de bloques rompe el bloque que tiene delante, hacia donde mirabas al ponerlo", util.vector().topOf(delante), true);
        texto(scene, "Necesita una herramienta en su pantalla: rompe con ella y la va gastando. Con fortuna o toque de seda, también los usa", util.vector().topOf(maq), true);
        activar(scene, maq);
        scene.idle(10);
        scene.world().setBlock(delante, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), true);
        texto(scene, "Lo que rompe va al cofre pegado. Junto a un generador de piedra hace una cantera sin fin", util.vector().topOf(util.grid().at(2, 1, 3)), true);
        texto(scene, "Gasta 100 FE por bloque. Con redstone se para", util.vector().topOf(maq), false);
    }

    public static void colocadorBloques(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("colocador_bloques", "Construir sin manos con el Colocador de bloques");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        BlockPos delante = util.grid().at(3, 1, 2);
        texto(scene, "El Colocador de bloques pone los bloques de su pantalla en el hueco que tiene delante", util.vector().topOf(maq), true);
        activar(scene, maq);
        scene.idle(10);
        scene.world().setBlock(delante, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), true);
        texto(scene, "Si el hueco está ocupado espera. Junto a un Rompedor puedes montar granjas y máquinas de bloques", util.vector().topOf(delante), true);
        texto(scene, "Gasta 50 FE por bloque. Con redstone se para", util.vector().topOf(maq), false);
    }

    public static void papeleraElectrica(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("papelera_electrica", "Adiós a la basura con la Papelera eléctrica");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "La Papelera eléctrica destruye todo lo que le llega por tubos, tolvas o cintas", util.vector().topOf(util.grid().at(2, 2, 2)), true);
        activar(scene, maq);
        texto(scene, "Pon un objeto o un filtro de Create en su hueco para que solo destruya eso. Vacío, lo destruye todo", util.vector().topOf(maq), true);
        texto(scene, "Gasta 1 FE por objeto. Sin energía no acepta nada", util.vector().topOf(maq), false);
    }

    public static void trampolin(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("trampolin", "Saltar muy alto con el Trampolín eléctrico");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Trampolín eléctrico te lanza hacia arriba cuando caes en él, y nunca te hace daño", util.vector().topOf(maq), true);
        activar(scene, maq);
        texto(scene, "Clic derecho cambia la altura: unos 5, 9 o 15 bloques. Las luces del lado dicen cuál tiene", util.vector().topOf(maq), true);
        texto(scene, "Agachado aterrizas sin rebotar. Gasta 100 FE por salto y comparte la energía con los trampolines pegados", util.vector().topOf(maq), false);
    }

    public static void pistaAceleracion(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("pista_aceleracion", "Ir más rápido con la Pista de aceleración");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "La Pista de aceleración empuja hacia delante a todo lo que pasa por encima: a ti, a los bichos, a los objetos y a los vehículos", util.vector().topOf(maq), true);
        for (int x = 1; x <= 3; x++)
            activar(scene, util.grid().at(x, 1, 2));
        texto(scene, "Empuja hacia donde mirabas al ponerla. Agachado no te empuja", util.vector().topOf(maq), true);
        texto(scene, "Las pistas pegadas se pasan la energía: con un cable en una se carga toda. Cada losa gasta 50 FE por empujón", util.vector().topOf(util.grid().at(0, 1, 2)), false);
    }

    public static void pantallaLed(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("pantalla_led", "Carteles luminosos con la Pantalla LED");
        introTodo(scene, util);
        BlockPos centro = util.grid().at(2, 2, 3);
        texto(scene, "La Pantalla LED muestra el texto que quieras. Clic derecho para escribirlo y elegir el color", util.vector().blockSurface(centro, Direction.NORTH), true);
        for (int x = 1; x <= 3; x++)
            for (int y = 1; y <= 2; y++) {
                BlockPos p = util.grid().at(x, y, 3);
                activar(scene, p);
                scene.world().modifyBlockEntityNBT(util.select().position(p), com.voltaje.pantalla.PantallaLedBlockEntity.class,
                        nbt -> {
                            nbt.putString("Texto", "VOLTAJE");
                            nbt.putInt("Color", 0xFF681F);
                            nbt.putInt("Velocidad", 2);
                        });
            }
        texto(scene, "Varias pantallas juntas mirando al mismo lado forman una grande, y el texto ocupa todo", util.vector().blockSurface(centro, Direction.NORTH), true);
        texto(scene, "Si el texto no cabe se desliza. En la pantalla de editar eliges si se mueve y a qué velocidad. Con un tinte cambias el color", util.vector().blockSurface(centro, Direction.NORTH), false);
    }

    public static void foco(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("foco", "Iluminar lejos con el Foco");
        introTodo(scene, util);
        BlockPos maq = util.grid().at(2, 1, 2);
        texto(scene, "El Foco lanza un haz de luz hacia fuera de la cara donde lo pones. Con la llave inglesa lo giras", util.vector().topOf(maq), true);
        activar(scene, maq);
        scene.world().modifyBlockEntityNBT(util.select().position(maq), com.voltaje.foco.FocoBlockEntity.class, nbt -> {
            nbt.putBoolean("Encendido", true);
            nbt.putInt("Largo", 5);
        });
        texto(scene, "Ilumina donde acaba el haz, hasta 24 bloques, aunque sea lejos de cualquier antorcha", util.vector().topOf(util.grid().at(2, 4, 2)), true);
        texto(scene, "Con un tinte cambias el color de la luz. Gasta 5 FE/t y con redstone se apaga", util.vector().topOf(maq), false);
    }

    // ------------------------------------------------------------ v0.20: tubos para viajar y muebles

    /** Abre un momento la compuerta de una estación, con su soplido. */
    private static void soplar(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos estacion) {
        scene.world().modifyBlockEntity(estacion, com.voltaje.viaje.EstacionTuboBlockEntity.class, e -> e.triggerEvent(1, 0));
        Vec3 boca = util.vector().blockSurface(estacion, Direction.NORTH);
        scene.effects().emitParticles(boca, scene.effects().simpleParticleEmitter(net.minecraft.core.particles.ParticleTypes.CLOUD, new Vec3(0, 0, -0.06)), 4, 3);
    }

    /** Lleva a un bicho de la escena por ese camino, a tantos bloques por tick. */
    private static void llevar(CreateSceneBuilder scene, ElementLink<net.createmod.ponder.api.element.EntityElement> quien, double paso, Vec3... camino) {
        for (int i = 1; i < camino.length; i++) {
            Vec3 a = camino[i - 1], b = camino[i];
            int n = Math.max(1, (int) Math.round(a.distanceTo(b) / paso));
            for (int k = 1; k <= n; k++) {
                Vec3 q = a.lerp(b, k / (double) n);
                scene.world().modifyEntity(quien, e -> e.setPos(q));
                scene.idle(1);
            }
        }
    }

    public static void tuboViaje(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("tubo_viaje", "Viajar a toda velocidad por los Tubos");
        introTodo(scene, util);
        BlockPos a = util.grid().at(1, 1, 3), b = util.grid().at(3, 1, 3);
        texto(scene, "Pon una Estación en cada sitio y únelas con Tubos de viaje. Los tubos giran, suben y se cruzan como quieras", util.vector().topOf(util.grid().at(2, 3, 3)), true);
        scene.world().modifyBlock(a, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        scene.world().modifyBlock(b, st -> st.setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true), false);
        texto(scene, "La estación de la que sales necesita energía: 15 FE por cada bloque del viaje. La de llegada, no", util.vector().topOf(util.grid().at(0, 1, 3)), true);
        Vec3 fuera = util.vector().of(1.5, 1, 1.2), dentro = util.vector().of(1.5, 1, 2.5);
        var quien = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.VILLAGER, fuera, 0));
        scene.idle(10);
        scene.overlay().showControls(util.vector().blockSurface(a, Direction.NORTH), Pointing.RIGHT, 60).rightClick();
        texto(scene, "Clic derecho en una estación: eliges a cuál ir, y ahí mismo le cambias el nombre", util.vector().blockSurface(a, Direction.NORTH), true);
        soplar(scene, util, a);
        llevar(scene, quien, 0.16, fuera, dentro);
        scene.world().modifyEntity(quien, net.minecraft.world.entity.Entity::discard);
        // por dentro va encogido
        var va = scene.world().createEntity(w -> {
            var e = animal(w, net.minecraft.world.entity.EntityType.VILLAGER, util.vector().of(1.5, 1.6, 3.5), 0);
            if (e instanceof net.minecraft.world.entity.LivingEntity v && v.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE) != null)
                v.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE).setBaseValue(0.4);
            return e;
        });
        llevar(scene, va, 0.12, util.vector().of(1.5, 1.6, 3.5), util.vector().of(1.5, 3.15, 3.5), util.vector().of(3.5, 3.15, 3.5), util.vector().of(3.5, 1.6, 3.5));
        scene.world().modifyEntity(va, net.minecraft.world.entity.Entity::discard);
        soplar(scene, util, b);
        Vec3 sale = util.vector().of(3.5, 1, 2.5), acaba = util.vector().of(3.5, 1, 1.2);
        var ya = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.VILLAGER, sale, 180));
        llevar(scene, ya, 0.16, sale, acaba);
        scene.idle(10);
        texto(scene, "Vas a unos 30 bloques por segundo, viéndolo todo por el cristal, y sales por la compuerta de la otra estación", util.vector().blockSurface(b, Direction.NORTH), true);
        texto(scene, "Cuidado: si alguien rompe el tubo en mitad del viaje, sales disparado por el agujero", util.vector().blockSurface(a, Direction.NORTH), false);
    }

    public static void nevera(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("nevera", "La comida, siempre fresca en la Nevera");
        introTodo(scene, util);
        BlockPos abajo = util.grid().at(2, 1, 2);
        texto(scene, "La Nevera guarda 36 montones de comida y bebida. Los tubos y las tolvas también la llenan", util.vector().topOf(abajo.above()), true);
        for (int y = 1; y <= 2; y++)
            activar(scene, util.grid().at(2, y, 2));
        scene.world().modifyBlockEntityNBT(util.select().position(abajo), com.voltaje.mueble.NeveraBlockEntity.class, nbt -> nbt.putInt("Abierta", 1));
        scene.overlay().showControls(util.vector().blockSurface(abajo.above(), Direction.NORTH), Pointing.RIGHT, 60).rightClick();
        texto(scene, "Al abrirla se ve lo que tienes dentro, en sus estantes", util.vector().blockSurface(abajo.above(), Direction.NORTH), true);
        scene.world().modifyBlockEntityNBT(util.select().position(abajo), com.voltaje.mueble.NeveraBlockEntity.class, nbt -> nbt.putInt("Abierta", 0));
        scene.overlay().showControls(util.vector().blockSurface(abajo.above(), Direction.NORTH), Pointing.RIGHT, 60).rightClick().whileSneaking();
        texto(scene, "Agachado y clic derecho: te comes lo que mejor te viene sin abrirla. Con energía está fría, y lo que comes así llena más", util.vector().blockSurface(abajo.above(), Direction.NORTH), true);
        texto(scene, "Gasta solo 2 FE/t", util.vector().topOf(util.grid().at(3, 1, 2)), false);
    }

    private static void canal(CreateSceneBuilder scene, SceneBuildingUtil util, int cual) {
        for (int x = 1; x <= 3; x++)
            for (int y = 1; y <= 2; y++) {
                BlockPos p = util.grid().at(x, y, 3);
                activar(scene, p);
                scene.world().modifyBlockEntityNBT(util.select().position(p), com.voltaje.mueble.TeleBlockEntity.class, nbt -> nbt.putInt("Canal", cual));
            }
    }

    public static void tele(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("tele", "Una Tele tan grande como quieras");
        introTodo(scene, util);
        Vec3 centro = util.vector().blockSurface(util.grid().at(2, 2, 3), Direction.NORTH);
        texto(scene, "La Tele se cuelga en la pared. Las que están juntas forman una sola pantalla, de hasta 16x16 bloques", centro, true);
        canal(scene, util, 0);
        scene.overlay().showControls(centro, Pointing.DOWN, 40).rightClick();
        scene.idle(50);
        canal(scene, util, 2);
        texto(scene, "Clic derecho la enciende y va pasando los 6 canales: dibujos, el tiempo, acuario, chimenea, paisajes y espacio", centro, true);
        canal(scene, util, 3);
        texto(scene, "El canal del tiempo dice la hora y el tiempo que hace de verdad en tu mundo. La chimenea hasta suena", centro, true);
        canal(scene, util, 5);
        texto(scene, "Agachado y clic derecho la apaga. También se enciende con redstone, y no gasta energía", centro, false);
    }

    public static void equipoSonido(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("equipo_sonido", "Música por toda la base con el Equipo de sonido");
        introTodo(scene, util);
        BlockPos equipo = util.grid().at(2, 1, 2), uno = util.grid().at(0, 1, 3), dos = util.grid().at(4, 1, 3);
        scene.overlay().showControls(util.vector().topOf(equipo), Pointing.DOWN, 60).rightClick().withItem(pila(net.minecraft.world.item.Items.MUSIC_DISC_CAT));
        texto(scene, "El Equipo de sonido guarda 9 discos y los va poniendo solo: en orden, repitiendo uno o al azar", util.vector().topOf(equipo), true);
        activar(scene, equipo);
        scene.world().modifyBlockEntityNBT(util.select().position(equipo), com.voltaje.mueble.EquipoSonidoBlockEntity.class, nbt -> nbt.putBoolean("Sonando", true));
        texto(scene, "En su pantalla lo paras, pasas de canción y cambias el volumen", util.vector().blockSurface(equipo, Direction.NORTH), true);
        activar(scene, uno);
        activar(scene, dos);
        texto(scene, "Los Altavoces que haya a 48 bloques se unen solos, sin cables: la música sale de todos a la vez", util.vector().topOf(dos), true);
        texto(scene, "Gasta 10 FE/t y 2 más por altavoz, solo mientras suena. Con redstone empieza y se para", util.vector().topOf(equipo), false);
    }

    private static void opaco(CreateSceneBuilder scene, SceneBuildingUtil util, boolean valor) {
        for (int x = 1; x <= 3; x++)
            for (int y = 1; y <= 3; y++)
                scene.world().modifyBlock(util.grid().at(x, y, 2), st -> st.hasProperty(com.voltaje.cristal.CristalInteligenteBlock.OPACO)
                        ? st.setValue(com.voltaje.cristal.CristalInteligenteBlock.OPACO, valor) : st, false);
        scene.idle(15);
    }

    private static void formar(CreateSceneBuilder scene, BlockPos min, BlockPos max) {
        for (BlockPos p : BlockPos.betweenClosed(min, max)) {
            BlockPos q = p.immutable();
            int i = com.voltaje.multibloque.Parte.indice(q, min, max);
            scene.world().modifyBlock(q, st -> st.hasProperty(com.voltaje.multibloque.Parte.PARTE)
                    ? st.setValue(com.voltaje.multibloque.Parte.PARTE, i) : st, false);
        }
        scene.idle(10);
    }

    /** Pone la avioneta en un sitio, mirando hacia un lado, con el morro inclinado y el motor a lo que se diga. */
    private static void avioneta(CreateSceneBuilder scene, net.createmod.ponder.api.element.ElementLink<net.createmod.ponder.api.element.EntityElement> quien, Vec3 p, float giro, float morro, float gas) {
        scene.world().modifyEntity(quien, e -> {
            e.setPos(p);
            e.setYRot(giro);
            e.setXRot(morro);
            if (e instanceof com.voltaje.vehiculo.AvionetaEntity a)
                a.ponerGas(gas);
        });
        scene.idle(1);
    }

    /** Dónde está al dar vueltas sobre la base, en grados desde el norte. */
    private static Vec3 vuelta(Vec3 centro, float grados, double radio) {
        double a = Math.toRadians(grados);
        return centro.add(Math.sin(a) * radio, 0, -Math.cos(a) * radio);
    }

    public static void avioneta(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("avioneta", "Volar con la Avioneta eléctrica");
        scene.configureBasePlate(0, 0, 9);
        scene.scaleSceneView(0.55f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        scene.world().showSection(util.select().layersFrom(1), Direction.DOWN);
        scene.idle(20);
        Vec3 centro = util.vector().topOf(util.grid().at(4, 0, 4)), sitio = vuelta(centro, 270, 1.6), aire = centro.add(0, 2.6, 0);
        // con el morro al norte (180 grados), que es hacia donde se la ve mejor
        var a = scene.world().createEntity(w -> {
            var e = new com.voltaje.vehiculo.AvionetaEntity(com.voltaje.vehiculo.VehiculoRegistro.AVIONETA.get(), w);
            e.setPos(sitio);
            e.xOld = sitio.x;
            e.yOld = sitio.y;
            e.zOld = sitio.z;
            e.setYRot(180);
            e.yRotO = 180;
            return e;
        });
        scene.idle(10);
        texto(scene, "Pon la Avioneta eléctrica en un sitio llano con clic derecho. Caben dos: la primera persona que sube pilota", sitio.add(0, 1.6, 0), true);
        scene.overlay().showText(70).text("Con W das motor y con S lo quitas. Necesita correr unos 25 bloques para despegar").placeNearTarget().pointAt(sitio.add(0, 1, -2.4)).attachKeyFrame();
        for (int i = 0; i < 80; i++)
            avioneta(scene, a, sitio, 180, 0, Math.min(1, i / 40f));
        scene.overlay().showText(70).text("Cuando corra, mira hacia arriba (o mantén Espacio) y se irá al aire").placeNearTarget().pointAt(sitio.add(0, 2.6, 0)).attachKeyFrame();
        for (int i = 0; i < 80; i++) {
            float f = i / 79f, s = f * f * (3 - 2 * f);
            avioneta(scene, a, sitio.lerp(vuelta(aire, 270, 1.6), s), 180, -18 * (float) Math.sin(Math.PI * Math.min(1, f * 1.15)), 1);
        }
        scene.overlay().showText(150).text("En el aire va hacia donde miras, y se inclina sola al girar. A y D ayudan. Con la tecla de correr puedes mirar alrededor sin cambiar de rumbo").placeNearTarget().pointAt(aire).attachKeyFrame();
        for (int i = 1; i <= 160; i++) {
            float f = i / 160f, g = 270 + 360 * f * f * (3 - 2 * f);
            avioneta(scene, a, vuelta(aire, g, 1.6), 180 + (g - 270), 0, 1);
        }
        scene.overlay().showText(80).text("No vayas muy despacio: las alas dejan de sostenerla y cae. Sin batería aún planea, así que da tiempo a aterrizar").placeNearTarget().pointAt(vuelta(aire, 270, 1.6)).attachKeyFrame();
        for (int i = 0; i < 90; i++) {
            float f = i / 89f, s = f * f * (3 - 2 * f);
            avioneta(scene, a, vuelta(aire, 270, 1.6).lerp(sitio, s), 180, 9 * (float) Math.sin(Math.PI * f), 1 - s);
        }
        BlockPos poste = util.grid().at(7, 1, 4);
        activar(scene, poste);
        texto(scene, "Se carga cerca de un Poste de carga. Lleva maletero (agachado + clic derecho), y si le pegas sin nadie dentro la recoges", util.vector().topOf(poste), false);
    }

    public static void recreativa(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("maquina_recreativa", "Echar una partida en la Máquina recreativa");
        introTodo(scene, util);
        BlockPos abajo = util.grid().at(2, 1, 2), arriba = abajo.above();
        texto(scene, "La Máquina recreativa solo gasta 4 FE/t. La energía le puede entrar por la mitad de arriba o por la de abajo", util.vector().topOf(arriba), true);
        activar(scene, abajo);
        activar(scene, arriba);
        Vec3 pantalla = util.vector().blockSurface(arriba, Direction.NORTH);
        scene.overlay().showControls(pantalla, Pointing.RIGHT, 60).rightClick();
        texto(scene, "Clic derecho para jugar. Trae cinco juegos de verdad: Serpiente, Bloques, Ladrillos, Invasores y Avioneta", pantalla, true);
        texto(scene, "Los demás ven tu partida en la pantalla del mueble. Cuando no hay nadie, juega ella sola", pantalla, true);
        BlockPos lampara = util.grid().at(1, 1, 2);
        scene.world().modifyBlock(lampara, st -> st.setValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT, true), false);
        scene.effects().indicateRedstone(abajo);
        texto(scene, "Guarda los cinco mejores de cada juego. Al batir un récord da una señal de redstone de 2 segundos", util.vector().topOf(lampara), false);
    }

    public static void constructora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("base_constructora", "Copiar edificios con la Base constructora");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        var casa = util.select().fromTo(2, 1, 1, 4, 3, 3);
        BlockPos base = util.grid().at(3, 1, 5), cofre = util.grid().at(2, 1, 5);
        scene.world().showSection(casa, Direction.DOWN);
        scene.idle(20);
        net.minecraft.world.item.ItemStack plano = new net.minecraft.world.item.ItemStack(com.voltaje.VoltajeItems.PLANO_CONSTRUCCION.get());
        Vec3 una = util.vector().topOf(4, 0, 1), otra = util.vector().topOf(2, 3, 3);
        scene.overlay().showControls(una, Pointing.UP, 30).rightClick().withItem(plano);
        scene.idle(35);
        scene.overlay().showControls(otra, Pointing.DOWN, 30).rightClick().withItem(plano);
        scene.overlay().showOutline(net.createmod.ponder.api.PonderPalette.BLUE, casa, casa, 110);
        scene.idle(20);
        texto(scene, "El Plano de construcción copia edificios: clic derecho en una esquina, clic derecho en la contraria y agachado + clic derecho para copiarlo", otra, true);
        scene.world().hideSection(casa, Direction.UP);
        scene.idle(25);
        scene.world().showSection(util.select().fromTo(1, 1, 5, 5, 1, 5), Direction.DOWN);
        scene.idle(20);
        scene.overlay().showControls(util.vector().topOf(base), Pointing.DOWN, 40).rightClick().withItem(plano);
        scene.idle(20);
        activar(scene, base);
        scene.overlay().showOutline(net.createmod.ponder.api.PonderPalette.BLUE, base, casa, 330);
        texto(scene, "Mete el plano escrito en la Base constructora: un holograma enseña cómo va a quedar delante de ella", util.vector().centerOf(3, 2, 2), true);
        texto(scene, "En su pantalla lo mueves, lo giras y ves los materiales que hacen falta. Los coge de los cofres que haya a 8 bloques", util.vector().topOf(cofre), true);
        // salen dos drones, y cada uno va poniendo un bloque
        scene.world().modifyBlockEntityNBT(util.select().position(base), com.voltaje.obra.ConstructoraBlockEntity.class, t -> t.putInt("Fuera", 3));
        var drones = new java.util.ArrayList<net.createmod.ponder.api.element.ElementLink<net.createmod.ponder.api.element.EntityElement>>();
        Vec3[] donde = new Vec3[2];
        for (int d = 0; d < 2; d++) {
            Vec3 n = donde[d] = com.voltaje.obra.DronConstructorEntity.nido(base, d);
            drones.add(scene.world().createEntity(w -> {
                var e = new com.voltaje.obra.DronConstructorEntity(com.voltaje.dron.DronRegistro.DRON_CONSTRUCTOR.get(), w);
                e.setPos(n);
                e.xOld = n.x;
                e.yOld = n.y;
                e.zOld = n.z;
                e.setYRot(180);
                e.yRotO = 180;
                return e;
            }));
        }
        scene.overlay().showText(110).text("Dale a Empezar y salen cuatro drones, que lo levantan bloque a bloque. Cada bloque gasta 60 FE").placeNearTarget()
                .pointAt(util.vector().centerOf(3, 3, 2)).attachKeyFrame();
        java.util.List<BlockPos> bloques = new java.util.ArrayList<>();
        for (int y = 1; y <= 3; y++)
            for (int z = 3; z >= 1; z--)
                for (int x = 2; x <= 4; x++)
                    if (y == 3 || x != 3 || z != 2)
                        bloques.add(new BlockPos(x, y, z));
        net.minecraft.world.item.ItemStack lleva = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BRICKS);
        for (int i = 0; i + 1 < bloques.size() + 1; i += 2) {
            Vec3[] va = new Vec3[2];
            BlockPos[] q = new BlockPos[2];
            for (int d = 0; d < 2; d++) {
                q[d] = bloques.get(Math.min(i + d, bloques.size() - 1));
                va[d] = Vec3.atCenterOf(q[d]).add(d == 0 ? -0.7 : 0.7, 1.7, d == 0 ? 0.5 : -0.5);
            }
            int pasos = i == 0 ? 20 : 5;
            for (int k = 1; k <= pasos; k++) {
                for (int d = 0; d < 2; d++) {
                    Vec3 p = donde[d].lerp(va[d], k / (double) pasos).add(0, i == 0 ? Math.sin(Math.PI * k / pasos) * 1.2 : 0, 0);
                    boolean primero = i == 0;
                    scene.world().modifyEntity(drones.get(d), e -> {
                        e.setPos(p);
                        if (primero && e instanceof com.voltaje.obra.DronConstructorEntity dron)
                            dron.ensenar(lleva, null);
                    });
                }
                scene.idle(1);
            }
            for (int d = 0; d < 2; d++) {
                BlockPos meta = q[d];
                donde[d] = va[d];
                if (d == 0 || !q[1].equals(q[0]))
                    scene.world().showSection(util.select().position(meta), Direction.DOWN);
                scene.world().modifyEntity(drones.get(d), e -> {
                    if (e instanceof com.voltaje.obra.DronConstructorEntity dron)
                        dron.ensenar(lleva, meta);
                });
            }
            scene.idle(4);
        }
        // y a casa
        for (int k = 1; k <= 20; k++) {
            for (int d = 0; d < 2; d++) {
                Vec3 p = donde[d].lerp(com.voltaje.obra.DronConstructorEntity.nido(base, d), k / 20.0).add(0, Math.sin(Math.PI * k / 20) * 1.2, 0);
                scene.world().modifyEntity(drones.get(d), e -> {
                    e.setPos(p);
                    if (e instanceof com.voltaje.obra.DronConstructorEntity dron)
                        dron.ensenar(net.minecraft.world.item.ItemStack.EMPTY, null);
                });
            }
            scene.idle(1);
        }
        scene.idle(15);
        texto(scene, "También desmonta: con el botón Construir en Desmontar, quita el edificio del plano y guarda los bloques en los cofres", util.vector().topOf(base), true);
        texto(scene, "Con Quitar estorbos pican los bloques que haya en medio, pero nunca los cofres ni las máquinas", util.vector().topOf(base), false);
    }

    // ------------------------------------------------------------------ v0.23

    public static void laboratorio(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("laboratorio_genetico", "Crear quimeras en el Laboratorio genético");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        BlockPos lab = util.grid().at(3, 1, 4);
        var caballo = net.minecraft.world.entity.EntityType.HORSE;
        var fantasma = net.minecraft.world.entity.EntityType.PHANTOM;
        var bicho = scene.world().createEntity(w -> animal(w, caballo, util.vector().topOf(3, 0, 1), 110));
        scene.idle(15);
        scene.overlay().showControls(util.vector().of(3.5, 2.7, 1.5), Pointing.DOWN, 50).rightClick()
                .withItem(new net.minecraft.world.item.ItemStack(com.voltaje.VoltajeItems.JERINGUILLA.get()));
        texto(scene, "Con la Jeringuilla, clic derecho en un bicho y te llevas una muestra de su ADN. Vale casi cualquiera, monstruos también", util.vector().of(3.5, 2, 1.5), true);
        scene.world().modifyEntity(bicho, net.minecraft.world.entity.Entity::discard);
        scene.world().showSection(util.select().fromTo(0, 1, 3, 5, 4, 5), Direction.DOWN);
        scene.idle(20);
        scene.overlay().showControls(util.vector().of(3.5, 4.4, 4.5), Pointing.DOWN, 40).rightClick().withItem(com.voltaje.genetica.Adn.muestra(caballo));
        scene.idle(10);
        scene.world().modifyBlockEntity(lab, com.voltaje.genetica.LaboratorioBlockEntity.class, be -> be.demo(caballo, fantasma, true, 0, false));
        texto(scene, "Mete dos muestras: la primera pone el cuerpo y la segunda su gen, que es el poder. Un caballo con ADN de fantasma sale con alas", util.vector().of(3.5, 3, 3), true);
        for (int i = 1; i <= 12; i++) {
            float cuanto = i / 14f;
            scene.world().modifyBlockEntity(lab, com.voltaje.genetica.LaboratorioBlockEntity.class, be -> be.demo(caballo, fantasma, true, cuanto, false));
            scene.idle(3);
        }
        texto(scene, "En su pantalla eliges Mascota, que te sigue y pelea por ti, o Montura, más grande y para subirte. Pide comida y energía", util.vector().of(3.5, 3, 3), true);
        for (int i = 12; i <= 14; i++) {
            float cuanto = i / 14f;
            scene.world().modifyBlockEntity(lab, com.voltaje.genetica.LaboratorioBlockEntity.class, be -> be.demo(caballo, fantasma, true, cuanto, false));
            scene.idle(4);
        }
        scene.world().modifyBlockEntity(lab, com.voltaje.genetica.LaboratorioBlockEntity.class, be -> be.demo(caballo, fantasma, true, 1, true));
        scene.idle(25);
        scene.world().createEntity(w -> {
            com.voltaje.genetica.QuimeraEntity q = com.voltaje.genetica.GeneticaRegistro.QUIMERA.get().create(w);
            q.mezclar(caballo, fantasma, true);
            q.setPos(util.vector().topOf(3, 0, 1));
            q.setYRot(150);
            q.yRotO = q.yBodyRot = q.yBodyRotO = q.yHeadRot = q.yHeadRotO = 150;
            return q;
        });
        scene.effects().indicateSuccess(util.grid().at(3, 1, 1));
        scene.world().modifyBlockEntity(lab, com.voltaje.genetica.LaboratorioBlockEntity.class, be -> be.demo(null, null, true, 0, false));
        scene.idle(10);
        texto(scene, "La quimera nace domada. La comida la cura, y montado en ella el clic izquierdo usa su poder", util.vector().of(3.5, 2.4, 1.5), true);
        texto(scene, "Con el Silbato vienen todas tus quimeras. Agachado + clic derecho y se quedan quietas o te siguen", util.vector().of(3.5, 2.4, 1.5), false);
    }

    public static void barreraLaser(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("barrera_laser", "Cortar el paso con la Barrera láser");
        scene.configureBasePlate(0, 0, 5);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        BlockPos abajo = util.grid().at(4, 1, 2), arriba = util.grid().at(4, 2, 2), luz = util.grid().at(4, 3, 2);
        scene.world().showSection(util.select().fromTo(0, 1, 2, 0, 2, 2), Direction.DOWN);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(4, 1, 2, 4, 1, 4), Direction.DOWN);
        scene.idle(15);
        rayo(scene, abajo, true);
        texto(scene, "La Barrera láser tira tres rayos hasta dar con una pared, a 12 bloques como mucho. Pide 12 FE por tick", util.vector().of(2.5, 1.5, 2.5), true);
        var zombi = scene.world().createEntity(w -> animal(w, net.minecraft.world.entity.EntityType.ZOMBIE, util.vector().of(2.5, 1, 4.6), 180));
        for (int i = 1; i <= 16; i++) {
            Vec3 p = util.vector().of(2.5, 1, 4.6 - i * 0.12);
            scene.world().modifyEntity(zombi, e -> e.setPos(p));
            scene.idle(1);
        }
        scene.world().modifyEntity(zombi, e -> e.setRemainingFireTicks(200));
        texto(scene, "Quema a todo lo que la cruza, a ti también. Con dos apiladas no se puede saltar por encima", util.vector().of(2.5, 2, 2.6), true);
        scene.world().modifyEntity(zombi, net.minecraft.world.entity.Entity::discard);
        scene.world().showSection(util.select().position(arriba), Direction.DOWN);
        scene.idle(10);
        rayo(scene, arriba, true);
        scene.idle(10);
        scene.world().showSection(util.select().position(luz), Direction.DOWN);
        scene.idle(10);
        scene.world().modifyBlock(luz, st -> st.setValue(com.voltaje.central.LuzEmergenciaBlock.ENCENDIDA, true), false);
        scene.effects().indicateRedstone(arriba);
        texto(scene, "Cuando algo la toca da señal de redstone durante 3 segundos: ponle al lado una Luz de emergencia o una sirena", util.vector().centerOf(luz), true);
        scene.world().modifyBlock(luz, st -> st.setValue(com.voltaje.central.LuzEmergenciaBlock.ENCENDIDA, false), false);
        scene.overlay().showControls(util.vector().centerOf(arriba), Pointing.RIGHT, 60).rightClick();
        for (int i = 0; i < 4; i++) {
            rayo(scene, abajo, i % 2 != 0);
            rayo(scene, arriba, i % 2 != 0);
            scene.idle(20);
        }
        texto(scene, "Clic derecho y va a pulsos: 2 segundos encendida y 2 apagada. Con una señal de redstone se apaga del todo", util.vector().centerOf(arriba), true);
    }

    private static void rayo(CreateSceneBuilder scene, BlockPos p, boolean si) {
        scene.world().modifyBlock(p, st -> st.setValue(com.voltaje.central.BarreraLaserBlock.ACTIVA, si), false);
    }

    public static void argos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.title("argos", "Vencer a Argos en la central abandonada");
        scene.configureBasePlate(0, 0, 7);
        scene.scaleSceneView(0.8f);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(5);
        scene.world().showSection(util.select().fromTo(0, 1, 0, 6, 4, 6), Direction.DOWN);
        scene.idle(10);
        BlockPos consola = util.grid().at(1, 1, 1), valvula = util.grid().at(3, 2, 5);
        Vec3 sitio = util.vector().of(3.5, 1, 3.3);
        var a = scene.world().createEntity(w -> {
            com.voltaje.central.ArgosEntity e = com.voltaje.central.CentralRegistro.ARGOS.get().create(w);
            e.posar(0.4f, com.voltaje.central.ArgosEntity.DORMIDO, 0);
            e.setPos(sitio);
            e.setYRot(150);
            e.yRotO = e.yBodyRot = e.yBodyRotO = e.yHeadRot = e.yHeadRotO = 150;
            return e;
        });
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(consola), Pointing.DOWN, 60).rightClick();
        texto(scene, "Debajo de la central abandonada duerme Argos. Dormido no le hace nada ningún golpe: se despierta con el botón rojo de la consola", util.vector().topOf(consola), true);
        haz(scene, a, com.voltaje.central.ArgosEntity.DESPIERTA, 0);
        scene.idle(95);
        haz(scene, a, com.voltaje.central.ArgosEntity.ANDA, 25);
        texto(scene, "Su blindaje lo para casi todo, pero cada ataque lo calienta: fíjate en la barra de la temperatura", sitio.add(0, 2, 0), true);
        haz(scene, a, com.voltaje.central.ArgosEntity.ONDA, 45);
        texto(scene, "Si levanta el cuerpo viene una onda por el suelo: sáltala justo cuando llegue", sitio.add(0, 0.3, -1), true);
        haz(scene, a, com.voltaje.central.ArgosEntity.BARRIDO, 75);
        texto(scene, "Si le brilla el ojo va a barrer con el láser: escóndete detrás de una columna", sitio.add(0, 2, 0), true);
        haz(scene, a, com.voltaje.central.ArgosEntity.ABIERTO, 100);
        texto(scene, "Al llegar al tope se cae y abre el núcleo durante unos segundos: es el momento de darle ahí", sitio.add(0, 1, 0), true);
        haz(scene, a, com.voltaje.central.ArgosEntity.ANDA, 30);
        scene.idle(20);
        scene.overlay().showControls(util.vector().centerOf(valvula), Pointing.RIGHT, 40).rightClick();
        scene.idle(10);
        scene.world().modifyBlock(valvula, st -> st.setValue(com.voltaje.central.ValvulaBlock.LISTA, false), false);
        for (int i = 0; i < 4; i++) {
            scene.effects().emitParticles(util.vector().of(3.5, 2.5, 4.9), scene.effects().simpleParticleEmitter(net.minecraft.core.particles.ParticleTypes.CLOUD, new Vec3(0, 0, -0.14)), 5, 3);
            scene.idle(3);
        }
        haz(scene, a, com.voltaje.central.ArgosEntity.ABIERTO, 100);
        texto(scene, "¿No quieres esperar? Las válvulas de las paredes lo tumban al momento si lo tienen delante. Tardan 35 segundos en volver a llenarse", util.vector().centerOf(valvula), true);
        texto(scene, "Al caer deja su Ojo, que es un arma, y su Núcleo: úsalo en la consola y podrás pelear otra vez", sitio.add(0, 1, 0), true);
    }

    private static void haz(CreateSceneBuilder scene, net.createmod.ponder.api.element.ElementLink<net.createmod.ponder.api.element.EntityElement> a, int estado, float calor) {
        scene.world().modifyEntity(a, e -> {
            if (e instanceof com.voltaje.central.ArgosEntity x)
                x.posar(0.4f, estado, calor);
        });
    }

    /** Une los imanes del borde en un tubo, como hace el inyector al comprobar el anillo. */
    private static void anillo(CreateSceneBuilder scene, SceneBuildingUtil util) {
        for (int x = 0; x <= 4; x++)
            for (int z = 0; z <= 4; z++) {
                if (x != 0 && x != 4 && z != 0 && z != 4)
                    continue;
                com.voltaje.particulas.ImanBlock.Forma f;
                if (x == 0 && z == 0) f = com.voltaje.particulas.ImanBlock.Forma.SE;
                else if (x == 4 && z == 0) f = com.voltaje.particulas.ImanBlock.Forma.SW;
                else if (x == 0 && z == 4) f = com.voltaje.particulas.ImanBlock.Forma.NE;
                else if (x == 4 && z == 4) f = com.voltaje.particulas.ImanBlock.Forma.NW;
                else if (z == 0 || z == 4) f = com.voltaje.particulas.ImanBlock.Forma.X;
                else f = com.voltaje.particulas.ImanBlock.Forma.Z;
                final com.voltaje.particulas.ImanBlock.Forma forma = f;
                scene.world().modifyBlock(util.grid().at(x, 1, z), st -> st.hasProperty(com.voltaje.particulas.ImanBlock.FORMA)
                        ? st.setValue(com.voltaje.particulas.ImanBlock.FORMA, forma).setValue(com.voltaje.generador.BloqueConBE.ACTIVA, true) : st, false);
            }
        scene.idle(10);
    }
}
