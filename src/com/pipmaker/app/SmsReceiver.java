package com.pipmaker.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.telephony.SmsMessage;

/** Copies texts from approved contacts into the mailbox. Everyone else is ignored. */
public class SmsReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        SharedPreferences p = Gate.prefs(c);
        if (!p.getBoolean("messages", false)) return;   // off unless a grown-up switched it on
        Bundle extras = intent.getExtras();
        if (extras == null) return;
        Object[] pdus = (Object[]) extras.get("pdus");
        if (pdus == null) return;
        String from = null;
        StringBuilder text = new StringBuilder();   // long texts arrive in pieces
        for (Object pdu : pdus) {
            SmsMessage m = SmsMessage.createFromPdu((byte[]) pdu);
            if (m == null || m.getOriginatingAddress() == null) continue;
            from = m.getOriginatingAddress();
            if (m.getMessageBody() != null) text.append(m.getMessageBody());
        }
        if (from == null || text.length() == 0) return;
        for (int i = 0; i < 5; i++) {
            String number = p.getString("number" + i, "");
            if (number.length() > 0 && Mail.sameNumber(number, from)) {
                Mail.add(c, p.getString("name" + i, "Friend"), Mail.clean(text.toString()), true);
                return;
            }
        }
    }
}
