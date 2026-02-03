package com.accounting.app;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.DownloadManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.URLUtil;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.io.File;

public class MainActivity extends AppCompatActivity {
    private static final int STORAGE_PERMISSION_CODE = 100;
    private WebView webView;
    private ValueCallback<Uri[]> uploadMessage;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webView);
        
        // Request storage permissions
        requestStoragePermissions();
        
        // Configure WebView settings
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setDatabaseEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);
        webSettings.setMediaPlaybackRequiresUserGesture(false);
        webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
        webSettings.setAppCacheEnabled(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setBuiltInZoomControls(false);
        webSettings.setDisplayZoomControls(false);
        webSettings.setSupportMultipleWindows(false);
        
        // Set database path
        String databasePath = getApplicationContext().getDir("databases", Context.MODE_PRIVATE).getPath();
        webSettings.setDatabasePath(databasePath);
        
        // Enable IndexedDB
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        
        // WebViewClient for handling page navigation
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                view.loadUrl(request.getUrl().toString());
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                // Inject file download handler
                injectFileDownloadHandler();
            }
        });

        // WebChromeClient for advanced features
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                super.onProgressChanged(view, newProgress);
            }
        });

        // Download listener for PDF and backup files
        webView.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String userAgent, String contentDisposition, 
                                      String mimeType, long contentLength) {
                // Handle data URLs (for PDF and backups)
                if (url.startsWith("data:")) {
                    downloadDataUrl(url, contentDisposition, mimeType);
                } else {
                    downloadFile(url, userAgent, contentDisposition, mimeType);
                }
            }
        });

        // Load the app
        webView.loadUrl("file:///android_asset/index.html");
    }

    private void requestStoragePermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) 
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                    new String[]{
                        Manifest.permission.READ_MEDIA_IMAGES,
                        Manifest.permission.READ_MEDIA_VIDEO,
                        Manifest.permission.READ_MEDIA_AUDIO
                    }, STORAGE_PERMISSION_CODE);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // Android 6-12
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) 
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                    new String[]{
                        Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    }, STORAGE_PERMISSION_CODE);
            }
        }
    }

    private void injectFileDownloadHandler() {
        String javascript = 
            "(function() {" +
            "  const originalCreateElement = document.createElement.bind(document);" +
            "  document.createElement = function(tagName) {" +
            "    const element = originalCreateElement(tagName);" +
            "    if (tagName.toLowerCase() === 'a' && element.download) {" +
            "      element.addEventListener('click', function(e) {" +
            "        if (this.href && this.href.startsWith('data:')) {" +
            "          console.log('Downloading file: ' + this.download);" +
            "        }" +
            "      });" +
            "    }" +
            "    return element;" +
            "  };" +
            "})();";
        webView.evaluateJavascript(javascript, null);
    }

    private void downloadDataUrl(String dataUrl, String filename, String mimeType) {
        try {
            // Extract base64 data
            String base64Data = dataUrl.substring(dataUrl.indexOf(",") + 1);
            
            // Decode filename from contentDisposition if available
            if (filename != null && filename.contains("filename=")) {
                filename = filename.substring(filename.indexOf("filename=") + 9)
                    .replaceAll("\"", "").trim();
            } else {
                // Generate filename based on type
                if (mimeType != null && mimeType.contains("pdf")) {
                    filename = "report_" + System.currentTimeMillis() + ".pdf";
                } else if (mimeType != null && mimeType.contains("json")) {
                    filename = "backup_" + System.currentTimeMillis() + ".json";
                } else {
                    filename = "download_" + System.currentTimeMillis();
                }
            }

            // Inject JavaScript to trigger download via blob
            String script = 
                "(function() {" +
                "  try {" +
                "    const dataUrl = '" + dataUrl.replace("'", "\\'") + "';" +
                "    const base64 = dataUrl.split(',')[1];" +
                "    const byteCharacters = atob(base64);" +
                "    const byteNumbers = new Array(byteCharacters.length);" +
                "    for (let i = 0; i < byteCharacters.length; i++) {" +
                "      byteNumbers[i] = byteCharacters.charCodeAt(i);" +
                "    }" +
                "    const byteArray = new Uint8Array(byteNumbers);" +
                "    const blob = new Blob([byteArray], {type: '" + mimeType + "'});" +
                "    const url = URL.createObjectURL(blob);" +
                "    const a = document.createElement('a');" +
                "    a.href = url;" +
                "    a.download = '" + filename + "';" +
                "    document.body.appendChild(a);" +
                "    a.click();" +
                "    document.body.removeChild(a);" +
                "    URL.revokeObjectURL(url);" +
                "    console.log('Download initiated: " + filename + "');" +
                "    return 'success';" +
                "  } catch (e) {" +
                "    console.error('Download error:', e);" +
                "    return 'error: ' + e.message;" +
                "  }" +
                "})();";

            webView.evaluateJavascript(script, value -> {
                runOnUiThread(() -> 
                    Toast.makeText(this, "جاري حفظ الملف: " + filename, Toast.LENGTH_SHORT).show()
                );
            });

        } catch (Exception e) {
            Toast.makeText(this, "خطأ في حفظ الملف: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void downloadFile(String url, String userAgent, String contentDisposition, String mimeType) {
        try {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setMimeType(mimeType);
            
            String cookies = CookieManager.getInstance().getCookie(url);
            request.addRequestHeader("cookie", cookies);
            request.addRequestHeader("User-Agent", userAgent);
            request.setDescription("جاري التحميل...");
            request.setTitle(URLUtil.guessFileName(url, contentDisposition, mimeType));
            request.allowScanningByMediaScanner();
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, 
                URLUtil.guessFileName(url, contentDisposition, mimeType));

            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            if (dm != null) {
                dm.enqueue(request);
                Toast.makeText(this, "بدأ التحميل...", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "خطأ في التحميل: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                         @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "تم منح الإذن للتخزين", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "يحتاج التطبيق إلى إذن التخزين لحفظ الملفات", 
                    Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
