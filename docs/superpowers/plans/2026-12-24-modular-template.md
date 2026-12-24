# Modular Template Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Biến repo thành template Compose nhiều module mà ai clone project sinh ra cũng build được ngay.

**Architecture:** `app → feature → core`. Tính năng đăng ký màn hình bằng Hilt multibinding `Set<NavEntryInstaller>`. Convention plugin trong `build-logic` giữ build file của module ngắn.

**Tech Stack:** Kotlin 2.3, AGP 9.2.1, Compose, Hilt, Navigation 3 1.1.3, Retrofit 3, Room, Firebase, Python 3.

**Spec:** `docs/superpowers/specs/2026-12-24-modular-template-design.md`

## Global Constraints

- Không đổi phiên bản thư viện; chỉ thêm Crashlytics (firebase-bom 34.15.0 + Gradle plugin).
- Package khớp module: `com.ngoctientnt.template.<core|feature>.<tên>`.
- Chuỗi hiển thị có đủ `values` và `values-vi`. Lint `warningsAsErrors` giữ nguyên, không baseline.
- Không commit. Không chạy hai build Gradle cùng lúc.

## Review Focus

1. Người thứ hai clone project mới → build ra đúng package (Task 6).
2. Tên app có dấu, `&`, `'` → hiển thị đúng ở cả máy tiếng Việt (Task 6, 8).
3. Tên project có gạch nối, package chứa từ khoá Kotlin, URL thiếu `/` → chuẩn hoá hoặc báo lỗi trước khi tạo file (Task 6).
4. Build production với Firebase của template → bị chặn, nói rõ cách sửa (Task 6).
5. Bấm gửi quên mật khẩu hai lần, email trống, mất mạng → một request, báo lỗi rõ (Task 4).

---

### Task 1: Cổng chất lượng và build-logic
**Files:** `.editorconfig`, `.gitignore`, `build-logic/**`, `build.gradle.kts`, `gradle/libs.versions.toml`
**Produces:** plugin id `template.android.library`, `template.android.compose`, `template.hilt`, `template.android.feature`, `template.quality`.
- [x] Sửa cấu hình ktlint để `ktlintCheck` chạy; ignore `build/`, `.kotlin/`; bỏ ignore `config/brand.properties`.
- [x] build-logic đọc phiên bản từ `libs.versions.toml` thay vì ghi lặp.
- [x] `./gradlew ktlintCheck` không còn "failed to parse".

### Task 2: Module core
**Files:** chuyển từ `app/.../core`, `ui`, `data`, `di`, `app/navigation` sang `core/*`.
**Produces:** `typealias NavEntryInstaller = EntryProviderScope<NavKey>.() -> Unit`; `AppLogger.init(sink: LogSink?)`; `AppTheme(...)`; qualifier `@PublicRetrofit`, `@AuthenticatedRetrofit`.
- [x] Xoá `core:model`, `core:datastore`, `core:analytics` và các interface không ai dùng.
- [x] Chuyển code, chuỗi, schema Room, test. Tất cả module core biên dịch.

### Task 3: Module feature và vỏ app
**Files:** `feature/{auth,explore,home,profile}`, `app/**`
- [x] Mỗi tính năng có `di/<Tên>NavigationModule` với `@Provides @IntoSet fun ...: NavEntryInstaller`.
- [x] `AppNavHost(appBackStack, appNavigator, entryInstallers: Set<NavEntryInstaller>)`.
- [x] `:app:assembleStagingDebug` đạt; test cũ vẫn đạt.

### Task 4: Ba màn hình còn thiếu
**Produces:** `AuthRepository.requestPasswordReset(email: String): ApiResult<Unit>`, `ForgotPasswordRoute`, `ThemeSettingsRoute`, `LanguageSettingsRoute`.
- [x] Test ViewModel: email trống → không gọi API; thành công → `isSent`; lỗi mạng → toast và cho gửi lại; bấm hai lần → một request.
- [x] Màn hình và nối ba nút.

### Task 5: Crashlytics
- [x] Release: `w` thành log, `e` có exception thành non-fatal. Debug: chỉ Logcat, tắt thu thập.

### Task 6: Công cụ tạo project và đổi thương hiệu
**Files:** `scripts/**`, `scripts/tests/**`, `app/build.gradle.kts`
- [x] Test trước cho năm dòng Review Focus thuộc Python, cho màu Compose và cho bí mật không bị chép.
- [x] `validate --production` chặn Firebase giữ chỗ hoặc của template; gắn vào assemble/bundle production release.

### Task 7: Sinh tính năng
- [x] `gen_feature_module.py <Name>` tạo module, route trong `core:navigation`, chuỗi en/vi, test, và tự thêm vào `settings.gradle.kts` lẫn `app/build.gradle.kts`. Xoá `gen_feature.py`.

### Task 8: CI, kiểm thử cuối, tài liệu
- [x] `scripts/ci/smoke_test.sh`: tạo project → `git clone` → sinh tính năng → build → test. Dùng chung cho GitHub, GitLab, `make smoke`.
- [x] GitLab cài Android SDK; GitHub chạy cả `main` và `master`.
- [x] README, TEMPLATE, README_ROOM, CONTRIBUTING, ADR khớp thực tế.
- [x] `make verify` xanh; build release production có R8; mở app trên máy ảo.
