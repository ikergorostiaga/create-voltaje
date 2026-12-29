voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
say ESCENA 452
schedule function escena:fin 4s
