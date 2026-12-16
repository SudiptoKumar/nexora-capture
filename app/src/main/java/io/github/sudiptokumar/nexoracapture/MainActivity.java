package io.github.sudiptokumar.nexoracapture;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.webkit.WebSettings;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.OutputStream;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Iterator;
import java.util.Locale;
import java.util.TreeMap;

public class MainActivity extends Activity {
    private CheckBox consent;
    private TextView out;
    private String payloadJson;
    private static final int CREATE_DOC = 42;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        TextView title = new TextView(this);
        title.setText("NEXORA device capture\nLocal only. No internet. Never IMEI/serial.");
        title.setTextSize(20);
        root.addView(title);
        consent = new CheckBox(this);
        consent.setText("I consent to capturing this device's identity, build, density and WebView User-Agent in one session for NEXORA verified-device evidence.");
        root.addView(consent);
        Button capture = new Button(this);
        capture.setText("Capture + hash");
        capture.setOnClickListener(v -> capture());
        root.addView(capture);
        Button export = new Button(this);
        export.setText("Export JSON");
        export.setOnClickListener(v -> exportJson());
        root.addView(export);
        out = new TextView(this);
        out.setTextIsSelectable(true);
        root.addView(out);
        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
    }

    private String prop(String key) {
        try {
            Class<?> sp = Class.forName("android.os.SystemProperties");
            Method get = sp.getMethod("get", String.class);
            String v = (String) get.invoke(null, key);
            return (v == null || v.isEmpty()) ? null : v;
        } catch (Exception e) { return null; }
    }

    private void capture() {
        if (!consent.isChecked()) {
            Toast.makeText(this, "Tick consent first", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            byte[] nonce = new byte[16];
            new SecureRandom().nextBytes(nonce);
            StringBuilder hex = new StringBuilder();
            for (byte x : nonce) hex.append(String.format(Locale.US, "%02x", x));
            DisplayMetrics dm = getResources().getDisplayMetrics();
            JSONObject p = new JSONObject();
            p.put("schema", "nexora-capture/1");
            p.put("captureSessionId", hex.toString());
            p.put("capturedAtUtc", Instant.now().toString());
            p.put("consent", true);
            p.put("brand", Build.BRAND);
            p.put("manufacturer", Build.MANUFACTURER);
            p.put("model", Build.MODEL);
            p.put("device", Build.DEVICE);
            p.put("product", Build.PRODUCT);
            p.put("board", Build.BOARD);
            p.put("hardware", Build.HARDWARE);
            p.put("fingerprint", Build.FINGERPRINT);
            p.put("buildId", Build.ID);
            p.put("display", Build.DISPLAY);
            p.put("androidVersion", Build.VERSION.RELEASE);
            p.put("sdkInt", Build.VERSION.SDK_INT);
            p.put("securityPatch", Build.VERSION.SECURITY_PATCH);
            p.put("bootloader", Build.BOOTLOADER);
            p.put("skuProp", prop("ro.boot.hardware.sku") == null ? JSONObject.NULL : prop("ro.boot.hardware.sku"));
            p.put("odmSkuProp", prop("ro.boot.product.hardware.sku") == null ? JSONObject.NULL : prop("ro.boot.product.hardware.sku"));
            p.put("cscProp", prop("ro.csc.sales_code") == null ? JSONObject.NULL : prop("ro.csc.sales_code"));
            p.put("densityDpi", dm.densityDpi);
            p.put("density", dm.density);
            p.put("scaledDensity", dm.scaledDensity);
            p.put("widthPixels", dm.widthPixels);
            p.put("heightPixels", dm.heightPixels);
            p.put("webViewUserAgent", WebSettings.getDefaultUserAgent(this));
            p.put("locale", Locale.getDefault().toLanguageTag());
            String canonical = canonical(p);
            String hash = sha256(canonical);
            p.put("payloadSha256", hash);
            payloadJson = canonical(p);
            out.setText(payloadJson);
        } catch (Exception e) {
            out.setText("Error: " + e.getMessage());
        }
    }

    private String canonical(JSONObject o) throws Exception {
        TreeMap<String, Object> map = new TreeMap<>();
        Iterator<String> it = o.keys();
        while (it.hasNext()) { String k = it.next(); map.put(k, o.get(k)); }
        JSONObject sorted = new JSONObject();
        for (String k : map.keySet()) sorted.put(k, map.get(k));
        return sorted.toString(2);
    }

    private String sha256(String s) throws Exception {
        byte[] d = MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte x : d) sb.append(String.format(Locale.US, "%02x", x));
        return sb.toString();
    }

    private void exportJson() {
        if (payloadJson == null) {
            Toast.makeText(this, "Capture first", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE, "nexora-capture.json");
        startActivityForResult(i, CREATE_DOC);
    }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == CREATE_DOC && res == RESULT_OK && data != null && payloadJson != null) {
            Uri uri = data.getData();
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                os.write(payloadJson.getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this, "Exported", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Export failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }
}
