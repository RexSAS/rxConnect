package com.andrea.rxconnect;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

/** What Charlie (the assistant in rxManager, on this phone) can do here: who's in the room, and the widget's messages. Nobody else can call it. */
public class Charlie extends ContentProvider {
    private static final String MANAGER = "com.andrea.rxmanager",
            MANAGER_CERT = "0a352c22d6aab44b9682e547fef8e9f4d08829ad7a7c95a8eb1c716c67ab7a66"; // SHA-256 of the certificate it's signed with

    @Override public Bundle call(String method, String arg, Bundle extras) {
        if (Build.VERSION.SDK_INT < 28 || !MANAGER.equals(getCallingPackage())
                || !getContext().getPackageManager().hasSigningCertificate(MANAGER, bytes(MANAGER_CERT), PackageManager.CERT_INPUT_SHA256))
            throw new SecurityException("Only for rxManager");
        SharedPreferences p = Widgets.prefs(getContext());
        String who = p.getString("partner", ""), text;
        if (who.isEmpty()) who = "The other person";
        if (p.getString("hash", "").isEmpty()) text = "No room yet: the user has to join one in rxConnect first";
        else if ("status".equals(method)) text = who + (p.getBoolean("here", false) ? " is in the room now" : " is not in the room");
        else if ("nudge".equals(method) || "think".equals(method) || "call".equals(method))
            text = !Widgets.send(getContext(), method) ? "Not sent: the push server can't be reached"
                    : "Sent to " + who + ("call".equals(method) ? ". The user still has to open rxConnect and join the room" : "");
        else text = "This version of rxConnect can't do that";
        Bundle b = new Bundle();
        b.putString("text", text);
        return b;
    }

    private static byte[] bytes(String hex) {
        byte[] b = new byte[hex.length() / 2];
        for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(hex.substring(2 * i, 2 * i + 2), 16);
        return b;
    }

    // Only call() is used.
    @Override public boolean onCreate() { return true; }
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
