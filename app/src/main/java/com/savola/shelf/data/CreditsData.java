// CreditsData.java
// الملف ده بيعمل إيه: كل بيانات قسم الـ Credits في مكان واحد —
// صورتك، واسمك، وروابط التواصل بتاعتك. قسم الـ Credits بيظهر أول حاجة
// في صفحة الإعدادات، والبيانات دي هي اللي بتتعرض فيه.
// البيانات دي بتتعدل من الكود هنا بس — مفيش تعديل من التطبيق.
// بيتكلم مع مين: مع SettingsActivity (بيعرض الصورة والاسم والروابط من هنا).
// أهم حاجة ممكن تتعدل فيه: كل حاجة هنا! الصورة والاسم والروابط — شوف تحت.
// ✏️ عدّل هنا بس عشان تغيّر أي حاجة في قسم الـ Credits، من غير ما تلمس أي ملف تاني.

package com.savola.shelf.data;

import com.savola.shelf.R;

/**
 * بيانات الـ Credits (صاحب التطبيق) — عدّل القيم دي بس.
 * <p>
 * القاعدة: أي رابط تسيبه فاضي ("") الزرار بتاعه بيختفي من الشاشة لوحده،
 * وأي رابط تملاه بيظهر زراره. يعني املا بس الروابط اللي عندك فعلاً.
 * </p>
 */
public final class CreditsData {

    // =========================================================================
    // ✏️ عدّل هنا — بياناتك:
    // =========================================================================

    /** اسمك اللي بيظهر في قسم الـ Credits (في نص الشاشة، تحت الصورة). */
    public static final String NAME = "محمد";

    /** سطر تعريفي صغير تحت الاسم، مثلاً "صاحب التطبيق" أو "مندوب مبيعات". */
    public static final String ROLE = "صاحب التطبيق";

    /**
     * صورتك الشخصية أو اللوجو الخاص بيك.
     * ✏️ عشان تغيّر الصورة: حط ملف صورة جديد في res/drawable
     * (مثلاً my_photo.jpg) وغيّر السطر ده لـ R.drawable.my_photo.
     * الصورة الحالية صورتك الشخصية (my_photo.jpg).
     */
    public static final int PHOTO_RES = R.drawable.my_photo;

    // =========================================================================
    // ✏️ روابط التواصل — املا اللي عندك وسيب الباقي فاضي (""):
    // - الرابط الفاضي = الزرار بتاعه مش هيظهر أصلاً في التطبيق.
    // - الواتساب: اكتب الرقم بالصيغة الدولية من غير "+"، مثلاً "201001234567".
    // - فيسبوك/إنستجرام/GitHub: اكتب الرابط كامل، مثلاً "https://github.com/اسمك".
    // - التليفون: الرقم محفوظ هنا بس، والزرار بتاعه اتبدّل بزرار GitHub
    //   (من v7.8) — لو حبيت ترجّع زرار الاتصال، شوف دليل التعديل قسم 34.
    // =========================================================================

    /** رقم الواتساب بالصيغة الدولية من غير "+"، أو "" لو مفيش. */
    public static final String WHATSAPP_NUMBER = "201021129024";

    /** رابط صفحة الفيسبوك كامل، أو "" لو مفيش. */
    public static final String FACEBOOK_URL = "";

    /** رابط حساب الإنستجرام كامل، أو "" لو مفيش. */
    public static final String INSTAGRAM_URL = "https://www.instagram.com/mr_kholi0";

    /** رابط حساب GitHub كامل، أو "" لو مفيش. */
    public static final String GITHUB_URL = "https://github.com/MrKholi0";

    /**
     * رقم التليفون للاتصال المباشر — محفوظ هنا بس، ومش بيظهر في التطبيق
     * (زرار "اتصل بي" اتبدّل بزرار GitHub من v7.8).
     */
    public static final String PHONE_NUMBER = "01021129024";

    // كلاس أدوات بس — ممنوع حد يعمل منه نسخة (new CreditsData()).
    private CreditsData() {
    }

    /**
     * يرجع الاسم المعروض في الـ Credits.
     * @return الاسم.
     */
    public static String getName() {
        return NAME;
    }

    /**
     * يرجع السطر التعريفي.
     * @return السطر التعريفي.
     */
    public static String getRole() {
        return ROLE;
    }

    /**
     * يرجع رقم الواتساب المعروض.
     * @return رقم الواتساب، أو "" لو مفيش.
     */
    public static String getWhatsappNumber() {
        return WHATSAPP_NUMBER;
    }

    /**
     * يرجع رابط الفيسبوك المعروض.
     * @return رابط الفيسبوك، أو "" لو مفيش.
     */
    public static String getFacebookUrl() {
        return FACEBOOK_URL;
    }

    /**
     * يرجع رابط الإنستجرام المعروض.
     * @return رابط الإنستجرام، أو "" لو مفيش.
     */
    public static String getInstagramUrl() {
        return INSTAGRAM_URL;
    }

    /**
     * يرجع رابط GitHub المعروض.
     * @return رابط GitHub، أو "" لو مفيش.
     */
    public static String getGithubUrl() {
        return GITHUB_URL;
    }

    /**
     * يرجع رقم التليفون المحفوظ (مش بيظهر في التطبيق — زراره اتبدّل بـ GitHub).
     * @return رقم التليفون.
     */
    public static String getPhoneNumber() {
        return PHONE_NUMBER;
    }
}
