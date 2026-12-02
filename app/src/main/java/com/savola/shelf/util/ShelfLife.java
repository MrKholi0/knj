// ShelfLife.java
// الملف ده بيعمل إيه: كل حاجة تخص مدة صلاحية المنتجات في مكان واحد —
// القيم الافتراضية لكل صنف، وحساب تاريخ الانتهاء من تاريخ الإنتاج.
// بيتكلم مع مين: مع PresetData (بياخد القيم الافتراضية لما يبني المنتجات)،
// ومع ProductDetailActivity (بيحسب تاريخ الانتهاء لما المستخدم يدخل تاريخ الإنتاج).
// أهم حاجة ممكن تتعدل فيه: مدة صلاحية أي صنف أو أي منتج — شوف الجدول تحت.
// ✏️ عدّل هنا لتغيير مدة صلاحية صنف كامل، وعدّل في PresetData.java لتغيير منتج واحد بعينه.

package com.savola.shelf.util;

import com.savola.shelf.data.Product;

/**
 * أدوات مدة الصلاحية: القيم الافتراضية وحساب تاريخ الانتهاء.
 * <p>
 * القاعدة: تاريخ الانتهاء = تاريخ الإنتاج + مدة الصلاحية (بالأيام).
 * المستخدم بيدخل تاريخ الإنتاج بس، والتطبيق بيحسب تاريخ الانتهاء
 * لوحده ويحفظه ويعرضه — مفيش إدخال يدوي لتاريخ الانتهاء.
 * </p>
 */
public final class ShelfLife {

    // عدد الميللي ثانية في اليوم الواحد (24 ساعة × 60 دقيقة × 60 ثانية × 1000).
    private static final long MILLIS_PER_DAY = 24L * 60L * 60L * 1000L;

    // =========================================================================
    // ✏️ جدول مدة الصلاحية الافتراضية لكل صنف (بعدد الأيام).
    // دي القيم اللي بتتحط لأي منتج جديد، وبتستخدم كمان للمنتجات القديمة
    // اللي ملهاش مدة مسجلة (shelfLifeDays = 0).
    // عدّل الرقم هنا بس، وهيتطبق على كل منتجات الصنف ده.
    // =========================================================================
    /** مدة صلاحية الزيت: 540 يوم (18 شهر تقريباً). */
    public static final int OIL_DAYS = 540;
    /** مدة صلاحية السمنة: 365 يوم (سنة). */
    public static final int GHEE_DAYS = 365;
    /** مدة صلاحية الزبدة: 180 يوم (6 شهور). */
    public static final int BUTTER_DAYS = 180;
    /** مدة صلاحية المكرونة: 730 يوم (سنتين). */
    public static final int PASTA_DAYS = 730;

    // كلاس أدوات بس — ممنوع حد يعمل منه نسخة (new ShelfLife()).
    private ShelfLife() {
    }

    /**
     * يرجع مدة الصلاحية الافتراضية لصنف معين (بعدد الأيام).
     * @param categoryId رقم الصنف: 1=زيت، 2=سمنة، 3=زبدة، 4=مكرونة.
     * @return عدد الأيام، أو 365 (سنة) لو الصنف مش معروف.
     */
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
        // صنف جديد مش في الجدول: سنة افتراضياً.
        return 365;
    }

    /**
     * يرجع مدة صلاحية منتج معين (بعدد الأيام).
     * <p>
     * لو المنتج ليه مدة خاصة مسجلة (shelfLifeDays أكبر من صفر) بنرجعها،
     * وإلا بنرجع القيمة الافتراضية بتاعة الصنف بتاعه.
     * </p>
     * @param product المنتج.
     * @return عدد الأيام.
     */
    public static int daysFor(Product product) {
        if (product == null) {
            return 365;
        }
        if (product.shelfLifeDays > 0) {
            return product.shelfLifeDays;
        }
        return defaultDaysForCategory(product.categoryId);
    }

    /**
     * يحسب تاريخ الانتهاء من تاريخ الإنتاج ومدة الصلاحية.
     * <p>
     * المعادلة: تاريخ الانتهاء = تاريخ الإنتاج + (عدد الأيام × 24 ساعة).
     * بنحسب من بداية اليوم (منتصف الليل) عشان النتيجة تبقى تاريخ نضيف
     * من غير وقت عشوائي.
     * </p>
     * @param productionMillis تاريخ الإنتاج بالميللي ثانية (بداية اليوم).
     * @param shelfLifeDays مدة الصلاحية بعدد الأيام.
     * @return تاريخ الانتهاء بالميللي ثانية، أو 0 لو تاريخ الإنتاج غير مسجّل.
     */
    public static long expiryMillis(long productionMillis, int shelfLifeDays) {
        if (productionMillis <= 0 || shelfLifeDays <= 0) {
            return 0;
        }
        // بداية يوم الإنتاج + عدد الأيام.
        long startOfProductionDay = Fmt.startOfDay(productionMillis);
        return startOfProductionDay + shelfLifeDays * MILLIS_PER_DAY;
    }
}
