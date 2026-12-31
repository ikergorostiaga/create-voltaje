execute if entity @a[y=0,dy=150,nbt={RootVehicle:{Entity:{id:"voltaje_espacio:gondola"}}}] run say OK la góndola baja con un jugador dentro
execute unless entity @a[y=0,dy=150,nbt={RootVehicle:{Entity:{id:"voltaje_espacio:gondola"}}}] run say FALLO la góndola baja con un jugador dentro
