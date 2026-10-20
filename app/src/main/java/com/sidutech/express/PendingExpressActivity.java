package com.sidutech.express;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.adapter.PendingExpressAdapter;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.enity.ExpressItem;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class PendingExpressActivity extends AppCompatActivity {
    private PendingExpressAdapter adapter;
    private Button btnConfirm;
    private ExpressItemDao expressItemDao;
    private RecyclerView recyclerView;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_express);
        this.expressItemDao = ExpressItemDao.getInstance(getApplicationContext());
        this.recyclerView = (RecyclerView) findViewById(R.id.rvPendingExpress);
        this.btnConfirm = (Button) findViewById(R.id.btn_confirm);
        setupRecyclerView();
        setupButton();
    }

    private void setupRecyclerView() {
        this.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        new Thread(new Runnable() { // from class: com.sidutech.express.PendingExpressActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PendingExpressActivity.this.m275lambda$setupRecyclerView$1$comsidutechexpressPendingExpressActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$setupRecyclerView$1$com-sidutech-express-PendingExpressActivity, reason: not valid java name */
    /* synthetic */ void m275lambda$setupRecyclerView$1$comsidutechexpressPendingExpressActivity() {
        final List<ExpressItem> allUnreceived = this.expressItemDao.getAllUnreceived();
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.PendingExpressActivity$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                PendingExpressActivity.this.m274lambda$setupRecyclerView$0$comsidutechexpressPendingExpressActivity(allUnreceived);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setupRecyclerView$0$com-sidutech-express-PendingExpressActivity, reason: not valid java name */
    /* synthetic */ void m274lambda$setupRecyclerView$0$comsidutechexpressPendingExpressActivity(List list) {
        PendingExpressAdapter pendingExpressAdapter = new PendingExpressAdapter(list);
        this.adapter = pendingExpressAdapter;
        this.recyclerView.setAdapter(pendingExpressAdapter);
        if (list.isEmpty()) {
            Toast.makeText(this, "没有待签收的快递", 0).show();
            finish();
        }
    }

    private void setupButton() {
        this.btnConfirm.setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.PendingExpressActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                PendingExpressActivity.this.m273lambda$setupButton$4$comsidutechexpressPendingExpressActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setupButton$4$com-sidutech-express-PendingExpressActivity, reason: not valid java name */
    /* synthetic */ void m273lambda$setupButton$4$comsidutechexpressPendingExpressActivity(View view) {
        final List<Long> selectedIds = this.adapter.getSelectedIds();
        if (!selectedIds.isEmpty()) {
            new Thread(new Runnable() { // from class: com.sidutech.express.PendingExpressActivity$$ExternalSyntheticLambda4
                @Override // java.lang.Runnable
                public final void run() {
                    PendingExpressActivity.this.m272lambda$setupButton$3$comsidutechexpressPendingExpressActivity(selectedIds);
                }
            }).start();
        } else {
            Toast.makeText(this, "请选择要签收的快递", 0).show();
        }
    }

    /* JADX INFO: renamed from: lambda$setupButton$3$com-sidutech-express-PendingExpressActivity, reason: not valid java name */
    /* synthetic */ void m272lambda$setupButton$3$comsidutechexpressPendingExpressActivity(final List list) {
        this.expressItemDao.bulkUpdateReceivedStatus(list, true);
        sendBroadcast(new Intent(ExpressWidgetProvider.ACTION_EXPRESS_UPDATE));
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.PendingExpressActivity$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                PendingExpressActivity.this.m271lambda$setupButton$2$comsidutechexpressPendingExpressActivity(list);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$setupButton$2$com-sidutech-express-PendingExpressActivity, reason: not valid java name */
    /* synthetic */ void m271lambda$setupButton$2$comsidutechexpressPendingExpressActivity(List list) {
        Toast.makeText(this, "已标记" + list.size() + "个快递为已签收", 0).show();
        reloadData();
    }

    private void reloadData() {
        new Thread(new Runnable() { // from class: com.sidutech.express.PendingExpressActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                PendingExpressActivity.this.m270lambda$reloadData$6$comsidutechexpressPendingExpressActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$reloadData$6$com-sidutech-express-PendingExpressActivity, reason: not valid java name */
    /* synthetic */ void m270lambda$reloadData$6$comsidutechexpressPendingExpressActivity() {
        final List<ExpressItem> allUnreceived = this.expressItemDao.getAllUnreceived();
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.PendingExpressActivity$$ExternalSyntheticLambda6
            @Override // java.lang.Runnable
            public final void run() {
                PendingExpressActivity.this.m269lambda$reloadData$5$comsidutechexpressPendingExpressActivity(allUnreceived);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$reloadData$5$com-sidutech-express-PendingExpressActivity, reason: not valid java name */
    /* synthetic */ void m269lambda$reloadData$5$comsidutechexpressPendingExpressActivity(List list) {
        this.adapter.updateItems(list);
        if (list.isEmpty()) {
            Toast.makeText(this, "没有待签收的快递", 0).show();
            finish();
        }
    }
}
