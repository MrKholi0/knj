// BranchDao.java
// الملف ده بيعمل إيه: كل الاستعلامات على جدول الفروع (branches): قراءة وإضافة وتعديل وحذف.
// بيتكلم مع مين: مع AppDatabase (اللي بتوفره)، ومع كل الشاشات اللي بتعرض الفروع أو بتضيف فرع.
// أهم حاجة ممكن تتعدل فيه: لو حبيت ترتيب مختلف للفروع، غيّر الـ ORDER BY في getAll.

package com.savola.shelf.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * واجهة الوصول لبيانات الفروع (DAO).
 * <p>
 * الـ DAO هو الوسيط الوحيد بين الكود وقاعدة البيانات: مفيش كود برا الملف ده
 * بيكتب SQL للفروع. كل الدوال هنا بتتنادى من Background thread
 * (عن طريق AppDatabase.databaseWriteExecutor)، وممنوع تناديها من الـ Main thread.
 * </p>
 */
@Dao
public interface BranchDao {

    /**
     * يرجع كل الفروع مرتّبة بالاسم (أبجدياً).
     * @return قائمة الفروع، فاضية لو مفيش فروع.
     */
    @Query("SELECT * FROM branches ORDER BY name")
    List<Branch> getAll();

    /**
     * يرجع فرع واحد برقمه، أو null لو مش موجود.
     * @param id رقم الفرع.
     * @return الفرع أو null.
     */
    @Query("SELECT * FROM branches WHERE id = :id LIMIT 1")
    Branch getById(long id);

    /**
     * يضيف فرع جديد ويرجع رقمه الجديد (الـ id اللي اتولّد).
     * @param branch الفرع الجديد (الـ id بتاعه بيتجاهل، Room بيولّد واحد).
     * @return رقم الفرع الجديد.
     */
    @Insert
    long insert(Branch branch);

    /**
     * يحدّث فرع موجود (بيتحدّث بالـ id).
     * @param branch الفرع بعد التعديل.
     */
    @Update
    void update(Branch branch);

    /**
     * يمسح فرع من الجدول.
     * ملحوظة مهمة: حذف الفرع نفسه مش بيمسح حالات المنتجات وسجل الأسعار لوحده،
     * الشاشة اللي بتحذف لازم تنادي deleteForBranch في ProductStateDao وPriceLogDao
     * قبل أو بعد الحذف (ده بيحصل في SettingsActivity).
     * @param branch الفرع اللي هيتمسح.
     */
    @Delete
    void delete(Branch branch);

    /**
     * يعدّ الفروع الموجودة.
     * @return عدد الفروع. بتستخدم في الـ Seed عشان نعرف هل الفروع اتضافت قبل كده ولا لأ.
     */
    @Query("SELECT COUNT(*) FROM branches")
    int count();
}
