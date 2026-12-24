clear @a
time set 6000
kill @e[type=!player,type=!item_frame,x=96,y=-70,z=-352,dx=112,dy=200,dz=112]
gamemode spectator @a
effect give @a night_vision 1 0 true
summon voltaje_defensa:ovni 135 -57.5 -270 {NoAI:1b,Tipo:0,Tropa:0}
summon voltaje_defensa:ovni 141.5 -57 -271 {NoAI:1b,Tipo:1,Tropa:0}
summon voltaje_defensa:platillo 147.5 -60 -270 {Energia:900000,Rotation:[25f,0f]}
summon voltaje_defensa:marciano 137.5 -60 -267 {NoAI:1b,Rotation:[10f,0f]}
summon voltaje_defensa:marciano 139 -60 -266 {NoAI:1b,Rotation:[-25f,0f]}
summon voltaje_defensa:marciano 143.8 -60 -266.5 {NoAI:1b,Rotation:[40f,0f]}
tp @a 141 -58.6 -260 180 2
say ESCENA 284
schedule function escena:e284b 7s
schedule function escena:e284c 10s
schedule function escena:e284d 13s
schedule function escena:e284e 16s
schedule function escena:e285 20s
