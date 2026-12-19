#!/usr/bin/env python3
"""Scan DEX files for const-string references to interesting strings.
Usage: python scan_dex.py <dex_dir> [regex]
Prints: dex \t class \t method \t string
"""
import sys, os, re, struct, glob

def uleb(data, off):
    result = 0
    shift = 0
    while True:
        b = data[off]; off += 1
        result |= (b & 0x7f) << shift
        if not (b & 0x80):
            break
        shift += 7
    return result, off

def read_string(data, off):
    _, off = uleb(data, off)
    end = data.index(b'\x00', off)
    raw = data[off:end]
    # decode modified utf-8 (approximation)
    try:
        return raw.decode('utf-8', errors='replace')
    except Exception:
        return raw.decode('latin1')

class Dex:
    def __init__(self, path):
        self.path = path
        self.data = open(path, 'rb').read()
        d = self.data
        (self.string_ids_size, self.string_ids_off) = struct.unpack_from('<II', d, 56)
        (self.type_ids_size, self.type_ids_off) = struct.unpack_from('<II', d, 64)
        (self.proto_ids_size, self.proto_ids_off) = struct.unpack_from('<II', d, 72)
        (self.field_ids_size, self.field_ids_off) = struct.unpack_from('<II', d, 80)
        (self.method_ids_size, self.method_ids_off) = struct.unpack_from('<II', d, 88)
        (self.class_defs_size, self.class_defs_off) = struct.unpack_from('<II', d, 96)
        self.strings = []
        for i in range(self.string_ids_size):
            off = struct.unpack_from('<I', d, self.string_ids_off + 4*i)[0]
            self.strings.append(read_string(d, off))
        self.types = []
        for i in range(self.type_ids_size):
            idx = struct.unpack_from('<I', d, self.type_ids_off + 4*i)[0]
            self.types.append(self.strings[idx])
        self.methods = []
        for i in range(self.method_ids_size):
            cidx, pidx, nidx = struct.unpack_from('<HHI', d, self.method_ids_off + 8*i)
            self.methods.append((self.types[cidx], self.strings[nidx]))
        self.classes = []
        for i in range(self.class_defs_size):
            (cidx, access, sidx, ifaces, srcidx, ann, cdata, sv) = struct.unpack_from('<IIIIIIII', d, self.class_defs_off + 32*i)
            self.classes.append((self.types[cidx], self.types[sidx] if sidx != 0xffffffff else None, access, cdata))

    def method_code(self, cdata_off, target_method_idx):
        """Return code_off for method_idx within class_data, or find all."""
        pass

    def iter_code_items(self):
        """Yield (class_name, method_name, code_off, insns_size, insns_bytes)."""
        d = self.data
        for cname, sname, access, cdata in self.classes:
            if cdata == 0:
                continue
            off = cdata
            sf, off = uleb(d, off)
            inf, off = uleb(d, off)
            dm, off = uleb(d, off)
            vm, off = uleb(d, off)
            for _ in range(sf + inf):
                _, off = uleb(d, off); _, off = uleb(d, off)
            for count in (dm, vm):
                midx = 0
                for _ in range(count):
                    diff, off = uleb(d, off)
                    midx += diff
                    acc, off = uleb(d, off)
                    code_off, off = uleb(d, off)
                    if code_off == 0 or midx >= len(self.methods):
                        continue
                    insns_size = struct.unpack_from('<I', d, code_off + 12)[0]
                    start = code_off + 16
                    yield cname, self.methods[midx][1], start, insns_size

    def string_refs(self, start, insns_size):
        d = self.data
        out = []
        i = 0
        while i < insns_size:
            unit = struct.unpack_from('<H', d, start + 2*i)[0]
            op = unit & 0xff
            if op == 0x1a and i + 1 < insns_size:
                sidx = struct.unpack_from('<H', d, start + 2*(i+1))[0]
                out.append(sidx)
                i += 2
                continue
            if op == 0x1b and i + 2 < insns_size:
                sidx = struct.unpack_from('<I', d, start + 2*(i+1))[0]
                out.append(sidx)
                i += 3
                continue
            # skip payloads
            if unit == 0x0100:
                size = struct.unpack_from('<H', d, start + 2*(i+1))[0]
                i += 4 + size*2
                continue
            if unit == 0x0200:
                size = struct.unpack_from('<H', d, start + 2*(i+1))[0]
                i += 4 + size*4
                continue
            if unit == 0x0300:
                width = struct.unpack_from('<H', d, start + 2*(i+1))[0]
                size = struct.unpack_from('<I', d, start + 2*(i+2))[0]
                i += 4 + width*size*2
                continue
            i += 1
        return out

def main():
    try:
        sys.stdout.reconfigure(encoding='utf-8', errors='replace')
    except Exception:
        pass
    dexdir = sys.argv[1]
    pat = re.compile(sys.argv[2] if len(sys.argv) > 2 else r'(?i)root|magisk|superuser|frida|xposed|kernelsu|apatch|busybox|/su\b|test-keys|debuggable', re.I)
    files = sorted(glob.glob(os.path.join(dexdir, '*.dex')))
    for f in files:
        try:
            dx = Dex(f)
        except Exception as e:
            print(f"# error {f}: {e}", file=sys.stderr)
            continue
        cache = {}
        hits = []
        for cname, mname, start, n in dx.iter_code_items():
            for sidx in dx.string_refs(start, n):
                if sidx in cache:
                    s = cache[sidx]
                else:
                    s = dx.strings[sidx] if sidx < len(dx.strings) else ''
                    cache[sidx] = s
                if pat.search(s):
                    hits.append((cname, mname, s))
        for c, m, s in hits:
            print(f"{os.path.basename(f)}\t{c}\t{m}\t{s}")

if __name__ == '__main__':
    main()
