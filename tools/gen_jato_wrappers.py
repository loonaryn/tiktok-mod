#!/usr/bin/env python3
"""Find Java (non-native) methods in com.bytedance.common.jato.* that call native
methods of the same package. Used to generate JatoJavaStubs.java: stubbing these
Java wrappers stops JATO native code even if native-method hooking is ineffective.
Usage: python gen_jato_wrappers.py <unpacked_apk_dir> <out.txt>
"""
import sys, os, glob, struct
from scan_dex import Dex, uleb

dexdir, outpath = sys.argv[1], sys.argv[2]

def protos(dx):
    d = dx.data
    out = []
    for i in range(dx.proto_ids_size):
        shorty, ret, params_off = struct.unpack_from('<III', d, dx.proto_ids_off + 12*i)
        params = []
        if params_off:
            n = struct.unpack_from('<I', d, params_off)[0]
            for j in range(n):
                tidx = struct.unpack_from('<H', d, params_off + 4 + 2*j)[0]
                params.append(dx.types[tidx])
        out.append((params, dx.types[ret]))
    return out

def parse_code_items(dx, target_method_idxs):
    """Return set of (class, method_name, params, ret) for methods calling target idxs."""
    d = dx.data
    hits = set()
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
                if code_off == 0 or (acc & 0x100):
                    continue
                insns_size = struct.unpack_from('<I', d, code_off + 12)[0]
                start = code_off + 16
                i = 0
                called = False
                while i < insns_size:
                    unit = struct.unpack_from('<H', d, start + 2*i)[0]
                    op = unit & 0xff
                    if 0x6e <= op <= 0x72 or 0x74 <= op <= 0x78:
                        if i + 1 < insns_size:
                            ref = struct.unpack_from('<H', d, start + 2*(i+1))[0]
                            if ref in target_method_idxs:
                                called = True
                                break
                        i += 3
                        continue
                    if unit == 0x0100:
                        size = struct.unpack_from('<H', d, start + 2*(i+1))[0]; i += 4 + size*2; continue
                    if unit == 0x0200:
                        size = struct.unpack_from('<H', d, start + 2*(i+1))[0]; i += 4 + size*4; continue
                    if unit == 0x0300:
                        width = struct.unpack_from('<H', d, start + 2*(i+1))[0]
                        size = struct.unpack_from('<I', d, start + 2*(i+2))[0]; i += 4 + width*size*2; continue
                    i += 1
                if called:
                    hits.add(midx)
    return hits

rows = set()
for f in sorted(glob.glob(os.path.join(dexdir, '*.dex'))):
    dx = Dex(f)
    pr = protos(dx)
    mdesc = {}
    native_idxs = set()
    for i in range(dx.method_ids_size):
        cidx, pidx, nidx = struct.unpack_from('<HHI', dx.data, dx.method_ids_off + 8*i)
        params, ret = pr[pidx]
        mdesc[i] = (dx.types[cidx], dx.strings[nidx], params, ret)
    d = dx.data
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
    callers = parse_code_items(dx, native_idxs)
    for midx in callers:
        cls, name, params, ret = mdesc[midx]
        rows.add((cls, name, ''.join(params), ret))

with open(outpath, 'w', encoding='utf-8') as fo:
    for cls, name, params, ret in sorted(rows):
        fo.write('%s\t%s\t%s\t%s\n' % (cls, name, params, ret))
print('wrappers:', len(rows))
