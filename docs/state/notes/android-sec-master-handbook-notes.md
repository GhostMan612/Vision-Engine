# Android Security Hardening Master Handbook — Cheat-Sheet Notes (all 10 packs)

**Source:** `~/workspace/user/files/android_security_hardening_complete_masterbook_3_lky8.pdf`
(21 pages, A4, 1,598,953 bytes). **File order is Pack 10 first (pp. 1–3), then
Packs 1–3 (the original 4-pack pages, reproduced verbatim, 2 pp each), then
Packs 4–9 (2 pp each).** Footer page numbers confirm the order; the notes
below follow the logical order (Packs 1→10), not the file order.
**Absorbed:** 2026-12-04 (4-pack) / 2026-12-05 (10-pack expansion). Android
security hardening reference, 10 packs.
**Date/version:** **none printed** anywhere in the set. PDF metadata only:
Producer `pypdf`, PDF 1.4, no Title/Author/date/version, no creation date
recorded. Era anchors from content only: `EncryptedSharedPreferences`
deprecated in `security-crypto` 1.1+ (verified: deprecated at 1.1.0-alpha07,
April 2025; Google's recommended stack is now DataStore + Tink + Keystore),
`dataExtractionRules` (API 31+), APK Signature Scheme v2/v3,
`ConnectionSpec.MODERN_TLS` (TLS 1.2/1.3). No Kotlin, AGP, Tink, or
`targetSdk` version pins are printed anywhere.
**How to use:** handbook content first, then a `→ Glenn` line where it touches his
actual code. "Call it by name" = the exact term/call to use in code and in prompts
to coding agents.
**Layout note:** extraction is mostly clean. Worst spots: Pack 10 p. 1 four-layer
diagram (reconstructed, not verbatim), Pack 10's 20-row decoder table (split
across pp. 1–2), Pack 1 §2's Tink snippet (the `android-keystore://` URI wraps
mid-line), Pack 6 §1's regex literal (splits mid-character-class in extraction;
the joined form below is correct). No visual re-read was needed — all code below
is the cross-checked form. **Do NOT repeat the Kotlin Android notes** — this file covers
only what's new here (crypto, Keystore, network security config, obfuscation/CI
gates, OWASP MASVS-style checks, biometrics, SQLCipher, deep links, NDK, PKCE,
security CI) and cross-references the Kotlin notes where the two sets overlap
(R8/`@Keep`, `android:exported`, `FileProvider`, SAF).

## Changelog — 4-pack → 10-pack (5 Dec 2026)

- **Packs 1–3 UNCHANGED** (Secrets/Keystore/Crypto; Network/TLS/OkHttp/WebView;
  Manifest/IPC/Storage/R8 — reproduced verbatim, which is why this book is
  21 pp, not 9 + 12). All verified 4-pack facts below still hold, except the
  items marked SUPERSEDED in the corrections section.
- **Pack 4 NEW** — Biometrics, CryptoObject & StrongBox (Class 3 CryptoObject,
  TEE fallback, key attestation, Play Integrity). Closes the 4-pack's biggest
  stated gap: the 4-pack never mentioned `BiometricPrompt` at all.
- **Pack 5 NEW** — SQLCipher, Scoped Storage & Privacy (Room SQLCipher +
  Keystore, zeroize, FLAG_SECURE, EXTRA_IS_SENSITIVE, FileProvider). Closes
  the 4-pack's SQLCipher gap — and its zeroize snippet is the exact pattern
  behind IndiOSINT SEC-H3 (see the correction; do not paste it blindly).
- **Pack 6 NEW** — Deep Links, Intent Redirection, Tapjacking & Providers
  (App Links + assetlinks.json, nested-Intent guard, `setHideOverlayWindows`,
  `filterTouchesWhenObscured`, `SQLiteQueryBuilder.setStrict(true)`,
  StrandHogg/taskAffinity).
- **Pack 7 NEW** — NDK Memory Safety, JNI & ELF (Full RELRO, stack canary,
  `-D_FORTIFY_SOURCE=2`, 16 KB ELF alignment, JNI bounds cap, HWASan). First
  16 KB coverage in THIS set (the 4-pack never mentioned 16 KB) — it matches
  the Gradle book's NDK-r27-flag guidance.
- **Pack 8 NEW** — OAuth2 PKCE, Passkeys & Sessions (Credential Manager,
  Custom Tabs + PKCE S256, single-flight OkHttp Authenticator, token-storage
  risk matrix).
- **Pack 9 NEW** — Security Testing, R8 & SHA CI (OWASP MASVS self-audit,
  R8 log strip + mapping.txt archive, SHA-pinned CI gate with a portable
  Python manifest guard — "Zero mawk Traps", apksigner verify).
- **Pack 10 REVISED capstone** — Threat-Surface Gallery, Superset Decoder &
  Index (4 defense-in-depth layers, **20-row superset decoder: all 13
  original rows preserved + 7 new Packs 4–9 rows**, 2 new prompt templates,
  Top 8 Golden Rules retained). The 4-pack's Pack 4 (13-row decoder, 3
  templates, Top 8 rules) is subsumed, not replaced — its rows, templates,
  and rules are all preserved in Pack 10.

---

## Pack map

| Pack | Title | What's inside | Status vs 4-pack |
|---|---|---|---|
| 1 | Secrets, Android Keystore & Cryptography | Zero hardcoded secrets, TEE/StrongBox Keystore flow, Google Tink AES256-GCM + AAD, reversible-code fixes, SecureRandom tokens, constant-time HMAC verify | Unchanged |
| 2 | Network, TLS, Cleartext LAN & WebView Hardening | Strict `network_security_config.xml`, debug-vs-release split, OkHttp MODERN_TLS + dual SPKI pins + header redaction, WebView lockdown, deep-link allowlists | Unchanged |
| 3 | Manifest, IPC, Storage, R8 & Release Gates | `exported="false"`, `allowBackup="false"` + extraction rules, `FLAG_IMMUTABLE`, `FLAG_SECURE`, `FileProvider`, canonical-path ZIP-slip guard, R8 log stripping, `lintVitalRelease` + `apkanalyzer` CI gate | Unchanged |
| 4 | Biometrics, CryptoObject & StrongBox | Class 3 CryptoObject gate (never boolean-only), StrongBox→TEE fallback, `setInvalidatedByBiometricEnrollment`, key attestation, Play Integrity (server-verified) | **NEW** |
| 5 | SQLCipher, Scoped Storage & Privacy | Room SQLCipher + Keystore passphrase + `fill(0)` zeroize, FLAG_SECURE, EXTRA_IS_SENSITIVE clipboard, Tink StreamingAead temp exports, EXIF GPS strip, narrow FileProvider roots | **NEW** |
| 6 | Deep Links, Intent Redirection, Tapjacking & Providers | Verified App Links + assetlinks.json, never forward nested Intents, `setHideOverlayWindows(true)` + `filterTouchesWhenObscured`, `SQLiteQueryBuilder.setStrict(true)`, StrandHogg/taskAffinity | **NEW** |
| 7 | NDK Memory Safety, JNI & ELF | Full RELRO + NX + 16 KB ELF align, `-fstack-protector-strong`, `-D_FORTIFY_SOURCE=2`, `-Werror=format-security`, JNI null/bounds guard + 1 MB cap, HWASan/ASan/UBSan, readelf CI gate | **NEW** |
| 8 | OAuth2 PKCE, Passkeys & Sessions | Credential Manager passkeys, Custom Tabs + PKCE (S256) via AppAuth, access tokens in-memory only (5–15 min), Tink-encrypted rotating refresh tokens, single-flight OkHttp Authenticator | **NEW** |
| 9 | Security Testing, R8 & SHA CI | OWASP MASVS self-audit, R8 log strip + mapping.txt archive, SHA-pinned CI gate (portable Python manifest guard), `apksigner verify`, gitleaks + semgrep p/android, jadx, readelf | **NEW** |
| 10 | Threat-Surface Gallery, Superset Decoder & Master Index (capstone) | 4 defense-in-depth layers, 20-row superset SEC decoder (13 original + 7 new), 2 new prompt templates, Top 8 Golden Rules | **Revised** (was Pack 4) |

---

## Pack 1 — Secrets, Android Keystore & Cryptography

### 1.1 Zero-hardcoded-secrets & hardware Keystore flow

Anything compiled into an APK — `BuildConfig`, `strings.xml`, Kotlin constants,
C++ `.so` binaries — is public to `jadx` and `strings`. Keep long-lived secrets
on a **backend proxy** or derive/wrap local keys inside the device's hardware
Android Keystore. Never in the APK, never in Git.

```
1. Secret Input            2. Android Keystore           3. Google Tink             4. Local Storage
User Login / OAuth         TEE / StrongBox              AES256-GCM AEAD             DataStore / Room
Never in APK / Git         Non-Exportable KEK            Fresh Random IV            allowBackup=false
```

Master Key Encryption Keys (KEK) never leave TEE/StrongBox hardware; Tink wraps
data keys with AES256-GCM. The long-lived secret options, in the handbook's order:
backend proxy, OAuth PKCE, or user-entered BYOK keys encrypted at rest with Tink.

→ **Glenn — IndiOSINT first, Tagger second:** this is the exact rule behind
**SEC-H1** (hardcoded Wi-Fi Aware PSK shipped in the binary,
`transport/LocalAirwayTransport.kt:76` — a literal in source is the same bug no
matter how it is rotated; fix is per-session PSK derivation or deletion if the
transport is dead) and **SEC-H2** (hardcoded `Authorization: Bearer …` literal in
`service/SovereignNodeService.kt:5987–5988` — fix is a pairing-derived secret, not
a rotated literal). **Tagger SEC1 residual:** hardcoded `LEGACY_PHASE38_SECRET`
still ships in the APK to decrypt legacy SOV2 payloads — a live violation of this
section's rule 1 even though no code path still *writes* XOR. **Tagger SEC2
residual:** lazy token migration with no boot sweep — a never-read legacy
plaintext token persists indefinitely; the handbook's flow has no "migrate
lazily" step, it has a "wrap it now" step. LexiForge / Vision-Engine: general
posture — neither ships a paid API key as far as the notes record, but any future
key (lexicon CDN, map tiles) goes behind a proxy or BYOK, never `const val`.

### 1.2 Modern local encryption: Google Tink + Keystore

Replaces deprecated `EncryptedSharedPreferences` (`security-crypto` 1.1+).
Verified independently: `EncryptedSharedPreferences` was deprecated at
`1.1.0-alpha07` (April 2025) and Google's recommended stack is now DataStore +
Tink + Keystore — the handbook's claim checks out.

```kotlin
// Replaces deprecated EncryptedSharedPreferences (security-crypto 1.1+)
AeadConfig.register()
val keysetHandle = AndroidKeysetManager.Builder()
    .withSharedPref(context, "tink_keyset", "tink_prefs")
    .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
    .withMasterKeyUri("android-keystore://app_master_key") // TEE/StrongBox backed
    .build()
    .keysetHandle

val aead: Aead = keysetHandle.getPrimitive(Aead::class.java)
val aad = "user_session_v1".toByteArray() // binds ciphertext to this context
val ciphertext = aead.encrypt(secretToken.toByteArray(), aad)
val plaintext = String(aead.decrypt(ciphertext, aad))
```

Notes on the snippet as printed: the keyset itself lives in SharedPreferences
(`"tink_keyset"` / `"tink_prefs"`) — that is safe *because* the keyset is
encrypted under the Keystore master key; the prefs file holding it is not itself
the secret. AAD (`"user_session_v1"`) binds each ciphertext to its context so
blobs cannot be swapped between purposes — pick a distinct AAD string per
stored secret, not one global string. The handbook names no Tink dependency
version; add `com.google.crypto.tink:tink-android` and pin it from Maven Central
at build time.

→ **Glenn — IndiOSINT first:** IndiOSINT already does the Keystore half without
Tink — `SecureStorageManager` wraps a 32-byte `SecureRandom` SQLCipher
passphrase with Keystore AES-256-GCM (StrongBox→TEE, AAD = package name),
stored as `filesDir/sovereign_db.key.enc`. That satisfies the *principle*
(hardware KEK, AEAD, AAD-bound); Tink is the misuse-resistant wrapper the
handbook prescribes, raw `Cipher` is the hand-rolled version. **Do not treat
"not Tink" as a finding against IndiOSINT** — the audit's live issue is
**SEC-H3** (the passphrase is never wiped and is retained for the DB lifetime;
see §1.4), not the choice of crypto library. **Tagger:** SEC2's five migrated
keys already go through Keystore AES-256-GCM via `SecretStore` — handbook-aligned
for the migrated keys; the residual is the un-migrated tail, not the mechanism.

### 1.3 Audit SEC findings: broken vs. hardened crypto

| SEC Finding | Broken Pattern (Reject) | Hardened Replacement |
|---|---|---|
| Hardcoded Secret | `const val API_KEY = "sk-..."` | Backend proxy, OAuth PKCE, or user BYOK stored via Tink + Keystore |
| Reversible Code | `Base64.encode(uid + ":pro")` | Signed JWT / Ed25519 receipt or server-checked `SecureRandom` token |
| Weak Cipher / IV | `AES/ECB/PKCS5Padding` or fixed IV | `AES/GCM/NoPadding` (Tink `AES256_GCM`) with random 96-bit IV |
| Weak PIN/Pass Hash | `MD5`, `SHA-1`, or unsalted `SHA-256` | Argon2id or `PBKDF2WithHmacSHA256` (600k+ iters + random salt) |
| Predictable Token | `kotlin.random.Random` / `UUID` | `java.security.SecureRandom()` (32 bytes / 256 bits entropy) |

Caveats, in order of importance:
- **Argon2id is not in the Android SDK.** The handbook lists it first with no
  dependency note. On Android, Argon2id needs an external library
  (`com.lambdapioneer:argon2kt`, Bouncy Castle, or an NDK build of the reference
  implementation). `PBKDF2WithHmacSHA256` *is* built in
  (`javax.crypto.SecretKeyFactory`, API 26+) and 600,000 iterations is the
  current OWASP figure for PBKDF2-HMAC-SHA256 — so PBKDF2 is the zero-dependency
  choice on-device; Argon2id is the better choice only if Glenn accepts the
  extra dependency. The handbook never says this.
- **Base64, hex, XOR, and custom character-shifts are encoding, not security.**
  Any "code" a peer can decode without a secret is reversible by definition.
  The fix is a `SecureRandom` nonce, a server-verified signature, or an
  HMAC-SHA256 digest — never a cleverer encoding.
- **"600k+ iters"** matches current OWASP guidance for PBKDF2-HMAC-SHA256
  (600,000; PBKDF2-HMAC-SHA512 is 210,000–220,000). Run it on
  `Dispatchers.Default`, never Main — 600k iterations is slow on a phone.
- The handbook never names **scrypt** or **bcrypt**; Argon2id/PBKDF2 are the
  only two options it gives. That is fine as a shortlist, not as an exhaustive
  list.

→ **Glenn — IndiOSINT SEC-H4 is the textbook "Reversible Code" row:**
`graph/KinshipCodeEngine.kt:95–100` `encode()` is deterministic plaintext
packing — DOB segment + name-initials segment + DOD + birthplace cell, 32
lowercase chars — **not a hash**, broadcast over the mesh in
`submitIdentityClaim` together with the full SHA-256 of the ID document. The
handbook's fix is exactly the audit's fix: hash the kinship code with a
per-node salt before broadcast (HMAC-SHA256 digest pattern, §1.4), or keep
claims local-only until endorsement. **Glenn's decision, still open** — it
changes peer-endorsement matching. Also note the audit's second half of SEC-H4:
the full document hash is a stable cross-context fingerprint even after the
code is hashed — hashing the code alone does not fully close the finding.
**SEC-M7 residual:** the KYC gate hashes document *bytes* (good — the Dec 2
fix), but the document SHA-256 persists in the ledger claim; same
fingerprint consideration. **SEC-M6:** `tools/leak_scan.py` misses the
`DATA_PATH_PASSPHRASE` literal and the hardcoded `Bearer` literal because its
credential patterns lack `passphrase|psk|bearer` and any
`Authorization`-header check — the handbook's "Hardcoded Secret" row is the
pattern the scanner needs to be extended to catch.

### 1.4 Non-reversible tokens & constant-time HMAC verify

```kotlin
// 1. Cryptographically secure non-reversible pairing/session token (256-bit)
fun generateSecureToken(): String {
    val bytes = ByteArray(32).also { SecureRandom().nextBytes(it) }
    return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP or
        Base64.NO_PADDING)
}

// 2. Constant-time HMAC-SHA256 verification (blocks timing side-channels!)
fun verifyHmac(payload: ByteArray, expectedMac: ByteArray, key: SecretKey):
Boolean {
    val mac = Mac.getInstance("HmacSHA256").apply { init(key) }
    val computed = mac.doFinal(payload)
    return MessageDigest.isEqual(computed, expectedMac) // NEVER use == or
        // contentEquals!
}
```

Audit rule, verbatim in substance: **never compare secrets with `==` or log key
material.** Always compare HMACs, PIN hashes, and auth tokens with
`MessageDigest.isEqual()` so execution time cannot leak matching prefix bytes.
Zero out sensitive `CharArray` / `ByteArray` buffers after use, and never print
tokens, headers, or decryption failures to `Log.d`.

→ **Glenn — IndiOSINT SEC-H3 is the "zero out buffers" rule, unmet:**
`data/SovereignDatabase.kt:480–486` hands the SQLCipher passphrase to
`PlaintextDatabaseMigrator` and to `SupportFactory(passphrase, null, true)` with
no wipe at any call site (grep confirms no `wipe`/`fill(0)` on it), and
`DatabaseKeyProvider.kt`'s doc claim that raw bytes exist "only transiently"
is unproven — `SupportFactory` retains the passphrase for the DB lifetime.
The handbook's rule is the fix shape (wipe the local array after `build()`,
add wipe-on-close paths, correct the doc); whether `SupportFactory` itself
clears internally is unverifiable from source on this VM. **SEC-M7 residual:**
the KYC gate itself never wipes its input bytes — its doc says "callers wipe" —
so a future caller that forgets leaks a 2 MiB ID-document buffer in heap; the
handbook's rule says make the gate wipe defensively. The existing callers
(`MainActivity.kt`, `InheritanceControlPanel.kt`, `RosettaDocumentImporter.kt`)
already wipe in `finally { bytes.fill(0) }` — that part is handbook-compliant.
**Tagger:** the `MessageDigest.isEqual()` rule applies anywhere Ghost/pairing
tokens are compared in the Dart/native bridge — worth a grep before the next
audit, not verified here. **Timing-leak row** (decoder §10.2) is the same rule
restated for audit flags.

### 1.5 Call it by name — crypto & secrets vocab

| Term | Meaning |
|---|---|
| TEE / StrongBox | Isolated hardware security chip storing Keystore keys that cannot be read out |
| AEAD (AES256-GCM) | Authenticated encryption providing both confidentiality and tamper detection |
| Associated Data (AAD) | Unencrypted context tag bound to ciphertext so blobs can't be swapped |
| Google Tink | Misuse-resistant crypto library replacing deprecated `EncryptedSharedPreferences` |
| CSPRNG (`SecureRandom`) | OS-seeded random generator required for all keys, IVs, salts & tokens |
| Constant-Time Compare | `MessageDigest.isEqual()` prevents byte-by-byte timing attacks |

---

## Pack 2 — Network, TLS, Cleartext LAN & WebView Hardening

### 2.1 Cleartext LAN vs. release TLS architecture

Audits flag `android:usesCleartextTraffic="true"` and raw `http://192.168.x.x`
LAN calls because any device on the same Wi-Fi can sniff or tamper with
traffic. Enforce HTTPS-only in `src/main/` and isolate local dev bridges to
`src/debug/` or TLS-wrapped LAN hubs.

```
1. Release Manifest             2. Policy Split              3. OkHttp Client             4. Verified Peer
  cleartext=false              main: HTTPS only             MODERN_TLS (1.2+)            HTTPS API / TLS Hub
  networkSecurityCfg           debug: local CA/LAN           SPKI Pin + Redact             Zero Plaintext LAN
```

Fixing "Cleartext LAN Traffic" findings: never enable global
`usesCleartextTraffic="true"` for a local Python/Ollama hub. Put local-LAN
cleartext only in `src/debug/res/xml/`, or serve the LAN hub over HTTPS
(`mkcert` / self-signed cert pinned via `@raw/lan_ca`) or `adb reverse`
loopback.

→ **Glenn — Pathfinder spoke + IndiOSINT, this is the pack that names their
live finding:** the handbook's example LAN address is `http://192.168.1.50:8787`
— the same shape as the spoke's Ollama hub (port **11450**, not 8787; substitute
Glenn's port everywhere) and IndiOSINT's **SEC-H2** cleartext LAN Ollama hop
(`http://<host>:<port>/v1/chat/completions` + hardcoded bearer). The handbook
offers exactly the two fixes the audit lists: wrap the hub in the pinned-TLS
pattern (IndiOSINT already has one — the P10.3 pinned-TLS tile-server
certificate) or isolate the cleartext to `src/debug/`. The third handbook
option, `adb reverse` loopback, is already the spoke's workflow
(`adb reverse tcp:11450 tcp:11450` — Kotlin notes §3.5). **Glenn's call, still
open** (SEC-H2: Hub Ollama TLS vs LAN-trust acceptance).

### 2.2 Hardened `network_security_config.xml` (zero release cleartext)

```xml
<!-- app/src/main/res/xml/network_security_config.xml -->
<network-security-config>
    <base-config cleartextTrafficPermitted="false">
        <trust-anchors>
            <certificates src="system" /> <!-- Reject user-installed MITM CAs in
                release -->
        </trust-anchors>
    </base-config>
    <!-- Active ONLY when android:debuggable="true" (automatically stripped in
        release) -->
    <debug-overrides>
        <trust-anchors>
            <certificates src="user" /> <!-- Allows local dev mkcert / mitmproxy -->
        </trust-anchors>
    </debug-overrides>
</network-security-config>
```

Precision note: `debug-overrides` is active only in debuggable builds — the
handbook's "automatically stripped in release" is loose phrasing. The block is
*ignored* in non-debuggable builds, not physically removed from the APK; the
security effect is the same, the mechanism is "ignored", not "stripped". The
`system`-only trust anchors in release reject user-installed MITM CAs — that is
the point of the block, not just a hardening extra.

→ **Glenn — IndiOSINT SEC-H2, the contradiction to carry forward:** the
handbook presents this config as a global cleartext ban ("Default-deny cleartext
globally"), and IndiOSINT's manifest comment says the same ("No cleartext
anywhere… network_security_config bans it globally"). **The Dec 4 audit proved
that claim inaccurate for OkHttp:** `cleartextTrafficPermitted="false"` governs
the platform stack, not OkHttp clients built without a hardened spec —
`linkLocalOllamaClient` (`network/SecureHttpClientProvider.kt:224–229`) builds a
plain `OkHttpClient` with no `connectionSpecs`, so defaults allow cleartext and
the Ollama hop sailed straight through the "global" ban. The handbook's config
is necessary and correct; it is not sufficient for OkHttp. The per-client
`connectionSpecs` in §2.4 is the missing half, and the audit's companion fix —
add `android:usesCleartextTraffic="false"` to the manifest as belt-and-braces
and correct the manifest comment — stands. The other plain clients
(`CadNsdiLiveResolver.kt`, `NaraCatalogRepository.kt`,
`LensPrivateDownloader.kt`) only ever build `https` URLs, so the practical
exposure is confined to the Ollama hop — but the defense is per-client
convention, not a global ban. **Do not let a future audit re-assert the
"global ban" claim without the OkHttp qualifier.**

### 2.3 Audit SEC findings: broken vs. hardened network

| SEC Finding | Broken Pattern (Reject) | Hardened Replacement |
|---|---|---|
| Global Cleartext | `usesCleartextTraffic="true"` | Set false in `src/main`; lock down `network_security_config.xml` |
| Cleartext LAN IP | `http://192.168.1.50:8787` | Use HTTPS with local CA / SPKI pin, mTLS, or `src/debug/`-only policy |
| SSL Bypass | Custom empty `X509TrustManager` | System trust store + `ConnectionSpec.MODERN_TLS` + `CertificatePinner` |
| Token Log Leak | `Level.BODY` in release OkHttp | Attach logger only if `BuildConfig.DEBUG` + `redactHeader("Authorization")` |
| Unsafe WebView | `allowFileAccess = true` + JS on | Disable file/content access; allowlist `https://` hosts in `WebViewClient` |

Never ship TrustAll or a hostname bypass: an empty `X509TrustManager` or
`hostnameVerifier { _, _ -> true }` disables TLS authentication completely —
instant Critical SEC finding and Google Play security rejection.

→ **Glenn — IndiOSINT SEC-M1/M2 (WebView) are already handbook-aligned on the
checked items and open on the residuals:** `ui/browser/InAppBrowser.kt` +
`BrowserPolicy.kt` — allowlist unchanged (4 hosts), `classifyUrl` blocks
userinfo/non-443/non-HTTPS, `shouldOverrideUrlLoading` gates main-frame links,
file/content access off, universal-access-from-file off, mixed content never,
geolocation off, Safe Browsing on, TLS errors cancel, no JS bridges, file
chooser refused. Residuals the handbook does not cover: **(a)** main-frame
server redirects may not pass through `shouldOverrideUrlLoading` on all API
levels (unverified — a 302 to an off-allowlist host could load unchecked; fix
is re-validating the URL in `onPageStarted`/`onPageFinished`); **(b)** by design,
`shouldInterceptRequest` blocks only `file`/`content`/`http` subresources, so
any `https` third-party tracker/pixel on an allowlisted page loads with JS
enabled. **SEC-M1:** the WebView session never ends — cookies + cache persist
indefinitely, nothing calls `removeAllCookies`/`clearCache` on lens close or
session lock; a FamilySearch login persists on a borrowed/unlocked handset.
Fix is clearing on lens close/lock, or recording persistent login as an explicit
operator decision (Glenn's call on the behavior). **Tagger:** the token-log-leak
row applies to any OkHttp logging in the grabber/pCloud flow — pCloud downloads
are HTTPS-only validated, but verify no `Level.BODY` logger ships in release.
**LexiForge:** offline-first, minimal network surface; the row still governs
the lexicon download client (debug-only logging, redacted headers).

### 2.4 Hardened OkHttp client & WebView lockdown (Kotlin)

```kotlin
// 1. OkHttp: Modern TLS + dual SPKI pins + redacted debug-only logging
val pinner = CertificatePinner.Builder()
    .add("api.example.com", "sha256/PRIMARY_SPKI_HASH=",
        "sha256/BACKUP_SPKI_HASH=")
    .build()
val client = OkHttpClient.Builder()
    .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
    .certificatePinner(pinner)
    .apply {
        if (BuildConfig.DEBUG) addInterceptor(HttpLoggingInterceptor().apply {
            redactHeader("Authorization"); redactHeader("X-API-Key"); level =
                Level.HEADERS
        })
    }.build()

// 2. WebView: Block file:// exfiltration & untrusted schemes
webView.settings.apply {
    javaScriptEnabled = false; allowFileAccess = false; allowContentAccess = false
    safeBrowsingEnabled = true
}
```

Audit rule: **always pin a backup key.** Never pin a single certificate without
a backup SPKI hash, or routine TLS renewal will brick existing installs. On
every incoming deep link or `WebViewClient.shouldOverrideUrlLoading`, verify
`uri.scheme == "https"` and check `uri.host` against an exact allowlist (never
`url.contains("example.com")`).

Caveats:
- The `sha256/PRIMARY_SPKI_HASH=` / `BACKUP_SPKI_HASH=` values are placeholders
  — real pins are the base64 SHA-256 of the server's Subject Public Key Info,
  and the backup pin must be a *different* key (a standby key, not the same
  cert re-hashed). Pinning the same key twice is not a backup.
- `Level.HEADERS` still logs header *names* and non-redacted values; only the
  named headers are masked. `redactHeader("Authorization")` and
  `redactHeader("X-API-Key")` are the two the handbook names — add `Cookie`
  (and any app-specific token header) to the same list. IndiOSINT's
  `genealogy_html_normalizer.py` / FamilySearch cookie handling is the adjacent
  surface: session cookies must never reach a log line.
- For a **local LAN hub** (Ollama on 11450, `mkcert` self-signed), SPKI pinning
  against a public CA does not apply — the handbook's LAN answer is a pinned
  local CA (`@raw/lan_ca`) or mTLS, not the public-pin snippet above. Do not
  paste the public-pin snippet onto a LAN client.
- IndiOSINT already has a pinned, fail-closed production host:
  `sync.sovereignmantle.com` (pinned; fail-closed while pins are placeholders —
  sentinel comparison trips the circuit breaker) and the link-local Hub
  `169.254.11.10:8793` (pinned self-signed, null pin fails closed). Those are
  the handbook pattern already in place; the Ollama hop is the one client that
  lacks it.

→ **Glenn — IndiOSINT SEC-M4 (Carto key in a URL query string):** the handbook
has no row for "secret in a URL query string" — it belongs under §1.1 (backend
proxy / BYOK) and §2.3's token-leak row by analogy: query strings are logged
by CDNs and proxies. Fix per the audit: document the tile-privacy exposure
(tile z/x/y reveals the viewed map area to each CDN), drop the Carto dark layer
or move the key out of the query string if the provider allows it; note the
tile disk cache (`cacheDir/hybrid_tiles`) is unencrypted. **Glenn's call on the
Carto layer.** The handbook's `url.contains(...)` warning is also directly the
audit's deep-link discipline — IndiOSINT's `classifyUrl` already does exact
host matching, which is the compliant side of that rule.

### 2.5 Call it by name — network & TLS vocab

| Term | Meaning |
|---|---|
| `network_security_config.xml` | Declarative OS policy blocking cleartext & MITM CAs |
| `debug-overrides` | Config block active only in debuggable builds, ignored in release |
| SPKI Pinning | Pinning the SHA-256 hash of a server's Subject Public Key Info in OkHttp |
| `ConnectionSpec.MODERN_TLS` | Restricts OkHttp to TLS 1.2/1.3 and strong AEAD cipher suites |
| `redactHeader()` | Masks `Authorization` / `Cookie` values in OkHttp debug logs |
| Host Allowlist | Exact `uri.scheme` + `uri.host` match blocking SSRF & open redirects |

---

## Pack 3 — Manifest, IPC, Storage, R8 & Release Gates

### 3.1 Defense-in-depth release hardening pipeline

Even with strong crypto and TLS, an exported receiver, mutable PendingIntent,
unencrypted backup, or debug `Log.d` call can leak user data. Close every
surface across Manifest, IPC, storage, and the release build pipeline.

```
1. Manifest Lock            2. Safe IPC & Files           3. R8 Shrink/Strip           4. CI Audit Gate
  exported="false"            FLAG_IMMUTABLE             isMinifyEnabled=true            lintVitalRelease
  allowBackup="false"         FileProvider + SECURE      Strip Log.d / Log.v           APK Sig v2/v3 Scan
```

### 3.2 Hardened `AndroidManifest.xml` & R8 log-stripping

```xml
<!-- AndroidManifest.xml: lock backups, cleartext & internal components -->
<application android:allowBackup="false" android:usesCleartextTraffic="false"
    android:dataExtractionRules="@xml/data_extraction_rules">
  <service android:name=".sync.SyncService" android:exported="false" />
  <receiver android:name=".alarm.AlarmReceiver" android:exported="false" />
</application>
```

```proguard
# proguard-rules.pro: strip debug/verbose logs completely from release bytecode
-assumenosideeffects class android.util.Log {
  public static int v(...);
  public static int d(...);
  public static int i(...);
}
```

IPC & PendingIntent hygiene: always use `PendingIntent.FLAG_IMMUTABLE` (unless
inline reply/bubbles require mutable) and an explicit component
`Intent(ctx, Target::class.java)`. Guard any exported receiver with a
signature-level permission. FileProvider & screen-capture lock: share files only
via `FileProvider` with narrow `files-path` roots (never root-path). Set
`WindowManager.LayoutParams.FLAG_SECURE` on PIN, key, or vault screens to block
screenshots and Recents previews.

→ **Glenn — IndiOSINT first:** `android:allowBackup="false"` is already
verified in the app (audit: compliant, with `Migration(1,2)`…`Migration(10,11)`
and no `fallbackToDestructiveMigration` in the builder). Two audit caveats the
handbook sharpens: the wrapped-key file lives under `filesDir`, not
`noBackupFilesDir` (`DatabaseKeyProvider.kt:78`) — moot while backup is off
entirely, but `noBackupFilesDir` is the correct home for key material if backup
policy ever changes; and `dataExtractionRules` is the API-31+ mechanism the
handbook names for excluding DB/keys if backup is ever re-enabled. **SEC-M3:**
death-evidence `content://` URI strings are persisted into the declaration
(`InheritanceControlViewModel.kt:32,86–90`) — the handbook's backup/storage
discipline is adjacent (persist only the validator `Receipt`: SHA-256/type/size;
drop the URI string after ingestion; the grant is transient anyway since no
`takePersistableUriPermission` exists anywhere in the app). **SEC-M7 residual:**
the Rosetta PDF preview writes full document bytes to a `cacheDir` temp file
deleted in `finally` — a process kill mid-render leaves sensitive bytes
unencrypted in cache; fix is `noBackupFilesDir` and/or scrub-then-delete.
**FLAG_SECURE** applies directly to IndiOSINT's vault/PIN screens and to
LexiForge's Voice Orb/persona screens if they ever display sensitive content.
**Tagger:** the D6 finding — "FULL VAULT BACKUP" backs up none of the four
stores — is the backup-discipline failure in the other direction: the handbook
assumes backup is *off*; Tagger promises a backup that does not back up. The
`allowBackup`/`dataExtractionRules` posture of the Tagger app itself was not
verified in either audit — worth a check before the next release. **Vision-Engine:**
`FileProvider` + narrow roots is already its file-sharing shape (Kotlin notes
§3.2); this pack adds the `FLAG_SECURE` and explicit-`Intent` rules it did not
cover.

### 3.3 Audit SEC findings: broken vs. hardened surface

| SEC Finding | Broken Pattern (Reject) | Hardened Replacement |
|---|---|---|
| Exported Component | `exported="true"` on internal Service | Set `exported="false"` or require `android:permission` (signature) |
| Mutable PendingIntent | `FLAG_MUTABLE` + implicit `Intent()` | Use `FLAG_IMMUTABLE` + explicit target class & package |
| Backup Data Leak | `allowBackup="true"` (default) | Set `allowBackup="false"` + `dataExtractionRules` excluding DB/keys |
| ZIP-Slip / Traversal | `File(dir, zipEntry.name)` | Check `canonicalPath.startsWith(dir.canonicalPath + File.separator)` |
| Debuggable / Logs | `isMinifyEnabled = false` + `Log.d` | Enable R8 minify/shrink, `isDebuggable = false`, strip `Log.d/v` |

Note the handbook strips `Log.i` too (§3.2 rule includes `i(...)`) — that
removes INFO logs from release as well, not just debug/verbose. IndiOSINT's
audit counted 50 `Log.*` sites in main with zero PII (worst cases log exception
messages/objects on DB-open failure, which could contain a path) — stripping is
compatible with that codebase, but if release diagnostics ever need INFO logs,
the `i(...)` line is the one to drop from the rule.

→ **Glenn — all four repos on the exported-component row:** the Kotlin notes
§3.2 already cover the `android:exported` (API 31+) rule; what's new here is
the *audit framing* (exported = hijackable entry point) and the
signature-permission alternative for components that genuinely must be
exported. **IndiOSINT SEC-M5** is the manifest/code mismatch in the other
direction: code requests `CAMERA`, `ACCESS_FINE_LOCATION`, and checks
`RECORD_AUDIO`, none of which the manifest declares — those runtime requests
always fail closed, so QR pairing / location features are broken-by-manifest.
Fix is declaring each with a per-feature justification or removing the request
code. **Glenn's call.** The ZIP-slip row is the guard for any archive
extraction in Glenn's apps — LexiForge's lexicon asset downloads (`.db.gz`,
not ZIP, but the canonical-guard pattern applies to any file write from an
untrusted name), Tagger's vault import/export, Vision-Engine's media imports,
and the Godot vault's pack/ZIP handling.

### 3.4 Path-traversal guard & release Gradle gate

```kotlin
// 1. Safe canonical path containment check (blocks "../" & ZIP-slip attacks)
fun safeChildFile(baseDir: File, untrustedName: String): File {
    val base = baseDir.canonicalFile
    val target = File(base, untrustedName).canonicalFile
    require(target.path.startsWith(base.path + File.separator)) {
        "Path traversal blocked: $untrustedName"
    }
    return target
}

// 2. app/build.gradle.kts: non-negotiable release hardening flags
buildTypes {
    release {
        isDebuggable = false; isMinifyEnabled = true; isShrinkResources = true
        proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro")
    }
}
```

Audit rule: **verify the built release APK, not just source code.** Run
`./gradlew lintVitalRelease` and inspect the merged manifest in
`build/outputs/logs/` or via `apkanalyzer manifest print` in CI. Confirm
`debuggable=false`, zero unexpected `exported=true` components, no stray
`http://` URLs, and APK Signature Scheme v2/v3.

→ **Glenn — this is the CI-gate half the Kotlin notes don't cover:** the Kotlin
notes §3.4 cover R8 shrinking, `@Keep` / `proguard-rules.pro`, `.aab` vs `.apk`,
and `mapping.txt` upload — cross-reference those, don't re-derive them here.
What's new in this pack: the `-assumenosideeffects` log-stripping rule (§3.2),
`lintVitalRelease` as the release gate, `apkanalyzer manifest print` for the
merged manifest, and the Signature v2/v3 check. **IndiOSINT:** `leak_scan.py`
is now a CI gate (`.github/workflows/android.yml:38–49`) but runs with
`--no-untracked`, so untracked files escape CI, and the pre-commit hook is
inert in this clone (`core.hooksPath` = `/dev/null`) — the handbook's "verify
the built APK" rule is the same class of gap: a gate that doesn't run on the
artifact that ships. The audit's fix (extend the credential pattern with
`passphrase|psk|bearer` + an `Authorization`-header check, run CI with
`--untracked`, document the `core.hooksPath` setup step) pairs with this
pack's APK gate. **LexiForge:** the release gate matters most at the
v0.2.0-alpha boundary — minified release + `lintVitalRelease` before any Play
or sideloaded release build; the Kotlin notes' "test a minified release before
shipping" (R8 crashes only in Release) is the same gate from the code side.
**Tagger:** the M7 workflow gap (no CI for non-main-base PRs, patch at
`~/workspace/tagger-prs/audit-fixes/m7-workflow.patch`, unpushable from this VM
— token lacks workflow scope) is the CI-side equivalent: the gate exists but
doesn't run where the work happens.

### 3.5 Call it by name — manifest, IPC & release vocab

| Term | Meaning |
|---|---|
| `android:exported="false"` | Blocks external apps from launching internal activities/services |
| `FLAG_IMMUTABLE` | Prevents receiving apps from mutating your PendingIntent extras/target |
| `FileProvider` | Issues temporary, URI-scoped `content://` grants instead of raw `file://` paths |
| `FLAG_SECURE` | Tells Android SurfaceFlinger to black out screenshots & Recents thumbnails |
| R8 `-assumenosideeffects` | Removes debug `Log.d/v` calls cleanly from release DEX bytecode |
| Path Canonicalization | Resolving `..` / symlinks before checking `startsWith(base + sep)` |

---

## Pack 4 — Biometrics, CryptoObject & StrongBox

### 4.1 Hardware-gated biometrics (never boolean-only auth)

If your app merely waits for `onAuthenticationSucceeded()` and then reads a
plain key, an attacker using Frida can hook that callback in two lines.
Require `AUTH_BIOMETRIC_STRONG` (Class 3) with a `CryptoObject` so the
hardware security module itself refuses to decrypt until the OS verifies the
biometric.

```
1. Locked Keystore                 2. BiometricPrompt
   AES-GCM in TEE/StrongBox          Passes CryptoObject(cipher)
3. Hardware Unlock                 4. Decrypt DEK
   Class 3 Biometric Gate            Unwraps vault key
```

**ANTI-BYPASS RULE:** Boolean-only BiometricPrompt (no CryptoObject) is
trivially bypassed by Frida hooks — bind keys to hardware.

```kotlin
val spec = KeyGenParameterSpec.Builder("vault_kek", KeyProperties.PURPOSE_ENCRYPT
    or KeyProperties.PURPOSE_DECRYPT)
    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
    .setKeySize(256)
    .setUserAuthenticationRequired(true)
    .setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG) // Per-use hardware gate
    .setInvalidatedByBiometricEnrollment(true)                               // Wipe access if new finger added
    .apply { if (Build.VERSION.SDK_INT >= 28) setIsStrongBoxBacked(hasStrongBox) }
    .build()

// Authenticate with CryptoObject so hardware unlocks the Cipher directly
val promptInfo = BiometricPrompt.PromptInfo.Builder()
    .setTitle("Unlock Vault").setNegativeButtonText("Cancel")
    .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
    .build()
biometricPrompt.authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
```

Notes on the snippet as printed: `setUserAuthenticationParameters(0, …)` —
0 seconds validity means authentication is required for **every use** of the
key (per-use gate), not once per session. `hasStrongBox` is referenced but
never defined in the snippet — the reader must supply it (via
`packageManager.hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)`,
§4.2). `setIsStrongBoxBacked` requires API 28+, hence the version guard.

### 4.2 StrongBox fallback, key invalidation & integrity

| Security Control | What It Prevents | Implementation Note |
|---|---|---|
| StrongBox + TEE Fallback | Crash on mid-range phones lacking a dedicated HSM chip | Catch `StrongBoxUnavailableException`, retry on TEE |
| KeyPermanentlyInvalidated | Attacker enrolling their own finger on an unlocked phone | Catch exception → force PIN/password re-auth & re-key |
| Key Attestation | Software-emulated keys on rooted/compromised devices | Verify hardware cert chain server-side via `setAttestationChallenge()` |
| Play Integrity API | Repackaged APKs & automated emulator abuse | Verify verdict token on your backend — never client-side |

**Always handle `StrongBoxUnavailableException` gracefully.** Many budget
and mid-range Android devices (even on Android 15/16) implement hardware TEE
without a discrete StrongBox chip. Check
`packageManager.hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)`
and always wrap key generation in a TEE fallback.

→ **Glenn — IndiOSINT first, and this pack mostly describes what the repo
ALREADY does:** `SectorKeyManager.kt` is built on exactly this pattern —
`BiometricPrompt.CryptoObject` (`decryptionCryptoObject` /
`encryptionCryptoObject` / `unwrapSectorToken`), `AUTH_BIOMETRIC_STRONG or
AUTH_DEVICE_CREDENTIAL`, and `CryptoTierValidator.kt` guards
AUTH_BIOMETRIC_STRONG vs AUTH_DEVICE_CREDENTIAL with a refuse-to-silently-
downgrade canary plus StrongBox-first/TEE-fallback provisioning (narrow
`StrongBoxUnavailableException`, not the broader `ProviderException`).
`MedicalActivity.kt:288–303` authenticates via
`BiometricAuthManager.authenticateCryptoObject`. The audit lens here is
**verify the implementation matches the book, don't re-add it** — the new
rows to check are `setInvalidatedByBiometricEnrollment` (enrollment-guard
coverage was not verified in this read), key attestation
(`setAttestationChallenge` — no hits found in this read), and Play Integrity
(the book demands server-side verdict verification; see the correction —
IndiOSINT is offline-first and has no verdict-verifying backend). **LexiForge
and Tagger:** zero biometric hits anywhere — no biometric gate exists in
either app; Pack 4 is new scope for both, not a description. **Vision-Engine:**
no biometric surface as specced.

### 4.3 Call it by name — biometrics & hardware vocab

| Term | Meaning |
|---|---|
| Class 3 Gate | `BIOMETRIC_STRONG` + `CryptoObject` — hardware refuses decryption until a verified biometric |
| Enrollment Guard | `setInvalidatedByBiometricEnrollment(true)` — new finger enrollment invalidates the key |
| Discrete HSM | `FEATURE_STRONGBOX_KEYSTORE` — a dedicated StrongBox chip, distinct from TEE |
| App Tamper Check | Play Integrity API (server-verified verdict, never client-side) |

---

## Pack 5 — SQLCipher, Scoped Storage & Privacy

### 5.1 Encrypting offline Room databases with SQLCipher

Android file-based encryption (FBE) protects data only while the device is
locked. For high-sensitivity local vaults (journals, OSINT notes,
credentials), add app-layer SQLCipher (256-bit AES-CBC + HMAC-SHA512) using
a 32-byte random key wrapped by Tink + Android Keystore — and zeroize the
`ByteArray` immediately in `finally`.

```kotlin
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

fun buildEncryptedDb(context: Context, keyManager: VaultKeyManager): AppDatabase {
    System.loadLibrary("sqlcipher")
    val passphraseBytes: ByteArray = keyManager.unwrapDbKey() // 32-byte random key wrapped in Keystore/Tink
    return try {
        Room.databaseBuilder(context, AppDatabase::class.java, "vault.db")
            .openHelperFactory(SupportOpenHelperFactory(passphraseBytes))
            .build()
    } finally {
        passphraseBytes.fill(0) // Zeroize sensitive key material in JVM heap immediately
    }
}
```

**⚠️ CORRECTION — do NOT paste this snippet into IndiOSINT as written.**
This is the exact pattern behind **SEC-H3**, and IndiOSINT already tried the
`finally { fill(0) }` shape and reverted it. `SovereignDatabase.kt`'s own doc
records why, verbatim in substance: the passphrase is NOT scrubbed after
`build()`, on purpose — `SupportFactory` is constructed with
`clearPassphrase = true`, but whether the library zeroes the array, and when,
is not verifiable from source; and wiping the caller's reference any earlier
**keys every database created under the build with 32 zero bytes, silently
and undetectably** (a confirmed crypto-custody-review finding on an earlier
version that scrubbed immediately after constructing the factory), because
Room opens connections lazily on first DAO access. The book's `finally` wipe
is correct for a passphrase the caller owns outright; it is wrong for a
passphrase handed to a `SupportFactory` that retains it for the DB lifetime
(`DatabaseKeyProvider.kt:40` documents the retention). SEC-H3's fix shape is
a wipe-on-close path plus a corrected doc, not the book's `finally` block.
The book never mentions `clearPassphrase` or factory retention at all.
(Also note: SQLCipher 4.x defaults are AES-256-CBC + HMAC-SHA512 with
PBKDF2-HMAC-SHA512; the book names the cipher and MAC but not the KDF or its
iteration count.)

→ **Glenn — IndiOSINT is the whole fit for §5.1:** the repo already runs
SQLCipher via `SupportFactory` (`SovereignDatabase.kt`, `SqlCipherDatabase.
loadLibs` before first open, `DatabaseKeyProvider` wrapping the 32-byte
`SecureRandom` passphrase with Keystore AES-256-GCM, StrongBox→TEE). What
the book adds is the zeroize discipline — and the correction above says the
book's version of it is the one IndiOSINT already proved wrong. **S1
status, verified in this clone:** the two-Room-instances race appears FIXED
— the single-builder factory doc (`SovereignDatabase.kt:572`) says the
factory makes two-builder drift "structurally impossible", the test
(`SovereignDatabaseConnectionTest.kt:97`) pins exactly one
`Room.databaseBuilder` call site with both entry points going through
`build()`, and `PRAGMA busy_timeout = 5000` is applied in `onOpen`
(`SovereignDatabase.kt:496`, per-connection, plus the exporter at
`DatabaseBackupExporter.kt:72`). Re-verify on main HEAD before closing S1 —
this clone sits on the Sensors handbook branch (3658aa2), not main.
**LexiForge:** no SQLCipher — the lexicon is a shipped read-only asset, not
a user vault; §5.1 does not apply, §5.3's temp-export rule does (lexicon
download staging). **Tagger:** no Room/SQLite store at all (JSON +
SharedPreferences) — §5.1 does not apply; §5.2's FLAG_SECURE/EXTRA_IS_SENSITIVE
rows are the applicable half.

### 5.2 Screen capture & clipboard leak defense

Android saves a blurred or unblurred snapshot of your Activity in the Recents
switcher and displays copied text in a floating Android 13+ clipboard
preview. Apply `FLAG_SECURE` on credential/vault screens and mark sensitive
clips with `EXTRA_IS_SENSITIVE`.

```kotlin
// 1. Block screenshots, screen recording, and Recents thumbnail leaks on sensitive screens
window.setFlags(WindowManager.LayoutParams.FLAG_SECURE,
    WindowManager.LayoutParams.FLAG_SECURE)

// 2. Mask secrets copied to Android 13+ clipboard preview overlay
val clip = ClipData.newPlainText("token", secretToken).apply {
    description.extras = PersistableBundle().apply {
        putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
    }
}
clipboardManager.setPrimaryClip(clip)
```

### 5.3 Storage & file sharing hardening matrix

| Storage Surface | Security Hazard | Hardened Control |
|---|---|---|
| filesDir / cacheDir | Sensitive temp exports left unencrypted on disk | Encrypt via Tink `StreamingAead`; delete in `finally` |
| External Storage | World-readable media / EXIF GPS metadata leaks | Strip EXIF GPS before share; use Scoped Storage / SAF |
| FileProvider | `<root-path>` exposes whole internal storage | Restrict `file_paths.xml` to a single `exports/` subdir |
| Auto Backup | Cloud backup uploads DB/prefs off-device | `android:allowBackup="false"` + explicit `dataExtractionRules` |

→ **Glenn — the EXIF GPS row is Vision-Engine-adjacent:** Vision is the
media-handling app (renamer + viewer); stripping EXIF GPS before share is a
real control for its export path, where the sensors book's Pack 5 only covers
EXIF orientation. **Tagger:** the `filesDir`/`cacheDir` row is the vault
export/import surface; the `allowBackup` row is already compliant
(allowBackup="false" + dataExtractionRules + fullBackupContent, verified in
the manifest — see Pack 9 / per-repo table). **IndiOSINT SEC-M7 residual:**
the Rosetta PDF preview writes full document bytes to a `cacheDir` temp file
deleted in `finally` — a process kill mid-render leaves sensitive bytes
unencrypted in cache; the book's Tink `StreamingAead` + `noBackupFilesDir`
row is the fix shape.

### 5.4 Call it by name — storage & privacy vocab

| Term | Meaning |
|---|---|
| Encrypted Room | `SupportOpenHelperFactory(keyBytes)` — SQLCipher-backed Room |
| Zeroize Heap | `passphraseBytes.fill(0)` — with the §5.1 correction: only where the caller owns the array |
| Recents Shield | `WindowManager.LayoutParams.FLAG_SECURE` |
| Clipboard Mask | `ClipDescription.EXTRA_IS_SENSITIVE` |

---

## Pack 6 — Deep Links, Intent Redirection, Tapjacking & Providers

### 6.1 Strict App Links & stopping Intent Redirection

Custom URI schemes (`myapp://…`) can be hijacked by any malicious app
installed on the phone. Use verified HTTPS Android App Links
(`android:autoVerify="true"` + hosted `/.well-known/assetlinks.json`),
validate every query parameter against a strict regex, and never call
`startActivity()` on a nested Intent received from an untrusted extra.

```kotlin
// Defend against Intent Redirection: NEVER blindly startActivity(intent.getParcelableExtra("next"))
fun handleIncomingDeepLink(uri: Uri) {
    val allowedHosts = setOf("app.example.com")
    if (uri.scheme != "https" || uri.host !in allowedHosts) {
        Log.w("DeepLink", "Rejected untrusted URI host")
        return
    }
    val itemId = uri.getQueryParameter("id")?.takeIf { it.matches(Regex("^[A-Za-z0-9_-]{1,32}$")) } ?: return
    navigateToItem(itemId) // Explicit internal route — never forward raw Intent extras
}
```

Note: the regex as extracted splits mid-character-class (`[A-Za-` / `z0-9_-]`);
the joined form above (`^[A-Za-z0-9_-]{1,32}$`) is the correct one.

### 6.2 Tapjacking & overlay defense (Android 12+)

Malicious apps with `SYSTEM_ALERT_WINDOW` can float transparent decoys over
your "Approve" or "Export" buttons. Set `filterTouchesWhenObscured = true`
on sensitive views and call `window.setHideOverlayWindows(true)` on
Android 12+.

```kotlin
// Block Tapjacking / overlay click-stealing on sensitive approval & permission screens
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        window.setHideOverlayWindows(true) // Requires HIDE_OVERLAY_WINDOWS manifest permission
    }
    window.decorView.filterTouchesWhenObscured = true
}
```

Caveat checked, not assumed: `HIDE_OVERLAY_WINDOWS` is a normal
manifest-declared permission (API 31+), **not** signature-locked — an
ordinary third-party app can declare it and call `setHideOverlayWindows(true)`
on its own windows (verified via Android docs, 5 Dec 2026). It hides
non-system overlays over that window only; it does not stop those apps,
revoke their permissions, or hide system UI/keyboard windows.

→ **Glenn — IndiOSINT ALREADY implements both controls:**
`BaseSecureActivity.kt:47` calls `window.setHideOverlayWindows(true)` and
`:60` sets `filterTouchesWhenObscured = true` on the content view — and the
manifest already declares `android.permission.HIDE_OVERLAY_WINDOWS`. The
audit lens is coverage (which activities extend `BaseSecureActivity` vs
which sensitive screens don't), not adoption. **LexiForge and Tagger:** zero
hits for either call — no tapjacking control exists in either app; Pack 6
§6.2 is new work for the orb/persona screens (LexiForge) and the vault
approval screens (Tagger, native side). **IndiOSINT manifest, verified in
this clone:** 4 activities declared (Splash, Research, ResearchSettings,
Vault) and **0 services** — the Kotlin audit's manifest gap persists for
services in this clone. But the permissions half has moved: the manifest now
declares `CAMERA`, `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`,
`RECORD_AUDIO`, `USE_BIOMETRIC`, and `HIDE_OVERLAY_WINDOWS` — the SEC-M5
"code requests it, manifest doesn't declare it" half appears addressed at
the manifest level in this clone (re-verify on main HEAD; the clone sits on
the Sensors handbook branch, not main).

### 6.3 IPC attack surface & Play Console remediation table

| IPC Vulnerability | How Attackers Exploit It | Hardened Fix |
|---|---|---|
| Intent Redirection | Pass private internal Activity inside exported extra | Never forward nested Intents; check `callingActivity` |
| Implicit Broadcast | Eavesdrop on `sendBroadcast(Intent("…"))` | Set explicit `setPackage(packageName)` or use Flows |
| Provider SQLi | Inject `1=1` into selection / projection | Use `SQLiteQueryBuilder.setStrict(true)` + args |
| StrandHogg / Task | Hijack backstack via `taskAffinity` | Keep default `taskAffinity=""` + `launchMode="singleTop"` |

→ **Glenn — the Provider SQLi row is IndiOSINT-adjacent:** any
`ContentProvider` query path that takes caller-supplied selection args needs
`setStrict(true)`; the Room/FTS5 query paths are parameterized already, but
a provider surface was not verified in this read — worth a grep before the
next audit. **StrandHogg row:** Tagger's `MainActivity` already runs
`launchMode="singleTop"` (verified in the manifest); LexiForge's single
activity was not checked for `taskAffinity` — the default is empty unless
overridden, which is the compliant side.

### 6.4 Call it by name — IPC & deep link vocab

| Term | Meaning |
|---|---|
| Verified Links | `autoVerify="true"` + `assetlinks.json` — only verified HTTPS App Links |
| Overlay Shield | `window.setHideOverlayWindows(true)` (API 31+, needs the manifest permission) |
| Touch Guard | `filterTouchesWhenObscured = true` — reject taps delivered while obscured |
| Safe Provider | `SQLiteQueryBuilder.setStrict(true)` |

---

## Pack 7 — NDK Memory Safety, JNI & ELF

### 7.1 Mandatory CMake compiler & linker hardening flags

Every native `.so` library shipped in an Android AAB (Oboe, llama.cpp,
whisper.cpp, SQLite extensions) should enable stack canaries, fortified
libc checks, Full RELRO, NX stack, and 16 KB ELF page alignment.

```cmake
# CMakeLists.txt — Hardened NDK C++20 release flags + 16 KB page alignment
target_compile_options(native_engine PRIVATE
    -Wall -Wextra -Werror=format-security
    -fstack-protector-strong
    -D_FORTIFY_SOURCE=2
    -fPIE
)
target_link_options(native_engine PRIVATE
    -Wl,-z,relro -Wl,-z,now        # Full RELRO (read-only GOT after load)
    -Wl,-z,noexecstack             # Non-executable stack (NX)
    -Wl,-z,max-page-size=16384     # Mandatory Play Store 16 KB ELF alignment
)
```

→ **Glenn — this is the first 16 KB coverage in THIS set, and it matches the
Gradle book exactly:** `-Wl,-z,max-page-size=16384` is the flag the Gradle
book prescribes for NDK r27 (pass it explicitly) and r28+ (default, verify
with a `readelf` gate). **LexiForge is the direct hit:** `ndkVersion
"27.0.12077973"` (r27 — flag required, absent), zero
`max-page-size`/`relro`/`stack-protector`/`fortify` hits anywhere in the
build — K1's fix shape, now with the exact flags. **IndiOSINT:** real native
code present (`llama_bridge.cpp`, `security_core.cpp` + vendored llama.cpp)
— the flags apply to its native build; whether its CMakeLists sets them was
not verified in this read. **Tagger:** FFmpegKit ships as prebuilt AARs —
the RELRO/16 KB flags cannot be applied to a prebuilt `.so` unless it is
rebuilt; the `readelf` check (§7.3) is the applicable half, and the 16 KB
case there is the prebuilt-AAR warning, not the NDK pin rule.

### 7.2 Defensive JNI boundary checks

JNI does not throw C++ exceptions on null arrays or out-of-bounds indices —
it aborts the entire JVM with SIGSEGV. Validate null pointers and cap buffer
lengths before allocating, prefer `GetByteArrayRegion` over pinned raw
pointers, and always check `env->ExceptionCheck()` after calling back into
Java/Kotlin.

```cpp
// Safe JNI boundary: validate lengths, copy cleanly, and check pending Java exceptions
extern "C" JNIEXPORT jint JNICALL
Java_com_studio_NativeBridge_processBuffer(JNIEnv* env, jobject, jbyteArray input)
{
    if (!input) return -1;
    const jsize len = env->GetArrayLength(input);
    if (len <= 0 || len > 1024 * 1024) return -2; // Hard upper bound prevents heap OOM
    std::vector<uint8_t> buf(static_cast<size_t>(len));
    env->GetByteArrayRegion(input, 0, len, reinterpret_cast<jbyte*>(buf.data()));
    if (env->ExceptionCheck()) { env->ExceptionClear(); return -3; }
    return run_safe_dsp(buf.data(), buf.size());
}
```

Notes: `Java_com_studio_NativeBridge_processBuffer` is the book's generic
example name (`com.studio` is not one of Glenn's packages — substitute the
real JNI package). The 1 MB hard cap is the book's example bound, not a
platform rule — pick the cap per bridge (audio buffers are small; model
blobs are not passed this way).

### 7.3 Native sanitizer & binary verification toolkit

| Tool / Check | What It Catches | When to Run |
|---|---|---|
| HWASan / ASan | Use-after-free, heap buffer overflows in C++ | Debug/CI builds on arm64 Android 14+ devices |
| UBSan | Signed integer overflow, misaligned pointers | Desktop CTest + NDK unit tests |
| `readelf -lW / -d` | Verifies `BIND_NOW`, `GNU_RELRO`, `0x4000` align | Automated CI gate on release `.so` |
| `strings lib*.so` | Accidental hardcoded keys or debug paths | Pre-release binary audit |

→ **Glenn — the `strings lib*.so` row is a second scanner for the SEC-H1
class:** a hardcoded PSK or bearer baked into a `.so` survives every source
grep; the binary audit is the check that catches it. **TCS-adjacent (not
Android):** these are CMake flags — the same flags apply in principle to
the TCS desktop C++ build, but the book is Android-NDK scoped; do not cite
it as a TCS source. **HWASan note:** the book says Android 14+ arm64;
HWASan needs a HWASan-enabled device/build, not just any Android 14 phone.

### 7.4 Call it by name — native NDK vocab

| Term | Meaning |
|---|---|
| Full RELRO | `-Wl,-z,relro -Wl,-z,now` — GOT made read-only after load |
| Stack Canary | `-fstack-protector-strong` |
| JNI Guard | `env->ExceptionCheck()` + bounds cap |
| ARM64 Sanitizer | HWASan (hardware-assisted ASan) |

---

## Pack 8 — OAuth2 PKCE, Passkeys & Sessions

### 8.1 Passkeys with Jetpack Credential Manager

Passkeys eliminate password reuse and phishing by binding an asymmetric
WebAuthn keypair to your verified domain (`assetlinks.json`). Always generate
a fresh cryptographic challenge on your server and verify the returned
assertion server-side.

```kotlin
val credentialManager = CredentialManager.create(context)
val request = GetCredentialRequest(
    listOf(GetPublicKeyCredentialOption(requestJson = serverChallengeJson))
)
val result = credentialManager.getCredential(activityContext, request)
when (val cred = result.credential) {
    is PublicKeyCredential -> api.verifyPasskeyAssertion(cred.authenticationResponseJson)
    else -> error("Unsupported credential type")
}
```

### 8.2 OAuth2 / OIDC on Android (RFC 8252 rules)

**Never use WebView for OAuth2.** Embedded WebView exposes user credentials
to the host app and is blocked by Google/major IdPs. Always use Chrome
Custom Tabs (via AppAuth-Android) with PKCE (S256) and zero embedded client
secrets. **Short-lived access + rotating refresh:** keep access tokens in
memory only (5–15 min TTL). Persist refresh tokens encrypted with Google
Tink + Keystore, rotate on every refresh, and revoke server-side + wipe
local Tink keyset on logout.

→ **Glenn — the "never WebView for OAuth" row is the check on Tagger's
pCloud flow and IndiOSINT's FamilySearch WebView:** IndiOSINT's `InAppBrowser`
is a general web lens (allowlisted hosts, no JS bridges), not an OAuth login
— the book's rule governs OAuth logins specifically, so it does not condemn
the lens; but any OAuth authorization that currently happens inside that
WebView must move to Custom Tabs + PKCE. Tagger's pCloud OAuth flow was not
verified against this row in this read — worth a check before the next
audit. **Passkeys:** no repo has user accounts with a server that could
issue challenges — Pack 8 §8.1 is new-scope everywhere, not a description.
The server-side half of every §8.1/§8.2 control presumes a backend; Glenn's
apps are offline-first except the Mantle sync host (pinned, fail-closed).

**CORRECTION (WO-FOLDINS-SAF-OAUTH, 6 Dec 2026 — supersedes the "must move to Custom Tabs + PKCE" sentence above):** no OAuth authorization happens inside the lens at all — verified at main `45072b1`: zero `CustomTabs`/`AppAuth` hits in the whole app tree, and every sign-in is a first-party username/password form on an allowlisted host. Custom Tabs is a forbidden escape in this repo (`docs/assets/ESCAPE_AUDIT.md:12`, "NO Custom Tabs"), so the "must move" instruction cannot be followed and must not be cited as an open item. The §8.2 rule still governs any future OAuth client correctly; it simply has no client to govern today. See §8.6.

### 8.3 Single-flight OkHttp refresh Authenticator (zero race logout)

```kotlin
class SingleFlightAuthenticator(private val store: TokenStore) : Authenticator {
    private val lock = Any()
    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponseCount() >= 2) return null
        synchronized(lock) {
            val failedToken = response.request.header("Authorization")
            val latest = store.currentAccessToken()
            val fresh = if ("Bearer $latest" != failedToken) latest else
                store.refreshSync() ?: return null
            return response.request.newBuilder().header("Authorization", "Bearer $fresh").build()
        }
    }
}
```

**OkHttp Authenticator race-condition trap:** when 5 parallel API calls
return 401 Unauthorized simultaneously, an unsynchronized OkHttp
Authenticator fires 5 refresh requests — triggering refresh-token reuse
detection and logging the user out. Guard token refresh with a single Mutex
and compare the failed request's token against the latest token before
refreshing.

Precision note: the book calls it a "Mutex" but the snippet uses
`synchronized(lock)` — a JVM monitor, not `kotlinx.coroutines.sync.Mutex`.
That is correct, not a bug: `Authenticator.authenticate` is synchronous
blocking API, so a coroutine Mutex would be wrong there; the JVM monitor is
the right primitive. `response.priorResponseCount()` is the real OkHttp API
(returns the number of prior responses — the `>= 2` cap stops infinite
retry loops).

### 8.4 Session & token storage risk matrix

| Token / Secret | Safe Location | Never Put Here |
|---|---|---|
| OAuth Access Token | In-memory state (5–15 min TTL) | Plaintext SharedPreferences / Room |
| Refresh Token | DataStore encrypted via Tink + Keystore | `BuildConfig`, logs, or cloud backup |
| OAuth Client Secret | Backend BFF server only (not on mobile!) | APK resources, `strings.xml`, or JNI |
| User BYOK API Key | Tink `AndroidKeysetManager` + Keystore | Plaintext JSON config or clipboard |

→ **Glenn — the "OAuth Client Secret: backend BFF only" row is the Pack 1
rule restated for OAuth, and it is the fix shape for SEC-H2's bearer half:**
a pairing-derived secret (Glenn's decision) is the mobile-side answer where
no backend exists; a hardcoded bearer literal is never the answer. **SEC-H2
status, verified in this clone:** the cleartext half is still live —
`SovereignNodeService.kt:5995` builds `http://${endpoint.host}:${endpoint.port}/v1/chat/completions`
over `linkLocalOllamaClient` — and the bearer literal in the file now reads
`"Bearer <redacted>"`, i.e. the placeholder string itself. That needs a live
read before any claim about the bearer half: either the real secret moved to
a derived/pairing store (Glenn's decision) and this line is a dead
placeholder, or the placeholder broke Ollama auth. Do not close SEC-H2 on
either half from this read.

### 8.5 Call it by name — identity & session vocab

| Term | Meaning |
|---|---|
| Passkeys API | `androidx.credentials.CredentialManager` |
| OAuth2 Mobile | Custom Tabs + PKCE (S256) (RFC 8252) |
| Refresh Guard | Single-flight Mutex in Authenticator (JVM `synchronized` — see §8.3 note) |
| Zero Client Secret | Public OAuth client (no secret in APK) |

### 8.6 WebView-only OAuth — IndiOSINT repo constraint (fold-in, WO-FOLDINS-SAF-OAUTH, 6 Dec 2026)

§8.2 as printed prescribes Chrome Custom Tabs + PKCE (RFC 8252) and forbids WebView for OAuth2. **In this repo that prescription is reversed by a standing rule: Custom Tabs is a forbidden escape** (`docs/assets/ESCAPE_AUDIT.md:12`; zero `CustomTabs`/`AppAuth` hits in the whole app tree, verified 6 Dec 2026). A builder following §8.2 as printed would violate the escape rule. The repo's shape, verified in code at main `45072b1`:

**There is no OAuth client in this app.** No authorization-code flow, no AppAuth, no Custom Tabs, no refresh-token store for an IdP. Every sign-in is a first-party username/password form on an allowlisted host, inside the built-in WebView lens (`ui/browser/InAppBrowser.kt`, `ui/browser/BrowserPolicy.kt`): FamilySearch (`familysearch.org`) and Login.gov (`secure.login.gov`). PKCE, redirect-URI validation, and token storage (§8.2–§8.4) are N/A — there is no OAuth client to apply them to. If a future feature needs a real OAuth client flow, it needs its own Glenn decision plus an escape-audit review; it cannot silently adopt §8.2.

**Call it by name:** `BrowserPolicy.ALLOWED_HOSTS` · `classifyUrl` · `GOOGLE_OAUTH` intercept · `clearLensSession` (idempotent) · `removeAllCookies + clearCache(true) + WebStorage.deleteAllData()` · `allowFileAccess = false` · `MIXED_CONTENT_NEVER_ALLOW`

**The allowlist is the whole security model** (`BrowserPolicy.kt`): exactly four hosts — `glorecords.blm.gov`, `catalog.archives.gov`, `familysearch.org`, `secure.login.gov`. HTTPS only; exact host or exact subdomain match (a substring match would admit `evil-familysearch.org` and is never used); userinfo, non-default ports, backslashes, and control characters fail closed. No free-text URL input anywhere in the lens UI — arrival is only via app-generated deep links or in-page navigation. No "open anyway" bypass in v1; off-allowlist navigation shows the in-app block state.

**Google OAuth is intercepted, never loaded:** Google refuses embedded user-agents (`403 disallowed_useragent`), so `BrowserPolicy` classifies `accounts.google.com` as `GOOGLE_OAUTH` and the lens intercepts it with an explanation instead of showing Google's error page. FamilySearch sign-in inside the lens is username/password — never "Continue with Google".

**Sessions are app-scoped and end when the lens closes** (`InAppBrowser.kt`): `clearLensSession` removes all cookies (session and persistent), clears WebView disk + memory cache, and deletes all DOM storage. It runs on lens close (both `AndroidView.onRelease` and the screen's `onDispose` — whichever runs first wins) AND on session lock; it is idempotent, safe to call twice. The lifecycle observer pauses/resumes the WebView and flushes cookies on pause. WebSettings are set explicitly per load: `allowFileAccess = false`, `allowContentAccess = false`, `allowFileAccessFromFileURLs = false`, `allowUniversalAccessFromFileURLs = false`, `mixedContentMode = MIXED_CONTENT_NEVER_ALLOW`, `safeBrowsingEnabled = true`, geolocation off; JavaScript is set per-host immediately before each load (`jsEnabledFor` — the platform has no per-origin JS toggle). No JS bridges exist in the lens.

**Session conduct (Glenn's standing rule, 11 Nov 2026 — human behavior, not code):** browser work in FamilySearch, BLM GLO, and Login.gov is deliberately slow and human-like — one action at a time, pauses between actions, no rapid-fire clicks, no many-tabs. On any bot check, CAPTCHA, rate warning, or human-verification prompt: STOP and report — never push through. Getting the accounts flagged or blocked is never worth the speed. Sessions are read-only unless Glenn approves a specific write.

---

## Pack 9 — Security Testing, R8 & SHA-Pinned CI

### 9.1 Strip debug logs & archive R8 mapping files

Always ship release builds with `isMinifyEnabled = true` and
`isShrinkResources = true`, strip `Log.v/d/i` calls via R8 rules so
stack/token debug prints never reach production, and upload `mapping.txt`
to Play Console / CI artifacts.

```proguard
# proguard-rules.pro — Strip debug logs from release bytecode completely
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
```

(Same rule as Pack 3 §3.2 — repeated here as the CI-gate half. The `i(...)`
line caveat stands: it strips INFO logs too.)

### 9.2 Automated security CI gate (SHA-pinned, zero mawk traps)

Catch regressions before merge: block `usesCleartextTraffic="true"` or
`allowBackup="true"` in `src/main/AndroidManifest.xml`, run Android Lint
security rules, and pin every GitHub Action by immutable 40-char commit SHA.

```yaml
name: android-security-gate
on: [push, pull_request]
permissions:
  contents: read
jobs:
  sec-audit:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@11bd71901bbe5b1630ceea73d27597364c9af683 # v4.2.2 (SHA-pinned)
      - name: Static secret & manifest guard (portable Python)
        run: |
           python3 -c '
           import pathlib, sys
           m = pathlib.Path("app/src/main/AndroidManifest.xml").read_text()
           assert "usesCleartextTraffic=\"true\"" not in m, "Cleartext enabled in main manifest!"
           assert "allowBackup=\"true\"" not in m, "allowBackup enabled in main manifest!"
           '
      - name: Lint & Release R8 Build
        run: ./gradlew lintRelease assembleRelease
```

Notes on the template as printed:
- The checkout SHA `11bd71901bbe5b1630ceea73d27597364c9af683` is the real
  v4.2.2 SHA (already verified in the Python book, C4) — safe to copy.
- **"Zero mawk Traps" is the point of the Python guard:** the check is
  portable Python, not awk — it answers the Gradle book's Pack 6
  `strtonum()`/mawk trap directly. Do not rewrite it in awk.
- The template has **no `paths:` filter and no `concurrency:
  cancel-in-progress`** — the same two gaps as the Gradle book's Pack 9
  workflow. Add both when adopting.
- The template runs `lintRelease assembleRelease` — the build half LexiForge
  CI lacks (see below).

→ **Glenn — this is the CI-gate pack, and it lands on the two known CI
gaps:** **LexiForge K2:** `.github/workflows/ci.yml` runs only
`./gradlew :app:testDebugUnitTest` — no `assembleRelease`, no lint, no
`apksigner`, no manifest gate — and every action is tag-pinned
(`checkout@v4`, `setup-python@v5`, `setup-java@v4`,
`android-actions/setup-android@v3`, `gradle/actions/setup-gradle@v4`).
Pack 9's template is the K2 fix shape (with the `paths:`/`concurrency`
additions above; workflow-file changes are token-blocked for this VM —
draft-from-here, Glenn applies it, same as the Tagger M7 patch).
**IndiOSINT:** the leak-scan gate is genuinely in CI
(`.github/workflows/android.yml:49` — `python tools/leak_scan.py --base
"$base" --no-untracked`) but still runs with `--no-untracked`, so untracked
files escape CI; the 4-pack's `--untracked` fix stands. **Tagger:** the M7
workflow gap (no CI for non-main-base PRs, patch at
`~/workspace/tagger-prs/audit-fixes/m7-workflow.patch`, unpushable from this
VM) is the CI-side equivalent — the gate exists but doesn't run where the
work happens.

### 9.3 Pre-release hostile APK self-audit commands (OWASP MASVS)

| Audit Check | Command / Tool | Pass Condition |
|---|---|---|
| Manifest Surface | `aapt2 dump xmltree app.apk AndroidManifest.xml` | Zero unintended `exported=true` |
| APK Signature | `apksigner verify --verbose app-release.apk` | v2 + v3 scheme verified |
| Hardcoded Secrets | `gitleaks detect` / `semgrep --config p/android` | 0 leaked keys/tokens |
| Decompiled Code | `jadx -d out app-release.apk` | Obfuscated, no `Log.d` / URLs |
| ELF Security | `readelf -lW lib/*.so` | RELRO + NX + `0x4000` align |

→ **Glenn — the manifest-surface row is the CI version of the Kotlin
audit's manifest finding:** `aapt2 dump xmltree` on the built APK catches
the manifest/code drift (undeclared activities/services) that source review
missed in IndiOSINT — run it on the artifact, not the source. **The
`gitleaks`/`semgrep p/android` row is the second scanner for the SEC-H1/H2
class** alongside `tools/leak_scan.py` — note the scanner-pattern lesson
from SEC-M6: a scanner only catches what its patterns name
(`passphrase|psk|bearer` + `Authorization` had to be added to leak_scan.py
by hand; see the correction).

### 9.4 Call it by name — security CI vocab

| Term | Meaning |
|---|---|
| Standard Baseline | OWASP MASVS / MASTG |
| Static Analysis | Semgrep (`p/android`) + Gitleaks |
| Signature Verify | `apksigner verify --verbose` |
| R8 Log Strip | `-assumenosideeffects android.util.Log` |

---

## Pack 10 — Threat-Surface Gallery, Superset Decoder & Master Index

### 10.1 Visual Android threat-surface map (4 hardening zones)

A boxed diagram (Pack 10 p. 1 — reconstructed from a scrambled extraction; the
four zones and their kill-lines are verbatim, the layout is not):

| Zone | Pack | Contents | Kills |
|---|---|---|---|
| 1. Secrets & Keystore Vault | 1 | TEE/HW, Tink AES256-GCM + AAD, `SecureRandom` + HMAC-SHA256, zero hardcoded keys, zero Base64/XOR | Hardcoded secrets, reversible codes & weak crypto findings |
| 2. Network & LAN TLS Shield | 2 | `src/main` (Release): `cleartext=false`, MODERN_TLS + SPKI; `src/debug` (Dev): `debug-overrides`, `mkcert` / redact | Cleartext LAN traffic, MITM CAs & token log leaks |
| 3. Manifest, IPC & File Sandbox | 3 | `exported=false`, `FLAG_IMMUTABLE`, `FLAG_SECURE`, `allowBackup=false`, `FileProvider`, `canonicalFile` | Hijacked intents, backup extraction & ZIP-slip traversal |
| 4. R8 Strip & CI Release Gate | 3 | `isMinifyEnabled=true`, strip `Log.d` / `Log.v`, CI gate: `lintVitalRelease` + `apkanalyzer manifest` | (Verifies the built release APK before anything ships to device) |

### 10.2 "What Do I Call That?" — audit SEC-finding decoder (20 rows, superset)

The shared remediation reference for recurring audit SEC findings. Every row
maps a finding class to its exact fix.

| # | Recurring Audit SEC Finding | Shared Hardened Fix | Pack |
|---|---|---|---|
| 1 | Hardcoded API key / secret in Kotlin or `BuildConfig` | Backend proxy or user BYOK wrapped with Tink + Keystore | 1 |
| 2 | Reversible unlock/pairing code (Base64, hex, XOR) | 256-bit `SecureRandom` token or Ed25519/HMAC verify | 1 |
| 3 | Deprecated `EncryptedSharedPreferences` or AES/ECB | Google Tink AES256_GCM + `AndroidKeysetManager` | 1 |
| 4 | Weak password/PIN hash (MD5, SHA-1, unsalted) | Argon2id or `PBKDF2WithHmacSHA256` + random salt | 1 |
| 5 | Timing leak comparing tokens/HMACs with `==` | `MessageDigest.isEqual(computed, expected)` | 1 |
| 6 | Global `android:usesCleartextTraffic="true"` | Set false in `src/main` + strict `network_security_config` | 2 |
| 7 | Cleartext LAN bridge (`http://192.168.x.x`) | LAN HTTPS + pinned local CA, or isolate to `src/debug/` | 2 |
| 8 | `TrustAllCerts` / `hostnameVerifier { true }` | Remove bypass; use MODERN_TLS + dual SPKI pins | 2 |
| 9 | Bearer token / cookie leaked in OkHttp logs | Debug-only interceptor + `redactHeader("Authorization")` | 2 |
| 10 | WebView `file://` read or open redirect deep link | Disable file/content access; exact https + host allowlist | 2 |
| 11 | Internal Service/Receiver accidentally exported | `android:exported="false"` or signature permission | 3 |
| 12 | Mutable PendingIntent or `allowBackup="true"` | `FLAG_IMMUTABLE` + `allowBackup="false"` + rules | 3 |
| 13 | ZIP-slip / path traversal or release `Log.d` leaks | `canonicalFile` containment + R8 `-assumenosideeffects` | 3 |
| 14 | Boolean-only BiometricPrompt (Frida-bypassable) | Bind Keystore key to `BIOMETRIC_STRONG` + `CryptoObject` | 4 |
| 15 | Plaintext sensitive Room DB or Recents screenshot | SQLCipher + Keystore key + `FLAG_SECURE` + `EXTRA_IS_SENSITIVE` | 5 |
| 16 | Nested Intent Redirection or overlay Tapjacking | Never forward raw Intent extras; `setHideOverlayWindows(true)` | 6 |
| 17 | Unhardened NDK `.so` or unchecked JNI buffer | Full RELRO + stack canary + 16 KB align + JNI bounds cap | 7 |
| 18 | OAuth login inside WebView or secret in APK | Chrome Custom Tabs + PKCE (S256) or Passkeys (Credential Mgr) | 8 |
| 19 | Parallel 401 refresh race logging user out | Single-flight Mutex inside OkHttp Authenticator | 8 |
| 20 | Mutable GitHub Actions tags or unverified release APK | 40-char SHA pins + `apksigner verify` + manifest CI gate | 9 |

Rows 1–13 are the 4-pack's decoder, preserved verbatim. Rows 14–20 are the
new Packs 4–9 rows — the superset is a strict superset, unlike the Graphics
10-pack's decoder, which dropped rows (see the Graphics notes §10.7).

→ **Glenn — this decoder is a direct map onto his open audit findings:**
row 1 → IndiOSINT SEC-H1 (hardcoded PSK) and SEC-H2 (hardcoded bearer),
Tagger SEC1 residual (`LEGACY_PHASE38_SECRET`); row 2 → IndiOSINT SEC-H4
(reversible kinship code, Glenn's decision); row 4 → the PBKDF2/Argon2id
choice (§1.3 caveat — Argon2id needs a library on Android); row 5 → the
constant-time rule (§1.4); row 7 → IndiOSINT SEC-H2 + Pathfinder Ollama LAN
hop (port 11450); row 9 → OkHttp logging discipline in IndiOSINT/Tagger;
row 10 → IndiOSINT SEC-M1/M2 WebView residuals; row 11 → exported-component
audits in all four repos; row 12 → IndiOSINT `allowBackup="false"` (already
compliant) and the Tagger D6 backup gap; row 13 → ZIP-slip guards anywhere
Glenn's apps extract archives or write files from untrusted names; **row 14
→ the boolean-only biometric anti-pattern — IndiOSINT already implements the
CryptoObject side, so this row is a verification check there, not a fix;
row 15 → IndiOSINT SEC-H3 (SQLCipher passphrase retention) + FLAG_SECURE on
vault screens; row 16 → tapjacking — already implemented in IndiOSINT's
`BaseSecureActivity`, new work in LexiForge/Tagger; row 17 → LexiForge K1
(16 KB ELF) + IndiOSINT's native `.so` surface; row 18 → Tagger pCloud OAuth
+ IndiOSINT FamilySearch WebView (OAuth-in-WebView check); row 19 → any
OkHttp token-refresh path (unverified in all repos — worth a grep); row 20
→ LexiForge K2 + Tagger M7 + IndiOSINT leak-scan `--untracked` (the CI-gate
row).** The decoder is the fastest triage tool in the set — paste a finding,
read its row, apply the fix.

### 10.3 Copy-ready SEC remediation prompt templates

Paste these directly into a coding agent so it applies the handbook's fixes
instead of inventing its own. (Verbatim from Pack 4 pp. 1–2.)

**TEMPLATE A — FIX HARDCODED SECRETS & REVERSIBLE CODES (PACK 1)**
> "Audit this Android module for hardcoded secrets, BuildConfig keys, Base64/XOR
> reversible codes, weak hashes, and non-CSPRNG tokens. Replace local secret
> storage with Google Tink AES256_GCM backed by AndroidKeysetManager (android-
> keystore://), generate tokens with 32-byte SecureRandom, and verify HMACs with
> MessageDigest.isEqual()."

**TEMPLATE B — FIX CLEARTEXT LAN TRAFFIC & OKHTTP HARDENING (PACK 2)**
> "Remove global usesCleartextTraffic='true' from src/main/AndroidManifest.xml and
> enforce cleartextTrafficPermitted='false' with system-only trust anchors in
> res/xml/network_security_config.xml. Move any local LAN/mkcert exceptions
> strictly to src/debug/, configure OkHttp with ConnectionSpec.MODERN_TLS, and gate
> redacted HttpLoggingInterceptor behind BuildConfig.DEBUG."

**TEMPLATE C — LOCK MANIFEST, IPC, PATHS & R8 RELEASE GATE (PACK 3)**
> "Harden AndroidManifest.xml and release Gradle config: set allowBackup='false'
> with dataExtractionRules, audit every component for android:exported='false',
> switch PendingIntents to FLAG_IMMUTABLE, add canonicalFile path-traversal guards
> to file/ZIP extractors, enable R8 minify + Log.d/v stripping in proguard-
> rules.pro, and verify with lintVitalRelease."

Caveat on Template B: it says "move any local LAN/mkcert exceptions strictly to
`src/debug/`" — that is the handbook's preferred shape, but it is not the only
compliant shape. A TLS-wrapped LAN hub (pinned local CA, the P10.3 pattern
IndiOSINT already uses for tiles) is equally compliant in `src/main/` and is
the better fit where the LAN hub must work in release builds (Pathfinder's
Ollama GM, IndiOSINT's Hub). Do not let the template's wording push a
release-needed LAN feature into `src/debug/` where it cannot ship.

### 10.4 Ten-pack master index (quick-jump map)

- **Pack 1:** Zero-hardcoded-secrets & TEE/StrongBox Keystore flow; Google Tink
  AES256_GCM + AAD (replacing deprecated prefs); fixing reversible Base64/XOR
  codes & weak hashes; 256-bit `SecureRandom` tokens &
  `MessageDigest.isEqual()`.
- **Pack 2:** Strict `network_security_config.xml` & `debug-overrides`;
  isolating LAN dev hubs from release HTTPS policy; OkHttp MODERN_TLS, dual
  SPKI pins & header redaction; WebView file-access lockdown & exact host
  allowlists.
- **Pack 3:** `exported="false"`, `allowBackup="false"` & extraction rules;
  `FLAG_IMMUTABLE`, `FileProvider` & `FLAG_SECURE`; `canonicalFile` ZIP-slip /
  path-traversal guard; R8 `-assumenosideeffects` log stripping & CI APK checks.
- **Pack 4:** Class 3 `CryptoObject` biometric gate (never boolean-only);
  StrongBox→TEE fallback, `setInvalidatedByBiometricEnrollment`, key
  attestation, Play Integrity (server-verified).
- **Pack 5:** Room SQLCipher + Keystore passphrase + `fill(0)` zeroize;
  `FLAG_SECURE`, `EXTRA_IS_SENSITIVE` clipboard, Tink `StreamingAead` temp
  exports, EXIF GPS strip, narrow `FileProvider` roots.
- **Pack 6:** Verified App Links + `assetlinks.json`; never forward nested
  Intents; `setHideOverlayWindows(true)` + `filterTouchesWhenObscured`;
  `SQLiteQueryBuilder.setStrict(true)`; StrandHogg/taskAffinity.
- **Pack 7:** Full RELRO + NX + 16 KB ELF align; `-fstack-protector-strong`,
  `-D_FORTIFY_SOURCE=2`; JNI null/bounds guard + 1 MB cap; HWASan/ASan/UBSan;
  `readelf` CI gate.
- **Pack 8:** Credential Manager passkeys; Custom Tabs + PKCE (S256) via
  AppAuth; access tokens in-memory only (5–15 min); Tink-encrypted rotating
  refresh tokens; single-flight OkHttp Authenticator.
- **Pack 9:** OWASP MASVS self-audit; R8 log strip + `mapping.txt` archive;
  SHA-pinned CI gate (portable Python manifest guard); `apksigner verify`;
  gitleaks + semgrep `p/android`; jadx; `readelf`.
- **Pack 10:** 4 defense-in-depth layers; 20-row superset SEC decoder;
  2 new prompt templates (vault + hostile audit); Top 8 Golden Rules.

### 10.5 Top 8 Golden Rules for zero-SEC release builds

1. **Zero Secrets in APKs:** Treat every string in DEX, resources, or `.so` as public.
2. **Tink + Keystore Only:** Use AES256_GCM with hardware KEK; never roll custom crypto.
3. **No Reversible Codes:** Replace Base64/XOR tricks with `SecureRandom` or HMAC-SHA256.
4. **Zero Release Cleartext:** Default-deny HTTP in `src/main`; isolate LAN dev to `src/debug`.
5. **Dual-Pin & Redact:** Always ship a backup SPKI pin and redact `Authorization` logs.
6. **Default-Closed IPC:** Set `exported="false"` and `FLAG_IMMUTABLE` everywhere.
7. **Canonicalize Paths:** Guard every external/ZIP filename with `canonicalFile` checks.
8. **Audit the Built APK:** Run `lintVitalRelease` + manifest inspection in CI before shipping.

Rule 4's "isolate LAN dev to `src/debug`" carries the same caveat as Template B
(§10.3): a TLS-wrapped LAN hub is a compliant `src/main/` alternative where the
LAN feature must ship in release.

### 10.6 Four defense-in-depth Android security layers (Pack 10 p. 1)

A boxed diagram (reconstructed from a scrambled extraction; the four layers
and their pack mappings are verbatim, the layout is not):

| Layer | Name | Contents | Packs |
|---|---|---|---|
| A | Hardware-Locked Local Vault | Tink + Keystore/StrongBox + Biometric CryptoObject + SQLCipher | 1 + 4 + 5 |
| B | Hardened Network & Identity Stack | MODERN_TLS + SPKI Pins + Passkeys / PKCE + Mutex Refresh | 2 + 8 + 5 |
| C | Zero-Leak IPC, Deep Links & NDK | `exported=false` + App Links + Tapjack Guard + Full RELRO/16KB | 3 + 6 + 7 |
| D | Release Self-Audit & SHA-Pinned CI | R8 Log Strip + apksigner + Semgrep/Gitleaks + MASVS Gate | 3 + 7 + 9 |

Note the layering: Pack 5 appears in both A (SQLCipher vault) and B (the
book lists it under the network/identity layer too — the privacy half:
FLAG_SECURE/EXTRA_IS_SENSITIVE travels with the identity stack). Layer C is
where the 16 KB story lands in this set (via Pack 7), and Layer D is where
the SHA-pinned CI from Pack 9 meets the R8/ELF checks from Packs 3 and 7.

### 10.7 New copy-ready prompts (Pack 10 pp. 2–3)

In addition to Templates A–C (§10.3, the 4-pack's three). Verbatim from
Pack 10.

**TEMPLATE 1 — HARDWARE-LOCKED VAULT + SQLCIPHER + SCREEN PRIVACY (PACKS 1, 4, 5)**
> "Harden this Android Kotlin app's local vault: wrap the 32-byte SQLCipher Room
> passphrase with Google Tink AES256_GCM + AndroidKeysetManager, gate unlock behind
> BiometricPrompt + CryptoObject (BIOMETRIC_STRONG with StrongBox -> TEE fallback), apply
> FLAG_SECURE on vault screens, zeroize key ByteArrays in finally, and mark copied tokens with
> EXTRA_IS_SENSITIVE."

Caveat: the "zeroize key ByteArrays in finally" clause carries the §5.1
correction — for a passphrase handed to a `SupportFactory` that retains it,
the `finally` wipe reproduces IndiOSINT's confirmed SEC-H3 bug. Strip that
clause (or scope it to caller-owned arrays) before pasting Template 1 onto
IndiOSINT.

**TEMPLATE 2 — HOSTILE READ-ONLY ANDROID SECURITY AUDIT PROMPT (PACKS 1–9)**
> "Audit this Android repo's Manifest, IPC, and NDK surface against Packs 1–9: flag
> usesCleartextTraffic=\"true\" or allowBackup=\"true\" in src/main, unintended
> exported=true, mutable PendingIntents, Intent Redirection, missing filterTouchesWhenObscured,
> missing -Wl,-z,relro,-z,now / 16 KB ELF alignment, and mutable GitHub Actions tags
> (require 40-char SHAs)."

Template 2 is the audit-restart prompt for this set: it names the manifest,
IPC, and NDK surface (not the crypto or network packs — those have Templates
A and B). Note it does not name the SQLCipher zeroize, the biometric
CryptoObject, or the single-flight Authenticator — pair it with Template 1
for the vault half.

---

## Per-repo application (where each pack lands hardest)

### IndiOSINT — strongest fit in the whole set, all 10 packs

- **Pack 1 (unchanged):** SEC-H1 hardcoded PSK (`LocalAirwayTransport.kt:423,
  460` — `.setPskPassphrase(DATA_PATH_PASSPHRASE)` still live in this clone;
  `SessionKeyLifecycle.kt` exists with per-session modes, but the transport
  call sites still pass the static constant — whether per-session derivation
  is wired in is unverified from this read), SEC-H2 hardcoded bearer (see
  Pack 8), SEC-H4 reversible kinship code (Glenn's decision; `KinshipCodeEngine.
  kt` still uses a deterministic non-cryptographic `placeHash` — FNV-style
  char loop with prime seed `1125899906842597L` — no HMAC/salt landed yet),
  SEC-H3 passphrase wipe (see Pack 5), SEC-M6 leak-scan gaps (scanner half
  LANDED — see Pack 9), SEC-M4 Carto key in query string (Glenn's call).
  Keystore AES-256-GCM already in place via `SecureStorageManager`; Tink is
  the wrapper, not the missing piece.
- **Pack 2 (unchanged):** SEC-H2 cleartext LAN Ollama hop + the "global
  cleartext ban doesn't cover OkHttp" correction (still stands);
  SEC-M1/M2 WebView session/redirect residuals; pinned fail-closed hosts
  already in place (`sync.sovereignmantle.com`, Hub `169.254.11.10:8793`).
- **Pack 3 (unchanged):** `allowBackup="false"` already compliant;
  `noBackupFilesDir` for key material + Rosetta preview temp file (SEC-M7);
  SEC-M3 drop URI strings from declarations; manifest now declares CAMERA,
  location, RECORD_AUDIO, USE_BIOMETRIC, HIDE_OVERLAY_WINDOWS (SEC-M5's
  manifest half appears addressed in this clone — re-verify on main HEAD);
  **0 services declared** — the Kotlin audit's manifest gap persists for
  services; 4 activities declared (Splash, Research, ResearchSettings,
  Vault).
- **Pack 4 (NEW):** already implemented — `SectorKeyManager` CryptoObject
  pattern + `CryptoTierValidator` StrongBox-first/TEE-fallback + narrow
  `StrongBoxUnavailableException`. Lens: verify enrollment-guard and key
  attestation coverage; Play Integrity needs a server-side verifier the
  offline-first app doesn't have.
- **Pack 5 (NEW):** SEC-H3 fix shape — with the §5.1 correction (do not
  paste the `finally` wipe). S1 appears FIXED in this clone (single factory
  + test pin + `busy_timeout = 5000` in `onOpen`).
- **Pack 6 (NEW):** tapjacking already implemented in `BaseSecureActivity`
  (`setHideOverlayWindows(true)` + `filterTouchesWhenObscured`); new rows
  are App Links verification, Intent Redirection guard, and
  `SQLiteQueryBuilder.setStrict(true)` on any provider surface.
- **Pack 7 (NEW):** real native code (`llama_bridge.cpp`,
  `security_core.cpp` + vendored llama.cpp) — RELRO/16 KB flags apply to its
  native build; whether its CMakeLists sets them was not verified. The
  `strings lib*.so` row is a second scanner for the SEC-H1 class.
- **Pack 8 (NEW):** single-flight Authenticator — check the Ollama/token
  refresh paths (unverified); "OAuth Client Secret: backend BFF only" is the
  SEC-H2 fix shape; passkeys N/A (no user accounts).
- **Pack 9 (NEW):** leak-scan gate is in CI but `--no-untracked` persists;
  SHA-pin + `apksigner` + `aapt2 dump xmltree` manifest gate are the new
  rows (the manifest gate catches the services drift that source review
  missed).
- **Pack 10:** decoder rows 1, 2, 5, 7, 9, 10, 12, 13 (4-pack) + 14–20
  (new); Templates A (SEC-H1/H2/H4) and B (SEC-H2) + Template 1 (vault) and
  Template 2 (hostile audit) are the remediation prompts for the open HIGHs.

### Sovereign Tagger — Packs 1, 2, 5, 6, 8, 9, 10

- **Pack 1:** SEC1 residual: legacy XOR `0x53`+base64 import fallback live
  in three places + hardcoded `LEGACY_PHASE38_SECRET` in the APK (decoder
  row 1, live violation); SEC2 residual: lazy token migration, no boot
  sweep — a never-read plaintext token persists indefinitely. New writes
  already AES-256-GCM — the mechanism is compliant, the tail is not.
- **Pack 2:** pCloud OAuth + downloads HTTPS-only validated (aligned);
  verify no `Level.BODY` OkHttp logger ships in release; YouTube cookies
  import — session-cookie handling must never reach a log line (decoder
  row 9).
- **Pack 3:** D6 "FULL VAULT BACKUP backs up none of the four stores" —
  backup discipline in the other direction from the handbook's assume-off
  posture. **Verified in this read:** the app manifest sets
  `allowBackup="false"` + `dataExtractionRules` +
  `fullBackupContent` + `networkSecurityConfig` + `usesCleartextTraffic=
  "false"` — the 4-pack's "unverified" item is now closed. Note
  `requestLegacyExternalStorage="true"` is still set on the application
  element (Scoped Storage posture — flag, don't assume it matters).
  ZIP-slip guard for vault import/export; `MainActivity` already
  `launchMode="singleTop"`.
- **Pack 4 (NEW):** no biometrics anywhere in the app — new scope, not a
  description.
- **Pack 5 (NEW):** no Room/SQLite store, so §5.1 doesn't apply; the
  applicable half is §5.2 (`FLAG_SECURE` / `EXTRA_IS_SENSITIVE` on vault
  screens and copied tokens).
- **Pack 6 (NEW):** Intent Redirection row applies to the share receiver;
  tapjacking controls are new work on the native side (zero hits).
- **Pack 7 (NEW):** FFmpegKit prebuilt AARs — flags can't be applied to a
  prebuilt `.so`; the `readelf` check is the applicable half (16 KB case
  is the prebuilt-AAR warning, not the NDK pin rule).
- **Pack 8 (NEW):** pCloud OAuth vs the Custom Tabs + PKCE row (unverified
  in this read); single-flight Authenticator for token refresh (unverified).
- **Pack 9 (NEW):** M7 workflow gap (no CI for non-main-base PRs, patch at
  `~/workspace/tagger-prs/audit-fixes/m7-workflow.patch`, unpushable from
  this VM); SHA-pin CI + `apksigner` rows.
- **Pack 10:** decoder rows 1, 9, 12, 13 + 15, 18, 19, 20; Template A for
  the SEC1 residual, Template C for the manifest/R8 gate.

### LexiForge — Packs 3, 7, 9, 10 (plus Pack 5/6 posture)

- **Pack 1:** general posture: no paid API key ships as far as the notes
  record; any future key (lexicon CDN) goes behind proxy/BYOK, never
  `const val`. Tink/Keystore pattern is the reference for any future
  on-device secret (persona keys, sync tokens).
- **Pack 2:** offline-first, minimal network surface; the lexicon download
  client still gets debug-only redacted logging and `MODERN_TLS` if it ever
  talks TLS; no LAN hub in the app as specced. `network_security_config`
  is strict (`cleartextTrafficPermitted="false"`, comment: no cleartext or
  loopback exceptions granted).
- **Pack 3:** minified-release gate before any Play/sideloaded release
  (`lintVitalRelease`, `isMinifyEnabled`, `-assumenosideeffects`);
  `FLAG_SECURE` if orb/persona screens ever show sensitive content;
  canonical guard for any file write from an untrusted name. **Verified in
  this clone:** manifest sets `allowBackup="false"` + `networkSecurityConfig`
  but has **no `usesCleartextTraffic="false"` attribute and no
  `dataExtractionRules`** — the Pack 3 belt-and-braces row is open; 1
  activity, permissions INTERNET + RECORD_AUDIO only.
- **Pack 4 (NEW):** zero biometric hits — new scope for the orb, not a
  description.
- **Pack 5 (NEW):** no SQLCipher (shipped read-only asset, not a user
  vault); §5.3's temp-export rule applies to lexicon download staging.
- **Pack 6 (NEW):** zero tapjacking hits — new work for orb/persona
  screens.
- **Pack 7 (NEW):** **direct K1 hit** — NDK r27, flag absent, zero
  hardening flags anywhere; llama.cpp/GGUF native surface.
- **Pack 8 (NEW):** no OAuth — N/A except the token-storage matrix shape
  for any future sync.
- **Pack 9 (NEW):** **direct K2 hit** — CI runs only `testDebugUnitTest`;
  tag-pinned actions; no `assembleRelease`, lint, `apksigner`, or manifest
  gate.
- **Pack 10:** decoder rows 1, 9, 13 + 17, 20; Template C for the release
  gate, Template 2 for the hostile audit.

### Pathfinder spoke + hub — Packs 2, 6, 8, 9, 10

- **Pack 1:** pairing-derived secret replaces the static bearer (SEC-H2
  pattern from IndiOSINT); `SecureRandom` tokens for GM-session/pairing
  flows.
- **Pack 2:** **direct hit.** LAN Ollama hub on port 11450 is the
  handbook's `http://192.168.1.50:8787` example with Glenn's port; fix is
  pinned-TLS hub or `src/debug/`-only cleartext — `adb reverse tcp:11450
  tcp:11450` is the loopback alternative the handbook names.
- **Pack 3:** `exported="false"` + `FLAG_IMMUTABLE` for GM-session
  PendingIntents/alarms; `lintVitalRelease` in CI before any spoke release.
- **Pack 6 (NEW):** App Links + Intent Redirection rows apply to the
  spoke's deep-link/pairing surface; tapjacking on GM approval screens.
- **Pack 8 (NEW):** single-flight Authenticator is OkHttp-side (spoke);
  hub side is JWT HS256 already built (Python book C5); SSRF guard is the
  Python Pack 6 item.
- **Pack 9 (NEW):** hub CI is tag-pinned + pip (same SHA-pin gap as
  LexiForge); the portable-Python manifest guard ports to the spoke's
  manifest.
- **Pack 10:** decoder rows 2, 7, 8, 9 + 16, 19, 20; Template B (substitute
  11450 for 8787).

### Vision-Engine — Packs 5, 6, 9, 10 (light)

- **Pack 1:** general posture: no secrets in the app as specced; Keystore
  pattern applies if viewer sync ever gains credentials.
- **Pack 2:** minimal network surface (local files); HTTPS-only if any
  remote metadata source is added.
- **Pack 3:** `FileProvider` + narrow roots already its sharing shape
  (Kotlin notes §3.2); ZIP-slip/canonical guard for media imports;
  `FLAG_SECURE` for viewer screens only if sensitive.
- **Pack 5 (NEW):** EXIF GPS strip before share — the media-handling
  control for its export path (the sensors book covers EXIF orientation,
  not GPS stripping).
- **Pack 6 (NEW):** tapjacking on viewer approval screens (new work).
- **Pack 9 (NEW):** SHA-pin CI + manifest gate (light fit).
- **Pack 10:** decoder rows 13 + 15, 16; Template C.

### Godot vault / Toxic Creationz — Pack 7 (adjacent), Pack 9 (CI shape), Pack 10 row 13/20

- Not Android-native Kotlin; the crypto/network packs do not apply
  directly. ZIP-slip/canonical guard (§3.4) applies to the vault's
  pack/ZIP handling and the self-test ZIP left in repo root.
- **Pack 7 (NEW, adjacent):** the CMake flags are C++ flags — applicable in
  principle to the TCS desktop build, but the book is Android-NDK scoped;
  do not cite it as a TCS source. The `strings` binary-audit row ports
  directly (hardcoded keys in a shipped binary).
- **Pack 9 (NEW, CI shape):** SHA-pin rule + `paths:`/`concurrency` notes
  apply to every repo's workflows, not just Android's.
- **Pack 10:** decoder rows 13, 20 only.

---

## Relation to the other handbooks

**Overlap — same rules, two angles. No contradictions found except the one
flagged in §2.2:**
- R8 shrinking, `@Keep` / `proguard-rules.pro`, `.aab` vs `.apk`, `mapping.txt`
  upload — Kotlin notes §3.4; this set's Packs 3 and 9 add only the
  `-assumenosideeffects` log-stripping rule, `lintVitalRelease`, `apkanalyzer
  manifest print`, `apksigner verify`, and the Signature v2/v3 check.
  **Cross-reference, don't re-derive.**
- `android:exported` (API 31+), `FileProvider`, SAF/Photo Picker,
  `POST_NOTIFICATIONS` — Kotlin notes §3.2; this set adds the audit framing
  (exported = hijackable entry point), the signature-permission alternative,
  `FLAG_IMMUTABLE`, and `FLAG_SECURE`.
- 16 KB ELF alignment — Kotlin notes §3.3 (NDK/linker side), Compose Pack 5
  (`zipalign -c -P 16`, `useLegacyPackaging = false`), Gradle notes Pack 6
  (NDK r27 flag / r28+ default + the `readelf` gate), and now **this set's
  Pack 7** (`-Wl,-z,max-page-size=16384` + Full RELRO + the `readelf -lW`
  CI gate). The 4-pack's "this set never mentions 16 KB" is SUPERSEDED —
  Pack 7 is now a citable 16 KB source, and its flag matches the Gradle
  book's guidance exactly.
- Keystore vault — Compose handbook Pack 7 (Keystore vault, llama.cpp JNI +
  GGUF, Whisper/STT voice loop). This set is the *crypto-discipline* complement:
  Tink AEAD + AAD + constant-time verify + token hygiene, where Compose Pack 7
  is the on-device-AI complement. IndiOSINT's existing Keystore AES-256-GCM
  (`SecureStorageManager`, StrongBox→TEE, AAD = package name) sits at the
  intersection — compliant with both.
- Room/FTS5/SQLite, migrations, WAL — SQL/SQLite notes govern; this set's
  Pack 5 now covers the SQLCipher half (Room + `SupportOpenHelperFactory` +
  zeroize) that the 4-pack never mentioned. The 4-pack's "SQLCipher vault
  encryption (IndiOSINT) is outside this handbook entirely" is SUPERSEDED.
  Migrations/WAL/FTS5 themselves are still SQL-notes territory — Pack 5
  says nothing about them.
- Biometrics — the 4-pack never mentioned `BiometricPrompt`; Pack 4 now
  covers it (Class 3 CryptoObject, StrongBox→TEE, attestation, Play
  Integrity). The Kotlin notes' FGS/SavedState/DataStore coverage is
  adjacent, not overlapping.
- DataStore + Tink — Kotlin notes Pack 7 (DataStore + Tink AEAD replacing
  EncryptedSharedPreferences); this set's Pack 1 (Tink AEAD) and Pack 8
  (refresh tokens in Tink-encrypted DataStore) are the same stack from the
  security angle. Cross-reference, don't re-derive.
- CI/release gates — Gradle notes Pack 9 (CI builds the minified release,
  `lintVitalRelease` + `assembleRelease`, SHA pins, `paths:` +
  `concurrency:`) and this set's Pack 9 (MASVS self-audit, SHA-pinned gate,
  `apksigner verify`) agree on every point except the template gaps: the
  Gradle book's Pack 9 workflow and this book's Pack 9 workflow BOTH lack
  `paths:` and `concurrency: cancel-in-progress`. Add both when adopting
  either.
- MCP Pack 5 (security/sandboxing/path guards) and Python Pack 6 (JWT/RBAC/
  rate limits/SSRF) are the server-side twins of this set's Packs 2 and 8:
  the hub's JWT/rate-limiter/SSRF-guard work lives there; the Android-side
  client controls (SPKI pins, Custom Tabs + PKCE, single-flight
  Authenticator) live here. Do not paste a server control onto a client or
  vice versa.
- Dart/Flutter — Tagger is Flutter; this handbook is native Android/Kotlin.
  Tagger's SEC1/SEC2 live in Dart (`lib/core/storage_client.dart`,
  `lib/core/secret_store.dart`, `lib/main.dart`) plus the native bridge
  (`StorageBridge.kt`, `CredentialVault.kt`) — the native side is where
  Keystore/Tink applies; the Dart side is where the XOR fallback and lazy
  migration live. Apply Pack 1 to the bridge, not to the Dart code directly.
  The Dart 10-pack's Pack 8 (Pigeon/FFI/Heavy-Op Guards) is the Flutter-side
  bridge companion to this set's Pack 7 (JNI bounds).

**Genuinely new in this set (not in the Kotlin or Compose notes):** the whole
crypto discipline — Tink `AES256_GCM` + `AndroidKeysetManager` + AAD,
`EncryptedSharedPreferences` deprecation, the broken-vs-hardened crypto table
(ECB/fixed-IV, MD5/SHA-1/unsalted, `kotlin.random.Random`), 256-bit
`SecureRandom` tokens, `MessageDigest.isEqual()` constant-time verify, the
zero-out-buffers rule; the `network_security_config.xml` strict config +
`debug-overrides` split; OkHttp `MODERN_TLS` + dual SPKI pins +
`redactHeader()`; WebView file-access lockdown + exact host allowlist +
deep-link scheme/host validation; `allowBackup="false"` +
`dataExtractionRules`; `FLAG_IMMUTABLE` / `FLAG_SECURE`; the `canonicalFile`
ZIP-slip guard as a copy-ready function; `lintVitalRelease` + `apkanalyzer`
CI gate; the 13-row SEC decoder; the 3 remediation prompt templates; the
4-zone threat-surface map. **New in the 10-pack (not in the 4-pack):** Class 3
`CryptoObject` biometrics + StrongBox fallback + key attestation + Play
Integrity (Pack 4); Room SQLCipher + `fill(0)` zeroize + `EXTRA_IS_SENSITIVE`
+ Tink `StreamingAead` (Pack 5); verified App Links + Intent Redirection
guard + `setHideOverlayWindows` / `filterTouchesWhenObscured` +
`SQLiteQueryBuilder.setStrict(true)` (Pack 6); Full RELRO + 16 KB ELF +
JNI bounds + HWASan (Pack 7); Credential Manager passkeys + Custom Tabs
PKCE + single-flight Authenticator + token-storage matrix (Pack 8); MASVS
self-audit + SHA-pinned CI gate + `apksigner verify` + gitleaks/semgrep
(Pack 9); the 20-row superset decoder + 4 defense layers + 2 new prompts
(Pack 10).

**How they pair:** the Kotlin notes are the **language + architecture + build
layer**; the Compose notes are the **UI layer**; this set is the **security
layer** that sits across both — it tells you what not to ship, not how to
build. For any native Kotlin repo, load all three: Kotlin notes for what holds
it up, Compose notes for what the user sees, these notes for what an audit
will flag.

---

## Corrections, gaps & caveats

### 10-pack corrections (new in this expansion — read first)

13. **Pack 5's `finally { passphraseBytes.fill(0) }` reproduces IndiOSINT's
    confirmed SEC-H3 bug — do not paste it onto a `SupportFactory`.**
    The book's snippet wipes the caller's array after `build()`; IndiOSINT
    already tried exactly that and reverted it, because Room opens
    connections lazily on first DAO access and `SupportFactory` retains the
    passphrase for the DB lifetime — wiping the reference keys every database
    created under the build with 32 zero bytes, silently and undetectably
    (`SovereignDatabase.kt` doc, confirmed crypto-custody-review finding).
    The book never mentions `clearPassphrase` or factory retention. The
    zeroize rule is right for caller-owned arrays; SEC-H3's fix shape is a
    wipe-on-close path plus a corrected doc, not the book's `finally` block.
    Template 1 (§10.7) inherits the same clause — strip it before pasting
    onto IndiOSINT.
14. **Pack 4's snippet references `hasStrongBox` without defining it.**
    The reader must supply it via `packageManager.hasSystemFeature(
    PackageManager.FEATURE_STRONGBOX_KEYSTORE)` (§4.2). Also:
    `setUserAuthenticationParameters(0, …)` means per-use authentication
    (0 seconds validity), not per-session — cite it precisely.
15. **Pack 4's Play Integrity + key attestation demand a server-side
    verifier Glenn's apps don't have.** Both controls verify verdicts/
    cert chains on a backend, never client-side. IndiOSINT is offline-first
    (the Mantle sync host is pinned and fail-closed, not a verdict
    verifier); LexiForge/Tagger have no backend at all. Treat Pack 4's
    Play Integrity row as new-scope-with-a-backend-decision, not a
    drop-in control. Same for Pack 8 §8.1/§8.2: passkey challenges and PKCE
    verification are server-side; the client half is all the book can give
    an offline-first app.
16. **Pack 8 calls it a "Mutex" but the snippet uses `synchronized(lock)`.**
    That is correct, not a bug: `Authenticator.authenticate` is synchronous
    blocking API, so a coroutine `Mutex` would be wrong there; the JVM
    monitor is the right primitive. Do not "fix" the snippet to a coroutine
    Mutex.
17. **Pack 9's CI template has the same two gaps as the Gradle book's Pack 9
    workflow: no `paths:` filter, no `concurrency: cancel-in-progress`.**
    Add both when adopting either template. The template's
    `lintRelease assembleRelease` step is the build half LexiForge CI lacks
    (K2). Its checkout SHA (`11bd71901bbe5b1630ceea73d27597364c9af683`) is the
    real v4.2.2 SHA (already verified in the Python book) — safe to copy.
    The "Zero mawk Traps" label is the point: the manifest guard is portable
    Python, not awk — it answers the Gradle book's `strtonum()`/mawk trap
    directly.
18. **Pack 7's `-Wl,-z,max-page-size=16384` matches the Gradle book exactly**
    (NDK r27: pass the flag explicitly; r28+: default, verify with a
    `readelf` gate). LexiForge runs NDK r27 with the flag absent — K1's fix
    shape, now with exact flags. The book's 1 MB JNI cap (§7.2) is an
    example bound, not a platform rule; the `com.studio` JNI package name
    is generic — substitute the real package. HWASan needs a HWASan-enabled
    device/build, not just any Android 14 phone.
19. **Pack 6's `setHideOverlayWindows` is usable by ordinary apps — verified,
    not assumed.** `HIDE_OVERLAY_WINDOWS` is a normal manifest-declared
    permission (API 31+), not signature-locked (Android docs, 5 Dec 2026).
    It hides non-system overlays over that window only; it does not stop
    those apps or hide system UI/keyboard windows.
20. **The 20-row decoder is a strict superset — unlike the Graphics 10-pack.**
    All 13 original rows preserved verbatim + 7 new rows. Do not assume the
    same of other sets' decoders; the Graphics book dropped 7 rows including
    the matc version-mismatch row (see the Graphics notes §10.7).
21. **Pack 5's SQLCipher description omits the KDF.** "256-bit AES-CBC +
    HMAC-SHA512" is right for SQLCipher 4.x defaults, but the book never
    names PBKDF2-HMAC-SHA512 or its iteration count — pin the SQLCipher
    version and KDF parameters at build time rather than trusting the
    one-line description.
22. **Pack 6 §6.1's regex splits mid-character-class in extraction.**
    The joined form in §6.1 (`^[A-Za-z0-9_-]{1,32}$`) is correct; the PDF's
    extracted text breaks it across two lines.

### 4-pack corrections (still hold — verify before citing)

1. **Contradiction — "network_security_config bans cleartext globally" is
   overstated, and Glenn's own audit already proved it.** Pack 2 presents the
   config as a global default-deny, and IndiOSINT's manifest comment repeats
   it. The Dec 4 IndiOSINT audit (SEC-H2) proved `cleartextTrafficPermitted=
   "false"` governs the platform stack, not OkHttp clients built without a
   hardened spec — the plain `linkLocalOllamaClient` sailed through the
   "global" ban. The handbook's config is necessary, not sufficient; the
   per-client `connectionSpecs` (§2.4) is the missing half. **The audit
   correction stands over the handbook's framing.**
2. **"Tink replaces EncryptedSharedPreferences" — verified, not just asserted.**
   `EncryptedSharedPreferences` was deprecated at `security-crypto`
   1.1.0-alpha07 (April 2025); Google's recommended stack is DataStore + Tink
   + Keystore. The handbook's claim checks out. IndiOSINT's raw-Keystore
   AES-256-GCM (no Tink) still satisfies the principle — "not Tink" is not a
   finding; SEC-H3 (no wipe) is.
3. **Argon2id needs a library on Android — the handbook never says so.**
   Argon2id is listed first for password/PIN hashing with no dependency note,
   but it is not in the Android SDK. On-device, `PBKDF2WithHmacSHA256`
   (built in, API 26+, 600,000 iterations per current OWASP guidance) is the
   zero-dependency choice; Argon2id needs `argon2kt`, Bouncy Castle, or an NDK
   build. Do not copy the Argon2id recommendation into a repo without adding
   the dependency.
4. **`debug-overrides` is "ignored in release", not "stripped".** The
   handbook's "automatically stripped in release" is loose phrasing. The block
   is active only when `debuggable=true`; in a release build it is ignored.
   Same security effect, different mechanism — cite it precisely.
5. **Template B / Golden Rule 4 overstate the `src/debug/` shape.** "Isolate
   LAN dev to `src/debug`" is the handbook's preferred shape, but a TLS-wrapped
   LAN hub (pinned local CA, the P10.3 pattern IndiOSINT already uses for
   tiles) is equally compliant in `src/main/` and is the better fit where the
   LAN feature must ship in release (Pathfinder Ollama, IndiOSINT Hub). Do not
   let the template push a release-needed LAN feature into `src/debug/`.
6. **SPKI placeholder hashes are not pins.** The OkHttp snippet's
   `sha256/PRIMARY_SPKI_HASH=` / `BACKUP_SPKI_HASH=` are placeholders; a real
   backup pin must be a *different* key (standby key), not the same cert
   re-hashed. And the public-pin snippet does not apply to a local LAN hub —
   that needs a pinned local CA (`@raw/lan_ca`) or mTLS.
7. **No date/version printed.** Cite the set as "undated, security-crypto 1.1+
   / Tink / MODERN_TLS era" rather than assigning a date. PDF metadata: Author
   `Gemini`, Producer `pypdf`, PDF 1.4, 9 pages A4, no creation date recorded.
   (10-pack: same — Producer `pypdf` only, 21 pages, no Title/Author/date/
   version.)
8. **No version pins at all.** Unlike the Kotlin set (Kotlin 2.1.0, Room 2.7.0),
   this set prints no library versions — no Tink version, no AGP version, no
   `targetSdk`. Pin `tink-android` from Maven Central at build time; do not
   treat the absence of pins as "any version works".
9. **Not covered by this set (gaps vs Glenn's stacks) — UPDATED for the
   10-pack:** biometrics, SQLCipher, 16 KB alignment, and Play Integrity are
   now COVERED (Packs 4, 5, 7, 4 respectively) — the 4-pack's gap list for
   those four is SUPERSEDED. Still not covered: certificate transparency;
   mTLS client certificates in detail; `WorkManager`/Hilt (Kotlin notes);
   CameraX/MediaStore/EXIF; Ollama API / SSE streaming / port 11450
   (Pathfinder); Whisper/TTS/STT specifics (LexiForge); Dart/Flutter-side
   crypto (Tagger's SEC1/SEC2 live partly in Dart). The set is generic
   Android security — use it for the hardening layer, not the domain APIs.
10. **Extraction artifacts, not real code.** The Tink snippet's
    `android-keystore://` URI wraps mid-line in extraction; the joined form in
    §1.2 is correct. Pack 10 p. 1's four-layer diagram is a reconstruction,
    not a verbatim transcription. The decoder table splits across Pack 10
    pp. 1–2; all 20 rows are accounted for. File order is Pack 10 first,
    then Packs 1–3, then Packs 4–9 (footer page numbers confirm).
11. **`Log.i` is stripped too.** The `-assumenosideeffects` rule in §3.2
    includes `i(...)` — INFO logs leave release builds as well, not just
    debug/verbose. Drop the `i(...)` line if release diagnostics need INFO.
12. **Handbook's "600k+ iters" is current.** 600,000 iterations for
    PBKDF2-HMAC-SHA256 matches current OWASP guidance (PBKDF2-HMAC-SHA512 is
    210,000–220,000). Run it on `Dispatchers.Default`, never Main.

### Status changes since the 4-pack notes (verified in code, 5 Dec 2026)

- **SEC-M6 scanner half LANDED:** `tools/leak_scan.py` now includes
  `passphrase|psk|bearer` credential patterns and an `Authorization`-header
  check (lines 29–30, 152–165) — the 4-pack's "patterns lack passphrase|psk|
  bearer" claim is STALE. What remains open: CI still runs it with
  `--no-untracked` (`.github/workflows/android.yml:49`), so untracked files
  escape CI.
- **S1 appears FIXED in this clone:** single-builder factory +
  `SovereignDatabaseConnectionTest.kt:97` pins exactly one
  `Room.databaseBuilder` call site + `PRAGMA busy_timeout = 5000` in `onOpen`
  (`SovereignDatabase.kt:496`). Re-verify on main HEAD before closing — this
  clone sits on the Sensors handbook branch (3658aa2), not main.
- **SEC-M5 manifest half appears addressed in this clone:** the manifest now
  declares CAMERA, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION,
  RECORD_AUDIO, USE_BIOMETRIC, HIDE_OVERLAY_WINDOWS. Services still 0
  declared — the manifest gap persists for services.
- **SEC-H1 still live:** `.setPskPassphrase(DATA_PATH_PASSPHRASE)` at
  `LocalAirwayTransport.kt:423,460`. `SessionKeyLifecycle.kt` exists with
  per-session modes, but wiring into the transport is unverified.
- **SEC-H2 cleartext half still live; bearer half needs a live read:**
  `SovereignNodeService.kt:5995` builds `http://…/v1/chat/completions` over
  `linkLocalOllamaClient`, and the bearer literal in the file now reads
  `"Bearer <redacted>"` — either the real secret moved to a derived/pairing
  store (Glenn's decision) and this line is a dead placeholder, or the
  placeholder broke Ollama auth. Do not close SEC-H2 on either half from
  this read.
- **SEC-H4 still deterministic:** `KinshipCodeEngine.kt` still uses the
  FNV-style `placeHash` char loop; no HMAC/salt landed. Glenn's hash/salt
  decision remains open.
- **Tagger manifest posture now VERIFIED:** `allowBackup="false"` +
  `dataExtractionRules` + `fullBackupContent` + `networkSecurityConfig` +
  `usesCleartextTraffic="false"` all present. `requestLegacyExternalStorage=
  "true"` still set — flag, don't assume.
- **LexiForge manifest gaps (verified in this clone, HEAD 7082049):** no
  `usesCleartextTraffic="false"` attribute, no `dataExtractionRules`; 1
  activity; permissions INTERNET + RECORD_AUDIO only. CI runs only
  `testDebugUnitTest` (K2); `isMinifyEnabled = true` but no
  `isShrinkResources`; NDK r27, no hardening flags (K1).
- **Pack 6 controls already live in IndiOSINT:** `BaseSecureActivity.kt:47`
  (`setHideOverlayWindows(true)`) and `:60` (`filterTouchesWhenObscured`).
- **Pack 4 controls already live in IndiOSINT:** `SectorKeyManager`
  CryptoObject pattern + `CryptoTierValidator` StrongBox-first/TEE-fallback.
