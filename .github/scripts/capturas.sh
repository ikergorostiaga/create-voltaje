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
  esperar 'ESCENA 1$' 20 && break
  foto "00_cargando"
  kill -0 $PID 2>/dev/null || break
done
# las pantallas y Ponder van al final
for n in $(seq 1 9) $(seq 21 32) $(seq 10 18) $(seq 36 40) 19 20; do
  T=60; [ $n -eq 20 ] && T=240
  esperar "ESCENA $n\$" $T || break
  N=$(printf '%02d' $n)
  sleep 3
  if [ $n -eq 31 ]; then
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
  elif [ $n -ge 36 ] || { [ $n -ge 10 ] && [ $n -le 18 ]; }; then
    xdotool click 3; sleep 2; foto "$N"; cerrar
  elif [ $n -eq 19 ]; then
    if [ "${PONDER:-false}" = "true" ]; then
    for k in $(seq 0 11); do
      inventario
      # 9 en la barra y 3 en la primera fila del inventario (la ventana sale con la interfaz a escala 2)
      if [ $k -lt 9 ]; then X=$((497 + k * 36)); Y=502; else X=$((497 + (k - 9) * 36)); Y=386; fi
      xdotool mousemove $X $Y; sleep 1
      [ $k -eq 0 ] && foto "19_inventario"
      K=$(printf '%02d' $k)
      xdotool keydown w; sleep 4; xdotool keyup w
      for t in 1 2 3 4 5; do sleep 5; foto "20_ponder${K}_$t"; done
    done
    # con Ponder abierto el juego está en pausa: se deja en el inventario para que siga
    inventario
    fi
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
