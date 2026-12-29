package com.pipmaker.app;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

/** Copyright and thank-yous. */
public class CreditsActivity extends BaseActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout list = Ui.box(this, true);
        int pad = Ui.dp(this, 20);
        list.setPadding(pad, pad, pad, pad);
        String version = "";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) {
            // the number is only decoration
        }
        list.addView(Ui.text(this, "Pip Maker " + version, 34, Pen.TITLE));
        list.addView(Ui.text(this, "\u00a9 2026 " + SplashActivity.STUDIO, 22, Pen.ROUND));
        add(list, "Source code", "You can find the source code on GitHub:\ngithub.com/AndroidUser5009/Pip-Maker");
        add(list, "Icons", "Material Icons by Google, \"round\" style, used under the Apache License, Version 2.0. "
                + "The shapes were converted to drawing commands for this app.");
        Button license = new Button(this);
        license.setText("Read the Apache License 2.0");
        license.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { license(); }
        });
        list.addView(license);
        add(list, "Fonts (each belongs to its owner, and is not covered by the copyright above)",
                "Ed Gothic: \u00a92004 House Industries/Brand Design Co., Inc. All Rights Reserved. Ed Gothic is a trademark "
                + "of House Industries. Designers: Ed Benguiat, Ken Barber.\n\n"
                + "VAG Rounded: Copyright \u00a9 1989 Adobe Systems Incorporated. All Rights Reserved.\n\n"
                + "Flexure: Typeface \u00a9 1993 T26, Chicago, Illinois. Designer: Stephen Farrell. "
                + "Data Copyright \u00a9 1995 Microsoft Corporation. All rights reserved.");
        add(list, "Songs", "\"This Old Man\", \"The Muffin Man\", \"Twinkle Twinkle Little Star\" and \"Row, Row, Row "
                + "Your Boat\", \"Frere Jacques\", \"The More We Get Together\", \"Old MacDonald\", \"London Bridge\" and "
                + "\"Mary Had a Little Lamb\" are older songs, newly played for this app. \"Clap With Pip\", the background music "
                + "and the sound effects were made for this app.");
        add(list, "Built with", "Java and the Android platform. Android is a trademark of Google LLC.");
        add(list, "Thank you", "To every young artist who gives a Pip a home.");
        Button back = new Button(this);
        back.setText("Back");
        back.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { finish(); }
        });
        list.addView(back);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFFFFFFF);
        scroll.addView(list);
        setContentView(scroll);
    }

    private void add(LinearLayout list, String title, String body) {
        TextView t = Ui.text(this, title, 19, Pen.ROUND);
        t.setPadding(0, Ui.dp(this, 16), 0, Ui.dp(this, 4));
        list.addView(t);
        TextView b = new TextView(this);
        b.setText(body);
        b.setTextColor(0xFF333344);
        b.setTextSize(15);
        b.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
        list.addView(b);
    }

    private void license() {
        StringBuilder s = new StringBuilder();
        try {
            InputStream in = getAssets().open("licenses/apache-2.0.txt");
            try {
                BufferedReader r = new BufferedReader(new InputStreamReader(in, "UTF-8"));
                String line;
                while ((line = r.readLine()) != null) s.append(line.trim()).append('\n');
            } finally {
                in.close();
            }
        } catch (IOException e) {
            s.append("http://www.apache.org/licenses/LICENSE-2.0");
        }
        new AlertDialog.Builder(this).setTitle("Apache License 2.0").setMessage(s).setPositiveButton("OK", null).show();
    }
}
