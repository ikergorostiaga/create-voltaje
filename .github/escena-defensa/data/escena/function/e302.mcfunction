gamemode survival @a
execute as @a run voltaje_campana completar @s voltaje:bateria
give @a voltaje:cable 12
say ESCENA 302
schedule function escena:e303 60s
