import os, subprocess, sys, shutil, glob, zipfile, io, re

SDK = r'C:/Users/GZB10/Android/Sdk'
BT = SDK + '/build-tools/34.0.0'
PLATFORM = SDK + '/platforms/android-34/android.jar'
JAVA_HOME = r'C:/Program Files/Microsoft/jdk-17.0.21.102-hotspot'
APP = r'C:/Users/GZB10/study-sprint/android'
WEB = r'C:/Users/GZB10/study-sprint'
OUT = os.environ.get('OUTDIR', APP + '/build')
KEYS = r'C:/Users/GZB10/wallet-book-keys'
KS = KEYS + '/release.jks'
KSPASS = 'walletbook2026'
ALIAS = 'walletbook'

VERSION_CODE = int(os.environ.get('VC', 1))
VERSION_NAME = os.environ.get('VN', '1.0.0')
APK_NAME = os.environ.get('APKNAME', 'sprint-%s.apk' % VERSION_NAME)

os.makedirs(OUT, exist_ok=True)
env = dict(os.environ)
env['JAVA_HOME'] = JAVA_HOME
env['PATH'] = JAVA_HOME + '/bin;' + env.get('PATH', '')


def run(cmd, **kw):
    print('>', os.path.basename(cmd[0]), '...')
    r = subprocess.run(cmd, capture_output=True, text=True, env=env, **kw)
    if r.returncode != 0:
        print('--- STDOUT ---\n', r.stdout[-3000:])
        print('--- STDERR ---\n', r.stderr[-3000:])
        raise SystemExit('FAILED: ' + cmd[0])
    if r.stdout.strip():
        print(r.stdout.strip()[:500])
    return r


# 0. copy web assets into the APK assets dir
assets = APP + '/assets'
os.makedirs(assets, exist_ok=True)
for f in ['index.html', 'tasks.js', 'manifest.webmanifest', 'sw.js', 'icon-192.png', 'icon-512.png']:
    src = os.path.join(WEB, f)
    if os.path.exists(src):
        shutil.copy2(src, os.path.join(assets, f))
    else:
        print('warn: missing', f)

# 0b. cleanup
for d in ['compiled', 'gen', 'obj', 'dex']:
    shutil.rmtree(os.path.join(OUT, d), ignore_errors=True)
for f in glob.glob(os.path.join(OUT, '*.apk')):
    os.remove(f)

# 1. resources
os.makedirs(OUT + '/compiled', exist_ok=True)
run([BT + '/aapt2.exe', 'compile', '--dir', APP + '/res', '-o', OUT + '/compiled'])

# 2. link (version written into manifest)
os.makedirs(OUT + '/gen', exist_ok=True)
mf = io.open(APP + '/AndroidManifest.xml', encoding='utf-8').read()
mf = re.sub(r'android:versionCode="[^"]*"', 'android:versionCode="%d"' % VERSION_CODE, mf)
mf = re.sub(r'android:versionName="[^"]*"', 'android:versionName="%s"' % VERSION_NAME, mf)
io.open(OUT + '/AndroidManifest.xml', 'w', encoding='utf-8').write(mf)
flat = glob.glob(OUT + '/compiled/*.flat')
run([BT + '/aapt2.exe', 'link', '-o', OUT + '/base.apk',
     '-I', PLATFORM,
     '--manifest', OUT + '/AndroidManifest.xml',
     '-A', assets,
     '--java', OUT + '/gen',
     '--min-sdk-version', '23',
     '--target-sdk-version', '34'] + flat)

# 3. java
os.makedirs(OUT + '/obj', exist_ok=True)
srcz = glob.glob(APP + '/src/**/*.java', recursive=True) + glob.glob(OUT + '/gen/**/*.java', recursive=True)
run([JAVA_HOME + '/bin/javac.exe', '-source', '8', '-target', '8',
     '-bootclasspath', PLATFORM, '-classpath', PLATFORM,
     '-encoding', 'UTF-8', '-d', OUT + '/obj'] + srcz)

# 4. dex
os.makedirs(OUT + '/dex', exist_ok=True)
classes = glob.glob(OUT + '/obj/**/*.class', recursive=True)
run([BT + '/d8.bat', '--lib', PLATFORM, '--min-api', '23', '--output', OUT + '/dex'] + classes)

with zipfile.ZipFile(OUT + '/base.apk', 'a', zipfile.ZIP_DEFLATED) as z:
    z.write(OUT + '/dex/classes.dex', 'classes.dex')
print('classes.dex added')

# 5. align + sign
run([BT + '/zipalign.exe', '-f', '4', OUT + '/base.apk', OUT + '/aligned.apk'])
outapk = WEB + '/' + APK_NAME
run([BT + '/apksigner.bat', 'sign', '--ks', KS, '--ks-key-alias', ALIAS,
     '--ks-pass', 'pass:' + KSPASS, '--key-pass', 'pass:' + KSPASS,
     '--out', outapk, OUT + '/aligned.apk'])
run([BT + '/apksigner.bat', 'verify', '--print-certs', outapk])
print('\nAPK OK:', outapk, round(os.path.getsize(outapk) / 1024, 1), 'KB')
