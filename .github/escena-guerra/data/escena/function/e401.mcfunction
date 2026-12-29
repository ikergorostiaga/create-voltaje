gamemode spectator @a
clear @a
effect clear @a
data merge block 0 -60 0 {Energy:200000,Dificultad:2,Prisa:1b}
data merge block 9 -56 -9 {Energy:40000}
data merge block -9 -56 9 {Energy:40000}
data merge block 9 -56 9 {Energy:40000}
data merge block -9 -56 -9 {Energy:40000}
tp @a 7 -57 -8 facing 0.5 -59.6 0.5
setblock 0 -60 1 redstone_block
say ESCENA 401
schedule function escena:e401b 4s
schedule function escena:e402 5s
