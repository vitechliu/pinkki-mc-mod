"""Loopback-only preview of manually exported Java structure templates."""
import argparse
import hashlib
import json
import sys
import zlib
from http import HTTPStatus
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
from urllib.parse import urlsplit
from zipfile import ZipFile

from models import VanillaAssets
from structure import MAX_BYTES, decode_structure

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
PROFILES = ROOT / ".local/hmcl/.minecraft/versions"
RESOURCES = ROOT / "versions/1.20.1/src/main/resources/data"
DEMO = "data/minecraft/structures/village/plains/houses/plains_small_house_7.nbt"
STATIC = {"": ("index.html", "text/html"), "app.js": ("app.js", "text/javascript"),
          "scene.js": ("scene.js", "text/javascript"), "style.css": ("style.css", "text/css")}


def library(inbox):
    files = {}
    def add(base, pattern, group):
        if not base.is_dir():
            return
        for path in sorted(base.glob(pattern)):
            if path.is_file() and path.resolve().is_relative_to(base.resolve()):
                key = hashlib.sha256(str(path).encode()).hexdigest()
                files[key] = (group, path.relative_to(base).as_posix(), path)
    add(inbox, "**/*.nbt", "结构目录")
    for profile in ("clean", "compat"):
        saves = PROFILES / f"PinkkiCore-1.20.1-{profile}/saves"
        add(saves, "*/generated/*/structures/**/*.nbt", f"HMCL · {profile}")
    add(RESOURCES, "pinkkicore/structures/**/*.nbt", "PinkkiCore")
    return files


class Handler(BaseHTTPRequestHandler):
    def reply(self, data, mime, status=200):
        self.send_response(status)
        self.send_header("Content-Type", mime)
        self.send_header("Content-Length", str(len(data)))
        self.send_header("Cache-Control", "no-cache")
        self.send_header("X-Content-Type-Options", "nosniff")
        self.end_headers()
        self.wfile.write(data)

    def send_json(self, data, status=200):
        self.reply(json.dumps(data, ensure_ascii=True, separators=(",", ":")).encode(), "application/json", status)

    def structure(self, raw):
        try:
            data = decode_structure(raw)
            data["models"] = [self.server.assets.model(p["Name"], p.get("Properties", {})) for p in data["palette"]]
        except (ValueError, OSError, EOFError, zlib.error) as exc:
            self.send_json({"error": str(exc)}, 422)
            return
        self.send_json(data)

    def valid_host(self):
        if self.headers.get("Host") not in {f"127.0.0.1:{self.server.server_port}", f"localhost:{self.server.server_port}"}:
            self.send_error(HTTPStatus.FORBIDDEN)
            return False
        return True

    def do_GET(self):
        if not self.valid_host():
            return
        key = urlsplit(self.path).path.lstrip("/")
        if key in STATIC:
            filename, mime = STATIC[key]
            self.reply((HERE / filename).read_bytes(), mime + "; charset=utf-8")
        elif key == "library":
            self.send_json([{"id": i, "group": g, "name": n} for i, (g, n, _) in library(self.server.inbox).items()])
        elif key == "structure/demo":
            with ZipFile(self.server.assets.jar_path) as jar:
                self.structure(jar.read(DEMO))
        elif key.startswith("structure/"):
            entry = library(self.server.inbox).get(key.removeprefix("structure/"))
            if entry is None:
                self.send_error(404)
                return
            with entry[2].open("rb") as stream:
                raw = stream.read(MAX_BYTES + 1)
            if len(raw) > MAX_BYTES:
                self.send_json({"error": "文件超过 32 MiB"}, 413)
                return
            self.structure(raw)
        elif key.startswith("texture/") and key.endswith(".png"):
            try:
                image = self.server.assets.texture(key[8:-4])
            except (ValueError, KeyError, FileNotFoundError):
                self.send_error(404)
                return
            self.reply(image, "image/png")
        else:
            self.send_error(404)

    def do_POST(self):
        if not self.valid_host():
            return
        if self.path != "/inspect" or self.headers.get("Content-Type") != "application/octet-stream":
            self.send_error(415)
            return
        try:
            size = int(self.headers.get("Content-Length", ""))
        except ValueError:
            size = -1
        if not 0 < size <= MAX_BYTES:
            self.send_json({"error": "请选择 32 MiB 以内的结构文件"}, 413)
            return
        self.structure(self.rfile.read(size))


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--port", type=int, default=8766)
    parser.add_argument("--library", type=Path, default=ROOT / ".local/structure-preview/inbox")
    parser.add_argument("--client-jar", type=Path, help="Minecraft Java 1.20.1 含 assets 和 data 的客户端 JAR")
    args = parser.parse_args()
    assets = VanillaAssets(args.client_jar)
    args.library.mkdir(parents=True, exist_ok=True)
    with ThreadingHTTPServer(("127.0.0.1", args.port), Handler) as server:
        server.assets, server.inbox = assets, args.library
        print(f"http://127.0.0.1:{server.server_port}/", flush=True)
        try:
            server.serve_forever()
        except KeyboardInterrupt:
            pass


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError) as exc:
        sys.exit(str(exc))
