"""Read the Java structure-block NBT format without modifying the source."""
import gzip
import io
import struct

MAX_BYTES = 32 * 1024 * 1024
MAX_BLOCKS = 200_000
AIR = {"minecraft:air", "minecraft:cave_air", "minecraft:void_air", "minecraft:structure_void"}


class Reader:
    def __init__(self, raw):
        self.data = memoryview(raw)
        self.offset = 0
        self.budget = 4_000_000

    def take(self, count):
        end = self.offset + count
        if count < 0 or end > len(self.data):
            raise ValueError("NBT 长度异常或文件不完整")
        part = self.data[self.offset:end]
        self.offset = end
        return part

    def number(self, fmt):
        return struct.unpack(fmt, self.take(struct.calcsize(fmt)))[0]

    def string(self):
        return bytes(self.take(self.number(">H"))).replace(b"\xc0\x80", b"\x00").decode("utf-8", "replace")

    def tag(self, kind, depth=0):
        self.budget -= 1
        if depth > 64 or self.budget < 0:
            raise ValueError("NBT 嵌套或条目过多")
        if 1 <= kind <= 6:
            return self.number((">b", ">h", ">i", ">q", ">f", ">d")[kind - 1])
        if kind in (7, 11, 12):
            return self.take(self.number(">i") * {7: 1, 11: 4, 12: 8}[kind])
        if kind == 8:
            return self.string()
        if kind == 9:
            item = self.number(">B")
            count = self.number(">i")
            if count < 0 or count > self.budget:
                raise ValueError("NBT 列表过大或长度异常")
            return [self.tag(item, depth + 1) for _ in range(count)]
        if kind == 10:
            values = {}
            while (child := self.number(">B")) != 0:
                name = self.string()
                values[name] = self.tag(child, depth + 1)
            return values
        raise ValueError("未知 NBT 标签")


def vector(value):
    return isinstance(value, list) and len(value) == 3 and all(type(n) is int for n in value)


def decode_structure(raw):
    if raw.startswith(b"\x1f\x8b"):
        with gzip.GzipFile(fileobj=io.BytesIO(raw)) as stream:
            raw = stream.read(MAX_BYTES + 1)
    if len(raw) > MAX_BYTES:
        raise ValueError("解压后的文件超过 32 MiB")
    reader = Reader(raw)
    if reader.number(">B") != 10:
        raise ValueError("请选择 Java 版结构方块保存的 .nbt 文件")
    reader.string()
    root = reader.tag(10)
    size = root.get("size")
    if not vector(size) or min(size) <= 0 or max(size) > 4096:
        raise ValueError("结构尺寸无效")
    palettes = root.get("palettes")
    palette = palettes[0] if isinstance(palettes, list) and palettes else root.get("palette")
    source = root.get("blocks")
    if not isinstance(palette, list) or not isinstance(source, list) or not palette:
        raise ValueError("结构缺少调色板或方块列表")
    if len(source) > MAX_BLOCKS or len(palette) > 8192:
        raise ValueError("单个预览最多支持 20 万个位置和 8192 种状态，请分片")
    clean_palette = []
    for state in palette:
        if not isinstance(state, dict) or not isinstance(state.get("Name"), str):
            raise ValueError("方块状态缺少名称")
        props = state.get("Properties", {})
        if not isinstance(props, dict) or not all(isinstance(v, str) for v in props.values()):
            raise ValueError("方块属性格式错误")
        clean_palette.append({"Name": state["Name"], "Properties": props})
    blocks, containers = [], []
    for block in source:
        if not isinstance(block, dict):
            raise ValueError("方块数据异常")
        pos, index = block.get("pos"), block.get("state")
        if not vector(pos) or not all(0 <= n < limit for n, limit in zip(pos, size)):
            raise ValueError("方块坐标超出结构尺寸")
        if type(index) is not int or not 0 <= index < len(palette):
            raise ValueError("方块状态索引越界")
        name = palette[index]["Name"]
        if name in AIR:
            continue
        blocks.append([*pos, index])
        nbt = block.get("nbt", {})
        if not isinstance(nbt, dict):
            raise ValueError("方块实体数据异常")
        if "LootTable" in nbt or "Items" in nbt or name in {"minecraft:chest", "minecraft:trapped_chest", "minecraft:barrel"}:
            table = nbt.get("LootTable")
            items = nbt.get("Items", [])
            containers.append({"pos": pos, "name": name, "table": table if isinstance(table, str) else None,
                               "slots": len(items) if isinstance(items, list) else 0})
    version = root.get("DataVersion")
    return {"size": size, "version": version if type(version) is int else None, "palette": clean_palette,
            "paletteCount": len(palettes) if palettes else 1, "blocks": blocks, "containers": containers,
            "entities": len(root["entities"]) if isinstance(root.get("entities"), list) else 0}
