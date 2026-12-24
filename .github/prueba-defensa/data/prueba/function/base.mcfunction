# --- la base: gravedad por habitación, el huerto, la esclusa y el rover
execute in voltaje_espacio:luna run fill -24 220 40 -11 224 46 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:luna run setblock -23 221 41 voltaje_espacio:generador_gravedad
execute in voltaje_espacio:luna run data merge block -23 221 41 {Energia:200000,Modo:2,Radio:4}
execute in voltaje_espacio:luna run summon armor_stand -12 221 45 {NoGravity:1b,Tags:["luna","gdentro"]}
execute in voltaje_espacio:luna run summon armor_stand -21.5 221 38.5 {NoGravity:1b,Tags:["luna","gfuera"]}
execute in voltaje_espacio:luna run fill -24 220 49 -18 224 55 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:luna run setblock -23 221 50 voltaje_espacio:huerto_espacial
execute in voltaje_espacio:luna run data merge block -23 221 50 {Energia:60000,Crece:2900,Semilla:{Size:1,Items:[{Slot:0,id:"minecraft:carrot",count:1}]}}
execute in voltaje_espacio:luna run summon villager -19 221 54 {NoAI:1b,Tags:["luna","hvive"]}
execute in voltaje_espacio:luna run fill -14 220 49 -4 224 60 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:luna run setblock -13 221 50 voltaje_espacio:huerto_espacial
execute in voltaje_espacio:luna run data merge block -13 221 50 {Energia:60000,Crece:2900,Semilla:{Size:1,Items:[{Slot:0,id:"minecraft:carrot",count:1}]}}
execute in voltaje_espacio:luna run setblock -13 221 58 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:luna run data merge block -13 221 58 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:3}]}}
execute in voltaje_espacio:luna run summon villager -5 221 59 {NoAI:1b,Tags:["luna","hlejos"]}
execute in voltaje_espacio:luna run summon villager -5 221 50 {NoAI:1b,Tags:["luna","hlejos2"]}
execute in voltaje_espacio:luna run fill 0 220 40 7 224 44 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:luna run fill 0 221 41 0 223 43 voltaje_espacio:compuerta_esclusa[axis=z]
execute in voltaje_espacio:luna run fill 7 221 41 7 223 43 voltaje_espacio:compuerta_esclusa[axis=z]
scoreboard players set #ambas prueba 0
scoreboard players set #una prueba 0
scoreboard players set #otra prueba 0
execute in voltaje_espacio:luna run fill 20 220 40 34 220 54 voltaje_espacio:regolito
execute in voltaje_espacio:luna run summon voltaje_espacio:rover 27 221 47 {Tags:["luna","rover"],Energia:1000,Aire:600,Passengers:[{id:"minecraft:villager",NoAI:1b,Tags:["luna","rvivo"]}]}
setblock 264 -60 244 voltaje:poste_carga
data merge block 264 -60 244 {Energia:200000}
summon voltaje_espacio:rover 266.5 -60 244.5 {Tags:["luna","rcarga"],Energia:0}
schedule function prueba:base_pulsa 3s
schedule function prueba:base_mirar 12s
