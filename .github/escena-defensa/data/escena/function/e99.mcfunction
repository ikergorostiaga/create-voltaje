gamemode creative @a
effect clear @a
kill @e[type=!player]
place template voltaje_defensa:base_enemiga -30 -61 -190
fill -20 -40 -156 -16 -40 -156 barrier
tp @a -18 -39 -156 180 42
say ESCENA 99
schedule function escena:e100 9s
