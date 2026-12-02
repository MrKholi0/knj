// AppDatabase.java
// الملف ده بيعمل إيه: قاعدة البيانات نفسها — بيعرّف الجداول (Entities) والـ DAOs،
// وبيوفر نسخة واحدة مشتركة (Singleton) لكل التطبيق، وThread مخصص لشغل قاعدة البيانات.
// بيتكلم مع مين: مع كل الـ Entities والـ DAOs، ومع App.java (التهيئة) ومع كل الشاشات.
// أهم حاجة ممكن تتعدل فيه: لو ضفت حقل جديد لأي Entity، زوّد رقم version هنا.
// ⚠️ fallbackToDestructiveMigration بيمسح كل البيانات لما الـ version يتغيّر — اقرا التعليق تحت.
// ✏️ هنا تغيّر رقم إصدار قاعدة البيانات (version) — خد بالك إنه بيمسح البيانات القديمة.

package com.savola.shelf.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * قاعدة بيانات Room للتطبيق.
 * <p>
 * فيها 6 جداول: الفروع، الأصناف، الأنواع، المنتجات، حالات المنتجات في الفروع،
 * وسجل الأسعار. كل البيانات على الموبايل (Offline بالكامل)، مفيش إنترنت
 * ومفيش سيرفر — قاعدة البيانات دي هي التطبيق كله.
 * </p>
 */
@Database(
        entities = {Branch.class, Category.class, ProductType.class,
                Product.class, ProductState.class, PriceLog.class},
        version = 4,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    // اسم ملف قاعدة البيانات على الموبايل. بيتخزن في مجلد التطبيق الداخلي.
    private static final String DATABASE_NAME = "price_tracker.db";

    // النسخة الواحدة المشتركة (Singleton): كل التطبيق بيستخدم نفس النسخة.
    // volatile عشان كل الـ Threads يشوفوا نفس القيمة من غير مشاكل.
    private static volatile AppDatabase instance;

    // =========================================================================
    // خطة الترحيل (Migration) من version 1 لـ version 2:
    // لما رقم version يزيد، Room بينفذ الخطة دي عشان يحدّث قاعدة البيانات
    // القديمة من غير ما يمسح البيانات اللي المستخدم سجّلها (الأسعار والتواريخ).
    // - التغيير 1: عمود chain جديد في جدول الفروع (سلسلة المتاجر).
    // - التغيير 2: عمود shelfLifeDays جديد في جدول المنتجات (مدة الصلاحية بالأيام).
    // ✏️ لو ضفت حقل جديد لأي Entity بعد كده: زوّد رقم version هنا،
    // واعمل Migration جديدة (مثلاً MIGRATION_2_3) بنفس الشكل، وسجّلها في
    // addMigrations تحت. لو معملتش كده، fallbackToDestructiveMigration
    // هيمسح كل البيانات القديمة ويبني قاعدة فاضية من جديد!
    // =========================================================================
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            // سلسلة المتاجر: نص، ولو فاضي يبقى null (الكود بيتعامل معاه كـ "تجزئة").
            db.execSQL("ALTER TABLE branches ADD COLUMN chain TEXT");
            // مدة الصلاحية: رقم صحيح، والقيمة 0 معناها "استخدم افتراضي الصنف".
            db.execSQL("ALTER TABLE products ADD COLUMN shelfLifeDays INTEGER NOT NULL DEFAULT 0");
        }
    };

    // =========================================================================
    // خطة الترحيل (Migration) من version 2 لـ version 3:
    // استبدال كتالوج المنتجات كله (نوفمبر 2026): المنتجات الوهمية الأولى
    // (46 منتج — عبادنا/كريستال/حلوة/صنوان) اتبدلت بالمنتجات الحقيقية
    // (95 منتج — عافية/سلايت/روابي/جنة/ملكة... — شوف PresetData.java).
    // ⚠️ مفيش تغيير في شكل الجداول هنا (مفيش ALTER TABLE) — الخطة دي
    // بتمسح محتوى جداول الكتالوج القديم بس، وبعدين App.java بينادي
    // PresetData.seedProductsAndStates فتتملا القائمة الجديدة لوحدها:
    // - إعادة تسمية نوع الزيت "عباد" لـ "عباد الشمس" (زي ما بقى في PresetData).
    // - مسح سجل الأسعار وحالات المنتجات والمنتجات القديمة: دي بيانات
    //   المنتجات القديمة نفسها (أسعارها كانت لمنتجات مبقتش موجودة)،
    //   فمفيش معنى لاستبقائها — الفروع والأصناف والأنواع مبتتلمسش.
    // ✏️ لو استبدلت الكتالوج كله تاني بعد كده: زوّد رقم version هنا،
    // واعمل Migration جديدة (مثلاً MIGRATION_3_4) بنفس الشكل، وزوّد
    // CATALOG_VERSION في PresetData.java، وسجّلها في addMigrations تحت.
    // =========================================================================
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            // 1) إعادة تسمية نوع الزيت (الاسم الجديد من PresetData).
            db.execSQL("UPDATE product_types SET name = 'عباد الشمس' WHERE id = 2");
            // 2) مسح بيانات الكتالوج القديم (السجل الأول عشان ميفضلش
            // سطور يتيمة بتشاور على منتجات اتمسحت).
            db.execSQL("DELETE FROM price_logs");
            db.execSQL("DELETE FROM product_states");
            db.execSQL("DELETE FROM products");
        }
    };

    /**
     * الترحيل 3 → 4: أنواع الأسعار (أساسي / عرض) وملاحظات المنتج.
     * بس بنضيف أعمدة جديدة (ALTER TABLE ADD COLUMN) — مفيش حذف ولا إعادة بناء جداول،
     * فكل البيانات القديمة (الأسعار والتواريخ والسجل) بتفضل زي ما هي.
     */
    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE product_states ADD COLUMN offerPrice INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE product_states ADD COLUMN offerExpiry INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE product_states ADD COLUMN notes TEXT");
            db.execSQL("ALTER TABLE price_logs ADD COLUMN isOffer INTEGER NOT NULL DEFAULT 0");
            db.execSQL("ALTER TABLE price_logs ADD COLUMN offerExpiry INTEGER NOT NULL DEFAULT 0");
        }
    };

    /**
     * Thread مخصص لشغل قاعدة البيانات (4 Threads في نفس الوقت كحد أقصى).
     * كل قراءة وكتابة في قاعدة البيانات لازم تتم عليه (أو على أي Background thread)،
     * وممنوع منعاً باتاً تنادي الـ DAO من الـ Main thread.
     * ممنوع allowMainThreadQueries — لو حاولت تنادي DAO من الـ Main thread،
     * التطبيق هيقع بخطأ واضح، وده مقصود عشان الواجهة متتجمدش.
     */
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(4);

    /** @return واجهة الوصول لجدول الفروع. */
    public abstract BranchDao branchDao();

    /** @return واجهة الوصول لجدول الأصناف. */
    public abstract CategoryDao categoryDao();

    /** @return واجهة الوصول لجدول الأنواع. */
    public abstract ProductTypeDao productTypeDao();

    /** @return واجهة الوصول لجدول المنتجات. */
    public abstract ProductDao productDao();

    /** @return واجهة الوصول لجدول حالات المنتجات في الفروع. */
    public abstract ProductStateDao productStateDao();

    /** @return واجهة الوصول لجدول سجل الأسعار. */
    public abstract PriceLogDao priceLogDao();

    /**
     * يرجع النسخة الواحدة المشتركة من قاعدة البيانات، وينشئها لو مش موجودة.
     * <p>
     * synchronized عشان لو اتنين Threads نادوا في نفس اللحظة، يتنشئ نسخة واحدة بس.
     * بنستخدم getApplicationContext عشان قاعدة البيانات تعيش مع التطبيق كله
     * مش مع Activity معيّنة (عشان ميحصلش تسريب ذاكرة).
     * </p>
     *
     * @param context أي Context (Activity أو Application).
     * @return نسخة قاعدة البيانات المشتركة.
     */
    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DATABASE_NAME)
                            // ⚠️ تحذير مهم: fallbackToDestructiveMigration معناها:
                            // لو غيّرت رقم version وRoom ملقتش خطة ترحيل (Migration)
                            // مكتوبة، هيمسح قاعدة البيانات كلها ويبنيها من جديد —
                            // يعني كل الأسعار والتواريخ اللي المستخدم سجّلها هتضيع.
                            // عشان كده أي تغيير في الجداول لازم يبقى ليه Migration
                            // مكتوبة فوق (زي MIGRATION_1_2)، والسطر ده مجرد أمان أخير.
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}
