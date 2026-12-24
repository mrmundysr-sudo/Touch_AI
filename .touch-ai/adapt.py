"""Apply the initial Touch AI Android configuration to pinned PocketPal source."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

def replace(path, old, new):
    target = ROOT / path
    text = target.read_text()
    if old in text:
        target.write_text(text.replace(old, new))
    elif new not in text:
        raise SystemExit(f'Upstream changed: expected text missing in {path}')

app = ROOT / 'app.json'
data = json.loads(app.read_text())
data['displayName'] = 'Touch AI'
# Preserve the internal React Native registration name used by native code.
app.write_text(json.dumps(data, indent=2) + '\n')
replace('android/app/src/main/res/values/strings.xml', '>PocketPal</string>', '>Touch AI</string>')
replace('android/app/build.gradle', 'applicationId "com.pocketpalai"', 'applicationId "com.mundymorning.touchai"')
replace('android/app/build.gradle', 'versionCode 163', 'versionCode 1')
replace('android/app/build.gradle', 'versionName "1.25.1"', 'versionName "0.1.0"')
replace('android/app/build.gradle', 'apply plugin: "com.google.gms.google-services"', 'if (file("google-services.json").exists()) {\n    apply plugin: "com.google.gms.google-services"\n}')
replace('src/screens/AboutScreen/AboutScreen.tsx', '                PocketPal AI\n', '                Touch AI\n')
replace('src/screens/AboutScreen/__tests__/AboutScreen.test.tsx', "getByText('PocketPal AI')", "getByText('Touch AI')")
# Preserve upstream emulator exclusions and exclude only replaced publishing automation tests.
replace('jest.config.js', "testPathIgnorePatterns: ['/node_modules/', '/e2e/'],", "testPathIgnorePatterns: [\n    '/node_modules/',\n    '/e2e/',\n    'scripts/__tests__/(release-plus-mode|ios-llama-metal)\\\\.test\\\\.js$',\n  ],")
# Keep copyright, original project links, support text, and third-party notices.
locale = ROOT / 'src/locales/en.json'
# Only replace the explicit welcome brand strings, retaining upstream acknowledgments.
text = locale.read_text().replace('"brand": "PocketPal"', '"brand": "Touch AI"').replace('"eyebrow": "Welcome to PocketPal"', '"eyebrow": "Welcome to Touch AI"')
locale.write_text(text)
# Use upstream's documented ungated source-build path for voice and local API.
env = '''FIREBASE_FUNCTIONS_URL=
APPCHECK_DEBUG_TOKEN_ANDROID=
APPCHECK_DEBUG_TOKEN_IOS=
SUPABASE_URL=
SUPABASE_ANON_KEY=
PALSHUB_API_BASE_URL=
APP_URL=pocketpal://app
ENABLE_PALSHUB_INTEGRATION=false
ENABLE_AUTHENTICATION=false
ENABLE_OFFLINE_MODE=true
GOOGLE_IOS_CLIENT_ID=
GOOGLE_WEB_CLIENT_ID=
'''
(ROOT / '.env.example').write_text(env)
(ROOT / '.env').write_text(env)
# Retain upstream README as developer/attribution documentation.
readme = ROOT / 'README.md'
if not (ROOT / 'UPSTREAM_README.md').exists():
    (ROOT / 'UPSTREAM_README.md').write_text(readme.read_text())
readme.write_text((ROOT / '.touch-ai/README.md').read_text())
print('Touch AI Android configuration applied.')
