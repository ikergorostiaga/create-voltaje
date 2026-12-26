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
execute at @e[tag=barro] run summon voltaje_espacio:medusa_europa ~2 ~3 ~2 {NoAI:1b,Tags:["pose"],PersistenceRequired:1b}
execute at @e[tag=barro] run summon voltaje_espacio:medusa_europa ~-1 ~4 ~3 {NoAI:1b,Tags:["pose"],PersistenceRequired:1b}
execute at @e[tag=barro] run summon voltaje_espacio:rape_abisal ~0.5 ~1.6 ~1 {NoAI:1b,Rotation:[160f,0f],Tags:["pose"],PersistenceRequired:1b}
execute at @e[tag=barro] run summon voltaje_espacio:rape_abisal ~3.5 ~1.2 ~4 {NoAI:1b,Rotation:[60f,0f],Tags:["pose"],PersistenceRequired:1b}
execute in voltaje_espacio:europa positioned -224 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned -224 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned -224 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned -224 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned -224 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned -112 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned -112 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned -112 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned -112 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned -112 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 0 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 0 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 0 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 0 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 112 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 112 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 112 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 112 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 112 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 224 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 224 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 224 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 224 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute in voltaje_espacio:europa positioned 224 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:caos_europeo unless entity @e[tag=caos] run summon marker ~ ~ ~ {Tags:["caos"]}
execute if entity @e[tag=caos] run say OK el hielo roto
execute unless entity @e[tag=caos] run say FALLO el hielo roto
execute as @e[tag=caos] run data get entity @s Pos
schedule function escena:montado 8s
