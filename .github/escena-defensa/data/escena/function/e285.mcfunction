# de noche, el abductor se lleva a los animales
kill @e[type=!player,type=!item_frame,x=96,y=-70,z=-352,dx=112,dy=200,dz=112]
time set 15500
summon cow 118 -60 -284 {Rotation:[90f,0f]}
summon pig 121 -60 -281
summon sheep 116 -60 -279
summon voltaje_defensa:ovni 122 -46 -296 {Tipo:1,Tropa:0,PersistenceRequired:1b}
tp @a 118.5 -56.5 -268 180 -4
say ESCENA 285
schedule function escena:e286 26s
