execute positioned 40.5 -60 0.5 if entity @e[tag=b4,distance=5..] run say OK el motorista va a por su enemigo
execute positioned 40.5 -60 0.5 unless entity @e[tag=b4,distance=5..] run say FALLO el motorista va a por su enemigo
execute if data entity @e[tag=b3,limit=1] Offers.Recipes[12] run say OK el cirujano tiene trece cosas en la tienda
execute unless data entity @e[tag=b3,limit=1] Offers.Recipes[12] run say FALLO el cirujano tiene trece cosas en la tienda
execute if data entity @e[tag=b2,limit=1] "neoforge:attachments"."voltaje_cromo:cuerpo" run say OK el ciberpsicópata va cromado
execute unless data entity @e[tag=b2,limit=1] "neoforge:attachments"."voltaje_cromo:cuerpo" run say FALLO el ciberpsicópata va cromado
kill @e[tag=b4]
kill @e[tag=b5]
kill @e[tag=b6]
damage @e[tag=b1,limit=1] 5000 minecraft:generic
schedule function prueba:cromo_calle_jefe2 3s
