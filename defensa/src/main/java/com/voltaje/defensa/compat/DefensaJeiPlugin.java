package com.voltaje.defensa.compat;

import java.util.List;

import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.VoltajeDefensa;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Una página de información en JEI para cada cosa de Defensa (solo se carga si JEI está instalado). */
@JeiPlugin
public class DefensaJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        info(r, DefensaBlocks.NUCLEO.get(), "Atrae oleadas de enemigos: cada noche (si lo activas en su pantalla), con el botón o con un pulso de redstone. Cada oleada es más dura y cada 5 llega un jefe: el Coloso de asedio, o el Dirigible de guerra en las que acaban en 0. Si acabas con todos suelta el botín encima. Si le quitan la vida bajas una oleada. Se cura con energía: 200 FE por punto de vida.");
        info(r, DefensaBlocks.AMETRALLADORA.get(), "Dispara balas muy rápido a los monstruos que ve. Alcance 20 bloques, 3 de daño, 40 FE por disparo. Acepta mejoras de daño, velocidad, área y eficiencia.");
        info(r, DefensaBlocks.LANZALLAMAS.get(), "Quema a todos los monstruos que tenga delante. Alcance 8 bloques. Gasta biocombustible (4 de daño) o gasolina (6 de daño): 5 mB cada 2 ticks, y 20 FE. Se llena con cubos o tuberías.");
        info(r, DefensaBlocks.MORTERO.get(), "Lanza proyectiles por encima de los muros. Alcance de 6 a 40 bloques, 14 de daño en un radio de 4, 500 FE por disparo. Necesita cielo libre. No rompe bloques.");
        info(r, DefensaBlocks.CRIOGENICA.get(), "Congela a los monstruos para que vayan muy lentos. Va cambiando de uno a otro. Alcance 16 bloques, 150 FE por disparo. No usa munición.");
        info(r, DefensaBlocks.ANTIAEREA.get(), "Lanza misiles que persiguen a los monstruos que vuelan. Alcance 48 bloques, 20 de daño, 800 FE por disparo.");
        info(r, DefensaBlocks.FRANCOTIRADORA.get(), "Un disparo cada 5 segundos, pero desde 80 bloques y siempre al que más vida tiene. 40 de daño que atraviesa la armadura y los escudos de los Escuderos. Gasta 1 bala perforante y 2.000 FE por disparo.");
        info(r, DefensaBlocks.SONICA.get(), "Cada 2 segundos suelta una onda que empuja hacia atrás a todos los monstruos que tenga delante. Alcance 10 bloques, 2 de daño, 400 FE. No usa munición.");
        info(r, DefensaBlocks.REPARADORA.get(), "Quita las grietas de los muros blindados y cura a su dueño, a su equipo, a sus mascotas y a los gólems de hierro. Alcance 12 bloques, 500 FE cada vez. En su pantalla eliges si solo repara o solo cura.");
        info(r, DefensaBlocks.TRIPULADA.get(), "Clic derecho para sentarte y disparar tú: apunta con la mirada y mantén el clic. Agáchate para bajar. Alcance 48 bloques, 5 de daño, usa balas de ametralladora (también las que lleves encima). Agachado y clic derecho abre su pantalla.");
        info(r, DefensaBlocks.CANON_PESADO.get(), "Se pone encima del centro de un cuadrado de 3x3 bases de cañón. Cada 6 segundos dispara un obús: 60 de daño en un radio de 5, hasta 64 bloques. Prefiere a los más duros. No llega a los que tiene a menos de 7 bloques. 8.000 FE por disparo.");
        info(r, DefensaBlocks.BASE_CANON.get(), "Nueve en cuadrado de 3x3 y el cañón pesado encima de la del centro. Los cables y las tolvas funcionan pegados a cualquiera de las nueve.");
        info(r, DefensaBlocks.HANGAR_DRON.get(), "Con energía saca un dron que da vueltas a la base, dispara a los monstruos a menos de 26 bloques (4 de daño) y vuelve solo a cargarse. Clic derecho para sacarlo o hacer que vuelva. No lo pueden derribar.");
        info(r, DefensaBlocks.SENUELO.get(), "Proyecta un holograma, y los monstruos a menos de 24 bloques van a por él en vez de a por el núcleo. Cada golpe le quita 400 FE. Gasta 20 FE/t. Con redstone o clic derecho se apaga. Al Coloso no le engaña.");
        info(r, DefensaBlocks.FABRICA.get(), "Hace munición con energía, gastando menos que a mano. Balas: 1 hierro y 1 pólvora dan 8. Proyectiles: 2 hierros y 2 pólvoras dan 4. Misiles: 1 acero, 2 pólvoras y 1 circuito dan 2. Balas perforantes: 1 acero y 2 pólvoras dan 4. Obuses: 2 aceros y 3 pólvoras dan 2. Lo suelta en el cofre o tubo que tenga pegado.");
        info(r, DefensaBlocks.CENTRO_MANDO.get(), "Junta en una pantalla las torretas a menos de 48 bloques para verlas, encenderlas, apagarlas o cambiar a quién disparan. Da señal de redstone si a alguna le falta energía o munición. Gasta 5 FE/t.");
        info(r, DefensaBlocks.RADAR_BASE.get(), "Enseña a los monstruos al aire libre a menos de 96 bloques, y cómo va el núcleo. Da más señal de redstone cuantos más hay. Gasta 10 FE/t.");
        info(r, DefensaBlocks.MURO.get(), "Las explosiones y los golpes del Coloso solo lo agrietan: aguanta tres y cae al cuarto. Se repara con un lingote de hierro o de acero.");
        info(r, DefensaBlocks.PUERTA.get(), "Se abre con la mano o con redstone. Ni las explosiones ni los zombis la rompen. El Coloso puede tirarla, pero le cuesta.");
        info(r, DefensaBlocks.PORTON.get(), "Se pone como un muro: un rectángulo de 2 a 5 bloques de alto y hasta 5 de ancho es un solo portón. Se abre con clic derecho o con redstone: sube y se guarda detrás de la fila de arriba. Al bajar aplasta a los monstruos.");
        info(r, DefensaBlocks.POSTE_ENERGIA.get(), "Dos postes enfrentados (hasta 10 bloques entre medias) hacen un campo de fuerza: tú pasas, los monstruos y sus flechas no. Se apilan para hacerlo más alto. Basta con dar energía a uno. Gasta 2 FE/t por bloque de campo. Con redstone se apaga.");
        info(r, DefensaBlocks.PINCHOS.get(), "Van en el suelo. Cuando los pisa un monstruo salen de golpe: 7 de daño y lo frenan. 150 FE cada vez. Los que se tocan se pasan la energía.");
        info(r, DefensaBlocks.ALAMBRADA.get(), "Frena mucho a los monstruos, y con energía les da calambrazos (3 de daño, 50 FE). Las que se tocan se pasan la energía. Con redstone se apaga.");
        info(r, DefensaBlocks.MINA_EXPLOSIVA.get(), "Explota cuando la pisa un monstruo: 20 de daño a los que estén cerca. No rompe bloques ni te hace daño. Un solo uso.");
        info(r, DefensaBlocks.MINA_ELECTRICA.get(), "Aturde 3 segundos a los monstruos a menos de 3 bloques. Gasta 2.000 FE por descarga y se vuelve a armar sola.");
        info(r, DefensaBlocks.MINA_HUMO.get(), "Suelta una nube que frena, debilita y hace brillar a los monstruos. Un solo uso.");
        info(r, DefensaItems.BALAS.get(), "Munición de la torreta ametralladora. Cada caja da para 10 disparos.");
        info(r, DefensaItems.PROYECTIL_MORTERO.get(), "Munición del mortero.");
        info(r, DefensaItems.MISIL.get(), "Munición de la torreta antiaérea.");
        info(r, DefensaItems.BALA_PERFORANTE.get(), "Munición de la torreta francotiradora.");
        info(r, DefensaItems.OBUS.get(), "Munición del cañón pesado.");
        info(r, DefensaItems.MANDO_ORBITAL.get(), "Clic derecho mirando al suelo (hasta 160 bloques): un satélite tuyo dispara una columna de plasma que persigue a los monstruos durante 5 segundos y abre un cráter. A ti no te hiere, y aguantan lo blindado, la obsidiana y las máquinas de Voltaje. Agachado y clic derecho: que no rompa bloques. Necesita 250.000 FE y haber lanzado un satélite con el cohete de Voltaje.");
        info(r, DefensaItems.CHATARRA_ASEDIO.get(), "La dejan las oleadas superadas (más cuanto más alta es la oleada), los jefes y los meteoritos. Sirve para las mejoras de daño y es la moneda de la tienda del núcleo.");
        // 0.3.0
        info(r, DefensaBlocks.TORRETA_TREN.get(), "Una ametralladora que también dispara montada en los trenes de Create, o en cualquier estructura que se mueva. En marcha no gasta energía y coge las balas de los cofres del tren. Alcance 24 bloques, 4 de daño.");
        info(r, DefensaBlocks.CUARTEL.get(), "Con 6 de acero, 1 circuito y 40.000 FE monta un soldado robot (40 de vida, dispara a 18 bloques). Puede tener 4. En su pantalla eliges si patrullan, hacen guardia o te siguen. Clic derecho con un plano de patrulla les da la ruta.");
        info(r, DefensaItems.PLANO_PATRULLA.get(), "Clic derecho en el suelo marca un punto (hasta 8, a menos de 48 bloques). Luego, clic derecho en un cuartel de robots para que sus soldados sigan esa ruta. Agachado y clic derecho lo borra.");
        info(r, DefensaBlocks.SILO.get(), "Multibloque hueco: 3x3 de base y de 4 a 6 bloques de alto, con carcasa del silo, este bloque en el centro de un lado y la compuerta en el centro de arriba. En su mapa eliges el objetivo (hasta 512 bloques) y la cabeza. 100.000 FE por lanzamiento. Un pulso de redstone también lanza.");
        info(r, DefensaBlocks.CARCASA_SILO.get(), "Las paredes, el suelo y el techo del silo de misiles. La energía y los misiles pueden entrar por cualquiera de ellas.");
        info(r, DefensaBlocks.COMPUERTA_SILO.get(), "Va en el centro del techo del silo de misiles. Se abre sola al lanzar: necesita el cielo libre.");
        info(r, DefensaItems.MISIL_EXPLOSIVO.get(), "Para el silo de misiles. Una explosión enorme de 10 bloques de radio que solo hiere a los enemigos.");
        info(r, DefensaItems.MISIL_INCENDIARIO.get(), "Para el silo de misiles. Deja ardiendo un círculo de 11 bloques de radio durante unos segundos. Solo hiere a los enemigos.");
        info(r, DefensaItems.MISIL_NUCLEAR.get(), "Para el silo de misiles. Arrasa 46 bloques a la redonda y deja radiación un minuto y medio. Hiere a TODOS, también a ti: aléjate, o ponte el traje antirradiación de Voltaje para entrar después.");
        info(r, DefensaBlocks.ESTACION.get(), "Carga la batería y arregla el blindaje del mecha o el tanque que esté encima o pegado a ella.");
        info(r, DefensaItems.MECHA.get(), "Robot de combate. Clic derecho en el suelo para ponerlo y en él para subirte. Clic izquierdo: ametralladora (balas). Clic derecho: cohetes (misiles). 250 de blindaje, que se lleva los golpes por ti, y 400.000 FE. Pisa a los enemigos. Agachado y clic derecho lo recoge.");
        info(r, DefensaItems.TANQUE.get(), "Dos plazas: el primero conduce y el segundo maneja la torre. Clic izquierdo: cañón (obuses). Clic derecho: ametralladora (balas). 400 de blindaje y 600.000 FE. Si vas solo haces las dos cosas.");
        info(r, DefensaBlocks.CAMARA.get(), "Se pone en una pared, el techo o el suelo. No gasta nada. Su nombre (de un yunque) sale en el monitor. Detecta enemigos a 20 bloques.");
        info(r, DefensaBlocks.MONITOR.get(), "Clic derecho para ver en directo lo que ven las cámaras a menos de 64 bloques: las flechas cambian de cámara, el ratón la mueve y la N pone visión nocturna. Da redstone si alguna ve a un enemigo. Gasta 10 FE/t.");
        info(r, DefensaBlocks.CRISTAL.get(), "Se ve a través y aguanta cualquier explosión. Los que se tocan se ven como una sola ventana.");
        info(r, DefensaBlocks.ASPILLERA.get(), "Un muro con una ranura a la altura de los ojos: dispara por ella desde dentro. Por ahí no cabe nadie.");
        info(r, DefensaBlocks.REJILLA.get(), "Para a los enemigos, pero deja pasar las balas y las flechas. Las torretas ven y disparan a través.");
        info(r, DefensaBlocks.TRAMPILLA.get(), "Se abre con la mano o con redstone, y aguanta cualquier explosión.");
        info(r, DefensaItems.GRANADA_EXPLOSIVA.get(), "24 de daño en un radio de 4 bloques y medio. No rompe bloques ni te hiere.");
        info(r, DefensaItems.GRANADA_CONGELANTE.get(), "Deja clavados 8 segundos a los enemigos a menos de 5 bloques. A los jefes solo los frena.");
        info(r, DefensaItems.GRANADA_ELECTRICA.get(), "Un chispazo a cada enemigo a menos de 6 bloques: los paraliza y los debilita.");
        info(r, DefensaItems.GRANADA_GRAVEDAD.get(), "Un pozo de gravedad que junta en un punto a los enemigos a menos de 9 bloques durante 5 segundos, y al final estalla.");
        info(r, DefensaItems.ESCUDO_ELECTRICO.get(), "Mantén clic derecho para protegerte. Devuelve las flechas y los disparos a quien los lanza (800 FE) y da calambre a quien te pega (500 FE). Se carga en un cargador. Vale en la mano izquierda.");
        info(r, DefensaItems.BALIZA_REFUERZOS.get(), "Solo sale en la tienda del núcleo. Al usarla caen del cielo 3 soldados robot que luchan a tu lado 2 minutos.");
        info(r, DefensaItems.PLACA_NUCLEO.get(), "Solo sale en la tienda del núcleo. Clic derecho en el núcleo: 50 puntos más de vida. Caben 4.");
        info(r, DefensaItems.MEDALLA_DEFENSOR.get(), "Solo sale en la tienda del núcleo. Con ella encima, cerca de un núcleo atacado, tienes Resistencia y Velocidad.");
        info(r, DefensaItems.MEJORA_DANO.get(), "Clic derecho en una torreta de Defensa: 25% más de daño cada una.");
        // 0.4.0
        info(r, DefensaItems.HELICOPTERO.get(), "Caben 4. Salto para subir, Control para bajar, y va hacia donde miras. Clic izquierdo: ametralladora (balas). Clic derecho: cohetes (misiles). 200 de blindaje y 800.000 FE. Los que van detrás pueden usar sus propias armas. Agachado y clic derecho lo recoge.");
        info(r, DefensaItems.SUBMARINO.get(), "Caben 2 y dentro se respira. Salto para subir y Control para bajar. Clic izquierdo: ametralladora (balas). Clic derecho: torpedos. El sónar marca a los monstruos del agua a menos de 40 bloques. Se carga en la estación blindada.");
        info(r, DefensaItems.TORPEDO.get(), "Munición del submarino. Persigue a los monstruos del agua y hace 45 de daño. No rompe bloques.");
        info(r, DefensaItems.PISTOLA.get(), "6 de daño, 20 disparos por cargador y mucha precisión. Clic izquierdo dispara, clic derecho apunta y la R recarga. Usa balas.");
        info(r, DefensaItems.FUSIL.get(), "5 de daño, 30 disparos por cargador y 10 tiros por segundo si dejas apretado. Apuntando con clic derecho llega más fino. Usa balas.");
        info(r, DefensaItems.ESCOPETA.get(), "8 perdigones de 4 de daño: de cerca no hay quien la aguante, de lejos apenas hace nada. Usa balas.");
        info(r, DefensaItems.LANZACOHETES.get(), "Un cohete de 36 de daño que estalla sin romper bloques ni herirte. Usa misiles.");
        for (ItemLike l : List.of(DefensaItems.CAMUFLAJE_CAPUCHA.get(), DefensaItems.CAMUFLAJE_CHAQUETA.get(), DefensaItems.CAMUFLAJE_PANTALONES.get(), DefensaItems.CAMUFLAJE_BOTAS.get()))
            info(r, l, "Con las cuatro piezas puestas y la chaqueta cargada, los monstruos y las torretas enemigas no te ven hasta que te tienen encima. Agachado eres invisible del todo. Si disparas o pegas te descubren unos segundos. Gasta 10 FE/t.");
        info(r, DefensaBlocks.BOTON_PANICO.get(), "Cierra las puertas, las trampillas y los portones a menos de 48 bloques, levanta los puentes, hace sonar las sirenas y pone los focos en rojo. Al pulsarlo otra vez todo vuelve a como estaba. También funciona con un pulso de redstone. No gasta nada.");
        info(r, DefensaBlocks.SUELO_FALSO.get(), "Se disfraza del suelo de alrededor (o del bloque con el que le des clic derecho) y se abre cuando lo pisa un monstruo, junto con los de al lado. Contigo y con los animales no se abre. Con redstone se queda abierto.");
        info(r, DefensaBlocks.PRENSA.get(), "Cuando un monstruo se pone delante, a menos de 3 bloques, sale de golpe: 22 de daño y lo frena. 600 FE cada vez. Vale en el techo, en la pared y en el suelo. Con redstone se apaga.");
        info(r, DefensaBlocks.PUENTE.get(), "Un rectángulo de hasta 5 de ancho y 8 de largo es un solo puente. Se levanta con clic derecho, con redstone o con el botón del pánico, y entonces hace de muro. Encima de la primera fila tiene que haber sitio libre.");
        info(r, DefensaItems.CAPSULA_BUNKER.get(), "Lánzala con clic derecho: monta sola un búnker de 7x7 con cama, barril, mesa de trabajo y troneras para disparar. Dentro te curas. Agachado y clic derecho en su consola lo pliega, te devuelve la cápsula y deja el terreno como estaba.");
        info(r, DefensaItems.CORAZON_TITAN.get(), "Solo lo deja el Titán, el jefe de la oleada 30. Clic derecho: un pisotón que hiere y lanza por los aires a los enemigos de alrededor. Se puede usar cada 12 segundos.");
        info(r, DefensaBlocks.TORRETA_ENEMIGA.get(), "Defiende las bases enemigas, que se buscan con el escáner de exploración de Voltaje en el modo Base enemiga. Si acabas con todos y apagas su núcleo, las que queden en pie son tuyas: disparan a los monstruos a 24 bloques sin gastar energía, y las puedes recoger.");
        // 0.5.0
        info(r, DefensaBlocks.TRANSMISOR.get(), "Llama a los ovnis: la próxima oleada del núcleo más cercano (a menos de 48 bloques) empieza ya y es una invasión con nave nodriza. Necesita ver el cielo y 100.000 FE cada vez. También se dispara con un pulso de redstone. Sin él, las invasiones salen solas alguna noche especial desde la oleada 5.");
        info(r, DefensaItems.BARCO_GUERRA.get(), "Clic derecho en el agua, con sitio: mide 19 bloques. Lleva a 6. El capitán gobierna y dispara: clic izquierdo, ametralladora; clic derecho, salva de los cuatro cañones de proa (4 obuses). El segundo maneja el cañón de popa. Los dos antiaéreos disparan solos. Las balas y los obuses se meten con clic derecho, y la batería se carga como la de los otros vehículos.");
        info(r, DefensaItems.BANDERA_PIRATA.get(), "Clic derecho en el núcleo de la base, con mar cerca: la próxima oleada será una noche pirata, con su galeón. Sin ella, los piratas vienen solos alguna noche especial desde la oleada 4, si tu núcleo tiene mar a menos de 66 bloques.");
        info(r, DefensaItems.COFRE_PIRATA.get(), "Lo sueltan los barcos piratas al hundirse. Clic derecho para abrirlo.");
        info(r, DefensaItems.TRABUCO.get(), "Dispara un puñado de metralla que empuja hacia atrás. De cerca es demoledor; de lejos, casi nada. Gasta munición de torreta. También lo sueltan algunos piratas.");
        info(r, DefensaBlocks.NUCLEO_GUERRA.get(), "El corazón de tu base en la guerra de bases. En su pantalla eliges color y equipo, y retas a otro núcleo (a más de 32 bloques) o a la Máquina, que levanta un fuerte enemigo cerca y luego deja el terreno como estaba. Gana quien tira el núcleo del otro en 10 minutos: a tiros, con explosivos o a golpes. Quien cae en la batalla reaparece en su núcleo con todo lo que llevaba. La energía le recarga un escudo: 500 FE por punto. Un pulso de redstone empieza la guerra contra la Máquina.");
        info(r, DefensaItems.ALEACION.get(), "La sueltan los platillos, los marcianos y la nave nodriza, y el núcleo cuando superas una invasión ovni.");
        info(r, DefensaItems.NUCLEO_PLASMA.get(), "Uno de cada siete platillos derribados deja uno. La nave nodriza deja 2 o 3 siempre.");
        info(r, DefensaItems.CEREBRO_NODRIZA.get(), "Lo deja la nave nodriza. Viene en las invasiones ovni desde la oleada 8, o cuando la llamas con el transmisor. Primero hay que romperle los cuatro generadores que le cuelgan debajo; luego, su punto débil es el cañón que asoma al abrir la compuerta.");
        info(r, DefensaItems.FUSIL_PLASMA.get(), "11 de daño, dispara seguido y salpica un poco. No usa balas: gasta 1.000 FE por disparo y lleva 300. Se carga en un cargador.");
        info(r, DefensaItems.PLATILLO.get(), "Para uno. Salto para subir, Control para bajar, y vuela igual de bien en cualquier dirección. Clic izquierdo: plasma (11 de daño, 400 FE). Clic derecho: rayo tractor, que levanta animales, monstruos y objetos y los lleva debajo. 220 de blindaje y 1.000.000 FE. Se carga en la estación blindada. Agachado y clic derecho lo recoge.");
    }

    private static void info(IRecipeRegistration r, ItemLike item, String texto) {
        r.addIngredientInfo(List.of(new ItemStack(item)), VanillaTypes.ITEM_STACK, Component.literal(texto));
    }
}
