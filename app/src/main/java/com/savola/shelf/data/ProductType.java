// ProductType.java
// الملف ده بيعمل إيه: جدول أنواع المنتجات في قاعدة البيانات (ذرة، عباد، خليط — للزيت بس).
// بيتكلم مع مين: مع ProductTypeDao، ومع Category (النوع تابع لصنف عن طريق categoryId)،
// ومع Product (المنتج تابع لنوع عن طريق typeId).
// أهم حاجة ممكن تتعدل فيه: إضافة نوع جديد بتتم من PresetData.java مش من هنا.
// ✏️ لو حبيت تضيف أنواع لصنف تاني غير الزيت: ضيف صفوف في PresetData لنفس الصنف
// وخلّي hasTypes=true للصنف ده في نفس الملف، وباقي الكود هيشتغل لوحده.

package com.savola.shelf.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * كيان (Entity) النوع — صف واحد في جدول "product_types".
 * <p>
 * النوع هو المستوى التالت في التسلسل الهرمي، وموجود للزيت بس دلوقتي:
 * ذرة، عباد، خليط. أي صنف تاني (سمنة / زبدة / مكرونة) ملوش أنواع،
 * ومنتجاته بتاخد typeId = 0 (يعني "من غير نوع").
 * </p>
 */
@Entity(tableName = "product_types")
public class ProductType {

    /**
     * المعرّف الفريد للنوع، بيتولّد لوحده (autoGenerate).
     * ✏️ في PresetData بنثبّت الأرقام دي: 1 = ذرة، 2 = عباد، 3 = خليط.
     */
    @PrimaryKey(autoGenerate = true)
    public long id;

    /**
     * رقم الصنف اللي النوع ده تابع ليه (من جدول categories).
     * كل الأنواع الحالية categoryId بتاعها = 1 (الزيت).
     */
    public long categoryId;

    /**
     * اسم النوع اللي المستخدم بيشوفه، مثلاً "ذرة" (وبيتعرض "زيت ذرة" في الواجهة).
     */
    public String name;

    /**
     * ترتيب ظهور النوع في القائمة (1 يظهر الأول، 2 التاني، وهكذا).
     */
    public int sortOrder;

    /** كونستركتور فاضي: Room محتاجاه عشان يبني الكائن لما يقرا من قاعدة البيانات. */
    public ProductType() {
    }

    /**
     * كونستركتور مختصر لإنشاء نوع جديد.
     * @param categoryId رقم الصنف التابع ليه النوع.
     * @param name اسم النوع.
     * @param sortOrder ترتيب الظهور في القائمة.
     */
    // @Ignore: بيقول لـ Room يتجاهل الكونستركتور ده ويستخدم الفاضي،
    // عشان ميطلعش تحذير "multiple good constructors" وقت البناء.
    @Ignore
    public ProductType(long categoryId, String name, int sortOrder) {
        this.categoryId = categoryId;
        this.name = name;
        this.sortOrder = sortOrder;
    }
}
