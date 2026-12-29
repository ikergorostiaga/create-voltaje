gamemode creative @a
clear @a
effect clear @a
function escena:e407m with storage escena:guerra
item replace entity @a hotbar.0 with voltaje_defensa:fusil[voltaje_defensa:municion=30]
say ESCENA 407
schedule function escena:e408 14s
