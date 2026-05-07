#!/usr/bin/env python3
"""项目打包脚本 - 将项目打包为 zip 文件，剔除不需要的文件"""

import os
import zipfile
import sys

# 项目根目录
PROJECT_DIR = os.path.dirname(os.path.abspath(__file__))
PROJECT_NAME = os.path.basename(PROJECT_DIR)

# 输出目录
OUTPUT_DIR = os.path.join(os.path.dirname(PROJECT_DIR), "交付产物")
OUTPUT_ZIP = os.path.join(OUTPUT_DIR, f"{PROJECT_NAME}.zip")

# 需要排除的目录和文件
EXCLUDE_DIRS = {
    "node_modules",
    ".git",
    "venv",
    ".venv",
    "__pycache__",
    ".playwright-mcp",
    "docs",
    ".omc",
    ".windsurf",
    ".agent",
    "dist",
    ".idea",
    ".vscode",
    "target",
}

EXCLUDE_FILES = {
    "result.md",
    "rule.md",
    "轨迹.md",
    "项目轨迹.md",
    "CLAUDE.md",
    "pack.py",
    "nul",
    ".DS_Store",
    "Thumbs.db",
    "desktop.ini",
}

EXCLUDE_EXTENSIONS = {
    ".log",
    ".tmp",
    ".bak",
    ".swp",
    ".pyc",
}

EXCLUDE_PATTERNS = {
    "项目轨迹",
    "轨迹",
}


def should_exclude(rel_path, name, is_dir):
    """判断是否应该排除"""
    # 排除目录
    if is_dir:
        if name in EXCLUDE_DIRS:
            return True
        return False

    # 排除文件名
    if name in EXCLUDE_FILES:
        return True

    # 排除扩展名
    _, ext = os.path.splitext(name)
    if ext.lower() in EXCLUDE_EXTENSIONS:
        return True

    # 排除匹配模式的文件
    for pattern in EXCLUDE_PATTERNS:
        if pattern in name:
            return True

    return False


def pack_project():
    """打包项目"""
    os.makedirs(OUTPUT_DIR, exist_ok=True)

    if os.path.exists(OUTPUT_ZIP):
        os.remove(OUTPUT_ZIP)

    file_count = 0
    with zipfile.ZipFile(OUTPUT_ZIP, 'w', zipfile.ZIP_DEFLATED) as zf:
        for root, dirs, files in os.walk(PROJECT_DIR):
            # 过滤目录（原地修改 dirs 列表以阻止 os.walk 递归进入）
            dirs[:] = [
                d for d in dirs
                if not should_exclude(
                    os.path.relpath(os.path.join(root, d), PROJECT_DIR), d, True
                )
            ]

            for f in files:
                full_path = os.path.join(root, f)
                rel_path = os.path.relpath(full_path, PROJECT_DIR)

                if should_exclude(rel_path, f, False):
                    continue

                # 归档路径：PROJECT_NAME/相对路径
                arc_name = os.path.join(PROJECT_NAME, rel_path)
                zf.write(full_path, arc_name)
                file_count += 1

    size_mb = os.path.getsize(OUTPUT_ZIP) / (1024 * 1024)
    print(f"打包完成: {OUTPUT_ZIP}")
    print(f"文件数量: {file_count}")
    print(f"包体积: {size_mb:.2f} MB")


if __name__ == "__main__":
    pack_project()
