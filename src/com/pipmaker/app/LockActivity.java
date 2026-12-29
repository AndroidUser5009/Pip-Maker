package com.pipmaker.app;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Shown when play time is over. The approved-contact phone and mailbox stay reachable. */
public class LockActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = Ui.box(this, true);
        root.setBackgroundColor(0xFF232452);
        TextView t = Ui.text(this, Limits.reason(this) == null ? "Let's play!" : Limits.reason(this), 36, Pen.TITLE);
        t.setTextColor(0xFFFFFFFF);
        root.addView(t, new LinearLayout.LayoutParams(-1, 0, 2));
        LinearLayout row = Ui.box(this, false);
        row.setPadding(Ui.dp(this, 80), 0, Ui.dp(this, 80), Ui.dp(this, 30));
        row.addView(new Ui.Button(this, Icons.PHONE, "Phone", null, new Runnable() {
            public void run() { go(new Intent(LockActivity.this, PhoneActivity.class)); }
        }), Ui.weight(false));
        row.addView(new Ui.Button(this, Icons.MAIL, "Mail", null, new Runnable() {
            public void run() { go(new Intent(LockActivity.this, MailActivity.class)); }
        }), Ui.weight(false));
        row.addView(new Ui.Button(this, Icons.LOCK, "15 more", null, new Runnable() {
            public void run() {
                Gate.open(LockActivity.this, new Runnable() {
                    public void run() { Limits.more(LockActivity.this); finish(); }
                });
            }
        }), Ui.weight(false));
        root.addView(row, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Limits.reason(this) == null) finish();
    }

    @Override public void onBackPressed() { moveTaskToBack(true); }
}
