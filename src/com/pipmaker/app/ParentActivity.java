package com.pipmaker.app;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.TrafficStats;
import android.os.Build;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;

/** Contacts, PIN and daily call limit. Only reachable through the grown-up gate. */
public class ParentActivity extends BaseActivity {
    private final EditText[] names = new EditText[5], numbers = new EditText[5];
    private EditText pin, limit, textLimit;
    private android.widget.CheckBox messages;
    private android.widget.CheckBox typing;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
        SharedPreferences p = Gate.prefs(this);
        LinearLayout list = Ui.box(this, true);
        int pad = Ui.dp(this, 20);
        list.setPadding(pad, pad, pad, pad);
        list.addView(title("Approved contacts (up to 5)"));
        for (int i = 0; i < 5; i++) {
            LinearLayout row = Ui.box(this, false);
            names[i] = field("Name " + (i + 1), p.getString("name" + i, ""), InputType.TYPE_TEXT_FLAG_CAP_WORDS
                    | InputType.TYPE_CLASS_TEXT, 12);
            numbers[i] = field("Phone number", p.getString("number" + i, ""), InputType.TYPE_CLASS_PHONE, 20);
            row.addView(names[i], new LinearLayout.LayoutParams(0, -2, 1));
            row.addView(numbers[i], new LinearLayout.LayoutParams(0, -2, 1.4f));
            list.addView(row);
        }
        list.addView(note("Microphone: used only on the Talk screen. Sound is handled on this device and never saved. "
                + "To turn it off, use this app's permissions in the device settings (Android 6 and up)."));
        list.addView(title("Calls allowed per day (0 = no limit)"));
        limit = field("5", String.valueOf(p.getInt("limit", 5)), InputType.TYPE_CLASS_NUMBER, 2);
        list.addView(limit);
        messages = new android.widget.CheckBox(this);
        messages.setText("Allow text messages with these contacts");
        messages.setTextColor(0xFF223355);
        messages.setChecked(p.getBoolean("messages", false));
        list.addView(title("Mailbox"));
        list.addView(messages);
        typing = new android.widget.CheckBox(this);
        typing.setText("Ages 6 to 8: let my child type their own letters");
        typing.setTextColor(0xFF223355);
        typing.setChecked(p.getBoolean("typing", true));
        list.addView(typing);
        list.addView(note("Ages 4 and 5 send ready-made phrases only. Ages 6 to 8 can also type, with a filter for unkind words and private "
                + "details; no filter catches everything, so read along now and then. Texts from these numbers appear in the mailbox "
                + "(they also stay in your normal texting app). Carrier message charges may apply. Android 13 and up "
                + "may first need: device settings > Apps > Pip Maker > menu > Allow restricted settings."));
        list.addView(title("Messages sent per day (0 = no limit)"));
        textLimit = field("5", String.valueOf(p.getInt("textLimit", 5)), InputType.TYPE_CLASS_NUMBER, 2);
        list.addView(textLimit);
        Button texting = new Button(this);
        texting.setText("Allow texting on this device");
        texting.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= 23
                        && checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.SEND_SMS, Manifest.permission.RECEIVE_SMS}, 3);
                } else {
                    Toast.makeText(ParentActivity.this, "Already allowed.", Toast.LENGTH_SHORT).show();
                }
            }
        });
        list.addView(texting);
        list.addView(title(p.contains("pin") ? "New PIN (leave empty to keep yours)" : "Set a 4-digit PIN (recommended)"));
        pin = field("PIN", "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD, 4);
        list.addView(pin);

        long sent = TrafficStats.getUidTxBytes(android.os.Process.myUid());
        long got = TrafficStats.getUidRxBytes(android.os.Process.myUid());
        list.addView(note("Data: this app has no internet permission, so it cannot use your mobile data."
                + (sent >= 0 && got >= 0 ? " Measured since restart: " + (sent + got) + " bytes." : "")
                + "\nCalls are ordinary carrier calls; your plan's minutes and Wi-Fi calling settings apply."
                + "\nThis toy phone is NOT for emergencies. Teach your child to use a real phone for those."));

        Button allow = new Button(this);
        allow.setText("Allow real phone calls");
        allow.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (Build.VERSION.SDK_INT >= 23
                        && checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, 1);
                } else {
                    Toast.makeText(ParentActivity.this, "Already allowed.", Toast.LENGTH_SHORT).show();
                }
            }
        });
        list.addView(allow);
        Button save = new Button(this);
        save.setText("Save");
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { save(); }
        });
        list.addView(save);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFFFFFFF);
        scroll.addView(list);
        setContentView(scroll);
    }

    private TextView title(String s) {
        TextView t = Ui.text(this, s, 20, Pen.ROUND);
        t.setGravity(android.view.Gravity.LEFT);
        t.setPadding(0, Ui.dp(this, 14), 0, 0);
        return t;
    }

    private TextView note(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextColor(0xFF333344);
        t.setPadding(0, Ui.dp(this, 14), 0, Ui.dp(this, 14));
        return t;
    }

    private EditText field(String hint, String value, int type, int max) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        e.setInputType(type);
        e.setSingleLine(true);
        if ((type & InputType.TYPE_NUMBER_VARIATION_PASSWORD) != 0 && (type & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER) {
            e.setTransformationMethod(android.text.method.PasswordTransformationMethod.getInstance());
        }
        e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        return e;
    }

    private void save() {
        String newPin = pin.getText().toString();
        if (newPin.length() > 0 && newPin.length() < 4) {
            Toast.makeText(this, "A PIN needs 4 digits.", Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences.Editor e = Gate.prefs(this).edit();
        for (int i = 0; i < 5; i++) {
            // digits and a leading + only, so no hidden phone codes can be stored
            String raw = numbers[i].getText().toString();
            String clean = (raw.trim().startsWith("+") ? "+" : "") + raw.replaceAll("[^0-9]", "");
            String name = names[i].getText().toString().trim();
            if (clean.length() > 0 && name.length() == 0) name = "Friend " + (i + 1);
            e.putString("name" + i, name).putString("number" + i, clean.equals("+") ? "" : clean);
        }
        int max = 5;
        try {
            max = Integer.parseInt(limit.getText().toString());
        } catch (NumberFormatException ignored) {
            // keep the usual limit
        }
        e.putInt("limit", max);
        int texts = 5;
        try {
            texts = Integer.parseInt(textLimit.getText().toString());
        } catch (NumberFormatException ignored) {
            // keep the usual limit
        }
        e.putInt("textLimit", texts).putBoolean("messages", messages.isChecked())
                .putBoolean("typing", typing.isChecked());
        if (newPin.length() == 4) e.putString("pin", Gate.hash(newPin));
        e.commit();
        Ui.play(Ui.YAY);
        finish();
    }
}
