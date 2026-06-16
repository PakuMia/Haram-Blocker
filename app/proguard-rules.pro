-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-keep class com.pakumia.haramblocker.** { *; }
-keepclassmembers class com.pakumia.haramblocker.** { *; }

-keepattributes *Annotation*
-keep public class * extends android.app.Service
-keep public class * extends android.content.BroadcastReceiver

-dontwarn java.lang.invoke.StringConcatFactory
