# sin generadores, aturdida; y cómo cae
kill @e[type=voltaje_defensa:ovni]
damage @e[tag=nodri,limit=1] 600 generic
damage @e[tag=nodri,limit=1] 600 generic
tp @a 128 -58 -270 205 -28
say ESCENA 289
schedule function escena:e289b 4s
schedule function escena:e289c 10s
schedule function escena:e290 24s
