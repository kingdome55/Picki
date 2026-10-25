package com.sidutech.express;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.sidutech.express.adapter.AddressOrderAdapter;
import com.sidutech.express.dao.ExpressItemDao;
import com.sidutech.express.util.OrderUtil;
import com.sidutech.express.util.UserInfoUtil;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes2.dex */
public class AddressOrderActivity extends AppCompatActivity implements AddressOrderAdapter.OnItemMoveListener {
    private AddressOrderAdapter adapter;
    private List<String> addressList = new ArrayList();
    private ExpressItemDao dao;
    private RecyclerView recyclerView;

    @Override // com.sidutech.express.adapter.AddressOrderAdapter.OnItemMoveListener
    public void onItemMove(int fromPosition, int toPosition) {
    }

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_address_order);
        this.dao = ExpressItemDao.getInstance(this);
        RecyclerView recyclerView = (RecyclerView) findViewById(R.id.rv_address_order);
        this.recyclerView = recyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadAddresses();
        ((TextView) findViewById(R.id.btn_save_order)).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.AddressOrderActivity$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AddressOrderActivity.this.m115lambda$onCreate$0$comsidutechexpressAddressOrderActivity(view);
            }
        });
        findViewById(R.id.btnBack).setOnClickListener(new View.OnClickListener() { // from class: com.sidutech.express.AddressOrderActivity$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                AddressOrderActivity.this.m116lambda$onCreate$1$comsidutechexpressAddressOrderActivity(view);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$onCreate$0$com-sidutech-express-AddressOrderActivity, reason: not valid java name */
    /* synthetic */ void m115lambda$onCreate$0$comsidutechexpressAddressOrderActivity(View view) {
        saveOrder();
    }

    /* JADX INFO: renamed from: lambda$onCreate$1$com-sidutech-express-AddressOrderActivity, reason: not valid java name */
    /* synthetic */ void m116lambda$onCreate$1$comsidutechexpressAddressOrderActivity(View view) {
        finish();
    }

    private void loadAddresses() {
        new Thread(new Runnable() { // from class: com.sidutech.express.AddressOrderActivity$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                AddressOrderActivity.this.m114lambda$loadAddresses$3$comsidutechexpressAddressOrderActivity();
            }
        }).start();
    }

    /* JADX INFO: renamed from: lambda$loadAddresses$3$com-sidutech-express-AddressOrderActivity, reason: not valid java name */
    /* synthetic */ void m114lambda$loadAddresses$3$comsidutechexpressAddressOrderActivity() {
        final ArrayList arrayList;
        List<String> allDistinctAddresses = this.dao.getAllDistinctAddresses();
        List<String> addressOrder = OrderUtil.getAddressOrder(this);
        if (addressOrder != null && !addressOrder.isEmpty()) {
            arrayList = new ArrayList();
            for (String str : addressOrder) {
                if (allDistinctAddresses.contains(str)) {
                    arrayList.add(str);
                }
            }
            for (String str2 : allDistinctAddresses) {
                if (!addressOrder.contains(str2)) {
                    arrayList.add(str2);
                }
            }
        } else {
            arrayList = new ArrayList(allDistinctAddresses);
        }
        runOnUiThread(new Runnable() { // from class: com.sidutech.express.AddressOrderActivity$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                AddressOrderActivity.this.m113lambda$loadAddresses$2$comsidutechexpressAddressOrderActivity(arrayList);
            }
        });
    }

    /* JADX INFO: renamed from: lambda$loadAddresses$2$com-sidutech-express-AddressOrderActivity, reason: not valid java name */
    /* synthetic */ void m113lambda$loadAddresses$2$comsidutechexpressAddressOrderActivity(List list) {
        this.addressList.clear();
        this.addressList.addAll(list);
        AddressOrderAdapter addressOrderAdapter = new AddressOrderAdapter(this.addressList, this);
        this.adapter = addressOrderAdapter;
        this.recyclerView.setAdapter(addressOrderAdapter);
        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(this, 1);
        dividerItemDecoration.setDrawable(ContextCompat.getDrawable(this, R.drawable.divider_line));
        this.recyclerView.addItemDecoration(dividerItemDecoration);
        setupDragAndDrop();
    }

    private void setupDragAndDrop() {
        new ItemTouchHelper(new ItemTouchHelper.Callback() { // from class: com.sidutech.express.AddressOrderActivity.1
            @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
            }

            @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
            public int getMovementFlags(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder) {
                return makeMovementFlags(3, 0);
            }

            @Override // androidx.recyclerview.widget.ItemTouchHelper.Callback
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                int adapterPosition = viewHolder.getAdapterPosition();
                int adapterPosition2 = target.getAdapterPosition();
                if (AddressOrderActivity.this.adapter == null) {
                    return true;
                }
                AddressOrderActivity.this.adapter.onItemMove(adapterPosition, adapterPosition2);
                return true;
            }
        }).attachToRecyclerView(this.recyclerView);
    }

    private boolean saving = false;

    private void saveOrder() {
        if (this.saving) {
            return;
        }
        this.saving = true;
        if (!UserInfoUtil.isValidVip(this) && !UserInfoUtil.isValidUltra(this)) {
            Toast.makeText(this, "只有会员才能自定义站点顺序，请开通会员", 0).show();
            return;
        }
        OrderUtil.saveAddressOrder(this, this.addressList);
        Toast.makeText(this, "顺序已保存", Toast.LENGTH_SHORT).show();
        finish();
    }
}
