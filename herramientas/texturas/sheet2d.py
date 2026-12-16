import sys, glob
from PIL import Image, ImageDraw
FIRST=True
T='/home/user/create-voltaje/src/main/resources/assets/voltaje/textures/'
def sheet(names, path, z=12, cols=6, kind='block'):
    ims=[]
    for n in names:
        im=Image.open(T+kind+'/'+n+'.png').convert('RGBA')
        if im.height>im.width:  # animada: muestra fotogramas en fila
            fr=1 if FIRST else im.height//im.width; w=im.width
            row=Image.new('RGBA',(w*min(fr,4)+ (min(fr,4)-1),w),(0,0,0,0))
            for i in range(min(fr,4)): row.paste(im.crop((0,i*w,w,i*w+w)),(i*(w+1),0))
            im=row
        ims.append((n,im))
    cw=max(i.width for _,i in ims)*z+10; ch=max(i.height for _,i in ims)*z+22
    rows=(len(ims)+cols-1)//cols
    S=Image.new('RGBA',(cols*cw,rows*ch),(40,42,46,255)); d=ImageDraw.Draw(S)
    for k,(n,im) in enumerate(ims):
        x=(k%cols)*cw; y=(k//cols)*ch
        S.paste(im.resize((im.width*z,im.height*z),Image.NEAREST),(x+5,y+18))
        d.text((x+5,y+3),n,fill=(220,220,220,255))
    S.save(path)
if __name__=='__main__':
    sheet(sys.argv[2].split(','), sys.argv[1], int(sys.argv[3]) if len(sys.argv)>3 else 12)
