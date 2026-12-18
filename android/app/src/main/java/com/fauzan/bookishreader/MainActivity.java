package com.fauzan.bookishreader;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import com.getcapacitor.BridgeActivity;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class MainActivity extends BridgeActivity {
    private Uri pendingPdfUri = null;
    private String pendingPdfName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        handleIncomingIntent(getIntent(), false);

        if (getBridge() != null && getBridge().getWebView() != null) {
            getBridge().getWebView().addJavascriptInterface(new PdfIntentBridge(), "AndroidPdfBridge");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        notifyWebResume();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            notifyWebResume();
        }
    }

    private void notifyWebResume() {
        if (getBridge() != null && getBridge().getWebView() != null) {
            WebView webView = getBridge().getWebView();
            webView.post(() -> webView.evaluateJavascript(
                "window.onAndroidAppResume && window.onAndroidAppResume();", null
            ));
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent(intent, true);
    }

    private void handleIncomingIntent(Intent intent, boolean notifyWeb) {
        if (intent == null) return;
        String action = intent.getAction();
        Uri data = intent.getData();
        if (Intent.ACTION_VIEW.equals(action) && data != null) {
            pendingPdfUri = data;
            pendingPdfName = resolveFileName(data);
            if (notifyWeb && getBridge() != null && getBridge().getWebView() != null) {
                WebView webView = getBridge().getWebView();
                webView.post(() -> webView.evaluateJavascript(
                    "window.onAndroidPdfReady && window.onAndroidPdfReady();", null
                ));
            }
        }
    }

    private String resolveFileName(Uri uri) {
        String name = "Dokumen.pdf";
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    String found = cursor.getString(idx);
                    if (found != null && !found.trim().isEmpty()) {
                        name = found;
                    }
                }
            }
        } catch (Exception ignored) {
            String last = uri.getLastPathSegment();
            if (last != null && !last.trim().isEmpty()) name = last;
        }
        return name;
    }

    public class PdfIntentBridge {
        @JavascriptInterface
        public boolean hasPendingPdf() {
            return pendingPdfUri != null;
        }

        @JavascriptInterface
        public String getPendingPdfName() {
            return pendingPdfName != null ? pendingPdfName : "Dokumen.pdf";
        }

        @JavascriptInterface
        public String consumePendingPdfBase64() {
            if (pendingPdfUri == null) return "";
            Uri uri = pendingPdfUri;
            pendingPdfUri = null;
            try (InputStream in = getContentResolver().openInputStream(uri);
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                if (in == null) return "";
                byte[] buffer = new byte[16384];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }
                return Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP);
            } catch (Exception e) {
                return "";
            }
        }
    }
}
