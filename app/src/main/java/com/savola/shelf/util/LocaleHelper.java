// LocaleHelper.java
// الملف ده بيعمل إيه: بيفرض اللغة العربية (ar-EG) والاتجاه RTL على التطبيق كله،
// حتى لو لغة الموبايل نفسه إنجليزي أو أي لغة تانية.
// بيتكلم مع مين: مع App (بيتنده من attachBaseContext قبل أي شاشة)،
// ومع BaseActivity (نفس الحكاية لكل شاشة على حدة).
// أهم حاجة ممكن تتعدل فيه: اللغة نفسها — لو حبيت التطبيق يمشي على لغة الموبايل
// بدل ما يفرض العربي، شيل الاستدعاء من App.java و BaseActivity.java.
// ✏️ هنا تغيّر لغة التطبيق: غيّر "ar" و "EG" في السطر تحت للغة تانية.

package com.savola.shelf.util;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;

import java.util.Locale;

/**
 * مساعد فرض اللغة والاتجاه.
 * <p>
 * المشكلة اللي بيحلها: التطبيق عربي بالكامل (كل النصوص عربي)، لكن لو لغة
 * الموبايل إنجليزي، أندرويد كان بيعرض الواجهة باتجاه LTR (من الشمال لليمين)
 * رغم إن النصوص عربي — فالعناوين والأزرار والقوائم كانت بتظهر على الشمال
 * بشكل غلط. الحل: نفرض Locale عربي على التطبيق كله من أول ما يفتح،
 * فالاتجاه يبقى RTL دايماً (من اليمين لليسار) مهما كانت لغة الموبايل.
 * </p>
 */
public final class LocaleHelper {

    /** اللغة المفروضة على التطبيق: عربي مصري. */
    private static final Locale APP_LOCALE = new Locale("ar", "EG");

    // كلاس أدوات بس — ممنوع حد يعمل منه نسخة (new LocaleHelper()).
    private LocaleHelper() {
    }

    /**
     * يرجع Context جديد متظبط على اللغة العربية والاتجاه RTL.
     * <p>
     * بيتنده من attachBaseContext في App وفي BaseActivity، قبل ما الشاشة
     * ترسم أي حاجة، عشان كل الـ Views تتولد بالاتجاه الصح من الأول.
     * </p>
     * @param base الـ Context الأصلي اللي النظام بيديه للـ Activity/Application.
     * @return Context متظبط على ar-EG (أو الأصلي زي ما هو لو حصل خطأ).
     */
    public static Context wrap(Context base) {
        if (base == null) {
            return base;
        }
        try {
            // بنثبّت اللغة الافتراضية للـ JVM كمان، عشان تنسيق التواريخ
            // والأرقام (Fmt.java) يطلع عربي حتى لو لغة الموبايل مختلفة.
            Locale.setDefault(APP_LOCALE);
            Configuration config = new Configuration(base.getResources().getConfiguration());
            // اللغة: عربي مصري.
            config.setLocale(APP_LOCALE);
            // الاتجاه: RTL (من اليمين لليسار) — حسب اللغة العربية.
            // (متاح من API 17، والتطبيق minSdk 24 فمفيش مشكلة.)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                config.setLayoutDirection(APP_LOCALE);
            }
            return base.createConfigurationContext(config);
        } catch (Exception e) {
            // لو حصل أي خطأ نرجع الـ Context الأصلي — التطبيق يشتغل عادي
            // بالاتجاه الافتراضي بدل ما يقع.
            return base;
        }
    }
}
