"""Fondos de pantalla de la v0.9 (parten de trituradora.png). python3 gui_nuevas.py"""
import sys
from PIL import Image
BASE='/home/user/create-voltaje/src/main/resources/assets/voltaje/textures/gui/'
P=(198,198,198,255); D=(55,55,55,255); G=(139,139,139,255); W=(255,255,255,255); DD=(85,85,85,255)
def slot(im,x,y,big=False):
    # x,y = posición del objeto (como en TipoGui); el hueco empieza en x-1,y-1
    x0,y0=x-1,y-1; n=18
    for i in range(n):
        for j in range(n):
            c=G
            if i==0 or j==0: c=D
            if i==n-1 or j==n-1: c=W
            if (i==n-1 and j==0) or (i==0 and j==n-1): c=G
            im.putpixel((x0+i,y0+j),c)
def flecha(im,x,y):
    # flecha gris de 22x15 como la del horno, fija (decorativa)
    for i in range(22):
        for j in range(15):
            pass
    pts=[]
    for i in range(0,15):
        for j in range(6,9): im.putpixel((x+i,y+j),DD)
    for k in range(0,7):
        for j in range(7-k,8+k): im.putpixel((x+21-7+ (6-k)+0,y+j),DD) if False else None
    for k in range(7):
        for j in range(-k,k+1): im.putpixel((x+21-k,y+7+j),DD)
def hacer(nombre,huecos,energia=True,flechas=()):
    im=Image.open(BASE+'trituradora.png').convert('RGBA')
    x0=24 if energia else 7
    for x in range(x0,170):
        for y in range(15,78): im.putpixel((x,y),P)
    for (x,y) in huecos: slot(im,x,y)
    for (x,y) in flechas: flecha(im,x,y)
    im.save(BASE+nombre+'.png')
def rejilla(x): return [(x+18*c,17+18*r) for r in range(3) for c in range(3)]
hacer('cosechadora',rejilla(62))
hacer('criadora',rejilla(62))
hacer('excavadora',rejilla(62))
hacer('esquiladora',[(44,26),(44,44)]+rejilla(98),flechas=[(68,35)])
hacer('taladora',[(44,17),(44,35),(44,53)]+rejilla(98),flechas=[(68,35)])
hacer('tubo_filtro',[(80,35)],energia=False)
# el tubo con filtro no gasta energía: sin rayo arriba a la izquierda
im=Image.open(BASE+'tubo_filtro.png').convert('RGBA')
for x in range(7,30):
    for y in range(4,15): im.putpixel((x,y),P)
im.save(BASE+'tubo_filtro.png')
