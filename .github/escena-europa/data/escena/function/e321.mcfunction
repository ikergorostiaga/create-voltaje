ride @p dismount
gamemode spectator @a
effect give @a night_vision infinite 0 true
data merge entity @e[tag=lev,limit=1] {NoAI:1b}
execute at @e[tag=lev,limit=1] run tp @a ^3.5 ^1.5 ^7 facing ^ ^0.5 ^1
say ESCENA 321
schedule function escena:e322 10s
