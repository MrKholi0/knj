// Prefs.java
// الملف ده بيعمل إيه: إعدادات صغيرة بتتخزن في SharedPreferences (مش في قاعدة البيانات):
// الفرع الحالي المختار، وهل عملنا Seed ولا لأ، وهل الإشعارات مفعّلة ولا لأ.
// بيتكلم مع مين: مع App.java (علامة الـ Seed)، ومع الشاشات (الفرع الحالي)، ومع ExpiryWorker.
// أهم حاجة ممكن تتعدل فيه: لو حبيت تضيف إعداد جديد، ضيف ثابت KEY_... ودالتين get/set زيه.

package com.savola.shelf.data;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * إعدادات التطبيق الخفيفة (SharedPreferences).
 * <p>
 * دي للحاجات الصغيرة اللي مش مستاهلة جدول في قاعدة البيانات:
 * الفرع الحالي، وعلامة إن بيانات البداية اتعملت، وتفعيل الإشعارات.
 * كل الدوال static، وبتاخد Context عشان توصل للملف.
 * </p>
 */
public final class Prefs {

    // اسم ملف الإعدادات على الموبايل.
    private static final String PREFS_NAME = "price_tracker_prefs";

    // مفاتيح القيم (ثوابت عشان مفيش غلطة إملائية في مكان ومكان لأ).
    private static final String KEY_CURRENT_BRANCH_ID = "current_branch_id";
    private static final String KEY_SEEDED = "seeded";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_LAST_BACKUP_TIME = "last_backup_time";
    // إصدار كتالوج المنتجات المتخزن (بيتقارن بـ PresetData.CATALOG_VERSION):
    // 0 = قبل نظام إصدارات الكتالوج (يعني الكتالوج الوهمي الأول).
    private static final String KEY_CATALOG_VERSION = "catalog_version";
    // علامتا "البيانات اتغيّرت": الشاشات بتقراها في onResume عشان تعرف
    // هل محتاجة تعيد التحميل ولا لأ — كده الرجوع لشاشة من غير أي تغيير
    // فيها مبيعملش استعلام قاعدة بيانات من جديد (التنقل بيبقى أسرع).
    private static final String KEY_BRANCHES_CHANGED = "branches_changed";
    private static final String KEY_PRICES_CHANGED = "prices_changed";

    // كلاس أدوات بس — ممنوع حد يعمل منه نسخة (new Prefs()).
    private Prefs() {
    }

    /**
     * يفتح ملف الإعدادات.
     * @param context أي Context.
     * @return ملف الإعدادات.
     */
    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * يرجع رقم الفرع الحالي اللي المستخدم مختاره.
     * @param context أي Context.
     * @return رقم الفرع، أو 0 لو لسه مختارش فرع.
     */
    public static long getCurrentBranchId(Context context) {
        return prefs(context).getLong(KEY_CURRENT_BRANCH_ID, 0);
    }

    /**
     * يحفظ رقم الفرع الحالي.
     * @param context أي Context.
     * @param branchId رقم الفرع المختار.
     */
    public static void setCurrentBranchId(Context context, long branchId) {
        prefs(context).edit().putLong(KEY_CURRENT_BRANCH_ID, branchId).apply();
    }

    /**
     * هل عملنا Seed (ملء بيانات البداية) قبل كده ولا لأ؟
     * @param context أي Context.
     * @return true لو الـ Seed اتعمل، false لو دي أول تشغيل.
     */
    public static boolean isSeeded(Context context) {
        return prefs(context).getBoolean(KEY_SEEDED, false);
    }

    /**
     * يحفظ علامة إن الـ Seed اتعمل (أو يلغيها).
     * @param context أي Context.
     * @param seeded true بعد نجاح الـ Seed.
     */
    public static void setSeeded(Context context, boolean seeded) {
        prefs(context).edit().putBoolean(KEY_SEEDED, seeded).apply();
    }

    /**
     * هل إشعارات الصلاحية مفعّلة ولا لأ؟
     * @param context أي Context.
     * @return true افتراضياً (الإشعارات شغالة من أول يوم).
     */
    public static boolean notificationsEnabled(Context context) {
        return prefs(context).getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    /**
     * يفعّل أو يلغي إشعارات الصلاحية.
     * @param context أي Context.
     * @param enabled true للتفعيل، false للإلغاء.
     */
    public static void setNotificationsEnabled(Context context, boolean enabled) {
        prefs(context).edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply();
    }

    /**
     * يرجع وقت آخر نسخة احتياطية ناجحة (بالميللي ثانية)، أو 0 لو مفيش.
     * @param context أي Context.
     * @return وقت آخر تصدير ناجح، أو 0.
     */
    public static long getLastBackupTime(Context context) {
        return prefs(context).getLong(KEY_LAST_BACKUP_TIME, 0);
    }

    /**
     * يحفظ وقت آخر نسخة احتياطية ناجحة.
     * @param context أي Context.
     * @param timeMillis وقت التصدير بالميللي ثانية.
     */
    public static void setLastBackupTime(Context context, long timeMillis) {
        prefs(context).edit().putLong(KEY_LAST_BACKUP_TIME, timeMillis).apply();
    }

    /**
     * يرجع إصدار كتالوج المنتجات الحالي في التطبيق.
     * @param context أي Context.
     * @return رقم الإصدار، أو 0 لو لسه متسجّلش (يعني الكتالوج الوهمي الأول).
     */
    public static int getCatalogVersion(Context context) {
        return prefs(context).getInt(KEY_CATALOG_VERSION, 0);
    }

    /**
     * يحفظ إصدار كتالوج المنتجات الحالي.
     * @param context أي Context.
     * @param version رقم الإصدار (من PresetData.CATALOG_VERSION).
     */
    public static void setCatalogVersion(Context context, int version) {
        prefs(context).edit().putInt(KEY_CATALOG_VERSION, version).apply();
    }

    /**
     * هل قائمة الفروع اتغيّرت (إضافة / تعديل / حذف) من آخر مرة اتحمّلت؟
     * الشاشات اللي بتعرض الفروع (الرئيسية والإعدادات) بتسأل في onResume،
     * ولو false بتتخطى إعادة التحميل خالص.
     * @param context أي Context.
     * @return true لو فيه تغيير لسه متعرضش.
     */
    public static boolean isBranchesChanged(Context context) {
        return prefs(context).getBoolean(KEY_BRANCHES_CHANGED, false);
    }

    /**
     * يعلّم إن قائمة الفروع اتغيّرت (أو يلغي العلامة بعد التحميل).
     * @param context أي Context.
     * @param changed true بعد أي إضافة/تعديل/حذف فرع، false بعد تحميل القائمة.
     */
    public static void setBranchesChanged(Context context, boolean changed) {
        prefs(context).edit().putBoolean(KEY_BRANCHES_CHANGED, changed).apply();
    }

    /**
     * هل أسعار المنتجات اتغيّرت (تسجيل سعر جديد) من آخر مرة اتحمّلت الشبكة؟
     * شبكة المنتجات بتسأل في onResume، ولو false بتتخطى إعادة التحميل خالص.
     * @param context أي Context.
     * @return true لو فيه سعر جديد لسه متعرضش في الشبكة.
     */
    public static boolean isPricesChanged(Context context) {
        return prefs(context).getBoolean(KEY_PRICES_CHANGED, false);
    }

    /**
     * يعلّم إن الأسعار اتغيّرت (أو يلغي العلامة بعد تحميل الشبكة).
     * @param context أي Context.
     * @param changed true بعد تسجيل سعر جديد، false بعد تحميل الشبكة.
     */
    public static void setPricesChanged(Context context, boolean changed) {
        prefs(context).edit().putBoolean(KEY_PRICES_CHANGED, changed).apply();
    }
}
