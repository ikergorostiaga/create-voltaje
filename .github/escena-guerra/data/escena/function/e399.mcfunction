gamemode spectator @a
clear @a
effect clear @a
kill @e[type=!player]
time set 4000
data merge block 0 -60 0 {Energy:150000,Vida:400f,Escudo:200f}
tp @a 3.4 -59.6 -3.2 facing 0.5 -60.7 0.5
say ESCENA 399
schedule function escena:e400 14s
