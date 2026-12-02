// ProductStateDao.java
// الملف ده بيعمل إيه: كل الاستعلامات على جدول حالات المنتجات في الفروع (product_states).
// بيتكلم مع مين: مع AppDatabase، ومع شاشة التفاصيل (قراءة وتحديث السعر والتواريخ)،
// ومع ExpiryWorker (البحث عن المنتجات اللي قربت تنتهي).
// أهم حاجة ممكن تتعدل فيه: مدة تنبيه الصلاحية مش هنا — دي في ExpiryWorker.EXPIRY_WARNING_DAYS.

package com.savola.shelf.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * واجهة الوصول لبيانات حالات المنتجات (DAO).
 * <p>
 * دي أهم DAO في التطبيق، لأنها بتتعامل مع السعر الحالي والتواريخ
 * اللي بتتغير من فرع لفرع. الإدخال هنا بـ REPLACE: لو الحالة موجودة
 * أصلاً (نفس الفرع + نفس المنتج) بتتحدّث بدل ما تتكرر.
 * </p>
 */
@Dao
public interface ProductStateDao {

    /**
     * يرجع حالة منتج معيّن في فرع معيّن، أو null لو لسه متعملتش.
     * @param branchId رقم الفرع.
     * @param productId رقم المنتج.
     * @return الحالة أو null.
     */
    @Query("SELECT * FROM product_states WHERE branchId = :branchId AND productId = :productId LIMIT 1")
    ProductState get(long branchId, long productId);

    /**
     * يرجع كل حالات المنتجات في فرع معيّن.
     * @param branchId رقم الفرع.
     * @return قائمة الحالات في الفرع.
     */
    @Query("SELECT * FROM product_states WHERE branchId = :branchId")
    List<ProductState> getForBranch(long branchId);

    /**
     * يرجع الحالات اللي تاريخ انتهائها واقع في الفترة المطلوبة.
     * ده استعلام إشعار الصلاحية: الـ Worker بيناديه بالفترة
     * من النهاردة لحد النهاردة + 7 أيام.
     * ملحوظة: الحالات اللي expiryDate بتاعها 0 (غير مسجّل) مش هتطلع،
     * لأن 0 أصغر من from، ودي مقصودة.
     * @param from بداية الفترة بالميللي ثانية (عادةً دلوقتي).
     * @param to نهاية الفترة بالميللي ثانية (عادةً دلوقتي + 7 أيام).
     * @return الحالات اللي هتنتهي في الفترة دي.
     */
    @Query("SELECT * FROM product_states WHERE expiryDate >= :from AND expiryDate <= :to")
    List<ProductState> getExpiring(long from, long to);

    /**
     * يضيف حالة جديدة، ولو الحالة موجودة أصلاً (نفس الفرع + نفس المنتج)
     * بيستبدلها بالجديدة (REPLACE) بدل ما يعمل خطأ تكرار.
     * @param state الحالة.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ProductState state);

    /**
     * يحدّث حالة موجودة (السعر أو التواريخ).
     * @param state الحالة بعد التعديل.
     */
    @Update
    void update(ProductState state);

    /**
     * يمسح كل حالات المنتجات بتاعة فرع معيّن.
     * بتتنادى لما المستخدم يحذف فرع، عشان ميفضلش وراه بيانات يتيمة.
     * @param branchId رقم الفرع اللي هيتمسح.
     */
    @Query("DELETE FROM product_states WHERE branchId = :branchId")
    void deleteForBranch(long branchId);
}
