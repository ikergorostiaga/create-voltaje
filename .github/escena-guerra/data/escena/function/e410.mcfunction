gamemode creative @a
clear @a
effect clear @a
time set 4000
kill @e[type=!player]
setblock 60 -60 0 air
tp @a 30 -60 30 facing 30 -61.4 36
item replace entity @a hotbar.0 with voltaje_defensa:nucleo_guerra
item replace entity @a hotbar.1 with voltaje_defensa:chatarra_asedio
schedule function escena:e410b 5s
say ESCENA 410
schedule function escena:fin 20s
