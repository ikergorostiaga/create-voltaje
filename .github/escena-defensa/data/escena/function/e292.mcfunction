# tu platillo
setblock 140 -60 -298 air
kill @e[type=!player,type=!item_frame,x=96,y=-70,z=-352,dx=112,dy=200,dz=112]
time set 6000
clear @a
gamemode survival @a
effect give @a resistance infinite 5 true
summon voltaje_defensa:platillo 140 -60 -262 {Energia:900000,Tags:["plati"],Rotation:[180f,0f]}
summon pig 140 -60 -270 {NoAI:0b}
summon husk 137 -60 -284 {NoAI:1b,Tags:["orb6"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
summon husk 143 -60 -286 {NoAI:1b,Tags:["orb6"],Rotation:[0f,0f],attributes:[{id:"minecraft:generic.max_health",base:1000}],Health:1000f}
tp @a 140 -60 -258 180 10
execute as @a run ride @s mount @e[tag=plati,limit=1]
say ESCENA 292
schedule function escena:e292b 9s
schedule function escena:e292b 11s append
schedule function escena:e292b 13s append
schedule function escena:e293 38s
