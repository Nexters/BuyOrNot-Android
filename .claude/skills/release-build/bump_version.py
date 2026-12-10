#!/usr/bin/env python3
"""app/build.gradle.kts의 versionCode를 1 올리고 versionName을 올린다.

사용법: bump_version.py <patch|minor|X.Y.Z>
  patch  → 0.0.1 올림 (예: 0.5.4 → 0.5.5)
  minor  → 0.1.0 올림, 마지막 자리는 그대로 (예: 0.3.4 → 0.4.4, 이 저장소의 기존 관례)
  X.Y.Z  → 그 버전으로 지정

stdout 마지막 줄에 커밋 메시지(`chore: A (c) -> B (c+1)`)를, 그 앞 줄에 새 versionName을 출력한다.
"""

import re
import sys
from pathlib import Path

GRADLE = Path("app/build.gradle.kts")


def main() -> None:
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    arg = sys.argv[1]
    text = GRADLE.read_text(encoding="utf-8")

    code_match = re.search(r"versionCode = (\d+)", text)
    name_match = re.search(r'versionName = "(\d+)\.(\d+)\.(\d+)"', text)
    if not code_match or not name_match:
        sys.exit("versionCode / versionName을 찾지 못했다")

    old_code = int(code_match.group(1))
    major, minor, patch = (int(x) for x in name_match.groups())
    old_name = f"{major}.{minor}.{patch}"

    if arg == "patch":
        new_name = f"{major}.{minor}.{patch + 1}"
    elif arg == "minor":
        new_name = f"{major}.{minor + 1}.{patch}"
    elif re.fullmatch(r"\d+\.\d+\.\d+", arg):
        new_name = arg
    else:
        sys.exit(__doc__)
    new_code = old_code + 1

    text = text.replace(code_match.group(0), f"versionCode = {new_code}", 1)
    text = text.replace(name_match.group(0), f'versionName = "{new_name}"', 1)
    GRADLE.write_text(text, encoding="utf-8")

    print(new_name)
    print(f"chore: {old_name} ({old_code}) -> {new_name} ({new_code})")


if __name__ == "__main__":
    main()
