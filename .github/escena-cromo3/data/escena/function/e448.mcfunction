voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
place template voltaje_cromo:guarida_neon 20 -63 30
gamemode spectator @a
tp @a 33.5 -57 71 facing 33.5 -56.62 48
say ESCENA 448
schedule function escena:e449 7s
