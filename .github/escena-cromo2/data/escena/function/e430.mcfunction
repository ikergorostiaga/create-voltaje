voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
voltaje_cromo poner @a[limit=1] columna_bateria legendario
voltaje_cromo poner @a[limit=1] brazos_gorila legendario
fill -3 -60 5 4 -57 6 stone
setblock 0 -59 5 iron_ore
setblock 1 -59 5 stone
tp @a 0.5 -60 2.7 0 0
say ESCENA 430
schedule function escena:e431 16s
