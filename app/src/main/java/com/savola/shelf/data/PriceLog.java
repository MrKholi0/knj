// PriceLog.java
// الملف ده بيعمل إيه: جدول سجل الأسعار (كل مرة المستخدم يسجّل سعر، بنحفظ سطر هنا).
// بيتكلم مع مين: مع PriceLogDao، ومع Branch وProduct (عن طريق branchId وproductId).
// أهم حاجة ممكن تتعدل فيه: مفيش حاجة بتتعدل هنا، السجل بيتكتب تلقائي من شاشة التفاصيل.

package com.savola.shelf.data;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * كيان (Entity) سطر في سجل الأسعار — صف واحد في جدول "price_logs".
 * <p>
 * كل تسجيل سعر بيعمل سطر جديد هنا بتاريخه ووقته. السجل ده هو اللي
 * بيتعرض في كارت "سجل الأسعار" في شاشة التفاصيل، من الأحدث للأقدم،
 * وبيتحسب منه هل السعر زاد ولا نزل ولا ثابت.
 * <br>
 * قاعدة مهمة: لو المستخدم سجّل سعر تاني في نفس اليوم، مش بنعمل سطر جديد،
 * بنحدّث سطر اليوم (الـ DAO فيه استعلام getForDay عشان كده).
 * </p>
 */
@Entity(tableName = "price_logs")
public class PriceLog {

    /**
     * المعرّف الفريد لسطر السجل، بيتولّد لوحده (autoGenerate).
     */
    @PrimaryKey(autoGenerate = true)
    public long id;

    /** رقم الفرع اللي اتسجّل فيه السعر (من جدول branches). */
    public long branchId;

    /** رقم المنتج اللي اتسجّل سعره (من جدول products). */
    public long productId;

    /** السعر اللي اتسجّل بالجنيه. */
    public int price;

    /**
     * وقت التسجيل بالميللي ثانية (System.currentTimeMillis).
     * بنحفظ الوقت الكامل، وبعدين بنقارن بالتاريخ بس (عن طريق Fmt.startOfDay)
     * عشان نعرف هل السطر ده بتاع النهاردة ولا أمس ولا قبل كده.
     */
    public long timestamp;

    /** هل السطر ده سعر عرض (true) ولا سعر أساسي (false). */
    @ColumnInfo(defaultValue = "0")
    public boolean isOffer;

    /** لو سعر عرض: آخر يوم صلاحية للعرض (بداية اليوم بالميللي ثانية)، غير كده 0. */
    @ColumnInfo(defaultValue = "0")
    public long offerExpiry;

    /** كونستركتور فاضي: Room محتاجاه عشان يبني الكائن لما يقرا من قاعدة البيانات. */
    public PriceLog() {
    }

    /**
     * كونستركتور مختصر لإنشاء سطر سجل جديد.
     * @param branchId رقم الفرع.
     * @param productId رقم المنتج.
     * @param price السعر المسجّل.
     * @param timestamp وقت التسجيل بالميللي ثانية.
     */
    // @Ignore: بيقول لـ Room يتجاهل الكونستركتور ده ويستخدم الفاضي،
    // عشان ميطلعش تحذير "multiple good constructors" وقت البناء.
    @Ignore
    public PriceLog(long branchId, long productId, int price, long timestamp) {
        this.branchId = branchId;
        this.productId = productId;
        this.price = price;
        this.timestamp = timestamp;
    }
}
