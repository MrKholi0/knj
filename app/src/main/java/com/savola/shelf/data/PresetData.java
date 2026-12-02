// PresetData.java
// الملف ده بيعمل إيه: كل القوائم الثابتة في مكان واحد — الفروع، الأصناف، أنواع الزيت،
// المنتجات الحقيقية بأسعارها الافتراضية، والمنافسين. ده الملف اللي المستخدم هيعدّل فيه
// لما يحب يضيف منتج أو فرع أو صنف أو منافس جديد.
// بيتكلم مع مين: مع App.java (اللي بينادي seed عند أول تشغيل، وreplaceCatalog
// عند استبدال الكتالوج)، ومع AppDatabase (اللي بتتخزن فيه القوائم دي).
// أهم حاجة ممكن تتعدل فيه: كل حاجة هنا! أي منتج/فرع/صنف/منافس جديد يتضاف هنا بس.
// ⚠️ ملحوظة: الـ Seed بيتنفذ مرة واحدة بس (لما الجداول تبقى فاضية)،
// فتعديلات المستخدم (الأسعار والتواريخ اللي سجّلها) مش بتتأثر لو غيّرت القوائم هنا.
// ⚠️ استبدال الكتالوج كله (زي ما حصل في نوفمبر 2026: 95 منتج حقيقي بدل
// المنتجات الوهمية): غيّر القائمة هنا، وزوّد CATALOG_VERSION تحت، وزوّد رقم
// version في AppDatabase مع Migration بتمسح جدول المنتجات القديم — وبعدين
// App.java بينادي seedProductsAndStates فتتملا القائمة الجديدة لوحدها.
// ⚠️ إضافة منتجات جديدة للقائمة (من غير ما تمسح القديم): ضيف سطور
// المنتجات هنا بس، وزوّد CATALOG_VERSION تحت — من غير Migration ولا
// تغيير رقم version في AppDatabase. التحديث بيدخل المنتجات الجديدة
// بس (IGNORE) وبيسيب القديمة بأسعارها زي ما هي.
// الفروع مبتتمسحش في الحالتين (بتفضل زي ما هي).

package com.savola.shelf.data;

import com.savola.shelf.util.ShelfLife;

import java.util.ArrayList;
import java.util.List;

/**
 * البيانات الثابتة الافتراضية (Seed Data) للتطبيق.
 * <p>
 * الملف ده هو "الدفتر المطبوع" اللي التطبيق بيبدأ بيه: الفروع اللي هتلف عليها،
 * والأصناف والمنتجات وأسعارها الافتراضية. أول ما التطبيق يفتح أول مرة،
 * دالة seed بتملا قاعدة البيانات بالقوائم دي مرة واحدة بس،
 * وبعدين أي تعديل للمستخدم (سعر جديد، تاريخ جديد) بيتخزن لوحده
 * ومش بيتأثر لو عدّلت القوائم هنا بعدين.
 * </p>
 */
public final class PresetData {

    /**
     * ✏️ إصدار كتالوج المنتجات: كل مرة تغيّر قائمة المنتجات (تستبدلها كلها
     * أو تضيف منتجات جديدة)، زوّد الرقم ده بـ 1.
     * App.java بيقارن الرقم ده بالرقم المتخزن في Prefs، ولو الجديد أكبر
     * بينادي seedProductsAndStates فتوصل التغييرات للتثبيتات القديمة.
     * <p>
     * الإصدار 1 = المنتجات الوهمية الأولى (46 منتج — عبادنا/كريستال/حلوة/صنوان).
     * الإصدار 2 = المنتجات الحقيقية (95 منتج — عافية/سلايت/روابي/جنة/ملكة...).
     * الإصدار 3 = إضافة منافسين جداد لزيت عباد الشمس (هلا عباد 5 أحجام
     * + الاصيل عباد 3 أحجام = 8 منتجات، الإجمالي 103).
     * الإصدار 4 = إضافة منتج جديد (أميرة سمنة 350 جرام) + صور حقيقية
     * لـ 87 منتج (الإجمالي 104).
     * </p>
     * ملحوظة: الاستبدال الكامل للقائمة بيحتاج كمان Migration في AppDatabase
     * بتمسح جدول المنتجات القديم (زي MIGRATION_2_3)، لكن إضافة منتجات
     * جديدة مش بتحتاج Migration (شوف seedProductsAndStates).
     */
    public static final int CATALOG_VERSION = 4;

    // أرقام الأصناف الثابتة (لازم تفضل زي ما هي عشان باقي الكود يعتمد عليها):
    // 1 = زيت، 2 = سمنة، 3 = زبدة، 4 = مكرونة.
    private static final long CAT_OIL = 1;
    private static final long CAT_GHEE = 2;
    private static final long CAT_BUTTER = 3;
    private static final long CAT_PASTA = 4;

    // أرقام أنواع الزيت الثابتة: 1 = ذرة، 2 = عباد الشمس، 3 = خليط.
    private static final long TYPE_CORN = 1;
    private static final long TYPE_SUNFLOWER = 2;
    private static final long TYPE_BLEND = 3;

    // كلاس أدوات بس — ممنوع حد يعمل منه نسخة (new PresetData()).
    private PresetData() {
    }

    /**
     * يملا قاعدة البيانات بالقوائم الافتراضية — مرة واحدة بس عند أول تشغيل.
     * <p>
     * الدالة دي متزامنة (synchronous) ولازم تتنادى من Background thread
     * (App.java بيناديها على AppDatabase.databaseWriteExecutor).
     * كل قسم فيها بيفحص العدد الأول: لو الجدول فيه بيانات أصلاً بنعدّيه،
     * ولو فاضي بنملاه. كده لو الـ Seed اتنادت مرتين بالغلط مش هتكرر البيانات.
     * </p>
     *
     * @param db نسخة قاعدة البيانات.
     */
    public static void seed(AppDatabase db) {
        seedCategoriesAndTypes(db);
        seedProducts(db);
        seedBranches(db);
        seedProductStates(db);
    }

    /**
     * يملا المنتجات وحالاتها من جديد بعد تغيير الكتالوج.
     * <p>
     * بتتنادى من App.java لما إصدار الكتالوج (CATALOG_VERSION) يبقى أجدد
     * من الإصدار المتخزن في Prefs — يعني التطبيق اتحدّث وفيه قائمة منتجات
     * جديدة. الدالة دي بتشتغل في الحالتين:
     * <br>
     * - إضافة منتجات جديدة: بتدخل كل منتجات القائمة، واللي موجود أصلاً
     *   بنتجاهله (IGNORE) — فالمنتجات الجديدة بتتضاف، والقديمة بتفضل
     *   بأسعارها وحالاتها وسجلها زي ما هي، من غير Migration.
     * <br>
     * - استبدال الكتالوج كله: الـ Migration (في AppDatabase) بتكون مسحت
     *   جدول المنتجات القديم وحالاته وسجله قبلها، فالدالة دي بتملى
     *   القائمة الجديدة كلها من الصفر.
     * <br>
     * وفي الحالتين بتنشئ حالة لكل منتج جديد في كل فرع (seedProductStates)
     * بالسعر الافتراضي. الفروع والأصناف والأنواع مبتتلمسش هنا
     * (موجودة أصلاً من الـ Seed الأول).
     * </p>
     *
     * @param db نسخة قاعدة البيانات.
     */
    public static void seedProductsAndStates(AppDatabase db) {
        // ندخل كل منتجات القائمة، واللي موجود أصلاً بنتجاهله (IGNORE):
        // كده المنتجات الجديدة بتتضاف، والقديمة بتفضل زي ما هي.
        db.productDao().insertAllIgnore(buildProducts());
        seedProductStates(db);
    }

    /**
     * يضيف الأصناف والأنواع لو جدول الأصناف فاضي.
     * الأصناف: زيت (ليه أنواع)، سمنة، زبدة، مكرونة (من غير أنواع).
     * ✏️ هنا تضيف صنف جديد: زوّد سطر categories.add(new Category(...))
     * برقم id جديد وsortOrder مناسب، ولو الصنف ليه أنواع خلّي hasTypes=true
     * وأضف أنواعه في قائمة types تحت بنفس رقم الـ id.
     */
    private static void seedCategoriesAndTypes(AppDatabase db) {
        if (db.categoryDao().count() > 0) {
            // الأصناف موجودة أصلاً — مفيش داعي نضيفها تاني.
            return;
        }

        // --- الأصناف (الترتيب = ترتيب الظهور في شاشة الأصناف) ---
        List<Category> categories = new ArrayList<>();
        Category oil = new Category("زيت", true, 1);
        oil.id = CAT_OIL;
        categories.add(oil);
        Category ghee = new Category("سمنة", false, 2);
        ghee.id = CAT_GHEE;
        categories.add(ghee);
        Category butter = new Category("زبدة", false, 3);
        butter.id = CAT_BUTTER;
        categories.add(butter);
        Category pasta = new Category("مكرونة", false, 4);
        pasta.id = CAT_PASTA;
        categories.add(pasta);
        db.categoryDao().insertAll(categories);

        // --- أنواع الزيت بس (مفيش أنواع لأي صنف تاني دلوقتي) ---
        // ✏️ هنا تضيف أنواع لصنف تاني: مثلاً لو عايز أنواع للسمنة (بقري / نباتي)،
        // خلّي hasTypes=true للسمنة فوق، وزوّد سطرين هنا:
        //   ProductType t = new ProductType(CAT_GHEE, "بقري", 1); t.id = 4; types.add(t);
        // وباقي الكود (شاشة الأنواع والشبكة) هيشتغل لوحده من غير أي تعديل تاني.
        List<ProductType> types = new ArrayList<>();
        ProductType corn = new ProductType(CAT_OIL, "ذرة", 1);
        corn.id = TYPE_CORN;
        types.add(corn);
        ProductType sunflower = new ProductType(CAT_OIL, "عباد الشمس", 2);
        sunflower.id = TYPE_SUNFLOWER;
        types.add(sunflower);
        ProductType blend = new ProductType(CAT_OIL, "خليط", 3);
        blend.id = TYPE_BLEND;
        types.add(blend);
        db.productTypeDao().insertAll(types);
    }

    /**
     * يضيف المنتجات لو جدول المنتجات فاضي.
     * <p>
     * القائمة دي هي المنتجات الحقيقية (103 منتج — نوفمبر 2026): الزيوت
     * (ذرة / عباد الشمس / خليط) والسمنة والزبدة والمكرونة، بمنتجات الشركة
     * (عافية، سلايت، حلوة، هنادي، جنة، ملكة، ايطاليانو، روابي)
     * والمنافسين (كريستال، هلا، الاصيل، فيرن، قلية، هدية، ريجينا، لمتنا،
     * رويال، حواء، ستار، الضحى، الهانم، قوت القلوب، أميرة).
     * <p>
     * ملحوظة عن الأسماء: اسم المنتج هو اللي المستخدم كتبه في قائمته
     * (مثلاً "عافية ذرة" أو "ملكة لازانيا")، وحقل company هو اسم العلامة
     * (مثلاً "عافية" أو "ملكة")، وعلامة isCompany هي اللي بتفرّق منتجات
     * الشركة عن المنافسين في التبديل — مش اسم الشركة.
     * <p>
     * ملحوظة عن الأسعار الافتراضية: دي أسعار تقديرية (من واقع السوق وقت
     * كتابة القائمة) وبتظهر بس لحد ما المستخدم يسجّل السعر الحقيقي للمنتج
     * في الفرع — السعر المسجّل هو اللي بيفضل بعد كده. عشان تظبط سعر
     * افتراضي، غيّر الرقم في سطر المنتج هنا (وشوف قسم 4 في دليل_التعديل.txt).
     * <p>
     * ✏️ هنا تضيف منتج جديد: زوّد سطر products.add(newProduct(...)) بالبيانات دي:
     * رقم id جديد (مش مستخدم قبل كده)، رقم الصنف، رقم النوع (أو 0 لو من غير نوع)،
     * الاسم، الحجم، اسم الشركة، isCompany (true لو شركة المستخدم)،
     * السعر الافتراضي، وphotoKey (مفتاح الصورة — شوف ProductPhotos.java).
     * ✏️ هنا تضيف منافس جديد: نفس الطريقة بس isCompany=false واسم الشركة الجديد.
     */
    private static void seedProducts(AppDatabase db) {
        if (db.productDao().count() > 0) {
            // المنتجات موجودة أصلاً — مفيش داعي نضيفها تاني.
            return;
        }

        db.productDao().insertAll(buildProducts());
    }

    /**
     * يبني قائمة المنتجات الكاملة (الحالية: 103 منتج).
     * <p>
     * الدالة دي هي مصدر القائمة الوحيد: الـ Seed الأول بيستخدمها
     * (seedProducts)، وتحديث الكتالوج بيستخدمها برضه
     * (seedProductsAndStates) — فأي منتج جديد يتضاف هنا بس،
     * وهيوصل للتثبيتات القديمة والجديدة مع بعض.
     * </p>
     * @return قائمة المنتجات جاهزة للإدخال.
     */
    private static List<Product> buildProducts() {
        List<Product> products = new ArrayList<>();

        // ===== 1) زيت الذرة (صنف زيت، نوع ذرة) — 11 منتج =====
        // --- منتجات الشركة: عافية ذرة + عافية ذرة بلس ---
        products.add(newProduct(1L, CAT_OIL, TYPE_CORN, "عافية ذرة", "700 مل", "عافية", true, 115, "corn_afya_700ml"));
        products.add(newProduct(2L, CAT_OIL, TYPE_CORN, "عافية ذرة", "1.6 لتر", "عافية", true, 245, "corn_afya_1_6l"));
        products.add(newProduct(3L, CAT_OIL, TYPE_CORN, "عافية ذرة", "2.2 لتر", "عافية", true, 325, "corn_afya_2_2l"));
        products.add(newProduct(4L, CAT_OIL, TYPE_CORN, "عافية ذرة بلس", "700 مل", "عافية", true, 120, "corn_afya_plus_700ml"));
        products.add(newProduct(5L, CAT_OIL, TYPE_CORN, "عافية ذرة بلس", "1.6 لتر", "عافية", true, 255, "corn_afya_plus_1_6l"));
        products.add(newProduct(6L, CAT_OIL, TYPE_CORN, "عافية ذرة بلس", "2.2 لتر", "عافية", true, 335, "corn_afya_plus_2_2l"));
        // --- المنافسين: كريستال درة ---
        products.add(newProduct(7L, CAT_OIL, TYPE_CORN, "كريستال درة", "700 مل", "كريستال", false, 118, "corn_crystal_700ml"));
        products.add(newProduct(8L, CAT_OIL, TYPE_CORN, "كريستال درة", "1 لتر", "كريستال", false, 165, "corn_crystal_1l"));
        products.add(newProduct(9L, CAT_OIL, TYPE_CORN, "كريستال درة", "1.6 لتر", "كريستال", false, 250, "corn_crystal_1_6l"));
        products.add(newProduct(10L, CAT_OIL, TYPE_CORN, "كريستال درة", "2.2 لتر", "كريستال", false, 330, "corn_crystal_2_2l"));
        products.add(newProduct(11L, CAT_OIL, TYPE_CORN, "كريستال درة", "3.5 لتر", "كريستال", false, 520, "corn_crystal_3_5l"));

        // ===== 2) زيت عباد الشمس (صنف زيت، نوع عباد الشمس) — 13 منتج =====
        // --- منتجات الشركة: عافية عباد + سلايت عباد + حلوة عباد ---
        products.add(newProduct(12L, CAT_OIL, TYPE_SUNFLOWER, "عافية عباد", "700 مل", "عافية", true, 105, "sun_afya_700ml"));
        products.add(newProduct(13L, CAT_OIL, TYPE_SUNFLOWER, "عافية عباد", "1.6 لتر", "عافية", true, 225, "sun_afya_1_6l"));
        products.add(newProduct(14L, CAT_OIL, TYPE_SUNFLOWER, "عافية عباد", "2.2 لتر", "عافية", true, 305, "sun_afya_2_2l"));
        products.add(newProduct(15L, CAT_OIL, TYPE_SUNFLOWER, "عافية عباد", "4.5 لتر", "عافية", true, 610, "sun_afya_4_5l"));
        products.add(newProduct(16L, CAT_OIL, TYPE_SUNFLOWER, "سلايت عباد", "675 مل", "سلايت", true, 100, "sun_slight_675ml"));
        products.add(newProduct(17L, CAT_OIL, TYPE_SUNFLOWER, "سلايت عباد", "1.5 لتر", "سلايت", true, 215, "sun_slight_1_5l"));
        products.add(newProduct(18L, CAT_OIL, TYPE_SUNFLOWER, "سلايت عباد", "2.1 لتر", "سلايت", true, 295, "sun_slight_2_1l"));
        products.add(newProduct(19L, CAT_OIL, TYPE_SUNFLOWER, "حلوة عباد", "4.5 لتر", "حلوة", true, 595, "sun_helwa_4_5l"));
        // --- المنافسين: كريستال عباد ---
        products.add(newProduct(20L, CAT_OIL, TYPE_SUNFLOWER, "كريستال عباد", "700 مل", "كريستال", false, 108, "sun_crystal_700ml"));
        products.add(newProduct(21L, CAT_OIL, TYPE_SUNFLOWER, "كريستال عباد", "1 لتر", "كريستال", false, 150, "sun_crystal_1l"));
        products.add(newProduct(22L, CAT_OIL, TYPE_SUNFLOWER, "كريستال عباد", "1.6 لتر", "كريستال", false, 230, "sun_crystal_1_6l"));
        products.add(newProduct(23L, CAT_OIL, TYPE_SUNFLOWER, "كريستال عباد", "2.2 لتر", "كريستال", false, 310, "sun_crystal_2_2l"));
        products.add(newProduct(24L, CAT_OIL, TYPE_SUNFLOWER, "كريستال عباد", "5 لتر", "كريستال", false, 680, "sun_crystal_5l"));
        // --- المنافسين الجداد (اتضافوا في نوفمبر 2026): هلا عباد + الاصيل عباد ---
        products.add(newProduct(96L, CAT_OIL, TYPE_SUNFLOWER, "هلا عباد", "500 مل", "هلا", false, 75, "sun_hala_500ml"));
        products.add(newProduct(97L, CAT_OIL, TYPE_SUNFLOWER, "هلا عباد", "750 مل", "هلا", false, 110, "sun_hala_750ml"));
        products.add(newProduct(98L, CAT_OIL, TYPE_SUNFLOWER, "هلا عباد", "1.5 لتر", "هلا", false, 210, "sun_hala_1_5l"));
        products.add(newProduct(99L, CAT_OIL, TYPE_SUNFLOWER, "هلا عباد", "2.1 لتر", "هلا", false, 290, "sun_hala_2_1l"));
        products.add(newProduct(100L, CAT_OIL, TYPE_SUNFLOWER, "هلا عباد", "5 لتر", "هلا", false, 670, "sun_hala_5l"));
        products.add(newProduct(101L, CAT_OIL, TYPE_SUNFLOWER, "الاصيل عباد", "700 مل", "الاصيل", false, 105, "sun_aseel_700ml"));
        products.add(newProduct(102L, CAT_OIL, TYPE_SUNFLOWER, "الاصيل عباد", "1.5 لتر", "الاصيل", false, 215, "sun_aseel_1_5l"));
        products.add(newProduct(103L, CAT_OIL, TYPE_SUNFLOWER, "الاصيل عباد", "2.25 لتر", "الاصيل", false, 310, "sun_aseel_2_25l"));

        // ===== 3) الزيت الخليط (صنف زيت، نوع خليط) — 15 منتج =====
        // --- منتجات الشركة: حلوة + هنادي ---
        products.add(newProduct(25L, CAT_OIL, TYPE_BLEND, "حلوة", "700 مل", "حلوة", true, 88, "blend_helwa_700ml"));
        products.add(newProduct(26L, CAT_OIL, TYPE_BLEND, "حلوة", "1 لتر", "حلوة", true, 122, "blend_helwa_1l"));
        products.add(newProduct(27L, CAT_OIL, TYPE_BLEND, "حلوة", "2.25 لتر", "حلوة", true, 265, "blend_helwa_2_25l"));
        products.add(newProduct(28L, CAT_OIL, TYPE_BLEND, "حلوة", "4.5 لتر", "حلوة", true, 525, "blend_helwa_4_5l"));
        products.add(newProduct(29L, CAT_OIL, TYPE_BLEND, "هنادي", "700 مل", "هنادي", true, 85, "blend_hanady_700ml"));
        products.add(newProduct(30L, CAT_OIL, TYPE_BLEND, "هنادي", "1 لتر", "هنادي", true, 118, "blend_hanady_1l"));
        products.add(newProduct(31L, CAT_OIL, TYPE_BLEND, "هنادي", "2.1 لتر", "هنادي", true, 250, "blend_hanady_2_1l"));
        // --- المنافسين: قلية + هدية ---
        products.add(newProduct(32L, CAT_OIL, TYPE_BLEND, "قلية", "700 مل", "قلية", false, 90, "blend_qalya_700ml"));
        products.add(newProduct(33L, CAT_OIL, TYPE_BLEND, "قلية", "1 لتر", "قلية", false, 125, "blend_qalya_1l"));
        products.add(newProduct(34L, CAT_OIL, TYPE_BLEND, "قلية", "2.25 لتر", "قلية", false, 270, "blend_qalya_2_25l"));
        products.add(newProduct(35L, CAT_OIL, TYPE_BLEND, "قلية", "4.5 لتر", "قلية", false, 530, "blend_qalya_4_5l"));
        products.add(newProduct(36L, CAT_OIL, TYPE_BLEND, "هدية", "700 مل", "هدية", false, 86, "blend_hadya_700ml"));
        products.add(newProduct(37L, CAT_OIL, TYPE_BLEND, "هدية", "1 لتر", "هدية", false, 120, "blend_hadya_1l"));
        products.add(newProduct(38L, CAT_OIL, TYPE_BLEND, "هدية", "2.25 لتر", "هدية", false, 262, "blend_hadya_2_25l"));
        products.add(newProduct(39L, CAT_OIL, TYPE_BLEND, "هدية", "4.5 لتر", "هدية", false, 520, "blend_hadya_4_5l"));

        // ===== 4) الزبدة (من غير نوع) — 4 منتجات =====
        // --- منتجات الشركة: زبدة جنة مكس ---
        products.add(newProduct(40L, CAT_BUTTER, 0L, "زبدة جنة مكس", "1 كيلو", "جنة", true, 210, "butter_janna_mix_1kg"));
        // --- المنافسين: فيرن + كريستال ---
        products.add(newProduct(41L, CAT_BUTTER, 0L, "فيرن", "500 جرام", "فيرن", false, 110, "butter_fern_500g"));
        products.add(newProduct(42L, CAT_BUTTER, 0L, "فيرن", "1 كيلو", "فيرن", false, 215, "butter_fern_1kg"));
        products.add(newProduct(43L, CAT_BUTTER, 0L, "كريستال", "1 كيلو", "كريستال", false, 205, "butter_crystal_1kg"));

        // ===== 5) المكرونة (من غير نوع) — 21 منتج =====
        // --- منتجات الشركة: ملكة + ايطاليانو ---
        products.add(newProduct(44L, CAT_PASTA, 0L, "ملكة", "400 جرام", "ملكة", true, 22, "pasta_malika_400g"));
        products.add(newProduct(45L, CAT_PASTA, 0L, "ملكة", "1 كيلو", "ملكة", true, 48, "pasta_malika_1kg"));
        products.add(newProduct(46L, CAT_PASTA, 0L, "ملكة لازانيا", "400 جرام", "ملكة", true, 38, "pasta_malika_lasagna_400g"));
        products.add(newProduct(47L, CAT_PASTA, 0L, "ملكة حبة كاملة", "400 جرام", "ملكة", true, 26, "pasta_malika_whole_400g"));
        products.add(newProduct(48L, CAT_PASTA, 0L, "ايطاليانو", "400 جرام", "ايطاليانو", true, 24, "pasta_italiano_400g"));
        products.add(newProduct(49L, CAT_PASTA, 0L, "ايطاليانو", "1 كيلو", "ايطاليانو", true, 52, "pasta_italiano_1kg"));
        products.add(newProduct(50L, CAT_PASTA, 0L, "ايطاليانو لازانيا", "400 جرام", "ايطاليانو", true, 42, "pasta_italiano_lasagna_400g"));
        products.add(newProduct(51L, CAT_PASTA, 0L, "ايطاليانو كانيلوني", "250 جرام", "ايطاليانو", true, 32, "pasta_italiano_cannelloni_250g"));
        products.add(newProduct(52L, CAT_PASTA, 0L, "ايطاليانو بيج شيلز", "250 جرام", "ايطاليانو", true, 32, "pasta_italiano_shells_250g"));
        // --- المنافسين: ريجينا + لمتنا + رويال + حواء + ستار + الضحى ---
        products.add(newProduct(53L, CAT_PASTA, 0L, "ريجينا", "400 جرام", "ريجينا", false, 21, "pasta_regina_400g"));
        products.add(newProduct(54L, CAT_PASTA, 0L, "ريجينا", "1 كيلو", "ريجينا", false, 45, "pasta_regina_1kg"));
        products.add(newProduct(55L, CAT_PASTA, 0L, "لمتنا", "400 جرام", "لمتنا", false, 20, "pasta_lammatna_400g"));
        products.add(newProduct(56L, CAT_PASTA, 0L, "لمتنا", "1 كيلو", "لمتنا", false, 44, "pasta_lammatna_1kg"));
        products.add(newProduct(57L, CAT_PASTA, 0L, "لمتنا لازانيا", "400 جرام", "لمتنا", false, 36, "pasta_lammatna_lasagna_400g"));
        products.add(newProduct(58L, CAT_PASTA, 0L, "رويال", "400 جرام", "رويال", false, 22, "pasta_royal_400g"));
        products.add(newProduct(59L, CAT_PASTA, 0L, "رويال", "1 كيلو", "رويال", false, 46, "pasta_royal_1kg"));
        products.add(newProduct(60L, CAT_PASTA, 0L, "حواء", "400 جرام", "حواء", false, 19, "pasta_hawaa_400g"));
        products.add(newProduct(61L, CAT_PASTA, 0L, "حواء", "1 كيلو", "حواء", false, 42, "pasta_hawaa_1kg"));
        products.add(newProduct(62L, CAT_PASTA, 0L, "ستار", "400 جرام", "ستار", false, 20, "pasta_star_400g"));
        products.add(newProduct(63L, CAT_PASTA, 0L, "ستار", "1 كيلو", "ستار", false, 43, "pasta_star_1kg"));
        products.add(newProduct(64L, CAT_PASTA, 0L, "الضحى", "400 جرام", "الضحى", false, 23, "pasta_duha_400g"));

        // ===== 6) السمنة (من غير نوع) — 31 منتج =====
        // --- منتجات الشركة: روابي + روابي قشطة + جنة + جنة نيوزيلندي ---
        products.add(newProduct(65L, CAT_GHEE, 0L, "روابي", "350 جرام", "روابي", true, 98, "ghee_rawaby_350g"));
        products.add(newProduct(66L, CAT_GHEE, 0L, "روابي", "700 جرام", "روابي", true, 190, "ghee_rawaby_700g"));
        products.add(newProduct(67L, CAT_GHEE, 0L, "روابي", "1.5 كيلو", "روابي", true, 395, "ghee_rawaby_1_5kg"));
        products.add(newProduct(68L, CAT_GHEE, 0L, "روابي", "2.5 كيلو", "روابي", true, 640, "ghee_rawaby_2_5kg"));
        products.add(newProduct(69L, CAT_GHEE, 0L, "روابي قشطة", "350 جرام", "روابي", true, 102, "ghee_rawaby_qashta_350g"));
        products.add(newProduct(70L, CAT_GHEE, 0L, "روابي قشطة", "700 جرام", "روابي", true, 198, "ghee_rawaby_qashta_700g"));
        products.add(newProduct(71L, CAT_GHEE, 0L, "روابي قشطة", "1.5 كيلو", "روابي", true, 410, "ghee_rawaby_qashta_1_5kg"));
        products.add(newProduct(72L, CAT_GHEE, 0L, "روابي قشطة", "2.5 كيلو", "روابي", true, 660, "ghee_rawaby_qashta_2_5kg"));
        products.add(newProduct(73L, CAT_GHEE, 0L, "جنة", "350 جرام", "جنة", true, 95, "ghee_janna_350g"));
        products.add(newProduct(74L, CAT_GHEE, 0L, "جنة", "700 جرام", "جنة", true, 185, "ghee_janna_700g"));
        products.add(newProduct(75L, CAT_GHEE, 0L, "جنة", "1.5 كيلو", "جنة", true, 385, "ghee_janna_1_5kg"));
        products.add(newProduct(76L, CAT_GHEE, 0L, "جنة", "2.5 كيلو", "جنة", true, 625, "ghee_janna_2_5kg"));
        products.add(newProduct(77L, CAT_GHEE, 0L, "جنة نيوزيلندي", "350 جرام", "جنة", true, 110, "ghee_janna_nz_350g"));
        products.add(newProduct(78L, CAT_GHEE, 0L, "جنة نيوزيلندي", "700 جرام", "جنة", true, 215, "ghee_janna_nz_700g"));
        products.add(newProduct(79L, CAT_GHEE, 0L, "جنة نيوزيلندي", "1.5 كيلو", "جنة", true, 440, "ghee_janna_nz_1_5kg"));
        products.add(newProduct(80L, CAT_GHEE, 0L, "جنة نيوزيلندي", "2.5 كيلو", "جنة", true, 710, "ghee_janna_nz_2_5kg"));
        // --- المنافسين: كريستال + كريستال قشطة + الهانم + قوت القلوب + أميرة ---
        products.add(newProduct(81L, CAT_GHEE, 0L, "كريستال", "350 جرام", "كريستال", false, 100, "ghee_crystal_350g"));
        products.add(newProduct(82L, CAT_GHEE, 0L, "كريستال", "700 جرام", "كريستال", false, 195, "ghee_crystal_700g"));
        products.add(newProduct(83L, CAT_GHEE, 0L, "كريستال", "1 كيلو", "كريستال", false, 275, "ghee_crystal_1kg"));
        products.add(newProduct(84L, CAT_GHEE, 0L, "كريستال", "1.5 كيلو", "كريستال", false, 400, "ghee_crystal_1_5kg"));
        products.add(newProduct(85L, CAT_GHEE, 0L, "كريستال", "2 كيلو", "كريستال", false, 530, "ghee_crystal_2kg"));
        products.add(newProduct(86L, CAT_GHEE, 0L, "كريستال", "2.5 كيلو", "كريستال", false, 650, "ghee_crystal_2_5kg"));
        products.add(newProduct(87L, CAT_GHEE, 0L, "كريستال قشطة", "700 جرام", "كريستال", false, 200, "ghee_crystal_qashta_700g"));
        products.add(newProduct(88L, CAT_GHEE, 0L, "كريستال قشطة", "1.5 كيلو", "كريستال", false, 415, "ghee_crystal_qashta_1_5kg"));
        products.add(newProduct(89L, CAT_GHEE, 0L, "الهانم", "350 جرام", "الهانم", false, 92, "ghee_hanim_350g"));
        products.add(newProduct(90L, CAT_GHEE, 0L, "الهانم", "650 جرام", "الهانم", false, 168, "ghee_hanim_650g"));
        products.add(newProduct(91L, CAT_GHEE, 0L, "الهانم", "1.5 كيلو", "الهانم", false, 375, "ghee_hanim_1_5kg"));
        products.add(newProduct(92L, CAT_GHEE, 0L, "قوت القلوب", "650 جرام", "قوت القلوب", false, 165, "ghee_qout_650g"));
        products.add(newProduct(93L, CAT_GHEE, 0L, "قوت القلوب", "1.5 كيلو", "قوت القلوب", false, 370, "ghee_qout_1_5kg"));
        products.add(newProduct(94L, CAT_GHEE, 0L, "أميرة", "700 جرام", "أميرة", false, 188, "ghee_amira_700g"));
        products.add(newProduct(95L, CAT_GHEE, 0L, "أميرة", "1.5 كيلو", "أميرة", false, 390, "ghee_amira_1_5kg"));
        products.add(newProduct(104L, CAT_GHEE, 0L, "أميرة", "350 جرام", "أميرة", false, 95, "ghee_amira_350g")); // ✏️ سعر تقديري — عدّله من هنا
        return products;
    }

    /**
     * يضيف الفرع الافتراضي لو جدول الفروع فاضي: فرع واحد بس للتجربة.
     * ✏️ هنا تغيّر اسم الفرع الافتراضي أو سلسلته: غيّر الاسم الأول
     * أو الاسم التاني في السطر، ولازم السلسلة تبقى واحد من أسماء
     * السلاسل في ChainData.java، وإلا الكارت هيعرض لوجو "تجزئة".
     * الفروع ممكن كمان تتضاف وتتعدل وتتحذف من شاشة الإعدادات، مش لازم من هنا.
     * ملحوظة: الدالة دي بتشتغل في أول تشغيل بس (لما الجدول يبقى فاضي) —
     * الأجهزة اللي نزل عليها التطبيق قبل كده فروعها بتفضل زي ما هي.
     */
    private static void seedBranches(AppDatabase db) {
        if (db.branchDao().count() > 0) {
            // الفروع موجودة أصلاً — مفيش داعي نضيفها تاني.
            return;
        }
        // فرع افتراضي واحد للتجربة (سلسلة "تجزئة" يعني مش تابع لأي سلسلة).
        db.branchDao().insert(new Branch("تجربة", "تجزئة"));
    }

    /**
     * ينشئ حالة (سعر حالي) لكل منتج في كل فرع، بالسعر الافتراضي بتاع المنتج.
     * بتتنادى بعد ما المنتجات والفروع يتضافوا، وبتفحص الأول:
     * لو الحالة موجودة أصلاً بتعدّيها (عشان منحذفش سعر سجّله المستخدم قبل كده).
     */
    private static void seedProductStates(AppDatabase db) {
        List<Branch> branches = db.branchDao().getAll();
        List<Product> products = db.productDao().getAll();
        // لكل فرع وكل منتج: لو مفيش حالة، أنشئ واحدة بالسعر الافتراضي.
        for (Branch branch : branches) {
            for (Product product : products) {
                if (db.productStateDao().get(branch.id, product.id) == null) {
                    db.productStateDao().insert(
                            new ProductState(branch.id, product.id, product.defaultPrice));
                }
            }
        }
    }

    /**
     * دالة مساعدة بتبني كائن Product بكل بياناته في سطر واحد،
     * عشان قائمة المنتجات في seedProducts تبقى مختصرة ومقروءة.
     * @param id رقم المنتج (ثابت، مكتوب بإيدنا عشان يبقى معروف).
     * @param categoryId رقم الصنف.
     * @param typeId رقم النوع (0 = من غير نوع).
     * @param name اسم المنتج.
     * @param size الحجم (مثلاً "1 لتر").
     * @param company اسم الشركة.
     * @param isCompany true لو منتج شركة المستخدم، false لو منافس.
     * @param defaultPrice السعر الافتراضي بالجنيه.
     * @param photoKey مفتاح الصورة (بيتترجم لصورة في ProductPhotos.java).
     * @return كائن المنتج الجاهز للإدخال.
     */
    private static Product newProduct(long id, long categoryId, long typeId,
                                      String name, String size, String company,
                                      boolean isCompany, int defaultPrice, String photoKey) {
        Product p = new Product();
        p.id = id;
        p.categoryId = categoryId;
        p.typeId = typeId;
        p.name = name;
        p.size = size;
        p.company = company;
        p.isCompany = isCompany;
        p.defaultPrice = defaultPrice;
        // sortOrder = نفس رقم الـ id، عشان المنتجات تظهر بنفس ترتيب كتابتها هنا.
        p.sortOrder = (int) id;
        p.photoKey = photoKey;
        // مدة الصلاحية: الافتراضية بتاعة الصنف (زيت 540، سمنة 365، زبدة 180، مكرونة 730).
        // ✏️ عشان تغيّر مدة صلاحية منتج واحد بعينه: بعد سطر products.add(...)
        // بتاعه في seedProducts فوق، ضيف سطر زي ده:
        //   products.get(products.size() - 1).shelfLifeDays = 365;
        // أو غيّر القيم الافتراضية لكل صنف من ShelfLife.java.
        p.shelfLifeDays = ShelfLife.defaultDaysForCategory(categoryId);
        return p;
    }
}
