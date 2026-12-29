gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
time set 13400
fill 50 -61 -10 70 -61 10 stone_bricks
setblock 60 -60 0 voltaje_defensa:nucleo_guerra
data merge block 60 -60 0 {Prisa:1b,Energy:200000}
data merge block 0 -60 0 {Prisa:1b,Energy:200000,Vida:400f}
tp @a 63.4 -58.4 -4 facing 60.5 -59.6 0.5
schedule function escena:e409b 3s
schedule function escena:e409c 26s
say ESCENA 409
schedule function escena:e410 38s
