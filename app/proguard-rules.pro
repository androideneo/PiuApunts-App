# Keep @Keep annotated Firestore DTOs and database entities
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers @androidx.annotation.Keep class * { *; }
-keep class com.example.data.cloud.** { *; }
-keep class com.example.data.model.** { *; }
-keep class com.example.data.db.** { *; }

# Firebase, Firestore, AI Logic, App Check, Credential Manager & reCAPTCHA
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
-dontwarn com.google.android.recaptcha.**
-dontwarn io.grpc.**
-dontwarn io.perfmark.**
-dontwarn javax.annotation.**
-dontwarn javax.naming.**
-dontwarn sun.misc.Unsafe
-dontwarn org.codehaus.mojo.animal_sniffer.**
-dontwarn com.squareup.okhttp3.**
-dontwarn okio.**

-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.android.recaptcha.** { *; }
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Strip Android Log.v / Log.d verbose noise in shrunk builds while keeping Log.w / Log.e
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
}

