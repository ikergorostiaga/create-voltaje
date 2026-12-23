package com.voltaje.defensa.ponder;

import com.simibubi.create.foundation.ponder.CreateSceneBuilder;
import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.barrera.PinchosBlockEntity;
import com.voltaje.defensa.campo.CampoEnergiaBlock;
import com.voltaje.defensa.canon.BaseCanonBlock;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.orbital.RayoOrbitalEntity;
import com.voltaje.defensa.porton.PortonBlock;
import com.voltaje.defensa.porton.PortonBlockEntity;
import com.voltaje.defensa.senuelo.SenueloBlockEntity;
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
}
