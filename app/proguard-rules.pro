# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.
#
# For more details, see
#   https://developer.android.com/studio/build/shrink-code.html

# Keep Hilt
-keep class com.pocketcode.native.** { *; }
-keep @interface dagger.hilt.android.EntryPoint
-keep @interface dagger.hilt.android.HiltAndroidApp
-keep @interface dagger.hilt.android.qualifiers.ActivityRetainedScoped
-keep @interface dagger.hilt.android.qualifiers.ApplicationContext
-keep @interface dagger.hilt.android.qualifiers.ApplicationContext
-keep @interface dagger.hilt.android.qualifiers.ActivityRetainedScoped
-keep @interface dagger.hilt.android.qualifiers.FragmentRetainedScoped
-keep @interface dagger.hilt.android.qualifiers.ViewRetainedScoped
-keep @interface dagger.hilt.android.qualifiers.ServiceRetainedScoped
-keep @interface dagger.hilt.android.qualifiers.BroadcastReceiverRetainedScoped
-keep @interface dagger.hilt.android.qualifiers.ContentProviderRetainedScoped

-dontnote **

# Keep native library names
-keep class io.github.rosemoon.soraeditor.** { *; }
