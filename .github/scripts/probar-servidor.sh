#!/usr/bin/env bash
# Arranca un servidor de Minecraft con Create, Voltaje y Voltaje: Defensa y comprueba que llega a "Done". Luego un datapack
# (.github/prueba-defensa) prueba las torretas, las barreras y las oleadas dentro del juego, y escribe OK o FALLO en el log.
# (el servidor del subproyecto "defensa" carga los dos mods)
set -u
RUN=defensa/run
mkdir -p $RUN/world/datapacks && echo "eula=true" > $RUN/eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\ngenerate-structures=false\ndifficulty=hard\nfunction-permission-level=4\nmax-tick-time=-1\n' > $RUN/server.properties
cp -r .github/prueba-defensa $RUN/world/datapacks/
./gradlew :defensa:runServer --no-daemon > server.log 2>&1 &
PID=$!
parar() { pkill -f 'net.neoforged' || true; kill $PID 2>/dev/null; }
ARRANCO=0
for i in $(seq 1 150); do
  if grep -q 'Done (' server.log; then ARRANCO=1; break; fi
  if ! kill -0 $PID 2>/dev/null; then break; fi
  sleep 5
done
if [ $ARRANCO = 0 ]; then
  echo "El servidor NO llegó a arrancar. Últimas líneas del log:"
  tail -150 server.log
  parar; exit 1
fi
echo "El servidor arrancó bien."
grep -c 'voltaje_defensa' server.log | xargs echo "Líneas que nombran voltaje_defensa:"
for i in $(seq 1 90); do
  if grep -q 'PRUEBA TERMINADA' server.log; then break; fi
  if ! kill -0 $PID 2>/dev/null; then break; fi
  sleep 5
done
echo "--- prueba dentro del juego:"
grep -E 'OK |FALLO |sigue aquí|has the following|PRUEBA TERMINADA' server.log
echo "--- errores que nombran voltaje:"
grep -iE 'voltaje|prueba:' server.log | grep -iE 'error|exception|missing|failed' | head -20
grep -iE "couldn't (parse|load)|Parsing error|Exception ticking|crash" server.log | head -20
if ! kill -0 $PID 2>/dev/null && ! grep -q 'PRUEBA TERMINADA' server.log; then
  echo "El servidor se cayó durante la prueba:"; tail -80 server.log; exit 1
fi
parar
exit 0
