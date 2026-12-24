# llega la nave nodriza
kill @e[type=!player,type=!item_frame,x=96,y=-70,z=-352,dx=112,dy=200,dz=112]
data merge block 132 -58 -292 {Energy:0}
data merge block 148 -58 -292 {Energy:0}
time set 12900
summon voltaje_defensa:nave_nodriza 140 -15 -300 {PersistenceRequired:1b,Tags:["nodri"]}
tp @a 140 -57 -262 180 -20
say ESCENA 287
schedule function escena:e288 17s
