package com.pipmaker.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Asked the first time: the player's name and age. */
public class SetupActivity extends BaseActivity {
    static final String EDIT = "edit";
    private EditText name;
    private int age;
    private final Ui.Button[] ages = new Ui.Button[5];
    private TextView explain;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout list = Ui.box(this, true);
        int pad = Ui.dp(this, 14);
        list.setPadding(pad, pad, pad, pad);
        list.addView(Ui.text(this, "Who is playing?", 32, Pen.TITLE));
        list.addView(Ui.text(this, "Grown-ups: type your child's first name, then tap their age.", 16, Pen.ROUND));
        name = new EditText(this);
        name.setHint("First name");
        name.setText(state != null ? state.getString("name") : Profile.name(this));
        name.setSingleLine(true);
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        name.setImeOptions(EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_ACTION_DONE);
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(12)});
        name.setTextColor(0xFF223355);
        list.addView(name);
        LinearLayout row = Ui.box(this, false);
        for (int i = 0; i < 5; i++) {
            final int n = i + 4;
            ages[i] = new Ui.Button(this, Icons.CIRCLE, "Age " + n, null, new Runnable() {
                public void run() { pick(n); }
            });
            row.addView(ages[i], Ui.weight(false));
        }
        list.addView(row, new LinearLayout.LayoutParams(-1, Ui.dp(this, 80)));
        explain = Ui.text(this, "Ages 4 and 5 use safe chat. Ages 6 to 8 may also type, with a word filter.", 15, Pen.ROUND);
        list.addView(explain);
        Ui.Button go = new Ui.Button(this, Icons.CHECK, "Let's play!", null, new Runnable() {
            public void run() { done(); }
        });
        go.tint = 0xFF2FA84F;
        list.addView(go, new LinearLayout.LayoutParams(-1, Ui.dp(this, 80)));
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFDDF1FF);
        scroll.addView(list);
        setContentView(scroll);
        int was = state != null ? state.getInt("age") : Profile.isSet(this) ? Profile.age(this) : 0;
        if (was >= 4) pick(was);
    }

    private void pick(int n) {
        age = n;
        for (int i = 0; i < 5; i++) {
            ages[i].chosen = i + 4 == n;
            ages[i].invalidate();
        }
        explain.setText(n < 6 ? "Age " + n + ": safe chat only (ready-made words)."
                : "Age " + n + ": may type their own words, with a filter. A grown-up check comes next.");
    }

    private void done() {
        final String n = name.getText().toString().trim();
        if (n.length() == 0 || age == 0) {
            Ui.play(Ui.NOPE);
            Toast.makeText(this, "Type a name and tap an age.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (WordFilter.check(n) != WordFilter.OK) {
            Ui.play(Ui.NOPE);
            Toast.makeText(this, WordFilter.NO_NO, Toast.LENGTH_SHORT).show();
            return;
        }
        Runnable keep = new Runnable() {
            public void run() {
                Profile.save(SetupActivity.this, n, age);
                if (!getIntent().getBooleanExtra(EDIT, false)) {
                    startActivity(new Intent(SetupActivity.this, HomeActivity.class));
                }
                Ui.play(Ui.YAY);
                finish();
            }
        };
        if (age >= 6) Gate.open(this, keep);   // free typing needs a grown-up's yes
        else keep.run();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("name", name.getText().toString());
        out.putInt("age", age);
    }
}
