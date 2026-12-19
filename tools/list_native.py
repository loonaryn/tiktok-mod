#!/usr/bin/env python3
"""List all native (JNI) methods of classes matching a prefix in unpacked DEX files.

Usage:
    python tools/list_native.py <unpacked_apk_dir> [class_prefix] > jato_native_methods.txt

Example:
    python tools/list_native.py apk 'Lcom/bytedance/common/jato/'
Output columns (tab separated): dex file, class descriptor, method name, parameter
descriptors, return descriptor. Used to generate JatoNativeStubs.java.
"""
import sys, os, glob, struct
from scan_dex import Dex, uleb


def protos(dx):
    d = dx.data
    out = []
    for i in range(dx.proto_ids_size):
        shorty, ret, params_off = struct.unpack_from('<III', d, dx.proto_ids_off + 12 * i)
        params = []
        if params_off:
            n = struct.unpack_from('<I', d, params_off)[0]
            for j in range(n):
                tidx = struct.unpack_from('<H', d, params_off + 4 + 2 * j)[0]
                params.append(dx.types[tidx])
        out.append((params, dx.types[ret]))
    return out


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    dexdir = sys.argv[1]
    prefix = sys.argv[2] if len(sys.argv) > 2 else 'Lcom/bytedance/common/jato/'
    rows = []
    for f in sorted(glob.glob(os.path.join(dexdir, '*.dex'))):
        dx = Dex(f)
        pr = protos(dx)
        mdesc = {}
        for i in range(dx.method_ids_size):
            cidx, pidx, nidx = struct.unpack_from('<HHI', dx.data, dx.method_ids_off + 8 * i)
            params, ret = pr[pidx]
            mdesc[i] = (dx.types[cidx], dx.strings[nidx], params, ret)
        d = dx.data
        for cname, sname, access, cdata in dx.classes:
            if not cname.startswith(prefix) or cdata == 0:
                continue
            off = cdata
            sf, off = uleb(d, off)
            inf, off = uleb(d, off)
            dm, off = uleb(d, off)
            vm, off = uleb(d, off)
            for _ in range(sf + inf):
                _, off = uleb(d, off)
                _, off = uleb(d, off)
            for count in (dm, vm):
                midx = 0
                for _ in range(count):
                    diff, off = uleb(d, off)
                    midx += diff
                    acc, off = uleb(d, off)
                    code_off, off = uleb(d, off)
                    if acc & 0x100:  # ACC_NATIVE
                        cls, name, params, ret = mdesc[midx]
                        rows.append((os.path.basename(f), cls, name, ''.join(params), ret))
    for row in rows:
        print('\t'.join(row))
    print('# total', len(rows), file=sys.stderr)


if __name__ == '__main__':
    main()
