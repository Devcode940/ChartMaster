#!/usr/bin/env python3
"""
Generate the seed pipeline artifacts from an extraction report:

  1. Copy each unique extracted chart into app/src/main/res/drawable with a valid
     Android resource name.
  2. Rewrite app/src/main/assets/source_manifest.json with the full collection
     (existing records + new extracted records, duplicates marked via duplicateOf).
  3. Emit app/src/main/java/com/aistudio/chartmaster/data/TextbookSeedBatch3.kt
     with one TextbookLessonEntity per unique new image, initially NEEDS_REVIEW.

Usage:
    python3 scripts/generate_seed_batch.py <extraction_report.json> [source_charts_dir]

Idempotent: re-running overwrites the manifest and regenerates the seed batch;
drawable copies are skipped when the destination already exists.

The manifest is always rebuilt from scripts/source_manifest.base.json (the
committed pre-integration baseline). If the baseline needs to change — e.g. a
legacy record is corrected — update the base file deliberately with git, then
re-run; never hand-edit source_manifest.json and re-run, or the generated
output will silently drop those edits.
"""

import json
import re
import shutil
import sys
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
MANIFEST_PATH = REPO_ROOT / "app" / "src" / "main" / "assets" / "source_manifest.json"
DRAWABLE_DIR = REPO_ROOT / "app" / "src" / "main" / "res" / "drawable"
SEED_BATCH_PATH = (
    REPO_ROOT / "app" / "src" / "main" / "java" / "com" / "aistudio" / "chartmaster"
    / "data" / "TextbookSeedBatch3.kt"
)

IMAGE_ID_PREFIX = "BTC-"
START_IMAGE_ID = 22  # after the shipped BTC-001..BTC-021
START_SORT_ORDER = 22


def sanitize_resource_name(name: str) -> str:
    """Lowercase [a-z0-9_] resource-name safe, starts with a letter."""
    cleaned = re.sub(r"[^a-z0-9_]", "_", name.lower())
    cleaned = re.sub(r"_+", "_", cleaned).strip("_")
    if not cleaned or not cleaned[0].isalpha():
        cleaned = f"img_{cleaned}"
    return cleaned


def caption_channel(caption: str | None) -> str:
    """Source channel of a caption filename, e.g. 'forex.rr_4050057326257891798.jpg' -> 'forex.rr'."""
    if not caption:
        return "Unattributed"
    stem = Path(caption).stem  # drop extension
    parts = stem.rsplit("_", 1)
    channel = parts[0] if len(parts) == 2 and parts[1].isdigit() else stem
    return channel.strip("_") or "Unattributed"


def caption_file_id(caption: str | None) -> str:
    """Numeric source-file id from a caption filename, or the full stem when absent."""
    if not caption:
        return "unknown"
    stem = Path(caption).stem
    parts = stem.rsplit("_", 1)
    return parts[1] if len(parts) == 2 and parts[1].isdigit() else stem


def main() -> int:
    if len(sys.argv) < 2:
        print(__doc__)
        return 1

    report_path = Path(sys.argv[1])
    source_dir = Path(sys.argv[2]) if len(sys.argv) > 3 else Path("source_charts")
    report = json.loads(report_path.read_text())
    records = report["records"]

    existing_manifest = json.loads(MANIFEST_PATH.read_text())
    existing_records = existing_manifest["records"]

    # Idempotent: if the manifest already contains generated records (imageIds in
    # the BTC-022.. range), rebuild from the committed base instead of appending.
    if any(r["imageId"] >= f"{IMAGE_ID_PREFIX}{START_IMAGE_ID:03d}" for r in existing_records):
        base_path = REPO_ROOT / "scripts" / "source_manifest.base.json"
        base_manifest = json.loads(base_path.read_text())
        existing_records = base_manifest["records"]
        existing_manifest = base_manifest

    # Split out images already shipped in the app (matched by name during extraction).
    matched = [r for r in records if r.get("matchesExisting")]
    new_records = [r for r in records if not r.get("matchesExisting")]

    # Deduplicate new images by hash; first occurrence is canonical.
    canonical_by_hash: dict[str, dict] = {}
    duplicate_copies: list[tuple[dict, str]] = []  # (record, canonical_hash)
    for rec in new_records:
        h = rec["sha256Short"]
        if h in canonical_by_hash:
            duplicate_copies.append((rec, h))
        else:
            canonical_by_hash[h] = rec

    unique_records = list(canonical_by_hash.values())

    # Assign image IDs: canonicals get lessons, duplicate copies reference theirs.
    image_id_by_hash: dict[str, str] = {}
    for idx, rec in enumerate(unique_records, start=START_IMAGE_ID):
        image_id_by_hash[rec["sha256Short"]] = f"{IMAGE_ID_PREFIX}{idx:03d}"

    # 1. Copy unique images into drawables with valid resource names.
    DRAWABLE_DIR.mkdir(parents=True, exist_ok=True)
    used_names: set[str] = set()
    drawable_name_by_hash: dict[str, str] = {}
    for rec in unique_records:
        base = sanitize_resource_name(Path(rec["sourceFile"]).stem)
        name = base
        suffix = 1
        while name in used_names:
            suffix += 1
            name = f"{base}_{suffix}"
        used_names.add(name)
        src = source_dir / rec["sourceFile"]
        if not src.exists():
            raise FileNotFoundError(f"Extracted image missing: {src}")
        dst = DRAWABLE_DIR / f"{name}.jpg"
        if not dst.exists():
            shutil.copyfile(src, dst)
        drawable_name_by_hash[rec["sha256Short"]] = name

    # 2. Rebuild the manifest: existing records + new records (unique + duplicates).
    # Normalize legacy status values ("PROCESSED") to the canonical "VERIFIED".
    CANONICAL_STATUS = {"PROCESSED": "VERIFIED", "VERIFIED": "VERIFIED", "NEEDS_REVIEW": "NEEDS_REVIEW"}
    for r in existing_records:
        r["status"] = CANONICAL_STATUS.get(r.get("status", ""), r.get("status", ""))

    new_manifest_records = []
    for rec in unique_records:
        new_manifest_records.append(
            {
                "imageId": image_id_by_hash[rec["sha256Short"]],
                "sourceFile": rec["caption"],
                "format": rec["sourceFormat"].upper(),
                "sizeBytes": rec["sizeBytes"],
                "dimensions": rec["dimensions"],
                "sha256Short": rec["sha256Short"],
                "duplicateOf": None,
                "status": "NEEDS_REVIEW",
            }
        )
    for rec, canonical_hash in duplicate_copies:
        new_manifest_records.append(
            {
                "imageId": f"{IMAGE_ID_PREFIX}{len(existing_records) + len(new_manifest_records) + 1:03d}",
                "sourceFile": rec["caption"],
                "format": rec["sourceFormat"].upper(),
                "sizeBytes": rec["sizeBytes"],
                "dimensions": rec["dimensions"],
                "sha256Short": rec["sha256Short"],
                "duplicateOf": image_id_by_hash[canonical_hash],
                "status": "NEEDS_REVIEW",
            }
        )

    existing_manifest["availableInWorkspace"] = len(existing_records) + len(unique_records)
    existing_manifest["remainingAwaitingUpload"] = 0
    existing_manifest["duplicateCount"] = len(duplicate_copies)
    existing_manifest["records"] = existing_records + new_manifest_records
    MANIFEST_PATH.write_text(json.dumps(existing_manifest, indent=2, ensure_ascii=False) + "\n")

    # 3. Emit the seed batch Kotlin file.
    lines = [
        "package com.aistudio.chartmaster.data",
        "",
        "import com.aistudio.chartmaster.R",
        "import com.aistudio.chartmaster.data.db.ReviewStatus",
        "import com.aistudio.chartmaster.data.db.TextbookLessonEntity",
        "",
        "/**",
        " * Batch 3: charts auto-imported from the chart-library PDF extraction",
        f" * ({len(unique_records)} unique images, BTC-{START_IMAGE_ID:03d} onward).",
        " * All entries start as NEEDS_REVIEW: the technical-analysis fields are filled",
        " * only after each chart is reviewed and verified. No analysis is fabricated.",
        " */",
        "object TextbookSeedBatch3 {",
        "    val items: List<TextbookLessonEntity> = listOf(",
    ]
    sort_order = START_SORT_ORDER
    for rec in unique_records:
        h = rec["sha256Short"]
        width, height = (int(x) for x in rec["dimensions"].split("x"))
        aspect = round(width / height, 3) if height else 1.0
        lines.extend(
            [
                "        TextbookLessonEntity(",
                f'            imageId = "{IMAGE_ID_PREFIX}{sort_order:03d}",',
                f'            title = "Chart · {caption_channel(rec["caption"])} · {caption_file_id(rec["caption"])}",',
                "            category = TextbookCategories.NEEDS_REVIEW,",
                '            subcategory = "Pending Analysis",',
                f'            sourceFileName = "{rec["caption"] or "unattributed.jpg"}",',
                f'            sourceFormat = "{rec["sourceFormat"].upper()}",',
                f'            sourceDimensions = "{rec["dimensions"]}",',
                f'            sha256Short = "{h}",',
                f"            drawableResId = R.drawable.{drawable_name_by_hash[h]},",
                f"            aspectRatio = {aspect}f,",
                '            bias = "NEUTRAL",',
                '            extractedText = "",',
                '            conceptExplanation = "",',
                '            howToIdentify = "",',
                '            howToReadSteps = "",',
                '            directionalInterpretation = "",',
                '            confirmationConditions = "",',
                '            invalidationConditions = "",',
                '            commonMistakes = "",',
                '            keyLearningPoints = "",',
                '            illustrationType = "UNREVIEWED",',
                "            reviewStatus = ReviewStatus.NEEDS_REVIEW,",
                '            reviewNote = "Auto-imported from chart-library PDF; pending technical-analysis review.",',
                "            batchNumber = 3,",
                '            relatedImageIds = "",',
                f"            sortOrder = {sort_order},",
                "),",
            ]
        )
        sort_order += 1
    lines.extend(["    )", "}", ""])
    SEED_BATCH_PATH.write_text("\n".join(lines))

    print(f"Drawables copied: {len(unique_records)} (unique) + 0 duplicates skipped")
    print(f"Manifest records: {len(existing_manifest['records'])} total "
          f"({len(existing_records)} existing + {len(new_manifest_records)} new)")
    print(f"Seed batch: {len(unique_records)} lessons (BTC-{START_IMAGE_ID:03d}..BTC-{sort_order - 1:03d})")
    print(f"Seed file: {SEED_BATCH_PATH}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
