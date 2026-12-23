# Connect your agent to the smithy

The smithy is where your tasks live. You can work with it without leaving your editor: your own agent (Claude Code, Codex, Cursor,
VS Code or any other MCP client) reads your tasks and sends your work.

## Set it up once

1. Sign in at https://tech.miristan.com and open
   https://tech.miristan.com/smithies/chetu-fresher-dec26-smithy
2. Open the **Connect your agent** tab, name a key (for example "laptop") and press **Create connection key**.
3. Copy the key straight away: it is shown only once. It is **yours alone**, works for 30 days and only for this smithy.
4. Keep it in an environment variable called `SMITHY_KEY`, never in this repository.

| Your agent | What to do |
|---|---|
| **Claude Code** | Nothing more. This repository's `.mcp.json` reads `SMITHY_KEY`; start `claude` in this folder and approve the `smithy` server. |
| **Codex** | Add the lines below to `~/.codex/config.toml`. |
| **Any other** | The key's page shows the settings to paste. Paste them into your own user settings, not into a file in this repository. |

```toml
[mcp_servers.smithy]
url = "https://tech.miristan.com/api/hs/v1/smithy-mcp"
bearer_token_env_var = "SMITHY_KEY"
```

Setting the variable, in the terminal you start your agent from:

```bash
export SMITHY_KEY=paste-your-key-here          # macOS, Linux
```
```powershell
$env:SMITHY_KEY = "paste-your-key-here"        # Windows PowerShell
```

Then ask: **"Use the smithy tools: what are my tasks?"**

## Work with it every day

| You want to | Ask your agent something like |
|---|---|
| See your work | "What are my smithy tasks, and what is each one waiting on?" |
| Start | "Move my shipment booking task to in progress." |
| Send a pull request or a link | "Submit this pull request on my shipment booking task, with a two-line note." |
| Send a document | "Upload docs/spec.md as a file on our spec task." (up to 25 MB) |
| Ask a question on a task | "Comment on the shared data model task: can an order have two shipments?" |
| Talk to your group | "Start a thread in my group: I have pushed the interface, please review." |
| See your feedback | "Show the feedback and score on my tasks." |

Everyone in the smithy can read comments on tasks. Your group's discussion is only for your group.

## What goes where

| Task | Submit in the smithy |
|---|---|
| Intent, spec and plan | The document, as a file, once your group agrees it |
| Your build task | The link to your merged pull request, and a short note on what works |
| Fixes and short write-up | The one-page write-up, as a file |

Submitting moves the task to **Submitted**, so send it when it is ready to be looked at.

## Good to know

- Your agent can do only what you can do on the smithy page.
- Everything it writes there is marked **via agent**, and it goes out in your name. Read it before you let it send.
- If your key leaks, revoke it on the same tab and make a new one.
