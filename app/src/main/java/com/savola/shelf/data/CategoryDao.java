// CategoryDao.java
// الملف ده بيعمل إيه: كل الاستعلامات على جدول الأصناف (categories).
// بيتكلم مع مين: مع AppDatabase، ومع PresetData (وقت الـ Seed)، ومع شاشة الأصناف.
// أهم حاجة ممكن تتعدل فيه: ترتيب الأصناف بيتحدد من sortOrder في PresetData مش من هنا.

package com.savola.shelf.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * واجهة الوصول لبيانات الأصناف (DAO).
 * <p>
 * الأصناف ثابتة (زيت / سمنة / زبدة / مكرونة) وبتتضاف مرة واحدة في الـ Seed،
 * فالـ DAO ده للقراءة والإدخال الجماعي بس، ومفيش تعديل أو حذف من الواجهة.
 * </p>
 */
@Dao
public interface CategoryDao {

    /**
     * يرجع كل الأصناف مرتّبة بترتيب الظهور (sortOrder).
     * @return قائمة الأصناف.
     */
    @Query("SELECT * FROM categories ORDER BY sortOrder")
    List<Category> getAllOrdered();

    /**
     * يرجع صنف واحد برقمه، أو null لو مش موجود.
     * @param id رقم الصنف.
     * @return الصنف أو null.
     */
    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    Category getById(long id);

    /**
     * يضيف قائمة أصناف مرة واحدة (بتستخدم في الـ Seed).
     * @param categories قائمة الأصناف.
     */
    @Insert
    void insertAll(List<Category> categories);

    /**
     * يعدّ الأصناف الموجودة.
     * @return عدد الأصناف. لو 0 يبقى لسه معملناش Seed للأصناف.
     */
    @Query("SELECT COUNT(*) FROM categories")
    int count();
}
