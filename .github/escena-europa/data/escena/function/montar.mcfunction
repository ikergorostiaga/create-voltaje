execute in voltaje_espacio:europa run summon marker 24.5 111 24.5 {Tags:["algas","fondo"]}
execute in voltaje_espacio:europa run summon marker -8.5 111 40.5 {Tags:["coral","fondo"]}
execute in voltaje_espacio:europa run summon marker -8.5 111 -8.5 {Tags:["fumarolas","fondo"]}
execute in voltaje_espacio:europa run summon marker -24.5 111 24.5 {Tags:["barro","fondo"]}
execute as @e[tag=fondo] run function escena:baja
execute in voltaje_espacio:europa run place structure voltaje_espacio:base_europa 48 0 48
execute in voltaje_espacio:europa positioned 48 0 48 positioned over motion_blocking rotated 0 0 positioned ^ ^-1 ^-4 if block ^ ^-51 ^14 voltaje_espacio:baliza_sonar run summon marker ~ ~ ~ {Rotation:[0f,0f],Tags:["base"]}
execute in voltaje_espacio:europa positioned 48 0 48 positioned over motion_blocking rotated 90 0 positioned ^ ^-1 ^-4 if block ^ ^-51 ^14 voltaje_espacio:baliza_sonar run summon marker ~ ~ ~ {Rotation:[90f,0f],Tags:["base"]}
execute in voltaje_espacio:europa positioned 48 0 48 positioned over motion_blocking rotated 180 0 positioned ^ ^-1 ^-4 if block ^ ^-51 ^14 voltaje_espacio:baliza_sonar run summon marker ~ ~ ~ {Rotation:[180f,0f],Tags:["base"]}
execute in voltaje_espacio:europa positioned 48 0 48 positioned over motion_blocking rotated 270 0 positioned ^ ^-1 ^-4 if block ^ ^-51 ^14 voltaje_espacio:baliza_sonar run summon marker ~ ~ ~ {Rotation:[270f,0f],Tags:["base"]}
execute if entity @e[tag=base] run say OK la base
execute unless entity @e[tag=base] run say FALLO la base
execute as @e[tag=base] run data get entity @s Pos
execute in voltaje_espacio:europa positioned -40 0 -40 positioned over motion_blocking run summon marker ~ ~ ~ {Tags:["geiser"]}
execute at @e[tag=geiser] run fill ~-3 ~-1 ~-3 ~3 ~-1 ~3 voltaje_espacio:escarcha_europea
execute at @e[tag=geiser] run fill ~-1 ~-1 ~-1 ~1 ~-1 ~1 voltaje_espacio:hielo_rojizo
execute at @e[tag=geiser] run setblock ~ ~ ~ voltaje_espacio:geiser
setblock -40 -60 40 command_block{auto:1b,Command:"execute in voltaje_espacio:europa positioned 0 170 0 run locate biome voltaje_espacio:caos_europeo"}
setblock -39 -60 40 command_block{auto:1b,Command:"execute in voltaje_espacio:europa positioned 0 170 0 run locate biome voltaje_espacio:llanuras_heladas"}
execute at @e[tag=barro] run summon voltaje_espacio:medusa_europa ~2 ~3 ~2 {NoAI:1b,Tags:["pose"],PersistenceRequired:1b}
execute at @e[tag=barro] run summon voltaje_espacio:medusa_europa ~-1 ~4 ~3 {NoAI:1b,Tags:["pose"],PersistenceRequired:1b}
execute at @e[tag=barro] run summon voltaje_espacio:rape_abisal ~0.5 ~1.6 ~1 {NoAI:1b,Rotation:[160f,0f],Tags:["pose"],PersistenceRequired:1b}
execute at @e[tag=barro] run summon voltaje_espacio:rape_abisal ~3.5 ~1.2 ~4 {NoAI:1b,Rotation:[60f,0f],Tags:["pose"],PersistenceRequired:1b}
schedule function escena:montado 8s
