package com.voltaje.defensa.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.torreta.TorretaBase;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.granja.MaquinaGranjaBlock;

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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.phys.Vec3;

/**
 * Las escenas de ayuda de Defensa. Cada texto tiene su traducción en assets/voltaje_defensa/lang/*.json, con la clave
 * voltaje_defensa.ponder.escena.text_N (las escribe herramientas/datos_defensa.py leyendo este archivo).
 */
public class DefensaPonderScenes {

    // ---------------------------------------------------------------- ayudas

    private static CreateSceneBuilder empezar(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 5);
        return scene;
    }

    /** Muestra el suelo y luego todo lo que hay encima. */
    private static void mostrar(CreateSceneBuilder scene, SceneBuildingUtil util) {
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

    private static void clic(CreateSceneBuilder scene, Vec3 donde, Item item) {
        scene.overlay().showControls(donde, Pointing.DOWN, 60).rightClick().withItem(new ItemStack(item));
    }

    private static void encender(CreateSceneBuilder scene, BlockPos pos) {
        scene.world().modifyBlock(pos, st -> st.hasProperty(BloqueConBE.ACTIVA) ? st.setValue(BloqueConBE.ACTIVA, true)
                : st.hasProperty(MaquinaGranjaBlock.ACTIVA) ? st.setValue(MaquinaGranjaBlock.ACTIVA, true) : st, false);
    }

    private static ElementLink<EntityElement> bicho(CreateSceneBuilder scene, EntityType<? extends Entity> tipo, Vec3 donde, float giro) {
        return scene.world().createEntity(w -> {
            Entity e = tipo.create(w);
            if (e != null) {
                e.setPos(donde);
                e.setOldPosAndRot();
                e.setYRot(giro);
                e.setYHeadRot(giro);
                e.setYBodyRot(giro);
                e.yRotO = giro;
                e.setNoGravity(true);
            }
            return e;
        });
    }

    private static void apuntar(CreateSceneBuilder scene, BlockPos torreta, Vec3 donde) {
        scene.world().modifyBlockEntity(torreta, TorretaBase.class, t -> t.demoApuntar(donde));
    }

    private static void disparar(CreateSceneBuilder scene, BlockPos torreta) {
        scene.world().modifyBlockEntity(torreta, TorretaBase.class, TorretaBase::demoDisparar);
    }

    private static void particulas(CreateSceneBuilder scene, Vec3 donde, ParticleOptions tipo, Vec3 hacia, float cuantas, int ticks) {
        scene.effects().emitParticles(donde, scene.effects().simpleParticleEmitter(tipo, hacia), cuantas, ticks);
    }

    /** El enemigo cae y desaparece en una nube. */
    private static void caer(CreateSceneBuilder scene, ElementLink<EntityElement> bicho, Vec3 donde) {
        scene.world().modifyEntity(bicho, Entity::discard);
        particulas(scene, donde.add(0, 0.8, 0), ParticleTypes.POOF, Vec3.ZERO, 6, 3);
    }

    // ---------------------------------------------------------------- escenas

    public static void nucleo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("nucleo_base", "Defender la base con el Núcleo");
        mostrar(scene, util);
        BlockPos nucleo = util.grid().at(2, 1, 2);
        texto(scene, "El Núcleo de la base atrae oleadas de enemigos. Ponlo en el centro de lo que quieras defender", util.vector().topOf(nucleo), true);
        scene.overlay().showControls(util.vector().topOf(nucleo), Pointing.DOWN, 60).rightClick();
        texto(scene, "En su pantalla eliges si vienen solas cada noche, o empiezas una ya con el botón. Un pulso de redstone también vale", util.vector().topOf(nucleo), true);
        scene.world().modifyBlockEntityNBT(util.select().position(nucleo), NucleoBlockEntity.class, nbt -> nbt.putBoolean("EnCurso", true));
        encender(scene, nucleo);
        Vec3 a = util.vector().topOf(util.grid().at(0, 0, 0)), b = util.vector().topOf(util.grid().at(4, 0, 4)),
                c = util.vector().topOf(util.grid().at(0, 0, 4));
        var z1 = bicho(scene, EntityType.ZOMBIE, a, -45);
        var z2 = bicho(scene, EntityType.ZOMBIE, b, 135);
        var z3 = bicho(scene, EntityType.CREEPER, c, -135);
        texto(scene, "Los enemigos salen a unos 30 bloques y van a por él. Cada oleada son más y más duros, y cada 5 llega un Coloso", util.vector().topOf(nucleo), true);
        texto(scene, "Si le quitan toda la vida pierdes y la oleada siguiente baja un nivel. El núcleo nunca se rompe", util.vector().topOf(nucleo), false);
        caer(scene, z1, a);
        caer(scene, z2, b);
        caer(scene, z3, c);
        scene.world().modifyBlockEntityNBT(util.select().position(nucleo), NucleoBlockEntity.class, nbt -> nbt.putBoolean("EnCurso", false));
        scene.idle(15);
        texto(scene, "Con energía se cura solo. Si acabas con todos deja el botín encima: acero, chatarra de asedio, experiencia...", util.vector().topOf(nucleo), true);
    }

    /** La torreta apunta a un zombi, dispara unas veces y el zombi cae. */
    private static void tiroteo(CreateSceneBuilder scene, SceneBuildingUtil util, BlockPos torreta, ElementLink<EntityElement> zombi,
            Vec3 donde, int disparos, int cada) {
        for (int i = 0; i < disparos; i++) {
            disparar(scene, torreta);
            scene.idle(cada);
        }
        caer(scene, zombi, donde);
        apuntar(scene, torreta, null);
        scene.idle(15);
    }

    public static void ametralladora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_ametralladora", "Cómo funcionan las torretas");
        mostrar(scene, util);
        BlockPos t = util.grid().at(2, 1, 2);
        Vec3 donde = util.vector().topOf(util.grid().at(4, 0, 0));
        encender(scene, t);
        clic(scene, util.vector().topOf(t).add(0, 0.5, 0), DefensaItems.BALAS.get());
        texto(scene, "Las torretas necesitan energía y munición. La ametralladora usa balas: clic derecho con ellas, o con una tolva o un tubo", util.vector().topOf(t), true);
        var z = bicho(scene, EntityType.ZOMBIE, donde, 45);
        apuntar(scene, t, donde.add(0, 1, 0));
        scene.idle(12);
        tiroteo(scene, util, t, z, donde, 10, 4);
        texto(scene, "Dispara 5 veces por segundo a los monstruos que ve a menos de 20 bloques", util.vector().topOf(t), true);
        scene.overlay().showControls(util.vector().topOf(t).add(0, 0.5, 0), Pointing.DOWN, 60).rightClick();
        texto(scene, "En su pantalla la enciendes, la apagas y eliges a quién dispara: solo a monstruos, o también a jugadores extraños", util.vector().topOf(t), false);
        clic(scene, util.vector().topOf(t).add(0, 0.5, 0), DefensaItems.MEJORA_DANO.get());
        texto(scene, "Todas las torretas aceptan mejoras: de daño, y las de velocidad, área (más alcance) y eficiencia de Voltaje", util.vector().topOf(t), true);
    }

    public static void lanzallamas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_lanzallamas", "Quemarlo todo con la Torreta lanzallamas");
        mostrar(scene, util);
        BlockPos t = util.grid().at(2, 1, 2);
        Vec3 donde = util.vector().topOf(util.grid().at(4, 0, 0));
        encender(scene, t);
        texto(scene, "El Lanzallamas gasta biocombustible o gasolina de Voltaje. La gasolina quema más", util.vector().topOf(t), true);
        var z = bicho(scene, EntityType.ZOMBIE, donde, 45);
        Vec3 pivote = util.vector().centerOf(t).add(0, 0.3, 0), d = donde.add(0, 1, 0).subtract(pivote).normalize();
        apuntar(scene, t, donde.add(0, 1, 0));
        scene.idle(12);
        particulas(scene, pivote.add(d.scale(0.9)), ParticleTypes.FLAME, d.scale(0.22), 5, 45);
        scene.idle(50);
        caer(scene, z, donde);
        apuntar(scene, t, null);
        scene.idle(15);
        texto(scene, "Quema a todos los que tenga delante a la vez, pero solo llega a 8 bloques: ponlo en las entradas", util.vector().topOf(t), true);
        texto(scene, "Llénalo con un cubo o conéctale una tubería de Create", util.vector().topOf(t), false);
    }

    public static void mortero(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_mortero", "Bombardear desde dentro con el Mortero");
        mostrar(scene, util);
        BlockPos t = util.grid().at(2, 1, 2);
        encender(scene, t);
        clic(scene, util.vector().topOf(t).add(0, 0.5, 0), DefensaItems.PROYECTIL_MORTERO.get());
        texto(scene, "El Mortero lanza proyectiles por el aire, por encima de los muros. No hace falta que vea al enemigo", util.vector().topOf(t), true);
        for (int i = 0; i < 3; i++) {
            disparar(scene, t);
            particulas(scene, util.vector().topOf(t).add(0, 0.6, 0), ParticleTypes.LARGE_SMOKE, new Vec3(0, 0.05, 0), 6, 2);
            scene.idle(18);
        }
        texto(scene, "Alcanza de 6 a 40 bloques, y necesita el cielo libre encima. Los enemigos bajo techo están a salvo", util.vector().topOf(t), true);
        texto(scene, "La explosión hiere a todos los monstruos a 4 bloques, pero no rompe nada ni te hace daño", util.vector().topOf(t), false);
    }

    public static void criogenica(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_criogenica", "Frenar a los enemigos con la Torreta criogénica");
        mostrar(scene, util);
        BlockPos t = util.grid().at(2, 1, 2);
        Vec3 donde = util.vector().topOf(util.grid().at(4, 0, 0));
        encender(scene, t);
        var z = bicho(scene, EntityType.ZOMBIE, donde, 45);
        apuntar(scene, t, donde.add(0, 1, 0));
        scene.idle(12);
        for (int i = 0; i < 5; i++) {
            disparar(scene, t);
            particulas(scene, donde.add(0, 1, 0), ParticleTypes.SNOWFLAKE, new Vec3(0, 0.02, 0), 4, 2);
            scene.idle(10);
        }
        texto(scene, "La Torreta criogénica congela a los monstruos: van muy lentos durante 4 segundos", util.vector().topOf(t), true);
        texto(scene, "Hace poco daño, pero va cambiando de enemigo para frenarlos a todos. Ponla junto a otras torretas", util.vector().topOf(t), true);
        caer(scene, z, donde);
        apuntar(scene, t, null);
        texto(scene, "No usa munición, solo energía: 150 FE por disparo. Llega a 16 bloques", util.vector().topOf(t), false);
    }

    public static void antiaerea(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_antiaerea", "Limpiar el cielo con la Torreta antiaérea");
        mostrar(scene, util);
        BlockPos t = util.grid().at(2, 1, 2);
        Vec3 donde = util.vector().of(4.2, 4, 0.5);
        encender(scene, t);
        clic(scene, util.vector().topOf(t).add(0, 0.7, 0), DefensaItems.MISIL.get());
        texto(scene, "La Torreta antiaérea lanza misiles que persiguen a lo que vuela: phantoms, blazes, ghasts, vexes...", util.vector().topOf(t), true);
        var f = bicho(scene, EntityType.PHANTOM, donde, 45);
        apuntar(scene, t, donde);
        scene.idle(15);
        Vec3 pivote = util.vector().topOf(t).add(0, 0.2, 0);
        disparar(scene, t);
        for (int i = 1; i <= 8; i++) {
            particulas(scene, pivote.lerp(donde, i / 8.0), ParticleTypes.CLOUD, Vec3.ZERO, 3, 1);
            scene.idle(1);
        }
        particulas(scene, donde, ParticleTypes.EXPLOSION, Vec3.ZERO, 2, 2);
        scene.world().modifyEntity(f, Entity::discard);
        apuntar(scene, t, null);
        scene.idle(20);
        texto(scene, "Llega a 48 bloques. A lo que va por el suelo no le dispara: para eso están las demás", util.vector().topOf(t), true);
    }

    public static void muro(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("muro_blindado", "Cerrar la base con el Muro y la Puerta blindados");
        mostrar(scene, util);
        BlockPos muro = util.grid().at(1, 1, 2), puerta = util.grid().at(2, 1, 2);
        texto(scene, "Las explosiones no rompen el Muro blindado, solo lo agrietan. Los golpes del Coloso, igual", util.vector().blockSurface(muro, Direction.NORTH), true);
        for (int i = 1; i <= 3; i++) {
            final int g = i;
            scene.world().modifyBlocks(util.select().fromTo(0, 1, 2, 1, 3, 2),
                    st -> st.hasProperty(MuroBlindadoBlock.GRIETAS) ? st.setValue(MuroBlindadoBlock.GRIETAS, g) : st, false);
            particulas(scene, util.vector().of(1, 2, 1.8), ParticleTypes.EXPLOSION, Vec3.ZERO, 1, 1);
            scene.idle(15);
        }
        texto(scene, "Aguanta tres golpes y cae al cuarto", util.vector().blockSurface(muro, Direction.NORTH), false);
        clic(scene, util.vector().blockSurface(muro.above(), Direction.NORTH), Items.IRON_INGOT);
        scene.world().modifyBlocks(util.select().fromTo(0, 1, 2, 1, 3, 2),
                st -> st.hasProperty(MuroBlindadoBlock.GRIETAS) ? st.setValue(MuroBlindadoBlock.GRIETAS, 0) : st, false);
        texto(scene, "Se repara con un lingote de hierro o de acero en la mano", util.vector().blockSurface(muro.above(), Direction.NORTH), true);
        scene.world().modifyBlocks(util.select().fromTo(2, 1, 2, 2, 2, 2),
                st -> st.hasProperty(DoorBlock.OPEN) ? st.setValue(DoorBlock.OPEN, true) : st, false);
        texto(scene, "La Puerta blindada se abre con la mano o con redstone. Los zombis no pueden echarla abajo, ni las explosiones", util.vector().centerOf(puerta), true);
    }

    public static void alambrada(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("alambrada_electrica", "Frenar y electrocutar con la Alambrada eléctrica");
        mostrar(scene, util);
        BlockPos centro = util.grid().at(3, 1, 2);
        texto(scene, "La Alambrada frena mucho a los monstruos que pasan por ella", util.vector().topOf(centro), true);
        for (int x = 1; x <= 4; x++) {
            encender(scene, util.grid().at(x, 1, 2));
            scene.idle(4);
        }
        Vec3 donde = util.vector().topOf(util.grid().at(3, 0, 2));
        var z = bicho(scene, EntityType.ZOMBIE, donde, 180);
        for (int i = 0; i < 4; i++) {
            particulas(scene, donde.add(0, 0.6, 0), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 6, 3);
            scene.idle(10);
        }
        texto(scene, "Con energía además les da calambrazos: 50 FE cada uno", util.vector().topOf(centro), true);
        caer(scene, z, donde);
        texto(scene, "Las alambradas pegadas se pasan la energía: basta con un cable o una batería en una punta", util.vector().topOf(util.grid().at(0, 1, 2)), false);
    }

    public static void minas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("minas", "Sorpresas en el suelo: las tres minas");
        mostrar(scene, util);
        BlockPos explosiva = util.grid().at(1, 1, 1), electrica = util.grid().at(3, 1, 1), humo = util.grid().at(2, 1, 3);
        texto(scene, "Las minas saltan cuando un monstruo las pisa. Tú y tus animales podéis pasar por encima sin peligro", util.vector().centerOf(humo), true);
        Vec3 a = util.vector().topOf(util.grid().at(1, 0, 1));
        var z = bicho(scene, EntityType.ZOMBIE, a, 0);
        scene.idle(10);
        particulas(scene, a.add(0, 0.5, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 3, 2);
        scene.world().setBlock(explosiva, Blocks.AIR.defaultBlockState(), false);
        caer(scene, z, a);
        texto(scene, "La explosiva hiere a todos los monstruos cercanos sin romper bloques. Es de un solo uso", util.vector().centerOf(explosiva), true);
        encender(scene, electrica);
        particulas(scene, util.vector().centerOf(electrica), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 12, 6);
        texto(scene, "La eléctrica los deja aturdidos 3 segundos y se vuelve a cargar sola con energía (2.000 FE)", util.vector().centerOf(electrica), true);
        particulas(scene, util.vector().centerOf(humo), ParticleTypes.CAMPFIRE_COSY_SMOKE, new Vec3(0, 0.03, 0), 1.5f, 40);
        texto(scene, "La de humo deja una nube que los frena, los debilita y los hace brillar para que los veas", util.vector().centerOf(humo), true);
    }

    public static void radar(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("radar_base", "Ver venir a los enemigos con el Radar de base");
        mostrar(scene, util);
        BlockPos radar = util.grid().at(2, 1, 2), lampara = util.grid().at(3, 1, 2);
        encender(scene, radar);
        scene.overlay().showControls(util.vector().topOf(radar).add(0, 0.5, 0), Pointing.DOWN, 60).rightClick();
        texto(scene, "El Radar de base enseña en su pantalla a los monstruos que hay al aire libre a menos de 96 bloques", util.vector().topOf(radar), true);
        texto(scene, "Si hay un Núcleo cerca también dice cuánto falta para la noche, qué oleada toca y cuántos quedan", util.vector().topOf(radar), false);
        scene.world().modifyBlock(lampara, st -> st.setValue(RedstoneLampBlock.LIT, true), false);
        texto(scene, "Da una señal de redstone más fuerte cuantos más enemigos ve: úsala para sirenas, puertas o luces", util.vector().topOf(lampara), true);
    }

    public static void mando(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("centro_mando", "Manejar todas las torretas desde el Centro de mando");
        mostrar(scene, util);
        BlockPos mando = util.grid().at(2, 1, 3), t1 = util.grid().at(1, 1, 1), t2 = util.grid().at(3, 1, 1);
        encender(scene, mando);
        encender(scene, t1);
        encender(scene, t2);
        scene.overlay().showControls(util.vector().topOf(mando), Pointing.DOWN, 60).rightClick();
        texto(scene, "El Centro de mando junta en una pantalla todas las torretas a menos de 48 bloques", util.vector().topOf(mando), true);
        texto(scene, "Ves cómo están y desde ahí las enciendes, las apagas o cambias a quién disparan, una a una o todas a la vez", util.vector().topOf(t1), true);
        texto(scene, "Si a alguna le falta energía o munición, da una señal de redstone para avisarte", util.vector().topOf(mando), false);
    }

    public static void fabrica(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("fabrica_municion", "Munición sin parar con la Fábrica de munición");
        mostrar(scene, util);
        BlockPos fabrica = util.grid().at(2, 1, 2), cofre = util.grid().at(3, 1, 2);
        encender(scene, fabrica);
        scene.overlay().showControls(util.vector().topOf(fabrica), Pointing.DOWN, 60).rightClick();
        texto(scene, "La Fábrica de munición hace balas, proyectiles o misiles. Eliges cuál con las flechas de su pantalla", util.vector().topOf(fabrica), true);
        clic(scene, util.vector().topOf(fabrica), Items.GUNPOWDER);
        texto(scene, "Con los mismos materiales salen muchas más que a mano. Le puedes meter el hierro y la pólvora con tubos o tolvas", util.vector().topOf(fabrica), false);
        texto(scene, "Lo que fabrica va al cofre o al tubo que tenga pegado: con tubos llegas a todas las torretas", util.vector().topOf(cofre), true);
    }
}
