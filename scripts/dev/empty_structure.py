"""Write an empty 8x6x8 structure template (gzipped NBT) for GameTests: data/rttc/structure/empty.nbt."""
import gzip, struct, sys
def s(t): b = t.encode(); return struct.pack('>H', len(b)) + b
def tag(tid, name, payload): return bytes([tid]) + s(name) + payload
def int_list(name, vals): return tag(9, name, bytes([3]) + struct.pack('>i', len(vals)) + b''.join(struct.pack('>i', v) for v in vals))
def empty_list(name, elem=10): return tag(9, name, bytes([elem]) + struct.pack('>i', 0))
palette_entry = tag(8, 'Name', s('minecraft:air')) + b'\x00'
palette = tag(9, 'palette', bytes([10]) + struct.pack('>i', 1) + palette_entry)
root = (int_list('size', [8, 6, 8]) + empty_list('blocks') + empty_list('entities') + palette
        + tag(3, 'DataVersion', struct.pack('>i', 3955)) + b'\x00')
data = bytes([10]) + s('') + root
open(sys.argv[1], 'wb').write(gzip.compress(data))
print('wrote', sys.argv[1], len(data), 'bytes raw')
