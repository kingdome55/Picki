package com.sidutech.express;

import android.os.Bundle;
import android.view.View;
import android.widget.CompoundButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import com.sidutech.express.util.SharedPreferencesUtil;

/* JADX INFO: loaded from: classes2.dex */
public class CustomizeButtonActivity extends AppCompatActivity {
    private SwitchCompat switchSortButton;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customize_button);
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.CustomizeButtonActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                CustomizeButtonActivity.this.m136lambda$onCreate$0$comsidutechexpressCustomizeButtonActivity(view);
            }
        });
        this.switchSortButton = (SwitchCompat) findViewById(R.id.switch_sort_button);
        this.switchSortButton.setChecked(SharedPreferencesUtil.isShowSortButton(this));
        this.switchSortButton.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.sidutech.express.CustomizeButtonActivity$$ExternalSyntheticLambda1
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                CustomizeButtonActivity.this.m137lambda$onCreate$1$comsidutechexpressCustomizeButtonActivity(compoundButton, z);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-CustomizeButtonActivity, reason: not valid java name */
    /* synthetic */ void m136lambda$onCreate$0$comsidutechexpressCustomizeButtonActivity(View view) {
        finish();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-sidutech-express-CustomizeButtonActivity, reason: not valid java name */
    /* synthetic */ void m137lambda$onCreate$1$comsidutechexpressCustomizeButtonActivity(CompoundButton compoundButton, boolean z) {
        SharedPreferencesUtil.setShowSortButton(this, z);
    }
}
