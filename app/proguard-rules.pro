# ProGuard / R8 rules for Personal PDF Suite (Android)
-keep class com.tom_roush.pdfbox.** { *; }
-keep class com.tom_roush.fontbox.** { *; }
-keep,includedescriptorclasses class org.bouncycastle.** { *; }
-dontwarn org.bouncycastle.**
