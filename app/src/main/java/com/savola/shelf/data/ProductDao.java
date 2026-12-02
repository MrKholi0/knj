// ProductDao.java
// الملف ده بيعمل إيه: كل الاستعلامات على جدول المنتجات (products).
// بيتكلم مع مين: مع AppDatabase، ومع PresetData (وقت الـ Seed)، ومع شبكة المنتجات
// وشاشة التفاصيل والبحث العام وشريط المنافسين.
// أهم حاجة ممكن تتعدل فيه: لو حبيت ترتيب مختلف للمنتجات في الشبكة، غيّر الـ ORDER BY.

package com.savola.shelf.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

/**
 * واجهة الوصول لبيانات المنتجات (DAO).
 * <p>
 * المنتجات ثابتة وبتتضاف مرة واحدة في الـ Seed، فالـ DAO ده للقراءة
 * والإدخال الجماعي بس. السعر المتغير مش هنا — السعر في ProductState.
 * </p>
 */
@Dao
public interface ProductDao {

    /**
     * يرجع منتجات صنف ونوع معيّنين (دي اللي بتتعرض في شبكة المنتجات).
     * @param categoryId رقم الصنف.
     * @param typeId رقم النوع (0 = من غير نوع).
     * @return المنتجات مرتّبة بترتيب الظهور.
     */
    @Query("SELECT * FROM products WHERE categoryId = :categoryId AND typeId = :typeId ORDER BY sortOrder")
    List<Product> getByCategoryAndType(long categoryId, long typeId);

    /**
     * يرجع كل منتجات صنف معيّن (بكل أنواعه).
     * بتستخدم في البحث العام عشان ندوّر في كل المنتجات مرة واحدة.
     * @param categoryId رقم الصنف.
     * @return المنتجات مرتّبة بترتيب الظهور.
     */
    @Query("SELECT * FROM products WHERE categoryId = :categoryId ORDER BY sortOrder")
    List<Product> getByCategory(long categoryId);

    /**
     * يرجع منتج واحد برقمه، أو null لو مش موجود.
     * @param id رقم المنتج.
     * @return المنتج أو null.
     */
    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    Product getById(long id);

    /**
     * يرجع كل المنتجات في قاعدة البيانات.
     * بتستخدم في البحث العام وفي الـ Seed (لإنشاء حالات المنتجات لكل فرع).
     * @return كل المنتجات.
     */
    @Query("SELECT * FROM products ORDER BY sortOrder")
    List<Product> getAll();

    /**
     * يرجع منتجات المنافسين اللي ليهم نفس الصنف والنوع والحجم بالظبط.
     * ده استعلام شريط "أسعار المنافسين" في شاشة التفاصيل:
     * المنافس بيظهر بس لو عنده منتج بنفس الحجم (مثلاً 1 لتر) لنفس النوع.
     * @param catId رقم الصنف.
     * @param typeId رقم النوع.
     * @param size الحجم بالظبط، مثلاً "1 لتر".
     * @return منتجات المنافسين المطابقة، فاضية لو مفيش منافس بنفس الحجم.
     */
    @Query("SELECT * FROM products WHERE categoryId = :catId AND typeId = :typeId AND size = :size AND isCompany = 0 ORDER BY sortOrder")
    List<Product> getCompetitors(long catId, long typeId, String size);

    /**
     * يضيف قائمة منتجات مرة واحدة (بتستخدم في الـ Seed).
     * @param products قائمة المنتجات.
     */
    @Insert
    void insertAll(List<Product> products);

    /**
     * يضيف قائمة منتجات ويتجاهل اللي موجود أصلاً بنفس الـ id.
     * <p>
     * بتستخدم في تحديث الكتالوج (seedProductsAndStates): بندخل القائمة
     * كلها، فالمنتجات الجديدة بتتضاف، والقديمة بتتعدّى من غير ما تتمسح
     * أو تتغيّر أسعارها. من غيرها، إدخال منتج موجود كان هيوقّع التطبيق
     * بخطأ تعارض في المفتاح الأساسي.
     * </p>
     * @param products قائمة المنتجات.
     */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAllIgnore(List<Product> products);

    /**
     * يعدّ المنتجات الموجودة.
     * @return عدد المنتجات. لو 0 يبقى لسه معملناش Seed للمنتجات.
     */
    @Query("SELECT COUNT(*) FROM products")
    int count();
}
