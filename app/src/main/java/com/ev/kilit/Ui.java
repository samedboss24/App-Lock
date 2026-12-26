package com.ev.kilit;
import android.content.Context;
import android.text.InputType;
import android.widget.*;
class Ui {
  static LinearLayout column(Context c) {
    LinearLayout l = new LinearLayout(c);
    l.setOrientation(LinearLayout.VERTICAL);
    l.setPadding(48, 160, 48, 96);
    l.setBackgroundColor(0xFF101418);
    return l;
  }
  static EditText pin(Context c, String hint) {
    EditText e = new EditText(c);
    e.setHint(hint);
    e.setTextColor(0xFFFFFFFF); e.setHintTextColor(0xFFAAAAAA);
    e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
    return e;
  }
  static Button button(Context c, String t, Runnable r) {
    Button b = new Button(c);
    b.setText(t);
    b.setOnClickListener(v -> r.run());
    return b;
  }
}
