execute if entity @a[x=57,y=-61,z=-242,dx=7,dy=3,dz=7] run say OK el tubo te lleva al Puerto
execute unless entity @a[x=57,y=-61,z=-242,dx=7,dy=3,dz=7] run say FALLO el tubo te lleva al Puerto
tp @a 60.5 -60 -237.2 180 26
say ESCENA 112
schedule function escena:e113 16s
