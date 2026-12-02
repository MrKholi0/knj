/*
 * BaseActivity.java
 * الملف ده بيعمل إيه: الشاشة الأم اللي كل شاشات التطبيق بتورث منها، فيها الحاجات
 * المشتركة: الوصول لقاعدة البيانات، تشغيل الشغل التقيل على Background Thread،
 * التوست، الـ Bottom Navigation، وحوارات (Dialogs) إضافة/تعديل/حذف الفروع.
 * بيتكلم مع مين: مع AppDatabase و Prefs وكل الـ Activities (عن طريق الوراثة).
 * أهم حاجة ممكن تتعدل فيه: مفاتيح الـ Intent extras، ولو عايز تضيف Helper مشترك
 * جديد لكل الشاشات حطّه هنا.
 */
package com.savola.shelf.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.savola.shelf.R;
import com.savola.shelf.data.AppDatabase;
import com.savola.shelf.data.Branch;
import com.savola.shelf.data.ChainData;
import com.savola.shelf.data.Prefs;
import com.savola.shelf.util.LocaleHelper;

import java.util.List;

/**
 * كلاس أساس لكل شاشات التطبيق.
 * <p>
 * أي Activity جديدة لازم تورث منه عشان تاخد الـ Helpers الجاهزة:
 * الوصول لقاعدة البيانات، تشغيل الكود على Background Thread،
 * التوست الآمن من أي Thread، والـ Bottom Navigation.
 * </p>
 */
public abstract class BaseActivity extends AppCompatActivity {

    // مفاتيح الـ Intent extras — ثوابت عشان كل الشاشات تبعت وتستقبل بنفس الاسم.
    // ✏️ لو غيّرت اسم مفتاح هنا لازم يتغير في كل الشاشات اللي بتستخدمه.
    /** مفتاح رقم الفرع في الـ Intent. */
    public static final String EXTRA_BRANCH_ID = "branchId";
    /** مفتاح رقم الصنف في الـ Intent. */
    public static final String EXTRA_CATEGORY_ID = "categoryId";
    /** مفتاح رقم نوع الزيت في الـ Intent (صفر يعني مفيش نوع). */
    public static final String EXTRA_TYPE_ID = "typeId";
    /** مفتاح رقم المنتج في الـ Intent. */
    public static final String EXTRA_PRODUCT_ID = "productId";

    /**
     * بتتنادى قبل onCreate: بنفرض اللغة العربية والاتجاه RTL على الشاشة
     * (شوف LocaleHelper) — عشان كل شاشة تتولد بالاتجاه الصح من الأول،
     * حتى لو لغة الموبايل مش عربي.
     */
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(LocaleHelper.wrap(newBase));
    }

    /**
     * يرجّع نسخة قاعدة البيانات (Singleton).
     * @return نسخة AppDatabase الجاهزة للاستخدام.
     */
    protected AppDatabase db() {
        // getInstance بترجّع نفس النسخة كل مرة، فمفيش تكلفة لاستدعائها كتير.
        return AppDatabase.getInstance(this);
    }

    /**
     * يشغّل كود على Background Thread بتاع قاعدة البيانات.
     * <p>
     * أي استعلام Room لازم يتنده من هنا، ممنوع تماماً على Main Thread
     * (مفيش allowMainThreadQueries في التطبيق).
     * </p>
     * @param runnable الكود اللي هيتنفذ في الخلفية.
     */
    protected void runBg(Runnable runnable) {
        AppDatabase.databaseWriteExecutor.execute(runnable);
    }

    /**
     * يعرض Toast بنص جاهز، وآمن يتنده من أي Thread (خلفية أو رئيسية).
     * @param message النص اللي هيظهر للمستخدم.
     */
    protected void showToast(final String message) {
        // لو إحنا أصلاً على Main Thread نعرض فوراً، ولو على Background Thread
        // نرجّع العرض للـ Main Thread عشان التوست مينفعش من الخلفية.
        if (Looper.myLooper() == Looper.getMainLooper()) {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        } else {
            runOnUiThread(() -> Toast.makeText(BaseActivity.this, message, Toast.LENGTH_SHORT).show());
        }
    }

    /**
     * يعرض Toast من String Resource (من strings.xml).
     * @param resId رقم النص في strings.xml، مثلاً R.string.price_saved.
     */
    protected void showToast(int resId) {
        showToast(getString(resId));
    }

    /**
     * يبدّل بين قائمة وحالة الفراغ بتاعتها: لو القائمة فاضية يخفيها
     * ويعرض نص عربي لطيف بدل الشاشة البيضاء الفاضية، ولو فيها عناصر
     * يعرض القائمة ويخفي النص. لازم تتنادى على Main Thread.
     * @param emptyView نص الحالة الفارغة من الـ Layout (ممكن يكون null).
     * @param listView القائمة (RecyclerView) اللي بتتبدل مع النص.
     * @param isEmpty هل القائمة فاضية فعلاً.
     */
    protected void showEmpty(TextView emptyView, View listView, boolean isEmpty) {
        if (emptyView == null || listView == null) {
            return;
        }
        emptyView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        listView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
    }

    /**
     * يظبط شريط التنقل العائم (Pill): يعلّم التاب الحالي (Pill أخضر مزرق
     * + أيقونة ونص بالأبيض)، ولما المستخدم يدوس على تاب تاني بيفتح
     * شاشته — والتابات معمولة launchMode="singleTask" فالموجودة
     * بترجع زي ما هي من غير إعادة بناء (التنقل فوري)، والرجوع من
     * أي تاب بيخرج من التطبيق (finishAffinity — شوف exitAppOnBack).
     * <p>
     * التابات 3 عناصر في include_bottom_nav.xml (navBranches / navCalculator /
     * navSettings)، وأرقام التابات (R.id.nav_branches ...) من menu/bottom_nav_menu.xml
     * وبتتستخدم هنا كثوابت بس لتحديد التاب الحالي.
     * </p>
     * @param nav حاوية الشريط (الـ LinearLayout اللي id بتاعه bottomNav).
     * @param selectedItemId رقم التاب الحالي (R.id.nav_branches أو غيره).
     */
    protected void setupBottomNav(ViewGroup nav, int selectedItemId) {
        if (nav == null) {
            return;
        }
        // نركّب التابات التلاتة: كل تاب بياخد حالته (نشط / عادي) وضغطته.
        setupNavItem(nav, R.id.navBranches, R.id.navBranchesIcon, R.id.navBranchesLabel,
                R.id.nav_branches, selectedItemId);
        setupNavItem(nav, R.id.navCalculator, R.id.navCalculatorIcon, R.id.navCalculatorLabel,
                R.id.nav_calculator, selectedItemId);
        setupNavItem(nav, R.id.navSettings, R.id.navSettingsIcon, R.id.navSettingsLabel,
                R.id.nav_settings, selectedItemId);
    }

    /**
     * يظبط تاب واحد في شريط التنقل: حالته (نشط = Pill أخضر مزرق + أبيض،
     * عادي = شفاف + رمادي)، وضغطته اللي بتنقّل لشاشته.
     * @param nav حاوية الشريط.
     * @param itemId رقم عنصر التاب نفسه في الـ Layout.
     * @param iconId رقم أيقونة التاب.
     * @param labelId رقم نص التاب.
     * @param tabId رقم التاب (من menu/bottom_nav_menu.xml) — بيحدد الشاشة.
     * @param selectedItemId رقم التاب الحالي — لو بيساويه التاب ده يبقى النشط.
     */
    private void setupNavItem(ViewGroup nav, int itemId, int iconId, int labelId,
                              int tabId, int selectedItemId) {
        View item = nav.findViewById(itemId);
        if (item == null) {
            return;
        }
        boolean selected = (tabId == selectedItemId);
        // الحالة النشطة: الخلفية بتتغير عن طريق الـ selector (nav_item_bg.xml)،
        // والأيقونة والنص بياخدوا الأبيض، والعادي بياخد الرمادي.
        item.setSelected(selected);
        ImageView icon = item.findViewById(iconId);
        TextView label = item.findViewById(labelId);
        int tint = ContextCompat.getColor(this,
                selected ? R.color.nav_active_text : R.color.nav_inactive_text);
        if (icon != null) {
            icon.setColorFilter(tint);
        }
        if (label != null) {
            label.setTextColor(tint);
            label.setTypeface(null, selected ? Typeface.BOLD : Typeface.NORMAL);
        }
        item.setOnClickListener(v -> {
            // الدوسة على نفس التاب اللي إحنا فيه: مفيش حاجة تتعمل.
            if (tabId == selectedItemId) {
                return;
            }
            // نحدد الشاشة المطلوبة حسب التاب.
            Class<?> target = null;
            if (tabId == R.id.nav_branches) {
                target = MainActivity.class;
            } else if (tabId == R.id.nav_calculator) {
                target = CalculatorActivity.class;
            } else if (tabId == R.id.nav_settings) {
                target = SettingsActivity.class;
            }
            if (target == null) {
                return;
            }
            // نفتح الشاشة المطلوبة من غير ما نقفل الحالية: التابات التلاتة
            // معمولة launchMode="singleTask" في AndroidManifest، فلو الشاشة
            // المطلوبة موجودة أصلاً في الـ Stack النظام بيرجّعها زي ما هي
            // (من غير ما يبنيها من جديد — التنقل بيبقى فوري)، ولو مش موجودة
            // بيبني نسخة واحدة بس. مفيش finish() هنا عمداً: قفل الشاشة الحالية
            // كان بيجبر النظام يبني التاب من الصفر في كل مرة (بطء التنقل).
            // زرار الرجوع من أي تاب بيخرج من التطبيق (finishAffinity في
            // الـ onBackPressed بتاع التابات التلاتة)، فالـ Stack مبيكدّسش.
            // ملحوظة: لما النظام بيرجّع شاشة singleTask موجودة أصلاً مبيعملش
            // أي أنيميشن افتراضي — التبديل كان بيبان قطع مفاجئ من غير حركة
            // (كأنها صفحة جديدة بتتفتح). عشان كده بنضيف أنيميشن Fade سريع
            // (150 مللي ثانية) بعد startActivity: الشاشة القديمة بتختفي
            // والجديدة بتظهر بتدرّج في نفس اللحظة، فالتنقل يبان سلس وشريط
            // التنقل يبان ثابت مكانه. السرعة من res/anim/nav_fade_in.xml
            // و nav_fade_out.xml.
            startActivity(new Intent(this, target));
            overridePendingTransition(R.anim.nav_fade_in, R.anim.nav_fade_out);
        });
    }

    /**
     * زرار الرجوع من شاشة تاب: بيخرج من التطبيق على طول (بيقفل كل الشاشات
     * اللي في الـ Task)، بدل ما يرجّع للتاب اللي قبله — لأن التابات بتتفتح
     * فوق بعض (singleTask) والرجوع بينها مش مطلوب، والمستخدم متعود إن
     * الرجوع من الشاشة الرئيسية بيخرج من التطبيق.
     * <p>
     * ملحوظة: الدالة دي للتابات التلاتة بس (الفروع / الحاسبة / الإعدادات) —
     * باقي الشاشات (الأصناف / الأنواع / الشبكة / التفاصيل) بتستخدم سلوك
     * الرجوع الافتراضي (رجوع للشاشة اللي قبلها).
     * </p>
     */
    protected void exitAppOnBack() {
        finishAffinity();
    }

    /**
     * يركّب زرار الرجوع (السهم) في الشاشات اللي فيها واحد:
     * الضغطة بتقفل الشاشة وترجع للشاشة اللي قبلها في مسار التنقل
     * (تفاصيل المنتج → الشبكة، الشبكة → الأنواع أو الأصناف،
     * الأنواع → الأصناف، الأصناف → الفروع).
     * <p>
     * الزرار نفسه في الـ Layout (R.id.backButton) بنفس الشكل والمكان
     * في كل الشاشات (شوف activity_product_detail.xml — شريط علوي:
     * العنوان في النص + السهم).
     * الشاشات اللي فيها الزرار: التفاصيل / الشبكة / الأصناف / الأنواع.
     * التابات التلاتة (الفروع / الحاسبة / الإعدادات) وشاشة إعداد
     * الفروع مفيهاش زرار رجوع — الرجوع منها بيخرج من التطبيق.
     * </p>
     */
    protected void setupBackButton() {
        View backButton = findViewById(R.id.backButton);
        if (backButton == null) {
            return;
        }
        backButton.setOnClickListener(v -> finish());
    }

    /**
     * واجهة (Callback) بترجّع الاسم والسلسلة اللي المستخدم اختارهم في حوار الفرع.
     */
    protected interface OnBranchNameSaved {
        /**
         * بتتنده لما المستخدم يدوس "حفظ" باسم مش فاضي.
         * @param name اسم الفرع اللي اتكتب.
         * @param chain سلسلة المتاجر اللي المستخدم اختارها (واحدة من ChainData.CHAINS).
         */
        void onNameSaved(String name, String chain);
    }

    /**
     * يفتح حوار (AlertDialog) لإضافة فرع جديد أو تعديل فرع موجود.
     * <p>
     * الحوار فيه حقل اسم الفرع + مجموعة RadioButtons لاختيار سلسلة المتاجر
     * (سلسلة واحدة بس لكل فرع — الاختيارات بتيجي من ChainData.CHAINS).
     * لو branchToEdit بـ null يبقى إضافة (العنوان "إضافة فرع")،
     * ولو فيه فرع يبقى تعديل والحقل والـ RadioButtons بيتمِلوا بالقيم الحالية.
     * </p>
     * @param branchToEdit الفرع اللي هيتعدل، أو null للإضافة.
     * @param callback بتتنده بالاسم والسلسلة بعد ما المستخدم يدوس حفظ.
     */
    protected void showBranchDialog(final Branch branchToEdit, final OnBranchNameSaved callback) {
        // الحاوية: بنحط جواها حقل الاسم + عنوان السلاسل + الـ RadioGroup،
        // وبنتحكم في الـ Padding حوالين الحقول جوه الحوار.
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(padding, padding / 2, padding, padding / 2);

        // حقل إدخال الاسم.
        final EditText input = new EditText(this);
        input.setHint(R.string.branch_name_hint);
        input.setSingleLine(true);
        input.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        if (branchToEdit != null && branchToEdit.name != null) {
            // في التعديل: نملى الحقل بالاسم الحالي ونحط المؤشر في الآخر.
            input.setText(branchToEdit.name);
            input.setSelection(branchToEdit.name.length());
        }
        container.addView(input);

        // عنوان مجموعة اختيار السلسلة.
        TextView chainLabel = new TextView(this);
        chainLabel.setText(R.string.branch_chain_label);
        chainLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        chainLabel.setPadding(0, padding / 2, 0, padding / 4);
        container.addView(chainLabel);

        // مجموعة RadioButtons: سلسلة واحدة بس لكل فرع.
        // الاختيارات بتتبني من ChainData.CHAINS، فأي سلسلة تضيفها هناك
        // بتظهر هنا لوحدها من غير أي تعديل تاني.
        final RadioGroup chainGroup = new RadioGroup(this);
        chainGroup.setOrientation(RadioGroup.VERTICAL);
        // السلسلة الحالية (في التعديل) أو الافتراضية "تجزئة" (في الإضافة).
        final String[] selectedChain = {branchToEdit != null
                ? ChainData.normalize(branchToEdit.chain)
                : ChainData.DEFAULT_CHAIN};
        for (String chainName : ChainData.CHAINS) {
            RadioButton radio = new RadioButton(this);
            // ⚠️ لازم كل RadioButton ياخد رقم (id) مختلف — الـ RadioGroup
            // بيعرف الزرار المختار من رقمه، ومن غير رقم مش بيعرف يلغي
            // اختيار الزرار القديم لما تدوس على واحد جديد، فبيفضل
            // زرارين متعلمين في نفس الوقت (والاختيار مبيتغيّرش فعلاً).
            radio.setId(View.generateViewId());
            radio.setText(chainName);
            radio.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
            radio.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            // بنحفظ اسم السلسلة في الـ Tag عشان نرجّعه لما المستخدم يختار.
            radio.setTag(chainName);
            if (chainName.equals(selectedChain[0])) {
                radio.setChecked(true);
            }
            chainGroup.addView(radio);
        }
        chainGroup.setOnCheckedChangeListener((group, checkedId) -> {
            RadioButton checked = group.findViewById(checkedId);
            if (checked != null && checked.getTag() instanceof String) {
                selectedChain[0] = (String) checked.getTag();
            }
        });
        container.addView(chainGroup);

        // نبني الحوار: العنوان بيتغير حسب إضافة ولا تعديل.
        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(branchToEdit == null ? R.string.dialog_add_branch : R.string.dialog_edit_branch)
                .setView(container)
                .setPositiveButton(R.string.save, (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) {
                        // الاسم الفاضي مينفعش يتحفظ: ننبّه المستخدم ونرجع من غير حفظ.
                        showToast(R.string.branch_name_hint);
                        return;
                    }
                    callback.onNameSaved(name, ChainData.normalize(selectedChain[0]));
                })
                .setNegativeButton(R.string.cancel, null);
        builder.show();
    }

    /**
     * يفتح حوار تأكيد قبل حذف فرع (الحذف بيمسح كل أسعار الفرع وسجله).
     * @param branch الفرع اللي هيتحذف.
     * @param onConfirm الكود اللي هيتنفذ لو المستخدم أكّد الحذف.
     */
    protected void showDeleteBranchConfirm(final Branch branch, final Runnable onConfirm) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_branch)
                .setMessage(R.string.delete_branch_confirm)
                .setPositiveButton(R.string.delete, (dialog, which) -> onConfirm.run())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /**
     * يحفظ فرع جديد في قاعدة البيانات. لو ده أول فرع في التطبيق بيبقى
     * هو الفرع الحالي تلقائياً (عشان باقي الشاشات تلاقي فرع تشتغل عليه).
     * @param name اسم الفرع الجديد.
     * @param chain سلسلة المتاجر بتاعة الفرع (واحدة من ChainData.CHAINS).
     * @param onDone كود اختياري بيتنفذ على Main Thread بعد الحفظ (مثلاً تحديث القائمة).
     */
    protected void saveNewBranch(final String name, final String chain, final Runnable onDone) {
        runBg(() -> {
            Branch branch = new Branch();
            branch.name = name;
            branch.chain = ChainData.normalize(chain);
            // insert بيرجّع رقم الفرع الجديد (id).
            long newId = db().branchDao().insert(branch);
            // لو مفيش غير الفرع ده يبقى هو الأول، فنخليه الفرع الحالي.
            if (db().branchDao().count() == 1) {
                Prefs.setCurrentBranchId(BaseActivity.this, newId);
            }
            // الفروع اتغيّرت: الشاشات اللي بتعرضها هتعيد التحميل لما ترجع لها.
            Prefs.setBranchesChanged(BaseActivity.this, true);
            runOnUiThread(() -> {
                showToast(R.string.branch_saved);
                if (onDone != null) {
                    onDone.run();
                }
            });
        });
    }

    /**
     * يغيّر اسم فرع موجود وسلسلته ويحفظه.
     * @param branch الفرع اللي هيتعدل (بنعدّل حقلي الاسم والسلسلة فيه).
     * @param newName الاسم الجديد.
     * @param newChain السلسلة الجديدة (واحدة من ChainData.CHAINS).
     * @param onDone كود اختياري بيتنفذ على Main Thread بعد الحفظ.
     */
    protected void updateBranch(final Branch branch, final String newName,
                                final String newChain, final Runnable onDone) {
        runBg(() -> {
            branch.name = newName;
            branch.chain = ChainData.normalize(newChain);
            db().branchDao().update(branch);
            // الفروع اتغيّرت: الشاشات اللي بتعرضها هتعيد التحميل لما ترجع لها.
            Prefs.setBranchesChanged(BaseActivity.this, true);
            runOnUiThread(() -> {
                showToast(R.string.branch_saved);
                if (onDone != null) {
                    onDone.run();
                }
            });
        });
    }

    /**
     * يحذف فرع نهائياً مع كل حالات المنتجات وسجل الأسعار بتوعه.
     * <p>
     * الترتيب مهم: نمسح الحالات والسجل الأول (عشان ميفضلش بيانات يتيمة
     * من غير فرع)، وبعدين نمسح الفرع نفسه. ولو الفرع المحذوف كان هو
     * الفرع الحالي، نختار أول فرع باقي (أو صفر لو مفيش فروع).
     * </p>
     * @param branch الفرع اللي هيتحذف.
     * @param onDone كود اختياري بيتنفذ على Main Thread بعد الحذف.
     */
    protected void deleteBranchCompletely(final Branch branch, final Runnable onDone) {
        runBg(() -> {
            db().productStateDao().deleteForBranch(branch.id);
            db().priceLogDao().deleteForBranch(branch.id);
            db().branchDao().delete(branch);
            // الفروع اتغيّرت: الشاشات اللي بتعرضها هتعيد التحميل لما ترجع لها.
            Prefs.setBranchesChanged(BaseActivity.this, true);
            // لو المحذوف كان الحالي، نصلّح الفرع الحالي.
            if (Prefs.getCurrentBranchId(BaseActivity.this) == branch.id) {
                List<Branch> remaining = db().branchDao().getAll();
                Prefs.setCurrentBranchId(BaseActivity.this,
                        remaining.isEmpty() ? 0 : remaining.get(0).id);
            }
            runOnUiThread(() -> {
                showToast(R.string.branch_deleted);
                if (onDone != null) {
                    onDone.run();
                }
            });
        });
    }

    /**
     * يركّب البحث العام على شاشة فيها خانة بحث وقائمة رئيسية.
     * <p>
     * البحث عام على مستوى البرنامج كله: بيدوّر في كل الأصناف والأنواع
     * والمنتجات (شركة ومنافسين) مهما كان المستخدم واقف فين — مش مقيّد
     * بالفرع أو الصنف أو النوع الحالي (شوف SearchHelper.search).
     * طول ما خانة البحث فاضية القائمة الرئيسية هي اللي ظاهرة، وأول ما
     * المستخدم يكتب حرف بنخفيها (هي وأي Views إضافية بتتبعت) ونعرض
     * نتائج البحث في resultsRecycler. البحث نفسه بيتنفذ على Background Thread.
     * </p>
     * @param searchEdit خانة البحث.
     * @param resultsRecycler قائمة نتائج البحث (مخفية في البداية).
     * @param mainRecycler القائمة الرئيسية بتاعة الشاشة (الأصناف/الأنواع/المنتجات).
     * @param branchId رقم الفرع الحالي — بيستخدم بس كسياق لفتح النتائج
     *                 (تفاصيل المنتج بتتفتح بأسعار الفرع ده)، مش لفلترة البحث.
     * @param extraViewsToHide Views زيادة بتتخفي أثناء البحث وترجع لما
     *                         البحث يتفضّى (مثلاً التبديل وسطر النتائج في الشبكة).
     */
    protected void setupGlobalSearch(final EditText searchEdit,
                                     final RecyclerView resultsRecycler,
                                     final RecyclerView mainRecycler,
                                     final long branchId,
                                     final View... extraViewsToHide) {
        final SearchAdapter searchAdapter = new SearchAdapter(this, db());
        // الفرع الحالي: سياق فتح النتائج بس (الأسعار بتختلف من فرع لفرع).
        searchAdapter.setContextBranchId(branchId);
        resultsRecycler.setLayoutManager(new LinearLayoutManager(this));
        resultsRecycler.setAdapter(searchAdapter);
        resultsRecycler.setVisibility(View.GONE);

        searchEdit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // مش محتاجين حاجة قبل التغيير.
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                // مش محتاجين حاجة أثناء التغيير.
            }

            @Override
            public void afterTextChanged(Editable s) {
                final String query = s.toString().trim();
                if (query.isEmpty()) {
                    // البحث فاضي: نرجّع القائمة الرئيسية (والـ Views الزيادة)
                    // ونخفي النتائج.
                    resultsRecycler.setVisibility(View.GONE);
                    mainRecycler.setVisibility(View.VISIBLE);
                    setExtraViewsVisible(true);
                    return;
                }
                // البحث فيه نص: ندوّر في الخلفية عشان ميعلّقش الكتابة.
                // البحث عام (كل المنتجات) — من غير أي فلترة بالفرع أو الصنف أو النوع.
                runBg(() -> {
                    final List<SearchResult> results = SearchHelper.search(db(), query);
                    runOnUiThread(() -> {
                        // لو المستخدم مسح النص وإحنا بندوّر، نتجاهل النتيجة القديمة دي.
                        if (!searchEdit.getText().toString().trim().equals(query)) {
                            return;
                        }
                        searchAdapter.setResults(results);
                        resultsRecycler.setVisibility(View.VISIBLE);
                        mainRecycler.setVisibility(View.GONE);
                        setExtraViewsVisible(false);
                    });
                });
            }

            /**
             * يظبط ظهور الـ Views الزيادة (بتظهر مع القائمة الرئيسية
             * وبتتخفي مع نتائج البحث).
             * @param visible true لإظهارها، false لإخفائها.
             */
            private void setExtraViewsVisible(boolean visible) {
                for (View extra : extraViewsToHide) {
                    if (extra != null) {
                        extra.setVisibility(visible ? View.VISIBLE : View.GONE);
                    }
                }
            }
        });
    }
}
