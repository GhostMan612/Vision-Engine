# Play Billing & Store Release 10-Pack Audit — Track 1: Packs 1–3 (Vision-Engine)

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-play-1` (detached at `4d08677`, read-only; no edits, commits, or pushes)
**Handbook:** `~/workspace/research_notes/play-billing-release-master-handbook-notes.md` (338 lines, read in full); source PDF `docs/handbooks/play_billing_release_complete_masterbook_4_eitb.pdf` (14 pp, undated; Pack 10 sits first in file order, then Packs 1–9)
**Scope:** Packs 1–3 only + the Pack 10 decoder rows mapping to Packs 1–3. Packs 4–9 belong to tracks 2 and 3; nothing there is adjudicated here.
**AGENTS.md:** read (`~/workspace/ve-audit-play-1/AGENTS.md`); nothing in it conflicts with this read-only audit.

**Verdict: 0 BLOCKER, 0 MAJOR, 0 MINOR. No new findings.**
Vision-Engine has zero billing surface: no billing client, no products, no prices, no subscriptions, no flavors, no entitlement system, no purchase-like flow. A free local-first tool with no products has no billing defect — adding billing is a new capability (Glenn's decision D11, monetization shape per app), not a finding. Every Pack 1–3 prescription below is recorded as verified N/A with the grep evidence, not as an absence of work.

## New findings

None.

## Pack 1 — PBL 9.1 Core & Products: N/A (verified zero)

**Evidence (all greps run against the worktree at `4d08677`):**
- Zero billing-surface hits: `billingclient` / `BillingClient` / `in_app_purchase` / `in-app-purchase` / `ProductDetails` / `SkuDetails` / `queryProductDetails` / `launchBillingFlow` / `consumeAsync` / `acknowledgePurchase` across `app/lib/`, `app/android/`, `app/pubspec.yaml`, `native/` — no hits at all.
- Zero `billing` hits in any Gradle file (`native/*/build.gradle.kts`, `app/android/app/build.gradle.kts`).
- `app/pubspec.yaml` dependencies contain no billing plugin: `cupertino_icons`, `rename_core`, `metadata_core`, `media_library`, `path_provider`, `file_picker_platform_interface`, `image`, `shared_preferences`, `permission_handler`, `file_picker`, `tflite_flutter`, `ffmpeg_kit_flutter_new`. No `in_app_purchase` / `in_app_purchase_android`.
- No product or price declared anywhere: `price` / `product` / `subscription` greps over `docs/` + `blueprints/` return only generic "product" prose — "Frozen product spec" (`VISION_ENGINE_MASTER_BLUEPRINT.md:3`), "the product's reason to exist" (`BP-01-core-renamer.md:3`), "the app's offline-first, no-accounts posture is the product" (`RECOMMENDATIONS.md:123`). No pricing, no SKUs, no subscription language.
- The book's Pack 1 pin (`billing-ktx:9.1.0`, 2026-06-18) is verified real by the notes; there is simply nothing in this repo to pin it to.

**Judgment:** Packs 1's "add the billing client now for later" shape is a new capability, Glenn's decision (D11). Not filed.

## Pack 2 — Ack, Pending & Restore: N/A (verified zero)

**Evidence:**
- Zero purchase-like flow: `purchase` / `paywall` / `buy now` / `upgrade` across `app/lib/` — no hits at all.
- The one flow that could be mistaken for a purchase is the cloud eraser, and it is not one — verified by reading `app/lib/features/erase/erase_service.dart` in full:
  - `_eraseCloud` (`:154`) gates on **consent**, not payment: `:164` `final bool allowed = consent ?? settings.eraserConsent;` — if not allowed, the receipt is `changed: false` with the warning `'consent required — enable Eraser in Settings'` (`:169`).
  - The endpoint is user-configured (`settings.eraserEndpoint`, `:157`); `_defaultErase` (`:37-61`) is a plain `HttpClient` POST returning bytes. No purchase token, no acknowledgement, no entitlement grant anywhere in the path.
  - The screen language is consent language, not purchase language: `erase_screen.dart:140` — `'I consent to sending this image to the endpoint'`; `:124` — `'Cloud endpoint (requires consent)'`.
- **Consent gate ≠ purchase entitlement.** The 4A consent gate controls whether an image may leave the device to a user-chosen endpoint; it grants no Pro tier, costs nothing, and restores nothing. The 3-day ack rule has no subject in this app: there is no purchase to acknowledge and no entitlement to restore.

**Judgment:** N/A. Not filed. (The QAD-2 cloud-erase HTTP-boundary finding from the FFmpeg+QA audit is the live defect on this same code path — contract tests, timeout, plain-HTTP acceptance — and it is already filed; nothing in Pack 2 adds to it.)

## Pack 3 — Offline Entitlements & Flavors: N/A (verified zero)

**Evidence:**
- Zero flavors: `productFlavors` / `flavorDimensions` across `native/` + `app/android/` — no hits at all.
- One `applicationId` in both shells: `native/vision-app/build.gradle.kts:13` and `app/android/app/build.gradle.kts:22` both declare `applicationId = "com.visionengine"`. The shared-applicationId finding is K3-1 (Kotlin 10-pack audit) — already filed, **not re-filed here**. The dual-edition free/pro pattern (`applicationIdSuffix = ".pro"`) is HuntingDog's (notes C9), not Vision's.
- Zero entitlement gating: `isPro` / `entitled` / `hasPro` / `premium` across `app/lib/` + `native/*/src/main/` — no hits at all.
- Clarifying note (not a flavor): `native/debug_overlay/build.gradle.kts:16` declares a separate `applicationId` (`com.visionengine.debugoverlay`, overridable via the `overlayAppId` Gradle property). That is a standalone debug-tool app, not a product flavor — it does not make Pack 3 applicable.
- The book's Pack 3 shape (`EntitlementRepository` + Keystore HMAC cache + `StateFlow<AppTier>`) is HuntingDog's completion spec (notes C9), not a description of Vision. Vision has no tier to cache.

**Judgment:** N/A. Not filed. The `EntitlementRepository` shape is a new capability if Glenn ever monetizes Vision (D11), not a finding.

## Pack 10 decoder rows mapping to Packs 1–3

The decoder has 22 rows (count verified in the notes); the 9 rows below map to Packs 1–3. All are N/A on the same evidence above. Rows mapping to Packs 4–9 are tracks 2 and 3's; they are not adjudicated here.

| Row | Prescription | Verdict |
|---|---|---|
| 1 | `billing-ktx:9.1.0` (minSdk 23) | **N/A** — zero billing dependency (Pack 1 evidence). |
| 2 | `enableAutoServiceReconnection()` | **N/A** — no `BillingClient` exists to reconnect (Pack 1 evidence). |
| 3 | `queryProductDetails(params)` | **N/A** — no products exist to query (Pack 1 evidence). |
| 4 | `acknowledgePurchase(token)` | **N/A** — no purchases exist to acknowledge (Pack 2 evidence). |
| 5 | `PurchaseState.PENDING` | **N/A** — no purchase states exist (Pack 2 evidence). |
| 6 | `queryPurchasesAsync()` on boot & resume | **N/A** — nothing to restore (Pack 2 evidence). |
| 7 | `BillingResult.subResponseCode` | **N/A** — no billing results exist (Pack 2 evidence). Note: the strings as printed are UNVERIFIED (notes C16) — do not copy into error-mapping code if billing is ever built. |
| 8 | Keystore HMAC cached `EntitlementRepository` | **N/A** — no entitlements exist to cache (Pack 3 evidence). |
| 9 | free/pro `applicationIdSuffix` flavors | **N/A** — no flavors exist (Pack 3 evidence). K3-1 (shared applicationId) already filed. |

## Spec notes (not findings — for Glenn's D11 decision)

1. **The book has no Flutter billing path** (notes §16). It is Kotlin-native throughout. Any future billing work in Vision goes through the Flutter `in_app_purchase` / `in_app_purchase_android` plugin path — `in_app_purchase_android` 0.5.5 moves to PBL 9.1.0 — which the book does not cover. Template 1 (Application-scoped `BillingManager`) does not port as written to this Flutter shell; the plugin mapping has to be done separately before any billing PR is specced.
2. **Kotlin floor is a check item, not a claim** (notes C3). `billing-ktx` 9.1.0 needs Kotlin 2.2+. Vision's Kotlin version is Flutter-managed — no local pin exists in any Gradle file (verified: the only Kotlin hits are `KotlinCompile` / `JvmTarget.JVM_17` / plugin ids, no version pin). The floor can only be verified on the laptop per Flutter version. The plain `billing` artifact has no Kotlin floor (escape hatch per notes C3).
3. **Pack 4's "Never Trap User-Created Data on Expiry"** (notes C18) rides along to any future billing work here: if Vision ever gates a Pro feature, lapsed users must still be able to view/export their own files. No action today — no billing exists — but the rule is recorded so it is not re-derived later.
4. **Do not re-file K3-1.** The single `applicationId = "com.visionengine"` in both shells is already filed (Kotlin 10-pack audit). It is also the reason a future free/pro split would need the `applicationIdSuffix` shape — that split is D11's decision, not a defect.

## Duplicates / covered-by-prior-audit (checked, not re-filed)

K3-1 (native + Flutter share `applicationId = "com.visionengine"` — Kotlin 10-pack audit), QAD-2 (cloud-erase HTTP boundary — FFmpeg+QA audit; the live defect on the erase path, untouched by Packs 1–3), QA10-1/2/3, DF-1/2/3, G10-1/2, SN-1, K3-3, K3-4, C-M11, QAD-3, QAD-4. None of these is re-filed; none is covered by Packs 1–3.

## Open PRs at audit time (live `gh pr list`, 2026-12-05 ~04:36 CST)

| PR | State |
|---|---|
| #14 Flutter rename integrity | CONFLICTING / DIRTY (coordinator mid-rebase) |
| #15 Flutter slideshow/manip | CONFLICTING / DIRTY |
| #16 native rename safety | CONFLICTING / DIRTY |
| #26 fix(dart) MCP-1 | CONFLICTING / DIRTY |
| #27 fix(dart) FF10-1 | CONFLICTING / DIRTY |
| #28 fix(dart) MCP-3 Dart | CONFLICTING / DIRTY |
| #29 feat(native) PERF-2 | CONFLICTING / DIRTY |
| #30 perf(viewer) PERF-4 | CONFLICTING / DIRTY |
| #32 perf(renamer) PERF-5 | CONFLICTING / DIRTY |
| #35 Testing/QA 10-pack handbook docs | MERGEABLE / UNSTABLE (CI fail, manifest-check pattern) |
| #36 Play Billing & Store Release 10-pack handbook docs | MERGEABLE / UNSTABLE (CI fail, manifest-check pattern) |

No billing PR exists among them; nothing in Packs 1–3 is covered by any open PR. Heads match the brief's last check; only merge states were re-verified live.

## Method note

- Read in full: Play Billing notes (338 lines). The Dec-4 adversarial audit, FFmpeg+QA audit, Kotlin 10-pack audit, and Perf/MCP/FFmpeg-10pack report were consulted for dedup; the QA 10-pack findings were consulted for QA10-1/2/3. The CV/OCR track's findings file did not exist yet at finish time (`~/workspace/ve-audit-cv10-1-findings.md` — not found) — nothing from it is cited.
- Every identifier cited above was grepped against the worktree before use. `erase_service.dart` was read in full (not just grepped) to establish the consent-gate distinction. Dart/Kotlin verification is code-reading and grep only (no toolchain on this VM).
- Python suite was not run: no Pack 1–3 claim depends on Python behavior, and the QA audit already ran it read-only at this same head (48 passed, 10.82s).
- No code, fixtures, or tests were edited; no clone/fetch/commit/push. Worktree clean at finish.
