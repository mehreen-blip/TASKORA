
package com.begi.taskora;

import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class WebViewActivity extends AppCompatActivity {

    EditText etUrl;
    Button btnOpen;
    WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web_view);

        etUrl = findViewById(R.id.etUrl);
        btnOpen = findViewById(R.id.btnOpen);
        webView = findViewById(R.id.webView);

        webView.setWebViewClient(new WebViewClient());

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);

        etUrl.setText("https://www.google.com");

        webView.loadUrl("https://www.google.com");

        btnOpen.setOnClickListener(v -> {

            String url = etUrl.getText().toString().trim();

            if (!url.startsWith("http://") &&
                    !url.startsWith("https://")) {
                url = "https://" + url;
            }

            webView.loadUrl(url);
        });
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
