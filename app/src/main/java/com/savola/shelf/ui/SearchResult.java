/*
 * SearchResult.java
 * الملف ده بيعمل إيه: كلاس بيانات بسيط (مش Entity ومش بيتخزن في قاعدة البيانات)
 * بيمثّل نتيجة واحدة من البحث العام: صنف أو نوع زيت أو منتج، مع المسار
 * بتاعها (هي فين في الهرم) والأرقام اللي توصلنا ليها.
 * بيتكلم مع مين: مع SearchHelper (اللي بينشئ النتائج) و SearchAdapter (اللي بيعرضها).
 * أهم حاجة ممكن تتعدل فيه: مفيش حاجة، دي مجرد حاوية بيانات.
 */
package com.savola.shelf.ui;

/**
 * نتيجة بحث واحدة من البحث العام.
 * <p>
 * البحث بيدوّر في 3 مستويات مرة واحدة (أصناف، أنواع، منتجات)، فكل نتيجة
 * لازم تقول هي من أي نوع، وعنوانها إيه، ومسارها فين، وإيه الأرقام
 * (branchId / categoryId / typeId / productId) اللي الضغطة عليها
 * هتستخدمها عشان تفتح الشاشة الصح.
 * </p>
 */
public class SearchResult {

    /**
     * نوع نتيجة البحث: صنف أو نوع زيت أو منتج.
     */
    public enum Kind {
        /** نتيجة صنف (زيت / سمنة / زبدة / مكرونة). */
        CATEGORY,
        /** نتيجة نوع زيت (ذرة / عباد / خليط). */
        TYPE,
        /** نتيجة منتج (شركة أو منافس). */
        PRODUCT
    }

    /** نوع النتيجة (صنف / نوع / منتج). */
    public final Kind kind;

    /** عنوان النتيجة اللي بيظهر بخط كبير (اسم الصنف أو النوع أو المنتج). */
    public final String title;

    /** المسار اللي بيوضّح النتيجة دي فين، مثلاً "ذرة > زيت". */
    public final String path;

    /**
     * رقم الفرع اللي النتيجة بتتفتح جواه — بيتحدد من سياق الشاشة اللي
     * البحث اتعمل منها (SearchAdapter.setContextBranchId)، لأن أسعار
     * المنتج بتختلف من فرع لفرع. البحث نفسه (SearchHelper) بيرجّع 0
     * هنا لأنه عام ومش مرتبط بفرع معيّن.
     */
    public final long branchId;

    /** رقم الصنف بتاع النتيجة (صفر لو مش applicable). */
    public final long categoryId;

    /** رقم نوع الزيت بتاع النتيجة (صفر لو الصنف ملهوش أنواع). */
    public final long typeId;

    /** رقم المنتج (صفر لو النتيجة مش منتج). */
    public final long productId;

    /**
     * ينشئ نتيجة بحث جديدة بكل بياناتها.
     * @param kind نوع النتيجة.
     * @param title عنوان النتيجة.
     * @param path مسار النتيجة في الهرم.
     * @param branchId رقم الفرع.
     * @param categoryId رقم الصنف.
     * @param typeId رقم نوع الزيت (أو صفر).
     * @param productId رقم المنتج (أو صفر).
     */
    public SearchResult(Kind kind, String title, String path,
                        long branchId, long categoryId, long typeId, long productId) {
        this.kind = kind;
        this.title = title;
        this.path = path;
        this.branchId = branchId;
        this.categoryId = categoryId;
        this.typeId = typeId;
        this.productId = productId;
    }
}
