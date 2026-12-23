kill @e[tag=titan]
kill @e[type=item]
effect give @a resistance infinite 5 true
effect give @a night_vision infinite 0 true
gamemode survival @a
summon voltaje_defensa:titan 60 -60 -172 {Rotation:[0f,0f],Tags:["titan"],PersistenceRequired:1b}
tp @a 60 -60 -146 180 -8
say ESCENA 98
schedule function escena:e98b 22s
schedule function escena:e99 34s
