package com.sidutech.express;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.sidutech.express.util.UserInfoUtil;

/* JADX INFO: loaded from: classes2.dex */
public class SortSettingsActivity extends AppCompatActivity {
    private SharedPreferences prefs;
    private RadioButton rbDefault;
    private RadioButton rbPickupCodeAsc;
    private RadioButton rbPickupCodeDesc;
    private RadioGroup rgSortOrder;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sort_settings);
        this.prefs = getSharedPreferences("config", 0);
        this.rgSortOrder = (RadioGroup) findViewById(R.id.rg_sort_order);
        this.rbDefault = (RadioButton) findViewById(R.id.rb_default);
        this.rbPickupCodeAsc = (RadioButton) findViewById(R.id.rb_pickup_code_asc);
        this.rbPickupCodeDesc = (RadioButton) findViewById(R.id.rb_pickup_code_desc);
        boolean z = UserInfoUtil.isValidVip(this) || UserInfoUtil.isValidUltra(this);
        if (!z) {
            this.rbPickupCodeAsc.setEnabled(false);
            this.rbPickupCodeDesc.setEnabled(false);
            Toast.makeText(this, "取件码排序仅限会员使用", 0).show();
        }
        int i = this.prefs.getInt("pickup_code_sort_mode", 0);
        if (i == 0) {
            this.rbDefault.setChecked(true);
        } else if (i != 1) {
            if (i == 2) {
                if (z) {
                    this.rbPickupCodeDesc.setChecked(true);
                } else {
                    this.rbDefault.setChecked(true);
                }
            }
        } else if (z) {
            this.rbPickupCodeAsc.setChecked(true);
        } else {
            this.rbDefault.setChecked(true);
        }
        this.rgSortOrder.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() { // from class: com.sidutech.express.SortSettingsActivity$$ExternalSyntheticLambda0
            @Override // android.widget.RadioGroup.OnCheckedChangeListener
            public final void onCheckedChanged(RadioGroup radioGroup, int i2) {
                SortSettingsActivity.this.m288lambda$onCreate$0$comsidutechexpressSortSettingsActivity(radioGroup, i2);
            }
        });
        findViewById(R.id.btn_back).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.SortSettingsActivity$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SortSettingsActivity.this.m289lambda$onCreate$1$comsidutechexpressSortSettingsActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-SortSettingsActivity, reason: not valid java name */
    /* synthetic */ void m288lambda$onCreate$0$comsidutechexpressSortSettingsActivity(RadioGroup radioGroup, int i) {
        int i2;
        if (i == R.id.rb_pickup_code_asc) {
            i2 = 1;
        } else {
            i2 = i == R.id.rb_pickup_code_desc ? 2 : 0;
        }
        this.prefs.edit().putInt("pickup_code_sort_mode", i2).apply();
        Toast.makeText(this, "排序设置已保存，返回待取件页面即可生效", 0).show();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-sidutech-express-SortSettingsActivity, reason: not valid java name */
    /* synthetic */ void m289lambda$onCreate$1$comsidutechexpressSortSettingsActivity(View view) {
        finish();
    }
}
