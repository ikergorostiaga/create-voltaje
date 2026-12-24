# los cazas contra las torretas y los robots
kill @e[type=!player,type=!item_frame,x=96,y=-70,z=-352,dx=112,dy=200,dz=112]
time set 15500
data merge block 132 -58 -292 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
data merge block 148 -58 -292 {Energy:40000,Items:{Size:1,Items:[{Slot:0,id:"voltaje_defensa:balas",count:64}]}}
summon voltaje_defensa:soldado_robot 137 -60 -286 {Rotation:[0f,0f]}
summon voltaje_defensa:soldado_robot 144 -60 -286 {Rotation:[0f,0f]}
summon voltaje_defensa:ovni 130 -50 -300 {Tipo:0,Tropa:0,PersistenceRequired:1b}
summon voltaje_defensa:ovni 150 -50 -300 {Tipo:0,Tropa:0,PersistenceRequired:1b}
summon voltaje_defensa:ovni 140 -48 -310 {Tipo:0,Tropa:0,PersistenceRequired:1b}
tp @a 140 -56 -268 180 -2
say ESCENA 286
schedule function escena:e287 20s
