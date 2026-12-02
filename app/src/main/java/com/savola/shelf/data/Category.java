// Category.java
// الملف ده بيعمل إيه: جدول الأصناف في قاعدة البيانات (زيت، سمنة، زبدة، مكرونة).
// بيتكلم مع مين: مع CategoryDao، ومع ProductType (الأنواع بتاعة الصنف)، ومع Product
// (المنتجات بتاعة الصنف).
// أهم حاجة ممكن تتعدل فيه: إضافة صنف جديد بتتم من PresetData.java مش من هنا،
// بس لو حبيت تضيف حقل جديد للصنف (مثلاً أيقونة) ضيفه هنا.

package com.savola.shelf.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * كيان (Entity) الصنف — صف واحد في جدول "categories".
 * <p>
 * الصنف هو المستوى التاني في التسلسل الهرمي: فرع ← صنف ← نوع ← منتجات.
 * عندنا 4 أصناف ثابتة: زيت (ليه أنواع)، سمنة، زبدة، مكرونة (من غير أنواع).
 * </p>
 */
@Entity(tableName = "categories")
public class Category {

    /**
     * المعرّف الفريد للصنف، بيتولّد لوحده (autoGenerate).
     * ✏️ في PresetData بنثبّت الأرقام دي عشان الكود يعتمد عليها:
     * 1 = زيت، 2 = سمنة، 3 = زبدة، 4 = مكرونة.
     */
    @PrimaryKey(autoGenerate = true)
    public long id;

    /**
     * اسم الصنف اللي المستخدم بيشوفه، مثلاً "زيت".
     */
    public String name;

    /**
     * هل الصنف ده ليه أنواع فرعية ولا لأ؟
     * true للزيت بس (ذرة / عباد / خليط)، وfalse لباقي الأصناف.
     * الشاشات بتقرا الحقل ده عشان تعرف: تفتح شاشة الأنواع ولا تفتح شبكة المنتجات على طول.
     */
    public boolean hasTypes;

    /**
     * ترتيب ظهور الصنف في القائمة (1 يظهر الأول، 2 التاني، وهكذا).
     * الاستعلام getAllOrdered بيرتّب بيه.
     */
    public int sortOrder;

    /** كونستركتور فاضي: Room محتاجاه عشان يبني الكائن لما يقرا من قاعدة البيانات. */
    public Category() {
    }

    /**
     * كونستركتور مختصر لإنشاء صنف جديد.
     * @param name اسم الصنف.
     * @param hasTypes هل ليه أنواع فرعية.
     * @param sortOrder ترتيب الظهور في القائمة.
     */
    // @Ignore: بيقول لـ Room يتجاهل الكونستركتور ده ويستخدم الفاضي،
    // عشان ميطلعش تحذير "multiple good constructors" وقت البناء.
    @Ignore
    public Category(String name, boolean hasTypes, int sortOrder) {
        this.name = name;
        this.hasTypes = hasTypes;
        this.sortOrder = sortOrder;
    }
}
