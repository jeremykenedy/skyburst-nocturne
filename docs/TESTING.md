# Testing

Run the option tests, installer tests, privacy and documentation checks, style check, and Android build with:

```bash
bash test.sh
bash build.sh
```

Run Android Lint after the build so it can inspect the compiled classes:

```bash
SDK="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
"$SDK/cmdline-tools/latest/bin/lint" --exitcode --text stdout \
  --resources res --sources src --classpath build/classes \
  --compile-sdk-version 36 --sdk-home "$SDK" --java-language-level 8 .
```

The Java tests cover option mapping, invalid value fallback, random choices, six shell families, repeated displays, crackle children, ember and smoke expiry, and timing across 30 and 60 fps. Python tests cover installer device selection, prompts, URL and redirect restrictions, release metadata, checksum parsing, size limits, temporary file cleanup, install, and uninstall behavior.

The version 1.0.0 release candidate was installed on a Google TV emulator (Android 14 API 34, 1920 x 1080). The settings activity, settings schema and values, and animated preview were checked. Pixel comparison of captures three seconds apart confirmed active animation. The production emulator denied root-only DreamService activation, so direct DreamService lifecycle behavior remains unverified. Details and screenshots are in [device verification](VERIFICATION.md). No physical TV was used.


For version 1.1.0, capture at least two frames during an active burst and record at least one complete launch, burst and fade cycle. Exercise smoke Off and Heavy, each shell family, reflection Off and Bright, each backdrop, and Efficient and High resolution. Pause and resume the preview and dream, then check that motion restarts without a large time jump. Keep saved settings during an in place upgrade. Host tests do not establish visual quality or sustained target performance.
