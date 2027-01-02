#!/usr/bin/env bash
# Abre el juego de verdad (sin monitor, con Xvfb) en un mundo preparado y saca capturas de los bloques, las pantallas y Ponder.
set -u
# base = lo de siempre; nuevas = lo de la última versión; ponder = sus escenas de Ponder; tanque = solo el tanque, de cerca. Cada una en su propio juego, a la vez
PARTE=${PARTE:-nuevas}
# las del espacio van en el juego con los tres mods, con sus escenas aparte
case $PARTE in enj_*|ponder_enjambre*) MODULO=enjambre; ESCENA=escena-enjambre; LEJOS=10 ;; heroe_*|ponder_heroe) MODULO=heroe; ESCENA=escena-heroe; LEJOS=12 ;; cocina_*|ponder_cocina) MODULO=cocina; ESCENA=escena-cocina; LEJOS=10 ;; carreras_*|ponder_carreras) MODULO=feria; ESCENA=escena-carreras; LEJOS=12 ;; feria_*|ponder_feria) MODULO=feria; ESCENA=escena-feria; LEJOS=12 ;; infec_*|ponder_infeccion) MODULO=infeccion; ESCENA=escena-infeccion; LEJOS=10 ;; centro_*|ponder_centro) MODULO=planeta; ESCENA=escena-centro; LEJOS=12 ;; planeta_*|ponder_planeta) MODULO=planeta; ESCENA=escena-planeta; LEJOS=12 ;; venus_*|ponder_venus) MODULO=espacio; ESCENA=escena-venus; LEJOS=12 ;; ciber_*|ponder_ciber) MODULO=cromo; ESCENA=escena-ciber; LEJOS=10 ;; ciudad_*|ponder_ciudad) MODULO=cromo; ESCENA=escena-ciudad; LEJOS=9 ;; jura_*|ponder_jurasico) MODULO=jurasico; ESCENA=escena-jurasico; LEJOS=9 ;; mar|piratas) MODULO=defensa; ESCENA=escena-mar; LEJOS=9 ;; guerra|ponder6) MODULO=defensa; ESCENA=escena-guerra; LEJOS=8 ;; cromo|ponder_cromo) MODULO=cromo; ESCENA=escena-cromo; LEJOS=6 ;; cromo_armas|cromo_cabeza|ponder_cromo2) MODULO=cromo; ESCENA=escena-cromo2; LEJOS=6 ;; cromo_sitios|cromo_calle|cromo_moto|moto_camara|recoger|ponder_cromo3) MODULO=cromo; ESCENA=escena-cromo3; LEJOS=8 ;; luna|cohete|aparatos|sala|ponder_espacio|rover|base3|ponder_base3|marte|viaje|ponder_marte|orbita|selenitas|ponder_orbita) MODULO=espacio; ESCENA=escena-espacio; LEJOS=10 ;; v22|ponder22) MODULO=espacio; ESCENA=escena-defensa; LEJOS=6 ;; europa|batiscafo|ponder_europa) MODULO=espacio; ESCENA=escena-europa; LEJOS=10 ;; cinturon|nave_abajo|terraformador|portal|ponder_cinturon) MODULO=espacio; ESCENA=escena-cinturon; LEJOS=10 ;; central|argos|genetica|ponder23) MODULO=espacio; ESCENA=escena-v23; LEJOS=10 ;; *) MODULO=defensa; ESCENA=escena-defensa; LEJOS=6 ;; esac
RUN=$MODULO/run
mkdir -p $RUN/world/datapacks capturas
echo "eula=true" > $RUN/eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nenable-command-block=true\nlevel-seed=1969\nfunction-permission-level=4\nmax-tick-time=-1\n' > $RUN/server.properties
# en Venus hacen falta sus estructuras: la ciudad, la sonda y el trono
[ $ESCENA != escena-venus ] && [ $ESCENA != escena-centro ] || sed -i 's/generate-structures=false/generate-structures=true/' $RUN/server.properties
# la infección se ve en un mundo de verdad, con montes y árboles
[ $ESCENA != escena-infeccion ] || sed -i 's/generate-structures=false/generate-structures=true/; s/^level-type=.*/level-type=minecraft\\:normal/' $RUN/server.properties
cp -r .github/$ESCENA $RUN/world/datapacks/
case $PARTE in
  base) PRIMERA=1; LISTA="$(seq 1 9) $(seq 21 32) $(seq 10 18) $(seq 36 40) 19 20" ;;
  ponder) PRIMERA=70; LISTA=70 ;;
  tanque) PRIMERA=63; LISTA="$(seq 63 67)" ;;
  # lo de la 0.4.0: vehículos, armas y camuflaje; trampas, enemigos y bases; y sus escenas de Ponder
  armas4) PRIMERA=80; LISTA="$(seq 80 89)" ;;
  base4) PRIMERA=90; LISTA="$(seq 90 104)" ;;
  ponder4) PRIMERA=71; LISTA=71 ;;
  # lo de Voltaje 0.20: los tubos y los muebles; y sus escenas de Ponder (con otras de Voltaje sin mirar)
  v20) PRIMERA=110; LISTA="$(seq 110 118)" ;;
  ponder20) PRIMERA=119; LISTA=119 ;;
  # Voltaje: Espacio: la Luna; el viaje en cohete; las máquinas, el traje y los objetos; y sus escenas de Ponder
  luna) PRIMERA=120; LISTA="$(seq 120 130)" ;;
  cohete) PRIMERA=131; LISTA="$(seq 131 135)" ;;
  aparatos) PRIMERA=136; LISTA="$(seq 136 145)" ;;
  # la habitación que se llena de aire, y su escena de Ponder
  sala) PRIMERA=160; LISTA="$(seq 160 168)" ;;
  ponder_espacio) PRIMERA=150; LISTA=150 ;;
  # lo de Espacio 0.3.0: el rover y los propulsores; la base con esclusa y huertos; y sus escenas de Ponder
  rover) PRIMERA=170; LISTA="$(seq 170 176)" ;;
  base3) PRIMERA=180; LISTA="$(seq 180 187)" ;;
  ponder_base3) PRIMERA=190; LISTA=190 ;;
  # lo de Espacio 0.4.0: los paisajes de Marte; el cohete grande y el de carga; y sus escenas de Ponder
  marte) PRIMERA=200; LISTA="$(seq 200 218)" ;;
  viaje) PRIMERA=220; LISTA="$(seq 220 229)" ;;
  ponder_marte) PRIMERA=230; LISTA=230 ;;
  # lo de Espacio 0.5.0: la estación y la Tierra desde arriba; los nidos, la reina y la pistola; y sus escenas de Ponder
  orbita) PRIMERA=240; LISTA="$(seq 240 258)" ;;
  selenitas) PRIMERA=260; LISTA="$(seq 260 271)" ;;
  ponder_orbita) PRIMERA=275; LISTA=275 ;;
  # lo de Voltaje 0.21: la recreativa y la avioneta; y sus escenas de Ponder
  v21) PRIMERA=276; LISTA="276 277 278 280 281 282" ;;
  ponder21) PRIMERA=283; LISTA=283 ;;
  # lo de Defensa 0.5: los ovnis y la nave nodriza; el transmisor, el platillo y el fusil; y sus escenas de Ponder
  ovnis) PRIMERA=284; LISTA="$(seq 284 289)" ;;
  ovnis2) PRIMERA=290; LISTA="$(seq 290 294)" ;;
  ponder5) PRIMERA=295; LISTA=295 ;;
  # lo de Voltaje 0.22: los drones constructores y la campaña (con los tres mods); y su escena de Ponder
  v22) PRIMERA=296; LISTA="$(seq 296 303)" ;;
  ponder22) PRIMERA=305; LISTA=305 ;;
  # lo de Espacio 0.6: Europa por encima y por debajo del hielo; el batiscafo, el leviatán y las armas; y sus escenas de Ponder
  europa) PRIMERA=306; LISTA="$(seq 306 318)" ;;
  batiscafo) PRIMERA=319; LISTA="$(seq 319 324)" ;;
  ponder_europa) PRIMERA=325; LISTA=325 ;;
  # lo de Espacio 0.7: el cinturón con su nave y sus drones; Marte verde; el portal estelar; y sus escenas de Ponder
  cinturon) PRIMERA=326; LISTA="$(seq 326 334)" ;;
  terraformador) PRIMERA=337; LISTA="$(seq 337 342)" ;;
  portal) PRIMERA=343; LISTA="$(seq 343 348)" ;;
  ponder_cinturon) PRIMERA=350; LISTA=350 ;;
  # lo de Voltaje 0.23: la central por fuera y su sótano; la pelea con Argos; las quimeras; y sus escenas de Ponder
  central) PRIMERA=351; LISTA="$(seq 351 359)" ;;
  argos) PRIMERA=361; LISTA="$(seq 361 369)" ;;
  genetica) PRIMERA=373; LISTA="$(seq 373 378)" ;;
  ponder23) PRIMERA=383; LISTA=383 ;;
  # lo de Defensa 0.6: el barco de guerra; los piratas y sus barcos
  mar) PRIMERA=384; LISTA="$(seq 384 389)" ;;
  piratas) PRIMERA=390; LISTA="$(seq 390 398)" ;;
  # la guerra de bases contra la Máquina, y entre dos núcleos
  guerra) PRIMERA=399; LISTA="$(seq 399 410)" ;;
  ponder6) PRIMERA=411; LISTA=411 ;;
  # Voltaje: Cromo: el sillón, los implantes puestos y lo que hacen; y sus escenas de Ponder
  cromo) PRIMERA=412; LISTA="$(seq 412 424)" ;;
  ponder_cromo) PRIMERA=425; LISTA=425 ;;
  # lo de Cromo 0.2: las armas de los brazos; la cabeza, el cuerpo entero y los objetos; y sus escenas de Ponder
  cromo_armas) PRIMERA=426; LISTA="$(seq 426 433)" ;;
  cromo_cabeza) PRIMERA=435; LISTA="$(seq 435 442)" ;;
  ponder_cromo2) PRIMERA=443; LISTA=443 ;;
  # lo de Cromo 0.3: la clínica y las guaridas; la gente, las armas y los objetos; la moto; y sus escenas de Ponder
  cromo_sitios) PRIMERA=444; LISTA="$(seq 444 451)" ;;
  cromo_calle) PRIMERA=454; LISTA="$(seq 454 461)" ;;
  cromo_moto) PRIMERA=464; LISTA="$(seq 464 467)" ;;
  ponder_cromo3) PRIMERA=472; LISTA=472 ;;
  # mirar a los lados y hacia atrás montado en la moto
  # recoger un módulo de la estación; y mirar hacia abajo volando en la nave minera
  recoger) PRIMERA=478; LISTA=478 ;;
  nave_abajo) PRIMERA=335; LISTA=335 ;;
  moto_camara) PRIMERA=474; LISTA="$(seq 474 478)" ;;
  # Voltaje: Jurásico: los dinosaurios, montarlos y sus gestos; el parque, el laboratorio y los objetos; y sus escenas de Ponder
  jura_dinos) PRIMERA=479; LISTA="$(seq 479 488)" ;;
  jura_parque) PRIMERA=490; LISTA="$(seq 490 499)" ;;
  ponder_jurasico) PRIMERA=500; LISTA=500 ;;
  jura_montar) PRIMERA=501; LISTA="$(seq 501 511)" ;;
  # la Ciudad de Neón: los barrios; las tiendas por fuera y por dentro
  # Venus: la ciudad; la góndola, el suelo y el coloso; el globo y la manta; y sus escenas de Ponder
  venus_ciudad) PRIMERA=579; LISTA="$(seq 579 585)" ;;
  venus_abajo) PRIMERA=587; LISTA="$(seq 587 594)" ;;
  venus_aire) PRIMERA=596; LISTA="$(seq 596 599)" ;;
  ponder_venus) PRIMERA=601; LISTA=601 ;;
  # los desastres: las máquinas y sus pantallas; el tornado; el terremoto y el tsunami; y sus escenas de Ponder
  # Planeta 0.2.0: el Centro de la Tierra; sus bichos; la tuneladora; los bloques, los objetos y el guante; y sus escenas de Ponder
  centro_vistas) PRIMERA=624; LISTA="$(seq 624 630)" ;;
  centro_bichos) PRIMERA=632; LISTA="632 633" ;;
  centro_tuneladora) PRIMERA=635; LISTA="635 636 637" ;;
  centro_cosas) PRIMERA=640; LISTA="640 641 642" ;;
  ponder_centro) PRIMERA=644; LISTA=644 ;;
  planeta_maquinas) PRIMERA=602; LISTA="$(seq 602 607)" ;;
  planeta_tornado) PRIMERA=610; LISTA="$(seq 610 614)" ;;
  planeta_sonda) PRIMERA=613; LISTA="613 614" ;;
  planeta_tierra) PRIMERA=617; LISTA="$(seq 617 621)" ;;
  ponder_planeta) PRIMERA=623; LISTA=623 ;;
  # la infección: el laboratorio; los infectados, el mutante y el Paciente Cero; las máquinas y los objetos; y sus escenas de Ponder
  infec_lab) PRIMERA=645; LISTA="$(seq 645 653)" ;;
  infec_bichos) PRIMERA=655; LISTA="$(seq 655 660)" ;;
  infec_maquinas) PRIMERA=662; LISTA="$(seq 662 670)" ;;
  ponder_infeccion) PRIMERA=672; LISTA=672 ;;
  # el parque de atracciones: de día y de noche, y las montañas; el constructor; la noria y los coches; los puestos, las pantallas y los objetos; y sus escenas de Ponder
  feria_parque) PRIMERA=673; LISTA="$(seq 673 676)" ;;
  feria_montana) PRIMERA=677; LISTA="677 678" ;;
  feria_obra) PRIMERA=680; LISTA=680 ;;
  feria_noria) PRIMERA=682; LISTA="$(seq 682 685)" ;;
  feria_puestos) PRIMERA=686; LISTA="$(seq 686 692)" ;;
  ponder_feria) PRIMERA=695; LISTA=695 ;;
  # las carreras: el circuito, la salida y los bólidos; conducir y grabar un circuito; las pantallas y los objetos; y sus escenas de Ponder
  carreras_pista) PRIMERA=697; LISTA="$(seq 697 700)" ;;
  carreras_correr) PRIMERA=702; LISTA="702 703" ;;
  carreras_cosas) PRIMERA=705; LISTA="705 706 708" ;;
  ponder_carreras) PRIMERA=710; LISTA=710 ;;
  # la cocina: el restaurante, los robots y el crítico; cocinar a mano y las pantallas; los platos y lo que hacen; los objetos; y sus escenas de Ponder
  cocina_sala) PRIMERA=711; LISTA="$(seq 711 714)" ;;
  cocina_critico) PRIMERA=714; LISTA=714 ;;
  cocina_manos) PRIMERA=717; LISTA="$(seq 717 721)" ;;
  cocina_platos) PRIMERA=724; LISTA="$(seq 724 730)" ;;
  cocina_cosas) PRIMERA=732; LISTA=732 ;;
  ponder_cocina) PRIMERA=734; LISTA=734 ;;
  # el traje: el garaje y ponérselo; volar, los rayos y aterrizar; los otros tres y el centinela; las emergencias; los objetos y las pantallas; y sus escenas de Ponder
  heroe_garaje) PRIMERA=735; LISTA="$(seq 735 736)" ;;
  heroe_volar) PRIMERA=737; LISTA="$(seq 737 741)" ;;
  heroe_otros) PRIMERA=744; LISTA="$(seq 744 747)" ;;
  heroe_alarma) PRIMERA=748; LISTA="$(seq 748 751)" ;;
  heroe_cosas) PRIMERA=752; LISTA="$(seq 752 753)" ;;
  ponder_heroe) PRIMERA=754; LISTA=754 ;;
  # Voltaje: Enjambre: la llegada; el cuerpo, absorber y los ataques; las pantallas y los objetos; y sus escenas de Ponder
  enj_llegada) PRIMERA=755; LISTA=755 ;;
  enj_cuerpo) PRIMERA=756; LISTA="$(seq 756 758)" ;;
  enj_cosas) PRIMERA=759; LISTA="$(seq 759 761)" ;;
  ponder_enjambre) PRIMERA=764; LISTA=764 ;;
  enj_formas) PRIMERA=762; LISTA="762 763" ;;
  enj_bichos) PRIMERA=765; LISTA="765 766" ;;
  enj_nube) PRIMERA=767; LISTA=767 ;;
  ponder_enjambre2) PRIMERA=768; LISTA=768 ;;
  enj_crias) PRIMERA=769; LISTA="769 770" ;;
  enj_caza) PRIMERA=771; LISTA="771 772" ;;
  enj_colmena) PRIMERA=773; LISTA="773 774" ;;
  enj_titan) PRIMERA=775; LISTA=775 ;;
  ponder_enjambre3) PRIMERA=776; LISTA=776 ;;
  ponder_enjambre4) PRIMERA=777; LISTA=777 ;;
  enj_andar) PRIMERA=778; LISTA="778 779" ;;
  enj_base) PRIMERA=780; LISTA="780 781" ;;
  ponder_enjambre5) PRIMERA=782; LISTA=782 ;;
  enj_vida) PRIMERA=783; LISTA=783 ;;
  enj_mapa) PRIMERA=784; LISTA=784 ;;
  ponder_enjambre6) PRIMERA=785; LISTA=785 ;;
  enj_corte) PRIMERA=786; LISTA=786 ;;
  enj_gigante) PRIMERA=787; LISTA=787 ;;
  enj_guerra) PRIMERA=788; LISTA=788 ;;
  enj_conquista) PRIMERA=789; LISTA=789 ;;
  enj_andante) PRIMERA=790; LISTA=790 ;;
  enj_plantar) PRIMERA=791; LISTA=791 ;;
  ponder_enjambre7) PRIMERA=792; LISTA=792 ;;
  ponder_enjambre8) PRIMERA=793; LISTA=793 ;;
  # el ciberespacio: el sillón y los objetos; un servidor por dentro; las escenas de Ponder; y una partida entera con un jugador de verdad
  ciber_sillon) PRIMERA=558; LISTA="$(seq 558 561)" ;;
  ciber_vistas) PRIMERA=562; LISTA="$(seq 562 571)" ;;
  ponder_ciber) PRIMERA=572; LISTA=572 ;;
  ciber_prueba) PRIMERA=573; LISTA="$(seq 573 578)" ;;
  ciudad_vistas) PRIMERA=512; LISTA="$(seq 512 523)" ;;
  # los coches, el teléfono y la policía; lo que hay que probar con un jugador de verdad; y las escenas de Ponder
  ciudad_coches) PRIMERA=535; LISTA="$(seq 535 543)" ;;
  ciudad_prueba) PRIMERA=550; LISTA="550 552 553 554 557" ;;
  ponder_ciudad) PRIMERA=549; LISTA=549 ;;
  ciudad_tiendas) PRIMERA=524; LISTA="$(seq 524 533)" ;;
  *) PRIMERA=41; LISTA="$(seq 41 62)" ;;
esac
sed -i "s/escena:e1 /escena:e$PRIMERA /" $RUN/world/datapacks/$ESCENA/data/escena/function/tick.mcfunction
# solo para sus fotos hace falta esperar a que el terraformador lo ponga todo verde
[ $PARTE = terraformador ] || [ $ESCENA != escena-cinturon ] || sed -i 's/^tick sprint.*//; s/montado 28200t/montado 40t/' $RUN/world/datapacks/$ESCENA/data/escena/function/montar.mcfunction
# 1. un servidor hace el mundo
./gradlew :$MODULO:runServer --no-daemon > servidor.log 2>&1 &
for i in $(seq 1 120); do grep -q 'MONTADO' servidor.log && break; sleep 5; done
sleep 3; pkill -TERM -f 'net.neoforged' ; sleep 15; pkill -f 'net.neoforged'
mkdir -p $RUN/saves && mv $RUN/world $RUN/saves/prueba
# dónde está cada paisaje de Marte: lo dice el servidor y se pone en las escenas que van a verlo
sed -nE 's/.*nearest voltaje_espacio:([a-z_]+).* is at \[(-?[0-9]+), [^,]+, (-?[0-9]+)\].*/\1 \2 \3/p' servidor.log | sort -u | while read -r B X Z; do
  echo "SITIO $B $X $Z"
  sed -i -E "/^# sitio $B\$/{n;s/tp @a -?[0-9]+ 190 -?[0-9]+/tp @a $X 190 $Z/}" $RUN/saves/prueba/datapacks/$ESCENA/data/escena/function/e[23]*a.mcfunction
done
# 2. el juego
cat > $RUN/options.txt <<O
onboardAccessibility:false
tutorialStep:none
pauseOnLostFocus:false
skipMultiplayerWarning:true
joinedFirstServer:true
renderDistance:$LEJOS
simulationDistance:5
guiScale:3
maxFps:30
graphicsMode:1
lang:es_es
narrator:0
O
case $PARTE in ciber_*|infec_*) export VOLTAJE_PISTA=1 ;; esac
export DISPLAY=:7 LIBGL_ALWAYS_SOFTWARE=1
Xvfb :7 -screen 0 1280x720x24 > /dev/null 2>&1 &
sleep 2; openbox > /dev/null 2>&1 &
./gradlew :$MODULO:runClient -Pmundo=prueba --no-daemon > cliente.log 2>&1 &
PID=$!
foto() { import -window root "capturas/$1.png"; }
# muchas seguidas: cuántas y cuánto espera entre una y otra. La primera parte de la escena ya ha pasado
rafaga() { local q; for q in $(seq -w 1 "$1"); do foto "${N}_$q"; sleep "$2"; done; }
rafaga2() { local q; for q in $(seq -w 1 "$1"); do foto "${N}_z$q"; sleep "$2"; done; }
# ¿está abierto el inventario? (el gris claro de su borde)
pixel() { convert "$(import -window root png:/tmp/i.png; echo /tmp/i.png)" -crop 1x1+$1 -depth 8 txt:- | grep -qi '#C6C6C6'; }
abierto() { pixel 475+212; }
inventario() {
  for i in 1 2 3 4 5; do
    abierto && return 0
    xdotool key Escape; sleep 1.5
    abierto && return 0
    xdotool key e; sleep 1.5
  done; }
# lo mismo con el del creativo, que es más ancho
creativo() {
  for i in 1 2 3 4 5; do
    pixel 827+300 && return 0
    xdotool key Escape; sleep 1.5
    pixel 827+300 && return 0
    xdotool key e; sleep 1.5
  done; }
# cierra la pantalla; si no había ninguna abierta sale el menú de pausa, y entonces lo quita para que el juego siga
pausas() { grep -c 'pausing game' cliente.log; }
cerrar() { local a=$(pausas); xdotool key Escape; sleep 1; [ "$(pausas)" -gt "$a" ] && { echo "pantalla $N sin abrir"; xdotool key Escape; }; }
esperar() { # texto, segundos
  for i in $(seq 1 "$2"); do grep -q "$1" cliente.log && return 0; kill -0 $PID 2>/dev/null || return 1; sleep 1; done; return 1; }
for i in $(seq 1 24); do
  esperar "ESCENA $PRIMERA\$" 20 && break
  foto "00_cargando"
  # con una dimensión nueva, la primera vez avisa de que son ajustes experimentales: "¡Sé lo que estoy haciendo!"
  # (moviendo antes el ratón: si ya estaba ahí, el juego no se entera de dónde está)
  grep -qE 'joined the game|unido a la partida' cliente.log || { xdotool mousemove 300 500; sleep 0.3; xdotool mousemove 799 330; sleep 0.3; xdotool click 1; }
  kill -0 $PID 2>/dev/null || break
done
# las pantallas y Ponder van al final
for n in $LISTA; do
  T=60; [ $n -eq 20 ] && T=240
  esperar "ESCENA $n\$" $T || break
  N=$(printf '%02d' $n)
  case $n in 786|787|788|789|790|791|792|793|783|784|785|782|780|781|778|779|769|770|771|772|773|774|775|755|756|757|758|760|762|763|765|766|767|46|53|54|55|56|57|61|90|91|92|98|102|128|134|135|285|286|287|288|289|291|299|300|307|308|309|320|327|328|329|331|338|341|342|346|347|363|364|365|366|367|368|387|388|389|393|395|396|397|401|402|403|404|405|408|409|413|415|419|420|421|423|426|427|428|429|430|431|432|433|435|436|437|438|439|457|458|459|465|466|467|480|482|484|485|487|495|497|498) ;; *) sleep 3 ;; esac
  if [ $n -ge 512 ] && [ $n -le 533 ]; then
    foto "$N"; esperar "SEGUNDA $n\$" 40; foto "${N}b"
  elif [ $n -eq 535 ]; then
    xdotool click 3; sleep 1.5; foto "$N"; xdotool mousemove 639 660 click 1; sleep 1; foto "${N}b"; xdotool mousemove 807 660 click 1; sleep 1; foto "${N}c"; cerrar
  elif [ $n -eq 536 ]; then
    foto "$N"; xdotool click 3; sleep 1.5; xdotool mousemove 639 660 click 1; sleep 1; foto "${N}b"; cerrar; sleep 0.5; foto "${N}c"
  elif [ $n -eq 537 ]; then
    for q in 1 2 3 4 5 6 7 8; do sleep 1; foto "${N}_$q"; done; sleep 2; xdotool click 3; rafaga2 40 0.45
  elif [ $n -eq 538 ]; then
    foto "$N"; xdotool keydown w; rafaga 5 0.5; xdotool keydown space; rafaga2 6 0.5; xdotool keyup space; xdotool key F5; sleep 1; foto "${N}b"; sleep 1.5; foto "${N}c"
    xdotool mousemove_relative 260 0; sleep 1; foto "${N}d"; sleep 1; foto "${N}e"; xdotool key F5; sleep 1; foto "${N}f"; xdotool keyup w; xdotool key F5; sleep 0.5; foto "${N}g"
  elif [ $n -eq 539 ]; then
    rafaga 16 0.9
  elif [ $n -eq 542 ]; then
    rafaga 12 1.2
  elif [ $n -eq 543 ]; then
    foto "$N"; inventario; foto "${N}b"; cerrar
  elif [ $n -eq 549 ]; then
    for k in 0 1; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 34); do sleep 1.3; foto "549_ponder${k}_$t"; done
    done
  elif [ $n -eq 552 ]; then
    foto "$N"; xdotool click 3; for q in 1 2 3 4; do sleep 2.6; foto "${N}_$q"; done
  elif [ $n -eq 553 ]; then
    foto "$N"; xdotool keydown space; sleep 0.25; xdotool keyup space; sleep 1; foto "${N}b"
  elif [ $n -eq 557 ]; then
    foto "$N"; xdotool keydown w; sleep 4; foto "${N}b"; xdotool keyup w
  elif [ $n -eq 558 ] || [ $n -eq 577 ]; then
    foto "$N"; sleep 1; foto "${N}b"
  elif [ $n -eq 559 ]; then
    rafaga 14 0.6
  elif [ $n -eq 560 ]; then
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; xdotool mousemove 1038 186; sleep 0.6; foto "${N}c"; xdotool click 1; sleep 0.8; foto "${N}d"; xdotool mousemove 888 528; sleep 0.4; xdotool click 1; sleep 0.8; foto "${N}e"; cerrar
  elif [ $n -eq 561 ]; then
    foto "$N"; for q in 2 3 4 5 6 7 8; do xdotool key $q; sleep 0.7; foto "${N}_$q"; done; xdotool key 1; sleep 0.5; xdotool key F5; sleep 0.5; xdotool key F5; sleep 0.8; foto "${N}c"; xdotool key 2; sleep 0.7; foto "${N}d"; xdotool key F5; sleep 0.5; xdotool key 7; sleep 0.4; xdotool click 3; sleep 2; foto "${N}e"; sleep 1.5; foto "${N}f"
    inventario; foto "${N}g"; cerrar
  elif [ $n -eq 562 ]; then
    rafaga 26 0.25
  elif [ $n -eq 564 ]; then
    rafaga 5 0.5; for q in 1 2 3 4 5 6; do xdotool click 1; sleep 0.25; foto "${N}_z$q"; sleep 0.35; done; xdotool key 2; sleep 0.4; xdotool mousedown 3; rafaga2 5 0.5; xdotool mouseup 3; xdotool key F5; sleep 0.6; foto "${N}b"; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 566 ] || [ $n -eq 575 ]; then
    foto "$N"
    for q in 1 2 3 4 5 6 7 8; do
      sleep 0.7; P=$(grep -oE 'PISTA [0-9]+ [0-9]+' cliente.log | tail -1); [ -n "$P" ] || break
      set -- $P; xdotool mousemove $(($2 * 2 - 4)) $(($3 * 2 + 19)); sleep 0.2; xdotool mousemove $(($2 * 2)) $(($3 * 2 + 19)); sleep 0.3; foto "${N}_$q"; xdotool click 1
    done
    sleep 0.4; foto "${N}b"; sleep 1.6; foto "${N}c"
  elif [ $n -eq 570 ]; then
    rafaga 64 0.7
  elif [ $n -eq 571 ]; then
    rafaga 16 0.6
  elif [ $n -eq 574 ] || [ $n -eq 576 ]; then
    rafaga 6 1
  elif [ $n -eq 572 ]; then
    inventario; xdotool mousemove 497 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
    for t in $(seq -w 1 34); do sleep 1.3; foto "572_ponder0_$t"; done
    xdotool mousemove 1000 655 click 1; sleep 0.5; foto "572_boton"; xdotool key d; sleep 1
    for t in $(seq -w 1 40); do sleep 1.3; foto "572_ponder1_$t"; done
  elif [ $n -eq 578 ]; then
    # guarda, sale al menú y vuelve a entrar en el mundo a mitad de la partida
    foto "$N"; xdotool key Escape; sleep 1.5; foto "${N}b"; xdotool mousemove 630 450; sleep 0.3; xdotool mousemove 637 456; sleep 0.4; foto "${N}c"; xdotool click 1; sleep 14; foto "${N}d"
    xdotool mousemove 630 272; sleep 0.3; xdotool mousemove 639 277 click 1; sleep 4; foto "${N}e"; xdotool mousemove 600 155; sleep 0.3; xdotool mousemove 610 160 click 1; sleep 0.8; foto "${N}f"; xdotool mousemove 470 630; sleep 0.3; xdotool mousemove 482 636 click 1; sleep 5; foto "${N}g"
    esperar 'VUELTA HECHA' 60; foto "${N}h"
  elif [ $n -eq 579 ]; then
    foto "$N"; sleep 5.5; foto "${N}b"; sleep 6; foto "${N}c"
  elif [ $n -eq 580 ]; then
    foto "$N"; for q in b c d; do sleep 3; foto "${N}$q"; done
  elif [ $n -eq 581 ] || [ $n -eq 582 ] || [ $n -eq 584 ]; then
    foto "$N"; xdotool click 3; sleep 2; foto "${N}b"; cerrar
  elif [ $n -eq 583 ]; then
    foto "$N"; xdotool click 3; sleep 2; foto "${N}b"; cerrar; sleep 5; foto "${N}c"
  elif [ $n -eq 585 ]; then
    foto "$N"; xdotool key F5; sleep 0.6; foto "${N}b"; xdotool key F5; sleep 0.6; foto "${N}c"; for q in 5 6; do xdotool key $q; sleep 0.8; foto "${N}m$q"; done; xdotool key F5; sleep 0.4; foto "${N}d"
    inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 587 ]; then
    # dentro de la góndola: saltar la pone en marcha. Por dentro y por fuera
    foto "$N"; xdotool keydown space; sleep 0.25; xdotool keyup space; rafaga 5 1; xdotool key F5; sleep 0.5; rafaga2 14 1.2; xdotool key F5; sleep 0.4; xdotool key F5; sleep 1; foto "${N}b"
  elif [ $n -eq 588 ]; then
    # abajo: se baja y se va calentando; luego, una cápsula de frío
    foto "$N"; xdotool keydown shift; sleep 0.6; xdotool keyup shift; sleep 0.8; foto "${N}b"; xdotool keydown w; sleep 1.2; xdotool keyup w; rafaga 5 1.6; sleep 1.6; xdotool click 3; rafaga2 5 0.4
  elif [ $n -eq 589 ]; then
    foto "$N"; rafaga 7 0.6; xdotool click 3; rafaga2 6 0.4
  elif [ $n -eq 590 ]; then
    foto "$N"; sleep 13; foto "${N}b"; sleep 11; foto "${N}c"
  elif [ $n -eq 591 ] || [ $n -eq 592 ]; then
    foto "$N"; sleep 6.5; foto "${N}b"
  elif [ $n -eq 593 ]; then
    rafaga 10 0.7; xdotool click 3; rafaga2 44 0.9
  elif [ $n -eq 594 ]; then
    rafaga 16 0.7
  elif [ $n -eq 596 ]; then
    foto "$N"; xdotool keydown space; rafaga 5 0.9; xdotool key F5; sleep 0.8; foto "${N}b"; xdotool keydown w; sleep 1.5; foto "${N}c"; xdotool keyup space; sleep 2; foto "${N}d"; xdotool keyup w; xdotool key F5; sleep 1; foto "${N}e"; xdotool key F5
  elif [ $n -eq 597 ]; then
    foto "$N"; xdotool keydown w; rafaga 5 0.8; xdotool key F5; sleep 0.6; rafaga2 7 0.9; xdotool keyup w; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 598 ]; then
    foto "$N"; xdotool click 3; sleep 2; foto "${N}b"; cerrar
  elif [ $n -eq 599 ]; then
    foto "$N"; sleep 3.6; foto "${N}b"; sleep 3; foto "${N}c"
  elif [ $n -eq 602 ]; then
    foto "$N"; sleep 3.5; foto "${N}b"
  elif [ $n -ge 603 ] && [ $n -le 606 ]; then
    foto "$N"; xdotool click 3; sleep 2; foto "${N}b"; cerrar
  elif [ $n -eq 607 ]; then
    for q in 1 2 3 4 5; do xdotool key $q; sleep 0.8; foto "${N}m$q"; done
    inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 610 ] || [ $n -eq 611 ]; then
    rafaga 18 1.6
  elif [ $n -eq 612 ]; then
    rafaga 26 0.8
  elif [ $n -eq 613 ]; then
    xdotool click 3; sleep 1.2; foto "$N"; sleep 3; rafaga 20 1.4
  elif [ $n -eq 614 ]; then
    foto "$N"; xdotool click 3; rafaga 12 0.7
  elif [ $n -eq 617 ] || [ $n -eq 618 ]; then
    rafaga 14 1.1
  elif [ $n -eq 619 ]; then
    foto "$N"
  elif [ $n -eq 620 ] || [ $n -eq 621 ]; then
    rafaga 22 1.1
  elif [ $n -ge 645 ] && [ $n -le 649 ]; then
    foto "$N"; sleep 3.6; foto "${N}b"
  elif [ $n -eq 650 ]; then
    rafaga 20 0.6
  elif [ $n -eq 651 ]; then
    foto "$N"; sleep 4; foto "${N}b"; sleep 2; foto "${N}c"; sleep 2.6; foto "${N}d"
  elif [ $n -eq 652 ]; then
    foto "$N"; sleep 3; foto "${N}b"; sleep 3.6; foto "${N}c"
  elif [ $n -eq 653 ]; then
    rafaga 22 0.5
  elif [ $n -eq 655 ]; then
    foto "$N"; sleep 2; foto "${N}b"; sleep 3; foto "${N}c"; sleep 3; foto "${N}d"
  elif [ $n -eq 656 ]; then
    rafaga 32 0.35
  elif [ $n -eq 657 ]; then
    rafaga 40 0.45
  elif [ $n -eq 658 ]; then
    rafaga 28 0.5
  elif [ $n -eq 659 ]; then
    rafaga 36 0.6
  elif [ $n -eq 660 ]; then
    foto "$N"; sleep 3; foto "${N}b"; sleep 3; foto "${N}c"; xdotool key F5; sleep 0.8; foto "${N}d"; xdotool key F5; sleep 0.8; foto "${N}e"; xdotool key F5
  elif [ $n -eq 662 ]; then
    foto "$N"; sleep 3.4; foto "${N}b"; sleep 3; foto "${N}c"; sleep 1; foto "${N}d"
  elif [ $n -eq 663 ]; then
    # la caza de virus, de verdad: meter la muestra, mirar y un clic en cada virus
    xdotool click 3; sleep 1.2; foto "$N"; xdotool mousemove 500 538 click 1; sleep 0.8; foto "${N}b"; xdotool mousemove 778 448; sleep 0.3; xdotool click 1; sleep 0.6; foto "${N}c"
    for q in $(seq 1 26); do
      P=$(grep -oE 'PISTA [0-9]+ [0-9]+' cliente.log | tail -1); [ -n "$P" ] || break
      set -- $P; xdotool mousemove $(($2 * 2)) $(($3 * 2 + 20)) click 1; [ $q -eq 3 ] || [ $q -eq 6 ] && foto "${N}_$q"; sleep 0.45
    done
    sleep 1; foto "${N}d"; cerrar
  elif [ $n -ge 664 ] && [ $n -le 666 ]; then
    xdotool click 3; sleep 1.2; foto "$N"; cerrar
  elif [ $n -eq 667 ]; then
    for q in 1 2 3 4 5 6 7 8 9; do xdotool key $q; sleep 0.8; foto "${N}m$q"; done
    inventario; for k in 0 3 5 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 668 ]; then
    xdotool key 1; sleep 0.5; xdotool mousedown 3; rafaga 8 0.4; xdotool mouseup 3; xdotool key 2; sleep 0.5; xdotool click 3; rafaga2 8 0.5
  elif [ $n -eq 669 ]; then
    xdotool key 1; sleep 0.5; foto "$N"; xdotool click 3; rafaga 6 0.2; sleep 1; xdotool keydown shift; sleep 0.4; xdotool click 3; rafaga2 8 0.2; xdotool keyup shift; xdotool key F5; sleep 0.8; foto "${N}b"; xdotool key F5; sleep 0.6; foto "${N}c"; xdotool key F5
  elif [ $n -eq 670 ]; then
    creativo; foto "$N"; cerrar
  elif [ $n -eq 672 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 34); do sleep 1.4; foto "672_ponder${k}_$t"; done
    done
  elif [ $n -eq 673 ] || [ $n -eq 674 ]; then
    foto "$N"; for q in b c d; do sleep 3.6; foto "${N}$q"; done
  elif [ $n -eq 675 ]; then
    foto "$N"; sleep 3; foto "${N}b"; sleep 3; foto "${N}c"
  elif [ $n -eq 676 ]; then
    rafaga 46 0.75
  elif [ $n -eq 677 ]; then
    rafaga 60 0.8
  elif [ $n -eq 678 ]; then
    sleep 6; xdotool key F5; rafaga 46 0.8; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 680 ]; then
    # el constructor, de verdad: con el teclado, los modelos y la vista previa
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}a"
    k=0; for t in 3 w w 1 w z d d x BackSpace; do xdotool key $t; sleep 0.7; k=$((k + 1)); foto "${N}_t$k"; done
    xdotool mousemove 640 400 mousedown 1; for q in 1 2 3 4; do xdotool mousemove_relative 40 -12; sleep 0.1; done; xdotool mouseup 1; sleep 0.5; foto "${N}b"
    xdotool mousemove 102 42 click 1; sleep 0.7; foto "${N}c"; xdotool mousemove 184 42 click 1; sleep 0.5; xdotool mousemove 120 206 click 1; sleep 0.8; foto "${N}d"
    xdotool mousemove 172 366 click 1; sleep 0.6; foto "${N}e"; xdotool click 1; sleep 1.2; foto "${N}f"; xdotool mousemove 1166 310 click 1; rafaga 26 0.8; xdotool click 1; sleep 1; foto "${N}g"; cerrar
  elif [ $n -eq 682 ]; then
    for q in a b c d e; do foto "${N}$q"; sleep 3.4; done
  elif [ $n -eq 683 ]; then
    rafaga 12 2
  elif [ $n -eq 684 ]; then
    rafaga 18 0.9
  elif [ $n -eq 685 ]; then
    rafaga 3 1; sleep 3; xdotool keydown w; for t in a d a d; do xdotool keydown $t; sleep 0.6; xdotool keyup $t; foto "${N}_k$t"; sleep 1.2; foto "${N}_l$t"; done; xdotool key F5; rafaga2 6 0.8; xdotool keyup w; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 686 ]; then
    rafaga 26 0.9
  elif [ $n -eq 687 ]; then
    foto "$N"; xdotool click 3; sleep 0.5; foto "${N}b"; sleep 0.6; xdotool click 3; rafaga 12 0.25
  elif [ $n -ge 688 ] && [ $n -le 691 ]; then
    xdotool click 3; sleep 1.2; foto "$N"; cerrar
  elif [ $n -eq 692 ]; then
    xdotool key 1; for q in 1 2 3 4 5 6 7 8 9; do xdotool key $q; sleep 0.7; foto "${N}m$q"; done; for q in 3 4; do xdotool key $q; xdotool key F5; sleep 0.8; foto "${N}p$q"; xdotool key F5; sleep 0.6; foto "${N}q$q"; xdotool key F5; done
    inventario; for k in 0 3 7; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 695 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 36); do sleep 1.3; foto "695_ponder${k}_$t"; done
    done
  elif [ $n -eq 697 ]; then
    rafaga 17 1
  elif [ $n -eq 698 ]; then
    rafaga 34 0.8
  elif [ $n -eq 699 ]; then
    rafaga 13 0.9
  elif [ $n -eq 700 ]; then
    rafaga 10 0.8
  elif [ $n -eq 702 ]; then
    # la carrera de verdad: esperar a que se apaguen las luces, salir a tope y coger la primera curva
    k=0; T0=$(date +%s); rafaga 7 1; while [ $(($(date +%s) - T0)) -lt 12 ]; do sleep 0.2; done; foto "${N}b"; xdotool keydown w; rafaga2 4 0.35; xdotool keydown Control_L; sleep 0.5; foto "${N}c"; xdotool keyup Control_L
    for t in a a a a w a w w a a; do [ $t = w ] || xdotool keydown $t; sleep 0.35; [ $t = w ] || xdotool keyup $t; foto "${N}_k$((++k))"; done; xdotool key F5; sleep 0.5
    for t in a w a w w a w w d w; do [ $t = w ] || xdotool keydown $t; sleep 0.35; [ $t = w ] || xdotool keyup $t; foto "${N}_l$((++k))"; done; xdotool keyup w; xdotool key F5; sleep 0.2; xdotool key F5; sleep 6; foto "${N}d"
  elif [ $n -eq 703 ]; then
    T0=$(date +%s); xdotool click 3; sleep 1.5; foto "$N"; xdotool mousemove 540 428 click 1; sleep 1; foto "${N}a"; cerrar; while [ $(($(date +%s) - T0)) -lt 14 ]; do sleep 0.2; done
    foto "${N}b"; xdotool keydown w; sleep 1.7; xdotool keydown d; rafaga 20 0.8; xdotool key F5; sleep 0.5; rafaga2 12 0.8; xdotool keyup d w; xdotool key F5; sleep 0.2; xdotool key F5
    while [ $(($(date +%s) - T0)) -lt 65 ]; do sleep 0.2; done; xdotool click 3; sleep 1.5; foto "${N}c"; cerrar
  elif [ $n -eq 705 ]; then
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; cerrar
  elif [ $n -eq 706 ]; then
    xdotool click 3; sleep 1.3; foto "$N"; xdotool mousemove 782 430 click 1; sleep 0.8; foto "${N}b"; cerrar; rafaga 14 0.35
  elif [ $n -eq 708 ]; then
    xdotool key 1; for q in 1 2 3 4 5 6 7 8 9; do xdotool key $q; sleep 0.7; foto "${N}m$q"; done
    inventario; for k in 0 2 7; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 710 ]; then
    for k in 0 1; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 34); do sleep 1.3; foto "710_ponder${k}_$t"; done
      [ $k = 1 ] || { xdotool key d; for t in $(seq -w 35 68); do sleep 1.3; foto "710_ponder${k}_$t"; done; }
    done
  elif [ $n -eq 711 ]; then
    rafaga 17 0.9
  elif [ $n -eq 712 ]; then
    rafaga 12 0.9
  elif [ $n -eq 713 ]; then
    rafaga 46 1
  elif [ $n -eq 714 ]; then
    rafaga 44 1
  elif [ $n -eq 717 ]; then
    # el tomate a la tabla y el cuchillo; luego, la hamburguesa ingrediente a ingrediente, y el plato
    foto "$N"; xdotool key 2; sleep 0.4; xdotool click 3; sleep 0.8; foto "${N}b"; xdotool key 1; sleep 0.5; for q in 1 2 3 4 5 6; do xdotool click 3; sleep 0.45; foto "${N}_$q"; done
    for q in 3 4 5 6 7; do xdotool key $q; sleep 0.4; xdotool click 3; sleep 0.7; foto "${N}m$q"; done; xdotool key 8; sleep 0.4; xdotool click 3; sleep 0.7; foto "${N}c"
  elif [ $n -eq 718 ]; then
    for q in 1 2 3 4; do xdotool key $q; sleep 0.4; xdotool click 3; sleep 0.7; foto "${N}m$q"; done; xdotool key 5; rafaga 11 1; xdotool click 3; sleep 0.8; foto "${N}b"
  elif [ $n -eq 719 ]; then
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; cerrar
  elif [ $n -eq 720 ]; then
    xdotool click 3; sleep 1.5; foto "$N"; cerrar
  elif [ $n -eq 721 ]; then
    xdotool key 1; xdotool click 3; sleep 1.5; foto "$N"; for p in "480 200" "560 200" "480 260" "560 330"; do xdotool mousemove $p; sleep 0.3; xdotool click 1; sleep 0.8; foto "${N}_${p/ /_}"; done
    # abajo a la izquierda está Fijar: se prueba en unos cuantos sitios
    for y in 480 500 520 540; do xdotool mousemove 480 $y click 1; sleep 0.5; foto "${N}f$y"; done; cerrar; sleep 0.8; foto "${N}b"
  elif [ $n -eq 724 ]; then
    rafaga 17 0.8
  elif [ $n -eq 725 ] || [ $n -eq 726 ]; then
    foto "$N"; xdotool key F5; sleep 0.6; foto "${N}b"; xdotool key F5; sleep 0.6; foto "${N}c"; xdotool keydown s; sleep 0.8; xdotool keyup s; foto "${N}d"; xdotool key F5; sleep 0.4; xdotool keydown space; sleep 0.2; xdotool keyup space; rafaga 7 0.3
  elif [ $n -eq 727 ]; then
    xdotool keydown shift; rafaga 6 0.6; xdotool key F5; sleep 0.4; xdotool key F5; sleep 0.4; rafaga2 5 0.6; xdotool key F5; xdotool keyup shift
  elif [ $n -eq 728 ]; then
    xdotool key F5; sleep 0.4; xdotool keydown space; sleep 0.09; xdotool keyup space; sleep 0.09; xdotool keydown space; sleep 1.4; xdotool keyup space; xdotool keydown w; rafaga 6 0.5; xdotool keyup w; xdotool key F5; sleep 0.4; rafaga2 4 0.5; xdotool key F5
  elif [ $n -eq 729 ]; then
    foto "$N"; for q in 1 2 3; do xdotool click 1; for z in a b c d e; do sleep 0.12; foto "${N}_$q$z"; done; sleep 0.8; done
  elif [ $n -eq 730 ]; then
    foto "$N"; sleep 2; foto "${N}b"
  elif [ $n -eq 732 ]; then
    xdotool key 1; for q in 1 2 3 4 5 6 7 8 9; do xdotool key $q; sleep 0.7; foto "${N}m$q"; done; xdotool key 2; xdotool key F5; sleep 0.6; xdotool key F5; sleep 0.8; foto "${N}p"; xdotool key F5
    inventario; for k in 0 1 5; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 734 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 38); do sleep 1.4; foto "734_ponder${k}_$t"; done
    done
  elif [ $n -eq 735 ]; then
    rafaga 27 0.9
  elif [ $n -eq 736 ]; then
    # se abre la pantalla de la plataforma, se pinta de verde y de vuelta a rojo, y Ponérmelo; al acabar, la Y para quitárselo
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; xdotool mousemove 738 288; sleep 0.3; xdotool click 1; sleep 0.8; foto "${N}c"; xdotool mousemove 678 288 click 1; sleep 0.6; xdotool mousemove 720 426; sleep 0.8; foto "${N}d"
    xdotool mousemove 662 466; sleep 0.3; xdotool click 1; rafaga 34 0.16; sleep 1; foto "${N}e"; sleep 1.2; foto "${N}f"; xdotool key F5; sleep 0.5; foto "${N}g"; xdotool key F5; sleep 0.5; foto "${N}h"; xdotool key F5; sleep 0.5
    xdotool key y; rafaga2 14 0.12
  elif [ $n -eq 737 ]; then
    # despegar y flotar desde fuera; a toda velocidad por dentro, por fuera y de frente; y la visera
    foto "$N"; xdotool key F5; sleep 0.5; foto "${N}b"; xdotool keydown space; sleep 0.09; xdotool keyup space; sleep 0.09; xdotool keydown space; sleep 0.9; xdotool keyup space; rafaga 4 0.3; xdotool key F5; sleep 0.5; foto "${N}c"; xdotool key F5; sleep 0.4; foto "${N}d"
    # con Ctrl pulsado, F5 no hace nada: se suelta antes de cambiar de cámara
    xdotool keydown w; xdotool keydown ctrl; rafaga2 4 0.35; xdotool keyup ctrl; xdotool keyup w; xdotool key F5; sleep 0.3; xdotool keydown ctrl; xdotool keydown w; sleep 1.3; foto "${N}e"; sleep 0.3; foto "${N}f"; sleep 0.3; foto "${N}g"; xdotool keyup ctrl; xdotool keyup w; xdotool key F5; sleep 0.3; xdotool keydown ctrl; xdotool keydown w; sleep 1.3; foto "${N}h"; sleep 0.3; foto "${N}h2"; xdotool keyup ctrl; xdotool keyup w; xdotool key F5; sleep 0.5; foto "${N}i"; xdotool key m; sleep 0.25; foto "${N}j"; sleep 0.6; foto "${N}k"; xdotool key F5
  elif [ $n -eq 738 ]; then
    xdotool key 1; foto "$N"; xdotool click 3; for z in a b c d e; do sleep 0.05; foto "${N}_1$z"; done; sleep 0.5; xdotool mousedown 3; sleep 0.9; foto "${N}_2a"; sleep 0.5; foto "${N}_2b"; xdotool mouseup 3; for z in c d e f; do sleep 0.05; foto "${N}_2$z"; done
    sleep 0.7; xdotool key F5; sleep 0.4; xdotool mousedown 3; sleep 1.2; foto "${N}_3a"; xdotool mouseup 3; for z in b c d e f; do sleep 0.05; foto "${N}_3$z"; done; xdotool key F5; sleep 0.5; xdotool mousedown 3; sleep 1.2; foto "${N}_4a"; xdotool mouseup 3; for z in b c d; do sleep 0.05; foto "${N}_4$z"; done; xdotool key F5
  elif [ $n -eq 739 ]; then
    xdotool key F5; sleep 0.2; xdotool key F5; sleep 0.3; xdotool keydown u; rafaga 12 0.22; xdotool keyup u; xdotool key F5; sleep 2; xdotool key i; for z in a b c d e f g h; do sleep 0.1; foto "${N}_m$z"; done; sleep 4; xdotool key F5; sleep 0.5; xdotool keydown u; rafaga2 12 0.25; xdotool keyup u; sleep 1; xdotool key i; for z in i j k l m n; do sleep 0.12; foto "${N}_m$z"; done; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 740 ]; then
    xdotool key F5; rafaga 45 0.05; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 741 ]; then
    rafaga 50 0.3
  elif [ $n -eq 744 ]; then
    foto "$N"; xdotool mousedown 3; rafaga 5 0.4; xdotool key F5; sleep 0.5; rafaga2 4 0.4; xdotool mouseup 3; sleep 0.4; xdotool key F5; sleep 0.5; foto "${N}b"; xdotool mousedown 3; sleep 0.8; foto "${N}c"; xdotool mouseup 3; xdotool key F5
  elif [ $n -eq 745 ]; then
    foto "$N"; xdotool key F5; sleep 0.5; foto "${N}b"; xdotool key F5; sleep 0.5; foto "${N}c"; xdotool keydown shift; sleep 0.4; foto "${N}d"; sleep 1; foto "${N}e"; xdotool keyup shift; xdotool key F5; sleep 0.4; xdotool keydown shift; sleep 1; foto "${N}f"; xdotool keyup shift
  elif [ $n -eq 746 ]; then
    foto "$N"; xdotool click 1; for z in a b c; do sleep 0.08; foto "${N}_1$z"; done; sleep 0.5; xdotool key F5; sleep 0.5; foto "${N}b"; xdotool click 1; for z in a b c; do sleep 0.08; foto "${N}_2$z"; done; xdotool key F5; sleep 0.5; foto "${N}c"; xdotool key F5; sleep 0.3; xdotool keydown w; sleep 1; foto "${N}d"; xdotool keyup w
  elif [ $n -eq 747 ]; then
    rafaga 20 0.6
  elif [ $n -eq 748 ]; then
    foto "$N"; rafaga 8 1; for z in 1 2 3 4; do xdotool mousedown 3; sleep 1.4; xdotool mouseup 3; sleep 0.1; foto "${N}_t$z"; sleep 0.5; done; rafaga2 14 1
  elif [ $n -eq 749 ]; then
    # mirando hacia él; luego agarrado, de fuera y de dentro, y hacia abajo para posarlo
    rafaga 5 1.1; sleep 2; foto "${N}b"; xdotool key F5; sleep 0.6; rafaga2 6 0.8; for q in 1 2 3; do xdotool mousemove_relative -- 0 260; sleep 0.2; done; for z in c d e f g h i j k l m n o p q r; do sleep 1.4; foto "$N$z"; done; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 750 ]; then
    rafaga 9 0.8; xdotool key F5; sleep 0.5; rafaga2 6 0.8; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 751 ]; then
    rafaga 50 1.15
  elif [ $n -eq 752 ]; then
    xdotool key 1; for q in 1 2 3 4 5 6 7 8 9; do xdotool key $q; sleep 0.7; foto "${N}m$q"; done; xdotool key 1; xdotool key F5; sleep 0.6; xdotool key F5; sleep 0.8; foto "${N}p"; xdotool key F5
    inventario; for k in 0 1 5; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 753 ]; then
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; xdotool mousemove 474 341; sleep 0.4; xdotool click 1; sleep 0.8; foto "${N}c"; cerrar; sleep 1; foto "${N}d"
  elif [ $n -eq 754 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 20); do sleep 1.4; foto "754_ponder${k}_$t"; done
      # la segunda ayuda del traje: volar y disparar
      if [ $k -eq 1 ]; then xdotool key d; for t in $(seq -w 21 46); do sleep 1.4; foto "754_ponder${k}_$t"; done; fi
    done
  elif [ $n -eq 755 ]; then
    # la pregunta, pasar por los dos lados, elegir al alien, la caída y el cuerpo que se junta
    sleep 3; xdotool mousemove 300 300; sleep 1.2; foto "$N"; xdotool mousemove 960 320; sleep 1.5; foto "${N}b"; xdotool mousemove 960 702; sleep 1; foto "${N}c"; xdotool click 1; rafaga 48 0.16; sleep 3; foto "${N}d"; xdotool key F5; sleep 0.5; foto "${N}e"; xdotool key F5; sleep 0.5; foto "${N}f"; xdotool key F5; sleep 0.3
    xdotool keydown s; sleep 2; xdotool keyup s; foto "${N}g"; sleep 3; foto "${N}h"; sleep 5; foto "${N}i"
  elif [ $n -eq 778 ]; then
    # por detrás andando; de lado (andando hacia un lado el cuerpo se gira); corriendo; saltando; agachado; y de frente, quieto y pegando
    xdotool key F5; sleep 0.6; foto "$N"; xdotool keydown w; sleep 0.7; for z in a b c d e f; do foto "${N}_1$z"; sleep 0.05; done; xdotool keyup w; esperar "NADA" 4
    xdotool keydown d; sleep 0.9; for z in a b c d e f g h; do foto "${N}_2$z"; sleep 0.04; done; xdotool keyup d; esperar "NADA" 5
    xdotool keydown w; xdotool keydown Control_L; sleep 0.8; for z in a b c d e f; do foto "${N}_3$z"; sleep 0.04; done; xdotool keydown space; for z in g h i j k l; do foto "${N}_3$z"; sleep 0.06; done; xdotool keyup space; xdotool keyup Control_L; xdotool keyup w; esperar "NADA" 4
    xdotool key F5; sleep 0.5; foto "${N}b"; for z in a b c d e f; do [ $z = a ] && xdotool click 1; foto "${N}_4$z"; sleep 0.03; done; sleep 0.5; xdotool keydown Shift_L; sleep 0.8; foto "${N}_5a"; xdotool keydown d; sleep 0.6; for z in b c d e; do foto "${N}_5$z"; sleep 0.1; done; xdotool keyup d; xdotool keyup Shift_L; xdotool keydown space; sleep 0.15; for z in a b c d e; do foto "${N}_6$z"; sleep 0.05; done; xdotool keyup space; xdotool key F5
  elif [ $n -eq 779 ]; then
    # desde los ojos: quieto, andando y pegando; con armadura y espada; volando; montado; y la pantalla
    foto "$N"; sleep 1.5; foto "${N}b"; xdotool keydown w; sleep 0.5; for z in a b c; do foto "${N}_1$z"; sleep 0.15; done; xdotool keyup w; for v in 1 2 3 4; do xdotool click 1; sleep 0.0$((v * 2)); for z in d e f; do foto "${N}_1$z$v"; done; sleep 0.8; done; esperar "NADA" 7
    foto "${N}c"; xdotool key F5; sleep 0.4; foto "${N}d"; xdotool keydown d; sleep 0.7; for z in a b c d; do foto "${N}_2$z"; sleep 0.06; done; xdotool keyup d; xdotool click 1; for z in e f g; do foto "${N}_2$z"; sleep 0.04; done; esperar "NADA" 8
    xdotool key space; sleep 0.12; xdotool key space; sleep 0.1; xdotool keydown space; sleep 0.8; xdotool keyup space; sleep 1; foto "${N}e"; xdotool keydown w; sleep 1; for z in a b c; do foto "${N}_3$z"; sleep 0.1; done; xdotool keyup w; esperar "NADA" 9
    foto "${N}f"; xdotool key F5; sleep 0.4; foto "${N}g"; xdotool key F5; esperar "NADA" 9
    xdotool key c; sleep 1.2; xdotool mousemove 740 546 click 1; sleep 0.8; foto "${N}h"; sleep 11; xdotool mousemove 740 546 click 1; sleep 0.5; foto "${N}i"; cerrar
  elif [ $n -eq 780 ]; then
    foto "$N"; sleep 2; for z in a b c d e f g h; do foto "${N}_1$z"; sleep 0.7; done; esperar "P780b" 40; sleep 1.5; for z in a b c d e f; do foto "${N}_2$z"; sleep 0.5; done; esperar "P780c" 40; sleep 1.5; for z in a b c; do foto "${N}_3$z"; sleep 0.8; done
    esperar "P780d" 40; sleep 1; for z in a b c d e f g h i j k l; do foto "${N}_4$z"; sleep 0.6; done; esperar "P780e" 40; sleep 1; for z in a b c d; do foto "${N}_5$z"; sleep 0.3; done; esperar "P780f" 40; sleep 1.5; foto "${N}_6a"; sleep 2; foto "${N}_6b"
  elif [ $n -eq 783 ]; then
    foto "$N"; sleep 1; foto "${N}a"; esperar "P783b" 40; sleep 1; foto "${N}b"; esperar "P783c" 40; for z in a b c d e f g h i j k l m n o p; do foto "${N}_1$z"; sleep 0.35; done; esperar "P783d" 40; sleep 1; for z in a b c d e f g h i j; do foto "${N}_2$z"; sleep 0.45; done
    esperar "P783e" 40; sleep 0.6; for z in a b c d e f g h i j k l m n; do foto "${N}_3$z"; sleep 0.15; done; esperar "P783f" 40; sleep 0.6; for z in a b c d e f g h i j k l; do foto "${N}_4$z"; sleep 0.15; done
    esperar "P783g" 40; sleep 0.5; for z in a b c d e f g h; do foto "${N}_5$z"; sleep 0.6; done; esperar "P783h" 40; sleep 1; for z in a b c d e; do foto "${N}_6$z"; sleep 0.5; done; esperar "P783i" 40; sleep 1; for z in a b c d e; do foto "${N}_7$z"; sleep 0.5; done; esperar "P783j" 40; sleep 1.5; foto "${N}_8"
  elif [ $n -eq 784 ]; then
    sleep 3; xdotool click 3; sleep 1.2; xdotool mousemove 760 189 click 1; sleep 2.5; foto "$N"; xdotool mousemove 748 280 click 1; sleep 1; foto "${N}a"; for q in 1 2 3; do xdotool click 5; sleep 0.2; done; sleep 0.5; foto "${N}b"; for q in 1 2 3 4 5; do xdotool mousemove 450 360 click 4; sleep 0.2; done; sleep 1; foto "${N}c"
    xdotool mousemove 908 534 click 1; sleep 1; foto "${N}d"; xdotool click 1; sleep 0.6; xdotool mousemove 718 534 click 1; sleep 1.5; foto "${N}e"; cerrar; sleep 0.6; xdotool click 3; sleep 1; xdotool mousemove 560 189 click 1; sleep 1.5; foto "${N}f"; xdotool mousemove 672 189 click 1; sleep 1; foto "${N}f2"; cerrar
    esperar "P784b" 50; sleep 1.5; xdotool click 3; sleep 1.5; foto "${N}g"; sleep 1.5; foto "${N}h"; cerrar; esperar "P784c" 40; sleep 1; xdotool click 3; sleep 1.5; foto "${N}i"; xdotool mousemove 532 226; sleep 0.6; foto "${N}j"; xdotool mousemove 680 250; sleep 0.5; foto "${N}j2"; cerrar
    esperar "P784d" 40; sleep 1; xdotool click 3; sleep 1.5; foto "${N}k"; sleep 1; foto "${N}l"; cerrar; esperar "P784e" 40; sleep 1; xdotool click 3; sleep 1; foto "${N}m"; xdotool click 3; sleep 1; foto "${N}n"
  elif [ $n -eq 785 ]; then
    inventario; xdotool mousemove 497 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
    for t in $(seq -w 1 48); do sleep 1; foto "785_ponder1_$t"; done; cerrar; cerrar; sleep 1; inventario; xdotool mousemove 533 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w; for t in $(seq -w 1 52); do sleep 1; foto "785_ponder2_$t"; done
  elif [ $n -eq 786 ]; then
    sleep 1; for z in a b c d e f g h i j k l; do foto "${N}_1$z"; sleep 1.3; done; esperar "P786b" 40; sleep 1; for z in a b c d e f g h i j; do foto "${N}_2$z"; sleep 1; done; esperar "P786b2" 40; sleep 1; for z in a b c d; do foto "${N}_3$z"; sleep 1; done; esperar "P786c" 40; sleep 1; xdotool click 3; sleep 1.5; foto "${N}c"; sleep 1.5; foto "${N}c2"; cerrar
    esperar "P786d" 40; sleep 1.5; foto "${N}d"; esperar "P786e" 40; sleep 4; foto "${N}e"; sleep 2; foto "${N}e2"; esperar "P786f" 40; sleep 1; xdotool click 3; sleep 1.5; foto "${N}f"; xdotool mousemove 404 480; sleep 0.6; foto "${N}f2"; xdotool mousemove 560 189 click 1; sleep 2.5; foto "${N}g"; xdotool mousemove 434 386 click 1; sleep 3.5; foto "${N}h"; xdotool mousemove 310 454 click 1; sleep 7; foto "${N}i"; xdotool mousemove 496 386 click 1; sleep 7; foto "${N}j"; cerrar
  elif [ $n -eq 787 ]; then
    for q in a b c d e f g h i; do esperar "P787$q" 40; sleep 2; foto "${N}$q"; sleep 1.5; foto "${N}${q}2"; done; esperar "P787j" 40; sleep 1; xdotool click 3; sleep 1.2; xdotool mousemove 560 189 click 1; sleep 1.5; xdotool mousemove 310 454 click 1; sleep 3; foto "${N}j"; xdotool mousemove 740 528 click 1; sleep 3; foto "${N}j2"; cerrar; sleep 4; xdotool click 3; sleep 1; xdotool mousemove 560 189 click 1; sleep 1; xdotool mousemove 310 454 click 1; sleep 1; foto "${N}k"
  elif [ $n -eq 788 ]; then
    sleep 3; foto "$N"; esperar "P788b" 40; for z in a b c d e f g h i j k l; do foto "${N}_1$z"; sleep 0.6; done; esperar "P788c" 40; for z in a b c d e f g h i j k l m n; do foto "${N}_2$z"; sleep 0.7; done; esperar "P788d" 40; for z in a b c d e f g h i j k l; do foto "${N}_3$z"; sleep 0.6; done; esperar "P788e" 40; sleep 2; foto "${N}e"; sleep 10; foto "${N}e2"; sleep 10; foto "${N}e3"; esperar "P788f" 40; sleep 1; foto "${N}f"
  elif [ $n -eq 789 ]; then
    foto "$N"; esperar "P789b" 40; for z in a b c d e f g h i j k l; do foto "${N}_1$z"; sleep 0.6; done; for q in c d e; do esperar "P789$q" 40; sleep 1.2; foto "${N}$q"; done
  elif [ $n -eq 790 ]; then
    xdotool click 3; sleep 1; foto "$N"; cerrar; esperar "P790a" 40; sleep 0.5; foto "${N}a"; xdotool key F5; for z in a b c d e f g h i j; do foto "${N}_1$z"; sleep 0.4; done; xdotool keydown w; sleep 0.8; for z in a b c d e f g h i j k l m n; do foto "${N}_2$z"; sleep 0.3; done; xdotool keyup w; esperar "P790b" 40; sleep 1; xdotool click 1; for z in a b c d e f g h i j k l; do foto "${N}_3$z"; sleep 0.12; done; xdotool key F5; sleep 0.3; xdotool key F5; sleep 0.6; foto "${N}b"; xdotool keydown w; for z in a b c d e f; do foto "${N}_4$z"; sleep 0.4; done; xdotool keyup w; sleep 0.5; xdotool click 1; for z in a b c d e f g h; do foto "${N}_5$z"; sleep 0.12; done; esperar "P790c" 60; sleep 3; xdotool keydown s; sleep 1.2; xdotool keyup s; sleep 2; foto "${N}c"; sleep 2; foto "${N}c2"
  elif [ $n -eq 791 ]; then
    sleep 3; xdotool key F5; for z in a b c d e f g h; do foto "${N}_1$z"; sleep 0.5; done; esperar "P791b" 40; xdotool key Shift_L; sleep 0.1; xdotool keydown Shift_L; sleep 0.3; xdotool keyup Shift_L; for z in a b c d e f g h i j; do foto "${N}_2$z"; sleep 0.5; done; xdotool key F5; sleep 0.3; xdotool key F5; esperar "P791c" 40; for z in a b c d e f g h; do foto "${N}_3$z"; sleep 0.8; done
  elif [ $n -eq 792 ] || [ $n -eq 793 ]; then
    inventario; xdotool mousemove 497 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
    for t in $(seq -w 1 52); do sleep 1; foto "${n}_ponder1_$t"; done; cerrar; cerrar; sleep 1; inventario; xdotool mousemove 533 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w; [ $n -eq 793 ] && for t in 1 2 3 4 5 6 7 8 9; do sleep 0.8; xdotool key d; done; for t in $(seq -w 1 62); do sleep 1; foto "${n}_ponder2_$t"; done
  elif [ $n -eq 781 ]; then
    foto "$N"; esperar "P781b" 40; sleep 1; foto "${N}b"; esperar "P781c" 40; sleep 1; xdotool click 3; sleep 1.2; foto "${N}c"; xdotool mousemove 560 189 click 1; sleep 2.5; foto "${N}d"; xdotool mousemove 478 264 click 1; sleep 4; foto "${N}e"
    xdotool mousemove 672 189 click 1; sleep 1.5; foto "${N}f"; xdotool type --delay 60 "lingote"; sleep 0.5; foto "${N}g"; cerrar
    esperar "P781d" 40; sleep 1; xdotool click 3; sleep 1.5; foto "${N}h"; xdotool mousemove 740 285; sleep 0.5; foto "${N}i"; cerrar; esperar "P781e" 40; sleep 1; xdotool click 3; sleep 1.5; foto "${N}j"; cerrar
    esperar "P781f" 40; sleep 1; xdotool click 3; sleep 1.5; foto "${N}k"; sleep 2; foto "${N}l"; xdotool type --delay 60 "piston"; sleep 0.5; xdotool mousemove 284 274 click 1; sleep 0.5; foto "${N}m0"; xdotool mousemove 717 323 click 1; sleep 1.5; foto "${N}m"; cerrar
  elif [ $n -eq 756 ]; then
    foto "$N"; xdotool key F5; sleep 0.5; foto "${N}b"; xdotool keydown w; sleep 0.9; foto "${N}c"; xdotool keyup w; xdotool key F5; sleep 0.5; foto "${N}d"; xdotool click 1; sleep 0.1; foto "${N}e"; sleep 5.5; rafaga 12 2.1; xdotool key F5
  elif [ $n -eq 757 ]; then
    foto "$N"; xdotool keydown r; rafaga 16 0.18; xdotool keyup r; sleep 0.5; xdotool key F5; xdotool keydown r; rafaga2 14 0.25; xdotool keyup r; xdotool key F5; sleep 0.3; xdotool key F5; sleep 3; foto "${N}b"; esperar "NADA" 7; xdotool keydown r; for z in a b c d e f g h i j k l m n; do foto "${N}_t$z"; sleep 0.3; done; xdotool keyup r
  elif [ $n -eq 758 ]; then
    foto "$N"; xdotool click 3; for z in a b c d e f g h; do sleep 0.1; foto "${N}_1$z"; done; sleep 4; xdotool key F5; sleep 1.5; xdotool click 3; for z in a b c d e f g h; do sleep 0.1; foto "${N}_2$z"; done
    esperar "NADA" 7; xdotool click 3; for z in a b c d e f g h; do sleep 0.15; foto "${N}_3$z"; done; xdotool key F5; sleep 0.2; xdotool key F5; sleep 0.4; foto "${N}_3i"; xdotool click 3; for z in j k l; do sleep 0.15; foto "${N}_3$z"; done; xdotool key F5; esperar "NADA" 6
    xdotool click 3; for z in a b c d e f g h i; do sleep 0.12; foto "${N}_4$z"; done; xdotool key F5; sleep 0.2; xdotool key F5; esperar "NADA" 7; xdotool click 3; for z in a b c d e f g h i; do sleep 0.12; foto "${N}_5$z"; done
  elif [ $n -eq 759 ]; then
    foto "$N"; xdotool key c; sleep 1.2; foto "${N}b"; xdotool mousemove 585 200 click 1; sleep 0.8; foto "${N}c"; xdotool mousemove 660 540 click 1; sleep 0.8; foto "${N}d"; xdotool mousemove 980 620; sleep 0.8; foto "${N}e"; cerrar; sleep 0.5
    xdotool keydown c; sleep 1.2; foto "${N}f"; xdotool mousemove 690 250; sleep 0.5; foto "${N}g"; xdotool mousemove 560 460; sleep 0.5; foto "${N}h"; xdotool keyup c; sleep 1; foto "${N}i"
  elif [ $n -eq 760 ]; then
    foto "$N"; xdotool key c; sleep 1; foto "${N}b"; cerrar; sleep 3.5; rafaga 12 0.35
  elif [ $n -eq 761 ]; then
    for q in 1 2 3 4; do xdotool key $q; sleep 0.9; foto "${N}m$q"; done; sleep 3; foto "$N"; sleep 3; foto "${N}b"; sleep 2; foto "${N}c"; inventario; for k in 0 1 2 3 4; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
    xdotool key 1; xdotool mousedown 3; sleep 3; xdotool mouseup 3; foto "${N}d"; sleep 4; foto "${N}e"
  elif [ $n -eq 762 ]; then
    foto "$N"; xdotool key F5; sleep 0.3; xdotool key F5; rafaga 32 0.9; xdotool key F5; sleep 0.4; foto "${N}b"; xdotool key c; sleep 1.2; xdotool mousemove 972 542; sleep 0.8; foto "${N}c"; xdotool mousemove 870 190 click 1; sleep 0.8; foto "${N}d"; cerrar
  elif [ $n -eq 763 ]; then
    # dos toques de agacharse
    foto "$N"; xdotool key F5; sleep 0.5; agachate() { for z in 1 2; do xdotool keydown Shift_L; sleep 0.1; xdotool keyup Shift_L; sleep 0.1; done; }
    agachate; rafaga 8 0.1; xdotool keydown w; rafaga2 18 0.28; xdotool keyup w; sleep 0.5; foto "${N}b"; xdotool key F5; sleep 0.2; xdotool key F5; sleep 0.5; foto "${N}c"
    esperar "NADA" 5; foto "${N}d"; xdotool keydown w; for z in a b c d e f g h; do sleep 0.25; foto "${N}_r$z"; done; xdotool keyup w; xdotool key F5; sleep 0.4; foto "${N}e"; esperar "NADA" 5; foto "${N}f"; xdotool click 3; for z in a b c d e f; do sleep 0.1; foto "${N}_s$z"; done; xdotool key F5; sleep 0.2; xdotool key F5
  elif [ $n -eq 765 ]; then
    foto "$N"; xdotool key F5; rafaga 10 1.4; xdotool key F5; sleep 0.3; rafaga2 10 1.4; xdotool key F5; sleep 2.5; foto "${N}b"
    xdotool key c; sleep 1.2; foto "${N}c"; xdotool mousemove 640 158 click 1; sleep 1; foto "${N}d"; xdotool mousemove 380 250 click 1; sleep 0.8; foto "${N}e"; xdotool mousemove 480 340 click 1; sleep 0.8; foto "${N}f"; cerrar
    sleep 0.5; xdotool keydown c; sleep 1.2; foto "${N}g"; xdotool keyup c; sleep 0.6; foto "${N}h"; cerrar
  elif [ $n -eq 766 ]; then
    foto "$N"; xdotool key F5; sleep 0.6; xdotool click 3; for z in a b c d e f; do sleep 0.12; foto "${N}_1$z"; done; sleep 3.2; xdotool keydown w; for z in a b c d e f g h i; do sleep 0.3; foto "${N}_2$z"; done; xdotool keyup w; esperar "NADA" 7; foto "${N}b"; xdotool click 3; for z in a b c d e f g h i j k l; do sleep 0.14; foto "${N}_3$z"; done; sleep 2; foto "${N}c"
  elif [ $n -eq 767 ]; then
    foto "$N"; xdotool click 3; rafaga 24 0.2; xdotool key F5; esperar "NADA" 6; foto "${N}b"; rafaga2 48 0.16; sleep 2; foto "${N}c"
  elif [ $n -eq 769 ]; then
    # la rueda (las crías quedan justo abajo), su pantalla, hacer cinco y mandarlas
    foto "$N"; xdotool keydown c; sleep 1.2; foto "${N}b"; xdotool mousemove 640 462; sleep 0.5; foto "${N}c"; xdotool keyup c; sleep 1; foto "${N}d"; for z in 1 2 3 4 5; do xdotool mousemove 386 336 click 1; sleep 0.5; xdotool mousemove 386 300; sleep 0.2; done; sleep 0.6; foto "${N}e"
    xdotool mousemove 664 236; sleep 0.7; foto "${N}f"; cerrar; sleep 0.6; foto "${N}g"; xdotool key F5; sleep 0.4; foto "${N}h"; xdotool key F5; sleep 0.4; foto "${N}i"; xdotool key F5; esperar "NADA" 2; rafaga 34 0.7
  elif [ $n -eq 770 ]; then
    foto "$N"; sleep 3.5; foto "${N}b"; sleep 3; foto "${N}c"; sleep 3; foto "${N}d"; xdotool click 3; sleep 1.5; foto "${N}e"; xdotool mousemove 540 512 click 1; sleep 2.5; foto "${N}f"; sleep 3; xdotool mousemove 540 316 click 1; sleep 0.8; xdotool mousemove 876 530; sleep 0.6; foto "${N}g"; xdotool click 1; sleep 1; foto "${N}h"; sleep 2; foto "${N}i"; cerrar
    esperar "NADA" 2; rafaga 8 1.2; esperar "NADA" 3; xdotool click 3; sleep 1.5; foto "${N}j"; xdotool mousemove 876 530 click 1; sleep 1.5; foto "${N}k"; cerrar; sleep 1; foto "${N}l"
  elif [ $n -eq 771 ]; then
    foto "$N"; sleep 4; foto "${N}b"; sleep 3; foto "${N}c"
  elif [ $n -eq 772 ]; then
    rafaga 16 0.35; xdotool key F5; rafaga2 40 0.35; xdotool key F5; sleep 0.2; xdotool key F5; sleep 0.4; foto "${N}b"; sleep 1; foto "${N}c"
  elif [ $n -eq 773 ]; then
    foto "$N"; sleep 4.5; foto "${N}b"; sleep 3; foto "${N}c"; sleep 3; foto "${N}d"; sleep 1; rafaga 16 0.5; rafaga2 40 0.45
  elif [ $n -eq 774 ]; then
    foto "$N"; sleep 2; rafaga 44 0.35
  elif [ $n -eq 775 ]; then
    xdotool key F5; rafaga 10 0.3; sleep 1; xdotool click 3; for z in a b c d e f g h; do sleep 0.12; foto "${N}_1$z"; done; xdotool keydown w; sleep 0.8; foto "${N}b"; xdotool keyup w; esperar "NADA" 3; xdotool key F5; sleep 0.2; xdotool key F5; sleep 0.5; foto "${N}c"; xdotool click 3; for z in a b c d e f g; do sleep 0.12; foto "${N}_2$z"; done
    esperar "NADA" 4; xdotool key F5; xdotool keydown Shift_L; sleep 0.3; xdotool click 3; for z in a b c d e f g h; do sleep 0.12; foto "${N}_3$z"; done; xdotool keyup Shift_L; esperar "NADA" 4; xdotool key F5; sleep 0.8; foto "${N}d"; xdotool keydown w; sleep 0.9; foto "${N}e"; xdotool keyup w; xdotool click 1; sleep 0.15; foto "${N}f"; sleep 1; xdotool keydown c; sleep 1; foto "${N}g"; xdotool keyup c; sleep 0.4; rafaga2 14 0.5
    xdotool key F5
  elif [ $n -eq 776 ] || [ $n -eq 777 ]; then
    inventario; for k in 0 1 2 3 4 5; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; xdotool mousemove 497 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w; for q in $(seq 1 $(((n - 776) * 2 + 5))); do xdotool key d; sleep 1.5; done
    for t in $(seq -w 1 46); do sleep 1; foto "${N}_ponder1_$t"; done; xdotool key d; for t in $(seq -w 1 46); do sleep 1.1; foto "${N}_ponder2_$t"; done
  elif [ $n -eq 782 ]; then
    inventario; xdotool mousemove 497 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
    for t in $(seq -w 1 42); do sleep 1; foto "782_ponder1_$t"; done; xdotool key d; for t in $(seq -w 1 36); do sleep 1; foto "782_ponder2_$t"; done
  elif [ $n -eq 768 ]; then
    inventario; xdotool mousemove 497 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w; for q in 1 2 3; do xdotool key d; sleep 1.5; done
    for t in $(seq -w 1 46); do sleep 1.2; foto "768_ponder3_$t"; done; xdotool key d; for t in $(seq -w 1 44); do sleep 0.9; foto "768_ponder4_$t"; done
  elif [ $n -eq 764 ]; then
    # la semilla tiene las tres ayudas: se pasa a la siguiente con la D
    inventario; xdotool mousemove 497 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
    for t in $(seq -w 1 26); do sleep 1.4; foto "764_ponder0_$t"; done; xdotool key d; for t in $(seq -w 1 28); do sleep 1.4; foto "764_ponder1_$t"; done; xdotool key d; for t in $(seq -w 1 40); do sleep 1; foto "764_ponder2_$t"; done
  elif [ $n -ge 624 ] && [ $n -le 630 ]; then
    foto "$N"; sleep 4; foto "${N}b"
  elif [ $n -eq 632 ]; then
    rafaga 7 1.3
  elif [ $n -eq 633 ]; then
    rafaga 34 0.9
  elif [ $n -eq 635 ]; then
    # hacia delante por la colina: desde dentro y desde fuera
    foto "$N"; xdotool keydown w; rafaga 6 1; xdotool key F5; sleep 0.7; rafaga2 9 0.9; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool keyup w; xdotool key F5; sleep 0.4
  elif [ $n -eq 636 ]; then
    # hacia abajo hasta salir por el techo de la caverna, y el paracaídas
    foto "$N"; xdotool keydown w; rafaga 12 1; xdotool key F5; sleep 0.5; rafaga2 40 0.9; xdotool keyup w; xdotool key F5; sleep 0.3; xdotool key F5; sleep 0.8; foto "${N}b"
  elif [ $n -eq 637 ]; then
    foto "$N"; xdotool keydown w; xdotool key F5; sleep 0.8; rafaga 8 1; xdotool keyup w; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 640 ]; then
    foto "$N"; sleep 9; foto "${N}b"
  elif [ $n -eq 641 ]; then
    for q in 1 2 3 4 5 6; do xdotool key $q; sleep 0.8; foto "${N}m$q"; done
    inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 642 ]; then
    xdotool key 1; sleep 0.6; foto "$N"; xdotool click 3; rafaga 9 0.25; sleep 2.5; xdotool keydown shift; sleep 0.5; xdotool click 3; sleep 0.8; foto "${N}b"; xdotool keyup shift; sleep 1; foto "${N}c"
  elif [ $n -eq 644 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 30); do sleep 1.4; foto "644_ponder${k}_$t"; done
    done
  elif [ $n -eq 623 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 24); do sleep 1.5; foto "623_ponder${k}_$t"; done
    done
  elif [ $n -eq 601 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 22); do sleep 1.5; foto "601_ponder${k}_$t"; done
    done
  elif [ $n -eq 31 ]; then
    # se sienta en la torreta tripulada y dispara
    foto "${N}_antes"; xdotool click 3; sleep 1.5; foto "$N"; xdotool mousedown 1; sleep 1; foto "${N}b"; sleep 1.3; foto "${N}c"; xdotool mouseup 1
  elif [ $n -eq 32 ]; then
    # desde fuera, y se baja agachándose
    xdotool key F5; sleep 0.7; foto "$N"; xdotool key F5; sleep 0.4; xdotool key F5; sleep 0.4
    xdotool keydown shift; sleep 0.6; xdotool keyup shift; sleep 0.6; foto "${N}b"
  elif [ $n -eq 28 ] || [ $n -eq 29 ] || [ $n -eq 30 ]; then
    for q in a b c d e f; do foto "${N}$q"; sleep 0.4; done
  elif [ $n -eq 39 ]; then
    xdotool keydown shift; sleep 0.5; xdotool click 3; sleep 0.5; xdotool keyup shift; sleep 1.5; foto "$N"; cerrar
  elif { [ $n -ge 36 ] && [ $n -le 40 ]; } || { [ $n -ge 10 ] && [ $n -le 18 ]; }; then
    xdotool click 3; sleep 2; foto "$N"; cerrar
  elif [ $n -eq 19 ]; then
    creativo
    cerrar
  elif [ $n -eq 70 ]; then
    for k in $(seq 0 8); do
      inventario
      # los 9 de la barra (la ventana sale con la interfaz a escala 2)
      xdotool mousemove $((497 + k * 36)) 502; sleep 1
      xdotool keydown w; sleep 4; xdotool keyup w
      # la última, la que más se mueve, foto a foto
      if [ $k -lt 8 ]; then for t in 1 2 3 4; do sleep 5; foto "70_ponder${k}_$t"; done
      else for t in $(seq -w 1 26); do sleep 0.7; foto "70_ponder${k}_$t"; done; fi
    done
  elif [ $n -eq 71 ]; then
    for k in $(seq 0 10); do
      inventario
      # los 9 de la barra y los dos primeros de la fila de arriba
      if [ $k -lt 9 ]; then xdotool mousemove $((497 + k * 36)) 502; else xdotool mousemove $((497 + (k - 9) * 36)) 386; fi
      sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in 1 2 3 4 5 6 7; do sleep 3.6; foto "71_ponder$(printf '%02d' $k)_$t"; done
    done
  elif [ $n -eq 110 ]; then
    foto "$N"; sleep 3; foto "${N}b"
  elif [ $n -eq 111 ] || [ $n -eq 112 ]; then
    # la segunda estación de la lista; la vuelta, vista desde fuera
    [ $n -eq 112 ] && { xdotool key F5; sleep 0.5; }
    xdotool click 3; sleep 1.5; foto "$N"; xdotool mousemove 640 346; sleep 0.4; foto "${N}b"; xdotool click 1; rafaga 16 0.1
    [ $n -eq 112 ] && { xdotool key F5; sleep 0.3; xdotool key F5; }
  elif [ $n -eq 114 ]; then
    xdotool click 3; sleep 1.5; foto "$N"; cerrar; foto "${N}b"
  elif [ $n -eq 117 ]; then
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; xdotool click 3; sleep 1.5; foto "${N}c"; xdotool mousemove 1200 675; sleep 0.5; foto "${N}d"; cerrar; foto "${N}e"
  elif [ $n -eq 118 ]; then
    inventario; for k in 0 1 2 3 4 5; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done
  elif [ $n -eq 119 ]; then
    for k in $(seq 0 8); do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in 1 2 3 4 5 6 7 8; do sleep 3.2; foto "119_ponder${k}_$t"; done
    done
  elif [ $n -eq 326 ] || [ $n -eq 337 ]; then
    sleep 13; foto "$N"
  elif [ $n -eq 327 ] || [ $n -eq 338 ] || [ $n -eq 342 ]; then
    rafaga 10 1.1
  elif [ $n -eq 328 ] || [ $n -eq 329 ]; then
    sleep 3; rafaga 9 1.2
  elif [ $n -eq 330 ]; then
    # la nave: por dentro, disparando, y por fuera
    foto "$N"; xdotool keydown w; sleep 1.2; xdotool keyup w; sleep 1; foto "${N}b"; xdotool mousedown 1; rafaga 10 0.4; xdotool keydown w; sleep 1; xdotool keyup w; rafaga2 4 0.4
    xdotool key F5; sleep 0.8; for q in 1 2 3 4; do sleep 0.35; foto "${N}_f$q"; done; xdotool mouseup 1; xdotool key F5; sleep 0.8; foto "${N}c"; xdotool key F5; sleep 0.5
  elif [ $n -eq 331 ]; then
    rafaga 16 0.5; xdotool key F5; sleep 0.6; for q in 1 2 3 4 5 6; do sleep 0.5; foto "${N}_f$q"; done; xdotool key F5; sleep 0.4; xdotool key F5
  elif [ $n -eq 334 ]; then
    inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 339 ]; then
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; cerrar
  elif [ $n -eq 341 ]; then
    sleep 3; rafaga 16 1.4
  elif [ $n -eq 343 ]; then
    # se elige Marte (el segundo de la lista); abrirlo, en la 344
    sleep 9; foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; xdotool mousemove 550 314; sleep 0.4; xdotool click 1; sleep 0.8; foto "${N}c"; xdotool mousemove 530 538; sleep 0.8; foto "${N}d"; cerrar
  elif [ $n -eq 344 ]; then
    foto "$N"; rafaga 60 0.2
  elif [ $n -eq 346 ]; then
    foto "$N"; xdotool keydown w; rafaga 12 0.35; xdotool keyup w; sleep 6; foto "${N}b"; for q in 1 2 3 4 5; do xdotool mousemove_relative 250 0; sleep 0.5; foto "${N}_g$q"; done
  elif [ $n -eq 347 ]; then
    rafaga 44 0.3
  elif [ $n -eq 387 ]; then
    rafaga 14 0.7
  elif [ $n -eq 388 ] || [ $n -eq 393 ] || [ $n -eq 396 ]; then
    sleep 1; foto "$N"; sleep 1; rafaga 24 0.35
  elif [ $n -eq 389 ]; then
    sleep 3; foto "$N"; xdotool keydown w; sleep 3; foto "${N}b"; xdotool click 3; sleep 0.6; foto "${N}c"; sleep 0.4; foto "${N}d"
    xdotool key F5; sleep 1; foto "${N}e"; xdotool keydown a; sleep 3; foto "${N}f"; xdotool keyup a; xdotool keyup w; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 400 ]; then
    # la pantalla: sin equipo, unido, con otro color; y al salir, una foto con el nombre
    xdotool click 3; sleep 1.5; foto "$N"; xdotool mousemove 467 538; sleep 0.4; xdotool click 1; sleep 1; foto "${N}b"; xdotool mousemove 597 224; sleep 0.4; xdotool click 1; sleep 0.8; foto "${N}c"; xdotool mousemove 700 480; sleep 0.5; foto "${N}d"; cerrar
  elif [ $n -eq 401 ]; then
    rafaga 6 0.6
  elif [ $n -eq 402 ]; then
    rafaga 16 0.55
  elif [ $n -eq 403 ] || [ $n -eq 404 ]; then
    sleep 1; rafaga 4 1.3
  elif [ $n -eq 405 ]; then
    rafaga 28 1
  elif [ $n -eq 406 ]; then
    foto "${N}a"; xdotool click 3; sleep 1.5; foto "$N"; cerrar
  elif [ $n -eq 407 ]; then
    foto "${N}a"; xdotool mousedown 1; rafaga 6 0.35; xdotool mouseup 1; xdotool mousedown 3; sleep 0.6; foto "${N}b"; xdotool mouseup 3
  elif [ $n -eq 408 ]; then
    rafaga 34 0.6
  elif [ $n -eq 409 ]; then
    rafaga 34 1
  elif [ $n -eq 410 ]; then
    foto "$N"; sleep 3; inventario; for k in 0 1; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 395 ] || [ $n -eq 397 ]; then
    rafaga 26 0.8
  elif [ $n -eq 398 ]; then
    foto "$N"; xdotool click 1; sleep 0.15; foto "${N}b"; sleep 0.2; foto "${N}c"; sleep 3
    inventario; for k in 0 1 2 3 4 5 6; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
    for k in 3 4 2; do xdotool key $k; sleep 0.8; foto "${N}m$k"; done
  elif [ $n -eq 362 ]; then
    # la consola: el diario, el botón rojo y Argos levantándose
    xdotool click 3; sleep 4; foto "$N"; xdotool mousemove 420 292 click 1; sleep 4; foto "${N}b"; xdotool mousemove 800 498; sleep 0.5; foto "${N}c"; xdotool click 1; rafaga 16 0.4
  elif [ $n -ge 363 ] && [ $n -le 368 ]; then
    sleep 1.6; rafaga 26 0.3
  elif [ $n -eq 369 ]; then
    foto "$N"; xdotool mousedown 3; sleep 1; foto "${N}b"; sleep 1; foto "${N}c"; xdotool mouseup 3; sleep 0.5; xdotool key F5; sleep 0.5; xdotool mousedown 3; sleep 1; foto "${N}d"; xdotool mouseup 3
    xdotool key F5; sleep 0.3; xdotool key F5; sleep 0.4; xdotool key 3; sleep 0.6; foto "${N}e"; xdotool key e; sleep 1.5; foto "${N}f"; cerrar
  elif [ $n -eq 374 ]; then
    foto "${N}a"; xdotool click 3; sleep 3; foto "$N"; cerrar
  elif [ $n -eq 377 ]; then
    # montado en la que vuela
    foto "$N"; xdotool key F5; sleep 0.6; foto "${N}b"; xdotool keydown space; sleep 2.5; foto "${N}c"; xdotool keydown w; sleep 1.5; foto "${N}d"; xdotool keyup w; xdotool keyup space; sleep 0.5; foto "${N}e"; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 378 ]; then
    foto "$N"; xdotool click 1; rafaga 8 0.15
  elif [ $n -eq 383 ]; then
    for k in 0 1 2; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 36); do sleep 1.9; foto "383_ponder${k}_$t"; done
    done
  elif [ $n -eq 350 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 32); do sleep 1.9; foto "350_ponder${k}_$t"; done
    done
  elif [ $n -eq 276 ]; then
    foto "$N"; rafaga 5 2.5
  elif [ $n -eq 277 ]; then
    rafaga 8 1
  elif [ $n -eq 278 ]; then
    # el menú, y un poco de cada juego: con las flechas y el espacio
    xdotool click 3; sleep 1.5; foto "$N"
    for k in 0 1 2 3; do
      foto "${N}_${k}menu"; xdotool key space; sleep 1.2; foto "${N}_${k}a"
      for q in b c d; do xdotool keydown Right; sleep 0.35; xdotool keyup Right; xdotool key space; sleep 0.2; xdotool keydown Down; sleep 0.3; xdotool keyup Down; xdotool keydown Left; sleep 0.25; xdotool keyup Left; foto "${N}_$k$q"; done
      xdotool key Escape; sleep 0.4; xdotool key Down; sleep 0.8
    done
    # la avioneta, hasta que se choca
    xdotool key space; for q in 1 2 3 4 5; do xdotool key space; sleep 0.45; done; foto "${N}_4a"; sleep 4; foto "${N}_4b"
    xdotool key Escape; sleep 0.5; foto "${N}_5"; cerrar; foto "${N}_6"
  elif [ $n -eq 280 ]; then
    rafaga 14 0.55
  elif [ $n -eq 281 ]; then
    # dentro, corriendo por la pista, despegando, y dando vueltas desde fuera y desde dentro
    foto "$N"; xdotool keydown w; rafaga 6 0.5; xdotool keydown space; rafaga2 6 0.4; xdotool keyup space
    xdotool key F5; sleep 0.5; foto "${N}b"
    for q in 1 2 3 4 5 6 7 8; do xdotool mousemove_relative 260 0; sleep 0.3; foto "${N}_v$q"; done
    xdotool key F5; sleep 0.5; for q in 1 2 3; do xdotool mousemove_relative -- -260 0; sleep 0.35; foto "${N}_w$q"; done
    xdotool key F5; sleep 0.4; for q in 1 2 3; do xdotool mousemove_relative 260 0; sleep 0.35; foto "${N}_x$q"; done
    # sin motor: planea, y baja al suelo
    xdotool keyup w; xdotool keydown s; xdotool mousemove_relative 0 60; for q in 1 2 3 4 5 6 7 8 9; do sleep 0.9; foto "${N}_y$q"; done; xdotool keyup s
  elif [ $n -eq 282 ]; then
    inventario; for k in 0 1 2; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.8; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 283 ]; then
    for k in 0 1; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 28); do sleep 1.4; foto "283_ponder${k}_$t"; done
    done
  elif [ $n -eq 284 ]; then
    foto "$N"; sleep 1; rafaga 12 1
  elif [ $n -eq 285 ]; then
    rafaga 28 0.5
  elif [ $n -eq 286 ] || [ $n -eq 287 ]; then
    rafaga 22 0.3
  elif [ $n -eq 288 ]; then
    rafaga 46 0.35
  elif [ $n -eq 289 ]; then
    rafaga 32 0.3
  elif [ $n -eq 290 ]; then
    xdotool click 3; sleep 1.5; foto "$N"; xdotool mousemove 640 496; sleep 0.5; foto "${N}b"; xdotool click 1; sleep 1.2; foto "${N}c"; cerrar
    xdotool mousemove_relative -- 0 -60; rafaga 14 0.3
  elif [ $n -eq 291 ]; then
    rafaga 34 0.5
  elif [ $n -eq 292 ]; then
    # dentro, subiendo, disparando, el rayo con el cerdo, desde fuera por detrás y por delante
    foto "$N"; xdotool keydown space; rafaga 2 0.2; xdotool keyup space; xdotool mousemove_relative 0 70
    xdotool mousedown 1; rafaga2 4 0.25; xdotool mouseup 1; xdotool key F5; sleep 0.6; foto "${N}b"; xdotool keydown w; sleep 0.8; foto "${N}c"; xdotool keyup w; sleep 1
    xdotool mousedown 1; for q in 1 2 3; do sleep 0.25; foto "${N}_t$q"; done; xdotool mouseup 1; sleep 3
    xdotool mousedown 3; for q in 1 2 3 4 5 6 7 8; do sleep 0.4; foto "${N}_r$q"; done; xdotool keydown d; for q in 1 2 3; do sleep 0.4; foto "${N}_s$q"; done; xdotool keyup d; xdotool mouseup 3
    xdotool key F5; sleep 0.6; foto "${N}d"; xdotool key F5; sleep 0.4; foto "${N}e"
  elif [ $n -eq 293 ]; then
    foto "$N"; xdotool mousedown 1; for q in 1 2 3 4; do sleep 0.2; foto "${N}_$q"; done; xdotool mouseup 1; xdotool mousedown 3; sleep 0.8; foto "${N}b"; xdotool mouseup 3
    xdotool key F5; sleep 0.7; xdotool mousedown 1; sleep 0.3; foto "${N}c"; xdotool mouseup 1; xdotool key F5; sleep 0.7; foto "${N}d"; xdotool key F5; sleep 0.4
  elif [ $n -eq 294 ]; then
    inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 412 ]; then
    foto "$N"; sleep 1; foto "${N}b"
  elif [ $n -eq 413 ]; then
    rafaga 30 0.35
  elif [ $n -eq 414 ]; then
    # se tumba, elige el ojo derecho y el primer implante que le vale; y luego la piel
    foto "$N"; xdotool click 3; sleep 2; foto "${N}b"; xdotool mousemove 700 400; sleep 0.5; foto "${N}c"
    xdotool mousemove 380 227 click 1; sleep 0.8; foto "${N}d"; xdotool mousemove 702 434 click 1; sleep 0.8; foto "${N}e"; xdotool mousemove 802 511; sleep 0.4; foto "${N}f"; xdotool click 1
    for q in 1 2 3 4 5 6 7 8 9; do sleep 0.7; foto "${N}_$q"; done
    xdotool key Escape; sleep 1; foto "${N}g"; xdotool key F5; sleep 0.8; foto "${N}h"; xdotool key F5; sleep 0.8; foto "${N}i"; xdotool key F5; sleep 0.5; xdotool keydown shift; sleep 0.6; xdotool keyup shift
  elif [ $n -eq 415 ]; then
    rafaga 14 0.5
  elif [ $n -eq 416 ]; then
    foto "$N"; xdotool key F5; sleep 0.8; foto "${N}b"; xdotool key F5; sleep 0.8; foto "${N}c"; xdotool key F5; sleep 0.5; xdotool click 1; sleep 0.1; foto "${N}d"
  elif [ $n -eq 417 ]; then
    xdotool key k; sleep 1.5; foto "$N"; xdotool mousemove 380 227; sleep 0.5; foto "${N}b"; xdotool mousemove 636 227 click 1; sleep 0.7; foto "${N}c"; xdotool key Escape; sleep 0.8
  elif [ $n -eq 418 ]; then
    foto "$N"; xdotool keydown z; sleep 1.2; foto "${N}b"; xdotool click 4; xdotool click 4; sleep 0.8; foto "${N}c"; xdotool keyup z; sleep 0.8; foto "${N}d"
  elif [ $n -eq 419 ]; then
    xdotool key F5; sleep 0.6; foto "$N"; xdotool key v; rafaga 10 0.25; xdotool key F5; sleep 0.6; foto "${N}b"; xdotool key F5; sleep 0.6; foto "${N}c"
  elif [ $n -eq 420 ]; then
    xdotool key F5; sleep 0.5; xdotool keydown shift; sleep 0.7; foto "$N"; sleep 0.8; foto "${N}b"; xdotool keydown space; sleep 0.25; xdotool keyup space; rafaga 14 0.08; xdotool keyup shift; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 421 ]; then
    xdotool key F5; sleep 0.5; xdotool keydown Control_L; xdotool keydown w; sleep 0.5; xdotool keydown space; sleep 0.1; xdotool keyup space; rafaga 10 0.05; xdotool keyup w; xdotool keyup Control_L; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 422 ]; then
    inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 423 ]; then
    rafaga 16 0.35
  elif [ $n -eq 424 ]; then
    # la pestaña del creativo, y la campaña
    foto "$N"; xdotool key j; sleep 1.5; foto "${N}b"; for q in 3 4 5; do xdotool mousemove 180 $((70 + q * 40)) click 1; sleep 0.8; foto "${N}_$q"; done; xdotool key Escape; sleep 1
  elif [ $n -eq 425 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 30); do sleep 1.4; foto "425_ponder${k}_$t"; done
    done
  elif [ $n -eq 426 ]; then
    rafaga 24 0.35
  elif [ $n -eq 427 ]; then
    sleep 1.5; foto "$N"; xdotool click 1; rafaga 10 0.05; sleep 2; xdotool key F5; sleep 0.8; xdotool click 1; rafaga2 9 0.05; sleep 1; xdotool key F5; sleep 0.8; xdotool click 1; for q in 1 2 3 4 5 6 7 8; do foto "${N}_u$q"; sleep 0.05; done; xdotool key F5
  elif [ $n -eq 428 ]; then
    sleep 1.2; xdotool key F5; sleep 0.8; foto "$N"; xdotool click 3; rafaga 16 0.03; xdotool key F5; sleep 0.4; xdotool key F5
  elif [ $n -eq 429 ]; then
    sleep 1.5; foto "$N"; xdotool click 3; sleep 2; foto "${N}b"; xdotool key F5; sleep 0.8; foto "${N}c"; xdotool click 3; rafaga 12 0.04; sleep 2; xdotool keydown shift; sleep 1; xdotool click 3; rafaga2 12 0.04; xdotool keyup shift; xdotool key F5; sleep 0.2; xdotool key F5
  elif [ $n -eq 430 ]; then
    sleep 0.6; xdotool mousedown 1; rafaga 16 0.15; xdotool mouseup 1
  elif [ $n -eq 431 ]; then
    sleep 1.5; foto "$N"; xdotool click 1; rafaga 9 0.04; sleep 2.2; xdotool click 1; rafaga2 9 0.04; xdotool key F5; sleep 2.2; xdotool click 1; for q in 1 2 3 4 5 6 7 8; do foto "${N}_t$q"; sleep 0.04; done; xdotool key F5; sleep 0.4; xdotool key F5
  elif [ $n -eq 432 ]; then
    sleep 1.5; foto "$N"; xdotool click 3; rafaga 14 0.04
  elif [ $n -eq 433 ]; then
    sleep 0.8; foto "$N"; xdotool keydown g; sleep 0.6; foto "${N}b"; sleep 0.8; foto "${N}c"; xdotool keyup g; rafaga 24 0.08; xdotool key F5; sleep 0.5; foto "${N}d"; xdotool key F5; sleep 0.2; xdotool key F5
  elif [ $n -eq 435 ]; then
    sleep 4.6; xdotool key x; rafaga 34 0.12
  elif [ $n -eq 436 ]; then
    sleep 1; xdotool key F5; sleep 0.5; xdotool key F5; sleep 0.8; xdotool key x; sleep 0.5; foto "$N"; xdotool keydown Control_L; xdotool keydown w; rafaga 14 0.02; xdotool keyup w; xdotool keyup Control_L; xdotool key F5; sleep 0.6; xdotool keydown s; rafaga2 8 0.05; xdotool keyup s
  elif [ $n -eq 437 ]; then
    sleep 0.6; foto "$N"; xdotool key n; sleep 0.4; rafaga 6 0.2; xdotool click 1; rafaga2 8 0.06; xdotool key F5; sleep 0.3; xdotool key F5; sleep 0.6; foto "${N}c"; xdotool key F5
  elif [ $n -eq 438 ]; then
    sleep 0.8; foto "$N"; xdotool key h; rafaga 12 0.25; rafaga2 14 0.6
  elif [ $n -eq 439 ]; then
    foto "$N"; sleep 3.6; rafaga 26 0.3
  elif [ $n -eq 440 ]; then
    foto "${N}"; xdotool key k; sleep 1.5; foto "${N}b"; xdotool mousemove 380 227; sleep 0.5; foto "${N}c"; xdotool mousemove 636 430; sleep 0.5; foto "${N}d"; xdotool mousemove 636 388 click 1; sleep 0.7; foto "${N}e"; xdotool key Escape; sleep 0.8; xdotool key F5; sleep 0.6; foto "${N}f"; xdotool key F5; sleep 0.6; foto "${N}g"; xdotool key F5
  elif [ $n -eq 441 ]; then
    inventario; for k in 0 1 2 3 4 5 6 7; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 442 ]; then
    xdotool key j; sleep 1.5; xdotool mousemove 180 277 click 1; sleep 0.8; foto "${N}b"; xdotool key Escape; sleep 1
  elif [ $n -eq 443 ]; then
    for k in 0 1 2; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 46); do sleep 1.4; foto "443_ponder${k}_$t"; done
    done
  elif [ $n -eq 447 ]; then
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; cerrar
  elif [ $n -eq 449 ] || [ $n -eq 451 ]; then
    foto "$N"; sleep 3.4; foto "${N}b"
  elif [ $n -eq 457 ]; then
    sleep 1; foto "$N"; xdotool mousedown 3; rafaga 12 0.05; xdotool key F5; sleep 0.4; rafaga2 5 0.1; xdotool mouseup 3; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 458 ]; then
    sleep 1; foto "$N"; xdotool click 3; rafaga 9 0.02; xdotool key F5; sleep 0.5; foto "${N}b"; xdotool key F5; sleep 0.5; foto "${N}c"; xdotool key F5
  elif [ $n -eq 459 ]; then
    rafaga 26 0.2
  elif [ $n -eq 460 ]; then
    foto "$N"; inventario; for k in 0 1 2 3 4; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 461 ]; then
    xdotool key j; sleep 1.5; xdotool mousemove 180 277 click 1; sleep 0.8; foto "${N}b"; xdotool mousemove 700 450 mousedown 1; sleep 0.2; xdotool mousemove 640 330; sleep 0.2; xdotool mousemove 600 300; sleep 0.2; xdotool mouseup 1; sleep 0.5; foto "${N}c"; xdotool key Escape; sleep 1
  elif [ $n -eq 479 ] || [ $n -eq 481 ] || [ $n -eq 483 ]; then
    foto "$N"; sleep 1; foto "${N}b"
  elif [ $n -eq 480 ]; then
    rafaga 14 0.45
  elif [ $n -eq 482 ] || [ $n -eq 487 ] || [ $n -eq 495 ]; then
    rafaga 14 0.6
  elif [ $n -eq 484 ]; then
    # montado en el tiranosaurio: andar, girar la vista, rugir y morder; por dentro y por fuera
    sleep 2; foto "$N"; xdotool keydown w; sleep 1.5; foto "${N}b"; xdotool keyup w; xdotool click 1; for q in 1 2 3 4; do foto "${N}_m$q"; sleep 0.1; done
    xdotool key F5; sleep 1; foto "${N}c"; xdotool keydown w; for q in 1 2 3; do sleep 0.4; foto "${N}_a$q"; done; xdotool keyup w; xdotool keydown space; sleep 0.3; xdotool keyup space; rafaga 9 0.15
    xdotool mousemove_relative 500 0; sleep 1; foto "${N}d"; xdotool key F5; sleep 1; foto "${N}e"; xdotool key F5; sleep 0.5; foto "${N}f"; xdotool keydown shift; sleep 0.4; xdotool keyup shift; sleep 1; foto "${N}g"
  elif [ $n -eq 485 ]; then
    sleep 2; foto "$N"; xdotool keydown space; sleep 0.4; xdotool keyup space; xdotool keydown w; xdotool mousemove_relative -- 0 -120; rafaga 6 0.5; xdotool key F5; sleep 0.6; rafaga2 6 0.5; xdotool mousemove_relative -- 0 160; for q in 1 2 3; do sleep 0.5; foto "${N}_p$q"; done
    xdotool keyup w; sleep 1; foto "${N}b"; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 486 ]; then
    xdotool keydown shift; sleep 0.4; xdotool click 3; sleep 1.2; xdotool keyup shift; foto "$N"; cerrar; foto "${N}b"
  elif [ $n -eq 488 ]; then
    foto "$N"; xdotool click 3; for q in 1 2 3 4; do foto "${N}_$q"; sleep 0.08; done; sleep 1; xdotool click 3; sleep 6; foto "${N}b"; sleep 2; foto "${N}c"
  elif [ $n -eq 497 ]; then
    # las tres pantallas: limpiadora, secuenciador e incubadora
    sleep 1; foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; cerrar; xdotool keydown a; sleep 0.45; xdotool keyup a; sleep 0.5; xdotool click 3; sleep 1.5; foto "${N}c"; sleep 2; foto "${N}d"; cerrar
    xdotool keydown a; sleep 0.85; xdotool keyup a; sleep 0.5; foto "${N}e"; xdotool click 3; sleep 1.5; foto "${N}f"; cerrar
  elif [ $n -eq 498 ]; then
    foto "$N"; sleep 2; rafaga 10 0.5
  elif [ $n -eq 499 ]; then
    inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
    xdotool key j; sleep 1.5; for q in 7 8 9 10 11; do xdotool mousemove 180 $((70 + q * 40)) click 1; sleep 0.6; foto "${N}_c$q"; done; xdotool key Escape; sleep 1
  elif [ $n -eq 500 ]; then
    for k in 0 1 2; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 36); do sleep 1.7; foto "500_ponder${k}_$t"; done
    done
  elif [ $n -eq 474 ]; then
    # se monta y va girando la vista: en cada sitio, varias fotos seguidas, que tienen que salir iguales
    xdotool click 3; sleep 2; foto "$N"
    for q in 1 2 3 4; do xdotool mousemove_relative 420 0; sleep 0.8; for r in a b c d; do foto "${N}_$q$r"; sleep 0.12; done; done
    xdotool key F5; sleep 0.8; for r in a b c; do foto "${N}_f$r"; sleep 0.12; done; xdotool key F5; sleep 0.3; xdotool key F5; sleep 0.3
    xdotool keydown w; sleep 1.5; for r in a b c d; do foto "${N}_w$r"; sleep 0.15; done; xdotool keyup w
  elif [ $n -eq 475 ] || [ $n -eq 476 ]; then
    # se monta, corre unos segundos y se baja: el vehículo tiene que quedarse donde lo deja (475 la moto, 476 un caballo del juego, para comparar)
    xdotool click 3; sleep 1.5; foto "$N"; xdotool keydown w; sleep 3.5; xdotool keyup w; sleep 2.5; foto "${N}b"
    xdotool keydown shift; sleep 0.25; xdotool keyup shift; for r in c d e f g h; do foto "${N}$r"; sleep 0.25; done; sleep 2; foto "${N}i"
  elif [ $n -eq 478 ]; then
    # recoger un módulo de la estación con la llave inglesa: agachado y dos clics en la pared
    sleep 5; foto "$N"; xdotool keydown shift; sleep 0.4; xdotool click 3; sleep 0.8; foto "${N}b"; xdotool click 3; for r in c d e f g h; do sleep 0.35; foto "${N}$r"; done
    xdotool keyup shift; sleep 2; foto "${N}i"
  elif [ $n -eq 335 ]; then
    sleep 1; foto "$N"; for r in b c d e f; do xdotool mousemove_relative 0 120; sleep 1.6; foto "${N}$r"; done
    xdotool mousedown 1; sleep 0.8; foto "${N}g"; xdotool mouseup 1; xdotool key F5; sleep 0.8; foto "${N}h"; xdotool key F5; sleep 0.8; foto "${N}i"; xdotool key F5
  elif [ $n -eq 477 ]; then
    # la nave minera: sube y va mirando cada vez más abajo
    xdotool click 3; sleep 1.5; foto "$N"; xdotool keydown space; sleep 2.5; xdotool keyup space; sleep 1; foto "${N}b"
    for r in c d e f; do xdotool mousemove_relative 0 140; sleep 1.6; foto "${N}$r"; done
    xdotool key F5; sleep 0.8; foto "${N}g"; xdotool key F5; sleep 0.8; foto "${N}h"; xdotool key F5; sleep 0.4
    xdotool mousemove_relative 0 -420; sleep 1.5; foto "${N}i"
  elif [ $n -eq 465 ]; then
    # se monta, sale, y mete el turbo
    foto "$N"; xdotool click 3; sleep 1.2; foto "${N}b"; xdotool keydown w; sleep 1.2; rafaga 4 0.2; xdotool keydown space; sleep 0.6; foto "${N}c"; xdotool key F5; sleep 0.3; rafaga2 14 0.05; xdotool key F5; sleep 0.3; foto "${N}d"; xdotool keyup space; xdotool keyup w; xdotool key F5; sleep 0.4; xdotool keydown shift; sleep 0.8; xdotool keyup shift
  elif [ $n -eq 466 ]; then
    # en círculo, con el muro detrás
    xdotool click 3; sleep 1; xdotool key F5; xdotool keydown w; sleep 0.8; xdotool keydown space; sleep 1; xdotool keydown a; rafaga 20 0.05; xdotool keyup a; xdotool keyup space; xdotool keyup w; xdotool key F5; sleep 0.3; xdotool key F5; xdotool keydown shift; sleep 0.8; xdotool keyup shift
  elif [ $n -eq 467 ]; then
    rafaga 32 0.15
  elif [ $n -eq 472 ]; then
    for k in 0 1; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 40); do sleep 1.4; foto "472_ponder${k}_$t"; done
    done
  elif [ $n -eq 411 ]; then
    for k in 0 1 2; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 34); do sleep 1.3; foto "411_ponder${k}_$t"; done
    done
  elif [ $n -eq 295 ]; then
    for k in 0 1; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 30); do sleep 1.5; foto "295_ponder${k}_$t"; done
    done
  elif [ $n -eq 297 ]; then
    foto "$N"; sleep 3; foto "${N}b"
  elif [ $n -eq 298 ]; then
    # la pantalla de la base, y moviendo el edificio, y la lista más abajo
    foto "$N"; xdotool click 3; sleep 2; foto "${N}b"; xdotool mousemove 780 250; sleep 0.8; foto "${N}c"
    for q in 1 2 3; do xdotool click 5; sleep 0.1; done; sleep 0.4; foto "${N}d"; xdotool mousemove 630 288 click 1; sleep 1.2; foto "${N}e"; xdotool click 1; sleep 0.3; xdotool click 1; sleep 0.3; xdotool click 1; sleep 0.6; cerrar; foto "${N}f"
  elif [ $n -eq 299 ]; then
    rafaga 60 0.5
  elif [ $n -eq 300 ]; then
    rafaga 20 0.5
  elif [ $n -eq 301 ]; then
    foto "$N"; xdotool key F5; sleep 0.6; foto "${N}b"; xdotool key F5; sleep 0.4; xdotool key F5; sleep 0.4
    inventario; for k in 0 1 2 3 4; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.7; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 302 ]; then
    # el aviso de misión completada y el libro: el capítulo, una misión y otros capítulos
    foto "$N"; xdotool key j; sleep 1.5; foto "${N}b"; xdotool mousemove 501 336 click 1; sleep 0.8; foto "${N}c"
    for q in 1 2 3 4 5 6 7 8 9; do xdotool mousemove 180 $((70 + q * 40)) click 1; sleep 0.8; foto "${N}_$q"; done
    xdotool key Escape; sleep 1; foto "${N}d"
  elif [ $n -eq 303 ]; then
    foto "$N"; xdotool key j; sleep 1.5; foto "${N}b"; xdotool mousemove 639 336 click 1; sleep 0.8; foto "${N}c"
    for q in 1 2 3 4 5 6 7 8 9; do xdotool mousemove 180 $((70 + q * 40)) click 1; sleep 0.7; foto "${N}_$q"; done; xdotool key Escape; sleep 1; foto "${N}d"
  elif [ $n -eq 305 ]; then
    inventario; xdotool mousemove 497 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
    for t in $(seq -w 1 34); do sleep 1.2; foto "305_ponder_$t"; done
  elif [ $n -eq 306 ]; then
    # recién llegado a Europa: hay que dejar que la cargue
    sleep 10; foto "$N"
  elif [ $n -eq 307 ] || [ $n -eq 308 ]; then
    foto "$N"; for q in b c d; do sleep 2; foto "$N$q"; done
  elif [ $n -eq 309 ]; then
    rafaga 38 0.6
  elif [ $n -ge 311 ] && [ $n -le 318 ]; then
    sleep 2; foto "$N"; sleep 1.2; foto "${N}b"
  elif [ $n -eq 319 ]; then
    # dentro, andando, arpón, subir y bajar, desde fuera, y fundiendo el hielo de arriba
    sleep 4; foto "$N"; xdotool keydown w; rafaga 5 0.6; xdotool mousedown 1; sleep 0.3; foto "${N}b"; xdotool mouseup 1; sleep 0.4; foto "${N}c"; xdotool keyup w
    xdotool key F5; sleep 0.8; foto "${N}d"; xdotool keydown w; rafaga2 4 0.5; xdotool keyup w; xdotool key F5; sleep 0.8; foto "${N}e"; xdotool key F5; sleep 0.5
    xdotool keydown Control_L; sleep 1.5; foto "${N}f"; xdotool keyup Control_L; xdotool keydown space; for q in 1 2 3 4 5; do sleep 1.2; foto "${N}_s$q"; done; xdotool keyup space
  elif [ $n -eq 320 ]; then
    foto "$N"; rafaga 12 0.7; xdotool key F5; rafaga2 34 0.7; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 321 ]; then
    sleep 1; foto "$N"; sleep 2; foto "${N}b"
  elif [ $n -eq 322 ]; then
    sleep 5; foto "$N"; xdotool click 3; for q in 1 2 3 4; do sleep 0.12; foto "${N}_$q"; done; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool click 3; sleep 0.15; foto "${N}c"; xdotool key F5; sleep 0.7; foto "${N}d"; xdotool key F5; sleep 0.4
    xdotool key 2; sleep 0.8; foto "${N}e"; xdotool click 3; sleep 0.15; foto "${N}f"; xdotool key F5; sleep 0.8; foto "${N}g"; xdotool key F5; sleep 0.7; foto "${N}h"; xdotool key F5; sleep 0.4
  elif [ $n -eq 323 ]; then
    inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.7; foto "${N}_$k"; done; cerrar
    # las misiones nuevas
    xdotool key j; sleep 1.5; for q in 9 10 11; do xdotool mousemove 180 $((70 + q * 40)) click 1; sleep 0.8; foto "${N}_m$q"; done; xdotool key Escape; sleep 1
  elif [ $n -eq 325 ]; then
    for k in 0 1 2 3; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 26); do sleep 2; foto "325_ponder${k}_$t"; done
    done
  elif [ $n -eq 81 ]; then
    # despega, dispara, y se ve desde fuera
    foto "$N"; xdotool keydown space; sleep 5; foto "${N}b"; xdotool keyup space
    xdotool keydown w; sleep 1.2; foto "${N}c"; xdotool keyup w; sleep 1
    xdotool mousedown 1; sleep 0.7; foto "${N}d"; xdotool mouseup 1; xdotool click 3; sleep 0.4; foto "${N}e"
    xdotool key F5; sleep 0.8; xdotool mousedown 1; sleep 0.5; foto "${N}f"; xdotool mouseup 1; xdotool keydown w; sleep 1.2; foto "${N}g"; xdotool keyup w
    xdotool key F5; sleep 0.8; foto "${N}h"; xdotool key F5; sleep 0.4
  elif [ $n -eq 83 ]; then
    foto "$N"; xdotool mousedown 1; sleep 0.7; foto "${N}b"; xdotool mouseup 1; xdotool click 3; sleep 0.5; foto "${N}c"; sleep 1.5
    xdotool key F5; sleep 0.8; foto "${N}d"; xdotool click 3; sleep 0.4; foto "${N}e"; xdotool keydown Control_L; sleep 1.5; xdotool keyup Control_L; foto "${N}f"
    xdotool key F5; sleep 0.8; foto "${N}g"; xdotool key F5; sleep 0.4
  elif [ $n -ge 84 ] && [ $n -le 87 ]; then
    # recarga, de cerca, disparando y desde fuera
    foto "$N"; xdotool key r; sleep 0.8; foto "${N}b"; sleep 2; xdotool mousedown 3; sleep 0.8; foto "${N}c"
    xdotool mousedown 1; sleep 0.25; foto "${N}d"; xdotool mouseup 1; xdotool mouseup 3; sleep 0.3; xdotool key F5; sleep 0.7; foto "${N}e"; xdotool key F5; sleep 0.7; foto "${N}f"; xdotool key F5; sleep 0.3
  elif [ $n -eq 88 ]; then
    xdotool key F5; sleep 0.7; foto "$N"; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool keydown shift; sleep 1; foto "${N}c"; xdotool keyup shift; xdotool key F5; sleep 0.4
  elif [ $n -eq 89 ]; then
    inventario; foto "$N"; xdotool mousemove 641 502; sleep 1; foto "${N}b"
  elif [ $n -eq 90 ]; then
    rafaga 8 0.4
  elif [ $n -eq 91 ] || [ $n -eq 92 ]; then
    rafaga 16 0.2
  elif [ $n -eq 93 ]; then
    foto "$N"; xdotool click 3; sleep 0.6; foto "${N}b"; sleep 1.5; foto "${N}c"
  elif [ $n -eq 94 ]; then
    xdotool click 3; rafaga 24 0.35
  elif [ $n -eq 98 ]; then
    rafaga 50 0.4
  elif [ $n -eq 102 ]; then
    rafaga 16 0.4
  elif [ $n -eq 103 ]; then
    sleep 3; foto "$N"; xdotool click 3; sleep 0.7; foto "${N}b"; sleep 1.5; foto "${N}c"
  elif [ $n -eq 120 ]; then
    # recién llegado a la Luna: hay que dejar que la cargue
    sleep 7; foto "$N"
  elif [ $n -eq 128 ]; then
    sleep 4; rafaga 30 0.15
  elif [ $n -eq 132 ]; then
    # dentro, fuera, y despegue: la subida, la llegada y el aterrizaje
    foto "$N"; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool key F5; sleep 0.8; foto "${N}c"; xdotool key F5; sleep 0.3
    xdotool key space; for q in $(seq -w 1 50); do
      [ $q -eq 12 ] || [ $q -eq 28 ] && xdotool key F5
      [ $q -eq 18 ] || [ $q -eq 44 ] && { xdotool key F5; sleep 0.1; xdotool key F5; }
      foto "${N}_$q"; sleep 0.55
    done
  elif [ $n -eq 133 ]; then
    foto "$N"; xdotool keydown shift; sleep 0.8; xdotool keyup shift; sleep 1; foto "${N}b"
    xdotool key F5; sleep 0.6; foto "${N}c"; xdotool keydown w; sleep 2; foto "${N}d"; xdotool key space; sleep 0.6; foto "${N}e"; sleep 0.6; foto "${N}f"; sleep 1; xdotool keyup w; sleep 2; foto "${N}g"
    xdotool key F5; sleep 0.6; foto "${N}h"; xdotool key F5; sleep 0.3; esperar HUELLAS 40; sleep 0.7; foto "${N}i"
  elif [ $n -eq 134 ]; then
    sleep 2; rafaga 34 0.2
  elif [ $n -eq 135 ]; then
    sleep 5; rafaga 60 0.2
  elif [ $n -eq 136 ]; then
    foto "$N"; sleep 2; foto "${N}b"; sleep 2; foto "${N}c"
  elif [ $n -eq 137 ] || [ $n -eq 139 ]; then
    xdotool click 3; sleep 1.5; foto "$N"; cerrar
  elif [ $n -eq 138 ]; then
    # el tercer botón: gravedad cero
    xdotool click 3; sleep 1.5; foto "$N"; xdotool mousemove 700 350; sleep 0.4; xdotool click 1; sleep 1.2; foto "${N}b"; cerrar; foto "${N}c"
  elif [ $n -eq 142 ]; then
    foto "$N"; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool key F5; sleep 0.7; foto "${N}c"; xdotool key F5; sleep 0.4
  elif [ $n -eq 143 ]; then
    xdotool key F5; sleep 0.5; foto "$N"; xdotool keydown space; sleep 1.5; foto "${N}b"; xdotool keyup space; sleep 1; foto "${N}c"; xdotool key F5; sleep 0.3; xdotool key F5
  elif [ $n -eq 144 ]; then
    foto "$N"; inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 145 ]; then
    # la pestaña del creativo, esté donde esté
    creativo; foto "$N"
    for h in 1 2; do
      xdotool mousemove 816 152 click 1; sleep 0.8
      for t in 0 1 2 3 4; do xdotool mousemove $((472 + t * 54)) 205 click 1; sleep 0.8; foto "${N}_${h}_$t"; done
    done; cerrar
  elif [ $n -eq 172 ]; then
    # dentro, desde fuera, andando, con el impulso y por delante
    sleep 1; foto "$N"; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool keydown w; rafaga 6 0.7; xdotool keydown space; rafaga2 5 0.4; xdotool keyup space
    xdotool keydown a; sleep 1; foto "${N}c"; xdotool keyup a; xdotool keyup w; sleep 1; foto "${N}d"; xdotool key F5; sleep 0.7; foto "${N}e"; xdotool key F5; sleep 0.5; foto "${N}f"
  elif [ $n -eq 173 ]; then
    sleep 1; foto "$N"; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool key F5; sleep 0.7; foto "${N}c"; xdotool key F5; sleep 0.5
  elif [ $n -eq 175 ]; then
    foto "$N"; xdotool key F5; sleep 0.6; xdotool key space; sleep 0.12; xdotool key space; sleep 0.3; xdotool keydown space; rafaga 6 0.3; xdotool keyup space; xdotool keydown w; rafaga2 5 0.4; xdotool keyup w
    xdotool key F5; sleep 0.6; foto "${N}b"; xdotool key F5; sleep 0.4
  elif [ $n -eq 181 ]; then
    foto "$N"; xdotool keydown w; rafaga 24 0.35; xdotool keyup w
  elif [ $n -eq 183 ] || [ $n -eq 184 ]; then
    foto "$N"; xdotool click 3; sleep 1.5; foto "${N}b"; cerrar
  elif [ $n -eq 185 ]; then
    foto "$N"; xdotool keydown shift; sleep 0.4; xdotool click 3; sleep 1.2; foto "${N}b"; xdotool keyup shift; cerrar
  elif [ $n -eq 187 ]; then
    inventario; for k in 0 1 2 3 4; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.8; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 190 ]; then
    for k in 0 1 2 3 4; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 16); do sleep 2.4; foto "190_ponder${k}_$t"; done
    done
  elif [ $n -eq 200 ]; then
    # recién llegado a Marte: hay que dejar que lo cargue
    sleep 9; foto "$N"
  elif [ $n -ge 204 ] && [ $n -le 208 ]; then
    # cada bioma, mirando a los cuatro lados
    foto "$N"; for q in b c d; do sleep 2; foto "$N$q"; done
  elif [ $n -eq 209 ]; then
    sleep 7; foto "$N"
  elif [ $n -eq 213 ]; then
    rafaga 26 0.8
  elif [ $n -eq 214 ]; then
    foto "$N"; sleep 1; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool key F5; sleep 0.4; xdotool key F5
  elif [ $n -eq 217 ]; then
    foto "$N"; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool key F5; sleep 0.7; foto "${N}c"; xdotool key F5; sleep 0.4
    inventario; for k in 0 1 2 3 4 5 6; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 218 ] || [ $n -eq 258 ] || [ $n -eq 324 ]; then
    creativo; foto "$N"
    for h in 1 2; do
      xdotool mousemove 816 152 click 1; sleep 0.8
      for t in 0 1 2 3 4; do
        xdotool mousemove $((472 + t * 54)) 205 click 1; sleep 0.8; foto "${N}_${h}_$t"
        xdotool mousemove 620 340; for c in 1 2 3 4 5 6 7 8; do xdotool click 5; sleep 0.05; done; sleep 0.4; foto "${N}_${h}_${t}b"
      done
    done; cerrar
  elif [ $n -eq 240 ] || [ $n -eq 260 ]; then
    sleep 9; foto "$N"
  elif [ $n -ge 246 ] && [ $n -le 248 ]; then
    # los módulos, desplegándose
    sleep 2; rafaga 16 0.35
  elif [ $n -eq 251 ]; then
    # flotando por dentro: quieto, subiendo, hacia delante y por detrás
    sleep 6; foto "$N"; xdotool keydown w; rafaga 8 0.4; xdotool keyup w; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool key F5; sleep 0.4; xdotool key F5
  elif [ $n -eq 254 ]; then
    foto "$N"; xdotool keydown w; rafaga 6 0.5; xdotool keyup w
  elif [ $n -eq 255 ]; then
    sleep 2; rafaga 50 0.2
  elif [ $n -eq 256 ]; then
    # el salto: la caída, la atmósfera y la Tierra
    rafaga 26 0.5; xdotool key F5; sleep 0.6; foto "${N}b"; xdotool key F5; sleep 0.4; xdotool key F5; sleep 3; foto "${N}c"
  elif [ $n -eq 257 ]; then
    inventario; for k in 0 1 2 3 4 5 6 7 8; do xdotool mousemove $((497 + k * 36)) 502; sleep 0.6; foto "${N}_$k"; done; cerrar
  elif [ $n -eq 267 ]; then
    sleep 2; rafaga 40 0.15
  elif [ $n -eq 268 ]; then
    rafaga 40 0.4
  elif [ $n -eq 269 ]; then
    rafaga 20 0.25; xdotool keydown w; sleep 2; xdotool keyup w; foto "${N}b"
  elif [ $n -eq 270 ] || [ $n -eq 271 ]; then
    # coger, mover, lanzar
    foto "$N"; xdotool mousedown 3; sleep 0.8; foto "${N}b"; xdotool mousemove_relative -- 0 -80; sleep 0.8; foto "${N}c"; xdotool key F5; sleep 0.7; foto "${N}d"; xdotool key F5; sleep 0.4; xdotool key F5; sleep 0.4
    xdotool mousedown 1; rafaga 6 0.15; xdotool mouseup 1; xdotool mouseup 3
  elif [ $n -eq 275 ]; then
    for k in 0 1 2; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 26); do sleep 2.2; foto "275_ponder${k}_$t"; done
    done
  elif [ $n -eq 222 ]; then
    # dentro, el destino, la bodega, y todo el viaje hasta Marte
    foto "$N"; xdotool key d; sleep 0.8; foto "${N}b"; xdotool key e; sleep 1.2; foto "${N}c"; cerrar; sleep 0.5
    xdotool key F5; sleep 0.6; foto "${N}d"; xdotool key F5; sleep 0.6; foto "${N}e"; xdotool key F5; sleep 0.3
    xdotool key space; for q in $(seq -w 1 64); do
      [ $q -eq 14 ] || [ $q -eq 46 ] && { xdotool key F5; sleep 0.1; xdotool key F5; }
      [ $q -eq 18 ] || [ $q -eq 52 ] && xdotool key F5
      foto "${N}_$q"; sleep 0.55
    done
  elif [ $n -eq 223 ]; then
    foto "$N"; xdotool keydown shift; sleep 0.8; xdotool keyup shift; sleep 1; foto "${N}b"; xdotool keydown w; sleep 2.5; xdotool keyup w
    xdotool key F5; sleep 0.4; xdotool key F5; sleep 0.6; foto "${N}c"; xdotool key F5; sleep 0.6; foto "${N}d"
  elif [ $n -eq 224 ] || [ $n -eq 225 ] || [ $n -eq 229 ]; then
    sleep 3; rafaga 64 0.2
  elif [ $n -eq 226 ]; then
    foto "$N"; rafaga 16 0.4
  elif [ $n -eq 227 ]; then
    xdotool click 3; sleep 1.5; foto "$N"; xdotool mousemove 640 360; sleep 0.5; foto "${N}b"; cerrar
  elif [ $n -eq 228 ]; then
    rafaga 40 0.2
  elif [ $n -eq 230 ]; then
    for k in 0 1 2; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 26); do sleep 2.2; foto "230_ponder${k}_$t"; done
    done
  elif [ $n -eq 160 ]; then
    # recién llegado a la Luna: hay que dejar que la cargue
    sleep 8; foto "$N"; sleep 1; foto "${N}b"
  elif [ $n -eq 161 ] || [ $n -eq 163 ]; then
    xdotool click 3; sleep 1.5; foto "$N"; cerrar
  elif [ $n -eq 164 ]; then
    rafaga 20 0.4
  elif [ $n -eq 165 ]; then
    # la pantalla mientras se abre la puerta: llena, escapándose y vacía
    xdotool click 3; rafaga 10 1.8; cerrar
  elif [ $n -eq 168 ]; then
    inventario; xdotool mousemove 497 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w; rafaga 32 1.8
  elif [ $n -eq 150 ]; then
    for k in 0 1 2 3 4 5; do
      inventario; xdotool mousemove $((497 + k * 36)) 502; sleep 1; xdotool keydown w; sleep 4; xdotool keyup w
      for t in $(seq -w 1 13); do sleep 2.6; foto "150_ponder${k}_$t"; done
    done
  elif [ $n -eq 46 ]; then
    rafaga 36 0.2
  elif [ $n -eq 47 ] || [ $n -eq 48 ]; then
    xdotool click 3; sleep 2; foto "$N"; cerrar
  elif [ $n -eq 49 ]; then
    xdotool click 3; sleep 3; foto "$N"; xdotool mousemove 1200 675 click 1; sleep 1.5; foto "${N}b"; cerrar
  elif [ $n -eq 50 ]; then
    xdotool click 3; sleep 2; foto "$N"; xdotool mousemove 544 530 click 1; sleep 1.5; foto "${N}b"; xdotool mousemove 560 330; sleep 1; foto "${N}c"; cerrar
  elif [ $n -eq 51 ] || [ $n -eq 52 ]; then
    foto "$N"; xdotool mousedown 1; sleep 1; foto "${N}b"; xdotool mouseup 1; xdotool click 3; sleep 0.3; foto "${N}c"
    xdotool key F5; sleep 0.5; xdotool mousedown 1; sleep 0.6; foto "${N}d"; xdotool mouseup 1; xdotool keydown w; sleep 1.5; foto "${N}e"; xdotool keyup w
    xdotool click 3; sleep 0.3; foto "${N}f"; xdotool key F5; sleep 0.5; foto "${N}g"; xdotool key F5; sleep 0.3
  elif [ $n -eq 53 ]; then
    rafaga 24 0.5
  elif [ $n -eq 54 ] || [ $n -eq 55 ] || [ $n -eq 57 ]; then
    rafaga 12 0.15
  elif [ $n -eq 56 ]; then
    rafaga 24 0.3
  elif [ $n -eq 58 ]; then
    foto "$N"; xdotool mousedown 3; sleep 0.8; foto "${N}b"; xdotool key F5; sleep 0.6; foto "${N}c"; xdotool key F5; sleep 0.6; foto "${N}d"; xdotool mouseup 3; xdotool key F5; sleep 0.4
  elif [ $n -eq 63 ]; then
    foto "$N"; xdotool key F5; sleep 0.7; foto "${N}b"; xdotool key F5; sleep 0.4; xdotool key F5; sleep 0.4
  elif [ $n -eq 64 ]; then
    xdotool key F5; sleep 0.4; xdotool key F5; sleep 0.7; foto "$N"; xdotool key F5; sleep 0.4
  elif [ $n -eq 65 ] || [ $n -eq 66 ]; then
    foto "$N"; xdotool mousedown 1; sleep 0.4; foto "${N}b"; xdotool mouseup 1; sleep 1.5; foto "${N}c"
    xdotool key F5; sleep 0.7; foto "${N}d"; xdotool key F5; sleep 0.7; foto "${N}e"; xdotool key F5; sleep 0.4
  elif [ $n -eq 61 ]; then
    rafaga 12 0.4
  elif [ $n -eq 62 ]; then
    inventario; foto "$N"; xdotool mousemove 497 502; sleep 1; foto "${N}b"
  elif [ $n -eq 20 ]; then
    # las pestañas del creativo: botón de página y luego cada pestaña de la fila de arriba
    creativo; foto "21_creativo"
    xdotool mousemove 816 152 click 1; sleep 1
    for t in 0 1 2 3 4; do
      xdotool mousemove $((472 + t * 54)) 205 click 1; sleep 1; foto "21_pestana${t}_0"
      for r in 1 2 3; do xdotool mousemove 620 340; for c in 1 2 3 4 5; do xdotool click 5; sleep 0.1; done; sleep 0.6; foto "21_pestana${t}_$r"; done
    done
  else
    foto "$N"; sleep 1; foto "${N}b"
  fi
done
echo "--- escenas vistas:"; grep -oE 'ESCENA [0-9]+$|FIN$' cliente.log | tr '\n' ' '
echo; grep -oE '(OK|FALLO) .*' cliente.log | sort -u
echo "--- errores:"
grep -iE 'voltaje' cliente.log | grep -iE 'error|exception|missing|unable|failed|warn' | head -40
grep -iE 'Reported exception|crash|---- Minecraft' cliente.log | head
kill -0 $PID 2>/dev/null || { echo "El juego se cerró. Final del log:"; tail -120 cliente.log; }
pkill -f 'net.neoforged'
ls capturas | wc -l
exit 0
