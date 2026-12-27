#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Build NanoFutureAddon 汉化 against a local Minecraft 26.3 Fabric installation.

Environment:
  MC_GAME_DIR    Minecraft root containing versions/ and libraries/
                 (default: %APPDATA%/.minecraft)
  MC_VERSION_ID  version folder name (default: 26.3-Fabric)
  JAVA_HOME      JDK 25 home
"""

from __future__ import annotations

import importlib.util
import json
import os
from pathlib import Path
import shutil
import subprocess
import sys
import zipfile


ROOT = Path(__file__).resolve().parent
MOD_ID = "nanofuture-zh-cn"
VERSION = "0.1.0-zh.1+26.3"
JAR_NAME = "nanofuture-zh-cn-0.1.0-zh.1+26.3.jar"
REGENERATE_TRANSLATIONS = True
EXTRA_JAR_FILES = ()

GAME_DIR = Path(os.environ.get("MC_GAME_DIR", str(Path.home() / ".minecraft")))
VERSION_ID = os.environ.get("MC_VERSION_ID", "26.3-Fabric")
BUILD = ROOT / "build"
CLASSES = BUILD / "classes"


def java_tool(name: str) -> Path:
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / (name + (".exe" if os.name == "nt" else ""))
        if candidate.is_file():
            return candidate
    found = shutil.which(name)
    if found:
        return Path(found)
    raise SystemExit(f"找不到 {name}。请把 JAVA_HOME 指向 JDK 25。")


def regenerate_translations() -> None:
    """从本仓库的可编辑译文源和提取的上游界面元数据生成运行时 translations.json。"""
    data_path = ROOT / "translation_data.py"
    pairs_path = ROOT / "source_pairs.json"
    spec = importlib.util.spec_from_file_location("translation_data", data_path)
    data = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(data)
    pairs = json.loads(pairs_path.read_text(encoding="utf-8"))

    descriptions: dict[str, dict[str, str]] = {}
    for module in pairs:
        values: dict[str, str] = {}
        conflicts: set[str] = set()
        for setting in module["settings"]:
            if not setting["description"]:
                continue
            translated = data.SETTING_DESCRIPTIONS.get(setting["description"])
            if translated is None:
                raise SystemExit(f"缺少说明译文: {module['name']} / {setting['name']}: {setting['description']!r}")
            if setting["name"] in values and values[setting["name"]] != translated:
                conflicts.add(setting["name"])
            values[setting["name"]] = translated
        for name in conflicts:
            values.pop(name, None)
        if values:
            descriptions[module["name"]] = values

    payload = {
        "moduleTitles": data.MODULE_TITLES,
        "moduleDescriptions": data.MODULE_DESCRIPTIONS,
        "settingTitles": data.SETTING_TITLES,
        "settingDescriptionsByModule": descriptions,
        "descriptionTexts": data.SETTING_DESCRIPTIONS,
        "groupLabels": data.GROUP_LABELS,
        "categoryLabels": getattr(data, "CATEGORY_LABELS", {}),
        "enumLabels": data.ENUM_LABELS,
        "messages": data.MESSAGES,
        "argTerms": getattr(data, "ARG_TERMS", {}),
        "commandDescriptions": getattr(data, "COMMAND_DESCRIPTIONS", {}),
        "commandTitles": getattr(data, "COMMAND_TITLES", {}),
        "infoPatterns": getattr(data, "INFO_PATTERNS", []),
    }
    asset = ROOT / "src" / "main" / "resources" / "assets" / MOD_ID / "translations.json"
    asset.parent.mkdir(parents=True, exist_ok=True)
    asset.write_text(json.dumps(payload, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"Generated {asset.relative_to(ROOT)}")


def libraries_classpath(version_dir: Path, metadata: dict) -> list[Path]:
    libraries = GAME_DIR / "libraries"
    paths: list[Path] = []
    for library in metadata.get("libraries", []):
        candidates: list[Path] = []
        downloads = library.get("downloads", {})
        artifact = downloads.get("artifact")
        if artifact and artifact.get("path"):
            candidates.append(libraries / artifact["path"])
        for classifier in downloads.get("classifiers", {}).values():
            if classifier.get("path"):
                candidates.append(libraries / classifier["path"])
        if not candidates:
            group, name, version = library["name"].split(":")[:3]
            candidates.append(libraries / group.replace(".", "/") / name / version / f"{name}-{version}.jar")
        paths.extend(p for p in candidates if p.is_file())
    return paths


def classpath(version_dir: Path, metadata: dict) -> list[str]:
    paths: list[Path] = [version_dir / f"{VERSION_ID}.jar"]
    mods_dir = version_dir / "mods"
    mods = sorted(mods_dir.glob("*.jar")) if mods_dir.is_dir() else []
    paths.extend(mods)

    # Fabric API / Meteor Client package dependencies in META-INF/jars.
    nested = BUILD / "nested"
    nested.mkdir(parents=True, exist_ok=True)
    for mod in mods:
        try:
            with zipfile.ZipFile(mod) as archive:
                for entry in archive.namelist():
                    if entry.startswith("META-INF/jars/") and entry.endswith(".jar"):
                        dest = nested / (mod.stem + "__" + Path(entry).name)
                        dest.write_bytes(archive.read(entry))
                        paths.append(dest)
        except zipfile.BadZipFile:
            continue
    paths.extend(libraries_classpath(version_dir, metadata))

    seen: set[str] = set()
    unique: list[str] = []
    for path in paths:
        key = str(path).lower()
        if key not in seen and path.is_file():
            seen.add(key)
            unique.append(str(path))
    return unique


def package_jar() -> Path:
    classes = CLASSES
    if classes.exists():
        shutil.rmtree(classes)
    classes.mkdir(parents=True)

    version_dir = GAME_DIR / "versions" / VERSION_ID
    metadata = json.loads((version_dir / f"{VERSION_ID}.json").read_text(encoding="utf-8"))
    sources = sorted((ROOT / "src" / "main" / "java").rglob("*.java"))
    if not sources:
        raise SystemExit("src/main/java 下没有 Java 源文件")
    cp = classpath(version_dir, metadata)
    argfile = BUILD / "javac.args"
    argfile.write_text(
        "\n".join([
            "--release", "25", "-encoding", "UTF-8", "-proc:none",
            "-d", str(classes), "-classpath", os.pathsep.join(cp),
            *map(str, sources),
        ]) + "\n",
        encoding="utf-8",
    )
    print(f"Compiling {len(sources)} Java sources against {len(cp)} classpath jars...")
    subprocess.check_call([str(java_tool("javac")), "@" + str(argfile)], cwd=ROOT)

    resources = ROOT / "src" / "main" / "resources"
    names = [
        "fabric.mod.json",
        f"{MOD_ID}.mixins.json",
        f"assets/{MOD_ID}/translations.json",
        *EXTRA_JAR_FILES,
    ]
    missing = [name for name in names if not (resources / name if name not in EXTRA_JAR_FILES else ROOT / name).is_file()]
    if missing:
        raise SystemExit(f"缺少打包文件: {missing}")

    output = ROOT / "dist" / JAR_NAME
    output.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(output, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as jar:
        info = zipfile.ZipInfo("META-INF/MANIFEST.MF", date_time=(2026, 12, 27, 0, 0, 0))
        info.compress_type = zipfile.ZIP_DEFLATED
        info.external_attr = 0o644 << 16
        jar.writestr(info, b"Manifest-Version: 1.0\r\n\r\n", compresslevel=9)
        for name in names:
            source = (ROOT / name) if name in EXTRA_JAR_FILES else (resources / name)
            info = zipfile.ZipInfo(name, date_time=(2026, 12, 27, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            jar.writestr(info, source.read_bytes(), compresslevel=9)
        for file in sorted(classes.rglob("*")):
            if not file.is_file():
                continue
            arcname = file.relative_to(classes).as_posix()
            info = zipfile.ZipInfo(arcname, date_time=(2026, 12, 27, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            info.external_attr = 0o644 << 16
            jar.writestr(info, file.read_bytes(), compresslevel=9)
    print(f"Built {output} ({output.stat().st_size} bytes)")
    return output


def main() -> None:
    if BUILD.exists():
        shutil.rmtree(BUILD)
    BUILD.mkdir(parents=True)
    if REGENERATE_TRANSLATIONS:
        regenerate_translations()
    package_jar()


if __name__ == "__main__":
    main()
