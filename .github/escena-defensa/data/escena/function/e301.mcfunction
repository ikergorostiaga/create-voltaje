data merge block 310 -60 3 {Marcha:0b,Quita:0b}
setblock 312 -60 8 voltaje:trofeo[facing=south]
setblock 314 -60 8 voltaje:base_constructora[facing=south]
tp @a 313.5 -60 10.8 180 20
clear @a
item replace entity @a hotbar.0 with voltaje:libro_misiones
item replace entity @a hotbar.1 with voltaje:plano_construccion
item replace entity @a hotbar.2 with voltaje:plano_construccion[voltaje:plano={id:"00000000000000000000000000000000",x:11,y:13,z:11,bloques:640}]
item replace entity @a hotbar.3 with voltaje:base_constructora
item replace entity @a hotbar.4 with voltaje:trofeo
say ESCENA 301
schedule function escena:e302 24s
