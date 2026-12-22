#!/usr/bin/env python3
"""Control an iPad or iPhone through WebDriverAgent, for repeatable AirPlay sender tests.

WDA_URL=http://<device>:8100 tools/ipad_ui.py <command>
  shot <png> | size | src [chars] | launch <bundle> | tap x y | dtap x y
  drag x1 y1 x2 y2 [secs]      slow drag: secs is the hold time before the move
  fdrag x1 y1 x2 y2 velocity   finger-like drag, velocity in points per second

Setup: clone https://github.com/appium/WebDriverAgent, give its targets your own bundle ID, then run
the WebDriverAgentRunner scheme with `xcodebuild ... test` on the device.
"""
import base64
import json
import os
import sys
import urllib.request

if len(sys.argv) < 2 or "WDA_URL" not in os.environ:
    sys.exit(__doc__)
BASE = os.environ["WDA_URL"].rstrip("/")


def call(method, path, body=None):
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(BASE + path, data=data, method=method, headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(req, timeout=60) as r:
        return json.loads(r.read())


def session():
    # reuse the running session: a new one can bring another app to the front
    sid = call("GET", "/status").get("sessionId")
    return sid or call("POST", "/session", {"capabilities": {"alwaysMatch": {}}})["sessionId"]


def act(path, body):
    print(call("POST", f"/session/{session()}/wda/{path}", body).get("value"))


cmd, args = sys.argv[1], sys.argv[2:]
if cmd == "shot":
    with open(args[0], "wb") as f:
        f.write(base64.b64decode(call("GET", "/screenshot")["value"]))
elif cmd == "size":
    print(call("GET", f"/session/{session()}/window/size")["value"])
elif cmd == "src":
    print(call("GET", "/source?format=description")["value"][:int(args[0]) if args else 20000])
elif cmd == "launch":
    act("apps/launch", {"bundleId": args[0]})
elif cmd in ("tap", "dtap"):
    act("tap" if cmd == "tap" else "doubleTap", {"x": float(args[0]), "y": float(args[1])})
elif cmd in ("drag", "fdrag"):
    points = dict(zip(("fromX", "fromY", "toX", "toY"), map(float, args[:4])))
    if cmd == "drag":
        act("dragfromtoforduration", {**points, "duration": float(args[4]) if len(args) > 4 else 0.5})
    else:
        act("pressAndDragWithVelocity", {**points, "pressDuration": 0.05, "holdDuration": 0.2, "velocity": float(args[4])})
else:
    sys.exit(__doc__)
