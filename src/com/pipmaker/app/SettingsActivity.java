package com.pipmaker.app;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

/** Volumes for everyone; time limits, calls and messages for grown-ups only. */
public class SettingsActivity extends BaseActivity {
    private static final int[] MINUTES = {0, 15, 30, 45, 60, 90, 120};
    private static final int[] BEDTIMES = {-1, 18, 19, 20, 21, 22};

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout list = Ui.box(this, true);
        int pad = Ui.dp(this, 16);
        list.setPadding(pad, pad, pad, pad);
        list.addView(Ui.text(this, "Settings", 34, Pen.TITLE));
        slider(list, "Music", 0);
        slider(list, "Sound effects", 1);
        slider(list, "Pip voice and talking", 2);
        LinearLayout row = Ui.box(this, false);
        row.addView(button(Icons.HOME, "Back", new Runnable() { public void run() { finish(); } }), Ui.weight(false));
        Ui.Button time = button(Icons.SCHEDULE, "Time limits", new Runnable() {
            public void run() { grownUp(new Runnable() { public void run() { timeLimits(); } }); }
        });
        Ui.Button calls = button(Icons.LOCK, "Calls & mail", new Runnable() {
            public void run() {
                grownUp(new Runnable() {
                    public void run() { go(new Intent(SettingsActivity.this, ParentActivity.class)); }
                });
            }
        });
        Ui.Button effects = button(Icons.LAYERS, "Effects", new Runnable() { public void run() { effects(); } });
        Ui.Button about = button(Icons.INFO, "About", new Runnable() { public void run() { about(); } });
        Ui.Button player = button(Icons.MOOD, "Player", new Runnable() {
            public void run() {
                grownUp(new Runnable() {
                    public void run() {
                        go(new Intent(SettingsActivity.this, SetupActivity.class).putExtra(SetupActivity.EDIT, true));
                    }
                });
            }
        });
        Ui.Button guide = button(Icons.FAVORITE, "Parents guide", new Runnable() {
            public void run() {
                grownUp(new Runnable() {
                    public void run() { go(new Intent(SettingsActivity.this, ParentGuideActivity.class)); }
                });
            }
        });
        guide.tint = 0xFFFF4D6D;
        time.tint = 0xFFFF8A2A; calls.tint = 0xFF2FA84F; effects.tint = 0xFF8A4FE0;
        for (Ui.Button b : new Ui.Button[]{guide, player, time, calls, effects, about}) row.addView(b, Ui.weight(false));
        list.addView(row, new LinearLayout.LayoutParams(-1, Ui.dp(this, 92)));
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(0xFFDDF1FF);
        scroll.addView(list);
        setContentView(scroll);
        Ui.popIn(row);
    }

    private Ui.Button button(int icon, String label, Runnable r) { return new Ui.Button(this, icon, label, null, r); }

    private void grownUp(Runnable r) { Gate.open(this, r); }

    private void slider(LinearLayout list, String label, final int which) {
        TextView t = Ui.text(this, label, 18, Pen.ROUND);
        list.addView(t);
        SeekBar s = new SeekBar(this);
        s.setMax(10);
        s.setProgress(Math.round((which == 0 ? Settings.music : which == 1 ? Settings.sound : Settings.dialog) * 10));
        s.setContentDescription(label + " volume");
        s.setPadding(Ui.dp(this, 24), Ui.dp(this, 6), Ui.dp(this, 24), Ui.dp(this, 10));
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int v, boolean fromUser) {
                if (which == 0) { Settings.music = v / 10f; Music.update(); }
                else if (which == 1) Settings.sound = v / 10f;
                else Settings.dialog = v / 10f;
            }
            public void onStartTrackingTouch(SeekBar bar) { }
            public void onStopTrackingTouch(SeekBar bar) {
                Settings.save(SettingsActivity.this);
                Ui.play(which == 2 ? Ui.HELLO : Ui.POP);   // a sample at the new volume
            }
        });
        list.addView(s);
    }

    private void timeLimits() {
        String[] items = {"Play time each day", "Bedtime (play stops until 7 in the morning)"};
        int max = Limits.allowedMinutes(this);
        ask("Played today: " + Limits.usedSeconds(this) / 60 + " min" + (max > 0 ? " of " + max : ""))
                .setItems(items, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) { if (w == 0) playTime(); else bedtime(); }
                }).setNegativeButton("Done", null).show();
    }

    private void playTime() {
        String[] names = {"No limit", "15 minutes", "30 minutes", "45 minutes", "1 hour", "1\u00bd hours", "2 hours"};
        int now = Settings.prefs(this).getInt("minutes", 0), at = 0;
        for (int i = 0; i < MINUTES.length; i++) if (MINUTES[i] == now) at = i;
        ask("Play time each day").setSingleChoiceItems(names, at, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) {
                Settings.prefs(SettingsActivity.this).edit().putInt("minutes", MINUTES[w]).remove("extra")
                        .remove("pass").commit();
                d.dismiss();
            }
        }).show();
    }

    private void bedtime() {
        String[] names = {"No bedtime", "6 pm", "7 pm", "8 pm", "9 pm", "10 pm"};
        int now = Settings.prefs(this).getInt("bedFrom", -1), at = 0;
        for (int i = 0; i < BEDTIMES.length; i++) if (BEDTIMES[i] == now) at = i;
        ask("Bedtime starts at").setSingleChoiceItems(names, at, new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface d, int w) {
                Settings.prefs(SettingsActivity.this).edit().putInt("bedFrom", BEDTIMES[w]).remove("pass").commit();
                d.dismiss();
            }
        }).show();
    }

    private void effects() {
        ask("Bubbles, bounces and smooth edges").setSingleChoiceItems(
                new String[]{"Best for this device", "Fewer (if it feels slow)"}, Settings.fewerEffects ? 1 : 0,
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        Settings.fewerEffects = w == 1;
                        Settings.save(SettingsActivity.this);
                        Tier.detect(SettingsActivity.this);
                        d.dismiss();
                    }
                }).show();
    }

    private void about() {
        String version = "";
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ignored) {
            // the name is only decoration
        }
        new android.app.AlertDialog.Builder(this).setTitle("Pip Maker " + version).setMessage(
                "Paint, talk to and make homes for your Pips. For ages 4 to 8.\n\n"
                + "No internet permission and no ads. Pictures and voice stay on this device.\n"
                + "Calls and texts go through your phone carrier and only to approved contacts.\n\n"
                + "Your Pip can say " + java.text.NumberFormat.getIntegerInstance().format(Replies.total())
                + " different things, and there are 215,000,000 surprise looks.\n\n"
                + "\u00a9 2026 " + SplashActivity.STUDIO)
                .setNeutralButton("Credits", new android.content.DialogInterface.OnClickListener() {
                    public void onClick(android.content.DialogInterface d, int w) {
                        go(new Intent(SettingsActivity.this, CreditsActivity.class));
                    }
                }).setPositiveButton("OK", null).show();
    }
}
