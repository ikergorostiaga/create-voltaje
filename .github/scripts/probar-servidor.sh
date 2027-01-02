#!/usr/bin/env bash
# Arranca un servidor de Minecraft con Create, Voltaje, Voltaje: Defensa, Voltaje: Espacio, Voltaje: Cromo y Voltaje: Jurásico y comprueba que llega a "Done". Luego un datapack
# (.github/prueba-defensa) prueba las torretas, las oleadas, la Luna y el cohete dentro del juego, y escribe OK o FALLO en el log.
# (el servidor del subproyecto "enjambre" carga los once mods)
set -u
RUN=enjambre/run
mkdir -p $RUN/world/datapacks && echo "eula=true" > $RUN/eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\ngenerate-structures=true\ngenerator-settings={"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:plains","structure_overrides":[]}\ndifficulty=hard\nfunction-permission-level=4\nmax-tick-time=-1\n' > $RUN/server.properties
cp -r .github/prueba-defensa $RUN/world/datapacks/
# con SOLO=enjambre se prueban solo las cosas del enjambre, sin esperar a los otros diez mods
FIN='PRUEBA TERMINADA'
if [ "${SOLO:-}" = enjambre ]; then
  FIN='ENJAMBRE TERMINADO'
  C=$RUN/world/datapacks/prueba-defensa/data/prueba/function/cargar.mcfunction
  { grep -E '^(gamerule|time|tick rate|scoreboard)' $C; echo 'schedule function prueba:enjambre_carga 1s'; echo 'schedule function prueba:enjambre 6s'; } > /tmp/cargar && cp /tmp/cargar $C
fi
./gradlew :enjambre:runServer --no-daemon > server.log 2>&1 &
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
for i in $(seq 1 150); do
  if grep -q "$FIN" server.log; then break; fi
  if ! kill -0 $PID 2>/dev/null; then break; fi
  sleep 5
done
echo "--- prueba dentro del juego:"
grep -E 'OK |FALLO |sigue aquí|PRUEBA TERMINADA' server.log
echo "--- la ciudad:"
grep -E 'PLANO |Los edificios: |La vida en la ciudad: |El plano: ' server.log | cut -c1-6000
echo "--- errores que nombran voltaje:"
grep -iE 'voltaje|prueba:' server.log | grep -iE 'error|exception|missing|failed' | head -20
grep -iE "couldn't (parse|load)|Parsing error|Exception ticking|crash" server.log | head -20
if ! kill -0 $PID 2>/dev/null && ! grep -q "$FIN" server.log; then
  echo "El servidor se cayó durante la prueba:"; tail -80 server.log; exit 1
fi
parar
exit 0
