# el transmisor: su pantalla, la llamada y la invasión entera
kill @e[type=!player,type=!item_frame,x=96,y=-70,z=-352,dx=112,dy=200,dz=112]
time set 15500
gamemode creative @a
data merge block 146 -60 -304 {Energy:200000}
tp @a 146.5 -60 -300.5 180 20
say ESCENA 290
schedule function escena:e291 17s
