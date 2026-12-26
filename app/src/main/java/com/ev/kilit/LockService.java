package com.ev.kilit;
import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.graphics.PixelFormat;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;
public class LockService extends AccessibilityService {
  View overlay;
  String unlocked = "", shownFor = "";
  final BroadcastReceiver off = new BroadcastReceiver() {
    @Override public void onReceive(Context c, Intent i) { unlocked = ""; }
  };
  @Override protected void onServiceConnected() {
    registerReceiver(off, new IntentFilter(Intent.ACTION_SCREEN_OFF));
  }
  @Override public void onAccessibilityEvent(AccessibilityEvent e) {
    if (e.getPackageName() == null) return;
    String pkg = e.getPackageName().toString();
    if (pkg.equals(getPackageName()) || pkg.equals("com.android.systemui")) return;
    for (InputMethodInfo m : getSystemService(InputMethodManager.class).getEnabledInputMethodList())
      if (m.getPackageName().equals(pkg)) return;
    SharedPreferences p = getSharedPreferences("k", MODE_PRIVATE);
    if (p.getString("pin", "").isEmpty()) return;
    boolean lock = p.getStringSet("apps", new HashSet<>()).contains(pkg)
        || pkg.equals("com.android.settings") || pkg.contains("packageinstaller");
    if (pkg.equals(unlocked)) return;
    unlocked = "";
    if (lock) show(pkg, p.getString("pin", "")); else hide();
  }
  void show(String pkg, String pin) {
    shownFor = pkg;
    if (overlay != null) return;
    LinearLayout l = Ui.column(this);
    EditText field = Ui.pin(this, "PIN");
    l.addView(field);
    l.addView(Ui.button(this, "Aç", () -> {
      if (field.getText().toString().equals(pin)) { unlocked = shownFor; hide(); }
      else field.setText("");
    }));
    l.addView(Ui.button(this, "Ana ekrana dön", () -> { hide(); performGlobalAction(GLOBAL_ACTION_HOME); }));
    WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-1, -1,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY, 0, PixelFormat.OPAQUE);
    getSystemService(WindowManager.class).addView(l, lp);
    overlay = l;
  }
  void hide() {
    if (overlay == null) return;
    getSystemService(WindowManager.class).removeView(overlay);
    overlay = null;
  }
  @Override public void onInterrupt() {}
  @Override public void onDestroy() { hide(); super.onDestroy(); }
}
