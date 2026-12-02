// ProductTypeDao.java
// الملف ده بيعمل إيه: كل الاستعلامات على جدول الأنواع (product_types) — ذرة / عباد / خليط.
// بيتكلم مع مين: مع AppDatabase، ومع PresetData (وقت الـ Seed)، ومع شاشة الأنواع.
// أهم حاجة ممكن تتعدل فيه: مفيش، الأنواع للزيت بس دلوقتي (شوف التعليق في PresetData
// لو حبيت تضيف أنواع لصنف تاني).

package com.savola.shelf.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

/**
 * واجهة الوصول لبيانات الأنواع (DAO).
 * <p>
 * الأنواع ثابتة وبتتضاف مرة واحدة في الـ Seed، فالـ DAO ده للقراءة
 * والإدخال الجماعي بس.
 * </p>
 */
@Dao
public interface ProductTypeDao {

    /**
     * يرجع أنواع صنف معيّن مرتّبة بترتيب الظهور (sortOrder).
     * @param categoryId رقم الصنف (1 = الزيت).
     * @return قائمة الأنواع، فاضية لو الصنف ملوش أنواع.
     */
    @Query("SELECT * FROM product_types WHERE categoryId = :categoryId ORDER BY sortOrder")
    List<ProductType> getByCategory(long categoryId);

    /**
     * يرجع نوع واحد برقمه، أو null لو مش موجود.
     * @param id رقم النوع.
     * @return النوع أو null.
     */
    @Query("SELECT * FROM product_types WHERE id = :id LIMIT 1")
    ProductType getById(long id);

    /**
     * يضيف قائمة أنواع مرة واحدة (بتستخدم في الـ Seed).
     * @param types قائمة الأنواع.
     */
    @Insert
    void insertAll(List<ProductType> types);

    /**
     * يعدّ الأنواع الموجودة.
     * @return عدد الأنواع. لو 0 يبقى لسه معملناش Seed للأنواع.
     */
    @Query("SELECT COUNT(*) FROM product_types")
    int count();
}
