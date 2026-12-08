# Play Billing & Store Release 10-Pack Audit — Track 2 (Packs 4–5) — Vision-Engine

**Repo:** GhostMan612/Vision-Engine, main `4d08677` ("docs(handbooks): add Dart / Flutter 10-Pack Masterbook (#34)")
**Worktree:** `~/workspace/ve-audit-play-2` (detached at `4d08677`, read-only; no edits, commits, or pushes — worktree clean at finish)
**Handbook:** `~/workspace/research_notes/play-billing-release-master-handbook-notes.md` (338 lines, read in full); source PDF `docs/handbooks/play_billing_release_complete_masterbook_4_eitb.pdf` (14 pp, undated)
**Scope:** Packs 4–5 only, plus the Pack 10 decoder rows that map to Packs 4–5. Packs 1–3 and 6–9 belong to tracks 1 and 3 and were not audited here.
**House rules:** the worktree's `AGENTS.md` was read before finishing; nothing in it conflicts with this read-only audit.

**Verdict: 0 BLOCKER, 0 MAJOR, 0 MINOR — no new findings.**
Packs 4–5 describe capabilities Vision-Engine does not have and, as a free local-first tool with no server, no purchases, and no accounts, does not need. Both packs adjudicate as N/A with the zero-surface evidence below, plus two decision notes for Glenn (D9/D10 in the notes' numbering) so the choice is actionable if he ever wants them. No Python-suite run was needed: no claim in this scope depends on test execution (the zero-surface verdicts are grep-based; the suite was already run read-only by the QA audit — 48 passed at `4d08677`).

## Pack 4 — Subscriptions & RTDN: N/A (no subscription surface, no backend)

**Rule:** Pack 4 §5 — `showInAppMessages()` for Grace Period / Account Hold recovery; lifecycle table (Grace Period → keep Pro; Account Hold → block Pro, preserve data); backend RTDN via Cloud Pub/Sub with `purchases.subscriptionsv2.get` as source of truth; never trap user-created data on expiry.

**Evidence (all greps run in the worktree at `4d08677`):**
- Zero hits for `subscription` / `ProductDetails` / `queryPurchasesAsync` / `rtdn` / `developerNotification` / `BillingClient` / `billing-ktx` / `in_app_purchase` in `app/lib/`, `app/android/`, `native/`, `docs/` (`.dart`, `.kt`, `.kts`, `.md`, `.yaml`). The first grep's hits were all `SUBS` → `substring` false positives; a clean re-grep without `SUBS` returns nothing.
- Zero `BILLING` / `com.android.vending` hits in any manifest under `app/android/` or `native/*/src/main/`.
- Zero paywall/pro/license gates: the only `paywall|premium|isPro|PRO_|license` hit in `app/lib/`, `native/*/src/main/`, `app/pubspec.yaml` is a commented-out font asset line (`app/pubspec.yaml:105`, `TrajanPro_Bold.ttf`).
- No backend (C13, re-verified): zero networking in native (Dec-4 audit, re-confirmed by the same greps — the only network call in the whole app is the Flutter cloud-erase `_defaultErase`, `app/lib/features/erase/erase_service.dart:37-61`, a client `POST` to a **user-configured** endpoint — `settings.eraserEndpoint` defaults to `''` (`app/lib/settings_store.dart:51`) and is typed into the erase screen (`app/lib/features/erase/erase_screen.dart:34`). It is a third-party erase service the user points at, not a backend Glenn runs. There is no server to receive RTDN webhooks and no `subscriptionsv2.get` caller.

**Judgement:** "No subscriptions, no RTDN" is the app's shape (free local-first tool), NOT a finding. The "never trap user-created data on expiry" rule is N/A today — there is no subscription and no expiry — but it rides along with any future billing work: Vision's user-created data is renamed files, manifests, and `_edit` copies, all plain local files with no gate in front of them today.

**Decision note (notes D10):** if Glenn ever wants subscriptions, RTDN needs a backend built first — a new capability, not a defect. Concrete shape: Cloud Pub/Sub endpoint receiving RTDN pushes + a server calling `purchases.subscriptionsv2.get` with the purchase token as source of truth + an entitlement store the client reads on cold start. Until a backend exists, subscriptions can only be verified client-side (weak) or not at all.

## Pack 5 — Play Integrity API: N/A (no integrity surface, no backend, no tamper-sensitive path)

**Rule:** Pack 5 §6 — prefer Standard requests (`StandardIntegrityTokenProvider`, warm up once on cold start, max 5 prepares/min, 10,000 req/day quota, `requestHash` ≤ 500 bytes); decrypt verdicts strictly on the backend; gate only online cloud/API calls, never block core offline functionality; log telemetry first before enforcing hard blocks.

**Evidence:**
- Zero hits for `PlayIntegrity` / `IntegrityManager` / `requestIntegrityToken` / `attestation` / `SafetyNet` / `AppIntegrity` / `integrity` in `app/lib/`, `app/android/`, `native/`, `app/pubspec.yaml` (`.dart`, `.kt`, `.kts`, `.yaml`).
- Zero hits for `isRooted` / `rootBeer` / `tamper` / `debugger` in `app/lib/`, `app/android/`, `native/` — there is no anti-tamper or device-check of any kind today.
- No tamper-sensitive path exists to protect: no license check, no paid-feature gate, no server trust decision, no purchases, no accounts. The only trust-sensitive data is local user data (rename manifests, SAF grants) — not an abuse vector. The book's own offline-first compatibility rule fits Vision's design (the eraser's cloud path is consent-gated, never blocked), but even the one conceivable enforcement point — the cloud-erase call — goes to a user-configured third-party endpoint, not a Glenn backend, so there is no server to decode a verdict. Adoption is blocked on a backend (C13), and even with one there is no abuse vector to protect.

**Judgement:** DECISION, not a finding (notes D9: client-side gating only — weak, telemetry-first per the book — or defer until a backend exists). File it as a finding only if a tamper-sensitive path is ever built; none exists today.

**Decision note (notes D9):** adopting Integrity would require Play Console enrollment + a server calling `playintegrity.googleapis.com/v1/{pkg}:decodeIntegrityToken` and asserting `requestHash` matches the request payload + a client enforcement point — and, per the book, telemetry logging before any hard block, with core offline functionality never gated on a token.

## Pack 10 decoder rows mapping to Packs 4–5

The decoder has 22 rows; the four in this track's area are all N/A with the evidence above. No other decoder row maps to Packs 4–5 (`subResponseCode` and `queryPurchasesAsync()` on boot & resume are Pack 2 — track 1).

| Row | Prescription | Verdict |
|---|---|---|
| — | `showInAppMessages(TRANSACTIONAL)` | **N/A.** Zero hits; no subscriptions to recover. |
| — | Grace Period (block only in Account Hold) | **N/A.** No subscription lifecycle exists. |
| — | `subscriptionsv2.get` via RTDN Pub/Sub | **N/A.** No backend (C13); no RTDN surface. |
| — | `StandardIntegrityTokenProvider` + `requestHash` | **N/A.** Zero hits; no backend to decode (C13). |

Blueprint B (Subscriptions + RTDN + Integrity, Packs 4–5) is N/A as a whole for this repo.

## Verified-zero table

| Surface | Grep | Result |
|---|---|---|
| Play subscriptions | `subscription\|ProductDetails\|queryPurchasesAsync\|rtdn\|developerNotification\|BillingClient\|billing-ktx\|in_app_purchase` over `app/lib/`, `app/android/`, `native/`, `docs/` | 0 (after removing `SUBS` → `substring` false positives) |
| `BILLING` permission | `BILLING\|com.android.vending` over `app/android/`, `native/*/src/main/` | 0 |
| Paywall / pro / license gates | `paywall\|premium\|isPro\|PRO_\|license` over `app/lib/`, `native/*/src/main/`, `app/pubspec.yaml` | 0 (one commented-out font asset line) |
| Play Integrity | `PlayIntegrity\|IntegrityManager\|requestIntegrityToken\|attestation\|SafetyNet\|AppIntegrity\|integrity` over `app/lib/`, `app/android/`, `native/`, `app/pubspec.yaml` | 0 |
| Anti-tamper / device-check | `isRooted\|rootBeer\|tamper\|debugger` over `app/lib/`, `app/android/`, `native/` | 0 |
| Backend / server | No server anywhere in the repo; only network call is `_defaultErase` POST to a user-configured endpoint defaulting to `''` | Confirmed (C13) |

## Duplicates / covered-by-prior-audit (checked, not re-filed)

No prior audit filed anything on Play subscriptions or Integrity. The only prior report mentioning "subscription" is the Dart/Flutter 10-pack findings (`~/workspace/ve-audit-dart10-1-findings.md`), and all three hits are Dart `StreamSubscription` (async streams), not Play subscriptions. QA10-1/2/3, DF-1/2/3, G10-1/2, SN-1, K3-1/K3-3/K3-4, C-M11, QAD-3/QAD-4 are untouched by this scope.

## Open PRs at audit time (live `gh pr list`, 2026-12-05 ~04:45 CST)

Unchanged from the brief's last check: #36 (Play Billing handbook docs, `8015de3`, MERGEABLE/UNSTABLE, CI fail — manifest-check pattern) and #35 (Testing/QA handbook docs, `de91f84`, MERGEABLE/UNSTABLE) are mergeable; #32, #30, #29, #28, #27, #26, #16, #15, #14 are all CONFLICTING/DIRTY (coordinator mid-rebase, heads unchanged). None of them touches a Pack 4–5 surface, so nothing in this scope is covered-by-PR. The CV/OCR track's findings file (`~/workspace/ve-audit-cv10-1-findings.md`) did not exist yet at the time of writing — that track was still running; its scope (dHash + golden CI) does not overlap Packs 4–5.

## Book corrections carried (do not copy the broken forms)

- **C13** — Pack 4's RTDN and Pack 5's Integrity server-decode have no backend to run on. No repo has a server. Both packs' backend halves are unimplementable until one exists. Re-verified for Vision: the only network call is a user-configured third-party erase endpoint, not a backend.
- Pack 4's "Never Trap User-Created Data on Expiry" rides along with any future billing work (notes C18, for MemoirForge; same principle for Vision's local files).
- Pack 5's offline-first compatibility rule (never block core offline functionality on an integrity token) is the correct constraint if Integrity is ever adopted here.
