kill @e[type=!player]
clear @a
effect clear @a
effect give @a regeneration infinite 4 true
time set 3000
gamemode survival @a
item replace entity @a hotbar.0 with voltaje_jurasico:fosil
item replace entity @a hotbar.1 with voltaje_jurasico:fosil_marino
item replace entity @a hotbar.2 with voltaje_jurasico:ambar
item replace entity @a hotbar.3 with voltaje_jurasico:adn_dino[voltaje_jurasico:especie="trex",voltaje_jurasico:genoma=45]
item replace entity @a hotbar.4 with voltaje_jurasico:huevo_dino[voltaje_jurasico:especie="raptor",voltaje_jurasico:tono=0]
item replace entity @a hotbar.5 with voltaje_jurasico:silla_dino
item replace entity @a hotbar.6 with voltaje_jurasico:rifle_dardos
item replace entity @a hotbar.7 with voltaje_jurasico:dardo
item replace entity @a hotbar.8 with voltaje_jurasico:veneno_dilo
tp @a 0.5 -60 0.5 0 10
say ESCENA 499
schedule function escena:fin 24s
