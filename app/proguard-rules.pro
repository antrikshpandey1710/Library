# Keep WebView & Activity classes intact for release shrinking
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
