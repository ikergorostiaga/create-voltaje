gamemode spectator @a
clear @a
effect clear @a
kill @e[tag=golem]
summon iron_golem 116 -57 27 {NoAI:1b,Tags:["golem"],Health:900f,attributes:[{id:"minecraft:generic.max_health",base:900}]}
tp @e[type=voltaje:argos,limit=1] 116 -57 34 180 0
tp @a 126.6 -54.6 32 facing 115 -56 30.5
schedule function escena:e364b 2s
say ESCENA 364
schedule function escena:e365 18s
