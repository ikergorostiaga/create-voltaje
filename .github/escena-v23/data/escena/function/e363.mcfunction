gamemode spectator @a
clear @a
effect clear @a
data merge entity @e[type=voltaje:argos,limit=1] {Despierto:0b,Calor:0f}
tp @e[type=voltaje:argos,limit=1] 116 -57 34 180 0
tp @a 120.3 -54.8 24.7 facing 115.6 -56 34
schedule function escena:e363b 2s
say ESCENA 363
schedule function escena:e364 22s
