// App.java
// الملف ده بيعمل إيه: كلاس التهيئة الرئيسي للتطبيق، بيشتغل مرة واحدة أول ما التطبيق يفتح
// (قبل أي Activity)، وبيجهّز كل حاجة محتاجاها باقي الشاشات.
// بيتكلم مع مين: مع AppDatabase (قاعدة البيانات)، وPresetData (بيانات البداية)،
// وPrefs (بيعرف هل عملنا Seed قبل كده ولا لأ).
// أهم حاجة ممكن تتعدل فيه: مفيش حاجة هنا بتتعدل كتير، بس لو حبيت تلغي إشعار الصلاحية
// امسح سطر schedule، ولو حبيت تلغي بيانات البداية امسح بلوك الـ Seed.

package com.savola.shelf;

import android.app.Application;
import android.app.NotificationManager;
import android.os.Build;

import androidx.work.WorkManager;
import android.app.NotificationManager;
import android.os.Build;

import androidx.work.WorkManager;
import android.content.Context;

import com.savola.shelf.data.AppDatabase;
import com.savola.shelf.data.Prefs;
import com.savola.shelf.data.PresetData;
import com.savola.shelf.util.LocaleHelper;

/**
 * كلاس التطبيق (Application).
 * <p>
 * أندرويد بينشئ نسخة واحدة منه أول ما التطبيق يفتح، وقبل أي شاشة،
 * فهو أنسب مكان نعمل فيه التهيئة اللي لازم تحصل مرة واحدة بس:
 * إنشاء قناة الإشعارات، وجدولة فحص الصلاحية، وملء قاعدة البيانات
 * ببيانات البداية (الفروع والمنتجات) عند أول تشغيل.
 * </p>
 */
public class App extends Application {

    /**
     * بتتنادى قبل onCreate: بنفرض اللغة العربية والاتجاه RTL على التطبيق كله
     * من أول لحظة (شوف LocaleHelper) — عشان الواجهة تبقى عربي RTL حتى لو
     * لغة الموبايل إنجليزي.
     */
    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(LocaleHelper.wrap(base));
    }

    /**
     * بتتنادى مرة واحدة عند تشغيل التطبيق.
     * <p>
     * الترتيب مهم: الأول قناة الإشعارات (عشان أي إشعار بعد كده يلاقي قناته جاهزة)،
     * وبعدين جدولة الـ Worker، وبعدين الـ Seed على Background thread
     * (ممنوع نعمل شغل قاعدة بيانات على الـ Main thread).
     * </p>
     */
    @Override
    public void onCreate() {
        super.onCreate();

        // نظام الإشعارات القديم (فحص الصلاحية كل 24 ساعة) اتشال. ننضّف اللي كان
        // متسجّل عند اللي حدّثوا من نسخة قديمة: نلغي المهمة الدورية ونمسح القناة القديمة
        // (آمن لو مش موجودين).
        WorkManager.getInstance(this).cancelUniqueWork("expiry-check");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager nm =
                    (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
            if (nm != null) {
                nm.deleteNotificationChannel("expiry_channel");
            }
        }

        // 3) ملء بيانات البداية مرة واحدة بس عند أول تشغيل، واستبدال كتالوج
        // المنتجات لو إصداره قديم (شوف PresetData.CATALOG_VERSION).
        // بنقرا علامة isSeeded من Prefs: لو true يبقى عملنا Seed قبل كده ونعدّي.
        // وبنقارن إصدار الكتالوج المتخزن بالإصدار الحالي في PresetData:
        // لو الحالي أكبر يبقى التطبيق اتحدّث وفيه قائمة منتجات جديدة.
        final boolean firstRun = !Prefs.isSeeded(this);
        final boolean catalogOutdated =
                Prefs.getCatalogVersion(this) < PresetData.CATALOG_VERSION;
        if (firstRun || catalogOutdated) {
            // كل شغل قاعدة البيانات لازم يتم على Background thread،
            // فبننفذ الشغل ده على الـ Executor المخصص لكده في AppDatabase.
            // مهم: الـ Seed واستبدال الكتالوج بيتنفذوا في نفس المهمة
            // وبالترتيب ده، عشان ميشتغلوش في نفس اللحظة ويتعارضوا.
            AppDatabase.databaseWriteExecutor.execute(new Runnable() {
                @Override
                public void run() {
                    // بنجيب نسخة قاعدة البيانات (Singleton) وبعدين نملاها.
                    // PresetData.seed متزامنة وبتفحص بنفسها هل البيانات موجودة ولا لأ،
                    // فحتى لو اتنادت مرتين بالغلط مش هتكرر البيانات.
                    // (ملحوظة: أول وصول لقاعدة البيانات هنا هو اللي بينفّذ
                    // أي Migration معلّقة — زي مسح الكتالوج القديم في MIGRATION_2_3.)
                    AppDatabase db = AppDatabase.getInstance(App.this);

                    if (firstRun) {
                        // أول تشغيل خالص: نملا كل حاجة (فروع وأصناف ومنتجات جديدة).
                        PresetData.seed(db);
                        // بعد ما الـ Seed يخلص بنجاح، نعلّم إننا عملناه
                        // عشان ميتكررش في التشغيلات الجاية، ونسجّل إن
                        // الكتالوج الحالي هو الجديد.
                        Prefs.setSeeded(App.this, true);
                        Prefs.setCatalogVersion(App.this, PresetData.CATALOG_VERSION);
                    } else if (catalogOutdated) {
                        // تحديث من نسخة قديمة: الـ Migration مسحت الكتالوج
                        // القديم، فنملا القائمة الجديدة (منتجات + حالات في
                        // كل فرع) بالأسعار الافتراضية — والفروع بتفضل زي ما هي.
                        PresetData.seedProductsAndStates(db);
                        Prefs.setCatalogVersion(App.this, PresetData.CATALOG_VERSION);
                    }
                }
            });
        }
    }
}
