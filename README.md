![Icon](icon-preview.png)

# Ghidra App Bundle

[![License](https://img.shields.io/github/license/realk1ko/ghidra-app-bundle.svg)](https://github.com/realk1ko/ghidra-app-bundle/blob/master/LICENSE)

A macOS app bundle for the Homebrew Ghidra install.

## Setup

```bash
cp -R /path/to/Ghidra.app /Applications/
codesign --force --sign - /Applications/Ghidra.app
```

The bundle is complete as checked in. Copying it to `Applications` is all it
takes. Signing is optional.

On launch, the bundle adds a Java class patch to
`/opt/homebrew/opt/ghidra/libexec/Ghidra/patch` if it is missing or stale, then
execs `/opt/homebrew/opt/ghidra/bin/ghidraRun`.

## About the Icon

macOS applies the system icon treatment (background and insets) only to icons it
reads from an app bundle. An icon set explicitly through AppKit (`-Xdock:icon`,
`Taskbar.setIconImage`) is drawn flat. Two things make Ghidra use the bundle
icon consistently:

1. The launcher exports `CFProcessPath` pointing at itself. AppKit derives the
   main bundle from the executable path, which after exec is the JDK's
   `bin/java`. The JDK finds no `CFBundleIconFile` there and uses its
   generic Java icon. `CFProcessPath` is CoreFoundation's override for that
   path, so the main bundle resolves to `Ghidra.app` and the JDK leaves the icon
   alone.
2. `Resources/NoDockIcon.java` rewrites
   `LookAndFeelUtils.performPlatformSpecificFixups()`, Ghidra's own
   `Taskbar.setIconImage` call, to a no-op using the JDK's `java.lang.classfile`
   API. The class goes into Ghidra's `Ghidra/patch` directory, which is loaded
   ahead of the release JARs. The launcher runs the patch before starting
   Ghidra whenever the patched class is missing or older than `Docking.jar`,
   so it survives a `brew upgrade` on its own.

## Notes

- The launcher reads the JDK path from Homebrew's `ghidraRun` wrapper unless
  `JAVA_HOME` is already set.
- Child processes inherit `CFProcessPath` and also identify as `Ghidra.app`.
- The icon source is the layered Icon Composer file `Ghidra.icon`, whose dragon
  layer is based on the official Ghidra logo. `build-icon.sh` compiles it into
  `Resources/Assets.car` (requires Xcode 26+), which macOS 26 uses via
  `CFBundleIconName`. `Ghidra.icns` is the fallback for older systems and is
  rendered from the same dragon layer.