execute unless entity @e[tag=c3bala,nbt={Health:20.0f}] run say OK la bala inteligente da en el blanco
execute if entity @e[tag=c3bala,nbt={Health:20.0f}] run say FALLO la bala inteligente da en el blanco
execute unless entity @e[tag=g2,nbt={Health:28.0f}] run say OK el pandillero de la pistola dispara a la otra banda
execute if entity @e[tag=g2,nbt={Health:28.0f}] run say FALLO el pandillero de la pistola dispara a la otra banda
execute unless entity @e[tag=g4,nbt={Health:28.0f}] run say OK y el de la katana la corta
execute if entity @e[tag=g4,nbt={Health:28.0f}] run say FALLO y el de la katana la corta
execute if data entity @e[tag=g3,limit=1] "neoforge:attachments"."voltaje_cromo:cuerpo" run say OK los pandilleros llevan cromo
execute unless data entity @e[tag=g3,limit=1] "neoforge:attachments"."voltaje_cromo:cuerpo" run say FALLO los pandilleros llevan cromo
kill @e[tag=!luna,type=!voltaje_espacio:cohete_carga,type=!voltaje_espacio:colono_venus,type=!voltaje_espacio:gondola,type=!player]
summon voltaje_cromo:jefe_banda -14.5 -60 0.5 {Tags:["b1"],PersistenceRequired:1b,Rotation:[0f,0f],Banda:0,attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}]}
summon voltaje_cromo:ciberpsicopata -14.5 -60 36.5 {Tags:["b2"],PersistenceRequired:1b,Rotation:[0f,0f],attributes:[{id:"minecraft:generic.movement_speed",base:0.0d}]}
summon voltaje_cromo:cirujano 8.5 -60 36.5 {Tags:["b3"],PersistenceRequired:1b,Rotation:[0f,0f]}
summon voltaje_cromo:moto_neon 40.5 -60 0.5 {Tags:["b4"],Energia:200000,Color:9,Rotation:[0f,0f],Passengers:[{id:"voltaje_cromo:pandillero",Tags:["b5"],PersistenceRequired:1b,Banda:0,Clase:1}]}
summon voltaje_cromo:pandillero 40.5 -60 30.5 {Tags:["b6"],PersistenceRequired:1b,Rotation:[180f,0f],Banda:1,Clase:0,NoAI:1b,Health:28f}
schedule function prueba:cromo_calle_jefe 3s
