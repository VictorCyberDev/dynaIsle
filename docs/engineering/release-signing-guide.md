# Release Signing Guide

Directive §16 Phase 8/9 "Release configuration" / "Signing configuration guidance." This is
guidance for Victor to follow himself, not something this project generates on his behalf — a
release signing key is the one credential in this entire project that must never be generated,
seen, or held by an agent (see "Why this isn't automated" below).

## What's already wired up (`app/build.gradle.kts`, Phase 8)

```kotlin
val hasReleaseSigningConfig = project.hasProperty("DYNAISLE_RELEASE_STORE_FILE")
signingConfigs {
    if (hasReleaseSigningConfig) {
        create("release") {
            storeFile = file(project.property("DYNAISLE_RELEASE_STORE_FILE") as String)
            storePassword = project.property("DYNAISLE_RELEASE_STORE_PASSWORD") as String
            keyAlias = project.property("DYNAISLE_RELEASE_KEY_ALIAS") as String
            keyPassword = project.property("DYNAISLE_RELEASE_KEY_PASSWORD") as String
        }
    }
}
```

When none of these four properties are set (true today, and true in CI), the `release` build type
simply has no signing config at all — `:app:assembleRelease` still works structurally (useful for
confirming the release build *compiles*, which Phase 9 will want) but produces an unsigned, non-
distributable artifact. Nothing breaks and nothing requires secrets to exist just for this to
compile — confirmed by this phase's own CI run, which never sets these properties.

## What Victor needs to do himself, before Phase 9's actual release build

1. **Generate a keystore**, on your own machine, never anywhere this agent can see it:
   ```
   keytool -genkeypair -v -keystore dynaisle-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias dynaisle
   ```
   Store the resulting `.jks` file and its passwords somewhere durable and backed up — **losing
   this keystore means losing the ability to ever publish an update to the same Play Store listing
   again** (Google cannot reissue it; this is an Android/Play platform rule, not a DynaIsle one).
2. **Never commit the keystore file or its passwords to the `VictorCyberDev/dynaIsle` repository**
   (or any repository). Add `*.jks` and `*.keystore` to `.gitignore` if they aren't already (see
   below — added this phase).
3. Supply the four properties above either via a local, untracked `gradle.properties` (in your own
   checkout, never pushed) or as CI secrets, if a future release build ever runs through GitHub
   Actions rather than locally.

## Why this isn't automated by this project

This agent operates inside a cloud sandbox with no durable, private credential storage of its own,
and every file it writes here is pushed to a shared GitHub repository. Generating a release
keystore in this environment would mean either (a) committing the private key material somewhere
Victor would then have to treat as compromised, or (b) holding a credential this agent has no way
to keep confidential or hand over security. Neither is acceptable for a key whose compromise or
loss is effectively permanent and irreversible for the Play Store listing it signs. This is a
considered scope boundary, not an oversight.

## `.gitignore` update (this phase)

Added `*.jks`, `*.keystore`, and a local, untracked `local.properties`-style override pattern so a
future real keystore dropped into the repo root or `app/` by mistake is never accidentally staged.
