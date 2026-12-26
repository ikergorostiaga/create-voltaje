effect give @a resistance infinite 3 true
kill @e[type=voltaje_espacio:rape_abisal]
execute at @e[tag=bat] run summon voltaje_espacio:leviatan ^ ^6 ^26 {Tags:["lev"],PersistenceRequired:1b,Rotation:[135f,0f]}
say ESCENA 320
schedule function escena:e321 48s
