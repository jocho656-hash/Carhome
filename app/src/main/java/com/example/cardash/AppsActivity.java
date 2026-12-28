package com.example.cardash;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.TextView;
import java.util.List;

public class AppsActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        final List<ResolveInfo> apps = getPackageManager().queryIntentActivities(q, 0);
        apps.sort((x, y) -> x.loadLabel(getPackageManager()).toString()
                .compareToIgnoreCase(y.loadLabel(getPackageManager()).toString()));
        final float d = getResources().getDisplayMetrics().density;

        GridView grid = new GridView(this);
        grid.setBackgroundColor(Color.rgb(13, 15, 18));
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth((int) (110 * d));
        grid.setVerticalSpacing((int) (20 * d));
        grid.setPadding((int) (16 * d), (int) (16 * d), (int) (16 * d), (int) (16 * d));
        grid.setAdapter(new BaseAdapter() {
            public int getCount() { return apps.size(); }
            public Object getItem(int i) { return apps.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int i, View old, ViewGroup parent) {
                TextView t = old != null ? (TextView) old : new TextView(AppsActivity.this);
                ResolveInfo a = apps.get(i);
                Drawable icon = a.loadIcon(getPackageManager());
                int s = (int) (64 * d);
                icon.setBounds(0, 0, s, s);
                t.setCompoundDrawables(null, icon, null, null);
                t.setText(a.loadLabel(getPackageManager()));
                t.setTextColor(Color.WHITE);
                t.setGravity(Gravity.CENTER);
                t.setMaxLines(1);
                return t;
            }
        });
        grid.setOnItemClickListener((p, v, i, id) -> {
            String pkg = apps.get(i).activityInfo.packageName;
            if (MainActivity.blockedWhileDriving(this, pkg)) return;
            Intent start = getPackageManager().getLaunchIntentForPackage(pkg);
            if (start != null) startActivity(start);
        });
        setContentView(grid);
    }
}
