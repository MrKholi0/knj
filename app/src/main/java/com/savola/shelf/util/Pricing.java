package com.savola.shelf.util;

import com.savola.shelf.data.ProductState;

/**
 * منطق السعر الفعّال (أساسي / عرض).
 * <p>
 * القاعدة: السعر الأساسي (currentPrice) بيفضل محفوظ دايماً ومبيتغيرش لما بنسجّل عرض.
 * العرض (offerPrice + offerExpiry) ساري طول ما تاريخ النهاردة على الموبايل
 * مش أكبر من آخر يوم للعرض. لما العرض ينتهي السعر الفعّال بيرجع للأساسي لوحده،
 * من غير أي تعديل في قاعدة البيانات ومن غير Timer ولا Worker — الحساب بيتعمل
 * وقت العرض بتاريخ الموبايل الحالي. فلو التطبيق اتقفل أيام ورجع اتفتح،
 * النتيجة صح لأن الحساب دايماً من تاريخ اللحظة دي.
 * </p>
 */
public final class Pricing {

    private Pricing() {
    }

    /** @return هل فيه عرض ساري دلوقتي (حسب تاريخ الموبايل). */
    public static boolean isOfferActive(ProductState state) {
        return state != null && state.offerPrice > 0 && state.offerExpiry > 0
                && Fmt.startOfDay(System.currentTimeMillis()) <= Fmt.startOfDay(state.offerExpiry);
    }

    /**
     * السعر الفعّال دلوقتي.
     * @param state حالة المنتج في الفرع (ممكن null).
     * @param defaultPrice السعر الافتراضي للمنتج لو مفيش حالة.
     */
    public static int effectivePrice(ProductState state, int defaultPrice) {
        if (state == null) {
            return defaultPrice;
        }
        return isOfferActive(state) ? state.offerPrice : state.currentPrice;
    }
}
