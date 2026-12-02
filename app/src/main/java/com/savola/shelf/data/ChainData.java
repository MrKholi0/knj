// ChainData.java
// الملف ده بيعمل إيه: كل حاجة تخص سلاسل المتاجر في مكان واحد —
// أسماء السلاسل، ولوجو كل سلسلة، واللون المميز بتاعها.
// بيتكلم مع مين: مع BranchAdapter (بيعرض اللوجو في كارت الفرع)،
// ومع BaseActivity (حوار إضافة/تعديل فرع — الـ RadioButtons بتتبني من هنا)،
// ومع PresetData (الفروع الافتراضية بتاخد سلسلتها من هنا).
// أهم حاجة ممكن تتعدل فيه: السلاسل نفسها — شوف الجدول تحت.
// ✏️ عدّل هنا لإضافة سلسلة جديدة أو تغيير لوجو سلسلة أو حذف سلسلة.

package com.savola.shelf.data;

import com.savola.shelf.R;

import java.util.Arrays;
import java.util.List;

/**
 * بيانات سلاسل المتاجر الثابتة.
 * <p>
 * كل فرع تابع لسلسلة واحدة بس (أو "تجزئة" لو مش تابع لأي سلسلة).
 * اسم السلسلة بيتخزن في حقل Branch.chain كنص، واللوجو بيتجاب من هنا
 * عن طريق getLogoRes — يعني لو غيّرت لوجو سلسلة هنا، هيتغيّر في كل
 * كروت الفروع التابعة ليها من غير ما تلمس قاعدة البيانات.
 * </p>
 */
public final class ChainData {

    // =========================================================================
    // ✏️ جدول السلاسل — عدّل هنا:
    // - لإضافة سلسلة جديدة: زوّد اسمها في CHAINS تحت، وزوّد سطر في
    //   getLogoRes بيرجع ملف اللوجو بتاعها، وسطر في getColorRes للونها.
    // - لتغيير لوجو سلسلة: حط ملف صورة جديد في res/drawable (مثلاً
    //   logo_carrefour.png) وغيّر الـ R.drawable اللي بيرجع في getLogoRes.
    // - لحذف سلسلة: شيل اسمها من CHAINS، والفروع اللي كانت تابعة ليها
    //   هتظهر بلوجو "تجزئة" الافتراضي لحد ما تعدّل سلسلتها.
    // =========================================================================

    /** السلسلة الافتراضية: فرع مش تابع لأي سلسلة (تجزئة). */
    public static final String DEFAULT_CHAIN = "تجزئة";

    /**
     * أسماء السلاسل بالترتيب اللي بتظهر بيه في الـ RadioButtons
     * (شاشة إضافة فرع) — الترتيب هنا هو ترتيب الظهور.
     */
    public static final List<String> CHAINS = Arrays.asList(
            "أسواق فتح الله",
            "جملة ماركت",
            "بيت الجملة",
            "خير زمان",
            "مترو",
            "كارفور",
            "سبينس",
            "زهران",
            "تجزئة"
    );

    // كلاس أدوات بس — ممنوع حد يعمل منه نسخة (new ChainData()).
    private ChainData() {
    }

    /**
     * يرجع ملف اللوجو بتاع سلسلة معينة.
     * <p>
     * اللوجوهات الحالية أيقونات مؤقتة (نفس شكل المتجر بألوان مختلفة لكل سلسلة)
     * في res/drawable/chain_*.xml — بدّل أي ملف فيهم بصورة اللوجو الحقيقي
     * بنفس الاسم، وهيظهر في كروت الفروع على طول من غير أي تعديل في الكود.
     * </p>
     * @param chain اسم السلسلة (من Branch.chain)، ممكن يبقى null.
     * @return رقم ملف اللوجو (R.drawable...)، أو لوجو "تجزئة" لو الاسم مش معروف.
     */
    public static int getLogoRes(String chain) {
        if (chain == null) {
            return R.drawable.chain_default;
        }
        if (chain.equals("أسواق فتح الله")) {
            return R.drawable.chain_fathallah;
        } else if (chain.equals("جملة ماركت")) {
            return R.drawable.chain_gomla;
        } else if (chain.equals("بيت الجملة")) {
            return R.drawable.chain_beit_gomla;
        } else if (chain.equals("خير زمان")) {
            return R.drawable.chain_kheir_zaman;
        } else if (chain.equals("مترو")) {
            return R.drawable.chain_metro;
        } else if (chain.equals("كارفور")) {
            return R.drawable.chain_carrefour;
        } else if (chain.equals("سبينس")) {
            return R.drawable.chain_spinneys;
        } else if (chain.equals("زهران")) {
            return R.drawable.chain_zahran;
        } else {
            // "تجزئة" أو أي اسم مش معروف: اللوجو الافتراضي.
            return R.drawable.chain_default;
        }
    }

    /**
     * يرجع اللون المميز بتاع سلسلة معينة (للخلفية أو الحدود حوالين اللوجو).
     * الألوان نفسها في colors.xml بأسماء chain_*.
     * @param chain اسم السلسلة، ممكن يبقى null.
     * @return رقم اللون (R.color...)، أو لون "تجزئة" لو الاسم مش معروف.
     */
    public static int getColorRes(String chain) {
        if (chain == null) {
            return R.color.chain_default;
        }
        if (chain.equals("أسواق فتح الله")) {
            return R.color.chain_fathallah;
        } else if (chain.equals("جملة ماركت")) {
            return R.color.chain_gomla;
        } else if (chain.equals("بيت الجملة")) {
            return R.color.chain_beit_gomla;
        } else if (chain.equals("خير زمان")) {
            return R.color.chain_kheir_zaman;
        } else if (chain.equals("مترو")) {
            return R.color.chain_metro;
        } else if (chain.equals("كارفور")) {
            return R.color.chain_carrefour;
        } else if (chain.equals("سبينس")) {
            return R.color.chain_spinneys;
        } else if (chain.equals("زهران")) {
            return R.color.chain_zahran;
        } else {
            return R.color.chain_default;
        }
    }

    /**
     * يتأكد إن اسم السلسلة معروف (موجود في CHAINS)، ولو مش معروف
     * بيرجع السلسلة الافتراضية "تجزئة" — عشان ميتخزنش اسم غلط في قاعدة البيانات.
     * @param chain الاسم اللي المستخدم اختاره (من الـ RadioButtons).
     * @return الاسم زي ما هو لو معروف، أو "تجزئة" لو null أو مش معروف.
     */
    /**
     * هل لوجو السلسلة فاتح (أبيض) ومحتاج خلفية غامقة عشان يبان؟
     * لوجو بيت الجملة أبيض، فبيتحط على مربع غامق، وباقي اللوجوهات على مربع أبيض.
     */
    public static boolean needsDarkLogoTile(String chain) {
        return "بيت الجملة".equals(chain);
    }

    public static String normalize(String chain) {
        if (chain != null && CHAINS.contains(chain)) {
            return chain;
        }
        return DEFAULT_CHAIN;
    }
}
