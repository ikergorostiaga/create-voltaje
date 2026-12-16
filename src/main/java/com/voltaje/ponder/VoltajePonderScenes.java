package com.voltaje.ponder;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.calentador.CalentadorBlock;

import net.createmod.catnip.math.Pointing;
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
        scene.title("electroiman", "Recoger objetos con el Electroimán");
        introTodo(scene, util);
        BlockPos iman = util.grid().at(2, 2, 2);
        texto(scene, "Con energía, el Electroimán atrae los objetos que haya por el suelo a su alrededor", util.vector().topOf(iman), true);
        texto(scene, "Los mete en el cofre o inventario que tenga pegado, empezando por el de abajo", util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.NORTH), false);
        texto(scene, "Con una señal de redstone se apaga", util.vector().topOf(iman), true);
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
}
