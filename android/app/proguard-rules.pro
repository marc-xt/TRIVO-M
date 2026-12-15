# Add project specific ProGuard rules here.
# Keep WebView JavaScript interface members if added in future.
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
