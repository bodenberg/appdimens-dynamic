#!/usr/bin/env python3
"""Checks that R8 did not strip the public API of the release AARs.

The debug AAR is not minified, so it holds the API as written. For every library module this compares
it with the release AAR (the one that gets published) and fails when the release AAR lost:
  - a public class, or a public/protected method or field of one;
  - an @Composable annotation. Without it the consumer's compiler emits a call without the Composer
    and the app crashes with NoSuchMethodError, although both builds succeed.

Usage: scripts/check-aar-api.py [module...]   (default: every library* module with a release AAR)
Needs: ./gradlew bundleDebugAar bundleReleaseAar
"""
import io
import pathlib
import re
import struct
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
COMPOSABLE = "Landroidx/compose/runtime/Composable;"
PUBLIC, PROTECTED, SYNTHETIC = 0x0001, 0x0004, 0x1000

# Kotlin `internal` helpers: public in bytecode, but only this module's own code refers to them, so R8
# may inline or drop them. A `@PublishedApi internal` or public class must never be listed here.
INTERNAL_PACKAGES = tuple(
    f"com/appdimens/dynamic/{name}/" for name in ("diagonal", "interpolated", "logarithmic", "perimeter", "power")
)
# Compiler-generated classes: lambdas, inlined copies, when-mappings, anonymous classes.
GENERATED = re.compile(r"\$\$|\$WhenMappings|\$\d|\$[a-z]\w*\$")


class Reader:
    def __init__(self, data):
        self.data, self.pos = data, 0

    def read(self, fmt):
        values = struct.unpack_from(">" + fmt, self.data, self.pos)
        self.pos += struct.calcsize(">" + fmt)
        return values[0] if len(values) == 1 else values


def parse_class(data):
    """Returns (name, access flags, {member: is composable}) of one class file."""
    r = Reader(data)
    r.pos = 8
    pool, i, count = {}, 1, r.read("H")
    while i < count:
        tag = r.read("B")
        if tag == 1:
            size = r.read("H")
            pool[i] = r.data[r.pos:r.pos + size].decode("utf-8", "replace")
            r.pos += size
        elif tag in (7, 8, 16, 19, 20):
            pool[i] = r.read("H")
        elif tag == 15:
            r.pos += 3
        elif tag in (5, 6):
            r.pos += 8
            i += 1
        else:  # 3, 4, 9-12, 17, 18
            r.pos += 4
        i += 1
    flags, this_class, _ = r.read("HHH")
    interfaces = r.read("H")
    r.pos += 2 * interfaces
    members = {}
    for kind in ("field", "method"):
        for _ in range(r.read("H")):
            access, name, descriptor, attributes = r.read("HHHH")
            composable = False
            for _ in range(attributes):
                attribute, size = r.read("HI")
                if pool[attribute] == "RuntimeInvisibleAnnotations":
                    composable = has_composable(r.data[r.pos:r.pos + size], pool)
                r.pos += size
            if access & (PUBLIC | PROTECTED) and not access & SYNTHETIC:
                members[f"{pool[name]}{pool[descriptor] if kind == 'method' else ''}"] = composable
    return pool[pool[this_class]], flags, members


def has_composable(data, pool):
    r = Reader(data)

    def skip_value():
        tag = chr(r.read("B"))
        if tag == "e":
            r.pos += 4
        elif tag == "@":
            annotation()
        elif tag == "[":
            for _ in range(r.read("H")):
                skip_value()
        else:
            r.pos += 2

    def annotation():
        kind, pairs = r.read("HH")
        for _ in range(pairs):
            r.pos += 2
            skip_value()
        return pool[kind]

    return COMPOSABLE in [annotation() for _ in range(r.read("H"))]


def read_aar(path):
    classes = {}
    with zipfile.ZipFile(path) as aar, zipfile.ZipFile(io.BytesIO(aar.read("classes.jar"))) as jar:
        for entry in jar.namelist():
            if entry.endswith(".class"):
                name, flags, members = parse_class(jar.read(entry))
                classes[name] = (flags, members)
    return classes


def check(module):
    debug, release = (read_aar(ROOT / module / f"build/outputs/aar/{module}-{t}.aar") for t in ("debug", "release"))
    problems, checked, composables = [], 0, 0
    for name, (flags, members) in sorted(debug.items()):
        if not flags & PUBLIC or flags & SYNTHETIC or GENERATED.search(name) or name.startswith(INTERNAL_PACKAGES):
            continue
        if name not in release:
            problems.append(f"class removed: {name}")
            continue
        for member, composable in members.items():
            checked += 1
            composables += composable
            if member not in release[name][1]:
                problems.append(f"member removed: {name}.{member}")
            elif composable and not release[name][1][member]:
                problems.append(f"@Composable removed: {name}.{member}")
    print(f"{'FAIL' if problems else 'OK  '} {module}: {checked} members, {composables} composables, {len(problems)} problems")
    for problem in problems[:8]:
        print(f"     {problem}")
    if len(problems) > 8:
        print(f"     ... and {len(problems) - 8} more")
    return checked > 0 and not problems


def main():
    modules = sys.argv[1:] or sorted(
        p.name for p in ROOT.glob("library*") if (p / "src/main/AndroidManifest.xml").exists() or (p / "consumer-rules.pro").exists()
    )
    if not modules:
        sys.exit("no library modules found")
    # Every module is checked and reported before failing; a missing AAR raises.
    sys.exit(0 if all([check(m) for m in modules]) else 1)


main()
