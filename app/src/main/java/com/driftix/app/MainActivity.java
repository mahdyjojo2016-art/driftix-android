package com.driftix.app;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.print.PrintManager;
import android.text.InputType;
import android.webkit.*;
import android.widget.*;

public class MainActivity extends Activity {
    WebView web;
    SharedPreferences sp;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        sp = getSharedPreferences("driftix", 0);
        String url = sp.getString("url", "");
        if (url.isEmpty()) askAddress(""); else open(url);
    }

    void askAddress(String old) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(48, 120, 48, 48);
        TextView t = new TextView(this);
        t.setText("Driftix\n\nEnter the server address.\nIt is shown by show-address.bat on the shop computer.");
        t.setTextSize(18);
        EditText e = new EditText(this);
        e.setHint("192.168.0.102:3000");
        e.setText(old);
        e.setSingleLine(true);
        e.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        Button ok = new Button(this);
        ok.setText("OK");
        l.addView(t); l.addView(e); l.addView(ok);
        setContentView(l);
        ok.setOnClickListener(v -> {
            String a = e.getText().toString().trim();
            if (a.isEmpty()) return;
            if (!a.startsWith("http")) a = "http://" + a;
            sp.edit().putString("url", a).apply();
            open(a);
        });
    }

    void open(String url) {
        web = new WebView(this);
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface public void print() {
                runOnUiThread(() -> ((PrintManager) getSystemService(PRINT_SERVICE))
                    .print("Driftix", web.createPrintDocumentAdapter("Driftix"), null));
            }
        }, "AndroidPrint");
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView v, String u) {
                v.evaluateJavascript("window.print=function(){AndroidPrint.print()}", null);
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError err) {
                if (r.isForMainFrame()) askAddress(sp.getString("url", ""));
            }
        });
        web.loadUrl(url);
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
