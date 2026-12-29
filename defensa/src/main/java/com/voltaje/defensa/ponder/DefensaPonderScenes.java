package com.voltaje.defensa.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.asalto.AsaltoEntity;
import com.voltaje.defensa.asalto.TitanEntity;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.barrera.PinchosBlockEntity;
import com.voltaje.defensa.campo.CampoEnergiaBlock;
import com.voltaje.defensa.canon.BaseCanonBlock;
import com.voltaje.defensa.capsula.CapsulaEntity;
import com.voltaje.defensa.capsula.PlanoBunker;
import com.voltaje.defensa.granada.GranadaEntity;
import com.voltaje.defensa.granada.PozoGravedadEntity;
import com.voltaje.defensa.granada.TipoGranada;
import com.voltaje.defensa.guerra.ColorEquipo;
import com.voltaje.defensa.guerra.NucleoGuerraBlockEntity;
import com.voltaje.defensa.mar.BarcoGuerraEntity;
import com.voltaje.defensa.mar.BarcoPirataEntity;
import com.voltaje.defensa.mar.PirataEntity;
import com.voltaje.defensa.nucleo.GusanoEntity;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.orbital.RayoOrbitalEntity;
import com.voltaje.defensa.ovni.NaveNodrizaEntity;
import com.voltaje.defensa.ovni.OvniEntity;
import com.voltaje.defensa.ovni.PlasmaEntity;
import com.voltaje.defensa.ovni.PlatilloEntity;
import com.voltaje.defensa.ovni.TransmisorBlockEntity;
import com.voltaje.defensa.panico.BotonPanicoBlockEntity;
import com.voltaje.defensa.porton.PortonBlock;
import com.voltaje.defensa.porton.PortonBlockEntity;
import com.voltaje.defensa.puente.PuenteBlock;
import com.voltaje.defensa.puente.PuenteBlockEntity;
import com.voltaje.defensa.senuelo.SenueloBlockEntity;
import com.voltaje.defensa.silo.CompuertaSiloBlock;
import com.voltaje.defensa.silo.MisilSiloEntity;
import com.voltaje.defensa.silo.SiloBlock;
import com.voltaje.defensa.silo.SiloBlockEntity;
import com.voltaje.defensa.torreta.TorretaBase;
import com.voltaje.defensa.trampa.PrensaBlockEntity;
import com.voltaje.defensa.trampa.SueloFalsoBlock;
import com.voltaje.defensa.trampa.SueloFalsoBlockEntity;
import com.voltaje.defensa.vehiculo.HelicopteroEntity;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.multibloque.Parte;

import net.createmod.catnip.math.Pointing;
import net.createmod.ponder.api.element.ElementLink;
import net.createmod.ponder.api.element.EntityElement;
import net.createmod.ponder.api.scene.SceneBuilder;
import net.createmod.ponder.api.scene.SceneBuildingUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Rotations;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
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
        texto(scene, "Los enemigos salen a unos 30 bloques y van a por él. Cada oleada son más y más duros, y cada 5 llega un jefe", util.vector().topOf(nucleo), true);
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

    // ---------------------------------------------------------------- 0.2.0

    public static void francotiradora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_francotiradora", "Acertar desde muy lejos con la Torreta francotiradora");
        mostrar(scene, util);
        BlockPos t = util.grid().at(2, 1, 2);
        Vec3 donde = util.vector().topOf(util.grid().at(4, 0, 0));
        encender(scene, t);
        clic(scene, util.vector().topOf(t).add(0, 0.6, 0), DefensaItems.BALA_PERFORANTE.get());
        texto(scene, "La Francotiradora usa balas perforantes y llega a 80 bloques. Ponla en lo más alto de la base", util.vector().topOf(t), true);
        var z = bicho(scene, EntityType.ZOMBIE, donde, 45);
        apuntar(scene, t, donde.add(0, 1.4, 0));
        scene.idle(25);
        disparar(scene, t);
        scene.idle(2);
        caer(scene, z, donde);
        scene.idle(10);
        apuntar(scene, t, null);
        texto(scene, "Hace muchísimo daño y atraviesa la armadura, pero solo dispara cada 5 segundos", util.vector().topOf(t), true);
        texto(scene, "Siempre elige al enemigo con más vida: ideal contra los jefes y los Escuderos", util.vector().topOf(t), false);
    }

    public static void sonica(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_sonica", "Empujar a los enemigos con la Torreta sónica");
        mostrar(scene, util);
        BlockPos t = util.grid().at(2, 1, 2);
        encender(scene, t);
        Vec3 a = util.vector().topOf(util.grid().at(3, 0, 1)), b = util.vector().topOf(util.grid().at(4, 0, 0));
        var z1 = bicho(scene, EntityType.ZOMBIE, a, 45);
        apuntar(scene, t, b.add(0, 0.9, 0));
        scene.idle(15);
        disparar(scene, t);
        scene.idle(3);
        // sale despedido hacia la esquina
        for (int i = 1; i <= 8; i++) {
            Vec3 q = a.lerp(b, i / 8.0).add(0, Math.sin(i / 8.0 * Math.PI) * 0.6, 0);
            scene.world().modifyEntity(z1, e -> e.setPos(q));
            scene.idle(1);
        }
        texto(scene, "La Torreta sónica lanza una onda que empuja hacia atrás a todos los enemigos que tenga delante", util.vector().topOf(t), true);
        disparar(scene, t);
        texto(scene, "Hace poco daño y no usa munición, solo energía: 400 FE por onda. Llega a 10 bloques", util.vector().topOf(t), false);
        caer(scene, z1, b);
        apuntar(scene, t, null);
        texto(scene, "Úsala para tirarlos por un foso o devolverlos a los pinchos y las minas una y otra vez", util.vector().topOf(t), true);
    }

    public static void reparadora(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_reparadora", "Muros siempre enteros con la Torreta reparadora");
        mostrar(scene, util);
        BlockPos t = util.grid().at(3, 1, 1), roto = util.grid().at(1, 1, 3);
        encender(scene, t);
        texto(scene, "La Torreta reparadora no ataca: busca muros blindados agrietados a menos de 12 bloques y los arregla", util.vector().topOf(t), true);
        apuntar(scene, t, util.vector().centerOf(roto));
        scene.idle(12);
        for (int i = 2; i >= 0; i--) {
            final int g = i;
            disparar(scene, t);
            scene.world().modifyBlock(roto, st -> st.setValue(MuroBlindadoBlock.GRIETAS, g), false);
            particulas(scene, util.vector().blockSurface(roto, Direction.NORTH), ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO, 3, 3);
            scene.idle(20);
        }
        apuntar(scene, t, null);
        texto(scene, "También te cura a ti, a tu equipo, a tus mascotas y a los gólems de hierro: un corazón por segundo", util.vector().topOf(t), true);
        texto(scene, "En su pantalla eliges si hace las dos cosas o solo una. Gasta 500 FE cada vez", util.vector().topOf(t), false);
    }

    public static void tripulada(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_tripulada", "Disparar tú mismo con la Torreta tripulada");
        mostrar(scene, util);
        BlockPos t = util.grid().at(2, 1, 2);
        encender(scene, t);
        Vec3 arriba = util.vector().topOf(t).add(0, 0.5, 0), donde = util.vector().topOf(util.grid().at(4, 0, 0));
        scene.overlay().showControls(arriba.add(0, 0.5, 0), Pointing.DOWN, 60).rightClick();
        texto(scene, "Clic derecho para sentarte. Apuntas con la mirada y disparas manteniendo pulsado el clic izquierdo", arriba, true);
        var z = bicho(scene, EntityType.ZOMBIE, donde, 45);
        apuntar(scene, t, donde.add(0, 1, 0));
        scene.idle(12);
        for (int i = 0; i < 12; i++) {
            scene.world().modifyBlockEntity(t, TorretaBase.class, b -> b.triggerEvent(1, 0));
            disparar(scene, t);
            scene.idle(3);
        }
        caer(scene, z, donde);
        texto(scene, "Usa cajas de balas y energía. Si se queda sin ellas, coge las que lleves tú en el inventario", arriba, true);
        apuntar(scene, t, null);
        scene.overlay().showControls(arriba.add(0, 0.5, 0), Pointing.DOWN, 60).rightClick().whileSneaking();
        texto(scene, "Agáchate para bajarte. Agachado y con clic derecho abres su pantalla para cargarla", arriba, false);
    }

    public static void canon(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("canon_pesado", "Montar el Cañón pesado");
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        BlockPos c = util.grid().at(2, 2, 2);
        for (int z = 1; z <= 3; z++)
            for (int x = 1; x <= 3; x++) {
                scene.world().showSection(util.select().position(x, 1, z), Direction.DOWN);
                scene.idle(3);
            }
        scene.world().showSection(util.select().position(2, 1, 4), Direction.DOWN);
        scene.idle(10);
        texto(scene, "El Cañón pesado necesita una plataforma de 3x3 bases del cañón", util.vector().topOf(util.grid().at(2, 1, 2)), true);
        scene.world().showSection(util.select().position(c), Direction.DOWN);
        scene.idle(15);
        for (int i = 0; i < 9; i++) {
            final int n = i;
            scene.world().modifyBlock(util.grid().at(1 + i % 3, 1, 1 + i / 3), st -> st.setValue(BaseCanonBlock.PIEZA, n), false);
        }
        encender(scene, c);
        particulas(scene, util.vector().topOf(util.grid().at(2, 1, 2)), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 15, 4);
        texto(scene, "Pon el cañón encima de la base del centro y se unen todas en una sola máquina", util.vector().topOf(c), true);
        clic(scene, util.vector().blockSurface(util.grid().at(1, 1, 1), Direction.NORTH), DefensaItems.OBUS.get());
        texto(scene, "La energía y los obuses pueden entrar por cualquiera de las nueve bases", util.vector().blockSurface(util.grid().at(1, 1, 1), Direction.NORTH), false);
        apuntar(scene, c, util.vector().of(12, 5, -8));
        scene.idle(25);
        for (int i = 0; i < 2; i++) {
            disparar(scene, c);
            scene.idle(30);
        }
        apuntar(scene, c, null);
        texto(scene, "Dispara cada 6 segundos a 64 bloques y prefiere a los jefes. La explosión no rompe nada", util.vector().topOf(c), true);
        texto(scene, "A los que tiene a menos de 7 bloques no les puede dar: protégelo con otras torretas", util.vector().topOf(c), false);
    }

    public static void orbital(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("mando_orbital", "Disparar desde el espacio con el Mando orbital");
        mostrar(scene, util);
        Vec3 suelo = util.vector().topOf(util.grid().at(2, 0, 2));
        texto(scene, "Lanza antes un satélite con el cohete de Voltaje, y carga el mando en un cargador: cada disparo gasta 250.000 FE", suelo, true);
        Vec3 a = util.vector().topOf(util.grid().at(1, 0, 2)), b = util.vector().topOf(util.grid().at(3, 0, 1)), c = util.vector().topOf(util.grid().at(3, 0, 3));
        var z1 = bicho(scene, EntityType.ZOMBIE, a, -90);
        var z2 = bicho(scene, EntityType.ZOMBIE, b, 45);
        var z3 = bicho(scene, EntityType.CREEPER, c, 135);
        clic(scene, suelo, DefensaItems.MANDO_ORBITAL.get());
        texto(scene, "Clic derecho mirando al sitio, hasta a 160 bloques. Tienes tres segundos para apartarte", suelo, true);
        var rayo = scene.world().createEntity(w -> {
            RayoOrbitalEntity r = new RayoOrbitalEntity(DefensaRegistro.RAYO_ORBITAL.get(), w);
            r.setPos(suelo);
            r.setEscala(0.22f);
            return r;
        });
        scene.idle(RayoOrbitalEntity.AVISO + 6);
        caer(scene, z1, a);
        caer(scene, z2, b);
        scene.idle(6);
        caer(scene, z3, c);
        scene.idle(45);
        scene.world().modifyEntity(rayo, Entity::discard);
        texto(scene, "El rayo dura cinco segundos, persigue a los enemigos y abre un cráter. A los jugadores no les hace nada, y lo blindado aguanta", suelo, true);
        texto(scene, "Agachado y clic derecho, el mando cambia a un rayo que no rompe bloques", suelo, false);
    }

    public static void campo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("poste_energia", "Cerrar el paso con el Muro de energía");
        mostrar(scene, util);
        BlockPos a = util.grid().at(0, 1, 2), b = util.grid().at(4, 1, 2), medio = util.grid().at(2, 1, 2);
        texto(scene, "Pon dos postes de energía uno enfrente del otro, a 10 bloques o menos", util.vector().topOf(b), true);
        for (int y = 1; y <= 2; y++) {
            encender(scene, a.above(y - 1));
            encender(scene, b.above(y - 1));
            for (int x = 1; x <= 3; x++) {
                int tope = (x == 1 ? 1 : 0) | (x == 3 ? 2 : 0);
                scene.world().setBlock(util.grid().at(x, y, 2), DefensaBlocks.CAMPO_ENERGIA.getDefaultState()
                        .setValue(CampoEnergiaBlock.EJE, Direction.Axis.X).setValue(CampoEnergiaBlock.TOPE, tope), false);
            }
        }
        scene.idle(10);
        texto(scene, "Con energía sale un campo entre los dos. Apila más postes para hacerlo más alto", util.vector().centerOf(medio.above()), true);
        Vec3 donde = util.vector().topOf(util.grid().at(2, 0, 1));
        var z = bicho(scene, EntityType.ZOMBIE, donde, 0);
        particulas(scene, util.vector().of(2.5, 2, 1.9), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 3, 40);
        texto(scene, "Los enemigos y sus flechas no pasan, y se llevan un calambrazo si lo tocan. Tú y tus torretas sí", util.vector().centerOf(medio), true);
        caer(scene, z, donde);
        texto(scene, "Una señal de redstone en un poste lo apaga. El Coloso no lo rompe, pero sus golpes le quitan energía", util.vector().topOf(b.above()), false);
    }

    public static void porton(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("porton_blindado", "Una entrada grande con el Portón blindado");
        mostrar(scene, util);
        BlockPos esquina = util.grid().at(1, 1, 2);
        texto(scene, "Pon portones blindados formando un rectángulo: de 2 a 5 de alto y hasta 5 de ancho", util.vector().blockSurface(util.grid().at(2, 2, 2), Direction.NORTH), true);
        scene.overlay().showControls(util.vector().blockSurface(util.grid().at(2, 2, 2), Direction.NORTH), Pointing.RIGHT, 40).rightClick();
        scene.idle(10);
        // la fila de arriba se queda; las demás suben
        scene.world().modifyBlocks(util.select().fromTo(1, 1, 2, 3, 2, 2), st -> st.setValue(PortonBlock.FASE, PortonBlock.Fase.MUEVE), false);
        scene.world().modifyBlockEntityNBT(util.select().position(esquina), PortonBlockEntity.class, nbt -> {
            nbt.putInt("Ancho", 3);
            nbt.putInt("Alto", 3);
            nbt.putBoolean("Abriendo", true);
        });
        scene.idle(30);
        texto(scene, "Clic derecho o una señal de redstone y sube entero. La fila de arriba no se mueve: ahí se guarda lo demás", util.vector().blockSurface(util.grid().at(2, 3, 2), Direction.NORTH), true);
        scene.world().modifyBlockEntityNBT(util.select().position(esquina), PortonBlockEntity.class, nbt -> nbt.putBoolean("Abriendo", false));
        scene.idle(25);
        scene.world().modifyBlocks(util.select().fromTo(1, 1, 2, 3, 2, 2), st -> st.setValue(PortonBlock.FASE, PortonBlock.Fase.CERRADO), false);
        texto(scene, "Al bajar aparta a quien pille debajo, y a los monstruos además les hace daño. Las explosiones no lo rompen", util.vector().blockSurface(util.grid().at(2, 1, 2), Direction.NORTH), true);
    }

    public static void pinchos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("pinchos_electricos", "Un suelo con sorpresa: los Pinchos eléctricos");
        mostrar(scene, util);
        for (int x = 1; x <= 3; x++) {
            encender(scene, util.grid().at(x, 1, 2));
            scene.idle(3);
        }
        BlockPos medio = util.grid().at(2, 1, 2);
        texto(scene, "Los Pinchos eléctricos son un bloque de suelo. Con energía, saltan cuando un monstruo los pisa", util.vector().topOf(medio), true);
        Vec3 donde = util.vector().topOf(medio);
        var z = bicho(scene, EntityType.ZOMBIE, donde, 180);
        scene.idle(10);
        for (int i = 0; i < 2; i++) {
            scene.world().modifyBlockEntity(medio, PinchosBlockEntity.class, p -> p.triggerEvent(1, 0));
            particulas(scene, donde.add(0, 0.6, 0), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 10, 3);
            scene.idle(28);
        }
        caer(scene, z, donde);
        texto(scene, "Hacen bastante daño y lo dejan casi parado. Gastan 150 FE cada vez", util.vector().topOf(medio), true);
        texto(scene, "Los que están pegados se pasan la energía. Tú y tus animales podéis pisarlos sin peligro", util.vector().topOf(util.grid().at(1, 1, 2)), false);
    }

    public static void dron(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("hangar_dron", "Vigilancia aérea con el Dron centinela");
        mostrar(scene, util);
        BlockPos h = util.grid().at(2, 1, 2);
        texto(scene, "Dale energía al Hangar y saca solo su Dron centinela", util.vector().topOf(h), true);
        encender(scene, h);
        Vec3 casa = util.vector().of(2.5, 1.45, 2.5);
        var d = scene.world().createEntity(w -> {
            Entity e = DefensaRegistro.DRON.get().create(w);
            e.setPos(casa);
            e.setOldPosAndRot();
            return e;
        });
        scene.idle(15);
        for (int i = 1; i <= 20; i++) {
            Vec3 q = casa.add(0, i * 0.1, 0);
            scene.world().modifyEntity(d, e -> e.setPos(q));
            scene.idle(1);
        }
        for (int i = 0; i <= 40; i++) {
            double an = i / 40.0 * 2 * Math.PI, r = Math.min(1, i / 8.0) * Math.min(1, (40 - i) / 8.0) * 1.4;
            Vec3 q = casa.add(Math.sin(an) * r, 2, Math.cos(an) * r);
            float giro = (float) -Math.toDegrees(an) - 90;
            scene.world().modifyEntity(d, e -> {
                e.setPos(q);
                e.setYRot(giro);
            });
            scene.idle(1);
        }
        texto(scene, "Da vueltas alrededor y ataca con su láser a los enemigos que ve, también a los que vuelan", util.vector().of(2.5, 3.6, 2.5), true);
        for (int i = 19; i >= 0; i--) {
            Vec3 q = casa.add(0, i * 0.1, 0);
            scene.world().modifyEntity(d, e -> e.setPos(q));
            scene.idle(1);
        }
        texto(scene, "Cuando le queda poca batería vuelve a cargarse. Con clic derecho en el hangar lo llamas a casa", util.vector().topOf(h), true);
    }

    public static void senuelo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("senuelo", "Engañar a los enemigos con el Señuelo");
        mostrar(scene, util);
        BlockPos s = util.grid().at(2, 1, 2);
        encender(scene, s);
        scene.idle(10);
        texto(scene, "El Señuelo proyecta una persona de luz. Los enemigos a menos de 24 bloques van a por ella en vez de a por ti", util.vector().topOf(s).add(0, 1, 0), true);
        Vec3 a = util.vector().topOf(util.grid().at(3, 0, 1)), b = util.vector().topOf(util.grid().at(1, 0, 1));
        var z1 = bicho(scene, EntityType.ZOMBIE, a, 45);
        var z2 = bicho(scene, EntityType.ZOMBIE, b, -45);
        for (int i = 0; i < 4; i++) {
            scene.idle(12);
            scene.world().modifyBlockEntity(s, SenueloBlockEntity.class, x -> x.triggerEvent(1, 0));
            particulas(scene, util.vector().topOf(s).add(0, 0.8, 0), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 5, 2);
        }
        texto(scene, "No se rompe, pero cada golpe le quita energía. Cuando se queda sin ella, se apaga", util.vector().topOf(s), true);
        caer(scene, z1, a);
        caer(scene, z2, b);
        texto(scene, "Rodéalo de minas, pinchos y torretas. A los jefes no los engaña", util.vector().topOf(s), false);
    }

    public static void enemigos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("enemigos", "Los enemigos especiales de las oleadas");
        mostrar(scene, util);
        Vec3 a = util.vector().topOf(util.grid().at(1, 0, 2)), b = util.vector().topOf(util.grid().at(3, 0, 2));
        var t = bicho(scene, DefensaRegistro.TALADRADOR.get(), a, 180);
        scene.idle(10);
        texto(scene, "El Taladrador llega desde la oleada 7. Va en línea recta y agujerea todo lo que tenga delante, también los muros", a.add(0, 1.6, 0), true);
        var e = bicho(scene, DefensaRegistro.ESCUDERO.get(), b, 180);
        scene.idle(10);
        texto(scene, "El Escudero, desde la 9, para los disparos con su burbuja. La Francotiradora la atraviesa", b.add(0, 1.6, 0), true);
        caer(scene, t, a);
        caer(scene, e, b);
        texto(scene, "Cada 5 oleadas viene un jefe: primero un Coloso, luego el Dirigible de guerra, que bombardea desde el aire", util.vector().topOf(util.grid().at(2, 0, 2)), true);
    }

    // ---------------------------------------------------------------- 0.3.0

    /** Mueve algo en línea recta, girado hacia donde va. */
    private static void mover(CreateSceneBuilder scene, ElementLink<EntityElement> quien, Vec3 de, Vec3 a, int ticks) {
        float giro = (float) Math.toDegrees(Math.atan2(de.x - a.x, a.z - de.z));
        for (int i = 1; i <= ticks; i++) {
            Vec3 q = de.lerp(a, i / (double) ticks);
            scene.world().modifyEntity(quien, e -> {
                e.setPos(q);
                e.setYRot(giro);
                e.setYBodyRot(giro);
                e.setYHeadRot(giro);
            });
            scene.idle(1);
        }
    }

    /** El Gusano, en pequeño: sale por un lado de la base, cae por el otro y se mete entero. */
    private static void gusano(CreateSceneBuilder scene, Vec3 sale, Vec3 entra) {
        var g = scene.world().createEntity(w -> {
            GusanoEntity e = new GusanoEntity(DefensaRegistro.GUSANO.get(), w);
            e.setEscala(0.38f);
            e.setPos(sale.x, 0.05, sale.z);
            e.setOldPosAndRot();
            return e;
        });
        int salto = 34, dentro = 26;
        particulas(scene, sale, ParticleTypes.CLOUD, new Vec3(0, 0.1, 0), 8, 4);
        for (int i = 1; i <= salto + dentro; i++) {
            Vec3 q;
            float baja;
            if (i <= salto) {
                double f = i / (double) salto;
                q = new Vec3(Mth.lerp(f, sale.x, entra.x), 0.05 + 4 * 3.4 * f * (1 - f), sale.z);
                baja = (float) -Math.toDegrees(Math.atan2(4 * 3.4 * (1 - 2 * f), entra.x - sale.x));
            } else {
                // ya dentro de la base, va y viene hasta que entra la cola
                double x = (i - salto) * 0.31, ancho = entra.x - sale.x, y = x % (2 * ancho);
                q = new Vec3(entra.x - (y < ancho ? y : 2 * ancho - y), 0.05, sale.z);
                baja = 0;
            }
            if (i == salto)
                particulas(scene, entra, ParticleTypes.CLOUD, new Vec3(0, 0.1, 0), 8, 4);
            scene.world().modifyEntity(g, e -> {
                e.setPos(q);
                e.setYRot(-90);
                e.yRotO = -90;
                e.xRotO = e.getXRot();
                e.setXRot(baja);
            });
            scene.idle(1);
        }
        scene.world().modifyEntity(g, Entity::discard);
    }

    private static void granada(CreateSceneBuilder scene, TipoGranada cual, Vec3 de, Vec3 a) {
        var g = scene.world().createEntity(w -> {
            GranadaEntity e = new GranadaEntity(DefensaRegistro.GRANADA.get(), w);
            e.setTipo(cual);
            e.setNoGravity(true);
            e.setPos(de);
            return e;
        });
        for (int i = 1; i <= 16; i++) {
            double f = i / 16.0;
            Vec3 q = de.lerp(a, f).add(0, Math.sin(f * Math.PI) * 1.6, 0);
            scene.world().modifyEntity(g, e -> e.setPos(q));
            scene.idle(1);
        }
        scene.world().modifyEntity(g, Entity::discard);
    }

    public static void silo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("silo_misiles", "Montar y usar el Silo de misiles");
        scene.scaleSceneView(0.8f);
        BlockPos c = util.grid().at(2, 2, 1), techo = util.grid().at(2, 4, 2);
        scene.world().showSection(util.select().layer(0), Direction.UP);
        scene.idle(10);
        for (int y = 1; y <= 4; y++) {
            scene.world().showSection(util.select().layer(y), Direction.DOWN);
            scene.idle(8);
        }
        texto(scene, "El Silo es hueco: 3x3 de base y de 4 a 6 bloques de alto, con paredes de carcasa. El Silo de misiles va en el centro de un lado", util.vector().blockSurface(c, Direction.NORTH), true);
        texto(scene, "Y la compuerta, en el centro de arriba, con el cielo libre", util.vector().topOf(techo), false);
        for (int x = 1; x <= 3; x++)
            for (int y = 1; y <= 4; y++)
                for (int z = 1; z <= 3; z++) {
                    final int parte = x - 1 + 4 * (y == 1 ? 0 : y == 4 ? 2 : 1) + 16 * (z - 1);
                    scene.world().modifyBlock(util.grid().at(x, y, z), st -> st.hasProperty(Parte.PARTE) ? st.setValue(Parte.PARTE, parte)
                            : st.hasProperty(CompuertaSiloBlock.FORMADA) ? st.setValue(CompuertaSiloBlock.FORMADA, true)
                            : st.hasProperty(SiloBlock.FORMADO) ? st.setValue(SiloBlock.FORMADO, true) : st, false);
                }
        particulas(scene, util.vector().topOf(techo), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 15, 4);
        clic(scene, util.vector().blockSurface(c, Direction.NORTH), DefensaItems.MISIL_EXPLOSIVO.get());
        texto(scene, "Mete los misiles con clic derecho o con tubos: explosivo, incendiario o nuclear. Cada lanzamiento gasta 100.000 FE", util.vector().blockSurface(c, Direction.NORTH), true);
        scene.overlay().showControls(util.vector().blockSurface(c, Direction.NORTH), Pointing.DOWN, 60).rightClick();
        texto(scene, "En su pantalla hay un mapa: haz clic en el objetivo, hasta a 512 bloques, elige la cabeza y pulsa Lanzar", util.vector().blockSurface(c, Direction.NORTH), true);
        encender(scene, c);
        scene.world().modifyBlockEntityNBT(util.select().position(c), SiloBlockEntity.class, nbt -> {
            nbt.putInt("Abajo", 1);
            nbt.putInt("Arriba", 2);
            nbt.putInt("Cuenta", 0);
        });
        scene.idle(SiloBlockEntity.ABRE);
        scene.world().modifyBlock(techo, st -> st.setValue(CompuertaSiloBlock.ABIERTA, true), false);
        scene.idle(SiloBlockEntity.SALE - SiloBlockEntity.ABRE);
        var m = scene.world().createEntity(w -> {
            MisilSiloEntity e = new MisilSiloEntity(DefensaRegistro.MISIL_SILO.get(), w);
            e.setPos(2.5, 2, 2.5);
            return e;
        });
        particulas(scene, util.vector().topOf(techo), ParticleTypes.CAMPFIRE_COSY_SMOKE, new Vec3(0, 0.05, 0), 6, 30);
        for (int i = 1; i <= 45; i++) {
            Vec3 q = new Vec3(2.5, 2 + i * i * 0.012, 2.5);
            scene.world().modifyEntity(m, e -> e.setPos(q));
            scene.idle(1);
        }
        scene.world().modifyEntity(m, Entity::discard);
        scene.idle(10);
        texto(scene, "La explosiva y la incendiaria solo hieren a los enemigos. La nuclear hiere a todos y deja radiación: apártate más de 50 bloques", util.vector().topOf(techo), true);
        scene.world().modifyBlock(techo, st -> st.setValue(CompuertaSiloBlock.ABIERTA, false), false);
        texto(scene, "Con «Romper: sí» el misil abre un cráter de verdad. Un pulso de redstone también lo lanza", util.vector().blockSurface(c, Direction.NORTH), false);
    }

    public static void vehiculos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("vehiculos", "El Mecha, el Tanque y su estación");
        scene.scaleSceneView(0.7f);
        mostrar(scene, util);
        BlockPos est = util.grid().at(2, 1, 3);
        Vec3 sitio = util.vector().of(2.5, 1, 1.2), encima = util.vector().of(2.5, 1.3125, 3.5);
        var m = bicho(scene, DefensaRegistro.MECHA.get(), sitio, 180);
        texto(scene, "Clic derecho en el suelo para poner el Mecha, y otro en él para subirte. Agachado y clic derecho lo recoges", sitio.add(0, 2.5, 0), true);
        clic(scene, sitio.add(0, 3, 0), DefensaItems.BALAS.get());
        texto(scene, "Se carga con balas y misiles. Clic izquierdo dispara la ametralladora y clic derecho los cohetes", sitio.add(0, 2.5, 0), true);
        mover(scene, m, sitio, encima, 40);
        encender(scene, est);
        particulas(scene, encima, ParticleTypes.ELECTRIC_SPARK, new Vec3(0, 0.05, 0), 3, 30);
        texto(scene, "Encima de la Estación blindada, o pegado a ella, se le carga la batería y se arregla el blindaje", util.vector().topOf(est), true);
        scene.world().modifyEntity(m, Entity::discard);
        scene.idle(10);
        var t = bicho(scene, DefensaRegistro.TANQUE.get(), sitio, 180);
        texto(scene, "El Tanque es para dos: el primero conduce y el segundo maneja el cañón, que usa obuses. Solo también puedes con todo", sitio.add(0, 1.6, 0), true);
        texto(scene, "Los golpes se los lleva el blindaje, no tú. Si se queda sin él se avería, pero no se pierde: repáralo con acero", sitio.add(0, 1.6, 0), false);
        scene.world().modifyEntity(t, Entity::discard);
    }

    public static void cuartel(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("cuartel_robots", "Soldados robot con el Cuartel");
        mostrar(scene, util);
        BlockPos c = util.grid().at(2, 1, 3);
        encender(scene, c);
        texto(scene, "El Cuartel monta soldados robot: cada uno gasta 6 de acero, 1 circuito y energía. Puede tener hasta 4", util.vector().topOf(c), true);
        Vec3 a = util.vector().topOf(util.grid().at(2, 0, 2)), b = util.vector().topOf(util.grid().at(1, 0, 1)), d = util.vector().topOf(util.grid().at(3, 0, 1));
        var s1 = bicho(scene, DefensaRegistro.SOLDADO.get(), a, 180);
        particulas(scene, a, ParticleTypes.CLOUD, Vec3.ZERO, 8, 3);
        mover(scene, s1, a, b, 15);
        var s2 = bicho(scene, DefensaRegistro.SOLDADO.get(), a, 180);
        particulas(scene, a, ParticleTypes.CLOUD, Vec3.ZERO, 8, 3);
        mover(scene, s2, a, d, 15);
        clic(scene, b, DefensaItems.PLANO_PATRULLA.get());
        texto(scene, "Con un Plano de patrulla marcas los puntos con clic derecho en el suelo, hasta 8. Luego dáselo al Cuartel", b, true);
        mover(scene, s1, b, d.add(-1, 0, 0), 12);
        mover(scene, s2, d, util.vector().topOf(util.grid().at(4, 0, 1)), 12);
        texto(scene, "Patrullan esa ruta y disparan a los enemigos que ven. En la pantalla también puedes ponerlos de guardia, o que te sigan", util.vector().topOf(c), true);
        texto(scene, "Cuando les queda poca vida vuelven solos a repararse. También puedes hacerlo tú con acero en la mano", util.vector().topOf(c), false);
    }

    public static void camaras(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("camaras", "Vigilar la base con cámaras");
        mostrar(scene, util);
        BlockPos cam = util.grid().at(1, 3, 2), mon = util.grid().at(3, 1, 2);
        texto(scene, "La cámara se pone en una pared, en el techo o en el suelo. Ponle nombre en un yunque para reconocerla", util.vector().centerOf(cam), true);
        encender(scene, mon);
        scene.overlay().showControls(util.vector().topOf(mon), Pointing.DOWN, 60).rightClick();
        texto(scene, "Con clic derecho en el monitor ves en directo lo que ve cada cámara a menos de 64 bloques", util.vector().blockSurface(mon, Direction.NORTH), true);
        texto(scene, "Cambia de cámara con las flechas y muévela con el ratón. Mientras miras, tu cuerpo se queda donde estaba", util.vector().blockSurface(mon, Direction.NORTH), false);
        Vec3 donde = util.vector().topOf(util.grid().at(1, 0, 0));
        var z = bicho(scene, EntityType.ZOMBIE, donde, 0);
        scene.world().modifyBlock(util.grid().at(4, 1, 2), st -> st.setValue(RedstoneLampBlock.LIT, true), false);
        scene.effects().indicateRedstone(mon);
        texto(scene, "Si una cámara ve a un enemigo se le enciende la luz roja, y el monitor da señal de redstone", util.vector().centerOf(cam), true);
        caer(scene, z, donde);
        scene.world().modifyBlock(util.grid().at(4, 1, 2), st -> st.setValue(RedstoneLampBlock.LIT, false), false);
        scene.idle(10);
    }

    public static void granadas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("granadas", "Las cuatro granadas");
        mostrar(scene, util);
        Vec3 mano = util.vector().of(4.5, 2.4, 0.5), centro = util.vector().topOf(util.grid().at(1, 0, 3));
        Vec3 a = util.vector().topOf(util.grid().at(0, 0, 3)), b = util.vector().topOf(util.grid().at(2, 0, 4));
        var z1 = bicho(scene, EntityType.ZOMBIE, a, -135);
        var z2 = bicho(scene, EntityType.ZOMBIE, b, -135);
        texto(scene, "Se lanzan con clic derecho. Rebotan, y estallan al segundo y medio o al dar a un enemigo. A ti no te hieren", mano, true);
        granada(scene, TipoGranada.EXPLOSIVA, mano, centro);
        particulas(scene, centro.add(0, 0.5, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 3, 3);
        caer(scene, z1, a);
        caer(scene, z2, b);
        texto(scene, "La explosiva hace mucho daño en 4 bloques, sin romper nada", centro, true);
        z1 = bicho(scene, EntityType.ZOMBIE, a, -135);
        z2 = bicho(scene, EntityType.ZOMBIE, b, -135);
        granada(scene, TipoGranada.CONGELANTE, mano, centro);
        particulas(scene, centro.add(0, 0.8, 0), ParticleTypes.SNOWFLAKE, Vec3.ZERO, 25, 12);
        texto(scene, "La congelante los deja clavados 8 segundos", centro, true);
        granada(scene, TipoGranada.ELECTRICA, mano, centro);
        particulas(scene, a.add(0, 1, 0), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 10, 8);
        particulas(scene, b.add(0, 1, 0), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 10, 8);
        texto(scene, "La eléctrica suelta un chispazo a cada enemigo: los paraliza un momento y los debilita", centro, true);
        granada(scene, TipoGranada.GRAVEDAD, mano, centro);
        var pozo = scene.world().createEntity(w -> {
            PozoGravedadEntity e = new PozoGravedadEntity(DefensaRegistro.POZO_GRAVEDAD.get(), w);
            e.setPos(centro.add(0, 1.3, 0));
            return e;
        });
        for (int i = 1; i <= 20; i++) {
            Vec3 qa = a.lerp(centro.add(-0.3, 0.5, 0), i / 20.0), qb = b.lerp(centro.add(0.3, 0.7, 0), i / 20.0);
            scene.world().modifyEntity(z1, e -> e.setPos(qa));
            scene.world().modifyEntity(z2, e -> e.setPos(qb));
            scene.idle(1);
        }
        texto(scene, "La de gravedad los junta en un punto durante 5 segundos y luego estalla. Perfecta antes de un mortero o un misil", centro.add(0, 1.3, 0), true);
        scene.world().modifyEntity(pozo, Entity::discard);
        particulas(scene, centro.add(0, 1, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 3, 3);
        caer(scene, z1, centro);
        caer(scene, z2, centro);
        scene.idle(20);
    }

    public static void tren(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("torreta_tren", "Un tren armado");
        mostrar(scene, util);
        BlockPos t = util.grid().at(2, 2, 2);
        texto(scene, "La Torreta para trenes funciona en el suelo como las demás, pero también subida a un tren o a cualquier cosa que se mueva", util.vector().topOf(t), true);
        clic(scene, util.vector().topOf(util.grid().at(3, 2, 2)), DefensaItems.BALAS.get());
        texto(scene, "En marcha no gasta energía. Coge las balas de los cofres y barriles que lleve el tren", util.vector().topOf(util.grid().at(3, 2, 2)), true);
        encender(scene, t);
        Vec3 donde = util.vector().topOf(util.grid().at(0, 0, 0));
        var z = bicho(scene, EntityType.ZOMBIE, donde, -45);
        apuntar(scene, t, donde.add(0, 1, 0));
        scene.idle(12);
        tiroteo(scene, util, t, z, donde, 10, 4);
        texto(scene, "Dispara a los monstruos a menos de 24 bloques sin que el tren tenga que parar", util.vector().topOf(t), true);
    }

    public static void bunker(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("bunker", "Piezas para tu búnker");
        mostrar(scene, util);
        Vec3 asp = util.vector().blockSurface(util.grid().at(1, 2, 2), Direction.NORTH), cri = util.vector().blockSurface(util.grid().at(3, 2, 2), Direction.NORTH);
        texto(scene, "La Aspillera tiene una ranura a la altura de los ojos: tú disparas desde dentro y nadie puede entrar", asp, true);
        texto(scene, "El Cristal blindado se ve a través, y ni las explosiones ni los Taladradores lo rompen", cri, true);
        texto(scene, "La Rejilla para a los enemigos, pero deja pasar las balas y las flechas. Las torretas ven y disparan a través", util.vector().blockSurface(util.grid().at(0, 1, 2), Direction.NORTH), true);
        BlockPos tr = util.grid().at(2, 0, 0);
        scene.overlay().showControls(util.vector().centerOf(tr), Pointing.DOWN, 40).rightClick();
        scene.idle(15);
        scene.world().modifyBlock(tr, st -> st.setValue(TrapDoorBlock.OPEN, true), false);
        texto(scene, "La Trampilla se abre con la mano o con redstone. Los monstruos no saben abrirla", util.vector().centerOf(tr), true);
        scene.world().modifyBlock(tr, st -> st.setValue(TrapDoorBlock.OPEN, false), false);
        scene.idle(10);
    }

    public static void tienda(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("nucleo_tienda", "Dificultad, noches especiales y tienda");
        mostrar(scene, util);
        BlockPos nucleo = util.grid().at(2, 1, 2);
        Vec3 n = util.vector().topOf(nucleo);
        scene.overlay().showControls(n, Pointing.DOWN, 60).rightClick();
        texto(scene, "En la pantalla del Núcleo eliges el nivel, de Fácil a Pesadilla. Cuanto más difícil, más enemigos y mejor botín", n, true);
        encender(scene, nucleo);
        texto(scene, "Desde la oleada 3 puede tocar una noche especial: niebla, lluvia de meteoritos o luna roja. El Núcleo avisa antes", n, true);
        var m = scene.world().createEntity(w -> {
            Entity e = DefensaRegistro.METEORITO.get().create(w);
            e.setNoGravity(true);
            e.setPos(-1, 8, 6);
            return e;
        });
        Vec3 cae = util.vector().topOf(util.grid().at(4, 0, 1));
        for (int i = 1; i <= 24; i++) {
            Vec3 q = new Vec3(-1, 8, 6).lerp(cae, i / 24.0);
            scene.world().modifyEntity(m, e -> e.setPos(q));
            scene.idle(1);
        }
        scene.world().modifyEntity(m, Entity::discard);
        particulas(scene, cae, ParticleTypes.EXPLOSION, Vec3.ZERO, 2, 3);
        particulas(scene, cae, ParticleTypes.LAVA, Vec3.ZERO, 8, 4);
        clic(scene, n, DefensaItems.CHATARRA_ASEDIO.get());
        texto(scene, "En la Tienda cambias la Chatarra de asedio por munición, granadas y mejoras", n, true);
        texto(scene, "La Baliza de refuerzos, la Placa de refuerzo y la Medalla del defensor solo salen ahí", n, false);
    }

    public static void enemigosNuevos(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("enemigos_nuevos", "Médicos, Saboteadores y el Gusano de acero");
        mostrar(scene, util);
        Vec3 a = util.vector().topOf(util.grid().at(1, 0, 2)), b = util.vector().topOf(util.grid().at(3, 0, 2)), z = util.vector().topOf(util.grid().at(1, 0, 0));
        var m = bicho(scene, DefensaRegistro.MEDICO.get(), a, 180);
        var zo = bicho(scene, EntityType.ZOMBIE, z, 180);
        particulas(scene, z.add(0, 1.5, 0), ParticleTypes.HAPPY_VILLAGER, Vec3.ZERO, 3, 30);
        texto(scene, "El Médico, desde la oleada 6, cura a los demás desde atrás. Ve primero a por él", a.add(0, 1.8, 0), true);
        caer(scene, zo, z);
        caer(scene, m, a);
        var s = bicho(scene, DefensaRegistro.SABOTEADOR.get(), b, 180);
        texto(scene, "El Saboteador, desde la 8, se acerca casi invisible y apaga una torreta 15 segundos. Las torretas solo lo ven a 8 bloques", b.add(0, 1.8, 0), true);
        caer(scene, s, b);
        Vec3 c = util.vector().topOf(util.grid().at(2, 0, 2));
        Vec3 sale = new Vec3(0.9, 1, 2.5), entra = new Vec3(4.1, 1, 2.5);
        particulas(scene, sale, ParticleTypes.POOF, Vec3.ZERO, 3, 60);
        texto(scene, "El Gusano de acero es un jefe que va por debajo del suelo. Cuando la tierra tiembla y sale polvo, apártate: sale justo ahí", c, true);
        gusano(scene, sale, entra);
        texto(scene, "Solo se le puede herir mientras está fuera. Dispárale al salir y mientras muerde", c, false);
    }

    // ---------------------------------------------------------------- 0.4.0

    /** Un texto mientras algo se sigue moviendo por detrás. */
    private static void textoMoviendo(CreateSceneBuilder scene, String text, Vec3 donde, java.util.function.IntConsumer cadaTick) {
        scene.overlay().showText(70).text(text).placeNearTarget().pointAt(donde).attachKeyFrame();
        for (int i = 0; i < 80; i++) {
            cadaTick.accept(i);
            scene.idle(1);
        }
    }

    /** El helicóptero en el aire en ese sitio, con el rotor a tope. */
    private static void volar(CreateSceneBuilder scene, ElementLink<EntityElement> h, Vec3 donde) {
        scene.world().modifyEntity(h, e -> {
            e.setPos(donde);
            if (e instanceof HelicopteroEntity x)
                x.potencia = 1;
        });
    }

    public static void helicoptero(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("helicoptero", "El helicóptero de combate");
        scene.scaleSceneView(0.6f);
        mostrar(scene, util);
        Vec3 suelo = util.vector().of(2.5, 1, 2.8), aire = util.vector().of(2.5, 3.6, 2.8);
        var h = bicho(scene, DefensaRegistro.HELICOPTERO.get(), suelo, 180);
        texto(scene, "Clic derecho en el suelo para poner el helicóptero, y otro en él para subirte. Caben 4", suelo.add(0, 2, 0), true);
        for (int i = 1; i <= 50; i++) {
            float f = i / 50f;
            Vec3 q = suelo.lerp(aire, f * f * (3 - 2 * f));
            scene.world().modifyEntity(h, e -> {
                e.setPos(q);
                if (e instanceof HelicopteroEntity x)
                    x.potencia = Math.min(1, 0.3f + f);
            });
            scene.idle(1);
        }
        textoMoviendo(scene, "Salto para subir y Control para bajar. Va hacia donde miras", aire.add(0, 1.4, 0), i -> volar(scene, h, aire.add(0, Math.sin(i * 0.12) * 0.08, 0)));
        Vec3 a = util.vector().topOf(util.grid().at(1, 0, 0)), b = util.vector().topOf(util.grid().at(4, 0, 0));
        var z1 = bicho(scene, EntityType.ZOMBIE, a, 0);
        var z2 = bicho(scene, EntityType.ZOMBIE, b, 0);
        Vec3 boca = aire.add(0, 0.4, -1.8);
        textoMoviendo(scene, "Clic izquierdo dispara la ametralladora, con balas. Clic derecho, los cohetes, con misiles", aire.add(0, 1, 0), i -> {
            volar(scene, h, aire.add(0, Math.sin(i * 0.12) * 0.08, 0));
            if (i > 14 && i < 40 && i % 3 == 0)
                particulas(scene, boca, ParticleTypes.CRIT, a.add(0, 1, 0).subtract(boca).scale(0.35), 2, 1);
            if (i == 40)
                caer(scene, z1, a);
            if (i > 46 && i < 58)
                particulas(scene, boca.lerp(b.add(0, 0.6, 0), (i - 46) / 12.0), ParticleTypes.CAMPFIRE_COSY_SMOKE, Vec3.ZERO, 2, 1);
            if (i == 58) {
                particulas(scene, b.add(0, 0.6, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 3, 2);
                caer(scene, z2, b);
            }
        });
        textoMoviendo(scene, "Si se queda sin energía no cae a plomo: baja despacio. Se carga y se arregla en la Estación blindada", aire.add(0, 1, 0),
                i -> volar(scene, h, aire.lerp(suelo, Mth.clamp((i - 10) / 60.0, 0, 1))));
    }

    public static void submarino(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 7);
        scene.title("submarino", "Bajo el agua con el submarino");
        scene.scaleSceneView(0.7f);
        mostrar(scene, util);
        Vec3 arriba = util.vector().of(3.5, 3.4, 3.2), abajo = util.vector().of(3.5, 1.7, 3.2);
        var s = bicho(scene, DefensaRegistro.SUBMARINO.get(), arriba, 180);
        texto(scene, "Clic derecho en el agua para poner el submarino. Caben 2, y dentro se respira", arriba.add(0, 1.8, 0), true);
        mover(scene, s, arriba, abajo, 40);
        scene.world().modifyEntity(s, e -> e.setYRot(180));
        Vec3 bicho = util.vector().of(1.2, 1.2, 0.5);
        var d = bicho(scene, EntityType.DROWNED, bicho, 0);
        texto(scene, "Salto para subir y Control para bajar. Los faros alumbran el fondo, y el sónar marca a los monstruos del agua", abajo.add(0, 1.8, 0), true);
        Vec3 sale = abajo.add(-0.8, 0.7, -1.2);
        var t = scene.world().createEntity(w -> {
            Entity e = DefensaRegistro.TORPEDO.get().create(w);
            e.setNoGravity(true);
            e.setPos(sale);
            return e;
        });
        for (int i = 1; i <= 24; i++) {
            Vec3 q = sale.lerp(bicho.add(0, 1, 0), i / 24.0), v = bicho.add(0, 1, 0).subtract(sale).scale(1 / 24.0);
            scene.world().modifyEntity(t, e -> {
                e.setPos(q);
                e.setDeltaMovement(v);
            });
            particulas(scene, q, ParticleTypes.BUBBLE, Vec3.ZERO, 3, 1);
            scene.idle(1);
        }
        scene.world().modifyEntity(t, Entity::discard);
        particulas(scene, bicho.add(0, 1, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 3, 2);
        caer(scene, d, bicho);
        texto(scene, "Clic izquierdo, la ametralladora. Clic derecho, torpedos que persiguen a su objetivo", abajo.add(0, 1.8, 0), true);
    }

    /** Un maniquí que sujeta algo o lleva algo puesto. */
    private static ElementLink<EntityElement> maniqui(CreateSceneBuilder scene, Vec3 donde, float giro, java.util.function.Consumer<ArmorStand> como) {
        return scene.world().createEntity(w -> {
            ArmorStand e = new ArmorStand(w, donde.x, donde.y, donde.z);
            e.setNoGravity(true);
            e.setYRot(giro);
            e.yRotO = giro;
            e.setYHeadRot(giro);
            e.setYBodyRot(giro);
            e.setOldPosAndRot();
            e.setNoBasePlate(true);
            como.accept(e);
            return e;
        });
    }

    private static void enMano(CreateSceneBuilder scene, ElementLink<EntityElement> quien, Item que) {
        scene.world().modifyEntity(quien, e -> {
            if (e instanceof ArmorStand a)
                a.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(que));
        });
    }

    public static void armas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("armas", "Las armas de mano");
        mostrar(scene, util);
        Vec3 donde = util.vector().topOf(util.grid().at(3, 0, 3)), malo = util.vector().topOf(util.grid().at(3, 0, 0));
        var m = maniqui(scene, donde, 180, a -> {
            // un maniquí solo enseña los brazos si se le pide (y no hay otra forma de pedírselo)
            var tag = new net.minecraft.nbt.CompoundTag();
            a.addAdditionalSaveData(tag);
            tag.putBoolean("ShowArms", true);
            tag.putBoolean("NoBasePlate", true);
            a.readAdditionalSaveData(tag);
            a.setRightArmPose(new Rotations(-90, 0, 0));
            a.setLeftArmPose(new Rotations(-80, 35, 0));
            a.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(DefensaItems.FUSIL.get()));
        });
        Vec3 boca = donde.add(-0.3, 1.35, -1.1);
        texto(scene, "Usan la misma munición que las torretas: balas y, el lanzacohetes, misiles", donde.add(0, 1.8, 0), true);
        var z = bicho(scene, EntityType.ZOMBIE, malo, 0);
        scene.overlay().showControls(donde.add(0, 2.2, 0), Pointing.DOWN, 60).leftClick();
        for (int i = 0; i < 10; i++) {
            particulas(scene, boca, ParticleTypes.CRIT, malo.add(0, 1, 0).subtract(boca).scale(0.5), 3, 1);
            scene.idle(2);
        }
        caer(scene, z, malo);
        texto(scene, "Clic izquierdo dispara y clic derecho apunta de cerca. Con la R se recarga", donde.add(0, 1.8, 0), true);
        enMano(scene, m, DefensaItems.PISTOLA.get());
        scene.idle(25);
        enMano(scene, m, DefensaItems.ESCOPETA.get());
        texto(scene, "La pistola es precisa, el fusil dispara sin parar y la escopeta destroza de cerca", donde.add(0, 1.8, 0), true);
        enMano(scene, m, DefensaItems.LANZACOHETES.get());
        z = bicho(scene, EntityType.ZOMBIE, malo, 0);
        scene.idle(15);
        for (int i = 0; i < 10; i++) {
            particulas(scene, boca.lerp(malo.add(0, 1, 0), i / 10.0), ParticleTypes.CAMPFIRE_COSY_SMOKE, Vec3.ZERO, 2, 1);
            scene.idle(1);
        }
        particulas(scene, malo.add(0, 1, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 3, 2);
        caer(scene, z, malo);
        texto(scene, "Los cohetes estallan sin romper bloques ni herirte", malo.add(0, 1, 0), true);
    }

    public static void camuflaje(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("camuflaje", "Pasar sin que te vean");
        mostrar(scene, util);
        Vec3 donde = util.vector().topOf(util.grid().at(2, 0, 3));
        var m = maniqui(scene, donde, 180, a -> {
            a.setItemSlot(EquipmentSlot.HEAD, new ItemStack(DefensaItems.CAMUFLAJE_CAPUCHA.get()));
            a.setItemSlot(EquipmentSlot.CHEST, new ItemStack(DefensaItems.CAMUFLAJE_CHAQUETA.get()));
            a.setItemSlot(EquipmentSlot.LEGS, new ItemStack(DefensaItems.CAMUFLAJE_PANTALONES.get()));
            a.setItemSlot(EquipmentSlot.FEET, new ItemStack(DefensaItems.CAMUFLAJE_BOTAS.get()));
        });
        texto(scene, "Con las cuatro piezas puestas y batería, los monstruos no te ven hasta que te tienen encima", donde.add(0, 1.8, 0), true);
        Vec3 de = util.vector().topOf(util.grid().at(0, 0, 1)), a = util.vector().topOf(util.grid().at(4, 0, 1));
        var z = bicho(scene, EntityType.ZOMBIE, de, -90);
        mover(scene, z, de, a, 60);
        caer(scene, z, a);
        particulas(scene, donde.add(0, 1, 0), ParticleTypes.ENCHANT, new Vec3(0, 0.1, 0), 12, 10);
        scene.world().modifyEntity(m, Entity::discard);
        texto(scene, "Agachado te vuelves invisible del todo", donde.add(0, 1, 0), true);
        texto(scene, "Si disparas o pegas te descubren unos segundos. La batería va en la chaqueta: cárgala en un cargador", donde.add(0, 1, 0), false);
    }

    public static void panico(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("boton_panico", "¡Que vienen! El Botón del pánico");
        scene.scaleSceneView(0.85f);
        mostrar(scene, util);
        BlockPos b = util.grid().at(2, 1, 1), foco = util.grid().at(0, 4, 3), sirena = util.grid().at(3, 4, 3), tr = util.grid().at(4, 0, 1);
        scene.overlay().showControls(util.vector().topOf(b), Pointing.DOWN, 50).rightClick();
        texto(scene, "¿Te atacan por sorpresa? Dale al Botón del pánico", util.vector().topOf(b), true);
        scene.world().modifyBlockEntityNBT(util.select().position(b), BotonPanicoBlockEntity.class, t -> t.putBoolean("Pulsado", true));
        encender(scene, b);
        for (int y = 1; y <= 2; y++)
            scene.world().modifyBlock(util.grid().at(1, y, 3), st -> st.setValue(DoorBlock.OPEN, false), false);
        scene.world().modifyBlock(tr, st -> st.setValue(TrapDoorBlock.OPEN, false), false);
        encender(scene, sirena);
        encender(scene, foco);
        scene.world().modifyBlockEntityNBT(util.select().position(foco), com.voltaje.foco.FocoBlockEntity.class, t -> {
            t.putInt("Alarma", 400);
            t.putBoolean("Encendido", true);
        });
        texto(scene, "Cierra las puertas, las trampillas y los portones a menos de 48 bloques, y levanta los puentes levadizos", util.vector().centerOf(util.grid().at(1, 2, 3)), true);
        texto(scene, "Las sirenas suenan y los focos se ponen en rojo durante un minuto y medio, aunque no tengan energía", util.vector().topOf(sirena), true);
        texto(scene, "Un pulso de redstone también lo aprieta. Al darle otra vez, todo vuelve a como estaba", util.vector().topOf(b), true);
    }

    public static void sueloFalso(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("suelo_falso", "Un foso que no se ve");
        scene.scaleSceneView(0.85f);
        mostrar(scene, util);
        var tapas = util.select().fromTo(1, 3, 1, 3, 3, 3);
        BlockPos c = util.grid().at(2, 3, 2);
        texto(scene, "El Suelo falso es una trampilla que se disfraza. Al ponerlo copia el suelo de alrededor", util.vector().topOf(c), true);
        clic(scene, util.vector().topOf(c), Items.STONE_BRICKS);
        scene.idle(10);
        scene.world().modifyBlocks(tapas, st -> st.setValue(SueloFalsoBlock.DISFRAZ, true), false);
        scene.world().modifyBlockEntityNBT(tapas, SueloFalsoBlockEntity.class, t -> t.put("Disfraz", net.minecraft.nbt.NbtUtils.writeBlockState(Blocks.STONE_BRICKS.defaultBlockState())));
        texto(scene, "También puedes darle con un bloque en la mano para que se disfrace de él. No lo gasta", util.vector().topOf(c), true);
        Vec3 de = util.vector().topOf(util.grid().at(0, 3, 2)), medio = util.vector().topOf(c), fondo = util.vector().topOf(util.grid().at(2, 0, 2)).add(0, 0.2, 0);
        var z = bicho(scene, EntityType.ZOMBIE, de, -90);
        mover(scene, z, de, medio, 26);
        scene.world().modifyBlocks(tapas, st -> st.setValue(SueloFalsoBlock.ABIERTO, true), false);
        scene.idle(3);
        for (int i = 1; i <= 9; i++) {
            Vec3 q = medio.lerp(fondo, i * i / 81.0);
            scene.world().modifyEntity(z, e -> e.setPos(q));
            scene.idle(1);
        }
        texto(scene, "Cuando lo pisa un monstruo se abre de golpe, y se abren también los de al lado. Debajo, pon pinchos o lava", fondo.add(0, 1.5, 0), true);
        caer(scene, z, fondo);
        scene.world().modifyBlocks(tapas, st -> st.setValue(SueloFalsoBlock.ABIERTO, false), false);
        texto(scene, "Luego se cierra solo. Contigo y con los animales no se abre", util.vector().topOf(c), false);
    }

    public static void prensa(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("prensa_trampa", "La Prensa aplastadora");
        mostrar(scene, util);
        BlockPos p = util.grid().at(2, 4, 2);
        encender(scene, p);
        texto(scene, "Va en el techo, en una pared o en el suelo, y necesita energía", util.vector().blockSurface(p, Direction.NORTH), true);
        Vec3 de = util.vector().topOf(util.grid().at(2, 0, 0)), debajo = util.vector().topOf(util.grid().at(2, 0, 2));
        var z = bicho(scene, EntityType.ZOMBIE, de, 0);
        mover(scene, z, de, debajo, 24);
        scene.world().modifyBlockEntity(p, PrensaBlockEntity.class, x -> x.triggerEvent(1, 3));
        scene.idle(3);
        particulas(scene, debajo.add(0, 0.2, 0), ParticleTypes.CLOUD, new Vec3(0.1, 0, 0), 10, 2);
        caer(scene, z, debajo);
        texto(scene, "Cuando un monstruo se pone delante sale de golpe, hasta 3 bloques, y lo aplasta", debajo.add(0, 1, 0), true);
        scene.world().modifyBlockEntity(p, PrensaBlockEntity.class, x -> x.triggerEvent(1, 3));
        texto(scene, "Cada golpe gasta 600 FE. A ti no te hace nada, y con redstone se apaga", util.vector().blockSurface(p, Direction.NORTH), false);
    }

    public static void puente(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("puente_levadizo", "Un puente que se levanta");
        mostrar(scene, util);
        BlockPos manda = util.grid().at(1, 1, 3), medio = util.grid().at(2, 1, 2);
        var piezas = util.select().fromTo(1, 1, 1, 3, 1, 3);
        texto(scene, "Se pone como un suelo: un rectángulo de hasta 5 de ancho y 8 de largo es un solo puente", util.vector().topOf(medio), true);
        Vec3 z0 = util.vector().topOf(util.grid().at(2, 1, 1)), lejos = z0.add(0, -0.8, -3.4);
        var z = bicho(scene, EntityType.ZOMBIE, z0, 0);
        scene.idle(10);
        scene.overlay().showControls(util.vector().topOf(manda), Pointing.DOWN, 40).rightClick();
        scene.idle(10);
        scene.world().modifyBlocks(piezas, st -> st.setValue(PuenteBlock.ALZADO, true), false);
        scene.world().modifyBlockEntityNBT(util.select().position(manda), PuenteBlockEntity.class, t -> {
            t.putInt("Ancho", 3);
            t.putInt("Largo", 3);
            t.putBoolean("Subiendo", true);
        });
        for (int i = 1; i <= 24; i++) {
            double f = i / 24.0;
            Vec3 q = z0.lerp(lejos, f).add(0, Math.sin(f * Math.PI) * 2.2, 0);
            scene.world().modifyEntity(z, e -> e.setPos(q));
            scene.idle(1);
        }
        caer(scene, z, lejos);
        texto(scene, "Se levanta con clic derecho, con redstone o con el Botón del pánico. Los monstruos que estén encima salen volando", util.vector().of(2.5, 3, 3.5), true);
        texto(scene, "Levantado es un muro. Al bajar aplasta a los que pille debajo", util.vector().of(2.5, 3, 3.5), false);
        scene.world().modifyBlockEntityNBT(util.select().position(manda), PuenteBlockEntity.class, t -> t.putBoolean("Subiendo", false));
        scene.idle(36);
        scene.world().modifyBlocks(piezas, st -> st.setValue(PuenteBlock.ALZADO, false), false);
        scene.idle(10);
    }

    public static void capsula(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 9);
        scene.title("capsula_bunker", "Un búnker en el bolsillo");
        scene.scaleSceneView(0.62f);
        // con sitio por encima, que ahí se montan las paredes
        scene.world().showSection(util.select().fromTo(0, 0, 0, 8, 5, 8), Direction.UP);
        scene.idle(20);
        BlockPos centro = util.grid().at(4, 0, 4);
        Vec3 cae = util.vector().topOf(centro), de = cae.add(-3, 5, -4);
        clic(scene, cae.add(0, 1, 0), DefensaItems.CAPSULA_BUNKER.get());
        texto(scene, "Lanza la Cápsula donde haya sitio: necesita 7x7 bloques y 4 de alto", cae, true);
        var c = scene.world().createEntity(w -> {
            CapsulaEntity e = new CapsulaEntity(DefensaRegistro.CAPSULA.get(), w);
            e.setNoGravity(true);
            e.setPos(de);
            return e;
        });
        for (int i = 1; i <= 20; i++) {
            double f = i / 20.0;
            Vec3 q = de.lerp(cae, f).add(0, Math.sin(f * Math.PI) * 1.2, 0);
            scene.world().modifyEntity(c, e -> e.setPos(q));
            scene.idle(1);
        }
        scene.idle(20);
        scene.world().modifyEntity(c, Entity::discard);
        // sin el techo, para que se vea lo de dentro
        int altura = 0;
        for (PlanoBunker.Casilla k : PlanoBunker.casillas(centro, Direction.NORTH)) {
            if (k.pos().getY() == PlanoBunker.ALTO - 1 || k.estado().isAir())
                continue;
            if (k.pos().getY() != altura) {
                altura = k.pos().getY();
                scene.idle(8);
            }
            scene.world().setBlock(k.pos(), k.estado(), false);
        }
        scene.idle(10);
        texto(scene, "En un momento se monta un búnker blindado con cama, barril y mesa de trabajo", cae.add(0, 1, 0), true);
        for (PlanoBunker.Casilla k : PlanoBunker.casillas(centro, Direction.NORTH))
            if (k.pos().getY() == PlanoBunker.ALTO - 1)
                scene.world().setBlock(k.pos(), k.estado(), false);
        texto(scene, "Dentro te curas. Por las troneras puedes disparar, y no entra nadie", util.vector().of(2.5, 2.5, 1), true);
        texto(scene, "Agachado y clic derecho en su consola lo pliega: recuperas la cápsula y el suelo queda como estaba", cae.add(0, 4, 0), true);
    }

    public static void baseEnemiga(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("base_enemiga", "Asaltar una base enemiga");
        scene.scaleSceneView(0.85f);
        mostrar(scene, util);
        BlockPos n = util.grid().at(2, 1, 3), t1 = util.grid().at(0, 3, 4), t2 = util.grid().at(4, 3, 4);
        Vec3 a = util.vector().topOf(util.grid().at(0, 0, 1)), b = util.vector().topOf(util.grid().at(4, 0, 1)), c = util.vector().topOf(util.grid().at(2, 0, 1));
        var s1 = bicho(scene, DefensaRegistro.ASALTO.get(), a, 180);
        var s2 = bicho(scene, DefensaRegistro.ASALTO.get(), b, 180);
        var jefe = bicho(scene, DefensaRegistro.COMANDANTE.get(), c, 180);
        texto(scene, "Por el mundo hay bases enemigas. Búscalas con el Escáner de exploración de Voltaje, en el modo Base enemiga", util.vector().topOf(n), true);
        for (int i = 0; i < 6; i++) {
            scene.world().modifyEntity(i % 2 == 0 ? s1 : s2, e -> ((AsaltoEntity) e).demoTiro());
            scene.idle(4);
        }
        texto(scene, "Las defienden soldados, torretas y un Comandante que pide refuerzos en paracaídas", c.add(0, 2, 0), true);
        texto(scene, "Las torretas enemigas se rompen a tiros y con explosiones", util.vector().topOf(t1), false);
        caer(scene, s1, a);
        caer(scene, s2, b);
        caer(scene, jefe, c);
        scene.idle(15);
        scene.overlay().showControls(util.vector().topOf(n), Pointing.DOWN, 50).rightClick();
        texto(scene, "Cuando no quede nadie, apaga su núcleo con clic derecho: te da un buen botín", util.vector().topOf(n), true);
        encender(scene, n);
        encender(scene, t1);
        encender(scene, t2);
        particulas(scene, util.vector().topOf(n), ParticleTypes.TOTEM_OF_UNDYING, new Vec3(0, 0.3, 0), 10, 6);
        texto(scene, "Las torretas que queden en pie pasan a ser tuyas. No gastan energía, y te las puedes llevar", util.vector().topOf(t2), true);
    }

    private static void posar(CreateSceneBuilder scene, ElementLink<EntityElement> titan, int estado, int rotas) {
        scene.world().modifyEntity(titan, e -> ((TitanEntity) e).posar(0.42f, estado, rotas));
    }

    public static void titan(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("titan", "Paracaidistas y el Titán");
        scene.scaleSceneView(0.7f);
        mostrar(scene, util);
        Vec3 suelo = util.vector().topOf(util.grid().at(2, 0, 2)), cielo = suelo.add(0, 6, 0);
        var p = bicho(scene, DefensaRegistro.ASALTO.get(), cielo, 180);
        scene.world().modifyEntity(p, e -> ((AsaltoEntity) e).demoParacaidas(true));
        textoMoviendo(scene, "Desde la oleada 8 caen paracaidistas dentro de la base, por encima de los muros", suelo.add(0, 3, 0), i -> {
            Vec3 q = cielo.lerp(suelo, Math.min(1, i / 70.0));
            scene.world().modifyEntity(p, e -> {
                e.setPos(q);
                if (i == 70)
                    ((AsaltoEntity) e).demoParacaidas(false);
            });
        });
        caer(scene, p, suelo);
        scene.idle(20);
        var t = bicho(scene, DefensaRegistro.TITAN.get(), suelo, 180);
        posar(scene, t, TitanEntity.ANDA, 0);
        texto(scene, "En la oleada 30 llega el Titán, el jefe final. Su blindaje lo aguanta casi todo: dispárale a las rodillas", suelo.add(-0.5, 1, -0.4), true);
        posar(scene, t, TitanEntity.PISOTON, 0);
        scene.idle(TitanEntity.PISA);
        particulas(scene, suelo.add(0.5, 0.1, -0.9), ParticleTypes.CAMPFIRE_COSY_SMOKE, Vec3.ZERO, 12, 3);
        texto(scene, "Da pisotones, lanza bombas y dispara un rayo por los ojos. Si saltas justo cuando pisa, te hace mucho menos", suelo.add(0, 3, 0), true);
        posar(scene, t, TitanEntity.CAIDO, 1);
        particulas(scene, suelo.add(-0.5, 1, -0.4), ParticleTypes.EXPLOSION, Vec3.ZERO, 2, 2);
        scene.idle(20);
        texto(scene, "Con cada rodilla rota cae al suelo y se le abre el pecho. ¡Ahora, al reactor!", suelo.add(0, 2, -0.8), true);
        scene.world().modifyEntity(t, Entity::discard);
        particulas(scene, suelo.add(0, 1.5, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 4, 5);
        scene.idle(10);
        clic(scene, suelo.add(0, 0.5, 0), DefensaItems.CORAZON_TITAN.get());
        texto(scene, "Deja el Corazón del Titán: con clic derecho das un pisotón como el suyo", suelo, true);
    }

    // ---------------------------------------------------------------- 0.5.0

    /** Un disparo de plasma que vuela en línea recta y desaparece al llegar. */
    private static ElementLink<EntityElement> plasma(CreateSceneBuilder scene, Vec3 de, Vec3 a, boolean tuya, int ticks) {
        return scene.world().createEntity(w -> {
            PlasmaEntity e = new PlasmaEntity(DefensaRegistro.PLASMA.get(), w);
            e.setPos(de);
            e.setOldPosAndRot();
            e.demo(tuya, a.subtract(de).scale(1.0 / ticks));
            return e;
        });
    }

    public static void ovnis(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("ovnis", "¡Vienen los ovnis!");
        scene.scaleSceneView(0.65f);
        mostrar(scene, util);
        BlockPos antena = util.grid().at(3, 1, 2);
        Vec3 plato = util.vector().topOf(antena), centro = util.vector().of(2.5, 5.6, 2.5);
        encender(scene, antena);
        scene.world().modifyBlockEntity(antena, TransmisorBlockEntity.class, t -> t.demo(true));
        texto(scene, "El Transmisor llama a los ovnis: en el núcleo más cercano empieza una invasión, siempre con la nave nodriza", plato, true);
        scene.world().modifyBlockEntity(antena, TransmisorBlockEntity.class, t -> t.demo(false));
        var caza = bicho(scene, DefensaRegistro.OVNI.get(), centro.add(-3, 1, 1), 0);
        Vec3 torreta = util.vector().centerOf(util.grid().at(1, 1, 1));
        textoMoviendo(scene, "Sin él también vienen: desde la oleada 5, alguna noche especial es una invasión ovni. El plasma de los cazas apaga las torretas", centro, i -> {
            double a = 2.6 + i * 0.075;
            Vec3 q = util.vector().of(2.5 + Math.cos(a) * 2.6, 4.6 + Math.sin(i * 0.1) * 0.3, 2.5 + Math.sin(a) * 2.6);
            scene.world().modifyEntity(caza, e -> e.setPos(q));
            if (i == 24 || i == 34 || i == 44) {
                scene.world().modifyEntity(caza, e -> ((OvniEntity) e).demoTiro());
                var bola = plasma(scene, q, torreta, false, 8);
                scene.world().modifyEntity(bola, e -> e.tickCount = 1);
                particulas(scene, torreta.add(0, 0.6, 0), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 3, 2);
            }
        });
        scene.world().modifyEntity(caza, Entity::discard);
        scene.world().modifyEntities(PlasmaEntity.class, Entity::discard);

        Vec3 cerdo = util.vector().topOf(util.grid().at(2, 0, 0)), encima = cerdo.add(0, 3.6, 0);
        var victima = bicho(scene, EntityType.PIG, cerdo, 180);
        var abductor = scene.world().createEntity(w -> {
            OvniEntity e = new OvniEntity(DefensaRegistro.OVNI.get(), w);
            e.setTipo(OvniEntity.ABDUCTOR);
            e.demoRayo(true);
            e.setPos(encima);
            e.setOldPosAndRot();
            return e;
        });
        textoMoviendo(scene, "Los abductores bajan marcianos por su rayo y luego se llevan a los animales. Si los derribas, los devuelven", encima, i -> {
            if (i > 15)
                scene.world().modifyEntity(victima, e -> {
                    e.setPos(cerdo.lerp(encima, Math.min(1, (i - 15) / 50.0)));
                    e.setYRot(180 + i * 5);
                    e.setYBodyRot(180 + i * 5);
                });
            if (i == 65)
                scene.world().modifyEntity(victima, Entity::discard);
        });
        scene.world().modifyEntity(abductor, Entity::discard);

        var nave = bicho(scene, DefensaRegistro.NAVE_NODRIZA.get(), centro, 0);
        nodriza(scene, nave, NaveNodrizaEntity.VUELA, NaveNodrizaEntity.TODOS);
        texto(scene, "La nave nodriza tiene un escudo que lo para todo. Rómpele los cuatro generadores que le cuelgan de la panza", centro.add(0.95, -0.2, -0.95), true);
        for (int i = 1; i <= 4; i++) {
            nodriza(scene, nave, NaveNodrizaEntity.VUELA, NaveNodrizaEntity.TODOS >> i);
            particulas(scene, centro.add(i % 2 == 0 ? 0.95 : -0.95, -0.3, i < 3 ? -0.95 : 0.95), ParticleTypes.EXPLOSION, Vec3.ZERO, 1, 2);
            scene.idle(7);
        }
        nodriza(scene, nave, NaveNodrizaEntity.ATURDIDA, 0);
        texto(scene, "Entonces cae medio aturdida. Su punto débil es el cañón que asoma cuando se abre la compuerta de abajo", centro.add(0, -0.3, 0), true);
        nodriza(scene, nave, NaveNodrizaEntity.RAYO, 0);
        scene.world().modifyEntity(nave, e -> ((NaveNodrizaEntity) e).posarRayo(util.vector().topOf(util.grid().at(2, 0, 2))));
        texto(scene, "Cuidado con su rayo: antes de disparar marca en el suelo dónde va a dar", util.vector().topOf(util.grid().at(2, 0, 2)), true);
        scene.idle(45);
        scene.world().modifyEntity(nave, Entity::discard);
        particulas(scene, centro, ParticleTypes.EXPLOSION, Vec3.ZERO, 5, 6);
        scene.idle(10);
        clic(scene, util.vector().of(2.5, 1.5, 2.5), DefensaItems.CEREBRO_NODRIZA.get());
        texto(scene, "Deja su cerebro, aleación alienígena y núcleos de plasma. Con todo eso se fabrica tu propio platillo", util.vector().topOf(util.grid().at(2, 0, 2)), true);
    }

    private static void nodriza(CreateSceneBuilder scene, ElementLink<EntityElement> nave, int estado, int generadores) {
        scene.world().modifyEntity(nave, e -> ((NaveNodrizaEntity) e).posar(0.2f, estado, generadores));
    }

    public static void platillo(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = empezar(builder, util);
        scene.title("platillo", "Tu propio platillo volante");
        scene.scaleSceneView(0.75f);
        mostrar(scene, util);
        Vec3 suelo = util.vector().of(2.5, 1, 2.5), aire = util.vector().of(2.5, 4.4, 2.5);
        var p = scene.world().createEntity(w -> {
            PlatilloEntity e = new PlatilloEntity(DefensaRegistro.PLATILLO.get(), w);
            e.setEnergia(e.capacidad());
            e.setPos(suelo);
            e.setYRot(180);
            e.setOldPosAndRot();
            return e;
        });
        clic(scene, suelo.add(0, 2.2, 0), DefensaItems.PLATILLO.get());
        texto(scene, "Clic derecho en el suelo para poner el platillo, y otro en él para subirte", suelo.add(0, 1.4, 0), true);
        textoMoviendo(scene, "Salto para subir y Control para bajar. Vuela igual de bien de lado que de frente, y se queda quieto en el aire", aire.add(0, 1, 0), i -> {
            float f = Math.min(1, i / 40f);
            Vec3 q = suelo.lerp(aire, f * f * (3 - 2 * f)).add(i > 40 ? Math.sin((i - 40) * Math.PI / 20) * 1.2 : 0, 0, 0);
            scene.world().modifyEntity(p, e -> e.setPos(q));
        });
        Vec3 a = util.vector().topOf(util.grid().at(2, 0, 0));
        var zombi = bicho(scene, EntityType.ZOMBIE, a, 0);
        textoMoviendo(scene, "Clic izquierdo dispara plasma. No lleva munición: todo sale de su batería de 1.000.000 FE", aire.add(0, 0.6, 0), i -> {
            if (i == 20 || i == 27 || i == 34) {
                plasma(scene, aire.add(i == 27 ? 1.1 : -1.1, 0.35, -1.4), a.add(0, 1, 0), true, 6);
                particulas(scene, a.add(0, 1, 0), ParticleTypes.ELECTRIC_SPARK, Vec3.ZERO, 3, 2);
            }
            if (i == 41) {
                scene.world().modifyEntities(PlasmaEntity.class, Entity::discard);
                caer(scene, zombi, a);
            }
        });
        Vec3 debajo = util.vector().topOf(util.grid().at(2, 0, 2)), arriba = debajo.add(0, 1.7, 0);
        var vaca = bicho(scene, EntityType.COW, debajo, 200);
        scene.world().modifyEntity(p, e -> ((PlatilloEntity) e).demoRayo(true));
        textoMoviendo(scene, "Clic derecho enciende el rayo tractor: levanta animales, monstruos y objetos, y se vienen contigo", debajo.add(0, 1.6, 0),
                i -> scene.world().modifyEntity(vaca, e -> e.setPos(debajo.lerp(arriba, Mth.clamp((i - 10) / 35.0, 0, 1)))));
        scene.world().modifyEntity(p, e -> ((PlatilloEntity) e).demoRayo(false));
        scene.world().modifyEntity(vaca, e -> e.setPos(debajo));
        texto(scene, "Se carga y se arregla en la Estación blindada, como los demás vehículos. Agachado y clic derecho lo recoge", aire.add(0, 0.6, 0), true);
    }

    // ------------------------------------------------------------------ 0.6.0: el mar y la guerra de bases

    /** Lo alto que va un barco en el agua de la base: su superficie, menos lo que se hunde. */
    private static final double FLOTA = 1 + 8 / 9.0 - BarcoGuerraEntity.CALADO;

    /** Varios disparos en parábola, uno cada tantos ticks: salen de una lista de bocas y estallan en una de blancos. */
    private static void andanada(CreateSceneBuilder scene, EntityType<? extends Entity> tipo, java.util.List<Vec3> bocas, java.util.List<Vec3> blancos, int cada, int ticks,
            double alto, java.util.function.IntConsumer sale) {
        int n = bocas.size();
        var balas = new java.util.ArrayList<ElementLink<EntityElement>>();
        for (int i = 0; i <= (n - 1) * cada + ticks; i++) {
            for (int j = 0; j < n; j++) {
                int k = i - j * cada;
                Vec3 de = bocas.get(j), a = blancos.get(j);
                if (k == 0) {
                    balas.add(bicho(scene, tipo, de, 0));
                    sale.accept(j);
                    particulas(scene, de, ParticleTypes.LARGE_SMOKE, Vec3.ZERO, 5, 2);
                    particulas(scene, de, ParticleTypes.FLAME, Vec3.ZERO, 4, 1);
                } else if (k > 0 && k < ticks) {
                    Vec3 q = arco(de, a, k / (double) ticks, alto), v = q.subtract(arco(de, a, (k - 1) / (double) ticks, alto));
                    scene.world().modifyEntity(balas.get(j), e -> {
                        e.setPos(q);
                        e.setDeltaMovement(v);
                    });
                } else if (k == ticks) {
                    scene.world().modifyEntity(balas.get(j), Entity::discard);
                    particulas(scene, a, ParticleTypes.EXPLOSION, Vec3.ZERO, 2, 2);
                }
            }
            scene.idle(1);
        }
    }

    private static Vec3 arco(Vec3 de, Vec3 a, double f, double alto) {
        return de.lerp(a, f).add(0, alto * 4 * f * (1 - f), 0);
    }

    /** Un barco pirata que se va al fondo. */
    private static void hundir(CreateSceneBuilder scene, ElementLink<EntityElement> barco, Vec3 donde, double hondo) {
        scene.world().modifyEntity(barco, e -> ((net.minecraft.world.entity.LivingEntity) e).setHealth(0));
        for (int i = 1; i <= 70; i++) {
            double baja = hondo * i * i / 4900;
            scene.world().modifyEntity(barco, e -> e.setPos(donde.add(0, -baja, 0)));
            if (i % 14 == 5)
                particulas(scene, donde.add((i % 5 - 2) * 1.6, 2, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 2, 2);
            if (i > 20 && i % 4 == 0)
                particulas(scene, donde.add((i % 7 - 3) * 1.2, 1.1, 0), ParticleTypes.CLOUD, Vec3.ZERO, 3, 2);
            scene.idle(1);
        }
        scene.world().modifyEntity(barco, Entity::discard);
    }

    public static void barcoGuerra(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 21);
        scene.title("barco_guerra", "El barco de guerra");
        scene.scaleSceneView(0.38f);
        mostrar(scene, util);
        Vec3 sitio = util.vector().of(11.5, FLOTA, 14), cubierta = sitio.add(-4, 3.4, 0);
        clic(scene, sitio.add(0, 1.2, 0), DefensaItems.BARCO_GUERRA.get());
        scene.idle(20);
        var barco = bicho(scene, DefensaRegistro.BARCO_GUERRA.get(), sitio.add(0, 5, 0), 90);
        for (int i = 1; i <= 18; i++) {
            Vec3 q = sitio.add(0, 5 - 5 * i * i / 324.0, 0);
            scene.world().modifyEntity(barco, e -> e.setPos(q));
            scene.idle(1);
        }
        for (int i = -7; i <= 7; i += 2)
            particulas(scene, sitio.add(i, 1.1, -2), ParticleTypes.CLOUD, new Vec3(0, 0.1, -0.1), 4, 2);
        texto(scene, "Clic derecho en el agua, con sitio, para botar el barco de guerra: mide 19 bloques y lleva a 6 personas", sitio.add(2, 5, 0), true);

        Vec3 lejos = util.vector().of(24, FLOTA, 4), cerca = util.vector().of(7, FLOTA, 4);
        var balandra = bicho(scene, DefensaRegistro.BALANDRA.get(), lejos, 90);
        textoMoviendo(scene, "El capitán gobierna y dispara: con clic izquierdo, la ametralladora; con clic derecho, una salva de los cuatro cañones de proa", cubierta, i -> {
            scene.world().modifyEntity(balandra, e -> e.setPos(lejos.lerp(cerca, Math.min(1, i / 70.0))));
            if (i == 30)
                scene.world().modifyEntity(barco, e -> ((BarcoGuerraEntity) e).demoMira[0] = ((BarcoGuerraEntity) e).demoMira[1] = new float[] { 90, 3 });
        });
        var bocas = new java.util.ArrayList<Vec3>();
        var blancos = new java.util.ArrayList<Vec3>();
        for (int i = 0; i < 4; i++) {
            double[] torre = BarcoGuerraEntity.TORRES[i / 2];
            bocas.add(sitio.add(-torre[1] + (i % 2 == 0 ? 0.4 : -0.4), torre[0] + 0.75, -3));
            blancos.add(cerca.add(i * 1.6 - 2.4, 2, 0.8));
        }
        andanada(scene, DefensaRegistro.OBUS.get(), bocas, blancos, 5, 7, 0.4, j -> scene.world().modifyEntity(barco, e -> ((BarcoGuerraEntity) e).demoTiro()));
        hundir(scene, balandra, cerca, 9);
        scene.world().modifyEntity(barco, e -> ((BarcoGuerraEntity) e).demoMira[0] = ((BarcoGuerraEntity) e).demoMira[1] = null);

        clic(scene, cubierta, DefensaItems.OBUS.get());
        texto(scene, "Cada salva gasta 4 obuses. Se meten con clic derecho, igual que las balas, y la batería se carga como la de los otros vehículos", cubierta, true);

        Vec3 cielo = sitio.add(0, 10, -3);
        var uno = bicho(scene, EntityType.PHANTOM, cielo, 90);
        var dos = bicho(scene, EntityType.PHANTOM, cielo, 90);
        scene.world().modifyEntity(barco, e -> {
            ((BarcoGuerraEntity) e).demoMira[2] = new float[] { -60, 40 };
            ((BarcoGuerraEntity) e).demoMira[3] = new float[] { 40, 55 };
            ((BarcoGuerraEntity) e).demoMira[4] = new float[] { -40, 55 };
        });
        textoMoviendo(scene, "El segundo maneja el cañón de popa. Y los dos antiaéreos disparan solos a todo lo que vuele", sitio.add(1, 4.4, 0), i -> {
            for (int j = 0; j < 2; j++) {
                double a = i * 0.07 + j * Math.PI;
                Vec3 q = cielo.add(Math.cos(a) * 5, j, Math.sin(a) * 3);
                scene.world().modifyEntity(j == 0 ? uno : dos, e -> {
                    e.setPos(q);
                    e.setYRot((float) Math.toDegrees(a));
                });
                if (i > 24 && i % 6 == j * 3)
                    particulas(scene, q, ParticleTypes.CRIT, Vec3.ZERO, 5, 2);
                if (i == 50 + j * 16)
                    caer(scene, j == 0 ? uno : dos, q);
            }
        });
    }

    public static void piratas(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 21);
        scene.title("piratas", "La noche pirata");
        scene.scaleSceneView(0.38f);
        mostrar(scene, util);
        BlockPos nucleo = util.grid().at(4, 2, 17);
        texto(scene, "Si tu base está junto al mar, desde la oleada 4 alguna noche especial será una noche pirata", util.vector().topOf(nucleo), true);
        clic(scene, util.vector().topOf(nucleo), DefensaItems.BANDERA_PIRATA.get());
        texto(scene, "O los llamas tú: clic derecho en el núcleo con la bandera pirata, y en la próxima oleada vendrán con su galeón", util.vector().topOf(nucleo), true);

        Vec3 lejos = util.vector().of(32, FLOTA, 5), sitio = util.vector().of(12, FLOTA, 5);
        var galeon = bicho(scene, DefensaRegistro.GALEON.get(), lejos, 90);
        textoMoviendo(scene, "Los barcos dan vueltas alrededor de tu base y sueltan andanadas: agrietan los muros y dejan atontadas las torretas", sitio.add(0, 4, 2), i ->
                scene.world().modifyEntity(galeon, e -> e.setPos(lejos.lerp(sitio, Math.min(1, i / 76.0)))));
        var bocas = new java.util.ArrayList<Vec3>();
        var blancos = new java.util.ArrayList<Vec3>();
        for (int i = 0; i < 6; i++) {
            bocas.add(sitio.add(-BarcoPirataEntity.GALEON.canones()[i], 2.55, 3.28));
            blancos.add(util.vector().of(7.5 - i * 1.1, 2.6, 14 + i % 3));
        }
        andanada(scene, DefensaRegistro.BOLA_CANON.get(), bocas, blancos, 3, 14, 2.4, j -> scene.world().modifyEntity(galeon, e -> ((BarcoPirataEntity) e).demoTiro(j, true)));
        scene.idle(10);

        Vec3 borda = sitio.add(-2, 3.4, 1);
        var caen = java.util.List.of(util.vector().of(6.5, 2, 18.5), util.vector().of(2.5, 2, 15.5), util.vector().of(7.5, 2, 16));
        var gente = new java.util.ArrayList<ElementLink<EntityElement>>();
        for (int j = 0; j < 3; j++) {
            int v = j;
            gente.add(bicho(scene, DefensaRegistro.PIRATA.get(), borda.add(-j, 0, 0), 0));
            scene.world().modifyEntity(gente.get(j), e -> ((PirataEntity) e).setVariante(v % 2));
        }
        textoMoviendo(scene, "También lanzan piratas por los aires, que bajan en paracaídas. Y con el galeón malherido salta el capitán", util.vector().of(5, 6, 15), i -> {
            for (int j = 0; j < 3; j++) {
                int k = i - j * 10;
                if (k < 0 || k > 50)
                    continue;
                Vec3 de = borda.add(-j, 0, 0), q = arco(de, caen.get(j), k / 50.0, 6), v = q.subtract(arco(de, caen.get(j), (k - 1) / 50.0, 6));
                scene.world().modifyEntity(gente.get(j), e -> {
                    ((PirataEntity) e).demoVuelo(k < 50);
                    e.setPos(q);
                    e.setDeltaMovement(k < 50 ? v : Vec3.ZERO);
                });
            }
        });
        for (int j = 0; j < 3; j++) {
            particulas(scene, caen.get(j).add(0, 1, 0), ParticleTypes.CRIT, Vec3.ZERO, 6, 2);
            scene.idle(5);
            caer(scene, gente.get(j), caen.get(j));
        }
        texto(scene, "Hunde los barcos con cañones pesados, obuses, misiles o tu propio barco de guerra", sitio.add(0, 4, 0), true);
        hundir(scene, galeon, sitio, 16);
        clic(scene, util.vector().of(6.5, 2.4, 13), DefensaItems.COFRE_PIRATA.get());
        texto(scene, "Al hundirse sueltan cofres piratas. El galeón es el que lleva el mejor botín", util.vector().of(6.5, 2, 13), true);
    }

    private static void guerra(CreateSceneBuilder scene, BlockPos nucleo, int fase, float parte, ColorEquipo color) {
        scene.world().modifyBlockEntity(nucleo, NucleoGuerraBlockEntity.class, n -> n.demo(fase, parte, color.ordinal()));
    }

    public static void nucleoGuerra(SceneBuilder builder, SceneBuildingUtil util) {
        CreateSceneBuilder scene = new CreateSceneBuilder(builder);
        scene.configureBasePlate(0, 0, 11);
        scene.title("nucleo_guerra", "Guerra de bases");
        scene.scaleSceneView(0.6f);
        BlockPos tuyo = util.grid().at(2, 1, 8), suyo = util.grid().at(8, 1, 2);
        mostrar(scene, util);
        guerra(scene, tuyo, 0, 1, ColorEquipo.AZUL);
        guerra(scene, suyo, 0, 1, ColorEquipo.ROJO);
        Vec3 a = util.vector().topOf(tuyo).add(0, 1, 0), b = util.vector().topOf(suyo).add(0, 1, 0);
        scene.overlay().showControls(util.vector().topOf(tuyo), Pointing.DOWN, 60).rightClick();
        texto(scene, "El núcleo de guerra es el corazón de tu equipo. En su pantalla te unes, eliges el color y dejas entrar a tus amigos", a, true);
        for (ColorEquipo c : new ColorEquipo[] { ColorEquipo.VERDE, ColorEquipo.AMARILLO, ColorEquipo.AZUL }) {
            guerra(scene, tuyo, 0, 1, c);
            scene.idle(12);
        }
        texto(scene, "Desde ahí retas a otro núcleo que esté a más de 32 bloques, o a la Máquina, que levanta un fuerte enemigo cerca", b, true);
        guerra(scene, tuyo, 2, 1, ColorEquipo.AZUL);
        guerra(scene, suyo, 2, 1, ColorEquipo.ROJO);
        texto(scene, "Al empezar la batalla se enciende su escudo, que para los golpes. La energía lo recarga: 500 FE por punto", a, true);
        for (int i = 0; i < 4; i++) {
            int k = i;
            andanada(scene, DefensaRegistro.OBUS.get(), java.util.List.of(a.add(1.5, 0.5, -1.5)), java.util.List.of(b.add(-0.8, -0.6, 0.8)), 1, 9, 0.8, j -> {
            });
            guerra(scene, suyo, 2, i == 0 ? 1 : 1 - i * 0.24f, ColorEquipo.ROJO);
            scene.world().modifyBlockEntity(suyo, NucleoGuerraBlockEntity.class, n -> n.demoGolpe(k == 0));
            scene.idle(8);
        }
        texto(scene, "Sin escudo, cada golpe le quita vida. Valen los tiros, los explosivos, los vehículos y hasta pegarle con la mano", b, true);
        guerra(scene, suyo, 3, 0.01f, ColorEquipo.ROJO);
        particulas(scene, b.add(0, -0.5, 0), ParticleTypes.EXPLOSION, Vec3.ZERO, 6, 5);
        particulas(scene, b, ParticleTypes.LARGE_SMOKE, new Vec3(0, 0.1, 0), 5, 20);
        guerra(scene, tuyo, 3, 1, ColorEquipo.AZUL);
        texto(scene, "Gana quien tira el núcleo del otro antes de 10 minutos. El núcleo vencido no se rompe: vale para la revancha", b, true);
        guerra(scene, tuyo, 0, 1, ColorEquipo.AZUL);
        guerra(scene, suyo, 0, 1, ColorEquipo.ROJO);
        texto(scene, "Quien cae en la batalla reaparece en su núcleo con todo lo que llevaba. Y el fuerte de la Máquina se va al acabar y deja el terreno como estaba", a, true);
    }
}
