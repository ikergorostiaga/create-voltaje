#!/usr/bin/env bash
# Arranca un servidor de Minecraft con Create, Voltaje y Voltaje: Defensa y comprueba que llega a "Done".
# (el servidor del subproyecto "defensa" carga los dos mods)
set -u
RUN=defensa/run
mkdir -p $RUN && echo "eula=true" > $RUN/eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\n' > $RUN/server.properties
./gradlew :defensa:runServer --no-daemon > server.log 2>&1 &
PID=$!
for i in $(seq 1 150); do
  if grep -q 'Done (' server.log; then
    echo "El servidor arrancó bien."
    grep -c 'voltaje_defensa' server.log | xargs echo "Líneas que nombran voltaje_defensa:"
    grep -iE 'voltaje' server.log | grep -iE 'error|exception|missing' | head -20
    pkill -f 'net.neoforged' || true; kill $PID 2>/dev/null; exit 0
  fi
  if ! kill -0 $PID 2>/dev/null; then break; fi
  sleep 5
done
echo "El servidor NO llegó a arrancar. Últimas líneas del log:"
tail -150 server.log
pkill -f 'net.neoforged' || true; kill $PID 2>/dev/null
exit 1
