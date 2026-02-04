package com.pbpro.somitypro;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Calendar;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddMemberActivity extends AppCompatActivity {

    private TextInputEditText etName, etPhone, etEmail, etDob, etPass;
    private Button btnSubmit;
    private CheckBox cbTerms;
    private ImageView imgProfile;
    private LinearLayout btnNidFront, btnNidBack;
    private SessionManager sessionManager;

    // ছবিগুলো স্টোর করার জন্য স্ট্রিং ভেরিয়েবল
    private String encodedProfile = "", encodedNidFront = "", encodedNidBack = "";

    // রিকোয়েস্ট কোড
    private static final int REQ_PROFILE = 1, REQ_NID_F = 2, REQ_NID_B = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_member);

        // ভিউ ইনিশিয়ালাইজেশন
        etName = findViewById(R.id.etRegName);
        etPhone = findViewById(R.id.etRegPhone);
        etEmail = findViewById(R.id.etRegEmail);
        etDob = findViewById(R.id.etDob);
        etPass = findViewById(R.id.etRegPass);
        btnSubmit = findViewById(R.id.btnSubmit);
        cbTerms = findViewById(R.id.cbTerms);

        imgProfile = findViewById(R.id.imgProfile);
        btnNidFront = findViewById(R.id.btnNidFront);
        btnNidBack = findViewById(R.id.btnNidBack);

        sessionManager = new SessionManager(this);

        // ছবি সিলেক্ট করার লিসেনার
        imgProfile.setOnClickListener(v -> openGallery(REQ_PROFILE));
        btnNidFront.setOnClickListener(v -> openGallery(REQ_NID_F));
        btnNidBack.setOnClickListener(v -> openGallery(REQ_NID_B));

        etDob.setOnClickListener(v -> showDatePicker());
        btnSubmit.setOnClickListener(v -> validateAndSave());
    }

    // গ্যালারি ওপেন করা
    private void openGallery(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, requestCode);
    }

    // ছবি সিলেক্ট করার পর রেজাল্ট হ্যান্ডেল করা
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri imageUri = data.getData();
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                // ছবি অনেক বড় হলে কম্প্রেস করা দরকার যাতে সার্ভারে আপলোড হতে সমস্যা না হয়
                String encodedImage = encodeImage(bitmap);

                if (requestCode == REQ_PROFILE) {
                    imgProfile.setImageBitmap(bitmap);
                    encodedProfile = encodedImage;
                } else if (requestCode == REQ_NID_F) {
                    // এখানে আপনি চাইলে NID এর ইমেজ ভিউতেও ছবি দেখাতে পারেন
                    encodedNidFront = encodedImage;
                    Toast.makeText(this, "NID সামনের অংশ যুক্ত হয়েছে", Toast.LENGTH_SHORT).show();
                } else if (requestCode == REQ_NID_B) {
                    encodedNidBack = encodedImage;
                    Toast.makeText(this, "NID পিছনের অংশ যুক্ত হয়েছে", Toast.LENGTH_SHORT).show();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // বিটম্যাপ ছবিকে Base64 স্ট্রিংয়ে রূপান্তর করা
    private String encodeImage(Bitmap bitmap) {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos); // ৭০% কোয়ালিটি (সাইজ কমানোর জন্য)
        byte[] imageBytes = baos.toByteArray();
        return Base64.encodeToString(imageBytes, Base64.DEFAULT);
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year, monthOfYear, dayOfMonth) -> {
                    etDob.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year);
                }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void validateAndSave() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String dob = etDob.getText().toString().trim();
        String pass = etPass.getText().toString().trim();
        String creatorPhone = sessionManager.getUserDetail(SessionManager.KEY_PHONE);

        if (name.isEmpty() || phone.length() != 11 || pass.length() < 6) {
            Toast.makeText(this, "সঠিক তথ্য দিন", Toast.LENGTH_SHORT).show();
        } else if (!cbTerms.isChecked()) {
            Toast.makeText(this, "শর্তাবলীতে টিক দিন", Toast.LENGTH_SHORT).show();
        } else {
            saveMemberToServer(name, phone, email, dob, pass, creatorPhone);
        }
    }

    private void saveMemberToServer(String name, String phone, String email, String dob, String pass, String creator) {
        Toast.makeText(this, "আপলোড হচ্ছে, দয়া করে অপেক্ষা করুন...", Toast.LENGTH_LONG).show();

        ApiInterface apiInterface = RetrofitClient.getClient().create(ApiInterface.class);

        // ApiInterface এ নতুন ছবিগুলোর ফিল্ড যোগ করতে হবে
        Call<ResponseBody> call = apiInterface.addMember(
                name, phone, email, dob, pass, creator,
                encodedProfile, encodedNidFront, encodedNidBack
        );

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(AddMemberActivity.this, "সদস্য সফলভাবে যুক্ত হয়েছে!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Toast.makeText(AddMemberActivity.this, "সার্ভার এরর!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(AddMemberActivity.this, "ব্যর্থ: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}