#!/usr/bin/env python3
"""批量导入现有乐谱文件和MIDI文件到MinIO和数据库"""

import os
import json
import requests
from pathlib import Path

API_BASE = "http://localhost:8080/api/v1"
ADMIN_TOKEN = "your-admin-jwt-token"

SCORES_DIR = "../琴/谱子"
MIDI_DIR = "../琴/midi"


def parse_filename(filename):
    """从文件名提取标题和来源。格式: 来源 - 曲名.txt 或 曲名.txt"""
    name = Path(filename).stem
    if " - " in name:
        parts = name.split(" - ", 1)
        return parts[1].strip(), parts[0].strip()
    return name.strip(), ""


def find_midi_file(name, midi_dir):
    """在MIDI目录里查找同名的.mid文件"""
    base = Path(name).stem
    for ext in [".mid", ".MID"]:
        path = os.path.join(midi_dir, base + ext)
        if os.path.exists(path):
            return path
    return None


def create_score(title, source, txt_path, midi_path=None):
    """通过API上传乐谱"""
    metadata = json.dumps({
        "title": title,
        "source": source,
        "tags": [source] if source else [],
        "bilibiliUrl": "",
        "youtubeUrl": ""
    })

    files = {"metadata": (None, metadata, "application/json")}

    with open(txt_path, "rb") as f:
        files["txtFile"] = (os.path.basename(txt_path), f, "text/plain")

        if midi_path:
            with open(midi_path, "rb") as mf:
                files["midiFile"] = (os.path.basename(midi_path), mf, "audio/midi")
                resp = requests.post(
                    f"{API_BASE}/scores",
                    files=files,
                    headers={"Authorization": f"Bearer {ADMIN_TOKEN}"}
                )
        else:
            resp = requests.post(
                f"{API_BASE}/scores",
                files=files,
                headers={"Authorization": f"Bearer {ADMIN_TOKEN}"}
            )

    return resp


def main():
    if not os.path.exists(SCORES_DIR):
        print(f"乐谱目录不存在: {SCORES_DIR}")
        return

    success = 0
    failed = 0

    for root, dirs, files in os.walk(SCORES_DIR):
        for f in files:
            if not f.endswith(".txt"):
                continue
            if f == "关于谱子的制作.txt":
                continue

            txt_path = os.path.join(root, f)
            title, source = parse_filename(f)

            midi_path = None
            if os.path.exists(MIDI_DIR):
                midi_path = find_midi_file(f, MIDI_DIR)

            print(f"导入: {title} ({source})", end=" ... ")
            try:
                resp = create_score(title, source, txt_path, midi_path)
                if resp.status_code == 200:
                    print("OK")
                    success += 1
                else:
                    print(f"FAILED ({resp.status_code}): {resp.text[:100]}")
                    failed += 1
            except Exception as e:
                print(f"ERROR: {e}")
                failed += 1

    print(f"\n完成: 成功 {success}, 失败 {failed}")


if __name__ == "__main__":
    main()
