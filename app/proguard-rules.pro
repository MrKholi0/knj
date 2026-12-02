# proguard-rules.pro
# الملف ده بيعمل إيه: قواعد ProGuard / R8 لتصغير الكود وحمايته في نسخة الـ release.
# بيتكلم مع مين: مع app/build.gradle في buildType الـ release.
# أهم حاجة ممكن تتعدل فيه: إضافة قواعد keep لمكتبات جديدة.
# ملحوظة: في النسخة الأولى minifyEnabled = false، فالملف ده مش بيأثر على البناء،
# لكنه جاهز لما تفعّل التصغير.

# Room: لازم نحافظ على الـ Entities والـ DAOs عشان Room بيعتمد على أسمائها وقت التشغيل.
-keep class com.savola.shelf.data.** { *; }
# WorkManager: لازم نحافظ على الـ Worker عشان النظام يعرف يشغّله في الخلفية.
-keep class com.savola.shelf.work.** { *; }
