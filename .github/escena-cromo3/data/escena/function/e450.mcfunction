voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
place template voltaje_cromo:guarida_oxido 49 -63 34
gamemode spectator @a
tp @a 63.5 -55 79 facing 63.5 -55.62 58
say ESCENA 450
schedule function escena:e451 7s
