#!/usr/bin/env bash
# Arranca un servidor de Minecraft con Create y Voltaje y comprueba que llega a "Done".
set -u
mkdir -p run && echo "eula=true" > run/eula.txt
printf 'online-mode=false\nlevel-type=minecraft\\:flat\n' > run/server.properties
./gradlew runServer --no-daemon > server.log 2>&1 &
PID=$!
for i in $(seq 1 120); do
  if grep -q 'Done (' server.log; then
    echo "El servidor arrancó bien."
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
