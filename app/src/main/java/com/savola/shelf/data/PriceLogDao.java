// PriceLogDao.java
// الملف ده بيعمل إيه: كل الاستعلامات على جدول سجل الأسعار (price_logs).
// بيتكلم مع مين: مع AppDatabase، ومع شاشة التفاصيل (عرض السجل وتسجيل سعر جديد).
// أهم حاجة ممكن تتعدل فيه: مفيش، بس خد بالك من قاعدة "سطر واحد لليوم":
// لو سجّلت سعر تاني في نفس اليوم بنحدّث سطر اليوم مش بنضيف سطر جديد.

package com.savola.shelf.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

/**
 * واجهة الوصول لبيانات سجل الأسعار (DAO).
 * <p>
 * السجل بيتكتب لما المستخدم يسجّل سعر، وبيتقرا لما نعرض كارت
 * "سجل الأسعار" في شاشة التفاصيل (من الأحدث للأقدم).
 * </p>
 */
@Dao
public interface PriceLogDao {

    /**
     * يرجع سجل أسعار منتج معيّن في فرع معيّن، من الأحدث للأقدم.
     * @param branchId رقم الفرع.
     * @param productId رقم المنتج.
     * @return السجل مرتّب بالتاريخ تنازلياً (الأحدث الأول).
     */
    @Query("SELECT * FROM price_logs WHERE branchId = :branchId AND productId = :productId ORDER BY timestamp DESC")
    List<PriceLog> getForProduct(long branchId, long productId);

    /**
     * يرجع أحدث تسجيل سعر لمنتج معيّن في فرع معيّن، أو null لو مفيش.
     * بتستخدم لعرض سطر "آخر تسجيل: ..." تحت حقل السعر.
     * @param branchId رقم الفرع.
     * @param productId رقم المنتج.
     * @return أحدث سطر أو null.
     */
    @Query("SELECT * FROM price_logs WHERE branchId = :branchId AND productId = :productId ORDER BY timestamp DESC LIMIT 1")
    PriceLog getLatest(long branchId, long productId);

    /**
     * يرجع سطر السجل بتاع يوم معيّن (لو موجود)، أو null.
     * دي اللي بتنفذ قاعدة "سطر واحد لليوم": قبل ما نسجّل سعر جديد،
     * بندوّر هل فيه سطر في نفس اليوم؟ لو فيه بنحدّثه، لو مفيش بنضيف سطر جديد.
     * @param branchId رقم الفرع.
     * @param productId رقم المنتج.
     * @param dayStart بداية اليوم بالميللي ثانية (من Fmt.startOfDay).
     * @param dayEnd نهاية اليوم بالميللي ثانية (بداية اليوم اللي بعده).
     * @return سطر اليوم أو null.
     */
    @Query("SELECT * FROM price_logs WHERE branchId = :branchId AND productId = :productId AND isOffer = :isOffer AND timestamp >= :dayStart AND timestamp < :dayEnd ORDER BY timestamp DESC LIMIT 1")
    PriceLog getForDay(long branchId, long productId, boolean isOffer, long dayStart, long dayEnd);

    /**
     * يرجع أحدث تسجيل سعر في فرع معيّن (أي منتج)، أو null لو مفيش.
     * بتستخدم لعرض سطر "آخر تحديث ..." في شبكة المنتجات.
     * @param branchId رقم الفرع.
     * @return أحدث سطر في الفرع أو null.
     */
    @Query("SELECT * FROM price_logs WHERE branchId = :branchId ORDER BY timestamp DESC LIMIT 1")
    PriceLog getLatestForBranch(long branchId);

    /**
     * يضيف سطر جديد في السجل.
     * @param log السطر الجديد.
     */
    @Insert
    void insert(PriceLog log);

    /**
     * يحدّث سطر موجود في السجل (سعره ووقته).
     * بتتنادى لما المستخدم يسجّل سعر تاني في نفس اليوم، عشان نحدّث
     * سطر اليوم بدل ما نكرره — دي قاعدة "سطر واحد لليوم".
     * @param log السطر بعد تعديل سعره ووقته (بنفس الـ id).
     */
    @Update
    void update(PriceLog log);

    /**
     * يمسح كل سجل الأسعار بتاع فرع معيّن.
     * بتتنادى لما المستخدم يحذف فرع، عشان ميفضلش وراه بيانات يتيمة.
     * @param branchId رقم الفرع اللي هيتمسح.
     */
    @Query("DELETE FROM price_logs WHERE branchId = :branchId")
    void deleteForBranch(long branchId);
}
