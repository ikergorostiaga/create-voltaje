voltaje_cromo ritmo 20
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
time set 14200
place template voltaje_cromo:clinica -46 -60 30
gamemode spectator @a
tp @a -37.5 -50 64 facing -37.5 -46.62 43
say ESCENA 444
schedule function escena:e445 9s
