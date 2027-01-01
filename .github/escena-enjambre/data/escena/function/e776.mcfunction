ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s humano
time set 4000
tp @a 0.5 -60 6.5 180 5
item replace entity @a hotbar.0 with voltaje_enjambre:semilla_nanites
item replace entity @a hotbar.1 with voltaje_enjambre:nido
item replace entity @a hotbar.2 with voltaje_enjambre:modulo_cazador
item replace entity @a hotbar.3 with voltaje_enjambre:nucleo_reina
item replace entity @a hotbar.4 with voltaje_enjambre:costra
item replace entity @a hotbar.5 with voltaje_enjambre:vena
schedule function escena:e776a 3s
