#!/usr/bin/env python3
"""Fail-fast security contract checks for the FluxKey Android manifest."""

from pathlib import Path
import sys
import xml.etree.ElementTree as ET

ANDROID_NS = "{http://schemas.android.com/apk/res/android}"
MANIFEST_PATH = Path("app/src/main/AndroidManifest.xml")
EXPECTED_SERVICE = ".ime.FluxKeyInputMethodService"
EXPECTED_BIND_PERMISSION = "android.permission.BIND_INPUT_METHOD"
EXPECTED_ACTION = "android.view.InputMethod"


def fail(message: str) -> None:
    print(f"MANIFEST CONTRACT FAILED: {message}", file=sys.stderr)
    raise SystemExit(1)


def main() -> None:
    if not MANIFEST_PATH.is_file():
        fail(f"missing {MANIFEST_PATH}")

    root = ET.parse(MANIFEST_PATH).getroot()
    permissions = [
        item.get(ANDROID_NS + "name", "")
        for item in root.findall("uses-permission")
    ]
    if permissions:
        fail(f"unexpected permissions declared: {permissions}")

    application = root.find("application")
    if application is None:
        fail("application element is missing")

    service = next(
        (
            item
            for item in application.findall("service")
            if item.get(ANDROID_NS + "name") == EXPECTED_SERVICE
        ),
        None,
    )
    if service is None:
        fail(f"{EXPECTED_SERVICE} service declaration is missing")
    if service.get(ANDROID_NS + "permission") != EXPECTED_BIND_PERMISSION:
        fail("IME service must be protected by BIND_INPUT_METHOD")
    if service.get(ANDROID_NS + "exported") != "true":
        fail("IME service must be exported for Android to bind it")

    actions = {
        action.get(ANDROID_NS + "name")
        for item in service.findall("intent-filter")
        for action in item.findall("action")
    }
    if EXPECTED_ACTION not in actions:
        fail("IME service is missing android.view.InputMethod intent action")

    metadata = {
        item.get(ANDROID_NS + "name"): item.get(ANDROID_NS + "resource")
        for item in service.findall("meta-data")
    }
    if metadata.get("android.view.im") != "@xml/method":
        fail("IME service is missing @xml/method metadata")

    if application.get(ANDROID_NS + "allowBackup") != "false":
        fail("allowBackup must remain disabled for the keyboard app")
    if application.get(ANDROID_NS + "usesCleartextTraffic") != "false":
        fail("cleartext traffic must remain disabled")

    print("MANIFEST CONTRACT PASSED")


if __name__ == "__main__":
    main()
