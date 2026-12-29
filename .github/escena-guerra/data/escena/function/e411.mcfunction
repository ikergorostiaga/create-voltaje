gamemode survival @a
clear @a
effect give @a resistance infinite 4 true
kill @e[type=!player]
time set 4000
tp @a 30 -60 30 facing 30 -61.4 36
item replace entity @a hotbar.0 with voltaje_defensa:barco_guerra
item replace entity @a hotbar.1 with voltaje_defensa:cofre_pirata
item replace entity @a hotbar.2 with voltaje_defensa:nucleo_guerra
say ESCENA 411
