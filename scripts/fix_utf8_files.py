#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Convert non-UTF-8 source files (usually GBK) to UTF-8."""

from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SCAN_DIRS = [
    ROOT / "ruoyi-ui" / "src",
    ROOT / "ruoyi-kb" / "src",
    ROOT / "scripts",
]

EXTENSIONS = {".vue", ".js", ".ts", ".java", ".sql", ".py", ".yml", ".yaml", ".env.development", ".env.production", ".env.staging"}


def decode_bytes(raw: bytes) -> tuple[str, str]:
    for encoding in ("utf-8", "gb18030", "gbk", "latin-1"):
        try:
            return raw.decode(encoding), encoding
        except UnicodeDecodeError:
            continue
    raise UnicodeDecodeError("unknown", b"", 0, 1, "unable to decode")


def should_scan(path: Path) -> bool:
    if path.name.startswith(".env"):
        return True
    return path.suffix in EXTENSIONS


def main() -> None:
    fixed = []
    for base in SCAN_DIRS:
        if not base.exists():
            continue
        for path in base.rglob("*"):
            if not path.is_file() or not should_scan(path):
                continue
            raw = path.read_bytes()
            try:
                raw.decode("utf-8")
                continue
            except UnicodeDecodeError:
                text, source_enc = decode_bytes(raw)
                text = text.replace("\r\n", "\n")
                path.write_text(text, encoding="utf-8", newline="\n")
                fixed.append(f"{path.relative_to(ROOT)} ({source_enc})")

    if fixed:
        print("Converted to UTF-8:")
        for item in fixed:
            print(f"  - {item}")
    else:
        print("All scanned files are valid UTF-8.")


if __name__ == "__main__":
    main()
