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
                .text("...y sale por la cara del borne de cobre, que mira hacia el bloque contra el que la colocas")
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
}
