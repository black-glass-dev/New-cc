#!/usr/bin/env python3
"""Verify an explicitly requested fresh-install DEBUG candidate, not an update patch."""
import hashlib
import json
from pathlib import Path
import re
import subprocess
import sys
import zipfile


SIGNING_RE = re.compile(r'Verified using (v[123]) scheme[^:]*:\s*(true|false)')


def parse_signing(text):
    """Return {'v1': bool, 'v2': bool, 'v3': bool} from apksigner verify --verbose output."""
    schemes = {match.group(1): match.group(2) == 'true' for match in SIGNING_RE.finditer(text)}
    return {key: schemes.get(key, False) for key in ('v1', 'v2', 'v3')}


def parse_badging(text):
    """Package identity, SDK range and native ABIs from aapt2 dump badging."""
    identity = re.search(r"package: name='([^']+)' versionCode='(\d+)'", text)
    min_sdk = re.search(r"^minSdkVersion:'(\d+)'", text, re.MULTILINE)
    target_sdk = re.search(r"targetSdkVersion:'(\d+)'", text)
    native = re.search(r"native-code: (.+)", text)
    return dict(
        package=identity.group(1) if identity else None,
        version_code=int(identity.group(2)) if identity else None,
        min_sdk=int(min_sdk.group(1)) if min_sdk else None,
        target_sdk=int(target_sdk.group(1)) if target_sdk else None,
        abis=re.findall(r"'([^']+)'", native.group(1)) if native else [],
        debuggable='application-debuggable' in text,
    )


def verify(apk, signer, version, revision):
    if not version.isdigit() or not 2 <= int(version) <= 2100000000:
        raise ValueError('Invalid candidate version')
    if not re.fullmatch(r'[0-9a-f]{40}', revision):
        raise ValueError('An exact source revision is required')
    file = Path(apk)
    result = subprocess.run([signer, 'verify', '--verbose', '--print-certs', apk],
                            check=True, text=True, capture_output=True)
    certificates = result.stdout
    with zipfile.ZipFile(file) as archive:
        if archive.testzip() is not None:
            raise ValueError('APK zip is corrupt (CRC error)')
    matches = re.findall(r'Signer #\d+ certificate SHA-256 digest: ([0-9a-fA-F]{64})\b', certificates)
    if len(matches) != 1:
        raise ValueError('Exactly one verified APK signer is required')
    schemes = parse_signing(certificates)
    # Android 7+ installers rely on the v2 block; a v1-only APK is rejected by some installers.
    if not schemes['v2']:
        raise ValueError('APK Signature Scheme v2 is missing; the installer may reject it')
    badging = subprocess.run([str(Path(signer).with_name('aapt2')), 'dump', 'badging', apk],
                             check=True, text=True, capture_output=True).stdout
    info = parse_badging(badging)
    if info['package'] != 'com.owncut.app' or info['version_code'] != int(version):
        raise ValueError('Fresh-install APK package/version mismatch')
    if not info['debuggable']:
        raise ValueError('This publishing route is restricted to debug test APKs')
    if info['min_sdk'] is None:
        raise ValueError('aapt2 output has no sdkVersion line; cannot confirm the phone SDK range')
    if info['min_sdk'] > 26:
        raise ValueError(f"minSdk must be 26 or lower for supported phones (observed {info['min_sdk']})")
    metadata = dict(packageName=info['package'], versionCode=int(version), sourceRevision=revision,
                    apkSha256=hashlib.sha256(file.read_bytes()).hexdigest(),
                    apkBytes=file.stat().st_size,
                    signerSha256=matches[0].lower(), signatureSchemes=schemes,
                    minSdk=info['min_sdk'], targetSdk=info['target_sdk'], abis=info['abis'],
                    format='fresh-install-debug-apk',
                    updateCompatibility='not-guaranteed', stableSigning=False,
                    deviceValidation='not-run', phoneValidation='owned-by-user; not asserted by CI',
                    warning='Back up projects before uninstalling; uninstall may remove app-local data. '
                            'This temporary debug signer may change between builds.')
    (file.parent/'fresh-install-metadata.json').write_text(json.dumps(metadata, indent=2)+'\n')
    print('Fresh-install debug APK identity verified; update compatibility NOT asserted')
    print('Signature schemes: ' + ', '.join(f"{k}={'yes' if v else 'no'}" for k, v in schemes.items()))
    print(f"minSdk={info['min_sdk']} targetSdk={info['target_sdk']} abis={','.join(info['abis'])} bytes={file.stat().st_size}")


if __name__ == '__main__':
    if len(sys.argv) != 5:
        sys.exit('Usage: verify_fresh_install.py apk apksigner version sourceRevision')
    verify(*sys.argv[1:])
