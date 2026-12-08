# Flutter Play Billing, RTDN Integrity & Play Asset Delivery — 10-Pack Masterbook Notes

**Set #56 — Wave 4, book 1 of 5.** First book in the program written for Flutter billing.
Closes the #1 gap from the matrix gap analysis (Flutter billing path — the Play Billing
book #42 was Kotlin-native throughout) plus the Play backend RTDN/Integrity and Play
Asset Delivery gaps.

- **File:** `~/workspace/user/files/flutter_play_billing_rtdn_integrity_asset_delivery_complete_masterbook.pdf`
- **Size:** 1,270,164 bytes — **12 pages, A4, verified** (`pdfinfo`)
- **Metadata (real):** Title "Flutter Play Billing, RTDN / Play Integrity Backend & Play
  Asset Delivery — Complete 10-Pack Masterbook"; Subject "Flutter in_app_purchase 3.3.1,
  Play RTDN Pub/Sub, subscriptionsv2, Play Integrity 1.6.0, Play Asset Delivery 2.3.0";
  Author "Sovereign Engineering Masterbook Series"; Producer pypdf. No date/version.
- **Structure:** Pack 10 first in file order (gallery, 22-row decoder, 4 prompts, 8 golden
  rules, pp. 1–3), then Packs 1–9 at 1 page each.
- **Pins:** `in_app_purchase: ^3.3.1`, `com.google.android.play:integrity:1.6.0`,
  `com.google.android.play:asset-delivery-ktx:2.3.0`.

## Pack-by-pack map

| Pack | Title | Core content |
|---|---|---|
| 1 | Flutter IAP 3.3.1 Core | `purchaseStream` boot singleton, `isAvailable()`, `queryProductDetails`, `in_app_purchase_android` cast via `GooglePlayPurchaseDetails` / `AndroidPlatformAddition`, `billing_client_wrappers` as avoid-unless-needed |
| 2 | SKUs & Account Binding | `buyNonConsumable` for lifetime AND subscriptions, `applicationUserName` → `obfuscatedExternalAccountId`, `buyConsumable(autoConsume: false)`, `ChangeSubscriptionParam` + replacement modes, 64-char salted-SHA-256 account hash (no raw PII) |
| 3 | Pending, Ack & Restore | 72-hour auto-refund guard, `completePurchase()` after verification, `PurchaseStatus.pending` never unlocks, `restorePurchases()` replays unacknowledged purchases, visible Restore button |
| 4 | Offline Entitlement Cache | HMAC-SHA256 signed `CachedEntitlement` in `flutter_secure_storage` (Keystore AES-GCM), 14-day offline grace, lifetime stays unlocked offline, monthly sub = signed expiry + 3d grace, never revoke on transient network errors, never store `isPro = true` in plain SharedPreferences |
| 5 | Play RTDN & Pub/Sub | 6-step pipeline: Pub/Sub push → OIDC JWT verify (aud + email) → `messageId` dedup → `purchases.subscriptionsv2.get` as source of truth → upsert. `google-play-developer-notifications@system.gserviceaccount.com` publisher grant, 200 for handled/duplicate/malformed, 500 only for retryable outages, `testNotification` → 200, client also POSTs `purchaseToken` directly |
| 6 | Grace, Hold & Refunds | `subscriptionsv2.subscriptionState` → access map: ACTIVE on, IN_GRACE_PERIOD on, CANCELED on until `expiryTime`, ON_HOLD off, PAUSED off, EXPIRED off; `voidedPurchaseNotification` revoke-now + nightly `purchases.voidedpurchases.list` sweep; never delete user data on lapse |
| 7 | Play Integrity 1.6.0 | Standard API warmup at startup (`prepareIntegrityToken` + `setCloudProjectNumber`), per-action `requestHash` (SHA-256), server `decodeIntegrityToken` asserting `PLAY_RECOGNIZED` + `MEETS_DEVICE_INTEGRITY` + exact `requestHash` + fresh `timestampMillis` (±2–5 min), debug/sideload flavor bypass |
| 8 | Play Asset Delivery 2.3.0 | install-time / fast-follow / on-demand modes, `asset-delivery-ktx:2.3.0`, `AssetPackManager` listener + `fetch()`, `getPackLocation()`, >150 MB cellular → `WAITING_FOR_WIFI` + `showConfirmationDialog()`, 30-line Kotlin bridge + thin Flutter MethodChannel |
| 9 | Testing & bundletool CI | `bundletool build-apks --local-testing`, fake `purchaseStream` Dart unit tests, Play License Testers + Slow Test Cards (approves-after-minutes / declines), RTDN webhook CI (replay fixture twice: 2nd call 200 with 0 Play API calls), SHA-pinned actions, assert assetPack modules in `bundletool dump manifest` |
| 10 | Gallery, Decoder & Index | 4 blueprints (A offline-first unlock, B authoritative RTDN backend, C Integrity gate, D zero-CDN PAD), 22-row decoder, 4 agent prompts, 8 golden rules |

## Decoder (22 rows) — notes

Same 22-row shape as the other books. Rows worth naming: `purchaseStream` at boot
(lifecycle), `applicationUserName` → `obfuscatedExternalAccountId` (binding),
`buyConsumable(autoConsume: false)` (consumable), `completePurchase()` (ack guard),
`restorePurchases()` (restore), Keystore HMAC cache (offline), OIDC JWT verify
(security), `messageId` dedup (idempotency), `subscriptionsv2.get` (Play API),
`IN_GRACE_PERIOD` keep-on (retention), `voidedpurchases.list` sweep (refunds),
Standard API 1.6.0 (anti-tamper), `requestHash` + `timestampMillis` (security),
PAD `asset-delivery-ktx:2.3.0` for "137–141 MB offline models" (PAD), `dynamicDelivery
{ deliveryType = "on-demand" }` (PAD), `showConfirmationDialog()` (PAD UX),
`bundletool --local-testing` (PAD QA), Slow Test Cards (billing QA).

## Agent prompts (verbatim shape)

- **P1 — Flutter Play Billing & Offline Entitlement Repository:** `in_app_purchase:
  ^3.3.1` behind an `EntitlementRepository` interface; `purchaseStream` at startup;
  pending never unlocks; `completePurchase()` immediately after verification (72h guard);
  HMAC-signed entitlement in `flutter_secure_storage`; visible Restore button; pure-Dart
  unit tests with a fake stream.
- **P2 — Idempotent Google Play RTDN & Voided-Purchases Backend:** FastAPI
  `/webhooks/play-rtdn`; OIDC JWT verify; `messageId` dedup; base64-decode
  `DeveloperNotification`; `purchases.subscriptionsv2.get`; map IN_GRACE_PERIOD and
  unexpired CANCELED to active; revoke on `voidedPurchaseNotification`; nightly
  `voidedpurchases.list` sweep.
- **P3 — Play Integrity Standard API (1.6.0) Server-Side Gate:** warmup at startup;
  SHA-256 `requestHash` per sensitive call; backend `decodeIntegrityToken` asserting
  `PLAY_RECOGNIZED`, `MEETS_DEVICE_INTEGRITY`, exact `requestHash`, fresh
  `timestampMillis`; clean debug-flavor bypass.
- **P4 — Migrate Custom 100+ MB Downloader to PAD (2.3.0):** replace custom HTTP
  downloader for "our 140 MB offline model/lexicon" with a Gradle
  `com.android.asset-pack` module (on-demand or fast-follow) +
  `asset-delivery-ktx:2.3.0`; wire `AssetPackManager` progress +
  `WAITING_FOR_WIFI` confirmation into Kotlin (+ thin Flutter MethodChannel);
  verify via `bundletool --local-testing`.

## Verified correct (checked live, 5 Dec 2026)

- **V1 — `in_app_purchase` 3.3.1 is current as printed.** Published Sept 2026;
  federated: `in_app_purchase_android` 0.5.5 (wraps BillingClient 8.0.0),
  `in_app_purchase_storekit` 0.4.0, platform-interface 1.4.0. Support floors Android
  SDK 24, iOS 13.0, macOS 10.15. (Corroborated by a 12 Nov 2026 guide and pub.dev.)
- **V2 — Play Integrity 1.6.0 is current as printed.** Released 2025-11-20; Google's
  own setup page still lists `implementation 'com.google.android.play:integrity:1.6.0'`
  as latest. 1.6.0 adds `webViewRequestMode` to `PrepareIntegrityTokenRequest`.
- **V3 — `asset-delivery-ktx` 2.3.0 is current as printed.** Released Dec 2024;
  Google's Play Core overview still lists 2.3.0 / 2.3.0-ktx as latest.
- **V4 — 72-hour ack rule is real.** Unacknowledged Android purchases auto-refund
  after 3 days; `completePurchase()` triggers `acknowledgePurchase()`.
- **V5 — PAD size limits as the book implies for install-time are real — but the
  per-pack ceiling the book never states is also real:** each fast-follow and
  on-demand pack max **512 MB**; all install-time packs combined max **1 GB**; all
  packs in one AAB max **2 GB**; max 50 packs. (Google PAD docs, corroborated by
  three independent sources.)
- **V6 — Billing Library floor is 8.** Billing 7 cutoff passed 31 Aug 2026; the
  extension window to 1 Nov 2026 has also passed. Billing 8 requires minSdk 23 and
  targetSdk 34; Billing 9 (9.1.0, June 2026) moves target to 35.
- **V7 — API names all real:** `purchases.subscriptionsv2.get`,
  `purchases.voidedpurchases.list`, `playintegrity.v1.decodeIntegrityToken`,
  `PrepareIntegrityTokenRequest.setCloudProjectNumber`,
  `GooglePlayPurchaseParam.applicationUserName` → `obfuscatedExternalAccountId`,
  `restorePurchases()`, `PurchaseStatus.{pending,purchased,restored}`,
  `AssetPackStatus.WAITING_FOR_WIFI` + `showConfirmationDialog()`, Slow Test Cards,
  RTDN `testNotification`, publisher SA
  `google-play-developer-notifications@system.gserviceaccount.com`.
- **V8 — The book's "137–141 MB" numbers are Glenn's actual payloads, not
  templates.** "137 MB lexicon" = LexiForge slim lexicon
  `DEFAULT_SLIM_EXPECTED_BYTES = 137,961,983` (`LexiconDownloadManager.kt:84`,
  ≈138 MB decimal). "141 MB Whisper" = Tagger `ggml-base.en.bin`,
  `expectedBytes = 147,964,211` = 141.1 MiB (`whisper_model.dart:17`). The book is
  tuned to his repos — see C3 for the catch.
- **V9 — Recovery already clears the Billing 8 floors with zero config.** Flutter
  3.47.7 (pinned in Recovery CI, `cmake-multi-platform.yml`) ships Dart 3.13.5 and
  defaults `minSdkVersion = 24`, `targetSdkVersion = 36` (verified against the
  installed SDK, `FlutterExtension.kt:26,34`). Recovery's `sdk: ^3.12.2` constraint
  is satisfied. No minSdk/targetSdk bump needed for `in_app_purchase` 3.3.1.

## Corrections (verified against code / live sources — do not take the book's word)

- **C1 — PAD's 512 MB per-pack ceiling is NEVER STATED, and it breaks Prompt 4 for
  LexiForge's real tiers.** LexiForge `GgufTier` (`ModelCatalog.kt`): LITE 491 MB,
  BALANCED 1,117 MB, PRO 2,105 MB. Only LITE fits a single on-demand pack (<512 MB).
  BALANCED would need splitting into 3× ≤512 MB packs. PRO (2,105 MB) exceeds the
  **2 GB all-packs total cap** — PAD cannot carry PRO at all, split or not. The slim
  lexicon (138 MB) and full lexicon (323 MB) fit. Prompt 4's "migrate our 140 MB
  model to PAD" is true only for the two smallest payloads; the book never gives the
  reader the ceiling that decides this.
- **C2 — The Billing Library version floor is never stated.** The book pins the
  Flutter plugin but never says 0.5.5 bundles Billing 8.0.0, nor that Billing 7 died
  31 Aug 2026 (extension 1 Nov 2026 also passed). A reader on `in_app_purchase`
  3.2.x ships Billing 7.1.1 and Play rejects the release. The Kotlin book (#42)
  covered this; this book doesn't repeat it. Any placement README should carry the
  floor explicitly.
- **C3 — Pack 8 merges two apps' payloads into one pack.** The example module
  `pack_whisper_base` is described as "Large 141 MB model / 137 MB lexicon" — but
  the Whisper model lives in **Tagger** and the lexicon lives in **LexiForge**; no
  single app ships both. Also the printed filename is `ggml-base.bin` while
  Tagger's actual file is `ggml-base.en.bin` (`whisper_model.dart:15`). Do not copy
  the example module name or filename verbatim.
- **C4 — PAD is Play-only; the book never says so.** Pack 4 covers a non-Play
  *billing* fallback (clean free-tier mode), but there is no PAD fallback section:
  on a sideloaded/FOSS build the asset packs are simply not delivered and the app
  must keep its HTTP downloader. For Glenn's offline-first, sideload-friendly apps
  this is load-bearing — PAD can only ever be the Play-flavor path.
- **C5 — The book never mentions the `store_asset_packs` Flutter plugin.**
  pub.dev carries a Flutter plugin wrapping `asset-delivery-ktx` 2.3.0
  (`AssetPackManager`, `requestFetch`, state listener, `showConfirmationDialog`,
  `getPackLocation`). The hand-rolled 30-line MethodChannel is presented as the
  only Flutter path; it isn't. (Plugin is young — 0.1.0 — so the hand-rolled bridge
  may still win, but the choice should be explicit.)
- **C6 — HuntingDog's #42 billing findings are now STALE on current main 58892bd —
  do not re-file them.** `billing-ktx:7.1.1` was present at 485807f:87 but was
  REMOVED by WO-009 commit `af0b3ef` ("dead-code removal", merged as PR #12). And
  `EntitlementRepository` IS implemented now — in **both** flavors
  (`EditionEntitlementProvider`, free + pro). The #42 "HALF-BUILT, no class
  implements it" claim is dead. What survives: the implementations are local-only
  (trial timer, no Play backend), so "half-built" now means "no real billing
  behind the contract", and the Pro trial is still a client-side timer.
- **C7 — "Dart >= 3.10" floor is stale-low framing.** Current stable ships Dart
  3.13.5 (Flutter 3.47.7); Recovery pins `sdk: ^3.12.2`. Harmless, but the book's
  floor is two minors behind the toolchain Glenn actually runs.
- **C8 — Packs 5/6/7 assume a backend that exists nowhere in Glenn's program.**
  No repo has an RTDN endpoint, a Pub/Sub topic, a Play service account, or any
  server that could call `subscriptionsv2.get` / `decodeIntegrityToken`. The book
  never names the account-setup prerequisite (Play Console app + Cloud project +
  API enablement + service-account permissions). Greenfield, not a migration.
- **C9 — Pack 6's subscription state machine is INCOMPLETE.** The `ACCESS_MAP`
  covers ACTIVE, IN_GRACE_PERIOD, CANCELED, ON_HOLD, PAUSED, EXPIRED — but the
  `subscriptionsv2` enum also has `PENDING` and `PENDING_PURCHASE_CANCELED`
  (and `UNSPECIFIED`). A `PENDING_PURCHASE_CANCELED` notification (user canceled
  a pending purchase) must map to access OFF; a map with a default-allow or an
  unhandled branch would wrongly grant. Add both states before using the map.
- **C10 — Pack 4's "14-day grace" and "<5 ms" boot cache are book policy, not
  Play rules.** Fine as design decisions, but they are invented numbers — do not
  cite them as platform behavior. Related standing correction still applies:
  `flutter_secure_storage` on Android sits on EncryptedSharedPreferences, which
  Google has deprecated in favor of DataStore + Tink + Keystore; the book's
  "Keystore AES-GCM" description is true of the implementation but the deprecation
  goes unmentioned.
- **C11 — Pack 7's "±2–5 min" token-freshness window is guidance, not an API
  rule.** Google's guidance is "verify promptly"; there is no documented ±2–5 min
  threshold. Treat it as a chosen policy.
- **C12 — LexiForge's downloader gap is narrower than Prompt 4 implies.** The
  *lexicon* downloader already has SHA-256 + length + gzip checks
  (`LexiconDownloadManager.kt:157-163`); only the *GGUF* downloader lacks SHA-256
  (SE-M2, `ModelDownloadManager.kt:121-122` uses length + `validateGguf` only) and
  Range resume (LA-M2, `.tmp` "never resumable"). PAD would fix resume/integrity
  for LITE + slim lexicon, but the lexicon path already verifies — the migration
  case is strongest for the GGUF tiers, which are exactly the tiers PAD can't
  fully carry (C1).

## Overlap with set #42 (Kotlin Play Billing book)

- **New here:** Packs 1–4 (the entire Flutter client surface: `purchaseStream`,
  SKU binding, ack/restore, offline HMAC cache), Pack 8 (PAD — #42 has no PAD),
  Pack 9's Flutter test doubles + `bundletool --local-testing`.
- **Overlaps #42:** Packs 5–6 (RTDN, grace/hold/voided — same API shapes, now with
  a FastAPI reference implementation instead of Kotlin sketches), Pack 7
  (Integrity server-decode — same verdict assertions), Pack 9's CI advice.
- **Better here than #42:** Pack 9 says "SHA-pinned actions" — aligned with
  Glenn's SHA-pin decision, where #42's Pack 9 CI gate was broken three ways. The
  billing-floor gap (C2) is the one thing #42 did that this book doesn't.

## Repo fits (ranked)

1. **Recovery-for-All — PRIMARY FIT (billing greenfield).** The only Flutter app
   with a real user base. Flutter 3.47.7 / Dart 3.13.5, `targetSdk` 36 / `minSdk`
   24 defaults already clear Billing 8 floors; `flutter_secure_storage: ^11.0.0`
   already in-tree (Pack 4's cache dep, `pubspec.yaml:19`); release `signingConfigs`
   exists (`android/app/build.gradle.kts:73`); version 1.0.3+13. But: **zero**
   billing code, zero `in_app_purchase` hits, no paid-tier concept anywhere (the
   `pro`/`premium` grep hits are game-icon names and `isProtected` flags), no
   backend, no evidenced Play Console presence, and `assets/models/` is 36K (tiny
   tflite) — **no PAD payload at all**. Billing is a product decision first (D1),
   code second. Packs 1–4 + 9 are the work order if Glenn ever monetizes.
2. **LexiForge — PAD FIT (partial) + Prompt 4 target.** The custom HTTP downloader
   is the book's migration target (no Range resume LA-M2, no GGUF SHA-256 SE-M2,
   free-space rule `sizeMb + 250` LA-M3). PAD fits slim lexicon (138 MB,
   install-time/fast-follow) and LITE (491 MB, on-demand); BALANCED needs a
   3-way split and PRO cannot go on PAD at all (C1). No billing surface
   (zero `billing-ktx` / Integrity / PAD hits in `android/`). Main verified
   **e3191d8** remotely (PR #54 merged 5 Dec); local clone still at 20a91db.
3. **Tagger — PAD FIT (optional, arguably a wash).** Whisper `ggml-base.en.bin`
   (141 MiB, SHA-256 + `.part` + resume + secure-redirect allow-list already
   built — the most hardened downloader in the program). PAD migration would trade
   a verified HTTP path for Play delivery with no integrity gain. No billing
   (no `in_app_purchase`, `shared_preferences` only, no `flutter_secure_storage`).
4. **HuntingDog — KOTLIN OVERLAP ONLY, findings now stale (C6).** Dead dep removed
   by WO-009; contract implemented in both flavors; Pro trial still a local-only
   timer. No 100+ MB payload (atlas is MBTiles, local). No PAD fit; billing fit is
   a re-filing exercise, not new work.
5. **Vision Engine — NO FIT.** Flutter, but no billing, no paid tier, no large
   assets (tflite segmenter 249 KB). Nothing in the book lands.
6. **IndiOSINT / Atlas / MemoirForge / Metro IntelliTrip — NO FIT.** Kotlin/native,
   zero billing/Integrity/PAD hits. Atlas #16 blocks Play distribution outright;
   MemoirForge has no Whisper built yet and no billing. Pathfinder hub is a
   *candidate* RTDN backend host (TS/Node) only if Glenn picks hub-over-FastAPI
   (D3) — otherwise no fit.

## Decisions

- **D1 — Recovery: monetize at all?** No paid tier exists; Recovery is a free
  recovery companion. Billing is greenfield and needs a product decision before
  any code. If no, Packs 1–4 are reference-only.
- **D2 — If yes: lifetime unlock vs subscription?** Offline-first ethos favors a
  one-time lifetime unlock (Pack 2/3 only, no backend). Subscriptions drag in
  the full RTDN backend (Packs 5–6).
- **D3 — RTDN backend stack: FastAPI (Prompt 2) or the Pathfinder hub (TS/Node)?**
  FastAPI is a second stack; the hub is the existing TS backend but has zero
  Play/MCP surface today and its own DNS-rebinding hole to fix first.
- **D4 — LexiForge PAD: which payloads?** Slim lexicon → install-time or
  fast-follow; LITE → on-demand; BALANCED → split 3×512 MB or stay on HTTP;
  PRO → stays on HTTP (PAD cannot carry it). Or defer PAD until the downloader
  hardening (SE-P1/LA-P2) lands.
- **D5 — Tagger Whisper: migrate to PAD or keep the HTTP downloader?** The
  current downloader is SHA-256-verified with resume; PAD adds Play delivery
  and delta patching but removes the explicit hash gate. Recommend keep unless
  Play distribution becomes the norm for Tagger.
- **D6 — Integrity gate scope:** checkout/unlock only, or all sensitive calls?
  Needs a Cloud project + Play Console linkage first; the debug/sideload bypass
  shape must be decided before any gate ships (sideloaded builds must not lock
  out Glenn's own testing).
- **D7 — HuntingDog: re-file or close the #42 billing findings?** Dead dep gone,
  contract implemented. Remaining: Pro trial is a client-side timer with no
  Play backend — wire real billing, or accept the trial as designed?
- **D8 — Offline cache shape:** adopt Pack 4's HMAC-signed entitlement cache for
  whichever app bills first. Recovery already has `flutter_secure_storage`
  in-tree; note the EncryptedSharedPreferences deprecation (C10).
- **D9 — RTDN vs client-only verification:** client POSTs `purchaseToken`
  directly (fast unlock, no infra) vs full RTDN webhook (authoritative, needs
  Play Console + Pub/Sub + HTTPS). Client-only first is the cheap path.
- **D10 — Test strategy:** adopt Pack 9 (fake-stream Dart tests + Slow Test
  Cards + `bundletool --local-testing`) as the billing CI shape, with
  SHA-pinned actions per Glenn's rule. The RTDN replay-twice fixture is the
  cheapest high-value gate in the book.

---

## v1.1 (6 Dec 2026) — Patched

**Revision ingest, not a re-derivation.** The v1.0 record above is preserved
as filed; this section records only what changed between v1.0 and v1.1 and
what the re-verification turned up. The v1.0 findings stand as filed except
where this section says otherwise.

- **File:** `~/workspace/user/files/flutter_play_billing_rtdn_integrity_pad_complete_masterbook_v1_1_13_xkd2.pdf`
- **Size:** 1,271,477 bytes — **12 pages, A4, verified** (`pdfinfo`) — only
  **+1,313 B** over v1.0 (1,270,164 B). Same 12-page structure, Pack 10
  first, Packs 1–9 at 1 page each.
- **Metadata:** Title now "Flutter Play Billing, RTDN Integrity & Play Asset
  Delivery (v1.1 Patched)"; Author "Sovereign Engineering Masterbook Series";
  Producer pypdf. **Subject field LOST** — v1.0 carried a real Subject
  ("Flutter in_app_purchase 3.3.1, Play RTDN Pub/Sub, subscriptionsv2, Play
  Integrity 1.6.0, Play Asset Delivery 2.3.0"); v1.1 has none (see C15).
- **Extraction diff:** `pdftotext -layout` on both PDFs, 525 lines each —
  **16 diff lines total, exactly 3 content change sites, all on Pack 8's
  page.** Every other pack, the decoder, the prompts, and the golden rules
  are byte-identical to v1.0.

### Exact change sites (3)

1. **Pack 8 §1, code snippet — filename fixed.** `File(mgr.getPackLocation
   ("pack_whisper_base")!!.assetsPath(), "ggml-base.bin")` →
   `"ggml-base.en.bin"`. This is the C3 filename half.
2. **Pack 8 §2, install-time row — ceilings now stated.** "Core required
   DBs/lexicons needed on very first offline launch (up to 1 GB)" →
   "Core required DBs/lexicons on first offline launch (512 MB/pack, 2 GB
   all-packs cap)". This is the C1 fix's headline half — the per-pack
   ceiling and the all-packs cap are now printed in the book.
3. **Pack 8 §2, on-demand row — split/external-downloader guidance.**
   "Optional large models (Whisper, extra offline maps, voice packs)" →
   "Optional models ≤512 MB/pack (split 1.1 GB packs; >2 GB total tiers
   need external downloader)". This is the C1 fix's operational half: "split
   1.1 GB packs" is BALANCED (1,117 MB), ">2 GB total tiers need external
   downloader" is PRO (2,105 MB).

The fast-follow row is unchanged (still carries no size info). The Pack 8
§1 intro ("Shipping a 137 MB lexicon DB or 141 MB Whisper GGUF model…")
and the `pack_whisper_base` example module are unchanged.

### Verdicts on the standing v1.0 corrections

- **C1 — PARTIALLY FIXED.** The ceilings are now printed (512 MB/pack,
  2 GB all-packs cap) and the operational guidance lands (split 1.1 GB
  packs; >2 GB total tiers need an external downloader). Caveats: (a) the
  1 GB install-time combined cap that v1.0 DID state ("up to 1 GB") is
  dropped in v1.1 — see new C14; (b) the book still never names the
  LexiForge tiers or the actual numbers (491/1,117/2,105 MB), so the
  reader must still do the mapping themselves; (c) the fast-follow row
  still has no size info. Prompt 4 is now usable for LITE + slim lexicon
  without an external correction, but the placement README should still
  carry the tier table (see D11).
- **C2 — STILL WRONG.** No change to Pack 1 or the pins; the Billing
  Library floor is still never stated. And the floor to state has moved:
  it is now Billing **9.1.0**, not 8.0.0 — see new C13. The v1.0
  placement-README advice ("carry the floor explicitly") still applies,
  with the number updated (see D12).
- **C3 — PARTIALLY FIXED.** Filename fixed (`ggml-base.en.bin`). The
  merge itself remains: the comment "// Large 141 MB model / 137 MB
  lexicon!" and the single `pack_whisper_base` module still present
  Whisper (Tagger) and lexicon (LexiForge) as one pack. Do not copy the
  example module name or structure verbatim.
- **C9 — STILL WRONG.** Pack 6 is byte-identical to v1.0. The `ACCESS_MAP`
  still covers only ACTIVE, IN_GRACE_PERIOD, CANCELED, ON_HOLD, PAUSED,
  EXPIRED — `PENDING` and `PENDING_PURCHASE_CANCELED` are still absent,
  with no default branch. A `PENDING_PURCHASE_CANCELED` notification
  must still map to access OFF before this map is used.
- **C4, C5, C6, C7, C8, C10, C11, C12 — UNCHANGED, still as filed.**
  None of these is touched by the v1.1 patch (the diff is Pack 8 only).
  C7's note sharpens: the book's "Dart >= 3.10" floor is now further
  behind — `in_app_purchase_android` 0.5.5 requires Flutter 3.44 /
  Dart 3.12 minimum (see C13).

### Pin re-verification (live, 6 Dec 2026)

- **V1 (CORRECTED by this ingest — the v1.0 notes were wrong here):**
  `in_app_purchase_android` **0.5.5 wraps Billing 9.1.0, not 8.0.0.**
  The pub.dev changelog for `in_app_purchase_android` states plainly
  "Updates Google Play Billing Library from 8.0.0 to 9.1.0" for 0.5.5
  (released 19 Oct 2026), corroborated by the Play Billing deadline
  guide. The v1.0 ingest's "0.5.5 wraps BillingClient 8.0.0" claim is
  withdrawn — it was true of 0.5.0–0.5.4, not of 0.5.5. The top-level
  pin `in_app_purchase ^3.3.1` is still current (pub.dev score pages
  show 3.3.1 as latest; the 3.2.x guides are stale), and it resolves to
  0.5.5, so the book's pin is still right — but the Billing world it
  implies (Billing 8) is one major behind the resolved dependency.
  See new C13.
- **V2 — Play Integrity 1.6.0 still current.** Google's release notes
  list 1.6.0 (2025-11-20) as latest; the setup page still prints
  `implementation 'com.google.android.play:integrity:1.6.0'`.
- **V3 — `asset-delivery-ktx` 2.3.0 still current.** Google's Play Core
  overview still lists 2.3.0 / 2.3.0-ktx as latest.
- **V10 (new) — Federated sub-pins have drifted, but the book doesn't
  pin them.** `in_app_purchase_storekit` latest is now 0.4.17 (book-era
  0.4.0); `in_app_purchase_platform_interface` latest is 1.4.1
  (book-era 1.4.0). Both are transitive deps under `in_app_purchase
  ^3.3.1`; nothing to change in the book, but a `flutter pub upgrade`
  will pull them. The book's claim to "zero stale version pins" now
  holds only for the three pins it actually prints.

### New corrections

- **C13 — NEW (notes-side + book-side): the Billing floor is now 9, not
  8.** `in_app_purchase_android` 0.5.5 (19 Oct 2026) updates Billing
  8.0.0 → **9.1.0** (pub.dev changelog, corroborated by the deadline
  guide). Consequences, all verified: Billing 9 deadline 31 Aug 2028
  (extension 1 Nov 2028) — more runway than the Billing 8 date the
  v1.0 notes carried; Billing 9 requires targetSdk 35 and minSdk 23;
  `queryPurchaseHistory` wrapper already removed in 0.5.0; behavior
  change: when the Play Store app is system-blocked (e.g. OEM kids
  mode), Billing 9 returns `BILLING_UNAVAILABLE` where it returned
  `ERROR` — any error-branching on that text needs the new case;
  0.5.5 also raises the Flutter floor to 3.44 / Dart 3.12 and migrates
  to built-in Kotlin for AGP 9. Recovery still clears all of it
  (targetSdk 36, minSdk 24, Flutter 3.47.7). The book's Billing-8
  world is one major behind the dependency it pins — the next patch
  should state the Billing 9 floor, not the Billing 8 one.
- **C14 — NEW: v1.1 drops the 1 GB install-time combined cap that v1.0
  stated.** The install-time row now reads "(512 MB/pack, 2 GB
  all-packs cap)". The 512 MB figure is the fast-follow/on-demand
  per-pack cap, not an install-time limit; the binding install-time
  figure is the 1 GB combined cap (V5, verified live 5 Dec 2026).
  As printed, the row is slightly imprecise for install-time. The
  placement README should restore the 1 GB install-time combined
  figure alongside the v1.1 text (see D11).
- **C15 — NEW (cosmetic): v1.1 lost the Subject metadata.** v1.0
  carried a real Subject naming the three pins; v1.1 has no Subject
  field at all (Title now carries "(v1.1 Patched)" instead). No
  content impact; note it for the next patch.

### New decisions (continuing D1–D10)

- **D11 — Placement READMEs carry the corrected PAD ceiling table.**
  Adopt the v1.1 text as printed, but restore the 1 GB install-time
  combined cap (C14) and name the LexiForge tiers explicitly (LITE 491
  MB → one on-demand pack; BALANCED 1,117 MB → 3× ≤512 MB split;
  PRO 2,105 MB → external downloader, PAD cannot carry it). The book
  no longer needs an external correction for the ceilings, but it
  still needs the tier mapping and the install-time figure.
- **D12 — Billing floor stated in placement READMEs is now Billing
  9.1.0** (via `in_app_purchase_android` 0.5.5), deadline 31 Aug 2028
  (extension 1 Nov 2028), targetSdk 35 / minSdk 23. Update the v1.0
  "Billing 8" README wording. Recovery already clears it; no code
  change. The BILLING_UNAVAILABLE behavior change (C13) belongs in
  the Recovery lens's error-handling notes if billing ever lands.
- **D13 — Delta track, not a full re-audit (recommendation).** Only 3
  change sites, all on Pack 8; the other 11 pages are byte-identical
  to v1.0 and the v1.0 findings stand as filed. The delta is: C1
  partially fixed, C3 partially fixed, C2/C9 still wrong, plus C13
  (Billing 9 reality) reframing the lens's pin-floor claims. A full
  re-audit would re-derive 11 unchanged packs for nothing.
- **D14 — C9 is still the highest-value open fix from this book.**
  The Pack 6 `ACCESS_MAP` (add `PENDING` + `PENDING_PURCHASE_CANCELED`
  → OFF) is still unbuilt anywhere. Carry it as a plan in the
  Recovery lens (it only matters once billing exists, D1) — do not
  let the v1.1 patch's silence on Pack 6 read as closure.

### Placement targets (do NOT place here — placement agent's job)

- **Recovery PR #105** — update in place with the v1.1 PDF
  (1,271,477 B), append a "v1.1 (6 Dec 2026) — Patched" README section
  (3 change sites, all Pack 8; C1/C3 partially fixed, C2/C9 still
  wrong; C13 Billing 9.1.0; D11/D12 README wording), retitle to
  "… (v1.1 Patched)", verify blob via the trees API.
- **LexiForge PR #55** — update in place with the v1.1 PDF, same
  README section (emphasis: D11 tier table + C14 install-time figure),
  retitle, verify blob.

### Recommendation

**DELTA TRACK** for both the Recovery and LexiForge lenses. Three
change sites, one page, zero changes to Packs 1–7, 9, 10, the decoder,
the prompts, or the golden rules. The v1.0 audit findings stand as
filed; the delta track re-verifies only: the Pack 8 ceiling text
against the live PAD limits (C1/C14), the corrected filename (C3),
and the Billing 9 reality (C13) against the pinned plugin — plus
carrying C9 (D14) and the D11/D12 README wording forward.

### Delta-track corrections (6 Dec 2026, FLV) — FLV-P3 addendum

**Source:** Flutter Play Billing v1.1 DELTA audit, 6 Dec 2026
(`flutter-play-billing-v11-delta-audit-2026-12-06.md`, audit FLV).
The v1.1 section above is preserved as filed; this addendum records
where it is wrong or stale. Nothing below is silently edited above —
stale numbers are marked superseded here, not rewritten there.

- **C1 — SUPERSEDED as written: the ceilings the book now prints
  are the superseded 2020 AAB figures, not the binding constraint.**
  The v1.1 book prints 512 MB/pack and a 2 GB all-packs cap; those are
  genuine historical Google limits (2020 PAD guide, verbatim wording)
  that no live Google page states today. Live-verified 6 Dec 2026
  (Play Console Help, re-fetched; FL-M1): **1.5 GB per pack; 4 GB
  install-time cumulative; 30 GB on-demand/fast-follow cumulative;
  100 packs; 34 GB total compressed download size.** Under the live
  limits: **BALANCED (1,117 MB) fits ONE on-demand pack — no split**;
  **PRO (2,105 MB) fits as a 2-pack split (~1,052.5 MB each) — PAD
  can carry PRO, split.** The "BALANCED 3× ≤512 MB split" and "PRO
  cannot be carried at any split" readings in D11 below, and the C1
  "PARTIALLY FIXED" verdict above, are stale as written and must not
  be quoted as current. The v1.1 patch is a partial fix only in the
  weak sense that the book now prints *a* ceiling where v1.0 printed
  none. FLV-P1 (corrected tier table) is merged on LexiForge main
  (PR #55, `a93b9a7`; REPO_STATE.md records the live-limits table,
  BALANCED one pack / PRO 2-pack split, and the C9 linked-token rule
  verified present on main) — the placement README, not this notes
  file, is where the correct numbers now live.
- **C1, AAB-layer footnote (unverified hypothesis).** Track FLV-2
  argued the 512 MB / 2 GB figures are a second, still-binding AAB
  layer distinct from the Play Console caps. **Not adopted as
  verified** (delta audit §3): the corroboration is a 2020 Wayback
  snapshot plus ~838-day-old third-party docs; no live Google page
  states 512 MB today; Unity's current generator builds single
  1.5 GB packs and validates against the Play Console limits only.
  Decisive test (open, laptop/Play-side): submit a real AAB
  containing a >512 MB asset pack to Play Console (or a `bundletool`
  size validation) and record whether it is accepted. Until that
  test runs, plans use the Play Console numbers and footnote this
  hypothesis; they must not present the 512 MB figures as binding.
- **C2 — STILL WRONG, attribution correction.** The Billing floor is
  still never stated in the book (`"9.1.0"` occurs 0 times in the
  v1.1 text). The floor itself — Billing **9.1.0**, deadline
  31 Aug 2028 (extension 1 Nov 2028) — is correct (C13), but it
  lives in the README/changelog, not in the book. Any placement
  README must attribute the floor to the README/changelog, never to
  the book (FLV-m1). The v1.0 "floor is 8" line is likewise stale;
  update it to 9.1.0 (FLV-m2).
- **C3 — PARTIALLY FIXED (unchanged verdict).** Filename fixed
  (`ggml-base.en.bin`); the merge remains (the `// Large 141 MB
  model / 137 MB lexicon!` comment and the single `pack_whisper_base`
  module still present Tagger's Whisper and LexiForge's lexicon as
  one pack). Do not copy the example module name or structure
  verbatim.
- **C14 — SUPERSEDED as written: v1.1 dropped the 1 GB figure and
  the book does NOT restore it; the live install-time cumulative is
  4 GB, not 1 GB.** The C14 entry above states "the binding
  install-time figure is the 1 GB combined cap (V5, verified live
  5 Dec 2026)" — that is now wrong. Standalone "1 GB": v1.0 = 1 hit,
  v1.1 = 0; the dropped figure is restored nowhere in v1.1. The
  D11 instruction to "restore the 1 GB install-time combined cap"
  meant restore it **in the README** alongside the v1.1 text; the
  placement README's claim that the cap "is restored in the book"
  (FLV-M2) is a placement error, not a book fact. Correct statement:
  slim + full lexicon `.gz` (460.6 MB) fit the **4 GB** install-time
  cumulative.
- **"Exactly 3 change sites" — scope correction (FLV-m3).** The
  claim holds only for *visible-text* sites. Two further change
  classes, both verified, sit outside the text extraction: all 10
  PDF outline/bookmark titles were rewritten (page targets
  unchanged; the Pack 8 bookmark now reads `Pack 8: PAD 2.3.0
  (512 MB/2 GB Cap)`), and the document metadata changed (Title
  now `(v1.1 Patched)`; the Subject field naming the three pins is
  dropped entirely — C15, confirmed). No visible-text site was
  missed. Read the claim as "3 visible-text sites" henceforth.
- **D11 — ADOPT the intent, DO NOT implement the numbers as
  written.** D11 as written is built on the stale 512 MB / 2 GB
  ceilings and is overturned by FL-M1. The README must carry the
  tier table, but under the **live** limits: LITE → one on-demand
  pack; BALANCED → one on-demand pack (no split); PRO → 2-pack
  split on-demand (or stay on HTTP — the split-cost decision is
  FL-D1, still open); slim + full lexicon → install-time/fast-follow
  under the **4 GB** install-time cumulative (not 1 GB). Record
  1 GB only as the superseded v1.0 book figure, never as the current
  limit.
- **D14 — ADOPT with the FL-M5 correction.** Do not carry the
  seeded `PENDING_PURCHASE_CANCELED → OFF` fix literally: on
  `PENDING_PURCHASE_CANCELED` with a `linkedPurchaseToken` present,
  the verdict must come from `subscriptionsv2.get` on the linked
  token; only a no-linked-token pending-cancel is unconditionally
  OFF. The carried spec is the corrected 9-state map with the
  linked-token rule and the fail-closed default (audit #24 FL-M4 /
  FL-M5), plus the 11-fixture test shape. Spec-only until FL-D2
  picks a monetization shape; folds into standing FL-P5.

