# Play Billing & Store Release Engineering Complete 10-Pack Masterbook — Notes

## §0. Source & changelog

- **Source:** `~/workspace/user/files/play_billing_release_complete_masterbook_4_eitb.pdf`
- **Size:** 1,387,868 bytes · **Pages:** 14 (A4, PDF 1.4) · **Producer:** pypdf
- **Metadata:** none — no Title, no Author, no date, no version (same bareness as the other 10-packs).
- **Status:** NEW set (program set #42 — the first of the repo-gap 10-packs; Glenn picked Play Billing first of the three Tier 1 candidates). No prior notes exist; this file is written fresh.
- **File order quirk:** Pack 10 sits FIRST in the PDF file order, then Packs 1–9. Pack 10's index says "14 Pages Total" — matches pdfinfo exactly.
- **Verification date:** 5 Dec 2026. All repo facts below were re-verified in code on that date; web facts were checked against Google's own docs the same day (sources cited inline).

## §1. The 10-pack map

| Pack | Title | Core topics | Pages |
|---|---|---|---|
| 1 | PBL 9.1 Core & Products | billing-ktx 9.1.0, auto-reconnect, ProductDetails, Base Plans | 2 pp |
| 2 | Ack, Pending & Restore | 3-day ack rule, PENDING, queryPurchasesAsync, subResponseCode | 1 pp |
| 3 | Offline Entitlements & Flavors | free/pro flavors, Keystore HMAC cache, EntitlementRepository | 1 pp |
| 4 | Subscriptions & RTDN | Grace Period, Account Hold, PBL 9 in-app msgs, subscriptionsv2 | 1 pp |
| 5 | Play Integrity API | StandardIntegrityTokenProvider, requestHash, server decode | 1 pp |
| 6 | App Signing & AAB Hygiene | Upload key, Play App Signing, apksigner, bundletool split APKs | 1 pp |
| 7 | R8, Symbols & 16 KB / API 36 | Aug 31 2026 API 36, Feb 1 2027 16 KB ELF, @Keep, mapping.txt | 2 pp |
| 8 | Tracks, Vitals & Auto Backup | Internal/Closed/Staged, Vitals 1.09%/0.47%, backup exclusions | 1 pp |
| 9 | Billing QA & Release CI | License Testers, 5-min renewals, Billing Lab, 16 KB CI gate | 1 pp |
| 10 | Gallery, Decoder & Index | 4 blueprints, 22-row decoder, 3 prompt templates, Top 8 rules | 3 pp |

**Pack 10 decoder: 22 rows, count verified.** The four blueprints: A. Offline-First Dual-Flavor + IAP HMAC Cache (Packs 1, 2, 3); B. Subscriptions + RTDN + Integrity (Packs 4, 5); C. Compliant Signed AAB Pipeline — 16 KB Gate, Upload Key, readelf 0x4000, Play Signing (Packs 6, 7, 9); D. Staged Rollout & Vitals Guard — Internal → 5% → 20% → 100%, License Cards (Packs 8, 9).

**The three prompt templates** (Pack 10 §4, copy-ready):
- **Template 1 — Play Billing Library 9.1.0 Integration (Kotlin):** Application-scoped BillingManager with `enableAutoServiceReconnection()` and `enablePendingPurchases(oneTimeProducts)`; query modern `ProductDetails` (zero `SkuDetails`); acknowledge within 3 days; handle `PurchaseState.PENDING` & `subResponseCode`; restore via `queryPurchasesAsync()` on cold start and `ON_RESUME`.
- **Template 2 — Offline-First EntitlementRepository & Backup Hygiene:** free + pro flavors; a single `StateFlow<AppTier>` (`FREE | PRO_FLAVOR | PRO_PURCHASED | PRO_GRACE_OFFLINE`) behind a clean interface for JVM unit testing; cache verified IAP entitlements with an Android Keystore HMAC signature so Airplane Mode never revokes legitimate Pro access; exclude offline packs in `data_extraction_rules.xml`.
- **Template 3 — API 36 + R8 + 16 KB ELF Release CI Gate:** target API 36; R8 (`isMinifyEnabled` + `isShrinkResources` + `ndk.debugSymbolLevel="FULL"`); keep JNI/serialization rules in `proguard-rules.pro`; load upload keystore from CI secrets only; add a CI gate verifying 16 KB ELF LOAD alignment (`0x4000`) on every `arm64-v8a.so` inside the AAB before Feb 1, 2027.

**Top 8 Golden Rules** (Pack 10): 1. Always Acknowledge in 72h (unacknowledged purchases auto-refund; restore on boot & resume). 2. Never Brick Offline Buyers (cache Keystore-HMAC entitlements; never revoke on network error). 3. One Entitlement Boundary (hide flavors and BillingClient behind one `StateFlow<AppTier>`). 4. Verify Server-Side When Online (decode Play Integrity & RTDN tokens strictly on your backend). 5. Guard Upload Keys (never commit `.jks`; use Play App Signing + CI base64 secrets). 6. Ship API 36 + 16 KB Clean (gate every AAB's `arm64-v8a/*.so` with `readelf -l`). 7. Exclude Offline Packs (put models/maps in `noBackupFilesDir` + `data_extraction_rules.xml`). 8. Roll Out Gradually (promote Internal → 5% → 20% → 100% and watch Vitals < 1.09% crash).

## §2. Pack 1 — PBL 9.1 Core & Products (2 pp)

- Pin: `implementation("com.android.billingclient:billing-ktx:9.1.0")`. **Verified real and current:** PBL 9.1.0 released 2026-06-18 (Google's release notes); latest as of Sept 2026. It adds Billing Choice APIs (`BillingClient.getBillingChoiceInfoAsync()`, `getBillingChoiceInfo()` suspend) on top of 9.0.0.
- Floors the book states: `minSdk 23+`, `targetSdk 35+`. **minSdk 23 is correct** (since PBL 8.1.0, 2025-11-06). **compileSdk 35 is required** (PBL 9 depends on `androidx.core:core:1.15.0`, whose AAR metadata requires compileSdk 35 — the build fails below it in `checkAarMetadata`).
- **Floor the book does NOT state: billing-ktx 9.x needs Kotlin 2.2+** (Kotlin Gradle plugin ≥ 2.2). See C3 — three of Glenn's repos are below it.
- `BillingClient` as an Application-scoped singleton; pass `Activity` only when launching the purchase sheet.
- `enableAutoServiceReconnection()` — added in **PBL 8.0.0** (2025-06-30), not 9.1; 9.1 inherits it. The book presents it inside the 9.1 pack without misattributing it, but do not cite 9.1 as its origin.
- `enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())` — the parameterized form is mandatory since 8.0.0 (the parameterless form was removed there).
- Product types: INAPP non-consumable (acknowledge once, never consume); INAPP consumable (`consumePurchase()` to allow re-buying); SUBS (Base Plan + Offer).
- Gotchas as printed: always render Play's formatted price (`oneTimePurchaseOfferDetails?.formattedPrice` or the subscription pricing phase) — never hardcode "$4.99"; Play localizes currency, VAT, regional pricing. Play Console will not return `ProductDetails` until at least one signed build with the `BILLING` permission has been uploaded to the Internal Testing track. Forgetting to click Activate on the Base Plan returns an empty list.
- **Deprecation clock the book never mentions:** PBL 7 deadline was Aug 31, 2026 (extension to Nov 1, 2026 — also passed). PBL 9 deadline is Aug 31, 2028. Since no repo ships billing except HuntingDog's dead 7.1.1 (C1), the deadline bites only there today — but any new billing work starts at 9.1.0, not 7.x.

### Copy-ready — Pack 1 BillingManager shape

```kotlin
// app/build.gradle.kts
implementation("com.android.billingclient:billing-ktx:9.1.0")

// BillingManager.kt — Application-scoped singleton
val billingClient = BillingClient.newBuilder(appContext)
    .setListener(purchasesUpdatedListener)
    .enablePendingPurchases(
        PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
    )
    .enableAutoServiceReconnection()
    .build()

// Query modern ProductDetails (zero SkuDetails)
val params = QueryProductDetailsParams.newBuilder()
    .setProductList(listOf(
        QueryProductDetailsParams.Product.newBuilder()
            .setProductId("pro_lifetime")
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
    )).build()
val res = billingClient.queryProductDetails(params)
```

## §3. Pack 2 — Ack, Pending & Restore (1 pp)

- **The 3-day rule is the whole pack:** every non-consumable purchase or subscription must be acknowledged within 3 days (on-device or from the server) or Google Play automatically refunds the user and revokes the entitlement.
- `handlePurchase` shape: return early unless `purchaseState == PURCHASED` (PENDING → show waiting UI, do NOT grant); if `!purchase.isAcknowledged`, `acknowledgePurchase(AcknowledgePurchaseParams` with the purchase token); check `responseCode == OK`; then `entitlementStore.grantPro(token, purchaseTime)`.
- Always call `queryPurchasesAsync(INAPP & SUBS)` on cold start AND `ON_RESUME` to restore — users who reinstall or switch phones get Pro back without tapping a button.
- BillingResponseCode / sub-response playbook: `PurchaseState.PENDING` = cash/voucher/slow bank rail → "Payment pending" banner, do NOT grant Pro; `ITEM_ALREADY_OWNED` → run `queryPurchasesAsync()` and restore silently; `USER_CANCELED` → return cleanly to the paywall with zero error dialog; `subResponseCode` `PAYMENT_DECLINED_DUE_TO_INSUFFICIENT_FUNDS` → show a helpful payment-method tip instead of a generic error.
- Attach obfuscated account IDs: `BillingFlowParams.setObfuscatedAccountId(hashedUserId)` so backend fraud checks can tie purchase tokens to accounts without storing raw PII.
- **C16:** the `subResponseCode` strings as printed (`PAYMENT_DECLINED_DUE_TO_INSUFFICIENT_FUNDS`, `USER_INELIGIBLE`) were NOT verified against Google's docs in this pass — plausible, verify before copying into error-mapping code.

## §4. Pack 3 — Offline Entitlements & Flavors (1 pp)

- Dual commercial flavors (free + pro) + one clean `EntitlementRepository` boundary. The book's Gradle shape:

```kotlin
flavorDimensions += "tier"
productFlavors {
    create("free") {
        dimension = "tier"
        buildConfigField("boolean", "IS_PRO_FLAVOR", "false")
    }
    create("pro") {
        dimension = "tier"
        applicationIdSuffix = ".pro"
        buildConfigField("boolean", "IS_PRO_FLAVOR", "true")
    }
}
```

- UI checks ONE reactive Flow — never scatter flavor/billing checks across Composables:

```kotlin
interface EntitlementRepository {
    val tier: StateFlow<AppTier> // FREE | PRO_FLAVOR | PRO_PURCHASED | PRO_GRACE_OFFLINE
    suspend fun refreshFromPlayIfOnline()
}
```

- Offline-first caching: Play Store caches purchases locally for days but can expire on cold boot → cache a signed entitlement (token + timestamp + Keystore HMAC) in DataStore. Refund/revocation reconciles silently on the next online `queryPurchasesAsync()`; downgrade gracefully. Paid Pro flavor returns `PRO_FLAVOR` immediately with zero `BillingClient` needed in the Pro APK. Transient `NETWORK_ERROR` / `SERVICE_UNAVAILABLE` → keep the last verified cached entitlement active; NEVER wipe Pro on network error.
- **Never store boolean `isPro=true` in plain prefs:** store a small JSON record (`sku`, `verifiedAtEpochMs`, signature) authenticated with an Android Keystore HMAC key so casual XML edits can't flip Pro on.
- Keep Pro feature gates declarative: a `ProFeature` enum (`OFFLINE_DEM`, `MESH_SYNC`, `UNLIMITED_EXPORT`, …) with `entitlements.canUse(feature)` so paywall logic stays centralized and unit-testable.
- **Glenn fit — this pack describes HuntingDog's existing shape and its missing half (C9).** HuntingDog already has `flavorDimensions "edition"` with `free` + `pro` (`applicationIdSuffix = ".pro"`, `app/build.gradle.kts:27–37`) and an `EntitlementContract.kt` with `EntitlementTier` (`FREE | PRO_TRIAL | PRO_UNLOCKED | LIFETIME_PRO`), a 7-value `ProFeature` enum, `EntitlementSnapshot.hasAccess()`, and an `EntitlementRepository` interface — but NO class implements the interface, no Keystore HMAC cache exists, and the Settings screen itself says "trial activation and checkout unavailable". The book's Pack 3 is the completion spec for HuntingDog, not a description of it.

## §5. Pack 4 — Subscriptions & RTDN (1 pp)

- PBL 9 `showInAppMessages()`: displays involuntary-churn payment recovery prompts (during Grace Period / Account Hold) and opt-in price-increase confirmations without leaving the app. `InAppMessageParams` with `InAppMessageCategoryId.TRANSACTIONAL`; on `SUBSCRIPTION_STATUS_UPDATED`, refresh entitlements.
- Lifecycle table (verified against Google's docs): Active → YES full access. Grace Period (renewal failed, Play retrying 3–30 days) → YES, keep Pro active + call `showInAppMessages()`. Account Hold (grace expired, payment still failing, up to 30 days) → NO, block Pro, preserve user data, prompt fix. Paused / Expired → NO, keep local user files readable/exportable.
- Backend RTDN: Cloud Pub/Sub delivers the webhook; **never trust the notification alone** — call Google Play Developer API `purchases.subscriptionsv2.get` with the purchase token as the source of truth.
- **Never trap user-created data on expiry:** if a Pro subscription lapses, always allow the user to view and export their own offline files/memoirs/tracks; gate only Pro creation or sync capabilities. This rule is directly relevant to MemoirForge (voice journals) and LexiForge (lexicon) — neither has billing today, but the rule should ride along with any future billing work there.
- **Structural gap (C13): Pack 4's backend half has no home anywhere.** RTDN needs Cloud Pub/Sub + a server + `subscriptionsv2.get`. No repo has a backend. Until one exists, subscriptions can only be verified client-side (weak) or not at all.

## §6. Pack 5 — Play Integrity API (1 pp)

- Prefer **Standard** requests over Classic: warm up `StandardIntegrityTokenProvider` once on cold start, bind sensitive server actions via a SHA-256 `requestHash`, decrypt verdicts strictly on the backend.

```kotlin
// Play Integrity Standard API (low latency, auto replay protection, minSdk 23+)
val manager = IntegrityManagerFactory.createStandard(appContext)
var tokenProvider: StandardIntegrityTokenProvider? = null

// 1. Warm up ONCE on cold start (max 5 prepares/min per app instance)
manager.prepareIntegrityToken(
    PrepareIntegrityTokenRequest.builder()
        .setCloudProjectNumber(CLOUD_PROJECT_NUM).build()
).addOnSuccessListener { tokenProvider = it }

// 2. Request verdict bound to SHA-256 requestHash (<=500 bytes); decode ONLY on backend
val req = StandardIntegrityTokenRequest.builder()
    .setRequestHash(sha256Hex(payload)).build()
tokenProvider?.request(req)?.addOnSuccessListener { sendTokenToServer(it.token()) }
```

- Verdicts: `appRecognitionVerdict = PLAY_RECOGNIZED` (binary & signing cert match Play Console upload); `deviceRecognitionVerdict = MEETS_DEVICE_INTEGRITY` (certified device; use only for banking/high-risk — `MEETS_STRONG_INTEGRITY` is the stricter tier); `appLicensingVerdict = LICENSED` (installed/bought legitimately from Play).
- **Verified correct (Google docs, 5 Dec 2026):** "max 5 prepares/min per app instance" — exact Google wording ("each app instance can only prepare the integrity token up to 5 times per minute"). "Default quota 10,000 req/day across installs" — correct (raise via Play Console). `requestHash <= 500 bytes` — correct. `minSdk 23+` — correct (integrity library 1.4.0+).
- **Offline-first compatibility rule (the book's own, and correct):** Play Integrity requires Google Play Services + network to issue a fresh token. Gate only online cloud/API calls — never block core offline functionality when a device has no signal.
- **Never decrypt integrity tokens on device:** always send the encrypted token to the backend, call `playintegrity.googleapis.com/v1/{pkg}:decodeIntegrityToken`, assert `requestHash` matches the request payload.
- **C13 applies here too:** the server-decode half has no home — no repo has a backend. Play Integrity can only be adopted as client-side gating (weak, and the book itself says not to enforce hard blocks without telemetry first: "Log telemetry first before enforcing hard blocks").

## §7. Pack 6 — App Signing & AAB Hygiene (1 pp)

- Play App Signing is mandatory for new Play apps: Google holds the permanent App Signing Key; you sign AABs with a replaceable Upload Key. If an upload key is ever lost, Play Console can reset it without losing users.
- Copy-ready commands (as printed):

```bash
# 1. Generate 4096-bit RSA upload keystore (store OUTSIDE Git; back up offline!)
keytool -genkeypair -v -keystore upload-key.jks -alias upload-key \
    -keyalg RSA -keysize 4096 -validity 10000

# 2. Verify signed release APK/AAB & test universal APKs via bundletool
apksigner verify --verbose --print-certs app-release.apk
bundletool build-apks --bundle=app-release.aab --output=app.apks \
    --ks=upload-key.jks --ks-key-alias=upload
bundletool install-apks --apks=app.apks
```

- Signing & keystore rules: `upload-key.jks` → encrypted offline backup + GitHub Actions base64 secret; NEVER commit any `.jks` / `.keystore` to Git. Keystore passwords → `local.properties` (gitignored) or CI secrets; fail the release Gradle task if signing env vars are missing. Upload `.aab` to Play; distribute `.apk` for sideload QA; test split APKs via bundletool to catch missing ABI/res splits. SHA-256 cert fingerprint → Play Console → App Integrity → App Signing; register the **Play App Signing SHA-256 (not the upload key)** for OAuth/Maps.
- Separate Debug & Release application IDs: `applicationIdSuffix = ".debug"` on the debug buildType so a dev build installs side-by-side with the Play production build. **C14: unadopted everywhere — zero `.debug` suffix hits in any repo.**
- VersionCode must monotonically increase; never reuse one across tracks. Derive deterministically (e.g. `major*10000 + minor*100 + patch`, or CI run number) so Play Console never rejects an upload. **C10: versionCode is 1 everywhere** — LexiForge `versionCode = 1`, IndiOSINT `versionCode 1`, Atlas default `1` (env override only), HuntingDog `versionCode = 1`, Tagger default `"1"` from `localProperties`. Pack 6's derivation rule is unadopted everywhere; the first real Play upload from any repo needs a real versionCode scheme first.
- **Repo signing state (verified 5 Dec):** Tagger has an env-gated release `signingConfigs` block (`android/app/build.gradle:130–136`, `releaseSigningReady` gate; release falls back to null signingConfig — and per Tagger AGENTS.md, "Release signing falls back to the DEBUG keystore unless SOVEREIGN_KEYSTORE is set, so a release APK is NOT Play-ready"). IndiOSINT has an env-gated release signingConfig (`android/app/build.gradle:275–281`, `hasReleaseSigningConfig` gate) plus the Phase 12.1b cert-fingerprint gate. Atlas has an env-gated release signingConfig (`apps/atlas-android/app/build.gradle:66–72`, `hasReleaseSigning` gate) with a fail-closed comment (lines 104–105). Vision's release uses the **debug** signingConfig (`app/android/app/build.gradle.kts:45`) — no release signing config at all. LexiForge has **no signingConfig anywhere**. HuntingDog has **no signingConfig and no buildTypes block at all** (C8) — release builds are debug-signed by default. **No keystore file exists in any repo** (all configs are env-gated); the upload-key generation itself (D2) is still an open decision.

## §8. Pack 7 — R8, Symbols & 16 KB / API 36 Compliance (2 pp)

- **The two hard deadlines (both verified against Google's docs, 5 Dec 2026):**
  - **Aug 31, 2026 — API 36 target (already live).** All new Play apps and updates must target Android 16 (API 36). LexiForge, IndiOSINT and Atlas are still at `targetSdk 35` — **they are already blocked from Play updates until they move to 36**, not "at risk of" being blocked. HuntingDog is already at `targetSdk 36` (`compileSdk 37`). Tagger/Vision targetSdk is Flutter-managed (verify per Flutter version).
  - **Feb 1, 2027 — 16 KB ELF.** Play blocks API 35+ updates whose native `.so` libraries are not 16 KB page-size aligned. **Verified verbatim against Google's official page-size guide:** "Starting February 1, 2027, if your app updates don't support 16 KB memory page sizes, you won't be able to release these updates." Scope: apps targeting API 35+ on 64-bit devices **with native code**. Pure Java/Kotlin apps are compatible by default. **Caveat (C5): Google has moved this date before** — the May 2025 announcement said Nov 1, 2025; the current guide says Feb 1, 2027. Re-check Play Console before release; do not treat the date as fixed.
- Release config as printed:

```kotlin
// app/build.gradle.kts — API 36 target + 16 KB ELF
android {
    compileSdk = 36
    defaultConfig { targetSdk = 36 }
    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk { debugSymbolLevel = "FULL" } // auto-bundles native symbols into AAB
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}
// CMakeLists.txt (NDK < r28):
target_link_options(mylib PRIVATE "-Wl,-z,max-page-size=16384")
// CI Gate:
 // readelf -l lib/*.so | grep LOAD -> verify Align == 0x4000 (16384)
```

- **AGP 8.5.1+ floor — verified correct** (Google's guide: update to AGP 8.5.1+ and NDK r28+, and with 16 KB-compatible prebuilt deps the app is compatible by default). Atlas AGP 8.13.2 ✓, Tagger AGP 9.0.1 ✓, HuntingDog AGP 9.1.1 ✓. LexiForge/IndiOSINT AGP versions were not read in this pass — check item, not a claim.
- R8 keep rules: `@Keep` on JNI callback classes & `@Serializable` models — otherwise `NoSuchMethodError` or blank JSON **only in minified release builds**. Crash deobfuscation: upload `mapping.txt` + `debugSymbolLevel = "FULL"` or Play Console crash stacks show raw hex.
- **Always smoke-test the minified release APK:** never assume passing debug tests means release works. Install `assembleRelease` (`isMinifyEnabled = true`) on a real phone and exercise JSON parsing, JNI, Room, and Billing.
- **Check third-party AAR native libraries too:** your own C++ may be 16 KB aligned while an older SQLCipher, llama.cpp, or FFmpeg AAR ships 4 KB-aligned `.so` files. Always inspect the final AAB with `readelf -l` in CI. **Live instances:** Recovery already handles this in-repo — forced pins for ML Kit / CameraX artifacts whose bundled `.so` files are 16 KB-aligned (`android/app/build.gradle.kts:161–175`: `barcode-scanning:17.3.0`, `play-services-mlkit-barcode-scanning:18.3.1`, `camera-core/camera2/lifecycle:1.4.2`; the comment names the 4 KB offenders `libbarhopper_v3.so` and `libimage_processing_util_jni.so`). Tagger's live 16 KB case is the FFmpegKit prebuilt AARs (per the Gradle book). HuntingDog ships SQLCipher native libs (Room/SQLCipher vault) — the AAR half of its 16 KB story is unverified.
- **Repo 16 KB state (verified 5 Dec):** LexiForge NDK r27, zero hardening flags, no max-page-size flag, no `isShrinkResources`, no `debugSymbolLevel`, no signingConfig (K1 live — this book is the K1/K2 fix shape). IndiOSINT **HAS** the flag (`android/app/src/main/cpp/CMakeLists.txt:54`, `"-Wl,-z,max-page-size=16384"`) and **HAS** `shrinkResources true` (C6, C7) — but has no readelf gate. No `debugSymbolLevel` anywhere in any repo. No `isShrinkResources` in any Kotlin repo (IndiOSINT's Groovy `shrinkResources true` is the only instance).

## §9. Pack 8 — Tracks, Vitals & Auto Backup (1 pp)

- **Auto Backup has a strict 25 MB cloud quota.** If the app stores GGUF models, MBTiles maps, or large audio caches under `filesDir` without explicit exclusions, backup/restore fails silently or bloats user storage. The book's shape: put downloadable GGUF models and MBTiles packs inside `context.noBackupFilesDir` **in addition to** declaring `data_extraction_rules.xml` (API 31+) and `backup_rules.xml` (API ≤ 30).
- **Repo backup state (verified 5 Dec) — C12:** `allowBackup="false"` in Tagger (`AndroidManifest.xml:30`), LexiForge (`:11`), IndiOSINT (`:51`), HuntingDog (`:25`, plus `fullBackupContent="false"` `:26`) — **Pack 8's backup-exclusion advice is MOOT for four repos because backup is off entirely.** The rules files still exist as defense-in-depth (Tagger excludes credentials + `FlutterSharedPreferences.xml` + `cookies.txt`; HuntingDog excludes **everything** — all five domains `.` — i.e. zero backup at all, a product decision that sidesteps the 25 MB quota entirely). **Atlas is the exception:** no `allowBackup` attribute (defaults true) with rules excluding ONLY `atlas_chat_outbox.xml` — `offline_packs` is NOT excluded, so Auto Backup chokes on packs exactly as Pack 8 warns (the Geo book's G2 evidence, restated). **Vision is the other exception:** its main manifest declares no `allowBackup`/`dataExtractionRules` at all (verified by grep — zero hits), so Auto Backup defaults on with no exclusions.
- Release ladder: Internal track (up to 100 testers; live in minutes, no full review) = default target for CI smoke builds & Play Billing tests. Closed Testing — **personal dev accounts: 12 opted-in testers for 14 days, required once before first Production access unlock** (C15: correct, but ONLY for personal accounts — Glenn's Play account type is unverified; if it's an organization account the rule doesn't apply). Staged rollout 5% → 20% → 50% → 100% over 3–5 days; halt immediately if crash rate spikes at 5%.
- Android Vitals bad-behavior thresholds: user-perceived crash **< 1.09%**, ANR **< 0.47%** — exceeding them demotes Play Store discovery. (Verified against Google's docs; these are the published bad-behavior thresholds.)
- Data Safety Form must match every SDK's actual network/device collection; audit third-party SDKs; declare "No data collected" only if 100% offline. (Atlas/HuntingDog are offline-first but ship MapLibre/SQLCipher — the form still needs care.)
- Every Play app needs a hosted privacy policy URL, accurate content rating, target audience declaration, and foreground-service permission justification videos if using location/mic FGS. (Atlas declares location + connectedDevice FGS; LexiForge declares RECORD_AUDIO; HuntingDog declares location FGS — all three need the justification video on first Play submission.)

## §10. Pack 9 — Billing QA & Release CI (1 pp)

- License Testers (Play Console → Settings → License Testing emails): free test cards (Always approves / Always declines / Slow). Fast sub renewals: a monthly sub renews every 5 minutes, up to 6× — verify renewal, grace period, cancellation & expiry fast. Play Billing Lab (official Google app): simulate country/currency overrides & response codes.
- Pre-release verification matrix: JVM unit tests (Fake `EntitlementRepository` + coroutine test → paywall UI, Pro gates, offline grace & downgrade flows); License Testers; fast sub renewals; Play Billing Lab.
- Test the 3-day unacknowledged refund case: on an Internal build, verify that killing the app right after Play confirms payment still acknowledges and grants Pro on the very next cold launch via `queryPurchasesAsync()`.
- Emit a SHA-256 release manifest: record versionCode, git commit SHA, AAB SHA-256, and 16 KB gate output as a workflow summary on every release tag — an immutable audit trail.
- **The CI gate as printed — C4 (broken three ways, do not copy verbatim):**

```yaml
# .github/workflows/release-gate.yml — Deterministic signed AAB + 16 KB ELF gate
- name: Build Signed Release AAB
  run: ./gradlew :app:bundleProRelease :app:testProReleaseUnitTest
- name: Verify 16 KB Page-Size Alignment on All Native .so Libraries
  run: |
    python3 - << 'EOF'
    import subprocess, zipfile
    with zipfile.ZipFile("app/build/outputs/bundle/proRelease/app-pro-release.aab") as z:
        for name in [n for n in z.namelist() if n.endswith(".so") and "arm64-v8a" in n]:
            data = z.read(name); open("/tmp/check.so", "wb").write(data)
            out = subprocess.check_output(["readelf", "-l", "/tmp/check.so"], text=True)
            assert "0x4000" in out or "0x10000" in out, f"Not 16 KB aligned: {name}"
    print("ALL ARM64 .SO LIBRARIES PASSED 16 KB ALIGNMENT GATE")
    EOF
```

  - **(a) The "workflow" is a fragment, not a workflow:** two bare `- name:` steps with no `on:`, no `jobs:`, no `runs-on:`, no checkout step, no JDK/Android setup, no secrets wiring. It cannot run as printed.
  - **(b) The Python assertion is a substring check on the whole `readelf -l` output:** if ANY `LOAD` segment has Align `0x4000`, the gate passes — even if another `LOAD` in the same `.so` is `0x1000`. A correct gate parses **every** `PT_LOAD` segment's `p_align`. (The `0x10000` half is fine — 64 KB is a multiple of 16 KB.)
  - **(c) `./gradlew :app:bundleProRelease` only exists in HuntingDog** (the only `pro` flavor). Every other repo needs `bundleRelease`. The command is flavor-specific, not universal.
  - Also: no SHA pins, no `paths:`, no `concurrency:` — the same three gaps as every other book's CI template. The gate only checks `arm64-v8a` `.so` files — acceptable for Glenn's 64-bit-only apps, but unstated.
  - **The corrected gate shape** (for the notes, not the book): unzip the AAB; for each `.so`, run `readelf -l`, parse every `PT_LOAD` line, assert every `p_align` is `0x4000` or a multiple of it; fail the job otherwise. Wire it into the real `release.yml` (D3/D12), not as a standalone fragment.

## §11. Pack 10 — Gallery, Decoder & Index (3 pp)

- 4 blueprints (A–D, see §1), 22-row decoder (count verified — every row maps to an exact API/rule in Packs 1–9; no Graphics-book-style regression, and no dropped rows because there is no 4-pack to regress from), 3 prompt templates (§1), Top 8 Golden Rules (§1).
- Decoder rows worth naming because they are the lookup table for the whole book: `billing-ktx:9.1.0` (minSdk 23) · `enableAutoServiceReconnection()` · `queryProductDetails(params)` · `acknowledgePurchase(token)` · `PurchaseState.PENDING` · `queryPurchasesAsync()` on boot & resume · `BillingResult.subResponseCode` · Keystore HMAC cached `EntitlementRepository` · free/pro `applicationIdSuffix` flavors · `showInAppMessages(TRANSACTIONAL)` · Grace Period (block only in Account Hold) · `subscriptionsv2.get` via RTDN Pub/Sub · `StandardIntegrityTokenProvider` + `requestHash` · Upload Key + Play App Signing, 4096-bit · `bundletool build-apks --connected-device` · `targetSdk = 36` (live Aug 31, 2026) · `-Wl,-z,max-page-size=16384` (`0x4000`) · `mapping.txt` + `debugSymbolLevel="FULL"` · `noBackupFilesDir` + `data_extraction_rules.xml` · Vitals crash < 1.09% / ANR < 0.47% · License Testers + Billing Lab (5-min renewals) · CI `readelf -l` gate on AAB `.so` files.

## §12. Corrections — verified in code or live (5 Dec 2026)

- **C1 — HuntingDog ships billing-ktx:7.1.1 as a DEAD dependency.** `app/build.gradle.kts:87`: `"freeImplementation"("com.android.billingclient:billing-ktx:7.1.1")`. Zero `BillingClient` construction anywhere in the app — the only "billing" hit in all of `app/src/main` is a Settings string (`HuntingDogApp.kt:223`): "Free edition • trial activation and checkout unavailable" / "Pro edition • no billing SDK". PBL 7.1.1's Play deadline passed Aug 31, 2026 (extension to Nov 1, 2026, also passed) — a 7.x build cannot be uploaded now. When checkout IS built, it must target 9.1.0, not 7.1.1. The dependency is dead weight until then (D1).
- **C2 — Pack 1's SkuDetails sentence is imprecise.** The book says "PBL 8 retired the legacy SkuDetails APIs". Reality (Google's release notes, verified): PBL **8.0.0** removed the **methods** (`querySkuDetailsAsync`, `queryPurchaseHistoryAsync`, the parameterless `enablePendingPurchases()`); PBL **9.0.0** (2026-05-19) deleted the **types** (`SkuDetails`, `SkuDetailsParams`, `BillingClient.SkuType`, `SkuDetailsResponseListener`, `QueryPurchaseHistoryParams`, `setSkuDetails()`). The book's sentence collapses two releases into one. "No-arg ProductDetails" is garbled phrasing (it means the parameterless `enablePendingPurchases()`). The pin itself (`billing-ktx:9.1.0`, 2026-06-18) is verified real and current.
- **C3 — The book never states the billing-ktx Kotlin floor (2.2+).** Verified floors: LexiForge Kotlin **2.0.21** (`android/build.gradle.kts:3–4`), Atlas **2.1.0** (AGENTS.md), IndiOSINT **2.1.0** (`android/build.gradle:9–13`) — all BELOW the 2.2 floor. HuntingDog **2.2.10** ✓ and Tagger KGP **2.3.20** ✓ meet it. Adopting `billing-ktx` 9.1.0 forces a Kotlin bump in three repos (D6). (The plain `billing` artifact has no Kotlin floor — an escape hatch if the bump stalls.)
- **C4 — Pack 9's CI gate is broken three ways** (fragment, substring assertion, `bundleProRelease` flavor-specificity) — see §10. Do not copy verbatim. The corrected shape is in §10.
- **C5 — Feb 1, 2027 16 KB date VERIFIED, with a warning.** Google's official page-size guide (checked 5 Dec 2026): "Starting February 1, 2027, if your app updates don't support 16 KB memory page sizes, you won't be able to release these updates." But Google has moved this date before — the May 2025 announcement said Nov 1, 2025. Re-check Play Console before release.
- **C6 — IndiOSINT HAS the 16 KB flag.** `android/app/src/main/cpp/CMakeLists.txt:54`: `"-Wl,-z,max-page-size=16384"`. The standing record ("only LexiForge lacks it") needs the correction: IndiOSINT's own native lib gets the flag. What remains for IndiOSINT is its prebuilt deps + the readelf gate (no gate exists anywhere).
- **C7 — IndiOSINT HAS `shrinkResources true`.** `android/app/build.gradle`, release block: `minifyEnabled true`, `shrinkResources true`, `proguardFiles …` — the ONLY repo with resource shrinking on. The earlier "no `isShrinkResources`" record was a Groovy/Kotlin spelling miss (`shrinkResources true` vs `isShrinkResources = true`).
- **C8 — HuntingDog has NO signingConfig and NO buildTypes block at all.** `grep -c signingConfig app/build.gradle.kts` = 0; no `buildTypes` block exists. Release builds are debug-signed by default. Pack 6's upload-key flow is the fix shape (D2).
- **C9 — Pack 3's EntitlementRepository is HALF-BUILT in HuntingDog.** The contract exists (`app/src/main/java/com/huntingdog/core/entitlement/EntitlementContract.kt:37`): `EntitlementTier` (`FREE | PRO_TRIAL | PRO_UNLOCKED | LIFETIME_PRO`), a 7-value `ProFeature` enum (`UNLIMITED_OFFLINE_REGIONS`, `LIDAR_AND_BATHYMETRY`, `COMMERCIAL_PARCEL_LINES`, `HOUND_AI_AND_VOICE_ORB`, `SOVEREIGN_MANTLE_MESH_SYNC`, `DJI_DRONE_RECON`, `UNLIMITED_ENCRYPTED_MEDIA`), `EntitlementSnapshot.hasAccess()`, and the `EntitlementRepository` interface (`snapshot: StateFlow<EntitlementSnapshot>`, `startProTrialIfEligible()`, `refreshEntitlements()`). But **no class implements the interface** (zero implementation hits repo-wide), no Keystore HMAC cache exists, no `refreshFromPlayIfOnline`, and consumers use the snapshot directly (`HoundToolRouter.kt:25,31` takes `() -> EntitlementSnapshot` and gates `HOUND_AI_AND_VOICE_ORB`). The book's Pack 3 is the completion spec (D7), not a description.
- **C10 — versionCode is 1 everywhere.** LexiForge `versionCode = 1`, IndiOSINT `versionCode 1`, Atlas default `1` (env override only), HuntingDog `versionCode = 1`, Tagger default `"1"` from `localProperties`. Pack 6's deterministic-derivation rule is unadopted everywhere (D4).
- **C11 — No release.yml in any repo's own workflows; no bundleRelease in any CI.** The only `release.yml` hit anywhere is vendored llama.cpp's own (`indiosint/android/app/src/main/cpp/vendor/llama.cpp/.github/workflows/release.yml`) — not Glenn's. Atlas issue **#10 (release job/signed APK)** is open — Pack 9's `release.yml` is its direct answer (D3).
- **C12 — Backup: four repos have it OFF, two don't (see §9).** `allowBackup="false"` in Tagger, LexiForge, IndiOSINT, HuntingDog — Pack 8's exclusion advice is moot there. Atlas (no `allowBackup`, only `atlas_chat_outbox.xml` excluded — `offline_packs` NOT excluded) and Vision (no backup attributes at all) are the two live Pack 8 cases (D8).
- **C13 — Pack 4 (RTDN) and Pack 5 (Integrity server-decode) have no backend to run on.** No repo has a server. Both packs' backend halves are unimplementable until one exists (D9/D10). Client-side-only enforcement is the weak fallback, and the book itself says to log telemetry before enforcing hard blocks.
- **C14 — Pack 6's `.debug` suffix advice is unadopted everywhere** (zero hits). The only `applicationIdSuffix` in the set is Atlas's `".enterprise"` (distribution axis, not free/pro).
- **C15 — Pack 8's "12 testers / 14 days" rule is personal-accounts-only.** Correct as printed, but Glenn's Play account type is unverified — if it's an organization account the rule doesn't apply. Verify before planning a closed test around it.
- **C16 — Pack 2's `subResponseCode` strings are UNVERIFIED** (`PAYMENT_DECLINED_DUE_TO_INSUFFICIENT_FUNDS`, `USER_INELIGIBLE`). Plausible, but verify against Google's docs before copying into error-mapping code.
- **C17 — Pack 7's AGP 8.5.1+ floor is verified correct** (Google's guide). Atlas 8.13.2 ✓, Tagger 9.0.1 ✓, HuntingDog 9.1.1 ✓. LexiForge/IndiOSINT AGP versions were not read in this pass — check item, not a claim.
- **C18 — Pack 4's "Never Trap User-Created Data on Expiry" rides along to MemoirForge.** MemoirForge has no billing surface and no placement (empty repo), but its voice journals are exactly the user-created data the rule protects. Any future billing work there inherits the rule.
- **C19 — The API 36 gate is ALREADY live, not upcoming.** Aug 31, 2026 has passed. LexiForge, IndiOSINT and Atlas at `targetSdk 35` are already blocked from Play updates until they move to 36 (D5). HuntingDog is already at `targetSdk 36` (`compileSdk 37`). Tagger/Vision targetSdk is Flutter-managed — verify per Flutter version.
- **C20 — Recovery already handles Pack 7 §2 in-repo.** Forced pins for ML Kit / CameraX artifacts whose bundled `.so` files are 16 KB-aligned (`android/app/build.gradle.kts:161–175`), with a comment naming the 4 KB offenders (`libbarhopper_v3.so`, `libimage_processing_util_jni.so`). The Pack 7 AAR-check row is already the house pattern there.
- **Verified correct, no correction needed:** PBL 9.1.0 pin + date (2026-06-18); minSdk 23 (since 8.1.0); compileSdk 35 requirement (androidx.core 1.15.0); `enableAutoServiceReconnection` exists (8.0.0, not 9.1 — attribution only); 3-day ack rule; Grace Period 3–30 days; Account Hold up to 30 days; Integrity 5/min prepare + 10,000/day quota + `requestHash ≤ 500 bytes`; Vitals 1.09%/0.47%; closed-test 12/14 rule (personal accounts); 5-min sub renewals (up to 6×); 4096-bit RSA upload key; `bundletool build-apks --connected-device`; Pack 10 decoder 22 rows (count verified); "14 Pages Total" (matches pdfinfo).

## §13. Repo readiness matrix — verified 5 Dec 2026

| Repo | targetSdk / compileSdk | minSdk | NDK / native | R8 / shrink / symbols | Signing | versionCode | Billing today | Backup |
|---|---|---|---|---|---|---|---|---|
| LexiForge | 35 / 35 | 26 | r27, no flag, llama.cpp JNI | minify ✓, shrink ✗, symbols ✗ | none | 1 | none | OFF (`allowBackup=false`) |
| IndiOSINT | 35 / 35 | 30 | r27, flag ✓ (`CMakeLists.txt:54`), llama.cpp + security_core | minify ✓, shrink ✓, symbols ✗ | env-gated release | 1 | none | OFF (`allowBackup=false`) |
| Atlas | 35 / 35 | 30 | MapLibre 13.3.1 (prebuilt .so) | release block, no shrink/symbols read | env-gated release, fail-closed | 1 (env override) | none | ON, only outbox excluded |
| HuntingDog | 36 / 37 | 26 | SQLCipher .so (AAR half unverified) | no buildTypes block at all | none (debug-signed) | 1 | billing-ktx:7.1.1 DEAD dep (C1) | OFF (all excluded) |
| Tagger | Flutter-mgd / 36 | 26 | Flutter-mgd, FFmpegKit AARs | minify ✓, shrink OFF deliberately | env-gated, falls back to debug keystore | default "1" | none | OFF (`allowBackup=false`) |
| Vision | Flutter-mgd / 37 | 26 | Flutter-mgd | release = debug signingConfig | debug signing only | Flutter default | none | ON, no rules at all |
| Recovery | Flutter-mgd | Flutter-mgd | Flutter-mgd; 16 KB AAR pins ✓ (C20) | Flutter-mgd | n/a (not verified) | Flutter default | none | OFF (`allowBackup=false`) |
| TCS | n/a (Windows) | n/a | n/a | n/a | n/a (Windows signing) | CMake 0.1.0 vs v2.3.0 tag | n/a | n/a |

- **Kotlin floors for billing-ktx 9.1.0 (needs 2.2+):** LexiForge 2.0.21 ✗, Atlas 2.1.0 ✗, IndiOSINT 2.1.0 ✗, HuntingDog 2.2.10 ✓, Tagger KGP 2.3.20 ✓.
- **AGP:** Atlas 8.13.2 ✓, Tagger 9.0.1 ✓, HuntingDog 9.1.1 ✓ (all clear the 8.5.1 floor). LexiForge/IndiOSINT AGP unread in this pass.
- **No release.yml in any repo's own workflows; no `bundleRelease` in any CI; no `debugSymbolLevel` anywhere; no upload keystore in any repo.**

## §14. Decisions for Glenn (D1–D12)

- **D1 — HuntingDog billing: delete or build?** → Glenn: `billing-ktx:7.1.1` is a dead dependency on a past-deadline version (C1). Delete it now, or build checkout on 9.1.0 — and if build, one-time lifetime Pro (Pack 1) or subscription (Pack 4)? The tiers already include `PRO_TRIAL` + `LIFETIME_PRO`, which points at one-time, but the trial flow has no checkout behind it today.
- **D2 — Signing route (still open from Windows D1 / Gradle D6 / Git D2).** → Glenn: generate a 4096-bit RSA upload key + CI base64 secret (Pack 6 as printed), or Azure Trusted Signing (~$10/mo), or SignPath (free for OSS — all these repos are public)? No keystore exists in any repo; nothing can ship to Play until this is decided. Note: Atlas's distribution hold (#16 Meshtastic licensing, #9) needs explicit operator action separately — signing does not clear it.
- **D3 — release.yml adoption order.** → Glenn: Atlas #10 first (open issue, direct answer), or LexiForge K2, or HuntingDog (the only repo with billing + flavors)? Workflow-file changes are token-blocked for this VM — draft-from-here, Glenn applies. Pack 9's fragment needs the §10 fixes first (D12).
- **D4 — versionCode scheme.** → Glenn: adopt Pack 6's deterministic derivation (`major*10000 + minor*100 + patch`, or CI run number) before any first Play upload — every repo sits at versionCode 1 (C10). Atlas's env override is the only mechanism today.
- **D5 — targetSdk 36 for LexiForge / IndiOSINT / Atlas.** → Glenn: the Aug 31, 2026 gate is already live (C19) — these three cannot ship Play updates until they move to 36. This is the most urgent dated item in the book after the 16 KB deadline itself.
- **D6 — Kotlin bump to 2.2+ (LexiForge 2.0.21, Atlas 2.1.0, IndiOSINT 2.1.0).** → Glenn: required for `billing-ktx` 9.1.0 (C3); also general hygiene. HuntingDog (2.2.10) and Tagger (2.3.20) already clear it.
- **D7 — HuntingDog EntitlementRepository completion.** → Glenn: implement the interface + Keystore HMAC cache + trial/checkout (Pack 3 as written), or leave it contract-only? The `ProFeature` enum and `EntitlementSnapshot` are already live in `HoundToolRouter`; the missing half is the repository itself (C9).
- **D8 — Backup: Atlas + Vision.** → Glenn: Atlas — exclude `offline_packs` (G2, restated) and decide `allowBackup` on/off; Vision — add `data_extraction_rules.xml` or set `allowBackup=false` (currently defaults on with zero exclusions). The other four repos are already OFF.
- **D9 — Play Integrity adoption.** → Glenn: client-side gating only (weak, telemetry-first per the book), or defer until a backend exists? The server-decode half has no home (C13).
- **D10 — RTDN / backend: build or stay client-only?** → Glenn: Pack 4's RTDN half needs Cloud Pub/Sub + a server. No repo has one. Build a server, or stay client-only and accept that subscription truth can't be verified server-side?
- **D11 — Monetization shape per app.** → Glenn: HuntingDog's tiers point at one-time lifetime Pro; does any other app monetize (LexiForge PRO gated to 8 GB+ devices per the Local AI audit — is that a Play product or a device gate?), or do the rest stay free? The book's Pack 1 vs Pack 4 choice is per-app, not global.
- **D12 — Pack 9 CI gate: fix then land.** → Glenn: adopt the §10 corrected gate shape (per-`PT_LOAD` parse, real workflow scaffolding, per-repo bundle task) — and in which repo first (D3 order)?

## §15. Placement plan (not executed — ingest and plan only)

PDF: `play_billing_release_complete_masterbook_4_eitb.pdf`, 1,387,868 bytes, 14 pp. Branch pattern `docs/handbooks-play-billing-release-10pack-2026-12-04` off `origin/main`, blob-verify at placement time.

| Repo | Action | Why |
|---|---|---|
| **HuntingDog** | **New draft PR** | Strongest fit: dead 7.1.1 dep (C1), free/pro flavors already built, EntitlementRepository half-built (C9), targetSdk 36 already met, no signingConfig at all (C8). Packs 1–3 + 6 + 7 are the direct tracks. No side chat — report in the main chat. |
| **LexiForge** | **New draft PR** | K1/K2 fix shape (Pack 7 + Pack 9 gate), Kotlin 2.0.21 floor (C3), no signingConfig, versionCode 1. Packs 6–9 are the direct tracks. |
| **IndiOSINT** | **New draft PR** | Flag exists (C6) + shrink on (C7) but no gate; Kotlin 2.1.0 floor (C3); env-gated signing already built; targetSdk 35 → 36 (D5). Packs 7 + 9 are the direct tracks. |
| **Atlas** | **New draft PR** | D1/D2 live (targetSdk 35, no minified release ever built, no 16 KB proof); issue #10 release job (C11); backup live (C12). Packs 6–9 are the direct tracks. No side chat — report in the main chat. |
| **Tagger** | **New draft PR** | Pack 7 FFmpegKit AAR check (live 16 KB case); release falls back to debug keystore (AGENTS.md); Kotlin floor met (2.3.20). Packs 6 + 7 are the direct tracks. |
| **Vision** | **New draft PR** | Pack 8 backup fully live (no rules at all, C12); release uses debug signingConfig; compileSdk 37. Packs 6 + 8 are the direct tracks. |
| **Recovery** | **New draft PR** | Light-medium fit: Pack 7 AAR pins already handled in-repo (C20 — the house pattern); Flutter-managed SDKs; backup OFF. Packs 7 + 9 are the adjacent tracks. `docs/` is gitignored at `.gitignore:194` — force-add with `git add -f`, noted in the PR body (as with PR #85/#98/#101/#102/#103). |
| **TCS** | Short load only | Windows, not Play. Adjacent only: signing + `release.yml` shape (Pack 6/9 as discipline, not as Play procedure); CMake version 0.1.0 vs v2.3.0 tag rides along. No PR. |
| Pathfinder God, vault | No placement, no load | No Android app; no Play surface. |
| MemoirForge | No placement, no load | Repo empty at last check. Pack 4's "Never Trap User-Created Data on Expiry" (C18) rides along when billing is built there. |

- **Audit lens:** re-point as an additional track on the existing audits, not a fresh full audit — fresh read-only tracks against current main, findings with concrete implementation-PR plans as drafts, Glenn sole merge authority. Sequencing notes per repo: LexiForge PF-1 + MC-1 are building on Glenn's call (draft PRs #36/#37 CI-green, unmerged — merge is Glenn's call); Tagger audit #3 NOT RECONCILED with W2-11 + W2-16 blocked on the execution-risk go-ahead; IndiOSINT reconciliation runs under Glenn's merge-and-prune authorization; Pathfinder PR-B #71 is open and RED and PR-C #58 is not attempted (do not touch either); Atlas audit NOT RECONCILED (3 blockers, 29 majors, 35 minors) with G1–G6 + first batch P1+P2+P4 awaiting Glenn; HuntingDog main has moved past 631fa79 (PR #5 WO-006 mesh merged as 55344b3).
- **Token-blocked reminder:** `release.yml` and any `.github/workflows/*` change cannot be pushed from this VM (token lacks workflow scope) — draft-from-here, Glenn applies (same as the Tagger M7 patch). The Pack 9 gate fix (D12) rides the same route.

## §16. What the book does NOT cover / remaining gaps

- **No Flutter billing path.** The book is Kotlin-native throughout. Tagger, Vision and Recovery are Flutter apps — the `in_app_purchase` / `in_app_purchase_android` plugin path (and its PBL version pinning — `in_app_purchase_android` 0.5.5 moves to PBL 9.1.0) is not in the book. Any Flutter billing work needs that mapping done separately.
- **No subscription pricing/tax/regional content.** The book covers mechanics (Base Plans, offers, grace, RTDN) but not price points, intro-offer strategy, or Play's payments policies (e.g. the 15%/30% service-fee tiers, alternative billing / Billing Choice beyond the 9.1.0 API mention).
- **No Play Console account setup.** No coverage of creating the Play developer account ($25 one-time), the app-creation flow, the closed-test 12-tester mechanics beyond the one row, or the Data Safety form walkthrough.
- **No server code.** RTDN and Integrity decode are described as "call this endpoint" with no server implementation (Kotlin/Spring, FastAPI, or otherwise). Glenn has no backend in any repo — the server half of Packs 4–5 is a build, not a config change.
- **The Kotlin 2.2 floor is unstated** (C3) — the book's single biggest omission for Glenn's repos.
- **Pack 9's gate is a fragment** (C4) — the book's only broken-as-printed artifact in this set; the corrected shape is in §10.
- **Still open after this book:** the signing decision (D2), the release.yml decision (D3), the backend question (D9/D10), the monetization shape per app (D11). The book answers the *how* for all four; the *whether/when* is Glenn's.
