kill @e[tag=pose]
time set 6000
ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
gamemode survival @a
gamemode spectator @a
voltaje_cromo ciudad ir @a[limit=1] PARADA -30.5 0.4 -20 20 -6
schedule function escena:e542p 14s
