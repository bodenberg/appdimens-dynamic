################################################################################
# AppDimens Dynamic satellite — appdimens-dynamic-units — proguard-rules.pro
#
# LIVE at AAR build time (release isMinifyEnabled = true): the satellite is
# PRE-SHRUNK and PRE-OPTIMIZED, never obfuscated (-dontobfuscate — renaming
# happens once, in the consuming app's own R8 pass).
#
# The public API is fully retained here because published AARs must not strip
# members apps call by name; core rules arrive transitively from appdimens-
# dynamic's consumer-rules.pro (merged into THIS module's R8 run as well).
# Internal helpers (e.g. com.appdimens.dynamic.auto.** internals, if any) are
# NOT kept: they stay when reachable and are shrink candidates when dead.
################################################################################

-dontobfuscate

-optimizationpasses 10
-allowaccessmodification

# @Composable has BINARY retention, so it lives in RuntimeInvisibleAnnotations, which the default
# files do not keep. Without it the consumer's compiler does not know that the function is composable
# and calls it without the Composer: the app builds and then crashes with NoSuchMethodError.
-keepattributes RuntimeInvisibleAnnotations,RuntimeInvisibleParameterAnnotations

-keep public class com.appdimens.dynamic.code.units.** { public protected *; }
# The Compose object is in the parent package (documented import), not in compose.units.
-keep public class com.appdimens.dynamic.compose.DimenPhysicalUnits { public protected *; }

-keep class kotlin.Metadata { *; }

-dontnote android.**
-dontnote androidx.**
-dontnote kotlin.**
-dontnote kotlinx.**
-dontwarn sun.misc.**
-dontnote sun.misc.**