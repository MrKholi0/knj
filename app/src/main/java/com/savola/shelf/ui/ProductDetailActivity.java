/*
 * ProductDetailActivity.java
 * الملف ده بيعمل إيه: شاشة تفاصيل المنتج — كارت الرأس (صورة واسم وحجم
 * وشارة وسعر حالي)، كارت "سجّل سعر النهاردة" (أولاً — عشان تسجيل السعر
 * هو الوظيفة الأساسية)، كارت التواريخ (إنتاج + انتهاء بيتحسب تلقائياً
 * مع حالة الصلاحية)، وكارت سجل الأسعار (من الأحدث للأقدم مع
 * Badge زاد/نزل/ثابت).
 * ⚠️ شريط أسعار المنافسين اتشال من الشاشة دي حسب الطلب (نوفمبر 2026):
 * أسعار المنافسين بتتذاكر في شبكة المنتجات بس (تبديل شركة/منافسين)،
 * فمفيش كود منافسين هنا خالص.
 * بيتكلم مع مين: مع ProductDao و ProductStateDao و PriceLogDao، ومع
 * PhotoLoader و Fmt و ShelfLife و PriceLogAdapter.
 * أهم حاجة ممكن تتعدل فيه:
 * ✏️ مدة صلاحية المنتج: من Product.shelfLifeDays (بتتحدد في PresetData.java)،
 * والقيم الافتراضية لكل صنف في ShelfLife.java — تاريخ الانتهاء بيتحسب
 * تلقائياً: تاريخ الإنتاج + مدة الصلاحية، ومفيش إدخال يدوي للانتهاء.
 * قاعدة "سطر واحد لليوم": لو سجّلت سعر تاني في نفس اليوم، سطر اليوم
 * نفسه بيتحدّث (سعره ووقته) عن طريق PriceLogDao.update()، مش بيتضاف
 * سطر جديد. دالة dedupeByDay تحت موجودة كأمان إضافي للعرض لو كان فيه
 * سطور قديمة مكررة من قبل التحديث ده.
 */
package com.savola.shelf.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.Prefs;
import com.savola.shelf.data.PriceLog;
import com.savola.shelf.data.Product;
import com.savola.shelf.data.ProductState;
import com.savola.shelf.util.Fmt;
import com.savola.shelf.util.PhotoLoader;
import com.savola.shelf.util.ShelfLife;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * شاشة تفاصيل المنتج: الرأس والتواريخ وتسجيل السعر والسجل.
 */
public class ProductDetailActivity extends BaseActivity {

    /** رقم الفرع الحالي. */
    private long branchId;
    /** رقم المنتج الحالي. */
    private long productId;

    /** المنتج الحالي (بيتحمّل من قاعدة البيانات). */
    private Product product;
    /** حالة المنتج في الفرع الحالي (السعر والتواريخ) — ممكن تبقى null. */
    private ProductState state;
    /** سجل الأسعار بعد إزالة تكرار نفس اليوم (من الأحدث للأقدم). */
    private List<PriceLog> logs = new ArrayList<>();
    /** أحدث سجل (أول عنصر في logs) — ممكن يبقى null. */
    private PriceLog latest;

    /** Views بتاعة الشاشة. */
    private ImageView productImage;
    private TextView productName;
    private TextView productSize;
    private TextView badgeText;
    private TextView currentPriceText;
    private TextView productionDateText;
    private Button productionDateButton;
    private TextView expiryDateText;
    /** سطر مدة الصلاحية تحت تاريخ الانتهاء ("يُحسب تلقائياً: ... + 540 يوم"). */
    private TextView shelfLifeText;
    private TextView expiryStatusText;
    private EditText priceEdit;
    private TextView lastRecordText;

    /** Adapter سجل الأسعار. */
    private PriceLogAdapter historyAdapter;

    /**
     * بتتنده أول ما الشاشة تتفتح: بناخد رقم الفرع والمنتج من الـ Intent،
     * ونركّب كل الكروت والأزرار، ونحمّل البيانات (مع ملء حقل السعر).
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        branchId = getIntent().getLongExtra(EXTRA_BRANCH_ID, -1);
        productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, -1);
        if (branchId <= 0 || productId <= 0) {
            // من غير فرع ومنتج مفيش حاجة تتعرض.
            finish();
            return;
        }

        // زرار الرجوع (السهم) — بيقفل الشاشة ويرجع للشبكة (نفس الزرار
        // الموحّد في كل شاشات التنقل — شوف BaseActivity.setupBackButton).
        setupBackButton();

        // كارت الرأس.
        productImage = findViewById(R.id.productImage);
        productName = findViewById(R.id.productName);
        productSize = findViewById(R.id.productSize);
        badgeText = findViewById(R.id.badgeText);
        currentPriceText = findViewById(R.id.currentPriceText);

        // كارت التواريخ: زرار واحد بس (تاريخ الإنتاج) — تاريخ الانتهاء
        // بيتحسب تلقائياً من الإنتاج + مدة الصلاحية (مفيش إدخال يدوي للانتهاء).
        productionDateText = findViewById(R.id.productionDateText);
        productionDateButton = findViewById(R.id.productionDateButton);
        expiryDateText = findViewById(R.id.expiryDateText);
        shelfLifeText = findViewById(R.id.shelfLifeText);
        expiryStatusText = findViewById(R.id.expiryStatusText);
        productionDateButton.setOnClickListener(v -> showDatePicker());

        // كارت تسجيل سعر النهاردة.
        priceEdit = findViewById(R.id.priceEdit);
        lastRecordText = findViewById(R.id.lastRecordText);
        Button recordButton = findViewById(R.id.recordButton);
        recordButton.setOnClickListener(v -> onRecordClicked());

        // كارت سجل الأسعار.
        RecyclerView historyRecycler = findViewById(R.id.historyRecycler);
        historyRecycler.setLayoutManager(new LinearLayoutManager(this));
        historyAdapter = new PriceLogAdapter(new ArrayList<>());
        historyRecycler.setAdapter(historyAdapter);

        loadData(true);
    }

    // ملحوظة: مفيش onResume بيعيد التحميل هنا عمداً — بيانات الشاشة دي
    // مبتتغيرش غير من نفس الشاشة (تسجيل سعر أو تاريخ إنتاج)، وكل تغيير
    // منهم بيحدّث الشاشة فوراً بنفسه (loadData بعد الحفظ)، فإعادة التحميل
    // في onResume كانت استعلام قاعدة بيانات على الفاضي في كل رجوع للشاشة.

    /**
     * يحوّل نص رقمي مكتوب بأرقام عربية (١٢٣) أو إنجليزية (123) لرقم صحيح.
     * <p>
     * الكيبورد الرقمي ممكن يطلّع أرقام عربية حسب لغة الموبايل، و Integer.parseInt
     * مبيفهمش الأرقام دي، فبنحوّلها الأول لإنجليزي وبعدين نجرّب التحويل.
     * </p>
     * @param raw النص اللي المستخدم كتبه.
     * @return الرقم، أو -1 لو النص مش رقم صحيح.
     */
    private int parseArabicInt(String raw) {
        if (raw == null) {
            return -1;
        }
        StringBuilder converted = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '٠' && c <= '٩') {
                // أرقام عربية مشرقية: ٠١٢٣٤٥٦٧٨٩.
                converted.append((char) ('0' + (c - '٠')));
            } else if (c >= '۰' && c <= '۹') {
                // أرقام عربية ممتدة (فارسية/أردية): ۰۱۲۳۴۵۶۷۸۹.
                converted.append((char) ('0' + (c - '۰')));
            } else {
                converted.append(c);
            }
        }
        try {
            return Integer.parseInt(converted.toString().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * يحمّل كل بيانات الشاشة من قاعدة البيانات على Background Thread،
     * وبعدين يرسم الكروت على Main Thread.
     * @param prefillPrice هل نملى حقل السعر بآخر سعر (true أول مرة بس).
     */
    private void loadData(final boolean prefillPrice) {
        runBg(() -> {
            Product loadedProduct = db().productDao().getById(productId);
            ProductState loadedState = db().productStateDao().get(branchId, productId);
            List<PriceLog> rawLogs = db().priceLogDao().getForProduct(branchId, productId);
            // السجل جاي مرتب من الأحدث للأقدم أصلاً (من استعلام الـ DAO).
            List<PriceLog> dedupedLogs = dedupeByDay(rawLogs);

            final Product finalProduct = loadedProduct;
            final ProductState finalState = loadedState;
            final List<PriceLog> finalLogs = dedupedLogs;
            runOnUiThread(() -> {
                if (finalProduct == null) {
                    // المنتج اتمسح مثلاً: مفيش حاجة تتعرض.
                    finish();
                    return;
                }
                product = finalProduct;
                state = finalState;
                logs = finalLogs;
                latest = logs.isEmpty() ? null : logs.get(0);
                bindHeader();
                bindDates();
                bindRecord(prefillPrice);
                historyAdapter.setLogs(logs);
                // لو لسه مفيش أسعار مسجلة نعرض نص الحالة الفارغة بدل السجل الفاضي.
                showEmpty(findViewById(R.id.emptyHistoryText), findViewById(R.id.historyRecycler), logs.isEmpty());
            });
        });
    }

    /**
     * يخلي سجل الأسعار فيه سطر واحد بس لكل يوم (أحدث سطر في اليوم).
     * إعادة التسجيل في نفس اليوم دلوقتي بتحدّث سطر اليوم نفسه
     * (شوف onRecordClicked)، والدالة دي أمان إضافي للعرض لو كان فيه
     * سطور قديمة مكررة في نفس اليوم من قبل التحديث ده.
     * @param rawLogs السجل الخام من قاعدة البيانات (من الأحدث للأقدم).
     * @return السجل بعد إزالة تكرار نفس اليوم (لسه من الأحدث للأقدم).
     */
    private List<PriceLog> dedupeByDay(List<PriceLog> rawLogs) {
        List<PriceLog> deduped = new ArrayList<>();
        // بنحفظ بدايات الأيام اللي شوفناها: أول سطر في كل يوم هو الأحدث
        // (لأن القائمة مرتبة تنازلياً)، فبنحتفظ بيه وبنرمي باقي سطور اليوم.
        List<Long> seenDays = new ArrayList<>();
        for (PriceLog log : rawLogs) {
            long dayStart = Fmt.startOfDay(log.timestamp);
            if (seenDays.contains(dayStart)) {
                continue;
            }
            seenDays.add(dayStart);
            deduped.add(log);
        }
        return deduped;
    }

    /**
     * يرسم كارت الرأس: الصورة والاسم والحجم والشارة والسعر الحالي الكبير.
     * <p>
     * السعر الحالي من ProductState، ولو المنتج لسه متسعّرش في الفرع ده
     * بنعرض السعر الافتراضي بتاعه.
     * </p>
     */
    private void bindHeader() {
        PhotoLoader.loadProduct(productImage, product);
        productName.setText(product.name);
        productSize.setText(product.size);
        // الشارة: "منتجات الشركة" أو "المنافس" حسب نوع المنتج.
        badgeText.setText(product.isCompany ? R.string.company_badge : R.string.competitor_badge);
        int currentPrice = state != null ? state.currentPrice : product.defaultPrice;
        currentPriceText.setText(Fmt.formatPrice(this, currentPrice));
    }

    /**
     * يرسم كارت التواريخ: تاريخ الإنتاج، وتاريخ الانتهاء (المحسوب تلقائياً)،
     * وسطر مدة الصلاحية، وحالة الصلاحية (متبقي X يوم بالأخضر، أو منتهي
     * بالأحمر، أو ينتهي النهاردة، أو "غير مسجّل" لو التاريخ مش متسجل).
     * <p>
     * تاريخ الانتهاء = تاريخ الإنتاج + مدة صلاحية المنتج (ShelfLife.daysFor).
     * لو الحالة القديمة فيها إنتاج بس من غير انتهاء (بيانات قبل التحديث ده)،
     * بنحسب الانتهاء للعرض من الإنتاج على طول.
     * </p>
     */
    private void bindDates() {
        long productionDate = state != null ? state.productionDate : 0;
        long expiryDate = state != null ? state.expiryDate : 0;
        // إنتاج متسجل وانتهاء مش متسجل: احسب الانتهاء للعرض من مدة الصلاحية.
        if (productionDate > 0 && expiryDate <= 0 && product != null) {
            expiryDate = ShelfLife.expiryMillis(productionDate, ShelfLife.daysFor(product));
        }

        productionDateText.setText(productionDate > 0
                ? Fmt.formatDate(productionDate) : getString(R.string.not_set));
        expiryDateText.setText(expiryDate > 0
                ? Fmt.formatDate(expiryDate) : getString(R.string.not_set));
        // سطر مدة الصلاحية: بيوضّح للمستخدم إن الانتهاء محسوب تلقائياً.
        int shelfDays = product != null ? ShelfLife.daysFor(product) : 0;
        shelfLifeText.setText(getString(R.string.shelf_life_info, shelfDays));

        if (expiryDate <= 0) {
            // مفيش تاريخ انتهاء متسجل.
            expiryStatusText.setText(R.string.not_set);
            expiryStatusText.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
            expiryStatusText.setBackgroundResource(0);
            return;
        }
        int days = Fmt.daysUntil(expiryDate);
        if (days < 0) {
            expiryStatusText.setText(R.string.expired);
            expiryStatusText.setTextColor(ContextCompat.getColor(this, R.color.error_text));
            expiryStatusText.setBackgroundResource(R.drawable.bg_pill_red);
        } else if (days == 0) {
            expiryStatusText.setText(R.string.expires_today);
            expiryStatusText.setTextColor(ContextCompat.getColor(this, R.color.accent));
            expiryStatusText.setBackgroundResource(R.drawable.bg_pill_amber);
        } else {
            expiryStatusText.setText(getString(R.string.days_left, days));
            expiryStatusText.setTextColor(ContextCompat.getColor(this, R.color.success_text));
            expiryStatusText.setBackgroundResource(R.drawable.bg_pill_green);
        }
    }

    /**
     * يرسم كارت تسجيل السعر: سطر "آخر تسجيل" (لو فيه سجل)،
     * وملء حقل السعر بآخر سعر (أول تحميل بس).
     * @param prefillPrice هل نملى حقل السعر دلوقتي.
     */
    private void bindRecord(boolean prefillPrice) {
        if (prefillPrice) {
            int fillPrice;
            if (latest != null) {
                fillPrice = latest.price;
            } else if (state != null) {
                fillPrice = state.currentPrice;
            } else {
                fillPrice = product.defaultPrice;
            }
            priceEdit.setText(Fmt.formatNumber(fillPrice));
        }
        if (latest != null) {
            // "آخر تسجيل: أمس ٩:٣٠ م ▪ ١٢٥ ج.م" — التاريخ + الوقت والسعر.
            String dayTime = PriceLogAdapter.dayLabel(this, latest.timestamp)
                    + " " + Fmt.formatTime(latest.timestamp);
            lastRecordText.setText(getString(R.string.last_record,
                    dayTime, Fmt.formatPriceValue(latest.price)));
            lastRecordText.setVisibility(View.VISIBLE);
        } else {
            // لسه مفيش أي تسجيل للمنتج ده: نخفي السطر خالص.
            lastRecordText.setVisibility(View.GONE);
        }
    }

    /**
     * بيتنفذ لما المستخدم يدوس زرار "سجّل": بيقرا السعر من الحقل،
     * يتحقق منه (فاضي أو صفر أو سالب → رسالة خطأ)، وبعدين يحفظه:
     * يحدّث السعر الحالي في ProductState، ويسجّل سطر في سجل الأسعار،
     * وبعدين يحدّث الشاشة فوراً (السعر والسجل وآخر تسجيل).
     */
    private void onRecordClicked() {
        int price = parseArabicInt(priceEdit.getText().toString());
        if (price <= 0) {
            showToast(R.string.price_invalid);
            return;
        }
        runBg(() -> {
            // 1) نحدّث السعر الحالي في حالة المنتج (أو ننشئ الحالة لو مش موجودة).
            ProductState currentState = db().productStateDao().get(branchId, productId);
            if (currentState == null) {
                currentState = new ProductState(branchId, productId, price);
                db().productStateDao().insert(currentState);
            } else {
                currentState.currentPrice = price;
                db().productStateDao().update(currentState);
            }

            // 2) نسجّل السطر في سجل الأسعار بتاريخ النهاردة.
            long now = System.currentTimeMillis();
            long dayStart = Fmt.startOfDay(now);
            long dayEnd = dayStart + 24L * 60 * 60 * 1000;
            PriceLog todayLog = db().priceLogDao().getForDay(branchId, productId, dayStart, dayEnd);
            if (todayLog != null) {
                // فيه سطر للنهاردة أصلاً: نحدّث سعره ووقته بدل ما نكرره.
                // دي قاعدة "سطر واحد لليوم" من المواصفات.
                todayLog.price = price;
                todayLog.timestamp = now;
                db().priceLogDao().update(todayLog);
            } else {
                // مفيش سطر للنهاردة: سطر جديد عادي.
                db().priceLogDao().insert(new PriceLog(branchId, productId, price, now));
            }

            // 3) نحدّث الشاشة فوراً (من غير ملء حقل السعر من جديد).
            // والشبكة اللي ورانا هتعرف إن الأسعار اتغيّرت وتعيد التحميل
            // لما نرجع لها (علامة Prefs — شوف ProductGridActivity.onResume).
            Prefs.setPricesChanged(ProductDetailActivity.this, true);
            runOnUiThread(() -> {
                showToast(R.string.price_saved);
                loadData(false);
            });
        });
    }

    /**
     * يفتح DatePickerDialog لاختيار تاريخ الإنتاج.
     * تاريخ الانتهاء ملهوش Picker — بيتحسب تلقائياً لما نحفظ الإنتاج.
     */
    private void showDatePicker() {
        // التاريخ اللي يبدأ بيه الـ Picker: الإنتاج الحالي لو متسجل، وإلا النهاردة.
        Calendar initial = Calendar.getInstance();
        long current = state != null ? state.productionDate : 0;
        if (current > 0) {
            initial.setTimeInMillis(current);
        }
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    // نبني التاريخ المختار على أول اليوم (منتصف الليل).
                    Calendar picked = Calendar.getInstance();
                    picked.set(year, month, dayOfMonth, 0, 0, 0);
                    picked.set(Calendar.MILLISECOND, 0);
                    saveProductionDate(picked.getTimeInMillis());
                },
                initial.get(Calendar.YEAR),
                initial.get(Calendar.MONTH),
                initial.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    /**
     * يحفظ تاريخ الإنتاج في حالة المنتج في الفرع الحالي، ويحسب تاريخ
     * الانتهاء تلقائياً من مدة صلاحية المنتج ويحفظه معاه.
     * <p>
     * المعادلة: تاريخ الانتهاء = تاريخ الإنتاج + مدة الصلاحية (بالأيام)،
     * ومدة الصلاحية من ShelfLife.daysFor(product) — يعني من حقل
     * Product.shelfLifeDays، أو من القيمة الافتراضية بتاعة الصنف لو مفيش
     * مدة خاصة متسجلة للمنتج (شوف ShelfLife.java و PresetData.java).
     * </p>
     * @param dateMillis تاريخ الإنتاج المختار بالميللي ثانية.
     */
    private void saveProductionDate(long dateMillis) {
        if (product == null) {
            return;
        }
        // نحسب الانتهاء قبل ما ندخل الـ Background Thread (قراءة product آمنة هنا).
        final long expiryDate = ShelfLife.expiryMillis(dateMillis, ShelfLife.daysFor(product));
        runBg(() -> {
            ProductState currentState = db().productStateDao().get(branchId, productId);
            if (currentState == null) {
                // أول مرة يتسجل تاريخ للمنتج ده في الفرع: ننشئ الحالة
                // بالسعر الافتراضي وتاريخي الإنتاج والانتهاء المحسوب.
                currentState = new ProductState(branchId, productId, product.defaultPrice);
                currentState.productionDate = dateMillis;
                currentState.expiryDate = expiryDate;
                db().productStateDao().insert(currentState);
            } else {
                // الحالة موجودة: نحدّث الإنتاج والانتهاء المحسوب مع بعض.
                currentState.productionDate = dateMillis;
                currentState.expiryDate = expiryDate;
                db().productStateDao().update(currentState);
            }
            runOnUiThread(() -> loadData(false));
        });
    }
}
