#!/usr/bin/env python3
"""
Extract embedded chart images from the "Beyond the Candles" chart-library PDF
and produce a manifest-ready report.

Usage:
    python3 scripts/extract_pdf_charts.py <input.pdf> [output_dir]

Example:
    python3 scripts/extract_pdf_charts.py \
        "/tmp/arena-coding-uploads/beyond_the_candles_charts (2).pdf" source_charts

Requirements:
    pip install pypdf pillow

Outputs:
    <output_dir>/                    all extracted chart images (original names)
    <output_dir>/extraction_report.json  per-image metadata, mirroring the record
                                         shape of app/src/main/assets/source_manifest.json

The report includes a `matchesExisting` flag for every image whose sha256 short
hash already appears in the shipped source_manifest.json — i.e. images that are
already in the app and should be skipped when adding the remaining catalog.
"""

import hashlib
import json
import re
import sys
from pathlib import Path

from PIL import Image
from pypdf import PdfReader

# Caption pattern: "<source> / <filename>" e.g. "forex.rr / forex.rr_4058081456186048327_fa7d4014.jpg"
CAPTION_RE = re.compile(r"([\w.\-]+)\s*/\s*([\w.\- ()\[\]]+\.(?:jpg|jpeg|webp|png))")

MANIFEST_PATH = Path(__file__).resolve().parent.parent / "app" / "src" / "main" / "assets" / "source_manifest.json"


def sha256_short(path: Path) -> str:
    h = hashlib.sha256()
    with open(path, "rb") as f:
        for chunk in iter(lambda: f.read(1 << 20), b""):
            h.update(chunk)
    return h.hexdigest()[:12]


def sanitize(name: str) -> str:
    return re.sub(r"[^\w.\-()\[\]]+", "_", name).strip() or "image"


def extract_captions(page_text: str) -> list[str]:
    """Return the filename parts of captions found on a page, in order."""
    return [m.group(2).strip() for m in CAPTION_RE.finditer(page_text or "")]


def main() -> int:
    if len(sys.argv) < 2:
        print(__doc__)
        return 1

    pdf_path = Path(sys.argv[1])
    output_dir = Path(sys.argv[2]) if len(sys.argv) > 2 else Path("source_charts")
    output_dir.mkdir(parents=True, exist_ok=True)

    reader = PdfReader(str(pdf_path))
    records = []
    mismatched_pages = 0

    for page_index, page in enumerate(reader.pages, start=1):
        images = list(getattr(page, "images", []))
        captions = extract_captions(page.extract_text() or "")

        if len(captions) != len(images):
            mismatched_pages += 1

        for i, image in enumerate(images):
            caption = captions[i] if i < len(captions) else None
            if caption:
                base_name = sanitize(caption.rsplit(".", 1)[0])
            else:
                base_name = f"page{page_index:03d}_img{i + 1}"

            dest_tmp = output_dir / f"{base_name}.{i}"  # temp name, replaced below
            data = image.data
            dest_tmp.write_bytes(data)

            # Dimensions + actual encoded format via Pillow. The PDF re-encodes every
            # image as JPEG, even those whose original captions said .webp — so the
            # on-disk extension follows the actual content, while the caption records
            # the original source format.
            try:
                with Image.open(dest_tmp) as im:
                    width, height = im.size
                    encoded_ext = "jpg" if (im.format or "JPEG").upper() in ("JPEG", "JPG") else (im.format or "jpg").lower()
                    source_ext = caption.rsplit(".", 1)[-1].lower() if caption else encoded_ext
            except Exception:
                width = height = 0
                encoded_ext = "jpg"
                source_ext = caption.rsplit(".", 1)[-1].lower() if caption else "jpg"

            file_name = f"{base_name}.{encoded_ext}"
            dest_tmp.rename(output_dir / file_name)

            records.append(
                {
                    "page": page_index,
                    "caption": caption,
                    "sourceFile": file_name,
                    "sourceFormat": source_ext,
                    "format": encoded_ext.upper(),
                    "sizeBytes": len(data),
                    "dimensions": f"{width}x{height}",
                    "sha256Short": sha256_short(output_dir / file_name),
                }
            )

    # Cross-check against the shipped manifest to flag already-in-app images.
    # Hash matching is unreliable here: the PDF re-encodes embedded images, so their
    # bytes differ from the original source files whose hashes are in the manifest.
    # Match by file name instead. Shipped source names carry a trailing "_<hash>"
    # suffix (e.g. forex.rr_4058081456186048327_fa7d4014.jpg) that the PDF captions
    # do not, so match both the full name and the name with that suffix stripped.
    existing_hashes = set()
    match_variants = set()
    if MANIFEST_PATH.exists():
        existing_manifest = json.loads(MANIFEST_PATH.read_text())
        for rec in existing_manifest.get("records", []):
            existing_hashes.add(rec.get("sha256Short"))
            name = rec.get("sourceFile")
            if not name:
                continue
            match_variants.add(name)
            stem, ext = name.rsplit(".", 1)
            if "_" in stem:
                match_variants.add(f"{stem.rsplit('_', 1)[0]}.{ext}")

    for rec in records:
        rec["matchesExistingHash"] = rec["sha256Short"] in existing_hashes
        rec["matchesExistingName"] = (
            rec["sourceFile"] in match_variants or rec["caption"] in match_variants
        )
        rec["matchesExisting"] = rec["matchesExistingName"] or rec["matchesExistingHash"]

    # Duplicate detection within the extraction (same hash appearing more than once).
    seen_hashes: dict[str, int] = {}
    for rec in records:
        seen_hashes.setdefault(rec["sha256Short"], 0)
        seen_hashes[rec["sha256Short"]] += 1
    for rec in records:
        rec["duplicateCount"] = seen_hashes[rec["sha256Short"]] - 1

    report = {
        "sourcePdf": str(pdf_path),
        "extractedAt": "see file timestamps",
        "totalImages": len(records),
        "pages": len(reader.pages),
        "mismatchedPages": mismatched_pages,
        "matchesExistingCount": sum(1 for r in records if r["matchesExisting"]),
        "duplicateGroups": sum(1 for c in seen_hashes.values() if c > 1),
        "records": records,
    }

    report_path = output_dir / "extraction_report.json"
    report_path.write_text(json.dumps(report, indent=2, ensure_ascii=False))

    print(f"Extracted {report['totalImages']} images from {report['pages']} pages -> {output_dir}")
    print(f"Captions/image-count mismatches: {mismatched_pages}")
    by_name = sum(1 for r in records if r["matchesExistingName"])
    by_hash = sum(1 for r in records if r["matchesExistingHash"])
    print(f"Already in app (match by name): {by_name}   (match by hash: {by_hash})")
    print(f"Duplicate hash groups: {report['duplicateGroups']}")
    print(f"Report: {report_path}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
