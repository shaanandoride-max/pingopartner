# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# General ProGuard configuration
-keepattributes *Annotation*
-keepattributes EnclosingMethod
-keepattributes InnerClasses
-dontwarn android.support.**
-dontwarn androidx.**
-dontwarn com.google.android.material.**

# Keep your application class and its methods
-keep class com.pingo.partner.** { *; }

# Glide rules
-keep public class com.bumptech.glide.** { *; }
-keep public interface com.bumptech.glide.** { *; }
-keep class com.bumptech.glide.annotation.** { *; }
-keep @com.bumptech.glide.annotation.GlideModule class * { *; }

# Gson rules
-keep class com.google.gson.** { *; }
-keepattributes *Annotation*

# OkHttp rules
-dontwarn okhttp3.**
-keep class okhttp3.** { *; }
-keepclassmembers class okhttp3.** { *; }

# Volley rules
-dontwarn com.android.volley.**
-keep class com.android.volley.** { *; }

# Circular ImageView rules
-dontwarn de.hdodenhof.circleimageview.**

# Razorpay rules
-keep class com.razorpay.** { *; }
-dontwarn com.razorpay.**

# OneSignal rules
-keep class com.onesignal.** { *; }
-dontwarn com.onesignal.**

# Lottie rules
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**

# Picasso rules
-keep class com.squareup.picasso.** { *; }
-dontwarn com.squareup.picasso.**

# Flexbox rules
-dontwarn com.google.android.flexbox.**
-keep class com.google.android.flexbox.** { *; }

# Play Core and Play Services rules
-keep class com.google.android.play.** { *; }
-keep class com.google.android.gms.** { *; }
-dontwarn com.google.android.gms.**

# Material Design Components rules
-keep class com.google.android.material.** { *; }
-dontwarn com.google.android.material.**

# iTextPDF rules
-dontwarn com.itextpdf.**
-keep class com.itextpdf.** { *; }

# Ribbon View rules
-keep class com.skydoves.** { *; }
-dontwarn com.skydoves.**

# Timepicker rules
-keep class com.wdullaer.materialdatetimepicker.** { *; }
-dontwarn com.wdullaer.materialdatetimepicker.**

# DialogX rules
-keep class com.kongzue.dialogx.** { *; }
-dontwarn com.kongzue.dialogx.**

# AdMob and Facebook Mediation rules
-keep class com.google.ads.** { *; }
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**
-keep class com.facebook.ads.** { *; }
-dontwarn com.facebook.ads.**

# PDF Invoice Generator rules
-keep class com.kariot.** { *; }
-dontwarn com.kariot.**

# MultiDex rules
-keep class androidx.multidex.** { *; }
-dontwarn androidx.multidex.**

# Lifecycle rules
-keep class androidx.lifecycle.** { *; }
-dontwarn androidx.lifecycle.**

# Speed Dial rules
-keep class com.leinardi.android.speeddial.** { *; }
-dontwarn com.leinardi.android.speeddial.**

# Toggle Button rules
-keep class com.angads25.toggle.** { *; }
-dontwarn com.angads25.toggle.**

# Enable shrinking for your custom classes
# Replace `com.yourpackage` with your app's package name
-keep class com.yourpackage.** { *; }
-dontwarn com.yourpackage.**

# Preserve access to native methods
-keepclasseswithmembers class * {
    native <methods>;
}

# Keep classes required for reflection
-keepclassmembers class * {
    @** <fields>;
    @** <methods>;
}

# Keep entry points (like your main activities)
-keepclassmembers class * extends android.app.Activity {
    public void *(android.view.View);
}
-keep class * extends android.app.Application { *; }

# Don't obfuscate debugging logs (optional)
-assumenosideeffects class android.util.Log {
    public static boolean isLoggable(java.lang.String, int);
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
    public static int e(...);
}