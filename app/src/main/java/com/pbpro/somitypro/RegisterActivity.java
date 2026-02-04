package com.pbpro.somitypro;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etRegName, etRegPhone, etRegEmail, etRegPass, etRegNid, p_etVillage;
    private AutoCompleteTextView autoRole, p_autoDivision, p_autoDistrict, p_autoUpazila;
    private CheckBox cbTerms;
    private Button btnSubmit;
    private ImageView imgProfile, imgNidFront, imgNidBack;
    private SessionManager sessionManager;

    private String encodedProfile = "", encodedNidFront = "", encodedNidBack = "";
    private static final int REQ_PROFILE = 1, REQ_NID_F = 2, REQ_NID_B = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        sessionManager = new SessionManager(this);
        initViews();

        // রোল সেটআপ
        String[] roles = {"Manager", "Agent", "Customer"};
        autoRole.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, roles));

        // ছবি ও বাটন লিসেনার
        imgProfile.setOnClickListener(v -> openGallery(REQ_PROFILE));
        findViewById(R.id.btnNidFront).setOnClickListener(v -> openGallery(REQ_NID_F));
        findViewById(R.id.btnNidBack).setOnClickListener(v -> openGallery(REQ_NID_B));

        btnSubmit.setOnClickListener(v -> validateAndRegister());
    }

    private void initViews() {
        etRegName = findViewById(R.id.etRegName);
        etRegPhone = findViewById(R.id.etRegPhone);
        etRegEmail = findViewById(R.id.etRegEmail);
        etRegPass = findViewById(R.id.etRegPass);
        etRegNid = findViewById(R.id.etRegNid);
        p_autoDivision = findViewById(R.id.p_autoDivision);
        p_autoDistrict = findViewById(R.id.p_autoDistrict);
        p_autoUpazila = findViewById(R.id.p_autoUpazila);
        p_etVillage = findViewById(R.id.p_etVillage);
        autoRole = findViewById(R.id.autoRole);
        cbTerms = findViewById(R.id.cbTerms);
        btnSubmit = findViewById(R.id.btnSubmit);
        imgProfile = findViewById(R.id.imgProfile);
        imgNidFront = findViewById(R.id.btnNidFront).findViewById(R.id.imgNidFront);
        imgNidBack = findViewById(R.id.btnNidBack).findViewById(R.id.imgNidBack);
    }

    private void openGallery(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, requestCode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            try {
                // ছবিকে সরাসরি ছোট (Resize) করে ফেলা হচ্ছে
                InputStream is = getContentResolver().openInputStream(uri);
                Bitmap original = BitmapFactory.decodeStream(is);

                // রেজোলিউশন কমিয়ে ৫০০ পিক্সেল করা হচ্ছে (Storage সাশ্রয়ী)
                int width = original.getWidth();
                int height = original.getHeight();
                float ratio = (float) width / height;
                int finalWidth = 500;
                int finalHeight = (int) (500 / ratio);
                Bitmap scaled = Bitmap.createScaledBitmap(original, finalWidth, finalHeight, true);

                String encoded = bitmapToBase64(scaled);

                if (requestCode == REQ_PROFILE) { imgProfile.setImageBitmap(scaled); encodedProfile = encoded; }
                else if (requestCode == REQ_NID_F) { imgNidFront.setImageBitmap(scaled); encodedNidFront = encoded; }
                else if (requestCode == REQ_NID_B) { imgNidBack.setImageBitmap(scaled); encodedNidBack = encoded; }
            } catch (Exception e) { e.printStackTrace(); }
        }
    }

    private String bitmapToBase64(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        // কোয়ালিটি ৪০% এ নামিয়ে আনা হয়েছে (অত্যন্ত হালকা সাইজ)
        bitmap.compress(Bitmap.CompressFormat.JPEG, 40, baos);
        return Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
    }

    private void validateAndRegister() {
        if (etRegName.getText().toString().trim().isEmpty() || etRegPhone.getText().toString().length() < 11) {
            Toast.makeText(this, "সঠিক নাম এবং ফোন নম্বর দিন", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!cbTerms.isChecked()) {
            Toast.makeText(this, "শর্তাবলীতে টিক দিন", Toast.LENGTH_SHORT).show();
            return;
        }
        uploadData();
    }

    private void uploadData() {
        Toast.makeText(this, "আবেদন পাঠানো হচ্ছে...", Toast.LENGTH_SHORT).show();
        StringRequest request = new StringRequest(Request.Method.POST, AppConfig.URL_REGISTER,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        Toast.makeText(this, obj.getString("message"), Toast.LENGTH_LONG).show();
                        if (obj.getString("status").equals("success")) finish();
                    } catch (JSONException e) { Toast.makeText(this, "Error: " + response, Toast.LENGTH_LONG).show(); }
                },
                error -> Toast.makeText(this, "সার্ভার সংযোগ সমস্যা!", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("name", etRegName.getText().toString().trim());
                p.put("phone", etRegPhone.getText().toString().trim());
                p.put("email", etRegEmail.getText().toString().trim());
                p.put("nid_number", etRegNid.getText().toString().trim());
                p.put("role", autoRole.getText().toString());
                p.put("password", etRegPass.getText().toString().trim());
                p.put("p_division", p_autoDivision.getText().toString());
                p.put("p_district", p_autoDistrict.getText().toString());
                p.put("p_upazila", p_autoUpazila.getText().toString());
                p.put("p_village", p_etVillage.getText().toString());
                p.put("image_profile", encodedProfile);
                p.put("image_nid_f", encodedNidFront);
                p.put("image_nid_b", encodedNidBack);

                String creator = sessionManager.getUserDetail(SessionManager.KEY_PHONE);
                p.put("created_by", (creator != null) ? creator : "Self");
                return p;
            }
        };
        request.setRetryPolicy(new DefaultRetryPolicy(30000, 0, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        Volley.newRequestQueue(this).add(request);
    }
}