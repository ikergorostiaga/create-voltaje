execute if entity @e[type=voltaje_defensa:capsula_bunker] run say FALLO la cápsula se despliega
clear @a
gamemode spectator @a
tp @a 70.5 -60 -131.6 0 8
say ESCENA 95
schedule function escena:e96 9s
