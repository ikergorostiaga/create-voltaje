execute if entity @a[x=-3,y=-61,z=-242,dx=7,dy=3,dz=7] run say OK el tubo te lleva a la Casa
execute unless entity @a[x=-3,y=-61,z=-242,dx=7,dy=3,dz=7] run say FALLO el tubo te lleva a la Casa
tp @a 1.9 -60 -213.6 180 8
say ESCENA 113
schedule function escena:e114 9s
