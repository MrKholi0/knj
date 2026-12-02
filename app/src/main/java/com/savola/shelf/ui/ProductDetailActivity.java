/*
 * ProductDetailActivity.java
 * الملف ده بيعمل إيه: شاشة تفاصيل المنتج — كارت الرأس (صورة واسم وحجم
 * وشارة وسعر فعّال)، كارت "سجّل سعر النهاردة" (اختيار نوع السعر: أساسي / عرض
 * مع تاريخ انتهاء للعرض)، كارت التواريخ (إنتاج + انتهاء بيتحسب تلقائياً
 * مع حالة الصلاحية)، كارت ملاحظات المنتج، وكارت سجل الأسعار.
 * أنواع الأسعار: السعر الأساسي بيفضل لحد ما يتغير يدوياً، وسعر العرض ليه
 * تاريخ انتهاء؛ بعد التاريخ ده السعر الفعّال بيرجع للأساسي لوحده
 * (حساب وقت العرض بتاريخ الموبايل — شوف Pricing.java، مفيش Timer).
 * الملاحظات: محفوظة لكل منتج في كل فرع (عمود notes في product_states)،
 * وبتتحدّث بأوامر مستقلة فمبتتمسحش لما السعر أو التواريخ يتعدلوا.
 * مدة الصلاحية: من ShelfLife.java (بالشهور حسب الصنف/الشركة).
 * قاعدة "سطر واحد لليوم لكل نوع سعر": لو سجّلت نفس النوع تاني في نفس اليوم،
 * سطر اليوم بيتحدّث بدل ما يتضاف سطر جديد.
 */
package com.savola.shelf.ui;

import android.app.DatePickerDialog;
import android.graphics.Typeface;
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
import com.savola.shelf.util.Pricing;
import com.savola.shelf.util.ShelfLife;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ProductDetailActivity extends BaseActivity {

    private long branchId;
    private long productId;

    private Product product;
    private ProductState state;
    private List<PriceLog> logs = new ArrayList<>();
    private PriceLog latest;

    /** أول يوم اتحسب عليه العرض الحالي — لو اليوم اتغير والشاشة مفتوحة نعيد التحميل. */
    private long loadedDay = 0;

    /** نوع السعر المختار في الفورم: true = سعر عرض. */
    private boolean offerMode = false;
    /** تاريخ انتهاء العرض المختار (بداية اليوم)، 0 = لسه ما اتحددش. */
    private long pickedOfferExpiry = 0;

    /** آخر نص ملاحظات اتحفظ فعلاً (بيتقارن بيه عشان الحفظ التلقائي). */
    private String savedNotes = "";
    private boolean notesLoaded = false;

    private ImageView productImage;
    private TextView productName;
    private TextView productSize;
    private TextView badgeText;
    private TextView currentPriceText;
    private TextView priceInfoText;
    private TextView productionDateText;
    private Button productionDateButton;
    private TextView expiryDateText;
    private TextView shelfLifeText;
    private TextView expiryStatusText;
    private EditText priceEdit;
    private TextView lastRecordText;
    private TextView typeBase;
    private TextView typeOffer;
    private View offerExpiryRow;
    private TextView offerExpiryText;
    private EditText notesEdit;

    private PriceLogAdapter historyAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        branchId = getIntent().getLongExtra(EXTRA_BRANCH_ID, -1);
        productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, -1);
        if (branchId <= 0 || productId <= 0) {
            finish();
            return;
        }

        setupBackButton();

        productImage = findViewById(R.id.productImage);
        productName = findViewById(R.id.productName);
        productSize = findViewById(R.id.productSize);
        badgeText = findViewById(R.id.badgeText);
        currentPriceText = findViewById(R.id.currentPriceText);
        priceInfoText = findViewById(R.id.priceInfoText);

        productionDateText = findViewById(R.id.productionDateText);
        productionDateButton = findViewById(R.id.productionDateButton);
        expiryDateText = findViewById(R.id.expiryDateText);
        shelfLifeText = findViewById(R.id.shelfLifeText);
        expiryStatusText = findViewById(R.id.expiryStatusText);
        productionDateButton.setOnClickListener(v -> showDatePicker());

        priceEdit = findViewById(R.id.priceEdit);
        lastRecordText = findViewById(R.id.lastRecordText);
        typeBase = findViewById(R.id.typeBase);
        typeOffer = findViewById(R.id.typeOffer);
        offerExpiryRow = findViewById(R.id.offerExpiryRow);
        offerExpiryText = findViewById(R.id.offerExpiryText);
        typeBase.setOnClickListener(v -> setOfferMode(false, true));
        typeOffer.setOnClickListener(v -> setOfferMode(true, true));
        findViewById(R.id.offerExpiryButton).setOnClickListener(v -> showOfferDatePicker());
        Button recordButton = findViewById(R.id.recordButton);
        recordButton.setOnClickListener(v -> onRecordClicked());

        notesEdit = findViewById(R.id.notesEdit);
        findViewById(R.id.notesSaveButton).setOnClickListener(v -> saveNotes(true));
        findViewById(R.id.notesDeleteButton).setOnClickListener(v -> {
            notesEdit.setText("");
            saveNotes(true);
        });

        RecyclerView historyRecycler = findViewById(R.id.historyRecycler);
        historyRecycler.setLayoutManager(new LinearLayoutManager(this));
        historyAdapter = new PriceLogAdapter(new ArrayList<>());
        historyRecycler.setAdapter(historyAdapter);

        loadData(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // لو الشاشة كانت في الخلفية واليوم اتغير، نعيد حساب العرض/الصلاحية.
        if (product != null && loadedDay != 0
                && Fmt.startOfDay(System.currentTimeMillis()) != loadedDay) {
            loadData(false);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // حفظ تلقائي للملاحظات عند الخروج من الصفحة (من غير Toast).
        saveNotes(false);
    }

    /** يحوّل الأرقام العربية/الفارسية لإنجليزي ويقرا رقم صحيح، أو -1 لو غلط. */
    private int parseArabicInt(String raw) {
        if (raw == null) {
            return -1;
        }
        StringBuilder converted = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (c >= '\u0660' && c <= '\u0669') {
                converted.append((char) ('0' + (c - '\u0660')));
            } else if (c >= '\u06F0' && c <= '\u06F9') {
                converted.append((char) ('0' + (c - '\u06F0')));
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

    private void loadData(final boolean firstLoad) {
        runBg(() -> {
            Product loadedProduct = db().productDao().getById(productId);
            ProductState loadedState = db().productStateDao().get(branchId, productId);
            List<PriceLog> rawLogs = db().priceLogDao().getForProduct(branchId, productId);
            List<PriceLog> dedupedLogs = dedupeByDay(rawLogs);

            final Product finalProduct = loadedProduct;
            final ProductState finalState = loadedState;
            final List<PriceLog> finalLogs = dedupedLogs;
            runOnUiThread(() -> {
                if (finalProduct == null) {
                    finish();
                    return;
                }
                product = finalProduct;
                state = finalState;
                logs = finalLogs;
                latest = logs.isEmpty() ? null : logs.get(0);
                loadedDay = Fmt.startOfDay(System.currentTimeMillis());
                if (!notesLoaded) {
                    // الملاحظات بتتحمّل مرة واحدة بس، عشان إعادة التحميل بعد حفظ سعر
                    // متمسحش اللي المستخدم بيكتبه.
                    savedNotes = state != null && state.notes != null ? state.notes : "";
                    notesEdit.setText(savedNotes);
                    notesLoaded = true;
                }
                bindHeader();
                bindDates();
                bindRecord(firstLoad);
                historyAdapter.setLogs(logs);
                showEmpty(findViewById(R.id.emptyHistoryText), findViewById(R.id.historyRecycler), logs.isEmpty());
            });
        });
    }

    /** سطر واحد لكل يوم ولكل نوع سعر (أساسي / عرض) — الأحدث هو اللي بيفضل. */
    private List<PriceLog> dedupeByDay(List<PriceLog> rawLogs) {
        List<PriceLog> deduped = new ArrayList<>();
        List<String> seen = new ArrayList<>();
        for (PriceLog log : rawLogs) {
            String key = Fmt.startOfDay(log.timestamp) + (log.isOffer ? "o" : "b");
            if (seen.contains(key)) {
                continue;
            }
            seen.add(key);
            deduped.add(log);
        }
        return deduped;
    }

    private void bindHeader() {
        PhotoLoader.loadProduct(productImage, product);
        productName.setText(product.name);
        productSize.setText(product.size);
        badgeText.setText(product.isCompany ? R.string.company_badge : R.string.competitor_badge);

        // السعر الفعّال بتاريخ الموبايل دلوقتي: لو العرض خلص بيرجع للأساسي لوحده.
        int effective = Pricing.effectivePrice(state, product.defaultPrice);
        currentPriceText.setText(Fmt.formatPrice(this, effective));

        if (Pricing.isOfferActive(state)) {
            priceInfoText.setText(getString(R.string.offer_active_info,
                    Fmt.formatDate(state.offerExpiry),
                    Fmt.formatPrice(this, state.currentPrice)));
            priceInfoText.setVisibility(View.VISIBLE);
        } else if (state != null && state.offerPrice > 0 && state.offerExpiry > 0) {
            priceInfoText.setText(getString(R.string.offer_ended_info,
                    Fmt.formatDate(state.offerExpiry)));
            priceInfoText.setVisibility(View.VISIBLE);
        } else {
            priceInfoText.setVisibility(View.GONE);
        }
    }

    private void bindDates() {
        long productionDate = state != null ? state.productionDate : 0;
        // الانتهاء بيتحسب دايماً من تاريخ الإنتاج ومدة صلاحية المنتج الحالية.
        long expiryDate = ShelfLife.expiryMillis(productionDate, product);

        productionDateText.setText(productionDate > 0
                ? Fmt.formatDate(productionDate) : getString(R.string.not_set));
        expiryDateText.setText(expiryDate > 0
                ? Fmt.formatDate(expiryDate) : getString(R.string.not_set));
        shelfLifeText.setText(getString(R.string.shelf_life_info,
                ShelfLife.describeMonths(ShelfLife.monthsFor(product))));

        if (expiryDate <= 0) {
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

    private void bindRecord(boolean prefill) {
        if (prefill) {
            setOfferMode(offerMode, true);
        }
        if (latest != null) {
            String dayTime = PriceLogAdapter.dayLabel(this, latest.timestamp)
                    + " " + Fmt.formatTime(latest.timestamp);
            String text = getString(R.string.last_record,
                    dayTime, Fmt.formatPriceValue(latest.price));
            if (latest.isOffer) {
                text += " (" + getString(R.string.price_type_offer) + ")";
            }
            lastRecordText.setText(text);
            lastRecordText.setVisibility(View.VISIBLE);
        } else {
            lastRecordText.setVisibility(View.GONE);
        }
    }

    /** يبدّل نوع السعر في الفورم، ولو prefill يملا السعر (والتاريخ للعرض) من المحفوظ. */
    private void setOfferMode(boolean offer, boolean prefill) {
        offerMode = offer;
        styleTypeOption(typeBase, !offer);
        styleTypeOption(typeOffer, offer);
        offerExpiryRow.setVisibility(offer ? View.VISIBLE : View.GONE);
        if (prefill && product != null) {
            if (offer) {
                int offerPrice = state != null ? state.offerPrice : 0;
                priceEdit.setText(offerPrice > 0 ? Fmt.formatNumber(offerPrice) : "");
                long today = Fmt.startOfDay(System.currentTimeMillis());
                pickedOfferExpiry = (state != null && state.offerExpiry >= today) ? state.offerExpiry : 0;
            } else {
                int base = state != null ? state.currentPrice : product.defaultPrice;
                priceEdit.setText(Fmt.formatNumber(base));
            }
        }
        offerExpiryText.setText(pickedOfferExpiry > 0
                ? Fmt.formatDate(pickedOfferExpiry) : getString(R.string.not_set));
    }

    private void styleTypeOption(TextView option, boolean selected) {
        option.setBackgroundResource(selected ? R.drawable.bg_segmented_selected : 0);
        option.setTextColor(ContextCompat.getColor(this,
                selected ? R.color.white : R.color.on_surface_variant));
        option.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
    }

    private void onRecordClicked() {
        final int price = parseArabicInt(priceEdit.getText().toString());
        if (price <= 0) {
            showToast(R.string.price_invalid);
            return;
        }
        final boolean offer = offerMode;
        final long offerExpiry = pickedOfferExpiry;
        if (offer) {
            if (offerExpiry <= 0) {
                showToast(R.string.offer_expiry_required);
                return;
            }
            if (offerExpiry < Fmt.startOfDay(System.currentTimeMillis())) {
                showToast(R.string.offer_expiry_past);
                return;
            }
        }
        runBg(() -> {
            // لو مفيش صف حالة للمنتج في الفرع نعمله الأول، وبعدها كل التعديلات
            // بأوامر مستقلة (مبتلمسش الملاحظات ولا الحقول التانية).
            if (db().productStateDao().get(branchId, productId) == null) {
                Product p = db().productDao().getById(productId);
                int def = p != null ? p.defaultPrice : price;
                db().productStateDao().insert(new ProductState(branchId, productId, def));
            }
            if (offer) {
                db().productStateDao().updateOffer(branchId, productId, price, offerExpiry);
            } else {
                db().productStateDao().updateBasePrice(branchId, productId, price);
            }

            long now = System.currentTimeMillis();
            long dayStart = Fmt.startOfDay(now);
            long dayEnd = dayStart + 24L * 60 * 60 * 1000;
            PriceLog todayLog = db().priceLogDao().getForDay(branchId, productId, offer, dayStart, dayEnd);
            if (todayLog != null) {
                todayLog.price = price;
                todayLog.timestamp = now;
                todayLog.offerExpiry = offer ? offerExpiry : 0;
                db().priceLogDao().update(todayLog);
            } else {
                PriceLog log = new PriceLog(branchId, productId, price, now);
                log.isOffer = offer;
                log.offerExpiry = offer ? offerExpiry : 0;
                db().priceLogDao().insert(log);
            }

            Prefs.setPricesChanged(ProductDetailActivity.this, true);
            runOnUiThread(() -> {
                showToast(R.string.price_saved);
                loadData(false);
            });
        });
    }

    /** يحفظ الملاحظات لو اتغيرت (نص فاضي = مسح الملاحظات). */
    private void saveNotes(final boolean showMessage) {
        if (!notesLoaded || notesEdit == null) {
            return;
        }
        final String text = notesEdit.getText().toString();
        final String toStore = text.trim().isEmpty() ? null : text;
        final String normalized = toStore == null ? "" : toStore;
        if (normalized.equals(savedNotes)) {
            if (showMessage) {
                showToast(toStore == null ? R.string.notes_deleted : R.string.notes_saved);
            }
            return;
        }
        savedNotes = normalized;
        runBg(() -> {
            if (db().productStateDao().get(branchId, productId) == null) {
                Product p = db().productDao().getById(productId);
                int def = p != null ? p.defaultPrice : 0;
                db().productStateDao().insert(new ProductState(branchId, productId, def));
            }
            db().productStateDao().updateNotes(branchId, productId, toStore);
            if (showMessage) {
                runOnUiThread(() -> showToast(toStore == null
                        ? R.string.notes_deleted : R.string.notes_saved));
            }
        });
    }

    private void showOfferDatePicker() {
        Calendar initial = Calendar.getInstance();
        if (pickedOfferExpiry > 0) {
            initial.setTimeInMillis(pickedOfferExpiry);
        }
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.set(year, month, dayOfMonth, 0, 0, 0);
                    picked.set(Calendar.MILLISECOND, 0);
                    pickedOfferExpiry = picked.getTimeInMillis();
                    offerExpiryText.setText(Fmt.formatDate(pickedOfferExpiry));
                },
                initial.get(Calendar.YEAR),
                initial.get(Calendar.MONTH),
                initial.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(Fmt.startOfDay(System.currentTimeMillis()));
        dialog.show();
    }

    private void showDatePicker() {
        Calendar initial = Calendar.getInstance();
        long current = state != null ? state.productionDate : 0;
        if (current > 0) {
            initial.setTimeInMillis(current);
        }
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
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

    private void saveProductionDate(final long dateMillis) {
        if (product == null) {
            return;
        }
        final long expiryDate = ShelfLife.expiryMillis(dateMillis, product);
        runBg(() -> {
            if (db().productStateDao().get(branchId, productId) == null) {
                db().productStateDao().insert(
                        new ProductState(branchId, productId, product.defaultPrice));
            }
            db().productStateDao().updateDates(branchId, productId, dateMillis, expiryDate);
            Prefs.setPricesChanged(ProductDetailActivity.this, true);
            runOnUiThread(() -> loadData(false));
        });
    }
}
