// ProductState.java
// الملف ده بيعمل إيه: جدول حالة المنتج في كل فرع (السعر الحالي + تاريخ الإنتاج + تاريخ الانتهاء).
// بيتكلم مع مين: مع ProductStateDao، ومع Branch وProduct (المفتاح المركّب branchId + productId).
// أهم حاجة ممكن تتعدل فيه: لو حبيت تضيف حالة جديدة للمنتج في الفرع (مثلاً "موجود/مش موجود")،
// ضيف حقل هنا وزوّد رقم version في AppDatabase.

package com.savola.shelf.data;

import androidx.room.Entity;
import androidx.room.Ignore;

/**
 * كيان (Entity) حالة المنتج في الفرع — صف واحد في جدول "product_states".
 * <p>
 * ده الجدول اللي بيخلي نفس المنتج ليه سعر مختلف في كل فرع:
 * المفتاح المركّب هو (branchId + productId)، يعني مفيش غير صف واحد
 * لكل منتج في كل فرع. أول ما نعمل Seed بننشئ صف لكل منتج في كل فرع
 * بالسعر الافتراضي، وبعدين المستخدم بيحدّثه لما يسجّل سعر جديد.
 * </p>
 */
@Entity(tableName = "product_states", primaryKeys = {"branchId", "productId"})
public class ProductState {

    /** رقم الفرع (من جدول branches). جزء من المفتاح المركّب. */
    public long branchId;

    /** رقم المنتج (من جدول products). جزء من المفتاح المركّب. */
    public long productId;

    /**
     * السعر الحالي للمنتج في الفرع ده بالجنيه.
     * بيتحدّث فوراً لما المستخدم يسجّل سعر النهاردة من شاشة التفاصيل.
     */
    public int currentPrice;

    /**
     * تاريخ الإنتاج بالميللي ثانية (System.currentTimeMillis).
     * 0 معناها "غير مسجّل" — الواجهة بتعرض "غير مسجّل" بدل تاريخ.
     */
    public long productionDate;

    /**
     * تاريخ الانتهاء بالميللي ثانية (System.currentTimeMillis).
     * 0 معناها "غير مسجّل". الـ Worker بتاع الصلاحية بيفحص الحقل ده
     * وبيبعت إشعار لما المنتج يبقى فاضل له 7 أيام أو أقل.
     */
    public long expiryDate;

    /** كونستركتور فاضي: Room محتاجاه عشان يبني الكائن لما يقرا من قاعدة البيانات. */
    public ProductState() {
    }

    /**
     * كونستركتور مختصر لإنشاء حالة جديدة بالسعر الافتراضي وبدون تواريخ.
     * @param branchId رقم الفرع.
     * @param productId رقم المنتج.
     * @param currentPrice السعر الابتدائي (عادةً defaultPrice بتاع المنتج).
     */
    // @Ignore: بيقول لـ Room يتجاهل الكونستركتور ده ويستخدم الفاضي،
    // عشان ميطلعش تحذير "multiple good constructors" وقت البناء.
    @Ignore
    public ProductState(long branchId, long productId, int currentPrice) {
        this.branchId = branchId;
        this.productId = productId;
        this.currentPrice = currentPrice;
        // productionDate وexpiryDate بيفضلوا 0 (غير مسجّل) لحد ما المستخدم يدخلهم.
        this.productionDate = 0;
        this.expiryDate = 0;
    }
}
