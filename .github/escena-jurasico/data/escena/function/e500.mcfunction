clear @a
effect clear @a
effect give @a regeneration infinite 4 true
time set 3000
gamemode survival @a
item replace entity @a hotbar.0 with voltaje_jurasico:limpiadora_fosiles
item replace entity @a hotbar.1 with voltaje_jurasico:poste_contencion
item replace entity @a hotbar.2 with voltaje_jurasico:rifle_dardos
tp @a 0.5 -60 0.5 0 10
say ESCENA 500
schedule function escena:fin 240s
