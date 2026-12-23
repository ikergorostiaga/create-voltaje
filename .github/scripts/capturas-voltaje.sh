#!/usr/bin/env bash
# Como capturas.sh, pero corto y en un mundo normal (con su terreno y sus cuevas): la mesa holográfica, el patinete,
# la pista de aceleración y el rayo orbital.
set -u
RUN=defensa/run
mkdir -p $RUN/world/datapacks capturas
echo "eula=true" > $RUN/eula.txt
printf 'online-mode=false\nlevel-seed=voltaje\nfunction-permission-level=4\nmax-tick-time=-1\n' > $RUN/server.properties
cp -r .github/escena-voltaje $RUN/world/datapacks/
./gradlew :defensa:runServer --no-daemon > servidor.log 2>&1 &
for i in $(seq 1 120); do grep -q 'MONTADO' servidor.log && break; sleep 5; done
sleep 5; pkill -TERM -f 'net.neoforged' ; sleep 15; pkill -f 'net.neoforged'
mkdir -p $RUN/saves && mv $RUN/world $RUN/saves/prueba
cat > $RUN/options.txt <<'O'
onboardAccessibility:false
tutorialStep:none
pauseOnLostFocus:false
skipMultiplayerWarning:true
joinedFirstServer:true
renderDistance:6
simulationDistance:5
guiScale:2
maxFps:30
graphicsMode:1
lang:es_es
narrator:0
O
export DISPLAY=:7 LIBGL_ALWAYS_SOFTWARE=1
Xvfb :7 -screen 0 1280x720x24 > /dev/null 2>&1 &
sleep 2; openbox > /dev/null 2>&1 &
./gradlew :defensa:runClient -Pmundo=prueba --no-daemon > cliente.log 2>&1 &
PID=$!
foto() { import -window root "capturas/$1.png"; }
esperar() { for i in $(seq 1 "$2"); do grep -q "$1" cliente.log && return 0; kill -0 $PID 2>/dev/null || return 1; sleep 1; done; return 1; }
for i in $(seq 1 24); do
  esperar 'ESCENA 1$' 20 && break
  foto "00_cargando"
  kill -0 $PID 2>/dev/null || break
done
for n in $(seq 1 17); do
  esperar "ESCENA $n\$" 60 || break
  N=$(printf '%02d' $n)
  case $n in
    1) sleep 9; foto "$N"; xdotool key F1; sleep 0.5 ;;
    9) sleep 2; xdotool click 3; sleep 2; foto "$N"; xdotool click 3; sleep 2; foto "${N}b" ;;
    10) # montado: por detrás, por delante, andando y girando
      sleep 1; xdotool key F5; sleep 1; foto "$N"; xdotool keydown w; sleep 1.2; foto "${N}b"
      xdotool mousemove_relative -- 120 0; sleep 0.3; foto "${N}c"; xdotool keyup w; sleep 1
      xdotool key F5; sleep 1; foto "${N}d"; xdotool keydown w; sleep 1; foto "${N}e"; xdotool keyup w; xdotool key F5 ;;
    11) sleep 4; foto "$N" ;;
    12) sleep 0.4; foto "$N"; sleep 0.6; foto "${N}b" ;;
    13) sleep 1; foto "$N" ;;
    14|16) sleep 4; for k in $(seq -w 1 26); do foto "${N}_$k"; sleep 0.15; done ;;
    15) sleep 2; foto "$N" ;;
    17) ;;
    *) sleep 6; [ $n -eq 4 ] && sleep 8; foto "$N" ;;
  esac
done
echo "--- escenas vistas:"; grep -oE 'ESCENA [0-9]+$|FIN$' cliente.log | tr '\n' ' '
echo; grep -oE '(OK|FALLO) .*' cliente.log | sort -u
echo "--- errores:"
grep -iE 'voltaje|holo' cliente.log | grep -iE 'error|exception|missing|unable|failed|warn' | head -40
grep -iE 'Reported exception|crash|---- Minecraft' cliente.log | head
kill -0 $PID 2>/dev/null || { echo "El juego se cerró. Final del log:"; tail -120 cliente.log; }
pkill -f 'net.neoforged'
ls capturas | wc -l
exit 0
