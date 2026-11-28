# Gson serializes DTOs by field name; keep the transfer and entity classes intact.
-keep class com.probabilitylab.app.data.transfer.** { *; }
-keep class com.probabilitylab.app.data.local.** { *; }
-keepclassmembers class com.probabilitylab.app.data.transfer.** { <fields>; }
-keepclassmembers class com.probabilitylab.app.data.local.** { <fields>; }
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn sun.misc.**

# Room generates its own implementations; keep entities and DAO signatures for reflection-free
# generated code, plus enum values persisted as strings.
-keepclassmembers enum * { *; }
