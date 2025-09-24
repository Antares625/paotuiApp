package com.cy.quickrunnerapp.pay;

import android.os.Bundle;
import android.util.Log;
import android.webkit.WebSettings;
import android.webkit.WebView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.cy.quickrunnerapp.R;

public class PayWebViewActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        Log.d("支付宝页面", "打开了 PayWebViewActivity");

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pay_webview);

        WebView webView = findViewById(R.id.webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setSupportZoom(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);

//        webView.setWebViewClient(new WebViewClient());
//        webView.setWebChromeClient(new WebChromeClient());

        long orderId = getIntent().getLongExtra("orderId", -1);
        double amount = getIntent().getDoubleExtra("price", 0);

        webView.getSettings().setJavaScriptEnabled(true);
        String payUrl = "https://7989-46-3-240-83.ngrok-free.app/api/pay?orderId=" + orderId + "&totalAmount=" + amount;
        webView.loadUrl(payUrl);
    }
}
