# MCP Servers & Agent Orchestration Master Handbook — Cheat-Sheet Notes (all 10 packs)

**Source:** `~/workspace/user/files/mcp_servers_agent_orchestration_complete_masterbook_8_vmad.pdf`
**Absorbed:** 2026-12-05 UTC (4 Dec 21:59 CT). MCP servers + multi-agent orchestration reference, 10 packs (21 pages, A4).
**Set:** the 21st cheat-sheet set in Glenn's collection — and the first with **no prior 4-pack**. These notes are written from scratch, not a merge.
**Date/version:** **none printed.** No publication date or version number anywhere in the PDF
(Producer: pypdf, Author: Gemini; metadata title "MCP Servers & Agent Orchestration Complete
10-Pack Masterbook"). Era anchors: Streamable HTTP as the current transport (spec 2025-03-26+),
FastMCP inside the official Python SDK, TS SDK `McpServer` + Zod, `sqlite-vec`, Bun-era
TypeScript. The book names **no MCP protocol version at all** — see correction §11.6.
**How to use:** handbook content first, then a `→ Glenn` line where it touches his actual code.
"Call it by name" = the exact term/call to use in code and in prompts to coding agents.
**Layout note:** the PDF is ordered Pack 10 first (pp. 1–3), then Packs 1–9. Extraction
scrambles the Pack 10 gallery (two-column layout) and the 15-row decoder table (rows wrap
mid-cell); both were reconstructed from the wrapped text. Pack 1 §3 splits
`notifications/progress` across a line break, and Pack 6 §4 wraps the Kotlin
`EventSources.createFactory` call — both verified against the SDK names, not quoted blind.
Everything else extracted clean.
**Written for Muse by name:** the Pack 10 templates are titled "Copy-Ready Muse MCP Prompt
Templates" and Pack 4's envelope section cites "Muse & local LLMs" — this book addresses
Glenn's agent directly, not generically.

---

## Pack map

| Pack | Title | What's inside |
|---|---|---|
| 1 | MCP Architecture, JSON-RPC 2.0 & Transports | Host/Client/Server roles, 3 primitives, stdio vs Streamable HTTP, initialize → tools/list → tools/call, mcp.json |
| 2 | Python FastMCP Servers | @mcp.tool(), Pydantic Annotated Fields, lifespan DB pools, Context progress, stderr logging, async rules |
| 3 | TypeScript MCP SDK | McpServer, Zod schemas, StdioServerTransport, safe execFile(), esbuild bundles, <40ms startup |
| 4 | Tool Schema Design, Descriptions & Structured Output | Actionable descriptions, flat enums, workflow consolidation, <16 KB caps, self-healing errors, ok/fail envelope |
| 5 | Security, Sandboxing, Path Guards & Auth for MCP | Indirect prompt injection, canonical path jails, 127.0.0.1 + Bearer, secret denylists, read-only vs destructive split |
| 6 | Hybrid MCP + REST Bridges (DAW, Godot & Ollama) | Shared service layer, async job_id queues, Ollama bridge, SSE token streaming FastAPI → Kotlin OkHttp |
| 7 | Multi-Agent Orchestration, State Machines & Handoffs | Plan → Build → Audit loop, Work Orders, hostile read-only auditors, bounded retries, handoff markdown |
| 8 | Context Management, RAG Tools & Memory Hygiene | Context rot, 200-line slices, FTS5 + sqlite-vec RRF, memory hygiene, compaction anchors |
| 9 | Testing, Debugging & Evaluating MCP Servers | MCP Inspector, in-memory ClientSession, stdout-purity CI gate, schema fuzzing, golden tool-selection evals |
| 10 | Visual Gallery, Decoder & Master Index | 4-architecture gallery, 15-row bug decoder, 3 Muse prompt templates, Top 10 Golden Rules |

---

## Pack 1 — MCP Architecture, JSON-RPC 2.0 & Transports

### 1.1 The shape: Host → Client → Transport → Server

MCP is "the USB-C for AI tools" (the book's phrase). One Host (Muse, Claude, OpenCode)
spawns or connects to MCP servers over JSON-RPC 2.0, discovering schemas dynamically via
`tools/list`. One Host can connect to 10+ independent MCP servers simultaneously without
hardcoding tool glue.

```
1. AI Host              2. MCP Client              3. Transport             4. MCP Server
   Muse / OpenCode         JSON-RPC 2.0               stdio / HTTP            Tools + Resources
   LLM + Context           1:1 Per Server             Local or LAN            DAW / Godot / DB
```

### 1.2 The JSON-RPC 2.0 wire handshake

```json
// 1. Client discovers tools after initialize:
{"jsonrpc": "2.0", "id": 2, "method": "tools/list", "params": {}}

// 2. Client invokes a tool with validated JSON arguments:
{"jsonrpc": "2.0", "id": 3, "method": "tools/call",
 "params": {"name": "render_stem", "arguments": {"bpm": 128, "bars": 8}}}

// 3. Server returns structured content (or isError: true so the LLM self-corrects):
{"jsonrpc": "2.0", "id": 3, "result": {"content": [{"type": "text", "text": "{\"ok\":true}"}]}}
```

### 1.3 The 3 MCP primitives

| Primitive | Who controls it | What it is |
|---|---|---|
| **Tools** | model-controlled | Executable actions (run build, query DB) |
| **Resources** | app-controlled | Read-only context (`file://`, `db://`) |
| **Prompts** | user-triggered | Slash templates / reusable workflow prompts |

### 1.4 stdio vs Streamable HTTP

| Transport | Use when |
|---|---|
| **stdio** | Local desktop/CLI tools — zero open ports, process lifecycle tied to the Host |
| **Streamable HTTP** | Shared local daemons (a Godot/DAW bridge on 127.0.0.1). Modern HTTP transport replacing legacy SSE |

### 1.5 Protocol methods & responsibilities

| Method | Direction | What it does |
|---|---|---|
| `initialize` | Client → Server | Negotiates protocol version and capabilities |
| `tools/list` | Client → Server | Tool names, descriptions, JSON Schema inputs |
| `tools/call` | Client → Server | Executes one tool, returns text/image/JSON |
| `resources/read` | Client → Server | Fetches read-only URI data |
| `notifications/progress` | Server → Client | Streams progress during long builds/renders |

### 1.6 Standard MCP host configuration (mcp.json)

```json
{
  "mcpServers": {
    "godot-vault": {
      "command": "C:/venv-hub/Scripts/python.exe",
      "args": ["-m", "godot_vault.mcp_server"],
      "env": { "VAULT_DB": "D:/vault/assets.db" }
    }
  }
}
```

**Golden stdio rule: NEVER write logs or `print()` to stdout.** On stdio, stdout is reserved
exclusively for JSON-RPC frames. One stray `print("Starting...")` breaks JSON parsing and
kills the connection — always route logs to stderr.

**Call it by name:** `MCP Host` · `JSON-RPC 2.0` · `stdio Transport` · `Streamable HTTP` ·
`isError: true` · `Capability Negotiation`

→ **Glenn — the book's examples ARE the vault:** `godot-vault` in mcp.json, `D:/vault/assets.db`,
DAW/Godot servers. But the vault's real server is **not** what Pack 2 describes — see the
headline correction §11.1 before applying any of this to the vault. The vault's own config
lives at `~/workspace/repos/godot4-asset-vault/mcp-config.example.json` (absolute path to
`tools/audio_studio_mcp_server.py`, `LOCAL_LLM_URL` `http://127.0.0.1:11450`).

---

## Pack 2 — Python FastMCP Servers

### 2.1 FastMCP request lifecycle

FastMCP inspects Python type annotations and docstrings to generate strict JSON Schemas for
`tools/list`, validating every LLM argument via Pydantic before the function runs.

```
1. Decorator          2. Pydantic             3. Async Body              4. JSON Return
   @mcp.tool()         Validate Args           Lifespan Context           Dict / BaseModel
   Auto JSON Schema    Reject Bad Types        SQLite / Subprocess        Structured Output
```

### 2.2 Production FastMCP server template (Python 3.11+)

```python
import logging, sys
from typing import Annotated
from pydantic import Field
from mcp.server.fastmcp import FastMCP

logging.basicConfig(stream=sys.stderr, level=logging.INFO)  # NEVER stdout!
mcp = FastMCP("asset-vault")

@mcp.tool()
async def search_assets(
    query: Annotated[str, Field(description="Keyword or tag, e.g. 'sword' or 'ui'")],
    limit: Annotated[int, Field(ge=1, le=50, description="Max results")] = 10
) -> dict:
    """Search the local Godot 4 asset vault by keyword and return IDs + paths."""
    rows = await vault_service.search(query, limit=limit)
    return {"count": len(rows), "items": rows}

if __name__ == "__main__":
    mcp.run(transport="stdio")
```

### 2.3 Lifespan for shared DB & HTTP pools

Initialize SQLite connections, `httpx.AsyncClient`, or loaded models once inside FastMCP's
`@asynccontextmanager async def lifespan(server)` instead of reopening them on every tool
call. Pass it as `FastMCP("name", lifespan=lifespan)`.

### 2.4 Async rules in Python MCP servers

Never run blocking `subprocess.run()` or heavy FFmpeg/SQLite loops directly on the asyncio
event loop — use `asyncio.to_thread()` or `asyncio.create_subprocess_exec()` with strict
timeouts.

### 2.5 FastMCP primitives & Context helpers

| Feature | Syntax | Best use |
|---|---|---|
| `@mcp.tool()` | `async def foo(x: int)` | Executable actions invoked by the LLM |
| `@mcp.resource()` | `@mcp.resource('db://schema')` | Read-only URI templates for static/live context |
| `@mcp.prompt()` | `@mcp.prompt()` | Reusable workflow prompts exposed to the Host UI |
| `Context.report_progress` | `await ctx.report_progress(i, n)` | Keeps clients alive during long builds/exports |
| `Context.info()` | `await ctx.info('Step 2')` | Structured protocol logs, safely over MCP |

### 2.6 Returning actionable tool errors without crashing the server

```python
@mcp.tool()
async def export_apk(project_dir: str, flavor: str = "free") -> dict:
    """Build a signed Android APK for the given flavor ('free' or 'pro')."""
    if flavor not in ("free", "pro"):
        return {"ok": False, "error": "Invalid flavor. Use 'free' or 'pro'."}
    # Always pass timeout so hung Gradle/FFmpeg never wedges the MCP server!
    return await run_build_with_timeout(project_dir, flavor, timeout_sec=180)
```

**Python stdio trap:** even if your code never calls `print()`, third-party libraries
(`torch`, `llama-cpp`, `warnings`) love writing to stdout. Redirect `sys.stdout` to
`sys.stderr` during library imports. (The book also suggests `PYTHONUNBUFFERED=1` — that
one is **wrong**, see §11.3.)

**Call it by name:** `FastMCP` · `Annotated + Field` · `Lifespan Context` · `Context (ctx)` ·
`stderr Isolation` · `Subprocess Timeout`

→ **Glenn — DO NOT apply Pack 2 verbatim to the vault or the chain server.** Both of his
MCP servers are hand-rolled stdlib-only JSON-RPC, not FastMCP (§11.1). Pack 2 applies to a
FastMCP migration of either server, or to a brand-new server. The `search_assets` example
above is the book's invention — the vault has **no** `search_assets` tool and no sqlite3 in
`tools/audio_studio_tools.py` at all; its 20 tools are generation/packaging/probe tools
(`forge_sprite_package`, `forge_audio_pack`, `tcs_probe`, …). The async rules (§2.4) and
the timeout discipline (§2.6) *do* transfer directly to both hand-rolled servers.

---

## Pack 3 — TypeScript MCP SDK (@modelcontextprotocol/sdk)

### 3.1 Architecture

The official `@modelcontextprotocol/sdk` pairs Zod runtime validation with TypeScript static
types so malformed LLM arguments are caught before reaching handlers.

```
1. McpServer           2. Zod Schema              3. Handler              4. Transport
   registerTool()       z.object({...})            async (args) =>         Stdio / HTTP
   Name + Description   Runtime Validation         Node / API / CLI        esbuild Bundle
```

### 3.2 Complete TypeScript MCP server (Zod + StdioServerTransport)

```ts
import { McpServer } from "@modelcontextprotocol/sdk/server/mcp.js";
import { StdioServerTransport } from "@modelcontextprotocol/sdk/server/stdio.js";
import { z } from "zod";

const server = new McpServer({ name: "node-tools", version: "1.0.0" });

server.registerTool("query_docs", {
  description: "Search local project docs by keyword and return matching snippets.",
  inputSchema: {
    query: z.string().min(1).describe("Search keyword"),
    limit: z.number().int().min(1).max(20).default(5)
  }
}, async ({ query, limit }) => {
  const hits = await searchDocs(query, limit);
  return { content: [{ type: "text", text: JSON.stringify({ hits }) }] };
});

await server.connect(new StdioServerTransport());
```

### 3.3 Structured error returns (isError: true)

Return `{ isError: true, content: [{ type: "text", text: "File not found: ..." }] }` for
recoverable business errors. Throw exceptions only for genuine protocol/internal crashes.

### 3.4 Zero-latency startup with esbuild

Compile the TS MCP server to a single `dist/server.mjs` with `esbuild --bundle
--platform=node` so Hosts launch it in <40ms instead of paying `tsx` JIT overhead.

### 3.5 TypeScript SDK patterns & pitfalls

| Pattern / Pitfall | What goes wrong | Clean TS fix |
|---|---|---|
| `console.log()` on stdio | Corrupts JSON-RPC stream immediately | Use `console.error()` exclusively |
| Unbounded `exec()` | Shell injection + 1 MB maxBuffer crash | `execFile()` with arg array + timeout |
| Unhandled rejection | Crashes whole Node MCP process | Wrap handlers in try/catch + `isError` |
| Missing `.describe()` | LLM guesses wrong enum/format | Add `.describe()` on every Zod field |
| Huge JSON output | Blows up the agent's context window | Paginate & cap output bytes (<16 KB) |

### 3.6 Safe subprocess execution in Node.js MCP tools

```ts
import { execFile } from "node:child_process";
import { promisify } from "node:util";
const execFileAsync = promisify(execFile);

// Safe: no shell=true, explicit timeout, bounded stdout buffer
async function runGitStatus(repoDir: string) {
  const { stdout } = await execFileAsync("git", ["status", "--short"], {
    cwd: repoDir, timeout: 10_000, maxBuffer: 512 * 1024
  });
  return stdout.trim();
}
```

**Node.js rule: never use `exec()` with interpolated strings in an MCP tool.** LLMs can be
tricked by prompt injection inside repo files or issues. Passing tool arguments into
`` exec(`git log ${arg}`) `` gives instant RCE. Always use `execFile(bin, [arg])` with an
explicit command allowlist.

**Call it by name:** `McpServer` · `Zod Schema` · `StdioServerTransport` · `execFile()` ·
`esbuild Bundle` · `Graceful SIGTERM`

→ **Glenn — Bun, not Node.** His TS runtime today is Bun (gmail-inbox space, `bun@1.3.10`,
`bun x tsc`, `bun build`) — see the TS/Node notes. Pack 3 assumes Node + npm + esbuild.
Under Bun the esbuild step is redundant (`bun build` bundles natively) and `npx
@modelcontextprotocol/inspector` becomes `bunx @modelcontextprotocol/inspector`. The
`execFile` / `console.error` / Zod discipline transfers unchanged. No TS MCP server exists
in any of his repos today — Pack 3 is forward-looking (a TS MCP server would be new), not a
description of existing code.

---

## Pack 4 — Tool Schema Design, Descriptions & Structured Output

### 4.1 Why tool descriptions are actually system prompts

The LLM never sees your Python/TypeScript source — it ONLY sees the tool name, description,
and JSON Schema. Clear parameter constraints eliminate 80% of wasted agent retries (the
book's figure, unsourced — see §11.7).

```
1. Sharp Name          2. Flat Schema            3. Bounded Out           4. Fixable Err
   verb_noun            Enums + Defaults          Compact JSON             isError + Hint
   Distinct Purpose     Zero Deep Nesting         < 16 KB / Page           Agent Self-Heals
```

Give agents 5–15 high-level workflow tools rather than 60 tiny low-level REST wrappers.

### 4.2 Bad vs high-precision tool schema

```json
// BAD: vague name, free-text string, dumps 500 KB raw log
// tool: "do_audio", args: { "opts": "string" }

// GOOD: clear verb_noun, strict enum, bounded limit, actionable schema hints
{
  "name": "render_audio_stem",
  "description": "Render one track stem to WAV/FLAC. Returns file path, LUFS, and duration. Use list_tracks first to get valid track_id values.",
  "inputSchema": {
    "type": "object",
    "properties": {
      "track_id": { "type": "string", "description": "Track ID from list_tracks" },
      "format":   { "type": "string", "enum": ["wav", "flac"], "default": "wav" },
      "normalize_lufs": { "type": "number", "minimum": -24, "maximum": -6 }
    },
    "required": ["track_id"]
  }
}
```

### 4.3 Workflow tools beat 1-to-1 CRUD wrappers

Don't expose 5 separate tools when the agent always runs them together. A single
`build_and_smoke_apk` tool saves 4 LLM round-trips and prevents half-finished states.

### 4.4 Design self-correcting error messages

Instead of returning `Error 400`, return `{"error": "Unknown track_id 'bass'",
"valid_ids": ["trk_1", "trk_2"]}`. The agent immediately corrects itself on the next step.

### 4.5 Tool design anti-patterns & fixes

| Anti-pattern | Why agents fail | High-accuracy fix |
|---|---|---|
| 50+ overlapping tools | Context bloat & wrong tool selection | Consolidate into 8–15 clear domain tools |
| Raw 200 KB log dump | Wipes out LLM working memory | Return summary + tail 40 lines + file path |
| Deep nested objects | Small/local LLMs hallucinate keys | Flatten to top-level primitives & enums |
| Silent empty string | Agent thinks tool crashed & retries | Return explicit `{"count": 0, "items": []}` |
| Ambiguous IDs | Agent invents fake IDs | State in description which tool provides the ID |

### 4.6 Consistent structured envelope for every tool response

```python
# Standard JSON envelope makes Muse & local LLMs 2x more reliable:
def ok(data: dict, truncated: bool = False, next_cursor: str | None = None) -> dict:
    return {"ok": True, "data": data, "truncated": truncated, "next_cursor": next_cursor}

def fail(code: str, message: str, hint: str) -> dict:
    return {"ok": False, "error_code": code, "message": message, "hint": hint}
```

**Context-budget rule:** never let a search or log tool dump megabytes into the LLM context.
Enforce a hard response ceiling (12–16 KB or 25 rows), set `truncated: true`, and return a
`next_cursor` or summary counts.

**Call it by name:** `Tool Affordance` · `Enum Constraining` · `Self-Correcting Error` ·
`Context Poisoning` · `Tool Consolidation` · `Output Envelope`

→ **Glenn — the vault already lives this, minus the envelope.** The vault's 20 tools are
workflow-shaped (`forge_full_package`, `forge_audio_pack`, `pack_cues`) rather than CRUD
wrappers, and its `isError`-on-every-failure rule (M31: `isError` fires on EVERY failure,
fail-closed) is Pack 4's self-correcting-error pattern with teeth. What the vault does NOT
have is the uniform `{ok, data, truncated, next_cursor}` envelope — its tools return
per-tool shapes. Adopting the envelope is a migration decision, not a fix. The "2x more
reliable" claim is unsourced (§11.7). The same schema discipline applies to the Tagger's
Ghost tools and the LexiForge lexicon/voice tools — flat enums, valid-IDs-in-errors.

---

## Pack 5 — Security, Sandboxing, Path Guards & Auth for MCP

### 5.1 The prompt-injection threat model for local MCP

When an agent reads an untrusted web page, GitHub issue, or audio tag, hidden text can
attempt to hijack tool calls (indirect prompt injection). Your MCP server — not the LLM —
is the real security boundary.

```
1. Untrusted Input      2. Allowlist Gate         3. Auth & Bind            4. Safe Action
   Web / Issue / File     Canonical Path Jail       127.0.0.1 + Token        Dry-Run / Confirm
   Injection Risk         Zero ../ Escape          No 0.0.0.0 Leak          Audit Log
```

Treat every argument arriving at an MCP tool handler as untrusted user input — validate
server-side.

### 5.2 Canonical path jail & localhost-only Bearer auth (Python)

```python
from pathlib import Path

WORKSPACE_ROOT = Path("D:/projects").resolve()

def safe_resolve(rel_path: str) -> Path:
    # Blocks "../", symlinks escaping root, and absolute C:\Windows paths!
    candidate = (WORKSPACE_ROOT / rel_path).resolve()
    if not candidate.is_relative_to(WORKSPACE_ROOT):
        raise PermissionError(f"Path outside workspace jail: {rel_path}")
    return candidate

# Local HTTP MCP/REST bridges MUST bind 127.0.0.1 (never 0.0.0.0 without TLS+Auth!)
# uvicorn.run(app, host="127.0.0.1", port=8787)
```

### 5.3 Read-only vs destructive tool separation

Split tools cleanly into read-only (auto-approved: search, inspect, lint) and
mutating/destructive (delete, force-push, publish — require explicit dry-run or Host
confirmation).

### 5.4 Zero shell=True & secret redaction

Never pass LLM arguments to `shell=True`. Strip `API_KEY`, `TOKEN`, and `.env` secrets from
tool outputs and error tracebacks before returning them to the model.

### 5.5 MCP security controls checklist

| Threat vector | Attack example | Mandatory server guard |
|---|---|---|
| Path traversal | `../../.ssh/id_rsa` | `Path.resolve().is_relative_to(ROOT)` jail |
| Command injection | `foo; rm -rf /` | Arg-list `execFile` / `subprocess`; zero `shell=True` |
| LAN exposure | Binding `0.0.0.0:8787` on Wi-Fi | Bind `127.0.0.1` + constant-time Bearer token |
| Secret exfiltration | Reading `.env` or keystore | Denylist `.env`, `*.jks`, `*.pem`, `.git/config` |
| Runaway resource | Infinite loop / 10 GB render | Hard timeout + max file size + rate limit |

### 5.6 Constant-time Bearer auth middleware for local HTTP MCP

```python
import hmac, os
from fastapi import Header, HTTPException

EXPECTED = os.environ["MCP_LOCAL_TOKEN"]

async def verify_token(authorization: str = Header(default="")):
    if not authorization.startswith("Bearer "):
        raise HTTPException(401, "Missing Bearer token")
    token = authorization.removeprefix("Bearer ")
    if not hmac.compare_digest(token, EXPECTED):  # constant-time compare!
        raise HTTPException(403, "Invalid token")
```

**Security rule: never trust the LLM to enforce safety rules.** System prompts are
advisory; code boundaries are absolute. Enforce workspace jails, secret-file denylists,
subprocess allowlists, and destructive-action gates in Python/TypeScript server code.

**Call it by name:** `Indirect Prompt Injection` · `Path Jail (is_relative_to)` ·
`Loopback Binding` · `Secret Denylist` · `Least Privilege` · `Dry-Run Mode`

→ **Glenn — three of his stacks already enforce this shape, one does not.** The vault's
MCP server caps stdio lines and HTTP bodies at 1 MiB (m22) and its REST API binds
127.0.0.1 with auth (QA notes: REST smoke binds 18787, never production 8787) — the
book's `127.0.0.1:8787` example is literally the vault's `VAULT_API_PORT` default
(`studio_service/foundry_config.py:93`). The sovereign-chain server never writes outside
its resolved chain root, never touches the network, and never reads/writes secrets. The
Tagger's Ghost allowlist + SEC1/SEC2 AES-256-GCM is the same boundary in Dart. The gap is
**Vision-Engine's renamer**: it operates on user photo directories via SAF/MediaStore with
no `is_relative_to`-style jail in the handbook sense — Pack 5 §5.2 is the pattern to steal
there. Note the book's `EXPECTED = os.environ[...]` reads the token at import time — a
missing var is a `KeyError` crash at import, not a per-request 401 (§11.9).

---

## Pack 6 — Hybrid MCP + REST Bridges (DAW, Godot & Ollama)

### 6.1 Shared service layer: one engine, two interfaces

Projects like a Godot Asset Vault or Tracktion DAW bridge serve both human UIs (REST /
WebSocket) and AI agents (MCP). Never copy-paste business logic — wrap one pure service
class with thin REST and MCP adapters.

```
1. Clients           2. Thin Adapters           3. Core Service           4. Studio Engine
   UI + Muse Agent     FastAPI + FastMCP          Job Queue + DB            Godot / DAW / LLM
   HTTP + stdio        Validate Only              Single Logic              Timeout Guard
```

Keeping business rules in Core Service ensures REST and MCP always enforce identical
validation and security.

### 6.2 Async job pattern for long renders & APK builds

```python
# Never block an MCP tool call for 4 minutes waiting on an APK build or WAV bounce!
@mcp.tool()
async def start_render_job(project_id: str, format: str = "wav") -> dict:
    # Returns immediately with job_id so the agent can poll or do parallel work
    job_id = await job_runner.enqueue("render", project_id=project_id, format=format)
    return {"ok": True, "job_id": job_id, "status": "queued"}

@mcp.tool()
async def get_job_status(job_id: str) -> dict:
    return await job_runner.status(job_id)  # returns progress %, output_path, or error
```

### 6.3 Bridging local Ollama / GGUF models

Wrap local Ollama (`http://127.0.0.1:11450`) behind a dedicated MCP tool with explicit
`num_ctx`, `temperature`, JSON schema `format`, and a 60s timeout so hung inference never
locks the studio.

### 6.4 Idempotent bridge operations

Studio tools (creating a DAW track, importing a Godot sprite) should accept an optional
`idempotency_key` or check existing names so agent retries don't spawn 5 duplicate tracks.

### 6.5 Hybrid bridge patterns & failure modes

| Bridge challenge | Failure mode | Resilient pattern |
|---|---|---|
| Long CLI build (>60s) | MCP client times out & retries blindly | Async `start_job` + `get_job_status` polling |
| Dual state mutation | UI and MCP edit same file at once | Serialize writes via SQLite WAL or asyncio Lock |
| Port already in use | Bridge crashes on second launch | Bind fixed local port + `/health` pre-check |
| Zombie child process | FFmpeg/Godot lingers after cancel | Kill process group on timeout/cancellation |
| Stale UI state | Agent edits project; UI looks outdated | Emit WebSocket/SSE event on every mutation |

### 6.6 SSE token streaming (FastAPI Hub → Kotlin OkHttp Spoke)

```python
# 1. FastAPI Hub SSE stream (flush chunks, disable proxy buffering)
@app.get("/chat/stream")
async def stream_tokens(q: str):
    async def gen():
        async for tok in llm.astream(q): yield f"data: {json.dumps({'t': tok})}\n\n"
        yield "event: done\ndata: {}\n\n"
    return StreamingResponse(gen(), media_type="text/event-stream",
                             headers={"Cache-Control": "no-cache",
                                      "X-Accel-Buffering": "no"})
```

```kotlin
// 2. Kotlin Spoke: OkHttp EventSource -> callbackFlow (auto-cancels on close)
fun streamTokens(url: String) = callbackFlow {
    val es = EventSources.createFactory(okHttp).newEventSource(
        Request.Builder().url(url).build(),
        object : EventSourceListener() {
            override fun onEvent(e: EventSource, id: String?, t: String?, d: String) {
                if (t == "done") close() else trySend(d)
            }
            override fun onFailure(e: EventSource, err: Throwable?, r: Response?) {
                close(err)
            }
        })
    awaitClose { es.cancel() }
}
```

**Bridge rule: return tail output + artifact path, never full raw logs.** When wrapping
Gradle, CMake, or Godot CLI inside an MCP bridge, save full logs to a temp file and return
only the exit code, last 40 lines of stderr, and the log file path.

**Call it by name:** `Shared Service Layer` · `Async Job Handle` · `Process Group Kill` ·
`Health Endpoint` · `Write Serialization` · `Tail Truncation`

→ **Glenn — this pack is the vault's architecture, written down.** The vault's
`studio_service` IS the shared service layer (REST + MCP adapters over the same tools);
`foundry_config.py` probes `ollama_11450_online` and sets `VAULT_API_PORT` 8787; the
book's Ollama URL is `127.0.0.1:11450` — the book gets the port RIGHT where the Local AI
handbook got it wrong (§11.10). The TCS bridge (`tcs_probe` tool, DAW IPC 9450 per
`docs/FORGE_MCP.md`) is the DAW half of §6.1. Two caveats: "serialize writes via SQLite
WAL" overpromises — WAL alone doesn't serialize writers (§11.5); and §6.6 duplicates the
Kotlin 10-pack's Pack 4 (`callbackFlow` connectivity) — read that one for the Android side,
this one for the FastAPI side. The async `job_id` pattern is also the shape the Tagger's
B1 (Whisper transcribe) needs — a long transcribe must return a job handle, not block the
Ghost voice loop.

---

## Pack 7 — Multi-Agent Orchestration, State Machines & Handoffs

### 7.1 The spec-driven multi-agent loop (Plan → Build → Audit)

Single-agent mega-prompts drift and skip edge cases. Separating Architect/Planner, Scoped
Coder, and Hostile Read-Only Auditor creates real checks and balances — when bound by
explicit contracts.

```
1. Architect             2. Coder Agent           3. Hostile Audit           4. Remediate
   Master Spec + WOs      Implement + Test         Read-Only Review           Fix + Re-Verify
   Bounded Scope          1 WO Per PR              SEC + QA Findings          Max 2-3 Loops
```

Never let the same agent grade its own security homework — separate implementation from
read-only auditing.

### 7.2 Structured Work Order & handoff contract (JSON / Markdown)

Every Work Order (WO) handed to a coding agent needs 4 non-negotiable fields:

```yaml
work_order:
  id: WO-014
  scope_files: ["app/src/main/java/.../SyncRepo.kt",
                "app/src/test/.../SyncRepoTest.kt"]
  out_of_scope: ["Do NOT touch AndroidManifest.xml or Gradle dependencies"]
  acceptance_gates:
    - "./gradlew testDebugUnitTest lintVitalRelease passes with 0 failures"
    - "Zero new hardcoded secrets or cleartext HTTP URLs"
  max_retries: 2  # hard stop condition to prevent infinite token burn
```

### 7.3 Why hostile read-only audits work

Giving an auditor agent read-only tools (no file writes!) forces it to report real,
verifiable file/line findings (`SEC`, `BUG`, `TEST-GAP`) instead of making silent,
unreviewed edits.

### 7.4 Bounded retry & escalation budgets

Every autonomous loop MUST cap retries (typically 2–3 attempts). If the same test fails
twice with the same stack trace, stop and escalate to the human with the exact blocker.

### 7.5 Orchestration patterns compared

| Pattern | How it works | Best use case |
|---|---|---|
| Sequential Chain | Step A output feeds Step B deterministically | Spec → Scaffold → Build → Test |
| Parallel Fan-Out | N independent subagents run concurrently | Multi-file research, parallel test suites |
| Evaluator-Optimizer | Coder builds; separate Auditor scores & loops | Security hardening & PR review remediation |
| Router / Dispatcher | Classifier routes task to specialist agent | Triage across Android, Python & C++ repos |
| Human-in-the-Loop | Pauses on confirmation card for risky ops | Git push, Play Store release, DB delete |

### 7.6 State-file handoff pattern (surviving session compaction)

Persist durable handoff truth in repo markdown files (never rely on chat memory!):

```
1. CURRENT_STATE.md  -- exact commit SHA, branch, passing test counts, open blockers
2. ROADMAP.md         -- ordered Work Orders [x] done / [/] active / [ ] queued
3. SESSION_HANDOFF.md -- exact next command to run after /compact or new session
```

**Orchestration rule: verify claims against live tool outputs, never prior chat.** When
handing off between agents or after context compaction, never trust a previous agent's
claim that "all tests pass" — require a fresh test/CI output or exact verified commit SHA.

**Call it by name:** `Work Order (WO)` · `Hostile Read-Only Audit` · `Fan-Out / Fan-In` ·
`Retry Budget` · `Session Handoff File` · `Escalation Gate`

→ **Glenn — this pack IS the council pilot's operating model, and it is also how his
repos already run.** The council-overlay scaffold has `SESSION_HANDOFF.md` (live state),
`RULES.md` (canonical law), `AGENTS.md`, and the artifact chain (Intent → spec → plan →
diff → PR → incident record) with the `sovereign-chain` MCP server as its machine
interface. The Pathfinder RSI pilot's rule — never grade your own chain change, one change
per batch, revert on two worsening batches — is §7.4's bounded-retry budget in production
form. The WO format (§7.2) is the shape of his Toxic Creationz WO-023–WO-040 stack and
the LexiForge/Tagger/IndiOSINT reconciliation PR plans. **Status check, do not misread:**
the council pilot has NOT run — `install.ps1` was never executed, no live handshake has
happened. Pack 7 describes the model the pilot will exercise, not a running system.
`CURRENT_STATE.md` and `ROADMAP.md` are the book's suggestion; only `SESSION_HANDOFF.md`
exists in the overlay today.

---

## Pack 8 — Context Management, RAG Tools & Memory Hygiene

### 8.1 The context budget (preventing context rot)

Even with 200K+ token windows, dumping 40 full files degrades LLM reasoning accuracy
(context rot). Feed agents targeted search snippets first, then read only the exact line
ranges needed.

```
1. Index / Search        2. Line-Range Read         3. Compact State         4. Durable Memory
   FTS5 + sqlite-vec        Lines 120-210             Structured Summary        Upsert Facts Only
   Top-K Snippets           Zero Whole-File Dump      Drop Raw Logs             Zero Duplicates
```

Progressive disclosure (search → outline → targeted read) keeps token usage 5–10x lower
and accuracy higher (book's figure, unsourced).

### 8.2 Precision retrieval tool: line-numbered slices + byte cap

```python
@mcp.tool()
def read_code_slice(path: str, start_line: int = 1, end_line: int = 120) -> dict:
    """Read a bounded line range (max 200 lines) from a workspace file."""
    safe = safe_resolve(path)
    if end_line - start_line > 200:
        end_line = start_line + 200
    lines = safe.read_text(encoding="utf-8", errors="replace").splitlines()
    chunk = [f"{i}: {l}" for i, l in enumerate(lines[start_line-1:end_line], start_line)]
    return {"path": path, "total_lines": len(lines), "text": "\n".join(chunk)}
```

### 8.3 Hybrid search: FTS5 + sqlite-vec

Vector embeddings alone miss exact symbol names like `FLAG_IMMUTABLE`; keyword search
alone misses conceptual queries. Combine FTS5 BM25 + sqlite-vec cosine via Reciprocal Rank
Fusion (RRF).

### 8.4 Memory hygiene: facts over transcripts

Never dump raw chat logs into memory files. Store concise, dated, enduring facts (ports,
device serials, verified commit SHAs, user rules) and update in place instead of creating
duplicate notes.

### 8.5 Context & retrieval anti-patterns

| Context mistake | Impact on agent | Clean solution |
|---|---|---|
| Reading whole 5,000-line files | Blows token budget; misses key lines | Expose `search_symbols` + 200-line slices |
| Unfiltered git diff | Lockfiles (`package-lock.json`) flood context | Exclude lockfiles & binary diffs automatically |
| Duplicate memory files | Agent reads stale conflicting facts | 1 canonical memory per repo/topic; update in place |
| Vector-only code search | Misses exact function/error identifiers | Hybrid FTS5 exact match + vector semantic rank |
| Unbounded tool history | Compaction loses early requirements | Pin active spec & `task.md` at top of context |

### 8.6 Reciprocal Rank Fusion (RRF) combining FTS5 + vector hits

```python
# Combine keyword rank (FTS5) + semantic rank (sqlite-vec) in 5 lines of Python:
def rrf_merge(fts_ids: list[str], vec_ids: list[str], k: int = 60) -> list[str]:
    scores: dict[str, float] = {}
    for rank, doc_id in enumerate(fts_ids, 1):
        scores[doc_id] = scores.get(doc_id, 0.0) + 1.0 / (k + rank)
    for rank, doc_id in enumerate(vec_ids, 1):
        scores[doc_id] = scores.get(doc_id, 0.0) + 1.0 / (k + rank)
    return sorted(scores, key=scores.get, reverse=True)
```

**Context rule: treat context window space like L1 CPU cache.** Every irrelevant KB injected
into an agent's context pushes out instructions and degrades code quality. Filter lockfiles,
cap line slices, summarize verbose build outputs, keep memory files lean and conflict-free.

**Call it by name:** `Context Rot` · `Progressive Disclosure` · `RRF (Reciprocal Rank Fusion)` ·
`Token Budget` · `Memory Consolidation` · `Compaction Anchor`

→ **Glenn — the RRF half is a proposal, the discipline half is already his practice.**
`rrf_merge` with k=60 is the standard RRF formula (Cormack et al. 2009) and correct as
written. But the vault has **no** FTS5 or sqlite-vec anywhere — no `sqlite3` import in
`tools/audio_studio_tools.py`, no `search_assets` tool (§11.12). FTS5-first is a real,
decided thing in IndiOSINT (RAG FTS5-first, Glenn's call 4 Dec) — Pack 8's hybrid is the
natural next step there, with sqlite-vec as the addition, not the base. The memory-hygiene
half (§8.4–8.5) is exactly how `~/MEMORY.md` and the per-repo notes files are maintained:
one canonical file per topic, updated in place, facts with SHAs/dates, no duplicate files.

---

## Pack 9 — Testing, Debugging & Evaluating MCP Servers

### 9.1 3-layer MCP testing strategy

Don't debug MCP servers by restarting your AI IDE 20 times. Test the core service with
unit tests, test the MCP protocol in-memory via `ClientSession`, and inspect live schemas
with MCP Inspector.

```
1. Service Unit        2. Protocol Test          3. Live Debug          4. Agent Eval
   pytest / Vitest       In-Memory Session         MCP Inspector          Golden Prompts
   Pure Logic (ms)       Schema + isError          UI Tool Runner         Tool-Pick Accuracy
```

Testing MCP over in-memory streams verifies real JSON-RPC serialization without spawning
flaky child processes.

### 9.2 Hermetic pytest MCP protocol test + MCP Inspector CLI

```bash
# 1. Interactive browser debugger for ANY local Python or Node MCP server:
npx @modelcontextprotocol/inspector python -m godot_vault.mcp_server
```

```python
# 2. Automated pytest verifying tools/list schema + tools/call + path-jail rejection
@pytest.mark.asyncio
async def test_path_jail_blocks_traversal():
    async with create_in_memory_session(mcp) as session:
        tools = await session.list_tools()
        assert any(t.name == "read_code_slice" for t in tools.tools)
        res = await session.call_tool("read_code_slice", {"path": "../../etc/passwd"})
        assert res.isError is True  # server MUST reject traversal safely!
```

⚠️ **`create_in_memory_session` is not a real SDK function** — see correction §11.2. The
documented helper is `create_connected_server_and_client_session` from
`mcp.shared.memory`. The test shape is right; the import name is wrong.

### 9.3 Test both happy path AND security rejection

Every MCP server test suite should assert: (1) zero stdout pollution on import, (2) valid
JSON Schema on `tools/list`, (3) path-traversal & bad-enum rejection, and (4) subprocess
timeout handling.

### 9.4 Golden tool-selection evals

Maintain a small JSON list of 10–20 real user prompts paired with the expected tool name
and required arguments — run it whenever you edit tool descriptions to prove you didn't
regress agent accuracy.

### 9.5 MCP debugging & verification checklist

| MCP bug symptom | Likely cause | Fast diagnostic |
|---|---|---|
| Host says "Connection closed" | Stray `print()` or crash on import | Run server manually in terminal; check stdout vs stderr |
| LLM passes wrong arg types | Missing/vague Zod or Pydantic Field | Inspect exact schema via `tools/list` in Inspector |
| Tool hangs forever | Missing subprocess timeout or stdin wait | Add `timeout=` + `stdin=DEVNULL` / `-nostdin` |
| Windows path mismatch | Hardcoded `/` vs `\` or spaces | Use `pathlib.Path` + arg-list subprocess |
| Agent ignores new tool | Overlapping description with old tool | Sharpen description + run golden tool-call eval |

### 9.6 Automated stdout-purity test (catches broken stdio in CI!)

```python
# CI gate: ensure importing your MCP server writes ZERO bytes to stdout!
def test_import_produces_zero_stdout():
    proc = subprocess.run(
        [sys.executable, "-c", "import godot_vault.mcp_server"],
        capture_output=True, text=True, check=True, timeout=15
    )
    assert proc.stdout == "", f"Corrupted stdio! Found stdout: {proc.stdout!r}"
```

**CI gate rule: always test stdout purity & path-jail rejections.** A single accidental
`print()` added in a PR breaks every stdio MCP client silently. A 5-line
`test_import_produces_zero_stdout()` test in pytest catches it in CI in under 1 second.

**Call it by name:** `MCP Inspector` · `In-Memory Session` · `Stdout Purity Test` ·
`Schema Fuzzing` · `Golden Eval` · `Protocol Regression`

→ **Glenn — this pack is the QA notes' hermetic rule, specialized for MCP.** The vault's
test suite already runs hermetic (socketpair + mocked Ollama/TCS, `tmp_path`, REST smoke on
18787 not 8787 — QA notes §2) and has `test_self_test.py` / `test_error_envelope.py` for
the MCP server; the missing piece Pack 9 names is the stdout-purity gate (§9.6) as a CI
test, plus the in-memory protocol test (§9.2, with the corrected helper name). The golden
eval (§9.4) is new for all his servers — 10–20 real prompts with expected tool names is
cheap to build for the vault's 20 tools and would catch description regressions the day a
tool description is edited.

---

## Pack 10 — Visual Gallery, Decoder & Master Index

### 10.1 Visual MCP & agent architecture gallery (4 panels)

1. **Python FastMCP / TS SDK** (Packs 1, 2, 3) — JSON-RPC 2.0, Pydantic/Zod, stderr logs.
   "Typed schemas, zero stdout pollution, <40ms startup."
2. **Sandbox & Hybrid Studio Bridge** (Packs 5, 6) — `is_relative_to(ROOT)`, 127.0.0.1 +
   Bearer, FastAPI + FastMCP, async `job_id` queue. "One service layer for Godot, DAW &
   Ollama with hard path jails."
3. **Multi-Agent Audit Loop** (Packs 7, 8) — 1. Work Order → 2. Coder → 3. RO Audit.
   Scoped files, FTS5 + slices, max 2 retries. "Separate builder & read-only auditor with
   bounded retries."
4. **Tool Schema & MCP QA Gate** (Packs 4, 9) — MCP Inspector UI, stdout-purity CI,
   in-memory `ClientSession` + path-jail fuzz + evals. "Automated protocol tests & golden
   tool-selection benchmarks."

### 10.2 "What Do I Call That?" 15-row MCP & agent bug decoder

| MCP or agent bug symptom | Exact fix / pattern | Pack |
|---|---|---|
| Host drops MCP connection immediately on startup | Remove `print()` / `console.log()` on stdout | 1, 2 |
| Third-party Python library corrupts stdio frames | Redirect `sys.stdout` to `sys.stderr` on import | 2 |
| Node MCP server takes 2+ seconds to boot | Bundle to single `.mjs` via esbuild | 3 |
| LLM invents invalid strings for mode/flavor | Constrain with JSON Schema enum + defaults | 4 |
| Agent gets stuck retrying a failing tool call | Return `isError: true` + valid IDs / fix hint | 4 |
| Agent picks wrong tool among 40+ tiny tools | Consolidate into 8–15 workflow tools | 4 |
| Prompt injection tries to read `../../.env` | `Path.resolve().is_relative_to(ROOT)` + denylist | 5 |
| Local studio HTTP bridge exposed on Wi-Fi | Bind 127.0.0.1 + `hmac.compare_digest` Bearer | 5 |
| Long APK build / DAW render times out MCP | Use async `start_job` + `get_job_status` | 6 |
| Killed build leaves zombie FFmpeg/Godot PID | Call `proc.kill()`; `await proc.wait()` on timeout | 6 |
| Agent drifts off-scope or edits unrelated files | Enforce Work Order `scope_files` + RO Auditor | 7 |
| Context compaction loses commit SHAs/blockers | Update `CURRENT_STATE.md` + `SESSION_HANDOFF.md` | 7 |
| Big log dumps wreck agent reasoning accuracy | Cap tool responses (<16 KB) + 200-line slices | 8 |
| Vector search misses exact symbol/error names | Merge FTS5 + sqlite-vec via RRF | 8 |
| PR accidentally breaks stdio with a debug print | Add CI `test_import_produces_zero_stdout()` | 9 |

### 10.3 Copy-ready Muse MCP prompt templates

**TEMPLATE A — Build a production FastMCP + REST studio bridge (Packs 2, 4, 5, 6):**
"Create a shared Python service layer exposed via both FastAPI (bound strictly to
127.0.0.1 with constant-time Bearer auth) and FastMCP (stdio, all logging to sys.stderr).
Enforce `Path.resolve().is_relative_to(WORKSPACE_ROOT)` on all file args, use async
`start_job`/`get_job_status` for long tasks, and cap tool JSON outputs to 16 KB."

**TEMPLATE B — TypeScript MCP server with Zod & safe execFile (Packs 3, 4, 5):**
"Build a TypeScript MCP server using `@modelcontextprotocol/sdk` and Zod with `.describe()`
on every field and strict enums. Execute CLI commands strictly via `execFile()` with
explicit timeouts (never `shell=True`), log only to `console.error()`, return structured
`isError` hints on failure, and bundle with esbuild."

**TEMPLATE C — Hermetic MCP protocol & security test suite (Packs 5, 9):**
"Write a pytest suite for this MCP server covering: (1) zero stdout bytes emitted on
module import, (2) in-memory `ClientSession` verifying `tools/list` schemas, (3)
path-traversal and `.env` denylist rejection returning `isError=True`, and (4)
subprocess timeout cleanup with zero zombie processes."

### 10.4 Complete 10-pack master index (quick-jump map)

Pack 1: MCP Architecture & Transports · Pack 2: Python FastMCP Servers · Pack 3: TypeScript
MCP SDK · Pack 4: Tool Schema & Output Design · Pack 5: Security, Sandboxing & Path Jails ·
Pack 6: Hybrid MCP + REST Studio Bridges · Pack 7: Multi-Agent Orchestration · Pack 8:
Context, Hybrid RAG & Memory · Pack 9: Testing & Debugging MCP · Pack 10: Visual Gallery,
Decoder & Master Index.

### 10.5 Top 10 Golden Rules — MCP servers & agent orchestration

1. **Zero stdout on stdio:** route every log, warning & debug print to stderr.
2. **Server is the security wall:** enforce path jails & denylists in code, not prompts.
3. **Ban `shell=True` / `exec()`:** always pass arg arrays to `execFile` / `subprocess`.
4. **Bind local bridges 127.0.0.1:** never expose unauthenticated studio tools on Wi-Fi.
5. **Flatten schemas + enums:** crisp descriptions & enums prevent 80% of bad tool calls.
6. **Cap every response:** keep tool JSON <16 KB with pagination & tail logs.
7. **Async jobs for slow work:** return `job_id` immediately for builds & renders.
8. **Separate coder & auditor:** use read-only auditors and cap automated retries at 2–3.
9. **Hybrid FTS5 + vector RAG:** merge exact symbol & semantic hits with RRF.
10. **CI stdout purity gate:** test 0-byte stdout & path-jail rejection on every PR.

---

## §10 — Per-repo fit (which pack lands where)

| Repo / surface | Packs that fit most | Notes |
|---|---|---|
| **godot4-asset-vault** (MCP server) | 1, 2*, 4, 5, 6, 9 | Strongest fit overall. The book's examples ARE the vault (`godot_vault.mcp_server`, forge_*, DAW IPC 9450, LUFS, 8787/11450). *Pack 2 as migration target, not current code (§11.1) |
| **council-overlay** (local, `~/workspace/council-overlay/`) | **7**, 8, 2*, 5, 9 | Pack 7 speaks directly to the council pilot (WO → coder → hostile RO auditor → handoff files). The overlay's own `sovereign-chain` MCP server (`tools/chain-mcp/server.py`, stdlib-only) is a second MCP surface for Packs 2/5/9. Docs go to its `docs/handbooks/` folder (already holds TS/Node + HTML/CSS/JS 4-packs) — NOT a git repo, no PR |
| **Pathfinder God** (hub/spoke) | 7, 6, 8 | Pack 7: spoke/hub orchestration, evaluator-optimizer, router/dispatcher. Pack 6 §6.6: SSE hub → spoke streaming (spoke already has OkHttp `callbackFlow`; Kotlin 10-pack Pack 4 covers the same ground). Pack 8: chronicle RAG |
| **Toxic Creationz Studio** (MCP client mid-build) | 6, 3*, 5 | Pack 6: DAW bridge, `tcs_probe`, async render jobs. TCS itself is C++ JUCE 9 with NO MCP server inside the DAW — the bridge lives vault-side. *Pack 3 only if a TS MCP client/server is built around it |
| **Sovereign-LexiForge** | 6, 4, 9, 5 | Pack 6: Ollama bridge + GGUF model calls behind an MCP tool. Pack 4: lexicon/voice tool schemas. Pack 9: protocol + stdout-purity tests. Pack 5: path jail for lexicon downloads |
| **IndiOSINT** | 4, 5, 7, 8 | Pack 8: FTS5-first RAG is already decided — hybrid sqlite-vec is the addition. Pack 7: WO-driven reconciliation loops already run this way. Pack 5: path jail for vault imports |
| **Sovereign Tagger** | 4, 5, 6, 9 | Pack 4: Ghost tool schemas + allowlist. Pack 5: sandboxing/secret denylist (SEC1/SEC2 AES-256-GCM is the same boundary in Dart). Pack 6: Whisper transcribe as an async `job_id` — the shape B1 needs |
| **Vision-Engine** | 5, 4 | Lightest fit. Pack 5: path jail for the SAF renamer (the one clear gap). Pack 4: renamer tool schemas |

**Pack with no current home:** Pack 3 (TypeScript MCP SDK) has no existing TS MCP server in
any repo — Glenn's TS surface is Bun spaces with no MCP server today. It is forward-looking,
not a retrofit. Everything else maps to at least one live surface.

**Pack that speaks directly to the council pilot:** Pack 7, unambiguously — Work Orders,
hostile read-only auditors, bounded retries, `SESSION_HANDOFF.md` / `CURRENT_STATE.md` /
`ROADMAP.md`. It formalizes the operating model the pilot will exercise. It does NOT
describe a running system: the pilot has not run (install.ps1 never executed, no live
handshake).

---

## §11 — Corrections & caveats (strongest first)

### 11.1 HEADLINE — Both of Glenn's MCP servers are hand-rolled stdlib, NOT FastMCP

Verified in code, 5 Dec 2026. The vault's `tools/audio_studio_mcp_server.py` docstring:
"Stdio MCP server … needs no third-party MCP package" — a hand-rolled JSON-RPC loop over
`audio_studio_tools.TOOLS` (exactly 20 tools, verified by import), `PROTOCOL_VERSION =
"2024-11-05"`, 1 MiB caps on stdio lines and HTTP bodies. The overlay's
`tools/chain-mcp/server.py` (`sovereign-chain` v0.1.0) is likewise "Standard library only …
All diagnostics go to stderr", `PROTOCOL_VERSION = "2024-11-05"`, never writes outside its
chain root, never touches the network, never reads/writes secrets. **Consequence:** Pack 2's
`@mcp.tool()` / lifespan / `Context` templates do not apply verbatim to either server —
they apply to a FastMCP migration or to a new server. The Local AI notes already flagged
this for the vault (§3.2); the new book re-raises the same trap by presenting FastMCP as
the default. Also: the vault's optional HTTP endpoint (`--http --port 8790`) is a
single-shot JSON-RPC POST — "not MCP streamable HTTP (no SSE, no session), so a
spec-compliant streamable-HTTP client will not interoperate with it" (server docstring).
Pack 1/6's Streamable HTTP guidance therefore does NOT describe the vault's HTTP endpoint.

### 11.2 Pack 9's `create_in_memory_session` does not exist in the official Python SDK

Verified against the current SDK docs (`py.sdk.modelcontextprotocol.io/v1/testing/`):
the documented in-memory helper is `create_connected_server_and_client_session` from
`mcp.shared.memory` ("The Python SDK offers the `create_connected_server_and_client_session`
function to create a session using an in-memory transport. I know, I know, the name is too
long..."). Pack 9 §9.2's `async with create_in_memory_session(mcp) as session:` will
`NameError`/`ImportError` as written. Correct form:

```python
from mcp.shared.memory import create_connected_server_and_client_session

async with create_connected_server_and_client_session(mcp._mcp_server) as session:
    tools = await session.list_tools()
```

Related: SDK v2 renamed `FastMCP` → `MCPServer` and added an in-memory `Client(server)`
that takes a server object directly (no separate process, port, or network). The book's
Pack 2 import (`from mcp.server.fastmcp import FastMCP`) is the v1-era spelling — still
working, but no longer the current name.

### 11.3 Pack 2's `PYTHONUNBUFFERED=1` does NOT redirect stdout to stderr — wrong

Pack 2 §2 (stdio trap) says: "Redirect `sys.stdout` to `sys.stderr` during library imports
or set `PYTHONUNBUFFERED=1`." `PYTHONUNBUFFERED=1` only disables output buffering; bytes
still go to stdout, just unbuffered — it does nothing to protect stdio JSON-RPC frames.
The redirect (`sys.stdout = sys.stderr`, or capturing stdout at the file-descriptor level)
is the real fix; the env var is not an alternative to it. Do not copy that line into a
server.

### 11.4 Pack 2's "logging.StreamHandler(sys.stderr) globally so third-party libraries never corrupt stdio" overpromises

Configuring the `logging` module only affects `logging` calls. It does nothing about
third-party libraries that `print()` directly to stdout. The sentence reads as a guarantee;
it is at most one layer. The redirect (§11.3) is the layer that actually covers `print()`.

### 11.5 Pack 6's "serialize writes via SQLite WAL" is not serialization

SQLite WAL mode allows concurrent readers plus one writer; it does not serialize writers.
A second concurrent writer gets `SQLITE_BUSY` unless a `busy_timeout` is set or an
application lock queues it. WAL alone is not a write-serialization strategy — pair it with
an `asyncio.Lock` (which the book also names) or `PRAGMA busy_timeout`. As written, the
table row invites a "WAL = safe concurrent writes" misreading.

### 11.6 The book names no MCP protocol version; the vault pins an old one

The book never cites a protocol version. The vault and the chain server both pin
`2024-11-05` — the pre-Streamable-HTTP spec (Streamable HTTP arrived in 2025-03-26).
Current SDK docs reference newer versions (e.g. `2026-07-28` in the Python SDK
troubleshooting docs, which also note the modern protocol has no server-initiated
requests). A FastMCP migration or a new server should negotiate a current version, not
copy the vault's pinned `2024-11-05` — and the vault's pin is a deliberate compatibility
choice for its hand-rolled server, not a recommendation.

### 11.7 Unsourced figures — guidance, not measurements

"Eliminate 80% of wasted agent retries" (Pack 4), "2x more reliable" (Pack 4 envelope),
"5–10x lower token usage" (Pack 8), "<40ms startup" (Pack 3), "prevents 80% of bad tool
calls" (Pack 10 rule 5). None is sourced or measured against Glenn's apps. Treat as
directional; the golden-eval pack (§9.4) is the mechanism that would actually measure
tool-pick accuracy for the vault's 20 tools.

### 11.8 Pack 3 assumes Node/npm; Glenn's TS runtime is Bun

TS/Node notes: the gmail-inbox space runs Bun (`bun@1.3.10`, `bun build`), not Node.
Pack 3's esbuild step is redundant under Bun (`bun build` bundles natively), `npx
@modelcontextprotocol/inspector` becomes `bunx @modelcontextprotocol/inspector`, and
`node:` builtins work under Bun. The `execFile` / `console.error` / Zod discipline
transfers unchanged. Do not re-platform the TS workspace to Node to follow Pack 3.

### 11.9 Pack 5's Bearer middleware reads the token at import time

`EXPECTED = os.environ["MCP_LOCAL_TOKEN"]` at module scope raises `KeyError` at import if
the variable is unset — the server crashes on boot rather than failing per-request with
401. Fail-closed, but crashy: prefer `os.environ.get(...)` with an explicit startup check
that logs a clear error, or lazy-load per request.

### 11.10 The book gets Ollama's port RIGHT (unlike the Local AI handbook)

Pack 6 §6.3 bridges Ollama at `http://127.0.0.1:11450` — Glenn's actual host-daemon port
(`studio_service/foundry_config.py:68`, `tools/audio_studio_tools.py:43` — "never hardcode
11434"). The Local AI handbook defaulted to 11434 and needed a §7.2 correction; this book
needs none. Same for the REST port: the book's `uvicorn.run(app, host="127.0.0.1",
port=8787)` is the vault's real `VAULT_API_PORT` default. The book was clearly written
against the vault's actual config — which is also why §11.1 matters: it describes the
vault's shape while prescribing an SDK the vault doesn't use.

### 11.11 Pack 7's retry budget matches Glenn's own rules — use it as the citation

`max_retries: 2` and "if the same test fails twice with the same stack trace, stop and
escalate" is the Pathfinder RSI pilot's rule (one change per batch, revert on two
worsening batches, never grade your own chain change) and the shape of every
reconciliation loop run this week. When a coding agent asks "how many retries?", the
answer is 2, citing both the book and the RSI pilot — not an open-ended loop.

### 11.12 Pack 8's FTS5 + sqlite-vec hybrid is a proposal, not installed anywhere

No `sqlite3` import exists in the vault's `tools/audio_studio_tools.py`, and the vault has
no `search_assets` tool (Pack 2's example is invented). FTS5-first is a real, decided
thing in IndiOSINT (Glenn's call, 4 Dec) — Pack 8's hybrid is the next step there, with
sqlite-vec as the addition. Do not present the hybrid as already running in the vault.

### 11.13 Duplication with the Kotlin 10-pack — read once, cross-ref

Pack 6 §6.6 (SSE FastAPI → Kotlin OkHttp `callbackFlow`) covers the same ground as the
Kotlin 10-pack's Pack 4 (networking / `callbackFlow` connectivity). Read the Kotlin side
for the Android half, this book for the FastAPI half; do not re-teach either.

### 11.14 Cross-references (read these instead of repeating them)

- **Local AI notes** (§3.2 MCP stdio vs HTTP, §7.2 Ollama port 11434 vs 11450): the
  stdio-vs-HTTP table and the vault-not-FastMCP flag live there first; this book deepens
  both. The book's 11450 agrees with the §7.2 correction.
- **Python API notes**: FastAPI service-layer shape, async subprocess discipline, argv /
  `-nostdin` / timeout rules (Pack 2 §2.4 and Pack 5 §5.4 are the MCP-flavoured version
  of the same rules; the Python notes' Template A ffprobe wrapper is the pattern).
- **TypeScript/Node notes**: Bun-first tooling reality (§11.8), Hono as the TS web
  framework pick, Zod 4. Pack 3's Node assumptions need the Bun translation.
- **Docker/DevOps notes**: containerized Ollama / bridge deployment — the book's
  127.0.0.1 binding rule is the local-dev half; the Docker notes cover the
  container-network half (Ollama 11434 is container-internal only).
- **Git/CI-CD notes**: the stdout-purity gate (§9.6) is a CI workflow file change —
  same token-scope constraint as the Tagger M7 patch (this VM's token cannot touch
  `.github/workflows/*`; draft-from-here, Glenn applies it).
- **QA notes**: Pack 9 is the hermetic rule (QA Pack 2) specialized for MCP; the vault's
  suite already runs hermetic (socketpair + mocked Ollama/TCS, `tmp_path`, REST smoke on
  18787). The golden-eval idea (§9.4) has no QA-notes equivalent yet — it is new.
