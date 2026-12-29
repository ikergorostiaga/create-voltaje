gamemode spectator @a
clear @a
effect clear @a
function escena:e408m with storage escena:guerra
data merge block 0 -60 0 {Vida:400f,Escudo:200f}
say ESCENA 408
schedule function escena:e408b 2s
schedule function escena:e408c 6s
schedule function escena:e409 26s
