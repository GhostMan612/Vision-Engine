# A16 — QAD-2: cloud-erase hardening (timeout, HTTPS-only, response validation, contract test)

- **Item:** A16 (auto-copy spec Part A, differentiator #16). Finding
  QAD-2: the cloud-erase HTTP boundary has no contract test and all
  three M3 defects are live.
- **Status on main `cef63f8` (verified by direct read): OPEN.**
  `HttpClient` is still at `erase_service.dart:41`, `postUrl` at :44,
  with no timeout or scheme check visible.
- **License verdict: IDEAS-ONLY (Fossify, GPL-3.0-only — posture only).**
  The Fossify pattern here is a *posture* (no INTERNET permission =
  no cloud surface at all), not code to lift. **Gated on CV-D12:**
  whether cloud erase is kept or cut (Glenn's decision) — do not harden
  a feature that may be cut.

## Source (behavioral spec only — no candidate code is reproduced here)

- **Fossify Gallery**, `FossifyOrg/Gallery`, `main` head `18e69d63`,
  v1.14.3, **GPL-3.0-only**. Pattern F-2: Fossify ships **no INTERNET
  permission** — there is no cloud surface to harden. The posture is
  the takeaway: a cloud feature that cannot be secured should be cut,
  not hardened. If Glenn keeps cloud erase (CV-D12), the hardening
  below is the minimum; if he cuts it, this spec is moot.
- The three live defects (FFmpeg + QA audit, QAD-2 / M3):
  (1) no timeout on the HTTP call; (2) plain HTTP accepted (no
  HTTPS-only enforcement); (3) any 200 body is written as the output
  image (no response validation). The real HTTP path has been tested
  zero times.

## Current state on main `cef63f8` (verified by direct read)

- `app/lib/features/erase/erase_service.dart:41` — `HttpClient`;
  `:44` — `postUrl`; no timeout or scheme check visible.
- `changed: true` is still unconditional on the two success paths
  (:136 on-device, :187 cloud) — see `qa10-2-eraser-output-quality.md`
  for the quality-evaluation half.
- No contract test exists for the cloud-erase HTTP boundary.

## Behavior to implement (only if CV-D12 keeps cloud erase)

1. **Timeout** — a bounded timeout on the HTTP call (a hanging cloud
   call must not hang the erase flow).
2. **HTTPS-only** — plain HTTP is rejected before the request is sent.
3. **Response validation** — a 200 response is not enough: validate
   the content type, the size, and the image bytes before writing them
   as the output image. Any 200 body is not an image.
4. **Contract test** — a test that exercises the real HTTP path
   (mocked server, not the real cloud): timeout fires, HTTP rejected,
   malformed 200 body rejected, valid image accepted.

## Target

- `app/lib/features/erase/erase_service.dart:41,44,136,187`

## Acceptance

- (a) A cloud call that hangs times out and reports a named error.
- (b) A plain-HTTP URL is rejected before any request is sent.
- (c) A 200 response with a non-image body is rejected, never written
  as the output image.
- (d) A contract test covers all three.

## Verification

- Flutter gate in `app` (`flutter test` — the contract test).
- Device check on B160V (cloud erase against the real endpoint, if
  kept).

## Sequence

- **Gated on CV-D12** (keep/cut cloud erase — Glenn's decision). Do not
  build this item until CV-D12 is decided. If cloud erase is cut, this
  spec is moot and the cloud path is deleted instead.

## What NOT to lift

- Fossify code (GPL — ideas-only). The Fossify posture (no INTERNET
  permission) is the alternative to hardening — present it with CV-D12.

## Sources

- Pass-2 report §2.2 (Fossify F-2); auto-copy spec A16; FFmpeg + QA
  audit (QAD-2, M3 defects).
