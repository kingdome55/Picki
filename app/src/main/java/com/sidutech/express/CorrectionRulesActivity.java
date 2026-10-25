package com.sidutech.express;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.database.ExpressDbHelper;
import com.sidutech.express.manager.BannerManager;
import com.sidutech.express.util.SharedPreferencesUtil;
import com.sidutech.express.util.UserInfoUtil;
import com.sidutech.express.util.ViewUtil;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: classes2.dex */
public class CorrectionRulesActivity extends AppCompatActivity {
    private FrameLayout adContainer;
    private RuleAdapter addressAdapter;
    private List<String> addressRules;
    private BannerManager bannerManager;
    private RuleAdapter companyAdapter;
    private List<String> companyRules;
    private ListView lvAddressRules;
    private ListView lvCompanyRules;
    private String currentSelectedType = null;
    private int currentSelectedPosition = -1;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_correction_rules);
        this.lvAddressRules = (ListView) findViewById(R.id.lv_address_rules);
        this.lvCompanyRules = (ListView) findViewById(R.id.lv_company_rules);
        loadRules();
        this.lvAddressRules.setEmptyView(findViewById(R.id.tv_address_empty));
        this.lvCompanyRules.setEmptyView(findViewById(R.id.tv_company_empty));
        setupListSelection();
        this.lvAddressRules.post(new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                CorrectionRulesActivity.this.resizeAllLists();
            }
        });
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.CorrectionRulesActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CorrectionRulesActivity.this.m129lambda$onCreate$2$comsidutechexpressCorrectionRulesActivity(view);
            }
        });
    }

    /** 列表高度跟随内容撑开（ListView 在 ScrollView 里 wrap_content 只会显示一行） */
    private void resizeList(ListView listView) {
        ViewUtil.resizeListView(listView);
    }

    private void resizeAllLists() {
        resizeList(this.lvAddressRules);
        resizeList(this.lvCompanyRules);
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-CorrectionRulesActivity, reason: not valid java name */
    /* synthetic */ void m127lambda$onCreate$0$comsidutechexpressCorrectionRulesActivity(View view) {
        deleteSelectedRule(ExpressDbHelper.COLUMN_ADDRESS);
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-sidutech-express-CorrectionRulesActivity, reason: not valid java name */
    /* synthetic */ void m128lambda$onCreate$1$comsidutechexpressCorrectionRulesActivity(View view) {
        deleteSelectedRule(ExpressDbHelper.COLUMN_COMPANY);
    }

    /* JADX INFO: renamed from: lambda$onCreate$2$com-sidutech-express-CorrectionRulesActivity, reason: not valid java name */
    /* synthetic */ void m129lambda$onCreate$2$comsidutechexpressCorrectionRulesActivity(View view) {
        finish();
    }

    private void initBannerAd() {
        if (UserInfoUtil.isValidUltra(this)) {
            this.adContainer.setVisibility(8);
            return;
        }
        BannerManager bannerManager = new BannerManager(this);
        this.bannerManager = bannerManager;
        bannerManager.setAdLoadListener(new AnonymousClass1());
        if (!this.bannerManager.isInitialized()) {
            this.bannerManager.initSDK();
        } else {
            this.bannerManager.loadBannerAd();
        }
    }

    /* JADX INFO: renamed from: com.sidutech.express.CorrectionRulesActivity$1, reason: invalid class name */
    class AnonymousClass1 implements BannerManager.AdLoadListener {
        AnonymousClass1() {
        }

        @Override // com.sidutech.express.manager.BannerManager.AdLoadListener
        public void onAdLoaded(final View adView) {
            CorrectionRulesActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.CorrectionRulesActivity$1$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass1.this.m135lambda$onAdLoaded$0$comsidutechexpressCorrectionRulesActivity$1(adView);
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAdLoaded$0$com-sidutech-express-CorrectionRulesActivity$1, reason: not valid java name */
        /* synthetic */ void m135lambda$onAdLoaded$0$comsidutechexpressCorrectionRulesActivity$1(View view) {
            if (UserInfoUtil.isValidUltra(CorrectionRulesActivity.this)) {
                CorrectionRulesActivity.this.adContainer.removeAllViews();
                CorrectionRulesActivity.this.adContainer.setVisibility(8);
            } else {
                CorrectionRulesActivity.this.adContainer.removeAllViews();
                CorrectionRulesActivity.this.adContainer.addView(view);
                CorrectionRulesActivity.this.adContainer.setVisibility(0);
            }
        }

        @Override // com.sidutech.express.manager.BannerManager.AdLoadListener
        public void onAdLoadFailed(int code, String message) {
            CorrectionRulesActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.CorrectionRulesActivity$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass1.this.m134lambda$onAdLoadFailed$1$comsidutechexpressCorrectionRulesActivity$1();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAdLoadFailed$1$com-sidutech-express-CorrectionRulesActivity$1, reason: not valid java name */
        /* synthetic */ void m134lambda$onAdLoadFailed$1$comsidutechexpressCorrectionRulesActivity$1() {
            CorrectionRulesActivity.this.adContainer.setVisibility(8);
        }

        @Override // com.sidutech.express.manager.BannerManager.AdLoadListener
        public void onAdClosed() {
            CorrectionRulesActivity.this.runOnUiThread(new Runnable() { // from class: com.sidutech.express.CorrectionRulesActivity$1$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    AnonymousClass1.this.m133lambda$onAdClosed$2$comsidutechexpressCorrectionRulesActivity$1();
                }
            });
        }

        /* JADX INFO: renamed from: lambda$onAdClosed$2$com-sidutech-express-CorrectionRulesActivity$1, reason: not valid java name */
        /* synthetic */ void m133lambda$onAdClosed$2$comsidutechexpressCorrectionRulesActivity$1() {
            CorrectionRulesActivity.this.adContainer.setVisibility(8);
        }
    }

    private void deleteSelectedRule(String ruleType) {
        if (ruleType.equals(ExpressDbHelper.COLUMN_ADDRESS)) {
            String str = this.currentSelectedType;
            if (str != null && str.equals(ExpressDbHelper.COLUMN_ADDRESS) && this.currentSelectedPosition != -1) {
                confirmAndDeleteRule(ruleType);
                return;
            } else {
                Toast.makeText(this, "请先选择地址规则", 0).show();
                return;
            }
        }
        String str2 = this.currentSelectedType;
        if (str2 != null && str2.equals(ExpressDbHelper.COLUMN_COMPANY) && this.currentSelectedPosition != -1) {
            confirmAndDeleteRule(ruleType);
        } else {
            Toast.makeText(this, "请先选择快递公司规则", 0).show();
        }
    }

    private void confirmAndDeleteRule(final String ruleType) {
        new AlertDialog.Builder(this).setTitle("删除规则").setMessage("确定要删除此规则吗？").setPositiveButton("删除", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.CorrectionRulesActivity$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                CorrectionRulesActivity.this.m126lambda$confirmAndDeleteRule$3$comsidutechexpressCorrectionRulesActivity(ruleType, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: renamed from: lambda$confirmAndDeleteRule$3$com-sidutech-express-CorrectionRulesActivity, reason: not valid java name */
    /* synthetic */ void m126lambda$confirmAndDeleteRule$3$comsidutechexpressCorrectionRulesActivity(String str, DialogInterface dialogInterface, int i) {
        if (str.equals(ExpressDbHelper.COLUMN_ADDRESS)) {
            SharedPreferencesUtil.removeAddressRule(this, this.addressRules.get(this.currentSelectedPosition));
            this.addressRules.remove(this.currentSelectedPosition);
            this.addressAdapter.notifyDataSetChanged();
        } else {
            SharedPreferencesUtil.removeCompanyRule(this, this.companyRules.get(this.currentSelectedPosition));
            this.companyRules.remove(this.currentSelectedPosition);
            this.companyAdapter.notifyDataSetChanged();
        }
        applyRulesToDatabase();
        this.addressAdapter.clearSelection();
        this.companyAdapter.clearSelection();
        resizeAllLists();
        this.currentSelectedType = null;
        this.currentSelectedPosition = -1;
    }

    private void loadRules() {
        Set<String> addressRules = SharedPreferencesUtil.getAddressRules(this);
        Set<String> companyRules = SharedPreferencesUtil.getCompanyRules(this);
        this.addressRules = new ArrayList(addressRules);
        this.companyRules = new ArrayList(companyRules);
        this.addressAdapter = new RuleAdapter(this, this.addressRules);
        this.companyAdapter = new RuleAdapter(this, this.companyRules);
        this.lvAddressRules.setAdapter((ListAdapter) this.addressAdapter);
        this.lvCompanyRules.setAdapter((ListAdapter) this.companyAdapter);
    }

    private void setupListSelection() {
        this.lvAddressRules.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.sidutech.express.CorrectionRulesActivity$$ExternalSyntheticLambda5
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                CorrectionRulesActivity.this.m130lambda$setupListSelection$4$comsidutechexpressCorrectionRulesActivity(adapterView, view, i, j);
            }
        });
        this.lvCompanyRules.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.sidutech.express.CorrectionRulesActivity$$ExternalSyntheticLambda6
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                CorrectionRulesActivity.this.m131lambda$setupListSelection$5$comsidutechexpressCorrectionRulesActivity(adapterView, view, i, j);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setupListSelection$4$com-sidutech-express-CorrectionRulesActivity, reason: not valid java name */
    /* synthetic */ void m130lambda$setupListSelection$4$comsidutechexpressCorrectionRulesActivity(AdapterView adapterView, View view, int i, long j) {
        this.addressAdapter.setSelectedPosition(i);
        this.companyAdapter.clearSelection();
        this.currentSelectedType = ExpressDbHelper.COLUMN_ADDRESS;
        this.currentSelectedPosition = i;
    }

    /* JADX INFO: renamed from: lambda$setupListSelection$5$com-sidutech-express-CorrectionRulesActivity, reason: not valid java name */
    /* synthetic */ void m131lambda$setupListSelection$5$comsidutechexpressCorrectionRulesActivity(AdapterView adapterView, View view, int i, long j) {
        this.companyAdapter.setSelectedPosition(i);
        this.addressAdapter.clearSelection();
        this.currentSelectedType = ExpressDbHelper.COLUMN_COMPANY;
        this.currentSelectedPosition = i;
    }

    public void onAddAddressRule(View view) {
        showAddRuleDialog(true);
    }

    public void onAddCompanyRule(View view) {
        showAddRuleDialog(false);
    }

    /** 删除当前选中项，类型由选中行决定 */
    public void onDeleteSelectedRule(View view) {
        String type = this.currentSelectedType;
        if (type == null || this.currentSelectedPosition == -1) {
            Toast.makeText(this, "请先选择要删除的规则", Toast.LENGTH_SHORT).show();
            return;
        }
        deleteSelectedRule(type);
    }

    private void showAddRuleDialog(final boolean isAddressRule) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isAddressRule ? "添加地址规则" : "添加快递公司规则");
        View viewInflate = LayoutInflater.from(this).inflate(R.layout.dialog_add_rule, (ViewGroup) null);
        final EditText editText = (EditText) viewInflate.findViewById(R.id.et_rule);
        builder.setView(viewInflate);
        builder.setPositiveButton("保存", new DialogInterface.OnClickListener() { // from class: com.sidutech.express.CorrectionRulesActivity$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                CorrectionRulesActivity.this.m132lambda$showAddRuleDialog$6$comsidutechexpressCorrectionRulesActivity(editText, isAddressRule, dialogInterface, i);
            }
        });
        builder.setNegativeButton("取消", (DialogInterface.OnClickListener) null);
        builder.show();
    }

    /* JADX INFO: renamed from: lambda$showAddRuleDialog$6$com-sidutech-express-CorrectionRulesActivity, reason: not valid java name */
    /* synthetic */ void m132lambda$showAddRuleDialog$6$comsidutechexpressCorrectionRulesActivity(EditText editText, boolean z, DialogInterface dialogInterface, int i) {
        String strTrim = editText.getText().toString().trim();
        if (!strTrim.isEmpty()) {
            if (z) {
                SharedPreferencesUtil.saveAddressRule(this, strTrim);
                this.addressRules.add(strTrim);
                this.addressAdapter.notifyDataSetChanged();
            } else {
                SharedPreferencesUtil.saveCompanyRule(this, strTrim);
                this.companyRules.add(strTrim);
                this.companyAdapter.notifyDataSetChanged();
            }
            applyRulesToDatabase();
            resizeAllLists();
            return;
        }
        Toast.makeText(this, "规则不能为空", 0).show();
    }

    private void applyRulesToDatabase() {
        HashSet hashSet = new HashSet(this.addressRules);
        HashSet hashSet2 = new HashSet(this.companyRules);
        ExpressItemDao.getInstance(this).applyCorrectionRules(new ArrayList(hashSet), new ArrayList(hashSet2));
        Toast.makeText(this, "规则已应用并更新数据库", 0).show();
    }

    private class RuleAdapter extends ArrayAdapter<String> {
        private int selectedPosition;

        public RuleAdapter(CorrectionRulesActivity context, List<String> rules) {
            super(context, R.layout.list_item_rule, rules);
            this.selectedPosition = -1;
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.list_item_rule, parent, false);
            }
            String item = getItem(position);
            TextView textView = (TextView) convertView.findViewById(R.id.tv_rule);
            RadioButton radioButton = (RadioButton) convertView.findViewById(R.id.radioButton);
            textView.setText(item);
            radioButton.setChecked(position == this.selectedPosition);
            convertView.setActivated(position == this.selectedPosition);
            return convertView;
        }

        public void setSelectedPosition(int position) {
            this.selectedPosition = position;
            notifyDataSetChanged();
        }

        public void clearSelection() {
            this.selectedPosition = -1;
            notifyDataSetChanged();
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        BannerManager bannerManager = this.bannerManager;
        if (bannerManager != null) {
            bannerManager.destroy();
        }
    }
}
