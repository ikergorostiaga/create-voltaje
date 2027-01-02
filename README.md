# Create: Voltaje

Mod para Minecraft **1.21.1 (NeoForge)** que se conecta a **Create 6.0.10+**.
Añade un **Dínamo**, que convierte la rotación de Create en energía **FE** (la que usan mods como
Mekanism, Thermal o Applied Energistics), y un **Motor eléctrico**, que hace lo contrario.
Los dos están en su propia pestaña del modo creativo: **Create: Voltaje**.

## Descargar el .jar
Cada cambio se compila solo con GitHub Actions. El último .jar está en la release
[ultima-version](https://github.com/ikergorostiaga/create-voltaje/releases/tag/ultima-version).

## Cómo funciona el Dínamo
- Se conecta un eje por la cara gris (la de casing de andesita).
- Consume **8 SU por RPM** de la red de Create (a 64 RPM, 512 SU).
- Genera **1 FE por tick por RPM** (a 64 RPM, 64 FE/t) y guarda hasta 100.000 FE.
- Envía la energía sola a los bloques que tenga al lado (por cualquier cara menos la del eje).
- Si miras el dínamo con las **gafas del ingeniero** ves cuánto genera y cuánta energía tiene.
- Por el hueco de delante se ve el eje girando.
- Receta: 4 casings de latón en las esquinas, 4 redstone en los lados y un eje en el centro.

## Cómo funciona el Motor eléctrico
- Recibe FE por cualquier cara menos la del eje, y guarda hasta 50.000 FE.
- La velocidad se elige como en el motor creativo de Create: mira un lateral y usa la rueda del ratón
  (o haz clic) para elegir de 1 a 256 RPM y el sentido de giro.
- Gasta **2 FE por tick por RPM** (a 64 RPM, 128 FE/t) y aporta **8 SU por RPM** a la red.
- Si se queda sin energía se para, y vuelve a arrancar solo cuando le llega más.
- Con un dínamo y un motor juntos se pierde la mitad de la energía, así que no hay energía infinita.
- Receta: 4 casings de andesita en las esquinas, 3 lingotes de cobre, 1 redstone y un eje en el centro.

## Voltaje: Defensa (el segundo mod)
En la carpeta `defensa/` hay otro mod aparte, **Voltaje: Defensa** (`voltaje_defensa-*.jar`), para defender la base. Necesita
Create: Voltaje, usa su misma energía y tiene su propia pestaña del creativo.

- **Núcleo de la base**: atrae oleadas de enemigos (cada noche, con el botón de su pantalla o con redstone). Cada oleada es
  más dura, y cada 5 llega un jefe: el **Coloso de asedio** o el **Dirigible de guerra**. Si las superas deja el botín encima.
- **Torretas**: ametralladora, lanzallamas (biocombustible o gasolina), mortero, criogénica, antiaérea, francotiradora, sónica,
  reparadora y tripulada (te sientas y disparas tú). Aceptan mejoras de daño, y las de velocidad, área y eficiencia de Voltaje.
- **Cañón pesado**: multibloque, una plataforma de 3x3 bases con el cañón en el centro.
- **Mando orbital**: un satélite de los de Voltaje dispara desde el cielo una columna de plasma que persigue a los enemigos y abre un cráter (agachado y clic derecho: sin romper bloques).
- **Fábrica de munición**: balas, proyectiles, misiles, balas perforantes y obuses.
- **Barreras**: muro blindado (se agrieta, se repara con un lingote), puerta blindada, portón blindado (hasta 5x5), muro de
  energía entre dos postes, pinchos eléctricos, alambrada eléctrica y tres minas.
- **Dron centinela** con su hangar, y **Señuelo** que engaña a los enemigos.
- **Enemigos propios**: Taladrador (agujerea los muros), Escudero (burbuja que para las balas), Médico (cura a los demás),
  Saboteador (apaga las torretas) y un tercer jefe, el **Gusano de acero**, que va por debajo del suelo y salta.
- **Dificultad y noches especiales**: el nivel se elige en el núcleo; desde la oleada 3 puede haber niebla, meteoritos o luna roja
  (el doble de enemigos).
- **Tienda del núcleo**: munición, mejoras y tres objetos exclusivos a cambio de chatarra de asedio.
- **Mecha** y **Tanque** (dos plazas: conductor y artillero): se cargan y se reparan encima de la **Estación blindada**.
- **Cuartel de robots**: monta soldados que hacen guardia, patrullan la ruta de un plano o te siguen.
- **Silo de misiles**: multibloque de 3x3x4 con textura unida; el objetivo se elige en un mapa y la cabeza puede ser explosiva,
  incendiaria o nuclear.
- **Torreta para trenes**: dispara montada en los trenes y en cualquier cosa de Create que se mueva.
- **Cámaras y monitor**: se ve en directo cada punto de la base, y avisa con redstone.
- **Granadas** (explosiva, congelante, eléctrica y de gravedad) y **Escudo eléctrico de mano**, que devuelve los disparos.
- **Búnker**: cristal blindado, aspillera, trampilla y rejilla.
- **Helicóptero de combate** (cuatro plazas, ametralladora y cohetes) y **Submarino** (dos plazas, sónar y torpedos; dentro se respira).
- **Armas de mano**: pistola, fusil, escopeta y lanzacohetes, con la munición de las torretas. Clic izquierdo dispara, clic
  derecho apunta y la R recarga.
- **Traje de camuflaje**: con las cuatro piezas y batería, los enemigos no te ven hasta tenerte encima; agachado eres invisible.
  Disparar te descubre un momento.
- **Trampas**: el suelo falso se abre cuando lo pisa un enemigo y la prensa aplasta lo que tenga hasta a 3 bloques.
- **Puente levadizo**: hasta 5 de ancho y 8 de largo; se levanta con clic, con redstone o con el botón del pánico.
- **Botón del pánico**: cierra puertas, portones y puentes a 48 bloques a la redonda y enciende la sirena y los focos.
- **Cápsula búnker**: se lanza y se despliega un búnker entero con cama, cofres y mesa de trabajo; desde su consola se recoge.
- **Bases enemigas** repartidas por el mundo, con torretas, soldados de asalto y su Comandante. Acaba con todos y apaga el núcleo
  enemigo (clic derecho, aunque lleves un arma en la mano): la base y el botín son tuyos. El escáner de exploración tiene un modo para buscarlas.
- **Paracaidistas** en las oleadas y un jefe final en la 30, el **Titán**: rómpele las rodillas y se le abre el pecho.
- **Invasión ovni**: otra noche especial, desde la oleada 5 (o cuando tú quieras, con el **Transmisor alienígena**). Los cazas
  disparan plasma, los abductores se llevan a los animales y a quien pillen con su rayo, y sueltan marcianos. Desde la oleada 8
  puede venir la **Nave nodriza**: rómpele los cuatro generadores del escudo y aprovecha cuando abra la compuerta.
- Con lo que sueltan se hacen el **Fusil de plasma** y tu propio **Platillo**, que vuela, dispara y levanta cosas con el rayo.
- **Barco de guerra**: 19 bloques de acero para 6 personas. El capitán gobierna, dispara la ametralladora y suelta salvas con los
  cuatro cañones de proa; el segundo maneja el cañón de popa, y los dos antiaéreos disparan solos.
- **Noche pirata**: si tu núcleo tiene mar cerca, desde la oleada 4 (o con la **Bandera pirata**) vienen balandras y un galeón que
  sueltan andanadas y lanzan piratas en paracaídas. Al hundirse dejan **cofres piratas**. El **Trabuco** también es suyo.
- **Guerra de bases**: con el **Núcleo de guerra** haces equipo con tus amigos, eliges color y retas a otro núcleo, o a la Máquina,
  que levanta un fuerte cerca y al acabar deja el terreno como estaba. Gana quien tira el núcleo del otro antes de 10 minutos. Si
  caes, reapareces en el tuyo con todo lo que llevabas.
- **Radar de base** y **Centro de mando** para verlo y manejarlo todo.

El código está en `defensa/src/main/java/com/voltaje/defensa/`. Las texturas, sonidos y datos se hacen con
`herramientas/texturas/arte_defensa.py`, `arte_defensa_v2.py` a `arte_defensa_v10.py`, `arte_guerra.py`, `barcos.py`, `naves.py`, `iconos_vehiculos.py`, `gui_defensa.py`, `herramientas/sonidos/sonidos_defensa.py`,
`herramientas/datos_defensa.py` y `herramientas/ponder/estructuras_defensa.py`; `herramientas/validar_defensa.py` revisa que no
falte nada. GitHub arranca un servidor y prueba las torretas y las oleadas solo (`.github/prueba-defensa`), y abre el juego para hacer fotos (`.github/escena-defensa`, `escena-mar` y `escena-guerra`).

## Voltaje: Espacio (el tercer mod)
Otro `.jar` aparte (`voltaje_espacio-….jar`), con su propia pestaña. Necesita Create: Voltaje **0.20.2** o más nuevo.

- **Cohete lunar** (dos plazas): se pone encima de la **Plataforma de lanzamiento** de Voltaje, que lo llena de gasolina.
  Cada viaje gasta 5.000 mB, y para salir de la Tierra pide también la vuelta. Súbete, pulsa **saltar** y empieza la cuenta
  atrás. Al llegar baja solo: mientras tanto eliges con W, A, S y D dónde posarlo. Agachado y clic derecho lo guardas.
- **La Luna**: otra dimensión con cráteres de tres tamaños, mares y tierras altas, cielo negro y la Tierra arriba. La gravedad
  es la sexta parte: saltos de seis bloques y caídas que casi no duelen. **No hay aire**, y las cuevas tienen dueño.
- **Traje espacial**: con las cuatro piezas puestas respiras 15 minutos (también debajo del agua). La **bombona de oxígeno**
  lleva 10 minutos más: clic derecho para pasarlos al traje.
- **Generador de oxígeno**: con energía y agua (o hielo lunar) llena de aire **todo el sitio cerrado donde está**. Cada uno
  llena 200 bloques: si la base es más grande, pon más y se la reparten. Las habitaciones unidas por puertas cerradas cuentan
  juntas, y los cables y los tubos pueden cruzar las paredes. Si queda una puerta abierta al exterior o hay un agujero, el aire
  aguanta 10 segundos. Su pantalla dice cuántos generadores faltan y por dónde se
  escapa. Al aire libre solo hace una burbuja de hasta 6 bloques. Llena el traje y las bombonas, y los meteoritos se deshacen
  al acercarse.
- **Compuerta de esclusa**: se pone como un muro y todo junto es una puerta que se abre sola al acercarte. Dos, una enfrente de
  la otra, hacen una esclusa: nunca se abren a la vez, así que se entra y se sale sin perder aire. Con 3x3 bloques cabe el rover.
- **Huerto espacial**: planta algo en él y da aire a 100 bloques con 40 FE/t y sin agua. Además cosecha y replanta solo.
- **Generador de gravedad**: pone gravedad normal, lunar, cero (flotas) o pesada en toda la habitación cerrada donde está, o en
  una esfera al aire libre, en la Luna o en la Tierra.
- **Rover lunar**: seis ruedas que se adaptan al terreno, dos plazas con aire dentro, maletero y panel solar. Con saltar da un
  impulso. También se carga en el Poste de carga de Voltaje.
- **Propulsores del traje**: se montan en la mochila espacial (clic derecho con ella puesta) y con energía dejan volar.
- **Marte**: otro planeta entero, rojo, con dunas, mesetas, cañones hondos, volcanes enormes y campos de hielo. La gravedad es
  poco más de la tercera parte, tampoco hay aire, y las puestas de sol son azules. Cada 10 a 20 minutos hay una **tormenta de
  polvo**: no se ve casi nada, el viento empuja y los paneles solares dan muy poco (los molinos, en cambio, van a tope).
- **Cohete marciano**: el doble de grande, con cuatro plazas y bodega (agachado y clic derecho). Dentro, **A y D eligen el
  destino**. El viaje a Marte gasta 15.000 mB, y para salir pide también la vuelta. De la Tierra sale con dos propulsores a los
  lados que se sueltan en plena subida. Se recoge dándole un golpe.
- **Cohete de carga y Torre de carga**: llevan objetos solos entre la Tierra, la Luna y Marte. Pon una torre al lado de una
  Plataforma de lanzamiento en cada sitio, dale energía, ponle nombre y elige a cuál manda. La torre carga el cohete con lo que
  le metas (también con tolvas y tubos) y la otra lo descarga. Sale con el botón, con redstone, al tener carga, lleno, o siempre.
- **Minerales de Marte**: hematites (hierro), **wolframio** (en lo más hondo, hace falta un pico de diamante o mejor),
  olivino y hielo enterrado.
- **Traje blindado**: cada pieza del traje espacial, mejorada en la mesa de herrería con wolframio y olivino, protege como la
  netherita y sigue dando aire. A la mochila blindada le puedes seguir poniendo los propulsores.
- **Colonias abandonadas y sondas estrelladas** en Marte, con botín.
- **Estación espacial**: elige la órbita como destino en cualquiera de los dos cohetes (2.500 mB). La primera vez ya hay un
  núcleo con aire, corriente, cuatro paneles solares y plataforma, y debajo está la Tierra de verdad, de día y de noche.
  No pesas nada: **saltar** te sube y **agacharte** te baja. Si te alejas hacia abajo, la Tierra tira de ti y caes desde el cielo.
- **Módulos**: clic derecho con uno en un **Puerto de acoplamiento** y se despliega solo hacia fuera (un dispensador pegado al
  puerto por dentro también vale). Hay seis: nudo, vivienda, invernadero, paneles solares, cúpula y atraque. Cada uno coge la
  corriente del anterior. Los puertos se pueden poner en cualquier pared. Sus puertas están en modo **Interior**, nuevo en la
  Compuerta de esclusa: se abren solas y no hacen esclusa con ninguna otra.
- **Selenitas**: en las cuevas de la Luna hay nidos de resina con larvas y selenitas. Dejan **quitina** y **gelatina lunar**.
- **La reina de los selenitas**, el jefe: en algunos cráteres hay un nido enorme con un capullo en medio. Acércate y despierta.
- **Pistola de gravedad**, con el corazón de la reina: clic derecho para levantar bichos, objetos y bloques, e izquierdo para
  lanzarlos.
- **Europa**, la luna de hielo de Júpiter (elige el destino en el cohete marciano, 20.000 mB). Por arriba, llanuras con largas
  grietas rojizas, zonas de hielo roto y **géiseres** que te lanzan por los aires. Debajo de 30 bloques de hielo hay **un océano
  entero a oscuras**, con bosques de algas que brillan, corales, cuevas y campos de fumarolas.
- **La presión**: sin traje aguantas 10 bloques por debajo del hielo y con el traje espacial 45. Con el **visor abisal** (se monta
  en el casco y deja ver a oscuras) o con el traje blindado, hasta el fondo.
- **Batiscafo**: un submarino de dos plazas con aire dentro, focos, sónar en pantalla y arpón eléctrico (clic izquierdo). Funde el
  hielo que tenga delante. **Saltar** sube y **correr** baja. Se carga en el Poste de carga o encima de una fumarola.
- **Medusas** y **rapes abisales**. Y con una **Baliza de sónar** y un cristal abisal viene **el leviatán**, el jefe: embiste,
  suelta descargas y abre remolinos. Avisa abriendo la boca, y ahí es donde más le duele. Deja su **tridente**, que te lanza
  por el agua.
- **Generador hidrotermal**: encima de una fumarola da 800 FE/t para siempre. En el barro hay **nódulos metálicos** con hierro,
  cobre, oro, titanio y wolframio, y en la roca **cristales abisales**.
- **Base abandonada de Europa**: una caseta sobre el hielo con un pozo que baja a una estación colgada en el agua.
- **El cinturón de asteroides** (otro destino del cohete marciano, 12.000 mB): miles de rocas flotando en el vacío, sin aire ni
  gravedad, y siempre de día. Los hay de carbono, con diamantes; de metal, con hierro meteórico, oro y **platino**; y de hielo, con
  agua y helio-3. En el centro de los más grandes está el **iridio**, que pide un pico de diamante y un alto horno.
- **Nave minera**: para uno, con su aire. Vuela hacia donde miras, y con **clic izquierdo** dispara dos láseres que abren un túnel de
  3x3 y lo guardan todo en su bodega de 54 huecos. Su escáner marca los minerales a través de la roca. Se carga en el Poste de
  carga, se arregla con lingotes de titanio y se recoge con un golpe, con todo dentro.
- **Drones mineros rebeldes** en el cinturón: cuando el ojo se les pone rojo, van a disparar. Y a la deriva hay **cargueros
  partidos** con buen botín (los encuentra el Escáner de exploración).
- **Terraformador**: una torre de 3x3 y 7 de alto que solo funciona en Marte. Con energía, agua (o hielo) y plantas va cambiando el
  suelo de dentro afuera, hasta 48 bloques a la redonda: hierba, flores, árboles, lagos y animales, con el cielo azul. Mientras le
  llegue energía hay **aire en toda la zona**. En su pantalla se elige hasta dónde llega, y no toca lo que construyas.
- **Portal estelar**: un aro de 7x7 que se une con otro, esté en el mundo que esté. Ponle nombre, elige el destino en su pantalla y
  ábrelo (también con redstone): se marcan los siete cierres, sale una ola (¡apártate!) y se cruza andando, en un vehículo o
  tirando objetos. Abrirlo cuesta **5 millones de FE** y luego 5.000 FE/t, y lo paga todo el que llama. La receta da dos.
- **Minerales**: titanio (herramientas mejores que las de diamante y bloques para la base), hierro, litio, hielo en las cuevas y
  los cráteres, y geodas de **helio-3**. Un cristal en el **Generador de helio-3** da 3 millones de FE sin humo ni radiación.
- **Lluvias de meteoritos** cada cierto tiempo: hacen un cráter y dejan una roca con minerales. No rompen lo que construyas.
- **Bases abandonadas** con botín: el Escáner de exploración de Voltaje las encuentra.
- **Bandera** que se tiñe con tintes, huellas en el polvo, logros y escenas de ayuda (tecla W).
- La primera vez que abras un mundo con este mod, Minecraft avisa de que usa «ajustes experimentales»: sale con cualquier mod
  que añade una dimensión. Dale a **¡Sé lo que estoy haciendo!** y no vuelve a salir en ese mundo.
- Para operadores: `/voltaje_espacio meteoritos` empieza una lluvia y `/voltaje_espacio tormenta` una tormenta en Marte;
  `/voltaje_espacio leviatan x y z` hace sonar una baliza sin gastar cristal.

## Voltaje: Cromo (el cuarto mod)

Implantes al estilo cyberpunk: te cambias trozos del cuerpo por otros de metal. Necesita Voltaje y Create. Todo lo suyo está en su propia pestaña del creativo.

- **Cromo:** dos lingotes de acero y un cuarzo en una mezcladora de Create con calor. Prensado sale la placa, y de ahí el chasis de los implantes.
- **Sillón de operaciones:** dos bloques, 500.000 FE dentro y 10.000 por operación. Clic derecho para tumbarte: se abre tu cuerpo con sus catorce huecos. Eliges un implante de tu inventario y los dos brazos robot te lo ponen. Tumbado, además, se llena la batería de tu cuerpo.
- **La batería del cuerpo:** 25.000 FE, y muchos más con la Columna de baterías. Se recarga en el sillón, al lado de un Poste de carga o con el Inyector de energía.
- **Teclas:** K, tu cuerpo (para mirar y apagar implantes). Z, el zoom del Ojo táctico. V, el camuflaje. G, los misiles (mantener y soltar). X, la cámara lenta. N, la furia. H, el hackeo. Se cambian en Opciones > Controles.
- **Armas de los brazos:** funcionan con la mano vacía. El clic izquierdo pega, y el derecho hace lo especial de cada una.
- **Humanidad y ciberpsicosis:** empiezas con 100 y cada implante se lleva un poco (menos cuanto mejor sea su calidad). Por debajo de 50 ves y oyes cosas que no están, por debajo de 25 se te escapan los brazos y por debajo de 8 te dan ataques en los que pierdes el control. El **Inhibidor** lo calma 20 minutos.
- **Calidades:** todos se fabrican comunes. En una mesa de herrería, con un Firmware raro (y luego uno legendario) y una placa de cromo, suben de calidad.
- **La calle:** un Contacto (brújula, chip neural y papel) te guía hasta la clínica clandestina más cercana o hasta la guarida de una banda. Solo salen en terreno nuevo.
  - **Clínica:** un puesto de fideos con un quirófano en el sótano. El cirujano compra piezas y vende implantes, y cada tres días cambia de mercancía.
  - **Bandas:** los Neones (un club) y los Oxidados (un desguace). Se odian entre ellos y te disparan a ti. Cada una tiene un jefe con segundo corazón que suelta implantes.
  - **Ciberpsicópatas:** firma un Contrato y viene uno a por ti. Lo que lleve puesto es tu premio. Si ya tienes cromo, algunas noches vienen solos, o te cruzas con una patrulla.
- **Moto de neón:** dos plazas, 300.000 FE. Con el espacio, turbo, y deja un muro de luz que corta a los monstruos. Se pinta con tintes y se recarga junto a un Poste de carga.
- **Pistola inteligente y Katana de neón:** las balas de la pistola persiguen al blanco. Con el clic derecho, la katana atraviesa a los que tengas delante.
- Los implantes se ven en tu cuerpo en 3D, no ocupan los huecos de la armadura y no se pierden al morir.

| Implante | Hueco | Qué hace (común / raro / legendario) |
|---|---|---|
| Ojo nocturno | Ojo | Visión nocturna. El raro quita la ceguera, y el legendario también la oscuridad del warden |
| Ojo táctico | Ojo | Zoom x4 / x8 / x16, y ves monstruos y cofres a través de las paredes a 24 / 40 / 64 bloques |
| Pulmones sintéticos | Pulmones | Respiras bajo el agua y donde no hay aire, como en la Luna |
| Segundo corazón | Corazón | Si mueres, revives ahí mismo con el 30 / 60 / 100 % de la vida. Se recarga en 10 / 7 / 4 minutos |
| Digestor automático | Estómago | Come solo de tu inventario, empezando por lo peor |
| Nanobots | Sangre | Te curan medio corazón cada 4 / 2,5 / 1,25 segundos |
| Piel blindada | Piel | Armadura +4 / +7 / +10, y te empujan menos |
| Camuflaje óptico | Piel | Invisible 6 / 10 / 15 segundos: los monstruos te pierden de vista |
| Columna de baterías | Columna | 100.000 / 250.000 / 600.000 FE, y se recarga un poco al andar |
| Piernas de resorte | Piernas | Saltas 1 / 2 / 3 bloques más |
| Piernas de titanio | Piernas | Supersalto de 8 / 13 / 20 bloques, no te haces daño al caer y corres por las paredes |
| Cuchillas mantis | Brazos | 9 / 13 / 18 de daño, y cortan también a los de alrededor. Clic derecho: saltas sobre tu presa |
| Brazos de gorila | Brazos | 10 / 15 / 21 de daño. Rompen la piedra sin pico. Clic derecho: agarras a un enemigo y lo lanzas; agachado, golpeas el suelo |
| Látigo de energía | Brazos | 7 / 10 / 14 de daño a todos los que tengas delante, a 5 / 6,5 / 8 bloques. Clic derecho: enganchas a uno y te lo traes |
| Lanzamisiles de antebrazo | Antebrazo | 2 / 4 / 6 misiles que persiguen a sus blancos |
| Acelerador neural | Cabeza | Cámara lenta 4 / 7 / 10 segundos: monstruos, flechas y todo lo que cae van cuatro veces más despacio |
| Módulo berserker | Cabeza | 8 / 12 / 16 segundos de furia: pegas un 50 / 80 / 120 % más, corres más y cada golpe te cura |
| Cubierta de hackeo | Cabeza | A 16 / 24 / 32 bloques: los monstruos se pelean entre ellos, las torretas se apagan y las puertas de hierro se abren |

Para operadores: `/voltaje_cromo poner <quién> <implante> [comun|raro|legendario]`, `quitar`, `energia`, `camuflar`, `humanidad`, `usar <quién> <arma>` y `calle patrulla|psicopata <quién>`.

## Los otros seis mods

Todos necesitan Voltaje y Create, y cada uno tiene su propia pestaña del creativo. La tecla **J** abre las misiones, que te llevan paso a paso por cada uno, y con **W** sobre un objeto se ve su ayuda animada.

- **Voltaje: Jurásico.** Fósiles y ámbar, ADN, incubadora y nueve dinosaurios que crecen, comen, crían y casi todos se montan. Los grandes tiran las vallas que se quedan sin luz.
- **Voltaje: Planeta.** Tornados, terremotos y tsunamis, solo cerca de una Estación de alertas y solo si la enciendes. Y el centro de la Tierra, al que se baja conduciendo una tuneladora: cuevas de cristal, un mar de magma y un jefe.
- **Voltaje: Infección.** Un laboratorio abandonado, una biomasa que se extiende por el terreno natural (nunca por lo que construyes) y todo lo que hace falta para la cura.
- **Voltaje: Feria.** Una montaña rusa que diseñas tramo a tramo, noria, coches de choque y visitantes que pagan. También carreras: grabas un circuito dando una vuelta y corres contra rivales.
- **Voltaje: Cocina.** Diecisiete platos con efectos y un restaurante con clientes, crítico y robots que ayudan.
- **Voltaje: Héroe.** El traje de superhéroe; abajo está todo.
- **Voltaje: Enjambre.** Juegas siendo un alien hecho de nanites; también está abajo.

## Voltaje: Héroe (el décimo mod)

- **Los cuatro trajes:** no ocupan los huecos de la armadura. Su **chapa** se lleva los golpes hasta que se acaba, y entonces el traje salta en pedazos y vuelve roto a tu mochila.

| Traje | Cómo es | Módulos |
|---|---|---|
| Chatarra | Hecho con lo que había por el taller: un lanzallamas en vez de rayos, y vuela a trompicones | 1 |
| Relámpago | El equilibrado: rápido, duro y con rayos en las dos manos | 4 |
| Sombra | El más rápido. Ve a oscuras, y al agacharte te vuelves casi transparente y los monstruos te pierden | 3 |
| Coloso | Enorme: sus puñetazos mandan a cualquiera a volar y rompen la piedra | 4 |

- **Plataforma de montaje:** guarda cuatro trajes, los carga, los arregla con lingotes de acero, los pinta y les pone módulos. Con *Ponérmelo*, los brazos te lo montan pieza a pieza.
- **Vitrina y Brazalete de llamada:** la vitrina enseña un traje. Con el brazalete encima, la **Y** llama al traje que tengas guardado y las piezas vienen volando. La misma tecla te lo quita.
- **Volar:** dos veces espacio. Corriendo hacia delante va a toda velocidad hacia donde mires. Las caídas no hacen daño.
- **Los rayos:** con la mano vacía, el botón derecho. Mantenlo pulsado para cargarlo; a tope, además estalla.
- **Módulos:** Unirrayo (mantener **U**), micromisiles (**I**), centinela (**O**: sales y el traje lucha solo), escudo (agacharse), turbo y nanorreparación. La **M** abre la visera.
- **Central de emergencias:** viene apagada. Encendida, de vez en cuando suena la sirena: un meteorito, un avión en apuros o un atraco, siempre lejos y sin romper nada tuyo. Resolverlas da **fama**, y la fama, regalos.
- **Doctor Cortocircuito:** con 40 de fama se le reta desde la central. Suelta los núcleos inestables que hacen falta para el Coloso.

Para operadores: `/voltaje_heroe traje <quién> <modelo|nada>`, `emergencia <central> <cual>` y `fama <quién> <cuánta>`.

## Voltaje: Enjambre (el undécimo mod)

Al empezar una partida nueva te pregunta **qué quieres ser: humano o alien**. El alien cae del cielo en una cápsula y se forma en el cráter, sin nada. En un mundo ya empezado te conviertes con la **Semilla de nanites** (y con ella vuelves a ser humano). Para que no pregunte: `/gamerule voltajeEnjambreElegir false`.

- **Masa:** no tienes hambre, tienes masa. Es tu vida, tu comida y tu munición: los golpes te la quitan, los ataques la gastan y absorber la da. Con mucha creces y con poca encoges.
- **Absorber:** con la mano vacía, mantén la **R** mirando un bloque. También se come lo que lleves en la mano, lo que haya tirado por el suelo y la energía de una máquina de Voltaje. Lo que guarda cosas dentro no se toca.
- **Materias:** hay 16 (piedra, hierro, cobre, diamante...) y cada bloque u objeto da la suya. Al mirarlo en el inventario pone cuánta. El cuerpo se queda con trocitos de lo que comes.
- **Evolución:** toca la **C**. Hay 25 habilidades: aguantar más, correr, saltar, ver a oscuras, picar más duro, curarte solo... Cada una se paga con materias.
- **La rueda:** mantén la **C** para elegir cuánto devoras de una vez (un bloque, 3x3, una veta, un árbol entero o un túnel) y qué ataque usas.
- **Ataques:** con la mano vacía, el botón derecho. Pinchos que salen del suelo, un tentáculo que agarra y lanza (o te lleva a ti), el brazo martillo y una **nube** que va sola a por un enemigo, se lo come y te trae su masa.
- **Piel adaptable:** en la evolución, haz clic en una materia para cubrirte de ella. Hay 15 pieles: la obsidiana aguanta las explosiones, el slime las caídas, el fuego quema a quien te pega... Con el segundo nivel cambia sola según lo que te ataque.
- **Forma líquida:** agáchate dos veces seguidas. Cabes por media rendija, subes por las paredes y, mejorada, te cuelas por puertas, vallas y rejas.
- **Copiar criaturas:** mantén la **R** mirando a un animal o a un monstruo (también de otros mods) y aprendes a ser como él. Se elige en la rueda: vuelas, trepas o nadas como él, y el botón derecho hace lo suyo (bolas de fuego, teletransporte, explotar...).
- **Segundo núcleo:** guarda masa aparte. Si te destrozan, no mueres: queda el núcleo y el cuerpo se rehace allí mismo.
- **Crías:** sácalas de tu masa (rueda, *Crías*). Te siguen y te defienden, y a cada una le das un trabajo: luchar, minar o recoger. Si no encuentran camino se hacen una nube y pasan por donde sea. Mandándolas adentro recuperas su masa.
- **Nido:** colócalo y haz clic para que sea tuyo. Con energía de Voltaje fabrica masa y te recarga; refina minerales (2 lingotes de cada uno, 3 al final) y admite tubos. En su pantalla lo haces crecer: con el nivel 2 se defiende con pinchos y naces allí si mueres; con el 3 encuentra la otra colmena.
- **Cazadores:** comer mucho llama la atención (el ojo junto a la masa). Cuando se llena caen del cielo con porras, rifles y redes eléctricas. La piel de cobre protege, hecho un charco te escapas de la red, y con la forma de un animal te pierden el rastro. El capitán suelta un módulo que lo borra un día. Para que no vengan: `/gamerule voltajeEnjambreCazadores false`.
- **La otra colmena:** está a cientos de bloques, con su reina en el corazón. Los rayos le duelen el doble. Su núcleo enseña a ser un **titán** de casi seis metros: puñetazo con el botón derecho y pisotón agachado, mientras te dure la masa.
- **La base viva:** el nido extiende un manto por el suelo, y lo que plantas encima queda unido sin cables ni tubos. En su pestaña *Edificios*: extractor de minerales, manantial (agua, lava o petróleo), estómago, fábrica viva (pide algo y hace todos los pasos, también los de Create), hormiguero (filas que llevan cosas; se marcan con la *Feromona*), tentáculo y escupidor para defender, y muros, membranas y puertas vivos que vuelven a crecer si los rompen. La pestaña *Mapa* enseña toda la base.
- **Tu propia reina:** con el núcleo de una reina vencida plantas su trono. Pone mineras, constructoras y soldados, las que tú le digas.
- **Muralla y colmena gigante:** el nido las levanta solo. La muralla pide nivel 2 y tú eliges el radio; la colmena gigante pide nivel 5 y se vive dentro.
- **Guerra de colmenas:** cuando encuentras la otra colmena, empieza a atacar tu nido y a plantar brotes cerca. Si vences a su reina, haz clic derecho en el corazón y es tuya: manda mineral, masa y energía cada minuto. Para que no ataquen: `/gamerule voltajeEnjambreGuerra false`.
- **Base andante:** con nivel 4, *Echar a andar* sube la base entera a seis patas y te lleva encima. Se anda con las teclas de siempre y se pisa con el clic. Agachado y clic derecho, se planta.
- **Cuidado con los rayos:** la electricidad te hace el doble de daño hasta que aprendes *Conductor*.

Para operadores: `/voltaje_enjambre ser <quién> alien|humano|nuevo`, `masa <quién> <cuánta>`, `materia <quién> <cuál|todas> <cuánta>` `habilidad <quién> <cuál|todas> <nivel>`, `reserva <quién> <cuánta>` `criatura <quién> <cuál> [ya]`, `atencion <quién> <0 a 100>`, `cazadores <quién>`, `colmena <dónde>`, `reina <ataque>`, `sabe titan <quién>`, `guerra <quién> ataque|brote`, `conquista <quién> <dónde>` y `base <quién> muralla|cupula|andar|plantar`.

## Qué instalar (una sola vez)
1. **JDK 21**: https://adoptium.net (elige "Temurin 21 LTS").
2. **IntelliJ IDEA Community**: https://www.jetbrains.com/idea/download
3. En IntelliJ, el plugin **Minecraft Development** (Settings → Plugins).

## Abrir y probar el mod
1. Descomprime esta carpeta donde quieras.
2. En IntelliJ: **File → Open** y elige la carpeta `voltaje` (la que tiene `build.gradle`).
3. Espera a que Gradle termine de descargar todo (la primera vez tarda varios minutos).
4. En el panel de Gradle (derecha): **Tasks → mod development → runClient**.
   Se abre Minecraft con tu mod y Create ya cargados.
5. Crea un mundo en creativo, busca el Dínamo en la pestaña "Create: Voltaje",
   ponle un motor creativo de Create con un eje, y mira el dínamo con las gafas del ingeniero.

Para generar el `.jar` y jugarlo en tu Minecraft normal: tarea **build → build**.
El archivo sale en `build/libs/`.

## Dónde está cada cosa
| Archivo | Qué hace |
|---|---|
| `src/main/java/com/voltaje/Voltaje.java` | Clase principal: arranca el mod |
| `src/main/java/com/voltaje/VoltajeBlocks.java` | Registra el bloque y cuánto estrés consume |
| `src/main/java/com/voltaje/dinamo/DinamoBlock.java` | El bloque: por qué cara entra el eje |
| `src/main/java/com/voltaje/dinamo/DinamoBlockEntity.java` | La lógica: genera y reparte la energía |
| `src/main/java/com/voltaje/motor/` | El motor eléctrico: gasta FE y genera rotación |
| `src/main/java/com/voltaje/cable/` | Los cables y cómo reparten la energía |
| `src/main/java/com/voltaje/calentador/` | El calentador eléctrico para las cubetas |
| `src/main/java/com/voltaje/bateria/`, `medidor/`, `horno/`, `tesla/` | El resto de máquinas |
| `src/main/java/com/voltaje/ponder/` | Las escenas de ayuda (Ponder) |
| `src/main/java/com/voltaje/VoltajeConfig.java` | Las opciones del archivo de configuración |
| `src/main/resources/assets/voltaje/ponder/` | Las estructuras que salen en las escenas |
| `src/main/java/com/voltaje/client/EjeGiratorioRenderer.java` | Dibuja el eje girando dentro de los bloques |
| `src/main/resources/assets/voltaje/` | Modelos, texturas e idiomas |
| `src/main/resources/data/voltaje/` | Receta y lo que suelta al romperlo |
| `gradle.properties` | Versiones de Minecraft, NeoForge y Create |

Para cambiar el equilibrio del mod no hace falta tocar código: usa el archivo de configuración
(los valores por defecto están en `VoltajeConfig.java`).

## Cable de cobre
- Se conecta solo a otros cables y a cualquier bloque con energía FE (de este mod o de otros).
- No guarda energía: lo que mete un generador se reparte al momento, a partes iguales,
  entre todas las máquinas conectadas a la red. Pasa hasta 10.000 FE/t por cada entrada.
- Receta: 3 lingotes de cobre en el centro y 6 algas secas arriba y abajo → 6 cables.

## Calentador eléctrico
- Ponlo debajo de una **cubeta (basin)** de Create y la calienta como un quemador de blaze,
  para las recetas de mezclar y prensar que necesitan calor.
- Clic derecho con la mano vacía cambia el modo:
  **calentado** (30 FE/t) o **supercalentado** (120 FE/t, como el pastel de blaze).
- Se apaga si le falta energía, y para volver a encenderse espera a tener un segundo de reserva.
- No calienta calderas de motores de vapor (sería energía infinita con un dínamo).
- Receta: 3 lingotes de cobre arriba, redstone + quemador de blaze vacío + redstone en medio,
  3 aleaciones de andesita abajo.

## Batería
- Guarda hasta 1.000.000 FE. Entra por cualquier cara y sale por la del borne de cobre.
- Al colocarla, el borne (la salida) apunta hacia donde miras. Agachado puede apuntar arriba o abajo,
  y con la llave inglesa de Create se gira después. Las gafas dicen hacia dónde sale.
- La barra verde del lateral enseña lo llena que está. Al romperla conserva su energía.
- Receta: hierro en las esquinas, cobre en los lados y un bloque de redstone en el centro.

## Medidor de energía
- Va en medio de un cable. Colócalo mirando hacia donde va la energía: entra por detrás y sale por la flecha.
  Agachado puede apuntar arriba o abajo, y se gira con la llave inglesa de Create. Las gafas dicen por dónde entra y sale.
- No necesita palanca ni redstone para funcionar.
- La aguja y las gafas muestran los FE/t que pasan. Un comparador pegado da más señal cuanta más energía pasa
  (15 a partir de 1.000 FE/t, configurable).
- Receta: un tubo de electrones arriba, y debajo cable + casing de andesita + cable.

## Horno eléctrico
- Funde lo mismo que un horno normal, gastando 20 FE/t y el doble de rápido. No tiene pantalla:
  clic derecho con un objeto para meterlo, con la mano vacía para sacar lo fundido (y la experiencia).
- Tolvas, embudos y brazos de Create: meten por arriba y los lados, sacan por abajo.
- Receta: un horno rodeado de 7 lingotes de cobre y una redstone abajo en el centro.

## Bobina Tesla
- Cada segundo lanza un rayo (2.000 FE, 3 corazones de daño) al monstruo más cercano a 8 bloques.
- Carga los objetos eléctricos de otros mods que lleven los jugadores cercanos.
- Con una señal de redstone se apaga.
- Receta: pararrayos arriba, bloque de cobre + tubo de electrones + bloque de cobre en medio,
  hierro + casing de andesita + hierro abajo.

## Pantallas
El horno, la trituradora, la batería y la bobina Tesla tienen pantalla (clic derecho), con barra de energía.
La batería y la bobina tienen un hueco para cargar objetos eléctricos (batería portátil, taladro...).
La llave inglesa de Create sigue sirviendo para girar los bloques en vez de abrir la pantalla.

## Panel solar
- Genera 20 FE/t de día, si no llueve y ve el cielo. Suelta la energía por abajo y los lados.

## Lámpara eléctrica
- Da luz (nivel 15) mientras le llegue energía. Gasta 2 FE/t.

## Electroimán
- Con energía (10 FE/t) atrae hacia él a los animales y monstruos que haya a 6 bloques: para juntar animales en un
  corral o llevar monstruos al matadero. Clic derecho cambia a quién atrae (todos, solo animales o solo monstruos).
  No afecta a jugadores ni mascotas. Con redstone se apaga. (Para recoger objetos está la aspiradora).

## Trituradora eléctrica
- Hace las recetas de las ruedas trituradoras de Create (y si no hay, las de la piedra de molino)
  en un solo bloque, con 40 FE/t. Tiene 9 huecos de salida. Embudos y tolvas: entran por arriba
  y los lados, salen por abajo.

## Batería portátil
- Guarda 200.000 FE. Clic derecho la activa y entonces recarga poco a poco las herramientas
  eléctricas de tu inventario. Se carga en la batería, en la bobina Tesla o estando cerca de una bobina.

## Taladro eléctrico
- Pico y pala a la vez, 1,5 veces más rápido que uno de diamante. Gasta 50 FE por bloque
  en vez de desgastarse. Sin energía mina como con la mano.

## Piezas con máquinas de Create
- **Bobina de cobre**: 3 láminas de cobre en una cubeta con prensa (compactar).
- **Circuito eléctrico**: montaje secuencial sobre una lámina de latón, 2 vueltas de:
  desplegador con redstone → desplegador con pepita de cobre → prensa.
- Casi todas las máquinas llevan bobinas y circuitos en su receta.
- La **bobina Tesla** se hace en la mesa de crafteo mecánica de Create.

## Generador de combustión
- Quema lo mismo que un horno (carbón, madera, cubos de lava...) y da 40 FE/t mientras arde.
  Tiene pantalla con un hueco para el combustible. Suelta la energía por todas las caras menos la de delante.

## Cables de oro y superconductores
- Oro: 50.000 FE/t por entrada. Receta: una lámina de oro rodeada de 8 cables de cobre → 8.
- Superconductor: 1.000.000 FE/t. En la mezcladora de Create: 4 cables de oro + cuarzo rosa pulido + hielo azul → 4.
- Todos los cables se unen entre sí. Cuenta el límite del cable por el que entra la energía.

## Antenas (energía sin cables)
- Emisora (luz roja): recibe energía. Receptora (luz verde): la suelta por todas sus caras.
- Clic derecho: cambiar de canal (1 a 16). Agachado + clic derecho: emisora o receptora.
- Una emisora reparte (hasta 5.000 FE/t) entre las receptoras de su canal a menos de 256 bloques.

## Cargador
- Pon una herramienta eléctrica en su hueco y se carga a 2.000 FE/t con la energía que le llegue.

## Batería creativa
- Energía infinita para probar cosas en creativo. Lo que se le mete desaparece.

## Motor eléctrico potente
- El hermano mayor del motor: 32 SU por RPM (4 veces más fuerza) y gasta 6 FE/t por cada RPM.
- La velocidad se elige en sus laterales, igual que en el motor normal.

## Bomba eléctrica
- Mueve fluidos por las tuberías de Create igual que una bomba mecánica a 128 RPM, pero sin rotación.
- Gasta 60 FE/t. Empuja hacia la cara de la flecha. Con redstone se para.

## Pararrayos eléctrico
- Ponle un pararrayos normal encima: cada rayo le da 500.000 FE (guarda hasta 2.000.000).
- En las tormentas, si ve el cielo, atrae rayos él solo de vez en cuando. Suelta la energía por abajo y los lados.

## Generador geotérmico
- Genera energía con la lava que lo toca: 15 FE/t por cada fuente pegada. La lava que corre y el magma dan menos.

## Valla eléctrica
- Se une como una valla normal y la energía pasa de un tramo a otro. Con energía da descargas a los monstruos
  que la tocan (200 FE cada una). A los jugadores no les hace daño, salvo que lo cambies en la configuración.

## Jetpack eléctrico
- Póntelo en el pecho y vuela como en creativo mientras tenga carga (25 FE/t volando, guarda 400.000 FE).
- Se recarga en el Cargador, con la bobina Tesla o con la batería portátil. No te haces daño al caer con él puesto.
- Se ve en 3D en la espalda (depósitos, toberas y correas). Mientras lo llevas puesto la capa se esconde, como con las élitros.

## Motosierra eléctrica
- Hacha eléctrica que tala el árbol entero de un golpe. Agáchate para cortar un solo tronco. Gasta 50 FE por bloque.

## Granjas (v0.9)
Todas trabajan en un cuadrado de 9x9 a su alrededor, se paran con redstone y meten lo que consiguen en el
cofre o inventario que tengan pegado (o lo guardan dentro; clic derecho para ver su pantalla).
- **Cosechadora eléctrica**: recoge los cultivos maduros y los vuelve a plantar. Trigo, zanahorias, patatas,
  remolacha, verrugas, cacao, bayas, calabazas, sandías, caña, cactus y bambú. 100 FE por planta.
- **Acelerador de cultivos**: hace crecer mucho más rápido cultivos, brotes, caña, cactus y verrugas. 40 FE/t.
- **Criadora de animales**: métele la comida (trigo, zanahorias, semillas...) y da de comer a parejas para que
  críen. 200 FE por animal. Se para sola si ya hay 16 animales o más.
- **Esquiladora y ordeñadora**: esquila ovejas, ordeña vacas si le metes cubos vacíos y recoge lana y huevos
  del suelo. 150 FE cada vez.
- **Taladora automática**: planta los brotes que le metas (uno cada 3 bloques, a su altura) y tala los árboles
  enteros cuando crecen. 40 FE por bloque.

## Excavadora eléctrica
- Cava todo lo que tiene debajo en 9x9, capa a capa, hasta abajo del todo. Se salta líquidos, roca madre y
  bloques con inventario. 200 FE por bloque. Lo que saca va al inventario pegado.

## Tubos de objetos
- Llevan objetos de un inventario a otro. La cara con el aro azul **saca** del inventario pegado y las demás
  caras que tocan un inventario **meten** en él. Si colocas el tubo haciendo clic en un cofre, esa cara ya
  sale puesta en sacar.
- Clic derecho con la mano vacía abre la pantalla de caras: cada clic en una cara la cambia entre meter, sacar
  o nada (clic derecho, al revés). Entre dos tubos, el clic corta o vuelve a unir la conexión.
- Los tramos rectos se ven lisos; la caja de unión solo sale en cruces, giros y finales.
- Tres niveles: cobre (8 objetos por segundo), oro (32 cada medio segundo) y superrápido (64 cada 2 ticks).
- **Tubo con filtro**: solo deja pasar lo que diga el filtro de Create que le pongas. Ponlo pegado al inventario
  de donde sacas o al de destino (clic derecho para abrirlo;
  agachado + clic derecho para las caras).

## Antena de objetos
- La antena emisora saca los objetos del cofre que tenga pegado (o le llegan por un tubo, tolva o embudo) y
  aparecen en las receptoras del mismo canal, que los meten en el inventario pegado. Sin límite de distancia
  (en la misma dimensión), 10 FE por objeto.
- Clic derecho: canal. Agachado + clic derecho: emisora o receptora.

## Molino de viento
- Genera energía con el viento: nada por debajo de Y=64 y el máximo (60 FE/t) desde Y=160. Necesita aire
  alrededor y con lluvia o tormenta genera más. Las aspas salen por delante; la energía, por las demás caras.

## Cargador de chunks (v0.10)
- Mantiene cargados los chunks de su alrededor aunque no haya nadie cerca, así las granjas y máquinas siguen
  funcionando. Clic derecho con la mano vacía: tamaño (solo su chunk, 3x3 o 5x5).
- Gasta 10 FE/t por chunk (5x5 = 250 FE/t). Sin energía o con una señal de redstone se apaga.

## Enriquecedora de minerales
- Lava los minerales: cada bloque de mineral da **3 lingotes** y cada mineral en bruto da **2**. Los lingotes
  van al inventario pegado. 60 FE/t.

## Litio y batería de litio
- El **mineral de litio** sale bajo tierra (Y -48 a 48), también en pizarra profunda. Da litio en bruto, que se
  funde en lingotes (o 3 lingotes por bloque con la enriquecedora).
- **Batería de litio**: 10.000.000 FE y hasta 100.000 FE/t. Funciona igual que la batería normal.

## Armadura eléctrica y lanzarrayos
- **Casco**: visión nocturna. **Pantalones**: corres más y subes bloques sin saltar. **Botas**: sin daño de
  caída (500 FE por punto de daño evitado). Se cargan en el Cargador o con el cargador inalámbrico.
- **Lanzarrayos**: clic derecho dispara un rayo a lo que apuntes (24 bloques, 5 corazones). 1.000 FE por disparo.

## Cargador inalámbrico
- Carga las cosas eléctricas que llevan encima los jugadores a 16 bloques o menos (hasta 1.000 FE/t cada una).

## Autocrafteo eléctrico
- Pon la receta en la cuadrícula de la izquierda de su pantalla (uno de cada, no se gastan) y los ingredientes
  a la derecha (a mano, con tubos o embudos). Fabrica cada medio segundo; el resultado va al inventario pegado.
  200 FE por crafteo.

## Almacén eléctrico
- Guarda 64 objetos distintos con 32.768 de cada uno. Pantalla con **buscador**: clic coge un montón, clic
  derecho coge uno, mayúsculas + clic lo manda al inventario. Los tubos meten y sacan. Al romperlo se lo lleva
  todo dentro. Necesita 5 FE/t.

## Matadero de monstruos
- Golpea a los monstruos que tiene encima (5x5) como si fuera un jugador: sueltan todo y dan experiencia. Recoge
  lo que sueltan y guarda la experiencia (clic derecho para cogerla). 300 FE por golpe.

## Hidrógeno
- El **electrolizador** convierte agua en hidrógeno (100 FE/t). El agua entra por tuberías de Create o la coge
  de una fuente de agua pegada. El hidrógeno sale solo a lo que tenga al lado.
- El **generador de hidrógeno** lo quema y da 120 FE/t. Sirve para guardar energía en tanques y llevarla lejos.

## Teletransportador
- Clic derecho: viajar al siguiente teletransportador del mismo canal. Agachado + clic derecho: canal (16).
- 5.000 FE + 20 FE por bloque. A otra dimensión, 100.000 FE.

## Mejoras para las máquinas (v0.11)
Clic derecho con una mejora en una máquina para ponerla (hasta 4 de cada tipo); al romper la máquina se recuperan.
- **Velocidad**: la máquina trabaja una vez más por tick.
- **Área**: amplía la zona de trabajo (granjas, excavadora, matadero, cargador inalámbrico, escudo).
- **Eficiencia**: un 20% menos de energía por mejora (como mucho un 90%).

## Ascensor
Un ascensor de verdad hecho con el pegamento de Create:
1. **Raíl de ascensor** por la pared, de abajo arriba.
2. **Motor de ascensor** delante del raíl, y la cabina alrededor, pegada al motor con **Pegamento de Create**.
3. Un **Sensor de piso** al lado del raíl en cada piso, a la altura a la que debe parar el motor. Un botón o señal de
   redstone en el sensor (o clic derecho) llama al ascensor; mientras está en ese piso el sensor da señal (para puertas).
4. **Botonera** dentro de la cabina: clic derecho sube un piso, agachado baja uno (también en marcha).

Cada viaje gasta 500 FE + 50 FE por bloque; el motor se carga por cable mientras está parado.

## Reactor de fusión
Cubo hueco de 3x3x3 de **Carcasa del reactor** (o **Cristal del reactor**) con el **Controlador** en el centro de una
cara, mirando hacia fuera, y el centro vacío. Se enciende con 1.000.000 FE guardados (le llegan por cable a la carcasa) y
luego quema 20 mB/t de hidrógeno dando 4.000 FE/t por todos sus lados. Sin hidrógeno o con redstone se apaga.
El hidrógeno entra con tuberías de Create (y una bomba) por cualquier bloque de carcasa, cristal o el controlador.
Para encenderse necesita al menos 400 mB dentro.
Desde la v0.14, al montarse bien todos sus bloques cambian de textura y se ve como una sola máquina grande.

## Invernadero eléctrico
Semillas, brotes o plantas en sus 3 huecos: sin gastarlas, cada 30 segundos da la cosecha. 40 FE/t.

## Reciclador y chatarra
Se come cualquier objeto y a veces da **Chatarra** (50%). 9 de chatarra = **Caja de chatarra**: clic derecho para
abrirla y sacar un material al azar.

## Escudo de energía
No deja que aparezcan monstruos a 16 bloques y echa a los que entran. 50 FE/t encendido.

## Terminal de energía
Pegado a un cable: clic derecho enseña las baterías de esa red, lo que entra y sale y cuánto falta para llenarse o vaciarse.

## Espada eléctrica, radar de minerales e imán de bolsillo
- **Espada eléctrica**: con carga, +5 de daño y la descarga salta a los monstruos cercanos (100 FE por golpe).
- **Radar de minerales**: clic derecho marca las menas a 16 bloques durante 10 segundos, a través de la piedra (500 FE).
- **Imán de bolsillo**: clic derecho para encenderlo; atrae objetos y experiencia a 8 bloques (5 FE por objeto).

## Acero y Horno de arco (v0.12)
El **Horno de arco** junta un lingote de hierro (hueco de arriba) y un carbón o carbón vegetal (hueco de abajo) y da un
**Lingote de acero** en 10 segundos (80 FE/t). Con 9 lingotes se hace un **Bloque de acero**. El acero se usa en las
máquinas más avanzadas.

## Relé y disyuntor
Van en medio de un cable: la energía entra por detrás y sale por delante.
- **Relé**: solo deja pasar la energía mientras le llega una señal de redstone.
- **Disyuntor**: deja pasar hasta un límite (clic derecho para cambiarlo, de 100 a 1.000.000 FE/t). Si se le pide más
  durante 2 segundos, salta y corta; clic derecho para rearmarlo.

## Torreta láser
Dispara a los monstruos que ve a 16 bloques (400 FE y 3 corazones por disparo). No ataca a jugadores ni animales.
Las paredes la tapan y la redstone la apaga.

## Congelador
Con agua (una fuente pegada o tuberías de Create) hace hielo. Lo que pongas en su hueco lo congela más: hielo →
compacto → azul, cubo de agua → nieve en polvo, bola de nieve → bloque de nieve, cubo de lava → obsidiana. 30 FE/t.

## Replicador
Copia el objeto del hueco de muestra sin gastarlo: 500.000 FE por copia normal, x4 los poco comunes, x10 los raros y
x40 los épicos. Las copias salen limpias (sin encantamientos ni contenido) y lo creativo no se puede copiar.

## Drones de transporte
Pon una **Plataforma de drones** emisora (luz roja) junto a un cofre y otra receptora (luz verde) donde quieras recibir.
Clic derecho cambia el canal (1 a 16) y agachado + clic derecho cambia entre emisora y receptora. La emisora suelta su
dron solo: lleva un montón de objetos a la receptora del mismo canal (hasta 256 bloques) y vuelve. El objeto **Dron**
es la pieza para fabricar la plataforma.
Cada viaje cuesta 200 FE + 10 FE por bloque.

## Multiherramienta y gancho eléctrico
- **Multiherramienta**: pico, hacha, pala y azada en una (50 FE por bloque). Agachado + clic derecho al aire activa el
  modo 3x3. Clic derecho en un bloque descorteza, ara o hace caminos.
- **Gancho eléctrico**: mantén clic derecho apuntando a un bloque a menos de 32 bloques y te lleva hasta allí
  (20 FE/t). No te haces daño de caída al soltar.

## Tubos de neón
16 colores. Se encienden con energía (1 FE/t) y se la pasan unos a otros, así que un letrero entero va con un solo
cable. Un tubo se puede teñir en la mesa de trabajo.

## Torres de alta tensión (v0.13)
- La **Torre de alta tensión** lleva energía por el aire con cables que cuelgan. Con la **Bobina de cable**: clic
  derecho en una torre y luego en otra (hasta 32 bloques, 6 cables por torre, se gasta una bobina por cable).
- Lo que entra en una torre (por un cable, una batería...) sale por todas las demás torres de la línea, hacia lo que
  tengan pegado. Pasan hasta 100.000 FE/t.
- La **Celosía de acero** es el poste para subirlas; también conduce la energía como un cable.
- Agachado + clic derecho con la mano vacía en una torre quita sus cables (te devuelve las bobinas).

## Turbina hidráulica
Genera energía con el agua que se mueve a su lado: 8 FE/t por cada lado con agua corriendo y 24 FE/t con agua cayendo
(una cascada). Las fuentes quietas no cuentan.

## Patinete eléctrico
Clic derecho en el suelo para ponerlo y otra vez para subirte. W/S acelera y frena y giras con el ratón. Agachado +
clic derecho (o pegarle) lo recoge con la carga que tenga. Se carga en el Cargador o con el cargador inalámbrico.

## Robot ayudante
Te sigue, pelea contra los monstruos (menos los creepers) y recoge los objetos del suelo (guarda 18 huecos).
Clic derecho: quieto o seguir. Agachado + clic derecho: te da lo que ha recogido. Se recarga solo encima o al lado de
una batería, o dándole un objeto con energía. Agachado + golpe lo recoge.

## Mesa de encantar eléctrica
Elige el encantamiento exacto: pon el objeto (o un libro) y lapislázuli, elige con las flechas el encantamiento y el
nivel, y pulsa **Encantar**. Cuesta 60.000 FE y un lapislázuli por nivel, sin gastar experiencia.

## Clonadora de monstruos
Con la **Jaula de captura** haz clic derecho en un bicho para guardarlo (clic derecho en el suelo lo suelta). Mete la
jaula llena en la Clonadora y crea una copia cada 20 segundos (40.000 FE). Para cuando hay 6 iguales cerca.

## Controlador del clima
Clic derecho elige: despejar, lluvia, tormenta, hacer de día o hacer de noche. Agachado + clic derecho (o una señal de
redstone) lo hace. El tiempo cuesta 500.000 FE y la hora 1.000.000 FE.

## Alarma
- **Sensor de movimiento**: da señal de redstone cuando algo se mueve delante (hasta 6 bloques). Clic derecho cambia
  lo que detecta: todo, jugadores, monstruos o animales.
- **Sirena**: suena y se ilumina mientras le llega redstone (5 FE/t).
- **Puerta automática**: se abre sola cuando te acercas y se cierra al irte. También con redstone.

## Granja solar
- **Panel solar avanzado**: 80 FE/t a pleno sol.
- **Panel solar gigante**: 3x3 bloques, 300 FE/t. Necesita los 8 bloques de alrededor libres. La energía sale por
  debajo del poste del centro.

## Biocombustible
El **Fermentador** convierte lo que se puede compostar en Biocombustible (hasta 200 mB por objeto) y lo saca al bloque
de al lado o por tuberías de Create. El **Generador de biocombustible** lo quema: 2 mB por tick dan 120 FE/t.

## Multibloques con textura unida (v0.14)
Cuando un multibloque se monta bien (reactor, batería gigante, fundición y presa), cada bloque cambia de textura según
el sitio que ocupa: el marco solo sale por los bordes de fuera y sin juntas entre bloques, así que se ve como una sola
máquina grande. Si se rompe, vuelven a su aspecto normal.

## Batería gigante
Caja hueca de 3x3x3 hasta 9x9x9 con paredes de **Carcasa**, **Cristal** y **Puertos de batería gigante**, y el
**Controlador** en una pared mirando hacia fuera. Dentro van **Celdas de batería** (4.000.000 FE cada una) o **Celdas
de antimateria** (64.000.000 FE). La energía entra y sale por los puertos (clic derecho: meter o sacar, hasta
1.000.000 FE/t). La pantalla del controlador enseña la carga y, si lo rompes, guarda la energía.

## Torre solar
El **Receptor solar** va en alto. Los **Heliostatos** de alrededor (hasta 16 bloques, más bajos) giran sus espejos para
mandarle la luz del sol: 40 FE/t por espejo, hasta 64 espejos. Necesitan ver el cielo y el receptor, de día y sin lluvia.

## Aerogenerador
Al menos 8 **Mástiles** apilados y la **Góndola** arriba. Las aspas miden 6 bloques y necesitan sitio libre delante.
Da hasta 600 FE/t a la altura 160 (menos cuanto más bajo) y más con lluvia o tormenta. El mástil hace de cable.

## Presa
Muro plano de 3x3 hasta 15x15 de **Muro de presa** con al menos una **Compuerta** y el **Controlador** dentro del muro,
mirando hacia donde sale el agua. Cada compuerta con agua quieta detrás y sitio libre delante da 10 FE/t por cada bloque
de agua que tenga detrás hacia arriba. La energía sale por delante del controlador.

## Fundición industrial y mesa de colada
Cubo hueco de 3x3x3 de **Carcasa de fundición** con el **Controlador** en el centro de una cara. Funde minerales (dan el
doble), metal en bruto, lingotes, pepitas y bloques de hierro, oro, cobre, zinc, acero y latón (200 FE/t). Cobre y zinc
se mezclan en latón, y hierro con carbón da acero. El metal cae a la **Mesa de colada** que toque la fundición, que lo
enfría en lingotes y los suelta al cofre de debajo. El metal también se puede sacar con tuberías de Create.

## Acelerador de partículas
Anillo cerrado y plano de **Imanes del acelerador** (16 a 256 bloques) que pase por el **Inyector**. Con 4.000 FE/t
hace **Antimateria**: cuanto más grande el anillo, más rápido. Sale a un cofre pegado o con clic derecho.

## Bobina Tesla gigante
**Base**, 3 o más **Espiras Tesla** encima y el **Toroide** arriba. Alcance 8 bloques + 4 por espira. Lanza rayos a los
monstruos (2.000 FE por rayo) y carga los objetos con energía de los jugadores. Con redstone se apaga.

## Cúpula de fuerza
El **Generador de cúpula** crea una cúpula azul que echa a los monstruos y para flechas y bolas de fuego. Radio 8, y 2
más por cada **Amplificador** pegado alrededor (hasta 8). Gasta 10 FE/t por bloque de radio.

## Petróleo
- **Bomba de petróleo**: saca petróleo del suelo (40 FE/t, hasta 20 mB/t). Cada chunk tiene una cantidad y algunos
  ninguna: clic derecho para verla.
- **Torre de destilación**: la base con 2 a 6 **Secciones** encima. Cada sección destila 5 mB/t: sale **Gasolina** y,
  cada 1.000 mB, un **Plástico**.
- **Generador de gasolina**: 2 mB por tick dan 300 FE/t.

## Proyector de planos
Dibuja delante un holograma del multibloque que elijas (clic derecho cambia de plano, agachado lo apaga). Lo que falta
sale en azul y en rojo si algo estorba.

## Uranio y radiación (v0.15)
El **Mineral de uranio** sale en vetas pequeñas de Y -64 a 24 (pico de hierro). Se funde en **Lingotes de uranio**. El
uranio, las barras de combustible encendidas y los **Residuos nucleares** son radiactivos: estar cerca o llevarlos
encima hace daño. El **Contador Geiger** suena más rápido cuanto más radiación hay (clic derecho dice el nivel) y cada
pieza del **Traje antirradiación** quita un 25 %: con las 4 piezas no pasa nada.

## Reactor de fisión
Caja hueca de 3x3x3 hasta 7x7x7 de **Carcasa del reactor de fisión** (o **Cristal plomado**) con el **Controlador** en
una pared mirando hacia fuera. Dentro van **Barras de combustible** y **Barras de control**. Cada barra de combustible da
300 FE/t y un 50 % más por cada barra pegada, pero calienta: hay que meterle agua por tuberías (o cubos en el
controlador). A 700 °C suena la alarma y a 1000 °C se funde, explota y deja residuos. Con redstone en el controlador
bajan las barras de control (15 = parado; cada una frena 4 barras). Cada lingote dura 20.000 ticks de barra y deja un
residuo, que se saca por la carcasa.

## Cohete y satélite
La **Plataforma de lanzamiento** va en el centro de 8 **Suelos de plataforma**. Clic derecho con un **Cohete** y luego con
un **Satélite solar**, 4.000 mB de gasolina por tuberías y despega con la mano vacía o con redstone (cuenta atrás de 10
segundos). En órbita, cada satélite manda 1.500 FE/t, de día y de noche, a una **Antena de satélite** que vea el cielo.

## Coche eléctrico
Dos plazas: W/S para acelerar y frenar, A/D para girar, faros de noche. Agachado + clic derecho abre el maletero (27
huecos); si le pegas sin nadie dentro lo recoges con todo dentro. Se carga cerca (3 bloques) de un **Poste de carga**,
que también carga patinetes.

## Impresora 3D y superordenador
- **Impresora 3D**: hace piezas de Create (ruedas dentadas, ejes, tubos, mecanismos de precisión...) con Plástico y
  60 FE/t. La pieza se elige con los botones < y > de su pantalla.
- **Superordenador minero**: gasta 4.000 FE/t y da una esmeralda por cada 2.000.000 FE.

## Herramientas nuevas
- **Varita de construcción**: clic derecho en un bloque pone copias de él (de tu inventario, 50 FE cada una). Modos con
  agachado + clic derecho: superficie, 3x3, 5x5 y línea de 8. Enseña dónde los pondrá antes de hacerlo.
- **Cañón de riel**: mantén clic derecho para cargarlo y suelta para disparar. Atraviesa hasta 5 bichos (5.000 FE y una
  pepita de hierro por disparo).

## Controlador lógico
Mira el bloque que tiene detrás (energía, objetos, fluido, redstone o si es de día) y da redstone por delante según
hasta 4 reglas que pones en su pantalla, por ejemplo "si Energía < 20 %, da 15".

## Sonidos propios
Las máquinas suenan: zumbido del motor y de las baterías, chispazos de las bobinas Tesla, el rugido del reactor, la
refinería, la cuenta atrás y el despegue del cohete, el coche, la impresora, el superordenador y más.

## Logros
El mod tiene su propia pestaña de logros (tecla L), desde el primer cable hasta el reactor o el replicador.

## Mochila eléctrica (v0.16)
- **Mochila eléctrica** (27 huecos) y **Mochila grande** (54). Clic derecho o la tecla **B** la abren (la tecla se puede
  cambiar en Controles).
- Agachado + clic derecho cambia lo que recoge sola del suelo: nada, solo lo que ya lleva dentro, o todo. Cada montón
  que recoge gasta 5 FE (se carga en el cargador como las demás herramientas).

## Red de almacenamiento
- La **Terminal de almacenamiento** junta en una sola pantalla todo lo que hay en los cofres, barriles y almacenes que
  toca, y en los que llegan por tubos de objetos (por lejos que estén).
- Buscador, orden por cantidad o por nombre, clic izquierdo coge un montón, clic derecho uno, mayúsculas lo manda a tu
  inventario. Abajo tiene una mesa de crafteo que vuelve a coger los ingredientes de la red cada vez que fabricas.
- **Mando inalámbrico**: clic derecho en la terminal para vincularlo y luego ábrela desde cualquier sitio (250 FE).

## Máquinas útiles
- **Reparador eléctrico**: arregla herramientas, armas y armaduras con solo energía (40 FE por punto).
- **Banco de experiencia**: guarda tus niveles (botones de guardar y sacar), hace botellas de experiencia con botellas
  vacías y guarda los puntos aunque lo rompas. El matadero y la aspiradora le pasan la experiencia si está pegado.
- **Aspiradora**: recoge lo que hay en el suelo a 6 bloques y lo pasa al cofre de al lado. En su hueco de filtro puedes
  poner un objeto o un filtro de Create. Las mejoras de área le dan más alcance.
- **Generador de bloques**: hace roca, piedra, pizarra profunda, andesita, granito, diorita, toba, calcita, basalto,
  piedra negra, netherrack, caliza, escoria y obsidiana con solo energía. Se elige con < y >.
- **Inhibidor de explosiones**: con energía, las explosiones (creepers, TNT, ghasts...) no rompen bloques a 16 bloques
  de él. Gasta 5 FE/t y 2.000 FE por explosión. Con redstone se apaga.
- **Alquimista eléctrico**: hace pociones de 3 en 3 sin soporte ni polvo de blaze. Arriba van hasta 4 ingredientes (se
  echan en orden), abajo las botellas; llena las vacías con el agua de su depósito (tuberías o una fuente al lado).

## Más utilidades (v0.17)
- **Pescador automático**: pesca solo con energía si tiene agua alrededor (5x5, a su altura o debajo). Con una caña en su
  hueco usa sus encantamientos; con 16 bloques de agua o más también saca tesoros.
- **Desencantador**: pasa los encantamientos de un objeto a libros normales, de uno en uno, y deja el objeto limpio.
- **Comerciante automático**: comercia sin parar con un aldeano metido en una jaula de captura. Eliges el trato con las
  flechas, el pago va a la izquierda (o por tubos) y lo comprado sale al cofre de al lado.
- **Fabricar desde la terminal**: el botón *Fabricar* de la terminal enseña todo lo que se puede hacer. Eliges la cantidad
  (x1 a x64) y fabrica también las piezas intermedias con lo que hay en la red. 20 FE por crafteo.
- **Importador y Exportador de la red**: el importador vacía en la red el inventario al que mira (o solo las muestras que
  le pongas); el exportador mantiene en ese inventario una cantidad de cada muestra. Se unen pegados a la terminal o por tubos.
- **Tableta**: agachado + clic derecho en máquinas, baterías o terminales para añadirlas (hasta 24). Luego ves su
  energía y si trabajan desde cualquier sitio, y abres las terminales a distancia.
- **Caja fuerte** (un cofre doble) y **Puerta con código**: solo las abre su dueño o quien sepa el código (agachado +
  clic derecho para ponerlo). Nadie más las puede romper.
- **Mesa holográfica**: proyecta una maqueta de los alrededores con los bloques de verdad, los puntos cardinales y todos
  los que andan por allí (jugadores en azul, monstruos en rojo, aldeanos en verde, animales en amarillo). Clic derecho
  cambia a *Subsuelo* (cuevas, lava, agua y minerales, con la cuenta de cada uno); agachado + clic derecho acerca o aleja.
- **Iluminador**: pone las antorchas o faroles que le metas en los sitios oscuros donde podrían salir monstruos (16 bloques).
- **Módulo comedero**: se instala en el casco eléctrico y te da de comer solo, cogiendo la comida de tus mochilas.

## Más cosas útiles (v0.18)
- **Yunque eléctrico**: pone libros encantados en tus objetos sin gastar experiencia y sin el "¡Demasiado caro!".
- **Apicultor**: vacía las colmenas llenas de alrededor sin enfadar a las abejas (miel con frascos, panales sin ellos).
- **Hormigonera**: cemento en polvo -> hormigón, con agua de una fuente pegada o por tuberías.
- **Compactador**: 9 lingotes -> 1 bloque (y al revés con el botón *Modo*). Solo recetas que se pueden deshacer.
- **Cultivador de amatista**: hace crecer muy rápido las geodas y recoge los racimos solo.
- **Cristal inteligente**: se vuelve opaco con redstone o con clic derecho; todos los que se tocan cambian a la vez.
- **Baliza de regreso**: agachado + clic derecho guarda un punto; mantén clic derecho 2 s para volver, incluso desde
  otra dimensión.
- **Módulo minimapa**: se instala en el casco eléctrico y enseña un minimapa en la esquina con tus coordenadas.
- **Propulsor para élitros**: volando, mantén clic derecho para impulsarte con energía en vez de cohetes.
- **Bomba de mano**: se traga un lago entero de agua o lava; agachado + clic derecho lo pone o lo vacía en un tanque.

## Máquinas de Create con energía y más (v0.19)
- **Ventilador eléctrico**: lava, ahuma, funde o embruja como el ventilador de Create según el bloque que tenga pegado
  (agua, fuego, lava o fuego de almas), sin rotación.
- **Prensa eléctrica** y **Mezcladora eléctrica**: las recetas de la prensa y la mezcladora de Create con energía. La
  mezcladora no necesita quemador: las recetas calentadas gastan más energía.
- **Rompedor de bloques** y **Colocador de bloques**: rompen o ponen el bloque que tienen delante (el rompedor usa la
  herramienta de su hueco, con su fortuna o toque de seda).
- **Papelera eléctrica**: destruye lo que le llega (o solo lo del filtro).
- **Localizador en la terminal**: clic con la rueda en un objeto de la terminal y se marcan en el mundo los cofres donde está.
- **Pechera eléctrica**: escudo de energía que para el 80 % del daño. Completa la armadura eléctrica.
- **Módulos del taladro** (también para la multiherramienta): *fundidor* (lo que rompes sale fundido) y *selector*
  (toque de seda o fortuna III; agachado + clic derecho al aire cambia).
- **Configurador**: copia los ajustes de un bloque (agachado + clic) y los pega en otro igual.
- **Cinturón de herramientas**: al picar, cambia sola a la mejor herramienta del inventario.
- **Módulo visor** (casco: ves a los bichos a través de las paredes) y **módulo de doble salto** (pantalones).
- **Escáner de exploración**: encuentra la aldea, fortaleza, monumento, mansión, ciudad antigua, templo, cámara de
  pruebas, fortaleza del Nether o bastión más cercanos, o los chunks de slime.
- **Lancha eléctrica**: barca con motor, casi el doble de rápida; se carga con la batería portátil.
- **Trampolín eléctrico** (tres alturas, sin daño al caer) y **pista de aceleración** (empuja hacia delante).
- **Pantalla LED**: texto de colores que se desliza; varias juntas forman una pantalla grande.
- **Foco**: haz de luz que ilumina hasta 24 bloques lejos; se tiñe con tintes.

## Tubos para viajar, nevera, tele y música (v0.20)
- **Tubos de viaje**: pon una **Estación de tubos** en cada sitio, dales nombre y energía y únelas con **Tubo de viaje**
  (rectas, curvas y cruces). Entra en una, elige el destino y sales volando por dentro del cristal. El viaje gasta 15 FE por
  bloque. Si el tubo está roto, sales disparado por el agujero.
- **Nevera**: 36 montones de comida y bebida, y se llena con tolvas y tubos. Agachado y clic derecho: comes sin abrirla, y si
  tiene energía lo que comes así llena más.
- **Tele**: varias juntas forman una sola pantalla. Seis canales; se enciende con clic o con redstone.
- **Equipo de sonido** y **Altavoces**: hasta 9 discos en orden o al azar, y la música suena en todos los altavoces cercanos.

## Avioneta y máquina recreativa (v0.21)
- **Avioneta eléctrica**: caben dos (la primera persona que sube pilota) y lleva maletero. Con W das motor y con S lo quitas;
  necesita unos 25 bloques en llano para despegar. En el aire va hacia donde miras y se inclina al girar. Si vas muy despacio
  las alas dejan de sostenerla, y sin batería aún planea. En la esquina salen el velocímetro, el horizonte, la altura y la
  batería. Se carga en el Poste de carga.
- **Máquina recreativa**: cinco juegos de verdad (Serpiente, Bloques, Ladrillos, Invasores y Avioneta), con sonido y tabla de
  récords. Los demás ven tu partida en la pantalla del mueble, y cuando no hay nadie juega sola. Al batir un récord da una
  señal de redstone. Gasta 4 FE/t.

## Campaña y drones constructores (v0.22)
- **Libro de misiones** (te lo dan al entrar; también con la tecla **J**): más de cien misiones en capítulos, desde la primera
  dínamo hasta la nave nodriza. Cada una dice qué hacer, enseña la receta y la escena de Ponder, y da un premio. Los capítulos
  de Defensa y Espacio salen si tienes esos mods. Una misión se puede fijar para verla en la pantalla mientras juegas. Los
  operadores pueden usar `/voltaje_campana completar <jugador> <misión|todo>` y `/voltaje_campana reiniciar <jugador>`.
- **Plano de construcción**: copia un edificio de hasta 48 bloques de lado (una esquina, la contraria y agachado + clic).
- **Base constructora**: mete el plano y verás un holograma del edificio delante. En su pantalla lo mueves, lo giras y ves los
  materiales que faltan. Cuatro drones lo levantan con lo que haya en los cofres de alrededor (8 bloques) o en la red de
  almacenamiento. También desmonta edificios y guarda los bloques. 60 FE por bloque.

## Laboratorio genético (v0.23)
- **Jeringuilla de ADN**: clic derecho en un animal o un monstruo para sacarle una muestra. Cada uno lleva uno de los 15 genes.
- **Laboratorio genético**: con dos muestras, comida y energía cría una **quimera** domada: la primera muestra pone el cuerpo y
  la segunda el gen. En su pantalla eliges **mascota** (te sigue y pelea) o **montura** (más grande, para subirte).
- Cada gen da algo siempre y un poder con el clic izquierdo cuando vas montado: alas y vendaval, teletransporte, estallido,
  llamarada, ventisca, estampido sónico, veneno, andanada de flechas, trepar y telaraña, nadar, gran salto, bodega de 27 huecos,
  terremoto, embestida o hacer crecer las plantas.
- **Silbato**: llama a todas tus quimeras; agachado, se quedan quietas o te siguen. La comida las cura.

## Central nuclear abandonada (v0.23)
- Aparece en llanuras, bosques, sabanas, desiertos y nieve. El **escáner de exploración** la busca. Lleva el traje
  antirradiación. Las centrales solo salen en terreno nuevo, que no hayas visitado antes.
- Arriba están la torre de refrigeración, el reactor reventado y la sala de control, con la escalera que baja al sótano. Abajo
  hay barreras láser, zombis irradiados, rodadores y dos puertas de tarjeta: la **amarilla** está entre los residuos y la **roja**
  en el laboratorio.
- En el fondo duerme **Argos**, un robot de seis metros. Se despierta con el botón rojo de la **Consola del reactor**. Su blindaje
  para casi todo, pero cada ataque lo calienta: al tope se cae y abre el núcleo. Las tres **válvulas de refrigerante** de las
  paredes también lo tumban. A media vida empieza el protocolo final.
- Deja el **Ojo de Argos** (láser de mano, y agachado marca a los bichos a través de las paredes) y su **Núcleo**, que en la
  consola lo vuelve a montar para otra pelea.
- Todo se puede fabricar para tu base: barrera láser, puertas y tarjetas, válvulas, luces de emergencia, armarios de control,
  hormigón, baldosas, rejillas y bidones.

## Tumba
Al morir, tus cosas se guardan en una **Tumba** donde caíste (el chat te dice las coordenadas). Clic derecho en ella te
lo devuelve todo y te vuelve a poner la armadura. Nadie más puede romperla. Se puede quitar en la configuración.

## Display Link de Create
- Pon un Display Link de Create mirando a una batería, dínamo, motor o generador y mostrará su energía en
  una pantalla o tablón (barra, porcentaje, FE guardados o capacidad).
- Mirando a un medidor, muestra los FE/t que pasan o el total que ha pasado.

## Pantalla de caras
- Clic derecho con la mano vacía en la bomba o el medidor (o agachado + clic derecho en la batería, o su botón
  **Caras**) abre una pantalla con las 6 caras del bloque vistas desde donde estás tú.
- Naranja = salida, azul = entrada, amarillo = entra energía, gris = nada. Clic izquierdo en una cara pone ahí la
  salida y clic derecho pone ahí la entrada. El bloque gira solo para que el dibujo coincida.

## JEI
- El horno eléctrico sale como máquina en las recetas de fundir, la trituradora en las de triturar y moler
  de Create, y el generador en la lista de combustibles.
- Todos los bloques y objetos tienen una página de información en JEI (tecla U sobre ellos).

## Escenas de ayuda (Ponder)
Mantén la **W** con el ratón encima de cualquier bloque del mod para ver una escena animada que lo explica,
igual que con los bloques de Create.

## Configuración
Al abrir el juego se crea `config/voltaje-common.toml`. Ahí puedes cambiar casi todos los números
(FE por RPM, estrés, consumos, capacidades, daño de la bobina...). Reinicia el juego para aplicarlos.
