package com.sidutech.express;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

/* JADX INFO: loaded from: classes2.dex */
public class SettingsMenuActivity extends AppCompatActivity {
    private String[] settingsOptions = {"提醒设置", "纠正信息设置", "站点自定义排序", "自定义展示按钮", "取件码自定义排序"};
    private int[] icons = {R.drawable.ic_notification, R.drawable.ic_correction, R.drawable.ic_sort_show, R.drawable.ic_customize, R.drawable.pending_sort};

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings_menu);
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.SettingsMenuActivity$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                SettingsMenuActivity.this.m286lambda$onCreate$0$comsidutechexpressSettingsMenuActivity(view);
            }
        });
        ListView listView = (ListView) findViewById(R.id.lv_settings);
        listView.setAdapter((ListAdapter) new SettingsAdapter());
        listView.post(new Runnable() {
            @Override // java.lang.Runnable
            public void run() {
                com.sidutech.express.util.ViewUtil.resizeListView((ListView) findViewById(R.id.lv_settings));
            }
        });
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.sidutech.express.SettingsMenuActivity$$ExternalSyntheticLambda1
            @Override // android.widget.AdapterView.OnItemClickListener
            public final void onItemClick(AdapterView adapterView, View view, int i, long j) {
                SettingsMenuActivity.this.m287lambda$onCreate$1$comsidutechexpressSettingsMenuActivity(adapterView, view, i, j);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-SettingsMenuActivity, reason: not valid java name */
    /* synthetic */ void m286lambda$onCreate$0$comsidutechexpressSettingsMenuActivity(View view) {
        finish();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-sidutech-express-SettingsMenuActivity, reason: not valid java name */
    /* synthetic */ void m287lambda$onCreate$1$comsidutechexpressSettingsMenuActivity(AdapterView adapterView, View view, int i, long j) {
        Intent intent;
        if (i == 0) {
            intent = new Intent(this, (Class<?>) AlarmSettingActivity.class);
        } else if (i == 1) {
            intent = new Intent(this, (Class<?>) CorrectionRulesActivity.class);
        } else if (i == 2) {
            intent = new Intent(this, (Class<?>) AddressOrderActivity.class);
        } else if (i == 3) {
            intent = new Intent(this, (Class<?>) CustomizeButtonActivity.class);
        } else {
            intent = i != 4 ? null : new Intent(this, (Class<?>) SortSettingsActivity.class);
        }
        if (intent != null) {
            try {
                startActivity(intent);
            } catch (ActivityNotFoundException e) {
                Log.e("SettingsMenu", "Activity not found: " + e.getMessage());
                Toast.makeText(this, "功能暂不可用", 0).show();
            }
        }
    }

    private class SettingsAdapter extends BaseAdapter {
        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        private SettingsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return SettingsMenuActivity.this.settingsOptions.length;
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return SettingsMenuActivity.this.settingsOptions[position];
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(SettingsMenuActivity.this).inflate(R.layout.list_item_settings, parent, false);
            }
            ImageView imageView = (ImageView) convertView.findViewById(R.id.iv_icon);
            TextView textView = (TextView) convertView.findViewById(R.id.tv_title);
            imageView.setImageResource(SettingsMenuActivity.this.icons[position]);
            textView.setText(SettingsMenuActivity.this.settingsOptions[position]);
            return convertView;
        }
    }
}
