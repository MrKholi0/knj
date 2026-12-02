// Branch.java
// الملف ده بيعمل إيه: جدول الفروع في قاعدة البيانات (كل فرع = محل بتلف عليه وتسجّل أسعاره).
// بيتكلم مع مين: مع BranchDao (اللي بيقرا ويكتب في الجدول ده)، ومع ProductState وPriceLog
// (اللي بيتربطوا بالفرع عن طريق branchId).
// أهم حاجة ممكن تتعدل فيه: لو حبيت تضيف بيانات للفرع (مثلاً عنوان أو رقم تليفون)،
// ضيف حقل public جديد هنا وزوّد رقم version في AppDatabase.

package com.savola.shelf.data;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * كيان (Entity) الفرع — صف واحد في جدول "branches".
 * <p>
 * الفرع هو أعلى مستوى في التسلسل الهرمي: فرع ← صنف ← نوع ← منتجات.
 * كل الأسعار وسجل الأسعار والتواريخ بتتسجل "لكل فرع"، يعني نفس المنتج
 * ممكن يبقى سعره مختلف في فرع المعادي عن فرع أكتوبر.
 * </p>
 */
@Entity(tableName = "branches")
public class Branch {

    /**
     * المعرّف الفريد للفرع، بيتولّد لوحده (autoGenerate) لما نضيف فرع جديد.
     * باقي الجداول بتشاور عليه عن طريق branchId.
     */
    @PrimaryKey(autoGenerate = true)
    public long id;

    /**
     * اسم الفرع اللي المستخدم بيشوفه، مثلاً "فرع المعادي".
     * ✏️ الفروع الافتراضية بتتضاف من PresetData.java — عدّل هناك مش هنا.
     */
    public String name;

    /**
     * سلسلة المتاجر اللي الفرع تابع ليها، مثلاً "كارفور" أو "خير زمان"
     * أو "تجزئة" (لو مش تابع لأي سلسلة).
     * القيمة لازم تكون واحدة من أسماء السلاسل في ChainData.CHAINS،
     * عشان كارت الفرع يعرف يجيب اللوجو الصح من ChainData.getLogoRes.
     * ✏️ السلاسل نفسها بتتعدل من ChainData.java — زوّد أو غيّر هناك.
     * ممكن تبقى null للفروع القديمة اللي اتسجلت قبل ما نضيف السلسلة،
     * والكود بيتعامل مع null على إنها "تجزئة" (شوف ChainData).
     */
    public String chain;

    /** كونستركتور فاضي: Room محتاجاه عشان يبني الكائن لما يقرا من قاعدة البيانات. */
    public Branch() {
    }

    /**
     * كونستركتور مختصر لإنشاء فرع جديد بالاسم بس.
     * @param name اسم الفرع.
     */
    // @Ignore: بيقول لـ Room يتجاهل الكونستركتور ده ويستخدم الفاضي،
    // عشان ميطلعش تحذير "multiple good constructors" وقت البناء.
    @Ignore
    public Branch(String name) {
        this(name, null);
    }

    /**
     * كونستركتور مختصر لإنشاء فرع جديد بالاسم والسلسلة.
     * @param name اسم الفرع.
     * @param chain سلسلة المتاجر (واحدة من ChainData.CHAINS)، أو null = "تجزئة".
     */
    // @Ignore: نفس السبب — Room بيستخدم الكونستركتور الفاضي بس.
    @Ignore
    public Branch(String name, String chain) {
        this.name = name;
        this.chain = chain;
    }
}
