#!/usr/bin/env python3
"""Plays a media URL on a receiver as an AirPlay Video sender and checks the event itemPlayedToEnd.

Usage: check_end_of_item.py <host> <port> <http URL of the media> <length in seconds>
The media must have a length of 6 s or more. The receiver must need no PIN.
"""
import plistlib
import socket
import sys
import threading
import time
import uuid

ITEM = str(uuid.uuid4()).upper()
SESSION = str(uuid.uuid4()).upper()
events = []


def request(conn, method, path, body=b"", headers=""):
    head = f"{method} {path} HTTP/1.1\r\nX-Apple-Session-ID: {SESSION}\r\n{headers}Content-Length: {len(body)}\r\n\r\n"
    conn.sendall(head.encode() + body)
    data = b""
    while b"\r\n\r\n" not in data:
        data += receive(conn)
    head, _, body = data.partition(b"\r\n\r\n")
    length = next((int(l.split(b":")[1]) for l in head.split(b"\r\n") if l.lower().startswith(b"content-length")), 0)
    while len(body) < length:
        body += receive(conn)


def receive(conn):
    data = conn.recv(65536)
    if not data:
        sys.exit("the receiver closed the connection")
    return data


def read_events(conn):
    while data := conn.recv(65536):
        if b"/event" in data:
            events.append(data.decode())
            conn.sendall(b"HTTP/1.1 200 OK\r\nContent-Length: 0\r\n\r\n")


def main():
    host, port, url, length = sys.argv[1], int(sys.argv[2]), sys.argv[3], int(sys.argv[4])
    reverse = socket.create_connection((host, port))
    reverse.sendall(
        f"POST /reverse HTTP/1.1\r\nUpgrade: PTTH/1.0\r\nConnection: Upgrade\r\nX-Apple-Purpose: event\r\n"
        f"X-Apple-Session-ID: {SESSION}\r\nContent-Length: 0\r\n\r\n".encode())
    threading.Thread(target=read_events, args=(reverse,), daemon=True).start()
    time.sleep(0.5)
    conn = socket.create_connection((host, port))

    def poll(seconds):
        for _ in range(seconds * 2):
            request(conn, "GET", "/playback-info")
            time.sleep(0.5)
        return len(events)

    request(conn, "GET", "/server-info")
    play = {"uuid": ITEM, "Content-Location": url, "Start-Position-Seconds": 0.0}
    request(conn, "POST", "/play", plistlib.dumps(play, fmt=plistlib.FMT_BINARY),
            "Content-Type: application/x-apple-binary-plist\r\n")
    request(conn, "POST", "/rate?value=1.0")
    counts = [poll(2), poll(length + 2)]
    request(conn, "POST", f"/scrub?position={length - 2}.0")
    counts.append(poll(5))
    named = all("itemPlayedToEnd" in e and ITEM in e for e in events)
    print(f"events before the end: {counts[0]}, after it: {counts[1]}, after a second end: {counts[2]}, correct item: {named}")
    sys.exit(counts != [0, 1, 2] or not named)


if __name__ == "__main__":
    main()
