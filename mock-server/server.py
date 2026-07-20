"""EnergyDrift mock server: deterministic, byte-identical payloads for the
Android and iOS harnesses. Shared by both platforms so results are comparable.
"""

import io
import json

from flask import Flask, Response, jsonify, request
from PIL import Image

app = Flask(__name__)

JSON_SIZES_BYTES = {
    "small": 1024,      # 1 KB
    "standard": 10240,  # 10 KB
    "large": 102400,    # 100 KB
}

IMAGE_SPECS = {
    # name: (target_bytes, width, height)
    "small": (51200, 320, 320),      # 50 KB
    "medium": (204800, 640, 640),    # 200 KB
    "large": (1048576, 1600, 1600),  # 1 MB
}


def build_json_payload(target_bytes: int) -> bytes:
    """Deterministic JSON of exactly target_bytes, padded to the exact byte count."""
    obj = {
        "items": [
            {"id": i, "name": f"item_{i}", "value": round(i * 1.5, 2)}
            for i in range(5)
        ],
        "padding": "",
    }
    baseline = len(json.dumps(obj, separators=(",", ":")).encode())
    deficit = target_bytes - baseline
    if deficit < 0:
        raise ValueError(f"target_bytes {target_bytes} too small for base payload of {baseline} bytes")
    obj["padding"] = "a" * deficit
    encoded = json.dumps(obj, separators=(",", ":")).encode()
    assert len(encoded) == target_bytes
    return encoded


def build_jpeg_payload(target_bytes: int, width: int, height: int) -> bytes:
    """Deterministic JPEG (fixed pixel pattern, no randomness) padded to exactly target_bytes."""
    image = Image.new("RGB", (width, height))
    pixels = image.load()
    for y in range(height):
        for x in range(width):
            pixels[x, y] = ((x * 7) % 256, (y * 13) % 256, ((x + y) * 3) % 256)
    buf = io.BytesIO()
    image.save(buf, format="JPEG", quality=85)
    data = buf.getvalue()
    if len(data) > target_bytes:
        raise ValueError(f"base JPEG ({len(data)} bytes) exceeds target {target_bytes}")
    return _pad_jpeg(data, target_bytes)


def _pad_jpeg(data: bytes, target_bytes: int) -> bytes:
    """Insert JPEG COM (comment) marker segments right after SOI to reach an exact
    byte count. COM segments are ignored by all decoders, so the image is unaffected."""
    deficit = target_bytes - len(data)
    if deficit == 0:
        return data
    if deficit < 4:
        deficit += 4  # smallest possible COM segment is 4 bytes; overshoot by <4 bytes is acceptable

    segments = bytearray()
    remaining = deficit
    while remaining > 0:
        seg_total = min(remaining, 65535)
        if 0 < remaining - seg_total < 4:
            seg_total -= 4 - (remaining - seg_total)
        payload_len = seg_total - 4
        length_field = payload_len + 2
        segments += bytes([0xFF, 0xFE]) + length_field.to_bytes(2, "big") + bytes(payload_len)
        remaining -= seg_total

    return data[:2] + bytes(segments) + data[2:]


# Precomputed once at import time so every request returns byte-identical content.
_JSON_PAYLOADS = {name: build_json_payload(size) for name, size in JSON_SIZES_BYTES.items()}
_JPEG_PAYLOADS = {
    name: build_jpeg_payload(size, width, height)
    for name, (size, width, height) in IMAGE_SPECS.items()
}


def _no_store(resp: Response) -> Response:
    resp.headers["Cache-Control"] = "no-store"
    return resp


@app.get("/health")
def health():
    return _no_store(jsonify(status="ok"))


@app.get("/json/small")
def json_small():
    return _no_store(Response(_JSON_PAYLOADS["small"], mimetype="application/json"))


@app.get("/json/standard")
def json_standard():
    return _no_store(Response(_JSON_PAYLOADS["standard"], mimetype="application/json"))


@app.get("/json/large")
def json_large():
    return _no_store(Response(_JSON_PAYLOADS["large"], mimetype="application/json"))


@app.get("/image/small")
def image_small():
    return _no_store(Response(_JPEG_PAYLOADS["small"], mimetype="image/jpeg"))


@app.get("/image/medium")
def image_medium():
    return _no_store(Response(_JPEG_PAYLOADS["medium"], mimetype="image/jpeg"))


@app.get("/image/large")
def image_large():
    return _no_store(Response(_JPEG_PAYLOADS["large"], mimetype="image/jpeg"))


@app.post("/post")
def post():
    request.get_data()  # drain the request body so upload time is included
    return _no_store(jsonify(ack=True))


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
