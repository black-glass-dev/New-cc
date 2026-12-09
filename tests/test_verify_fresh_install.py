#!/usr/bin/env python3
"""Host tests for the fresh-install APK parsers (apksigner and aapt2 output). No Android tools needed."""
import importlib.util
from pathlib import Path

spec = importlib.util.spec_from_file_location('verify', Path(__file__).resolve().parents[1] / 'scripts/verify_fresh_install.py')
verify = importlib.util.module_from_spec(spec)
spec.loader.exec_module(verify)

SIGNER = """Verifies
Verified using v1 scheme (JAR signing): false
Verified using v2 scheme (APK Signature Scheme v2): true
Verified using v3 scheme (APK Signature Scheme v3): true
Verified using v4 scheme (APK Signature Scheme v4): false
Signer #1 certificate SHA-256 digest: 9f2b6c1e7a4d8e0f1b2c3d4e5f60718293a4b5c6d7e8f90123456789abcdef01
"""
BADGING = """package: name='com.owncut.app' versionCode='1208' versionName='0.2.1208' compileSdkVersion='36'
minSdkVersion:'26'
targetSdkVersion:'36'
application-debuggable
native-code: 'arm64-v8a' 'x86_64'
"""


def test_signing_schemes():
    assert verify.parse_signing(SIGNER) == {'v1': False, 'v2': True, 'v3': True}


def test_v1_only_is_reported_without_v2():
    text = SIGNER.replace('(APK Signature Scheme v2): true', '(APK Signature Scheme v2): false')
    assert verify.parse_signing(text)['v2'] is False


def test_badging_identity_and_abis():
    info = verify.parse_badging(BADGING)
    assert info == {'package': 'com.owncut.app', 'version_code': 1208, 'min_sdk': 26, 'target_sdk': 36,
                    'abis': ['arm64-v8a', 'x86_64'], 'debuggable': True}


def test_real_aapt2_minsdk_line_is_read():
    # Exact aapt2 lines from CI run 47674219293: aapt2 prints minSdkVersion, not sdkVersion.
    real = ("package: name='com.owncut.app' versionCode='1220' versionName='0.2.1220' platformBuildVersionName='16'\n"
            "minSdkVersion:'26'\ntargetSdkVersion:'36'\napplication-debuggable\n")
    info = verify.parse_badging(real)
    assert info['min_sdk'] == 26 and info['target_sdk'] == 36 and info['version_code'] == 1220


def test_badging_without_debug_flag():
    assert verify.parse_badging(BADGING.replace('application-debuggable\n', ''))['debuggable'] is False


if __name__ == '__main__':
    for name, value in list(globals().items()):
        if name.startswith('test_') and callable(value):
            value()
    print('verify_fresh_install parser tests passed')
