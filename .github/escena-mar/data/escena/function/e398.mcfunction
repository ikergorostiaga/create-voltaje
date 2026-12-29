gamemode creative @a
clear @a
effect clear @a
kill @e[type=!player]
time set 5000
setblock 0 -54 1 air
data merge block 0 -54 0 {EnCurso:0b}
summon zombie 0 -54 -14.5 {NoAI:1b,Health:900f,attributes:[{id:"minecraft:generic.max_health",base:900}]}
tp @a 0 -54 -8 facing 0 -53 -14
item replace entity @a hotbar.0 with voltaje_defensa:trabuco[voltaje_defensa:municion=1]
item replace entity @a hotbar.1 with voltaje_defensa:barco_guerra
item replace entity @a hotbar.2 with voltaje_defensa:bandera_pirata
item replace entity @a hotbar.3 with voltaje_defensa:cofre_pirata
item replace entity @a hotbar.4 with voltaje_defensa:pirata_spawn_egg
item replace entity @a hotbar.5 with voltaje_defensa:balandra_pirata_spawn_egg
item replace entity @a hotbar.6 with voltaje_defensa:galeon_pirata_spawn_egg
schedule function escena:e398b 5s
say ESCENA 398
schedule function escena:fin 30s
