// ShelfLife.java
// الملف ده بيعمل إيه: كل حاجة تخص مدة صلاحية المنتجات في مكان واحد —
// القيم الافتراضية لكل صنف، وحساب تاريخ الانتهاء من تاريخ الإنتاج.
// بيتكلم مع مين: مع PresetData (بياخد القيم الافتراضية لما يبني المنتجات)،
// ومع ProductDetailActivity (بيحسب تاريخ الانتهاء لما المستخدم يدخل تاريخ الإنتاج).
// أهم حاجة ممكن تتعدل فيه: مدة صلاحية أي صنف أو أي منتج — شوف الجدول تحت.
// ✏️ عدّل هنا لتغيير مدة صلاحية صنف كامل، وعدّل في PresetData.java لتغيير منتج واحد بعينه.

package com.savola.shelf.util;

import com.savola.shelf.data.Product;

import java.util.Calendar;

/**
 * أدوات مدة الصلاحية: القيم الافتراضية وحساب تاريخ الانتهاء.
 * <p>
 * القاعدة: تاريخ الانتهاء = تاريخ الإنتاج + مدة الصلاحية (بالأيام).
 * المستخدم بيدخل تاريخ الإنتاج بس، والتطبيق بيحسب تاريخ الانتهاء
 * لوحده ويحفظه ويعرضه — مفيش إدخال يدوي لتاريخ الانتهاء.
 * </p>
 */
public final class ShelfLife {

    private static final long MILLIS_PER_DAY = 24L * 60L * 60L * 1000L;

    /** مدة صلاحية الزيت: سنتين (24 شهر) — تقريبي بالأيام للعرض القديم فقط. */
    public static final int OIL_DAYS = 730;
    /** مدة صلاحية السمنة: 365 يوم (سنة) — زي ما كانت. */
    public static final int GHEE_DAYS = 365;
    /** مدة صلاحية الزبدة: 8 شهور (تقريبي بالأيام). */
    public static final int BUTTER_DAYS = 240;
    /** مدة صلاحية المكرونة: سنتين (تقريبي بالأيام). */
    public static final int PASTA_DAYS = 730;

    /** المنتج يعتبر "قرّب ينتهي" لما يتبقى له الأيام دي أو أقل (الـ Label داخل التطبيق). */
    public static final int NEAR_EXPIRY_DAYS = 30;

    private ShelfLife() {
    }

    /** يرجع مدة الصلاحية الافتراضية لصنف (بالأيام، تقريبي). */
    public static int defaultDaysForCategory(long categoryId) {
        if (categoryId == 1) {
            return OIL_DAYS;
        } else if (categoryId == 2) {
            return GHEE_DAYS;
        } else if (categoryId == 3) {
            return BUTTER_DAYS;
        } else if (categoryId == 4) {
            return PASTA_DAYS;
        }
        return 365;
    }

    /**
     * مدة صلاحية المنتج بالشهور (دي القيمة المعتمدة في الحساب):
     * الزيت 24 شهر، الزبدة 8 شهور، مكرونة ايطاليانو 24 شهر،
     * مكرونة الملكة 18 شهر (سنة ونصف)، السمنة 12 شهر.
     * بتتحسب من الصنف والشركة وقت العرض، فبتنطبق كمان على بيانات
     * محفوظة قبل التحديث من غير ما نغيّر قاعدة البيانات.
     */
    public static int monthsFor(Product product) {
        if (product == null) {
            return 12;
        }
        long c = product.categoryId;
        if (c == 1) {
            return 24;
        } else if (c == 3) {
            return 8;
        } else if (c == 4) {
            boolean malika = (product.company != null && product.company.contains("ملكة"))
                    || (product.name != null && product.name.startsWith("ملكة"));
            return malika ? 18 : 24;
        }
        return 12;
    }

    /** وصف المدة بالعربي للعرض في الشاشة. */
    public static String describeMonths(int months) {
        if (months == 12) {
            return "سنة";
        } else if (months == 18) {
            return "سنة ونصف";
        } else if (months == 24) {
            return "سنتين";
        } else if (months >= 3 && months <= 10) {
            return months + " شهور";
        }
        return months + " شهر";
    }

    /**
     * تاريخ الانتهاء = تاريخ الإنتاج + مدة صلاحية المنتج بالشهور (حساب تقويمي).
     * @return التاريخ بالميللي ثانية، أو 0 لو تاريخ الإنتاج غير مسجّل.
     */
    public static long expiryMillis(long productionMillis, Product product) {
        if (productionMillis <= 0) {
            return 0;
        }
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(Fmt.startOfDay(productionMillis));
        cal.add(Calendar.MONTH, monthsFor(product));
        return cal.getTimeInMillis();
    }
}
