# --- el aire de las habitaciones, en unas cajas en el cielo de la Luna
execute in voltaje_espacio:luna run fill -60 220 40 -47 224 46 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:luna run setblock -60 222 42 voltaje:cable
execute in voltaje_espacio:luna run setblock -60 222 43 glass_pane
execute in voltaje_espacio:luna run setblock -55 224 43 iron_trapdoor[half=bottom]
execute in voltaje_espacio:luna run setblock -50 224 43 voltaje:cable
execute in voltaje_espacio:luna run setblock -47 221 43 iron_door[facing=east,half=lower]
execute in voltaje_espacio:luna run setblock -47 222 43 iron_door[facing=east,half=upper]
execute in voltaje_espacio:luna run setblock -59 221 41 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:luna run data merge block -59 221 41 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:3}]}}
execute in voltaje_espacio:luna run summon villager -48 221 45 {NoAI:1b,Tags:["luna","lejos"]}
execute in voltaje_espacio:luna run fill -60 220 49 -49 224 60 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:luna run setblock -59 221 50 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:luna run data merge block -59 221 50 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:3}]}}
execute in voltaje_espacio:luna run summon villager -58 221 51 {NoAI:1b,Tags:["luna","cerca"]}
execute in voltaje_espacio:luna run summon villager -50 221 59 {NoAI:1b,Tags:["luna","sinllenar"]}
execute in voltaje_espacio:luna run fill -44 220 40 -38 224 46 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:luna run setblock -38 222 43 air
execute in voltaje_espacio:luna run setblock -43 221 41 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:luna run data merge block -43 221 41 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:3}]}}
execute in voltaje_espacio:luna run fill -44 220 49 -36 224 55 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:luna run fill -40 221 50 -40 223 54 voltaje_espacio:panel_base
execute in voltaje_espacio:luna run setblock -40 221 52 iron_door[facing=east,half=lower]
execute in voltaje_espacio:luna run setblock -40 222 52 iron_door[facing=east,half=upper]
execute in voltaje_espacio:luna run setblock -43 221 50 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:luna run data merge block -43 221 50 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:3}]}}
execute in voltaje_espacio:luna run summon villager -37 221 54 {NoAI:1b,Tags:["luna","alotrolado"]}
execute in voltaje_espacio:luna run fill -33 220 49 -27 224 55 voltaje_espacio:panel_base hollow
execute in voltaje_espacio:luna run setblock -33 221 52 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:luna run data merge block -33 221 52 {Energia:200000,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:3}]}}
execute in voltaje_espacio:luna run setblock -30 221 52 voltaje_espacio:generador_oxigeno
execute in voltaje_espacio:luna run data merge block -30 221 52 {Energia:0,Hielo:{Size:1,Items:[{Slot:0,id:"voltaje_espacio:hielo_lunar",count:3}]}}
schedule function prueba:aire_mirar 13s
