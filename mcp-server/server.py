"""Companion MCP server for FOMC Chair Spatial (PICO OS 6).

Forwards live macro scenarios to the app's loopback HTTP bridge on
`http://127.0.0.1:8765/api/scenario` via `adb forward tcp:8765 tcp:8765`.
Zero external API keys or subscriptions required.
"""

from __future__ import annotations

import json
import sys
import urllib.error
import urllib.request
from typing import Optional

BRIDGE_BASE_URL = "http://127.0.0.1:8765"
BRIDGE_URL = f"{BRIDGE_BASE_URL}/api/scenario"
HEALTH_URL = f"{BRIDGE_BASE_URL}/health"


def _post_scenario(payload: dict) -> dict:
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(
        BRIDGE_URL,
        data=data,
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=5) as resp:
        return json.loads(resp.read().decode("utf-8"))


def check_bridge_health() -> str:
    """Check whether FOMC Chair Spatial's local MCP bridge is reachable."""
    try:
        with urllib.request.urlopen(HEALTH_URL, timeout=3) as resp:
            return f"Bridge reachable: {resp.read().decode('utf-8')}"
    except urllib.error.URLError as exc:
        return (
            f"Bridge unreachable at {HEALTH_URL} ({exc}). "
            "Ensure the app is running and run: adb forward tcp:8765 tcp:8765"
        )


def push_fomc_scenario(
    title: str,
    inflation: str,
    unemployment: str,
    current_rate: float,
    headline: str = "",
    subtitle: str = "LIVE CASE · MCP PUSHED",
    taylor_rule_target: Optional[float] = None,
    milestone_title: str = "",
    milestone_body: str = "",
) -> str:
    """Push a live macro scenario into Today's Live Call inside FOMC Chair Spatial."""
    payload = {
        "title": title,
        "subtitle": subtitle,
        "inflation": inflation,
        "unemployment": unemployment,
        "current_rate": current_rate,
        "headline": headline,
        "milestone_title": milestone_title,
        "milestone_body": milestone_body,
    }
    if taylor_rule_target is not None:
        payload["taylor_rule_target"] = taylor_rule_target
    try:
        result = _post_scenario(payload)
        return f"Scenario pushed successfully: {json.dumps(result)}"
    except urllib.error.URLError as exc:
        return (
            f"Could not reach FOMC Chair Spatial at {BRIDGE_URL} ({exc}). "
            "Ensure the app is running and run: adb forward tcp:8765 tcp:8765"
        )


def _run_mcp_server() -> None:
    try:
        from mcp.server.fastmcp import FastMCP
    except ImportError:
        print(
            "Missing dependency: install with `pip install -r mcp-server/requirements.txt`",
            file=sys.stderr,
        )
        raise SystemExit(1)

    mcp = FastMCP("fomc-chair-spatial")
    mcp.tool()(check_bridge_health)
    mcp.tool()(push_fomc_scenario)
    mcp.run()


if __name__ == "__main__":
    if "--health" in sys.argv:
        print(check_bridge_health())
    elif "--test" in sys.argv:
        print(
            push_fomc_scenario(
                title="2026 Tariff Shock",
                inflation="3.8%",
                unemployment="4.4%",
                current_rate=4.25,
                headline="Import Prices Surge as Supply Chains Reprice",
                taylor_rule_target=4.00,
                milestone_title="TARIFF ANNOUNCEMENT",
                milestone_body="Markets reprice two fewer cuts as core goods inflation ticks higher.",
            )
        )
    else:
        _run_mcp_server()
