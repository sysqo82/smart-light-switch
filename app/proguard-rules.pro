# Tuya / ThingClips SDK keep rules
-keep class com.thingclips.smart.** { *; }
-dontwarn com.thingclips.smart.**
-keep class com.tuya.smart.** { *; }
-dontwarn com.tuya.smart.**
-keep class com.alibaba.fastjson.** { *; }
-dontwarn com.alibaba.fastjson.**

# Tuya's Matter lib (matter.jsontlv) references Gson, which the app doesn't ship or use
-dontwarn com.google.gson.**
