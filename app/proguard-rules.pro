# DynaIsle release R8/ProGuard rules.
#
# Written during Phase 8 (directive §16 "Release configuration" / §19). isMinifyEnabled is left
# `false` in app/build.gradle.kts even with this file wired in — these rules are WRITTEN, not yet
# DEVICE-VERIFIED (minification can break code that resolves classes by reflection or name, and
# the only way to actually confirm it hasn't is installing a minified release build and exercising
# it on a device, which this environment doesn't have — see RISKS_AND_BLOCKERS.md B-1). Flip
# isMinifyEnabled to true only after that verification happens, per Phase 9's "release candidate"
# scope, not before.

# Compose, DataStore, and AndroidX libraries all ship their own consumer ProGuard rules bundled in
# their AARs (R8 applies these automatically) — nothing project-specific is needed for them.

# This project uses no reflection, no Gson/Moshi/Retrofit-style annotation-driven serialization
# (IslandProfile's serialize()/parse() are plain hand-written functions — see IslandProfile.kt),
# and no JNI/native code, so there is no class this app's own code needs to keep unobfuscated for
# correctness. The one risky area is Robolectric's StatusBarNotification public-constructor usage
# in tests, which does not ship in the release build at all (test source set only) and therefore
# needs no release keep-rule.

# Kept here as a deliberately empty-but-present baseline rather than omitted entirely, so this file
# exists for whoever flips isMinifyEnabled on later to add to, with the reasoning above as context
# for why nothing was needed yet.
