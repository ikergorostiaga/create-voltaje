#!/usr/bin/env bash
# Abre el juego de verdad (sin monitor, con Xvfb) en un mundo preparado y saca capturas de los bloques, las pantallas y Ponder.
set -u
RUN=defensa/run
mkdir -p $RUN/world/datapacks capturas
echo "eula=true" > $RUN/eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\ngenerate-structures=false\nfunction-permission-level=4\nmax-tick-time=-1\n' > $RUN/server.properties
cp -r .github/escena-defensa $RUN/world/datapacks/
# 1. un servidor hace el mundo
./gradlew :defensa:runServer --no-daemon > servidor.log 2>&1 &
for i in $(seq 1 120); do grep -q 'MONTADO' servidor.log && break; sleep 5; done
sleep 3; pkill -TERM -f 'net.neoforged' ; sleep 15; pkill -f 'net.neoforged'
mkdir -p $RUN/saves && mv $RUN/world $RUN/saves/prueba
# 2. el juego
cat > $RUN/options.txt <<'O'
onboardAccessibility:false
tutorialStep:none
pauseOnLostFocus:false
skipMultiplayerWarning:true
joinedFirstServer:true
renderDistance:6
simulationDistance:5
guiScale:3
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
esperar() { # texto, segundos
  for i in $(seq 1 "$2"); do grep -q "$1" cliente.log && return 0; kill -0 $PID 2>/dev/null || return 1; sleep 1; done; return 1; }
for i in $(seq 1 24); do
  esperar 'ESCENA 1$' 20 && break
  foto "00_cargando"
  kill -0 $PID 2>/dev/null || break
done
for n in $(seq 1 19); do
  esperar "ESCENA $n\$" 60 || break
  N=$(printf '%02d' $n)
  sleep 3
  if [ $n -ge 10 ] && [ $n -le 18 ]; then
    xdotool click 3; sleep 2; foto "$N"; xdotool key Escape
  elif [ $n -eq 19 ]; then
    xdotool key e; sleep 2
    for k in 0 1 2 3; do
      xdotool mousemove $((423 + k * 54)) 561; sleep 1; foto "${N}_objeto$k"
      xdotool keydown w; sleep 4; xdotool keyup w
      for t in 1 2 3 4 5 6; do sleep 3; foto "${N}_ponder${k}_$t"; done
      xdotool key Escape; sleep 2; foto "${N}_vuelta$k"
    done
  else
    foto "$N"; sleep 1; foto "${N}b"
  fi
done
echo "--- escenas vistas:"; grep -oE 'ESCENA [0-9]+$|FIN$' cliente.log | tr '\n' ' '
echo; echo "--- errores:"
grep -iE 'voltaje' cliente.log | grep -iE 'error|exception|missing|unable|failed|warn' | head -40
grep -iE 'Reported exception|crash|---- Minecraft' cliente.log | head
kill -0 $PID 2>/dev/null || { echo "El juego se cerró. Final del log:"; tail -120 cliente.log; }
pkill -f 'net.neoforged'
ls capturas | wc -l
exit 0
