// ProductPhotos.java
// الملف ده بيعمل إيه: بيربط كل منتج بصورته (من photoKey بتاع المنتج لرقم الـ Drawable).
// بيتكلم مع مين: مع PhotoLoader (اللي الشاشات بتناديه)، ومع Product (بيقرا photoKey بتاعه).
// أهم حاجة ممكن تتعدل فيه: استبدال صورة منتج أو إضافة صورة لمنتج جديد — اقرا الشرح تحت.
//
// ================== إزاي تستبدل صورة منتج بصورة حقيقية؟ ==================
// 1) جهّز صورة المنتج (PNG أو JPG) وسمّيها بنفس اسم الـ photoKey بتاع المنتج
//    في PresetData.java، مثلاً: corn_afya_1_6l.png
// 2) حط ملف الصورة في مجلد: app/src/main/res/drawable/
//    (لو الصورة كبيرة، حطها في drawable-nodpi عشان أندرويد ميصغّرهاش).
// 3) في الجدول PHOTOS تحت، غيّر السطر بتاع المنتج ده:
//    من:  PHOTOS.put("corn_afya_1_6l", R.drawable.corn_afya_1_6l);
//    إلى: PHOTOS.put("corn_afya_1_6l", R.drawable.corn_afya_1_6l);
//    (اسم الملف من غير الامتداد، وبحروف إنجليزية صغيرة و _ بدل المسافات).
// 4) ابنِ التطبيق من جديد — الصورة الجديدة هتظهر مكان الـ Placeholder.
// ================== إزاي تضيف صورة لمنتج جديد؟ ==================
// 1) أضف المنتج في PresetData.java وادّيله photoKey جديد، مثلاً "corn_afya_3l".
// 2) حط ملف الصورة بنفس الاسم في res/drawable/.
// 3) زوّد سطر في الجدول PHOTOS تحت: PHOTOS.put("corn_afya_3l", R.drawable.corn_afya_3l);
// 4) لو معملتش الخطوة 3، المنتج هيظهر بصورة افتراضية حسب صنفه (مش هيقع التطبيق).
// ============================================================================

package com.savola.shelf.util;

import com.savola.shelf.R;
import com.savola.shelf.data.Product;

import java.util.HashMap;
import java.util.Map;

/**
 * خريطة صور المنتجات.
 * <p>
 * كل منتج ليه photoKey (مثلاً "corn_afya_1_6l")، والخريطة دي بتقول
 * الـ photoKey ده يقابل أي صورة (R.drawable.xxx). الفصل ده مقصود:
 * لو صورة منتج مش موجودة، getRes بيرجع صورة افتراضية حسب الصنف
 * بدل ما التطبيق يقع بخطأ "Resource not found".
 * <br>
 * دلوقتي 87 منتج ليهم صورهم الحقيقية (ملفات PNG شفافة في res/drawable —
 * من v7.8، عشان خلفية الصورة تبقى شفافة وتبان بلون مربع الصورة في التطبيق)،
 * والـ 17 منتج اللي لسه من غير صورة بيستخدموا 4 صور Placeholder مرسومة (Vector):
 * إزازة للزيت، برطمان للسمنة، علبة للزبدة، كيس للمكرونة.
 * ✏️ هنا تغيّر الصورة: بدّل قيمة R.drawable في السطر بتاع المنتج
 * برقم الصورة الحقيقية بعد ما تحط ملفها في res/drawable/ (شوف الشرح فوق).
 * </p>
 */
public final class ProductPhotos {

    /**
     * الخريطة الثابتة: مفتاح الصورة ← رقم الـ Drawable.
     * بتتملي مرة واحدة في الـ static block تحت.
     */
    private static final Map<String, Integer> PHOTOS = new HashMap<>();

    static {
        // --- زيت الذرة: صورة الإزازة (Placeholder) ---
        // ✏️ استبدل الملف ده بصورة المنتج الحقيقية بنفس الاسم (شوف الشرح فوق).

        PHOTOS.put("corn_afya_700ml", R.drawable.corn_afya_700ml);
        PHOTOS.put("corn_afya_1_6l", R.drawable.corn_afya_1_6l);
        PHOTOS.put("corn_afya_2_2l", R.drawable.corn_afya_2_2l);
        PHOTOS.put("corn_afya_plus_700ml", R.drawable.corn_afya_plus_700ml);
        PHOTOS.put("corn_afya_plus_1_6l", R.drawable.corn_afya_plus_1_6l);
        PHOTOS.put("corn_afya_plus_2_2l", R.drawable.corn_afya_plus_2_2l);
        PHOTOS.put("corn_crystal_700ml", R.drawable.corn_crystal_700ml);
        PHOTOS.put("corn_crystal_1l", R.drawable.corn_crystal_1l);
        PHOTOS.put("corn_crystal_1_6l", R.drawable.corn_crystal_1_6l);
        PHOTOS.put("corn_crystal_2_2l", R.drawable.corn_crystal_2_2l);
        PHOTOS.put("corn_crystal_3_5l", R.drawable.corn_crystal_3_5l);
        // --- زيت عباد الشمس: صورة الإزازة (Placeholder) ---
        // ✏️ استبدل الملف ده بصورة المنتج الحقيقية بنفس الاسم.

        PHOTOS.put("sun_afya_700ml", R.drawable.sun_afya_700ml);
        PHOTOS.put("sun_afya_1_6l", R.drawable.sun_afya_1_6l);
        PHOTOS.put("sun_afya_2_2l", R.drawable.sun_afya_2_2l);
        PHOTOS.put("sun_afya_4_5l", R.drawable.sun_afya_4_5l);
        PHOTOS.put("sun_slight_675ml", R.drawable.sun_slight_675ml);
        PHOTOS.put("sun_slight_1_5l", R.drawable.sun_slight_1_5l);
        PHOTOS.put("sun_slight_2_1l", R.drawable.sun_slight_2_1l);
        PHOTOS.put("sun_helwa_4_5l", R.drawable.sun_helwa_4_5l);
        PHOTOS.put("sun_crystal_700ml", R.drawable.sun_crystal_700ml);
        PHOTOS.put("sun_crystal_1l", R.drawable.sun_crystal_1l);
        PHOTOS.put("sun_crystal_1_6l", R.drawable.sun_crystal_1_6l);
        PHOTOS.put("sun_crystal_2_2l", R.drawable.sun_crystal_2_2l);
        PHOTOS.put("sun_crystal_5l", R.drawable.sun_crystal_5l);
        PHOTOS.put("sun_hala_500ml", R.drawable.sun_hala_500ml);
        PHOTOS.put("sun_hala_750ml", R.drawable.sun_hala_750ml);
        PHOTOS.put("sun_hala_1_5l", R.drawable.sun_hala_1_5l);
        PHOTOS.put("sun_hala_2_1l", R.drawable.sun_hala_2_1l);
        PHOTOS.put("sun_hala_5l", R.drawable.sun_hala_5l);
        PHOTOS.put("sun_aseel_700ml", R.drawable.product_bottle);
        PHOTOS.put("sun_aseel_1_5l", R.drawable.product_bottle);
        PHOTOS.put("sun_aseel_2_25l", R.drawable.sun_aseel_2_25l);
        // --- الزيت الخليط: صورة الإزازة (Placeholder) ---
        // ✏️ استبدل الملف ده بصورة المنتج الحقيقية بنفس الاسم.

        PHOTOS.put("blend_helwa_700ml", R.drawable.blend_helwa_700ml);
        PHOTOS.put("blend_helwa_1l", R.drawable.blend_helwa_1l);
        PHOTOS.put("blend_helwa_2_25l", R.drawable.blend_helwa_2_25l);
        PHOTOS.put("blend_helwa_4_5l", R.drawable.blend_helwa_4_5l);
        PHOTOS.put("blend_hanady_700ml", R.drawable.blend_hanady_700ml);
        PHOTOS.put("blend_hanady_1l", R.drawable.blend_hanady_1l);
        PHOTOS.put("blend_hanady_2_1l", R.drawable.blend_hanady_2_1l);
        PHOTOS.put("blend_qalya_700ml", R.drawable.blend_qalya_700ml);
        PHOTOS.put("blend_qalya_1l", R.drawable.blend_qalya_1l);
        PHOTOS.put("blend_qalya_2_25l", R.drawable.blend_qalya_2_25l);
        PHOTOS.put("blend_qalya_4_5l", R.drawable.blend_qalya_4_5l);
        PHOTOS.put("blend_hadya_700ml", R.drawable.blend_hadya_700ml);
        PHOTOS.put("blend_hadya_1l", R.drawable.blend_hadya_1l);
        PHOTOS.put("blend_hadya_2_25l", R.drawable.blend_hadya_2_25l);
        PHOTOS.put("blend_hadya_4_5l", R.drawable.blend_hadya_4_5l);
        // --- السمنة: صورة البرطمان (Placeholder) ---
        // ✏️ استبدل الملف ده بصورة المنتج الحقيقية بنفس الاسم.

        PHOTOS.put("ghee_rawaby_350g", R.drawable.ghee_rawaby_350g);
        PHOTOS.put("ghee_rawaby_700g", R.drawable.ghee_rawaby_700g);
        PHOTOS.put("ghee_rawaby_1_5kg", R.drawable.ghee_rawaby_1_5kg);
        PHOTOS.put("ghee_rawaby_2_5kg", R.drawable.ghee_rawaby_2_5kg);
        PHOTOS.put("ghee_rawaby_qashta_350g", R.drawable.ghee_rawaby_qashta_350g);
        PHOTOS.put("ghee_rawaby_qashta_700g", R.drawable.ghee_rawaby_qashta_700g);
        PHOTOS.put("ghee_rawaby_qashta_1_5kg", R.drawable.ghee_rawaby_qashta_1_5kg);
        PHOTOS.put("ghee_rawaby_qashta_2_5kg", R.drawable.product_jar);
        PHOTOS.put("ghee_janna_350g", R.drawable.ghee_janna_350g);
        PHOTOS.put("ghee_janna_700g", R.drawable.ghee_janna_700g);
        PHOTOS.put("ghee_janna_1_5kg", R.drawable.ghee_janna_1_5kg);
        PHOTOS.put("ghee_janna_2_5kg", R.drawable.ghee_janna_2_5kg);
        PHOTOS.put("ghee_janna_nz_350g", R.drawable.ghee_janna_nz_350g);
        PHOTOS.put("ghee_janna_nz_700g", R.drawable.ghee_janna_nz_700g);
        PHOTOS.put("ghee_janna_nz_1_5kg", R.drawable.ghee_janna_nz_1_5kg);
        PHOTOS.put("ghee_janna_nz_2_5kg", R.drawable.product_jar);
        PHOTOS.put("ghee_crystal_350g", R.drawable.ghee_crystal_350g);
        PHOTOS.put("ghee_crystal_700g", R.drawable.ghee_crystal_700g);
        PHOTOS.put("ghee_crystal_1kg", R.drawable.ghee_crystal_1kg);
        PHOTOS.put("ghee_crystal_1_5kg", R.drawable.product_jar);
        PHOTOS.put("ghee_crystal_2kg", R.drawable.ghee_crystal_2kg);
        PHOTOS.put("ghee_crystal_2_5kg", R.drawable.ghee_crystal_2_5kg);
        PHOTOS.put("ghee_crystal_qashta_700g", R.drawable.product_jar);
        PHOTOS.put("ghee_crystal_qashta_1_5kg", R.drawable.product_jar);
        PHOTOS.put("ghee_hanim_350g", R.drawable.ghee_hanim_350g);
        PHOTOS.put("ghee_hanim_650g", R.drawable.ghee_hanim_650g);
        PHOTOS.put("ghee_hanim_1_5kg", R.drawable.ghee_hanim_1_5kg);
        PHOTOS.put("ghee_qout_650g", R.drawable.product_jar);
        PHOTOS.put("ghee_qout_1_5kg", R.drawable.product_jar);
        PHOTOS.put("ghee_amira_700g", R.drawable.ghee_amira_700g);
        PHOTOS.put("ghee_amira_1_5kg", R.drawable.product_jar);
        PHOTOS.put("ghee_amira_350g", R.drawable.ghee_amira_350g);
        // --- الزبدة: صورة العلبة (Placeholder) ---
        // ✏️ استبدل الملف ده بصورة المنتج الحقيقية بنفس الاسم.

        PHOTOS.put("butter_janna_mix_1kg", R.drawable.butter_janna_mix_1kg);
        PHOTOS.put("butter_fern_500g", R.drawable.product_box);
        PHOTOS.put("butter_fern_1kg", R.drawable.butter_fern_1kg);
        PHOTOS.put("butter_crystal_1kg", R.drawable.product_box);
        // --- المكرونة: صورة الكيس (Placeholder) ---
        // ✏️ استبدل الملف ده بصورة المنتج الحقيقية بنفس الاسم.

        PHOTOS.put("pasta_malika_400g", R.drawable.pasta_malika_400g);
        PHOTOS.put("pasta_malika_1kg", R.drawable.pasta_malika_1kg);
        PHOTOS.put("pasta_malika_lasagna_400g", R.drawable.pasta_malika_lasagna_400g);
        PHOTOS.put("pasta_malika_whole_400g", R.drawable.product_bag);
        PHOTOS.put("pasta_italiano_400g", R.drawable.pasta_italiano_400g);
        PHOTOS.put("pasta_italiano_1kg", R.drawable.pasta_italiano_1kg);
        PHOTOS.put("pasta_italiano_lasagna_400g", R.drawable.pasta_italiano_lasagna_400g);
        PHOTOS.put("pasta_italiano_cannelloni_250g", R.drawable.pasta_italiano_cannelloni_250g);
        PHOTOS.put("pasta_italiano_shells_250g", R.drawable.pasta_italiano_shells_250g);
        PHOTOS.put("pasta_regina_400g", R.drawable.pasta_regina_400g);
        PHOTOS.put("pasta_regina_1kg", R.drawable.pasta_regina_1kg);
        PHOTOS.put("pasta_lammatna_400g", R.drawable.pasta_lammatna_400g);
        PHOTOS.put("pasta_lammatna_1kg", R.drawable.pasta_lammatna_1kg);
        PHOTOS.put("pasta_lammatna_lasagna_400g", R.drawable.product_bag);
        PHOTOS.put("pasta_royal_400g", R.drawable.product_bag);
        PHOTOS.put("pasta_royal_1kg", R.drawable.product_bag);
        PHOTOS.put("pasta_hawaa_400g", R.drawable.pasta_hawaa_400g);
        PHOTOS.put("pasta_hawaa_1kg", R.drawable.pasta_hawaa_1kg);
        PHOTOS.put("pasta_star_400g", R.drawable.pasta_star_400g);
        PHOTOS.put("pasta_star_1kg", R.drawable.pasta_star_1kg);
        PHOTOS.put("pasta_duha_400g", R.drawable.product_bag);
    }

    // كلاس أدوات بس — ممنوع حد يعمل منه نسخة (new ProductPhotos()).
    private ProductPhotos() {
    }

    /**
     * يرجع رقم الصورة المناسبة لمنتج معيّن.
     * <p>
     * الأول بيدوّر على photoKey بتاع المنتج في الخريطة: لو لقاه بيرجع الصورة
     * المربوطة بيه (سواء Placeholder أو صورة حقيقية استبدلتها).
     * لو ملقاهوش، بيرجع صورة افتراضية حسب الصنف (عشان مفيش منتج يظهر من غير صورة):
     * 1 = زيت ← إزازة، 2 = سمنة ← برطمان، 3 = زبدة ← علبة، 4 = مكرونة ← كيس.
     * لو المنتج نفسه null، بيرجع الإزازة.
     * </p>
     * @param product المنتج، أو null.
     * @return رقم الـ Drawable اللي هيتعرض.
     */
    public static int getRes(Product product) {
        if (product == null) {
            return R.drawable.product_bottle;
        }
        // 1) جرّب مفتاح الصورة بتاع المنتج نفسه.
        if (product.photoKey != null) {
            Integer res = PHOTOS.get(product.photoKey);
            if (res != null) {
                return res;
            }
        }
        // 2) المفتاح مش في الخريطة — ارجع صورة افتراضية حسب الصنف.
        return getResByCategory(product.categoryId);
    }

    /**
     * يرجع الصورة الافتراضية لصنف معيّن.
     * @param categoryId رقم الصنف: 1=زيت، 2=سمنة، 3=زبدة، 4=مكرونة.
     * @return رقم الـ Drawable الافتراضي للصنف (أو الإزازة لو الرقم مش معروف).
     */
    public static int getResByCategory(long categoryId) {
        if (categoryId == 2) {
            return R.drawable.product_jar;
        } else if (categoryId == 3) {
            return R.drawable.product_box;
        } else if (categoryId == 4) {
            return R.drawable.product_bag;
        } else {
            // 1 = زيت، وأي رقم مش معروف — الإزازة هي الافتراضي العام.
            return R.drawable.product_bottle;
        }
    }
}
