execute if entity @a[x=-9000,z=-9000,dx=18000,dz=18000,y=0,dy=150,nbt={RootVehicle:{Entity:{id:"voltaje_espacio:gondola"}}}] run say OK la góndola baja con un jugador dentro
execute unless entity @a[x=-9000,z=-9000,dx=18000,dz=18000,y=0,dy=150,nbt={RootVehicle:{Entity:{id:"voltaje_espacio:gondola"}}}] run say FALLO la góndola baja con un jugador dentro
