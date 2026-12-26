# Used only with -Pappdimens.instrumentedTests (the instrumented tests job).
#
# The test APK leaves out every library the app already has, so androidx.test and compose-ui-test
# look for androidx.tracing, kotlin, coroutines and the rest inside the app. R8 cannot see those
# calls and removes the classes, and the test process crashes before the first test.
#
# Third-party code stays whole here. AppDimens and the sample are shrunk and optimized exactly as
# in the normal release, because they are what these tests check. The icon set is left out: it has
# thousands of classes and no test calls it.
-keep class !com.appdimens.**,!com.example.**,!androidx.compose.material.icons.**,** { *; }

# Annotations and optional classes that the kept libraries mention but no app ships. The normal
# release has no such rule, so a class really missing there still fails the build.
-dontwarn !com.appdimens.**,!com.example.**,**
