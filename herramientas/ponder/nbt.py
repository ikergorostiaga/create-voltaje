import gzip, struct, io
# Mini lector/escritor NBT. Valores: dict=compound, list=('list', tagtype, items), tuples ('int', v) etc.
def r(f, t):
    if t==1: return ('byte', struct.unpack('>b', f.read(1))[0])
    if t==2: return ('short', struct.unpack('>h', f.read(2))[0])
    if t==3: return ('int', struct.unpack('>i', f.read(4))[0])
    if t==4: return ('long', struct.unpack('>q', f.read(8))[0])
    if t==5: return ('float', struct.unpack('>f', f.read(4))[0])
    if t==6: return ('double', struct.unpack('>d', f.read(8))[0])
    if t==8: n=struct.unpack('>H', f.read(2))[0]; return f.read(n).decode()
    if t==9:
        et=f.read(1)[0]; n=struct.unpack('>i', f.read(4))[0]; return ('list', et, [r(f, et) for _ in range(n)])
    if t==10:
        d={}
        while True:
            tt=f.read(1)[0]
            if tt==0: return d
            n=struct.unpack('>H', f.read(2))[0]; k=f.read(n).decode(); d[k]=r(f, tt)
    if t==11:
        n=struct.unpack('>i', f.read(4))[0]; return ('ints', list(struct.unpack('>%di'%n, f.read(4*n))))
    if t==7:
        n=struct.unpack('>i', f.read(4))[0]; return ('bytes', f.read(n))
    if t==12:
        n=struct.unpack('>i', f.read(4))[0]; return ('longs', list(struct.unpack('>%dq'%n, f.read(8*n))))
    raise Exception(t)
def load(p):
    f=io.BytesIO(gzip.open(p).read()); t=f.read(1)[0]; n=struct.unpack('>H', f.read(2))[0]; f.read(n); return r(f, t)
TYPES={'byte':1,'short':2,'int':3,'long':4,'float':5,'double':6}
def tid(v):
    if isinstance(v, str): return 8
    if isinstance(v, dict): return 10
    if v[0]=='list': return 9
    if v[0]=='ints': return 11
    return TYPES[v[0]]
def w(f, v):
    t=tid(v)
    if t==8: b=v.encode(); f.write(struct.pack('>H', len(b))+b)
    elif t==10:
        for k, x in v.items():
            f.write(bytes([tid(x)])); kb=k.encode(); f.write(struct.pack('>H', len(kb))+kb); w(f, x)
        f.write(b'\0')
    elif t==9:
        f.write(bytes([v[1]])); f.write(struct.pack('>i', len(v[2])))
        for x in v[2]: w(f, x)
    elif t==11: f.write(struct.pack('>i', len(v[1]))+struct.pack('>%di'%len(v[1]), *v[1]))
    else: f.write(struct.pack('>'+{1:'b',2:'h',3:'i',4:'q',5:'f',6:'d'}[t], v[1]))
def save(p, v):
    f=io.BytesIO(); f.write(b'\x0a\x00\x00'); w(f, v); gzip.open(p, 'wb').write(f.getvalue())
