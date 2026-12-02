// Fmt.java
// الملف ده بيعمل إيه: كل تنسيق الأرقام والتواريخ والعملة في مكان واحد،
// عشان كل الشاشات تعرض الأسعار والتواريخ بنفس الشكل بالظبط.
// بيتكلم مع مين: مع كل الـ Activities والـ Adapters (أي حد عايز يعرض سعر أو تاريخ).
// أهم حاجة ممكن تتعدل فيه:
// ✏️ غيّر USE_ARABIC_DIGITS لـ true لو عايز الأرقام تظهر بالشكل العربي ٠١٢٣
// بدل 0123 في كل التطبيق مرة واحدة.

package com.savola.shelf.util;

import android.content.Context;

import com.savola.shelf.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * أدوات تنسيق الأرقام والتواريخ والعملة.
 * <p>
 * القاعدة الذهبية: مفيش شاشة تنسّق سعر أو تاريخ بنفسها، كله يعدّي من هنا،
 * عشان لو غيّرت شكل العرض يتغيّر في التطبيق كله من مكان واحد.
 * كل الدوال static، وكلها آمنة لو اتنادت من أي Thread.
 * </p>
 */
public final class Fmt {

    /**
     * ✏️ عدّل هنا لعرض الأرقام بالشكل العربي: غيّر false لـ true
     * عشان الأسعار والتواريخ تظهر ٠١٢٣ بدل 0123 في كل التطبيق.
     * false = أرقام إنجليزية (0123)، true = أرقام عربية مشرقية (٠١٢٣).
     */
    public static final boolean USE_ARABIC_DIGITS = false;

    // أرقام عربية مشرقية ٠١٢٣٤٥٦٧٨٩ (بتقابل 0123456789 بنفس الترتيب).
    private static final char[] ARABIC_DIGITS =
            {'\u0660', '\u0661', '\u0662', '\u0663', '\u0664',
                    '\u0665', '\u0666', '\u0667', '\u0668', '\u0669'};

    // لغة التنسيق: عربي مصري، عشان أسماء الشهور تطلع "نوفمبر" و"م" و"ص" بالعربي.
    private static final Locale AR_EG = new Locale("ar", "EG");

    // كلاس أدوات بس — ممنوع حد يعمل منه نسخة (new Fmt()).
    private Fmt() {
    }

    /**
     * يحوّل الأرقام الإنجليزية في نص لعربي (٠١٢٣) لو الخيار مفعّل،
     * ولو مش مفعّل بيرجع النص زي ما هو من غير تغيير.
     * @param text النص اللي فيه أرقام.
     * @return النص بعد التحويل (أو زي ما هو).
     */
    private static String applyDigits(String text) {
        if (!USE_ARABIC_DIGITS || text == null) {
            return text;
        }
        // بنعدّي على كل حرف: لو رقم إنجليزي بنبدّله بالمقابل العربي، غير كده بنسيبه.
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c >= '0' && c <= '9') {
                out.append(ARABIC_DIGITS[c - '0']);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }

    /**
     * ينسّق رقم صحيح (من غير عملة)، مثلاً 128.
     * @param value الرقم.
     * @return الرقم كنص، بالأرقام العربية لو الخيار مفعّل.
     */
    public static String formatNumber(int value) {
        return applyDigits(String.valueOf(value));
    }

    /**
     * ينسّق سعر بالجنيه من غير ما يحتاج Context، مثلاً "128 ج.م".
     * ملحوظة: النسخة دي بتستخدم نص "ج.م" مكتوب هنا لأن مفيش Context
     * يقرا من strings.xml، والنسخة اللي بـ Context (formatPrice) هي
     * اللي بتقرا العملة من strings.xml — استخدمها في الشاشات لما تقدر.
     * @param price السعر بالجنيه.
     * @return مثلاً "128 ج.م" (أو "١٢٨ ج.م" لو الأرقام العربية مفعّلة).
     */
    public static String formatPriceValue(int price) {
        return applyDigits(price + " ج.م");
    }

    /**
     * ينسّق سعر بالجنيه باستخدام نص العملة من strings.xml.
     * دي النسخة المفضلة في الشاشات (عشان النص بييجي من strings.xml مش Hardcoded).
     * @param context أي Context عشان يقرا نص العملة.
     * @param price السعر بالجنيه.
     * @return مثلاً "128 ج.م".
     */
    public static String formatPrice(Context context, int price) {
        String currency = context.getString(R.string.currency);
        return applyDigits(price + " " + currency);
    }

    /**
     * ينسّق تاريخ كامل بالعربي، مثلاً "25 نوفمبر 2026".
     * @param timeMillis التاريخ بالميللي ثانية، أو 0.
     * @return التاريخ منسّق، أو نص فارغ لو التاريخ 0 (غير مسجّل).
     */
    public static String formatDate(long timeMillis) {
        if (timeMillis <= 0) {
            return "";
        }
        // "d MMMM yyyy" يعني: يوم (25) + اسم الشهر (نوفمبر) + السنة (2026).
        SimpleDateFormat sdf = new SimpleDateFormat("d MMMM yyyy", AR_EG);
        return applyDigits(sdf.format(new Date(timeMillis)));
    }

    /**
     * ينسّق تاريخ مختصر بالعربي (من غير سنة)، مثلاً "25 نوفمبر".
     * بتستخدم في سجل الأسعار.
     * @param timeMillis التاريخ بالميللي ثانية، أو 0.
     * @return التاريخ المختصر، أو نص فارغ لو التاريخ 0.
     */
    public static String formatDateShort(long timeMillis) {
        if (timeMillis <= 0) {
            return "";
        }
        SimpleDateFormat sdf = new SimpleDateFormat("d MMMM", AR_EG);
        return applyDigits(sdf.format(new Date(timeMillis)));
    }

    /**
     * ينسّق وقت بالعربي، مثلاً "9:30 م".
     * بتستخدم في سطر "آخر تسجيل".
     * @param timeMillis الوقت بالميللي ثانية.
     * @return الوقت منسّق.
     */
    public static String formatTime(long timeMillis) {
        // "h:mm a" يعني: ساعة (9) : دقيقة (30) + ص/م.
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", AR_EG);
        return applyDigits(sdf.format(new Date(timeMillis)));
    }

    /**
     * يطبّع نص عربي قبل المقارنة (للبحث العام).
     * <p>
     * بيشيل التشكيل (الفتحة والضمة والشدة والسكون...)، وبيوحّد الحروف
     * اللي المستخدم ممكن يكتبها بأكتر من شكل: أ إ آ ٱ ← ا، ى ← ي، ة ← ه،
     * وبيشيل التطويل (ـ) اللي ساعات بييجي من الكيبورد.
     * كده "زيت ذرة" و"زيت ذره" و"زَيت" كلهم بيتطابقوا في البحث.
     * </p>
     * @param text النص الأصلي، أو null.
     * @return النص بعد التطبيع (من غير تشكيل وبحروف موحّدة)، أو نص فارغ لو null.
     */
    public static String normalizeArabic(String text) {
        if (text == null) {
            return "";
        }
        String out = text;
        // 1) شيل التشكيل: من U+064B (تنوين الفتح) لحد U+0652 (السكون)،
        // وكمان U+0670 (ألف خنجرية) — كل دي علامات فوق/تحت الحروف.
        out = out.replaceAll("[\\u064B-\\u0652\\u0670]", "");
        // 2) شيل التطويل (ـ U+0640) اللي بيطوّل الكلمة من غير ما يغيّر معناها.
        out = out.replace("\u0640", "");
        // 3) وحّد أشكال الألف: أ إ آ ٱ كلهم ← ا.
        out = out.replaceAll("[\u0622\u0623\u0625\u0671]", "\u0627");
        // 4) وحّد الياء: ى ← ي.
        out = out.replace('\u0649', '\u064A');
        // 5) وحّد التاء المربوطة: ة ← ه.
        out = out.replace('\u0629', '\u0647');
        return out;
    }

    /**
     * يرجع بداية اليوم (12:00 بعد منتصف الليل) للوقت المعطى بالميللي ثانية.
     * بتستخدم لمقارنة التواريخ باليوم مش بالثانية (مثلاً: هل السطر ده بتاع النهاردة؟).
     * @param timeMillis أي وقت في اليوم.
     * @return بداية نفس اليوم بالميللي ثانية.
     */
    public static long startOfDay(long timeMillis) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timeMillis);
        // بنصفّر الساعة والدقيقة والثانية والميللي ثانية.
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /**
     * يحسب عدد الأيام المتبقية لحد تاريخ الانتهاء.
     * @param expiryMillis تاريخ الانتهاء بالميللي ثانية، أو 0 لو غير مسجّل.
     * @return عدد الأيام المتبقية (0 = ينتهي النهاردة)،
     * سالب لو منتهي أصلاً (مثلاً -3 يعني منتهي من 3 أيام)،
     * وInteger.MAX_VALUE لو التاريخ غير مسجّل (0) — يعني "مفيش تاريخ نحسب عليه".
     */
    public static int daysUntil(long expiryMillis) {
        if (expiryMillis <= 0) {
            return Integer.MAX_VALUE;
        }
        // بنحسب الفرق بين بداية يوم الانتهاء وبداية النهاردة،
        // وبنقسم على عدد الميللي ثانية في اليوم (24*60*60*1000).
        long diff = startOfDay(expiryMillis) - startOfDay(System.currentTimeMillis());
        return (int) (diff / (24L * 60L * 60L * 1000L));
    }
}
