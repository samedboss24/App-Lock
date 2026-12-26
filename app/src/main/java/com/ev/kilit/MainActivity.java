package com.ev.kilit;
import android.app.Activity;
import android.content.*;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import java.util.*;
public class MainActivity extends Activity {
  SharedPreferences p;
  @Override protected void onStart() {
    super.onStart();
    p = getSharedPreferences("k", MODE_PRIVATE);
    if (p.getString("pin", "").isEmpty()) setup(); else gate();
  }
  void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
  void setup() {
    LinearLayout l = Ui.column(this);
    EditText e = Ui.pin(this, "Yeni PIN (en az 4 rakam)");
    l.addView(e);
    l.addView(Ui.button(this, "Kaydet", () -> {
      String s = e.getText().toString();
      if (s.length() < 4) { toast("En az 4 rakam"); return; }
      p.edit().putString("pin", s).apply();
      list();
    }));
    setContentView(l);
  }
  void gate() {
    LinearLayout l = Ui.column(this);
    EditText e = Ui.pin(this, "PIN");
    l.addView(e);
    l.addView(Ui.button(this, "Gir", () -> {
      if (e.getText().toString().equals(p.getString("pin", ""))) list(); else toast("Yanlış PIN");
    }));
    setContentView(l);
  }
  void list() {
    LinearLayout l = Ui.column(this);
    l.addView(Ui.button(this, "Erişilebilirlik iznini aç", () ->
        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
    Set<String> locked = new HashSet<>(p.getStringSet("apps", new HashSet<>()));
    Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
    List<ResolveInfo> apps = getPackageManager().queryIntentActivities(i, 0);
    apps.sort(Comparator.comparing(r -> r.loadLabel(getPackageManager()).toString()));
    for (ResolveInfo r : apps) {
      String pkg = r.activityInfo.packageName;
      if (pkg.equals(getPackageName())) continue;
      CheckBox c = new CheckBox(this);
      c.setText(r.loadLabel(getPackageManager()));
      c.setTextColor(0xFFFFFFFF);
      c.setChecked(locked.contains(pkg));
      c.setOnCheckedChangeListener((b, on) -> {
        if (on) locked.add(pkg); else locked.remove(pkg);
        p.edit().putStringSet("apps", new HashSet<>(locked)).apply();
      });
      l.addView(c);
    }
    ScrollView s = new ScrollView(this);
    s.addView(l);
    setContentView(s);
  }
}
