import sys, os, glob, struct
from scan_dex import Dex, uleb

dexdir = sys.argv[1]
rows = set()
for f in sorted(glob.glob(os.path.join(dexdir, '*.dex'))):
    dx = Dex(f); d = dx.data
    # proto + methods
    protos = []
    for i in range(dx.proto_ids_size):
        shorty, ret, po = struct.unpack_from('<III', d, dx.proto_ids_off + 12*i)
        params = []
        if po:
            n = struct.unpack_from('<I', d, po)[0]
            for j in range(n):
                params.append(dx.types[struct.unpack_from('<H', d, po + 4 + 2*j)[0]])
        protos.append((''.join(params), dx.types[ret]))
    mdesc = {}
    native_idxs = set()
    for i in range(dx.method_ids_size):
        cidx, pidx, nidx = struct.unpack_from('<HHI', d, dx.method_ids_off + 8*i)
        params, ret = protos[pidx]
        mdesc[i] = (dx.types[cidx], dx.strings[nidx], params, ret)
    for cname, sname, access, cdata in dx.classes:
        if not cname.startswith('Lcom/bytedance/common/jato/') or cdata == 0:
            continue
        off = cdata
        sf, off = uleb(d, off); inf, off = uleb(d, off); dm, off = uleb(d, off); vm, off = uleb(d, off)
        for _ in range(sf + inf):
            _, off = uleb(d, off); _, off = uleb(d, off)
        for count in (dm, vm):
            midx = 0
            for _ in range(count):
                diff, off = uleb(d, off); midx += diff
                acc, off = uleb(d, off); code_off, off = uleb(d, off)
                if acc & 0x100:
                    native_idxs.add(midx)
    if not native_idxs:
        continue
    for cname, sname, access, cdata in dx.classes:
        if cname.startswith('Lcom/bytedance/common/jato/') or cdata == 0:
            continue
        off = cdata
        sf, off = uleb(d, off); inf, off = uleb(d, off); dm, off = uleb(d, off); vm, off = uleb(d, off)
        for _ in range(sf + inf):
            _, off = uleb(d, off); _, off = uleb(d, off)
        for count in (dm, vm):
            midx = 0
            for _ in range(count):
                diff, off = uleb(d, off); midx += diff
                acc, off = uleb(d, off); code_off, off = uleb(d, off)
                if code_off == 0 or (acc & 0x100):
                    continue
                insns_size = struct.unpack_from('<I', d, code_off + 12)[0]
                start = code_off + 16
                i = 0; called = None
                while i < insns_size:
                    unit = struct.unpack_from('<H', d, start + 2*i)[0]
                    op = unit & 0xff
                    if 0x6e <= op <= 0x72 or 0x74 <= op <= 0x78:
                        if i + 1 < insns_size:
                            ref = struct.unpack_from('<H', d, start + 2*(i+1))[0]
                            if ref in native_idxs:
                                called = ref; break
                        i += 3; continue
                    if unit == 0x0100:
                        size = struct.unpack_from('<H', d, start + 2*(i+1))[0]; i += 4 + size*2; continue
                    if unit == 0x0200:
                        size = struct.unpack_from('<H', d, start + 2*(i+1))[0]; i += 4 + size*4; continue
                    if unit == 0x0300:
                        width = struct.unpack_from('<H', d, start + 2*(i+1))[0]
                        size = struct.unpack_from('<I', d, start + 2*(i+2))[0]; i += 4 + width*size*2; continue
                    i += 1
                if called is not None:
                    cls, name, params, ret = mdesc[midx]
                    tcls, tname, tparams, tret = mdesc[called]
                    rows.add((cls, name, params, ret, tcls, tname))
for r in sorted(rows):
    print('\t'.join(r))
print('# total', len(rows), file=sys.stderr)
