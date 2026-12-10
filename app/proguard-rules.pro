# Keep app package classes, models, custom views, and Gson-serialized fields intact
-keep class rocks.gorjan.gokixp.** { *; }
-keepattributes Signature, *Annotation*, EnclosingMethod, InnerClasses

# Gson
-keep class com.google.gson.** { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken

# Google API Client / Drive / Play Services
-keep class com.google.api.client.** { *; }
-keep class com.google.api.services.drive.** { *; }
-dontwarn com.google.api.client.**
-dontwarn com.google.api.services.**
-dontwarn org.apache.http.**
-dontwarn java.awt.**
-dontwarn javax.swing.**
-dontwarn org.bouncycastle.**

# Glide & GIF drawable
-keep public class * implements com.bumptech.glide.module.GlideModule
-keep class * extends com.bumptech.glide.module.AppGlideModule { <init>(...); }
-keep class pl.droidsonroids.gif.** { *; }

# PdfBox Android
-dontwarn com.tom_roush.pdfbox.**
-keep class com.tom_roush.pdfbox.** { *; }

# WebView JS interfaces if any
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}