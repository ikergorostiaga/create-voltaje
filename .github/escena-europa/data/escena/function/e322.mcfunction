kill @e[tag=lev]
kill @e[tag=bat]
gamemode survival @a
clear @a
item replace entity @a armor.head with voltaje_espacio:casco_espacial[voltaje_espacio:visor=true]
item replace entity @a armor.chest with voltaje_espacio:mochila_espacial[voltaje_espacio:oxigeno=640]
item replace entity @a armor.legs with voltaje_espacio:pantalones_espaciales
item replace entity @a armor.feet with voltaje_espacio:botas_espaciales
execute in voltaje_espacio:europa run fill -48 240 -48 -32 240 -32 voltaje_espacio:ladrillos_europeos
execute in voltaje_espacio:europa run fill -47 241 -47 -33 244 -33 air
execute in voltaje_espacio:europa run tp @a -40 241 -46 0 0
execute in voltaje_espacio:europa run summon iron_golem -40 241 -37 {NoAI:1b,Rotation:[180f,0f]}
item replace entity @a hotbar.0 with voltaje_espacio:arpon_electrico[voltaje:energia=200000]
item replace entity @a hotbar.1 with voltaje_espacio:tridente_leviatan
say ESCENA 322
schedule function escena:e323 26s
