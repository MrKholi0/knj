// PhotoLoader.java
// الملف ده بيعمل إيه: وسيط بسيط لتحميل صور المنتجات في الـ ImageView.
// بيتكلم مع مين: مع ProductPhotos (اللي بيحدد رقم الصورة)، ومع كل شاشة بتعرض صورة منتج.
// أهم حاجة ممكن تتعدل فيه: لو حبيت في المستقبل تحمّل صور من الإنترنت أو من ملفات،
// غيّر الدوال دي هنا بس، وكل الشاشات هتستفيد من غير ما تتعدل.

package com.savola.shelf.util;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.util.LruCache;
import android.widget.ImageView;

import com.savola.shelf.R;
import com.savola.shelf.data.Product;

/**
 * أداة تحميل صور المنتجات.
 * <p>
 * الصور الحقيقية ملفات PNG شفافة جوّا التطبيق (Offline — من v7.8)،
 * والـ Placeholders فيكتورات (product_bottle / product_jar / product_box / product_bag).
 * </p>
 * <p>
 * <b>توحيد حجم العرض (v7.8):</b> صور المنتجات الأصلية بأبعاد مختلفة
 * (إزازة طويلة رفيعة، وكيس عريض، وبرطمان مربع)، فلو عرضناها زي ما هي
 * كل منتج هيبان بحجم بصري مختلف في الكارت. الحل هنا — من غير ما نلمس
 * ملفات الصور نفسها: كل صورة بتتبطّن (Padding) بشفافية لحد ما تبقى
 * بنفس نسبة الأبعاد (TARGET_ASPECT = 4:5)، وبعدين الـ ImageView
 * بيعرضها centerInside فكل المنتجات بتملا نفس الإطار بالظبط،
 * والمنتج نفسه بيفضل كامل من غير قص ولا تمديد.
 * </p>
 * <p>
 * <b>هامش الأمان + تثبيت الـ scaleType (v7.9، والملء بقى 0.60 في v7.15):</b>
 * المنتج بياخد 60% بس من الإطار (PRODUCT_FILL) — يعني فيه هوامش
 * شفافة واضحة حواليه من كل الجهات، فعمره ما يلمس حرف الكارت
 * ولا يتقص. وكمان الـ scaleType بيتثبّت هنا في الكود على
 * CENTER_INSIDE، عشان لو أي Layout اتغيّر بالغلط الصورة تفضل
 * كاملة من غير قص.
 * </p>
 * <p>
 * <b>إطار بنفس نسبة الأبعاد (v7.11 — الحل النهائي للقصّ):</b>
 * الـ Layouts نفسها (item_product.xml و activity_product_detail.xml)
 * بقى مقاس الصورة فيها عمودي 4:5 (120×150 في الشبكة و 160×200
 * في التفاصيل) — نفس TARGET_ASPECT بالظبط، فالصورة المبطّنة
 * بتملا الإطار بالظبط من غير فراغات ومن غير قص، ومهما كان
 * وضع العرض المنتج بيبان كامل. الإطار العريض (match_parent)
 * كان هو سبب القصّ: الصورة العمودية جوّا إطار عريض بتتصغّر
 * وبتتقصّ من الطرف.
 * </p>
 * <p>
 * <b>الكاش:</b> فكّ التشفير والتبطين بيتعمل مرة واحدة بس لكل صورة
 * (LruCache)، عشان السكرول في الشبكة ميفكّش نفس الصورة كل مرة —
 * التطبيق بيفضل سريع وخفيف.
 * </p>
 */
public final class PhotoLoader {

    // كلاس أدوات بس — ممنوع حد يعمل منه نسخة (new PhotoLoader()).
    private PhotoLoader() {
    }

    /**
     * نسبة الأبعاد الموحّدة لعرض صور المنتجات (عرض ÷ ارتفاع).
     * 0.8 يعني 4:5 (بورتريه) — قريبة من متوسط أبعاد صور المنتجات،
     * فالإزازة الطويلة بتاخد تبطين بسيط من الجناب، والكيس العريض
     * بياخد تبطين بسيط من فوق وتحت، وكلهم بيبانوا بنفس الحجم البصري.
     * ✏️ عدّل هنا لو حبيت إطار أعرض (مثلاً 1.0 للمربع) أو أطول (0.6).
     */
    private static final float TARGET_ASPECT = 0.8f;

    /**
     * نسبة ملء المنتج للإطار (v7.15 — كانت 0.80 في v7.12).
     * المنتج بياخد 60% بس من طول/عرض الإطار، والـ 40% الباقية هوامش
     * شفافة حواليه من كل الجهات — عشان المنتج يبان كامل بهوامش
     * واضحة فوق وتحت، وعمره ما يلمس حرف الكارت ولا يتقص منه أي حتة
     * في العرض، حتى لو الشاشة ضيّقة أو العرض كبّر الصورة شوية.
     * ✏️ عدّل هنا لو حبيت المنتج أكبر (0.80) أو أصغر (0.50).
     */
    private static final float PRODUCT_FILL = 0.60f;

    /**
     * كاش الصور المبطّنة (رقم الصورة ← الصورة الجاهزة للعرض).
     * الحد 16 ميجا — أكتر من كافي للصور الظاهرة على الشاشة،
     * والقديم بيتمسح لوحده لما الكاش يتملي (LruCache).
     */
    private static final LruCache<Integer, Bitmap> PADDED_CACHE =
            new LruCache<Integer, Bitmap>(16 * 1024) {
                @Override
                protected int sizeOf(Integer key, Bitmap bitmap) {
                    // حجم الصورة بالكيلوبايت (عشان الحد يتحسب بالذاكرة مش بالعدد).
                    return bitmap.getByteCount() / 1024;
                }
            };

    /**
     * يعرض صورة (Drawable resource) في ImageView زي ما هي من غير تبطين.
     * آمنة لو الـ ImageView كان null (مش هتقع).
     * @param view الـ ImageView اللي هتتعرض فيه الصورة.
     * @param resId رقم الصورة (R.drawable.xxx).
     */
    public static void load(ImageView view, int resId) {
        if (view == null) {
            return;
        }
        view.setImageResource(resId);
    }

    /**
     * يعرض صورة منتج معيّن في ImageView، بعد تبطينها لنسبة الأبعاد
     * الموحّدة (TARGET_ASPECT) عشان كل المنتجات تبان بنفس الحجم البصري.
     * لو المنتج null بتعرض صورة الإزازة الافتراضية.
     * @param view الـ ImageView اللي هتتعرض فيه الصورة.
     * @param product المنتج، أو null.
     */
    public static void loadProduct(ImageView view, Product product) {
        if (view == null) {
            return;
        }
        if (product == null) {
            // مفيش منتج — اعرض الـ Placeholder الافتراضي (إزازة).
            view.setImageResource(R.drawable.product_bottle);
            return;
        }
        loadUniform(view, ProductPhotos.getRes(product));
    }

    /**
     * يعرض صورة في ImageView بعد تبطينها شفاف لنسبة الأبعاد الموحّدة.
     * <p>
     * لو الصورة فيكتور (Placeholder) أو فكّ تشفيرها فشل، بنرجع للعرض
     * العادي (setImageResource) من غير تبطين — الصورة بتظهر عادي.
     * </p>
     * <p>
     * <b>ضمان عدم القص (v7.9):</b> الـ scaleType بيتثبّت هنا في الكود
     * على CENTER_INSIDE (يظهر الصورة كاملة جوّا الإطار من غير قص)،
     * عشان لو أي Layout اتغيّر بالغلط الصورة تفضل كاملة.
     * والصورة بتتغلّف في BitmapDrawable من الـ Resources عشان
     * الكثافة تتحسب صح وقت العرض.
     * </p>
     * @param view الـ ImageView اللي هتتعرض فيه الصورة.
     * @param resId رقم الصورة (R.drawable.xxx).
     */
    public static void loadUniform(ImageView view, int resId) {
        if (view == null) {
            return;
        }
        // مهما كان مكتوب في الـ Layout، الصورة لازم تظهر كاملة من غير قص.
        view.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        Bitmap padded = getPaddedBitmap(view, resId);
        if (padded == null) {
            // فيكتور أو مشكلة في فك التشفير — اعرضها عادي من غير تبطين.
            view.setImageResource(resId);
            return;
        }
        view.setImageDrawable(new android.graphics.drawable.BitmapDrawable(
                view.getResources(), padded));
    }

    /**
     * بيرجّع الصورة مبطّنة لنسبة الأبعاد الموحّدة (من الكاش لو جاهزة).
     * @param view الـ ImageView (بناخد منه الـ Resources بس).
     * @param resId رقم الصورة.
     * @return الصورة المبطّنة، أو null لو دي فيكتور أو فكّ التشفير فشل.
     */
    private static Bitmap getPaddedBitmap(ImageView view, int resId) {
        // جاهزة في الكاش؟ نرجّعها على طول من غير ما نفكّها تاني.
        Bitmap cached = PADDED_CACHE.get(resId);
        if (cached != null && !cached.isRecycled()) {
            return cached;
        }
        // فكّ التشفير بالحجم الأصلي للملف (من غير تكبير حسب كثافة الشاشة —
        // الـ ImageView هو اللي بيكبّر وقت العرض، فالكاش بيفضل خفيف).
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap original = BitmapFactory.decodeResource(view.getResources(), resId, options);
        if (original == null) {
            // decodeResource بيرجّع null للفيكتورات (الـ Placeholders) —
            // مفيش تبطين ليها، والـ Caller هيعرضها عادي.
            return null;
        }
        Bitmap padded = padToAspect(original, TARGET_ASPECT);
        // الصورة الأصلية خلاص اتنقلت للصورة المبطّنة (أو هي نفسها) —
        // لو اتعملت نسخة جديدة نمسح الأصلية عشان الذاكرة.
        if (padded != original) {
            original.recycle();
        }
        PADDED_CACHE.put(resId, padded);
        return padded;
    }

    /**
     * بيبطّن صورة (بشفافية) لحد ما توصل لنسبة أبعاد معيّنة، من غير ما
     * يقص أو يمدّد أي حتة من المنتج نفسه.
     * <p>
     * لو الصورة أرفع من النسبة المطلوبة بنزوّد شفافية من الجناب،
     * ولو أعرض بنزوّد شفافية من فوق وتحت. الصورة الأصلية بتفضل
     * في النص بالظبط.
     * </p>
     * <p>
     * <b>هامش الأمان (v7.9، والملء 0.60 من v7.15):</b> المنتج مش بيملا الإطار كله —
     * الإطار بيتعمل أكبر من المنتج بنسبة PRODUCT_FILL (60%)،
     * فالمنتج بيظهر بهوامش شفافة حواليه من كل الجهات وعمره
     * ما يتقص من الطرف.
     * </p>
     * @param src الصورة الأصلية.
     * @param targetAspect نسبة الأبعاد المطلوبة (عرض ÷ ارتفاع).
     * @return صورة جديدة مبطّنة.
     */
    private static Bitmap padToAspect(Bitmap src, float targetAspect) {
        float srcAspect = (float) src.getWidth() / (float) src.getHeight();
        int outWidth;
        int outHeight;
        if (srcAspect < targetAspect) {
            // الصورة أرفع من المطلوب — الارتفاع هو اللي بيحدد الإطار،
            // وبنكبّر العرض بشفافية من الجناب.
            // الإطار أطول من المنتج بنسبة الـ FILL (هامش فوق وتحت).
            outHeight = Math.round(src.getHeight() / PRODUCT_FILL);
            outWidth = Math.round(outHeight * targetAspect);
        } else {
            // الصورة أعرض من المطلوب — العرض هو اللي بيحدد الإطار،
            // وبنكبّر الارتفاع بشفافية من فوق وتحت.
            // الإطار أعرض من المنتج بنسبة الـ FILL (هامش يمين وشمال).
            outWidth = Math.round(src.getWidth() / PRODUCT_FILL);
            outHeight = Math.round(outWidth / targetAspect);
        }
        // اللوحة الجديدة شفافة (ARGB_8888 بيبدأ شفاف)، والمنتج بيترسم في نصها.
        Bitmap out = Bitmap.createBitmap(outWidth, outHeight, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        canvas.drawBitmap(src,
                (outWidth - src.getWidth()) / 2f,
                (outHeight - src.getHeight()) / 2f,
                null);
        return out;
    }
}
