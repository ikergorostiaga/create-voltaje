execute if block 80 -60 60 voltaje_defensa:mina_electrica[activa=true] run say OK mina eléctrica armada
summon zombie 60 -60 60 {Tags:["alambrada"]}
summon zombie 70 -60 60 {Tags:["mina1"]}
summon zombie 80 -60 60 {Tags:["mina2"]}
summon zombie 90 -60 60 {Tags:["mina3"]}
schedule function prueba:minas 1s
