---
name: release-build
description: Use when the user asks to bump the app version and/or build a release AAB for the Play Store (버전 올려줘 / 버전업 / 출시 빌드 / release aab / 스토어에 올릴 빌드 / 0.0.1 올려줘). Syncs develop, bumps versionCode +1 and versionName (patch +0.0.1, minor +0.1.0, or explicit), commits `chore: A (c) -> B (c+1)`, tags the bump commit with the versionName, pushes develop and the tag, then builds and verifies a signed release AAB and opens it in Finder.
---

# release-build

develop에서 버전을 올리고 태그를 달아 푸시한 뒤, 스토어에 올릴 release AAB를 만든다.

인자: `patch`(기본, 0.0.1 올림) · `minor`(0.1.0 올림) · `X.Y.Z`(직접 지정) · `build-only`(버전은 그대로 두고 빌드만)

## 1. develop 동기화

```bash
git fetch origin --tags
git status --short          # 추적 파일 수정이 있으면 멈추고 사용자에게 알린다
git switch develop
git merge --ff-only origin/develop
```

- `origin`이 원본 저장소(Nexters/BuyOrNot-Android)다. `upstream` 리모트는 없다.
- pre-commit 훅이 수정된 추적 파일을 **전부** 다시 스테이징하므로, 버전 커밋 전에 작업 트리에 다른 수정이 남아 있으면 안 된다. 추적하지 않는 파일(`.codex/`, `AGENTS.md` 등)은 괜찮지만 `git add -A`로 끌어오지 않는다.

## 2. 버전 올리기 (`build-only`면 건너뛴다)

```bash
python3 .claude/skills/release-build/bump_version.py patch   # 또는 minor / X.Y.Z
```

출력 두 줄: 새 versionName, 커밋 메시지. 예:

```
0.5.5
chore: 0.5.4 (14) -> 0.5.5 (15)
```

- versionCode는 항상 1 올린다. Play Console에 이미 올린 versionCode와 같으면 업로드가 거부된다.
- `minor`는 이 저장소 관례대로 가운데 자리만 올리고 마지막 자리는 유지한다(0.3.4 → 0.4.4).

## 3. 커밋 · 태그 · 푸시

```bash
git add app/build.gradle.kts
git commit -m "<스크립트가 출력한 커밋 메시지>"
git tag <새 versionName>            # v 접두사 없는 lightweight 태그, 버전 커밋에 단다
git push origin develop
git push origin <새 versionName>
git ls-remote --tags origin <새 versionName>   # 원격 태그가 버전 커밋을 가리키는지 확인
```

- develop에 직접 푸시하는 단계다. 사용자가 이번 요청에서 푸시를 요청했을 때만 실행하고, 아니면 커밋·태그까지만 하고 묻는다.
- 같은 이름의 태그가 이미 있으면 멈추고 사용자에게 알린다(덮어쓰지 않는다).

## 4. release AAB 빌드

```bash
./gradlew clean :app:bundleRelease
```

- 서명 정보와 API 주소는 `local.properties`(`signed.store.file`, `signed.store.password`, `signed.key.alias`, `signed.key.password`, `release.base.url`)에서 읽는다. 값을 출력하지 않는다.
- 산출물: `app/build/outputs/bundle/release/app-release.aab`

## 5. 검증

```bash
A=app/build/outputs/bundle/release/app-release.aab
jarsigner -verify $A                                              # "jar verified"
unzip -p $A base/manifest/AndroidManifest.xml | strings | grep -m1 -E "^<새 versionName>"
grep -h BASE_URL core/network/build/generated/source/buildConfig/release/com/sseotdabwa/buyornot/core/network/BuildConfig.java
```

- `jarsigner`의 "self-signed", "no timestamp", "PKIX path" 경고는 업로드 키로 서명하면 늘 나온다. `jar verified`면 정상이다.
- BASE_URL이 prod(`https://api.buy-or-not.com`)인지 본다.
- 빌드한 HEAD가 버전 커밋(또는 `origin/develop`)인지 `git rev-parse --short HEAD`로 확인한다. `rtk`의 `git log`는 머지 커밋을 건너뛰어 보여줄 수 있다.

## 6. 마무리

```bash
open app/build/outputs/bundle/release/
```

사용자에게 버전(versionName, versionCode), 커밋·태그, 산출물 경로, 검증 결과를 알린다.

## 기기에 설치해 보기 (요청 시)

AAB는 바로 설치할 수 없다. `bundletool build-apks --connected-device`로 APK 세트를 만든 뒤 `bundletool install-apks`로 설치한다(`brew install bundletool`).

- 기기에 Play 스토어에서 받은 프로덕션 앱이 있으면 Play 앱 서명 키와 업로드 키가 달라 덮어쓸 수 없다. 프로덕션 앱을 지워야 하는데, 앱 데이터가 사라지고 이후 Play 업데이트를 받으려면 다시 지우고 스토어에서 받아야 하므로 **반드시 사용자에게 먼저 묻는다.**
