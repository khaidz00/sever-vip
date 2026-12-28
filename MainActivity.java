package com.minhkhai.servervip; // giữ đúng dòng package của project bạn

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        WebView web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true); // để lưu danh sách server

        // Link mở Roblox được chuyển ra ngoài cho điện thoại xử lý
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                try {
                    Intent intent = url.startsWith("intent:")
                            ? Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                            : new Intent(Intent.ACTION_VIEW, request.getUrl());
                    startActivity(intent);
                } catch (Exception e) {
                    // máy chưa cài Roblox
                }
                return true;
            }
        });

        // Cầu nối cho nút Dán
        web.addJavascriptInterface(new Object() {
            @JavascriptInterface
            public String paste() {
                ClipboardManager board = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                ClipData clip = board.getPrimaryClip();
                if (clip == null || clip.getItemCount() == 0) return "";
                CharSequence text = clip.getItemAt(0).coerceToText(MainActivity.this);
                return text == null ? "" : text.toString();
            }
        }, "AndroidClip");

        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }
}
