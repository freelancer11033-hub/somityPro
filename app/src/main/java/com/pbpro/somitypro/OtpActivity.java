package com.pbpro.somitypro;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.pbpro.somitypro.database.User;

import java.util.concurrent.TimeUnit;

public class OtpActivity extends AppCompatActivity {

    private EditText etOtpCode;
    private Button btnVerify;
    private ProgressBar progressBar;
    private String verificationId;
    private FirebaseAuth mAuth;

    // রেজিস্ট্রেশন পেজ থেকে আসা ডাটাগুলো রাখার ভেরিয়েবল
    private String name, phone, email, dob, role, pass;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        etOtpCode = findViewById(R.id.etOtpCode);
        btnVerify = findViewById(R.id.btnVerify);
        progressBar = findViewById(R.id.progressBar);
        mAuth = FirebaseAuth.getInstance();

        // Intent থেকে ডাটা রিসিভ করা
        name = getIntent().getStringExtra("name");
        phone = getIntent().getStringExtra("phone");
        email = getIntent().getStringExtra("email");
        dob = getIntent().getStringExtra("dob");
        role = getIntent().getStringExtra("role");
        pass = getIntent().getStringExtra("pass");

        // ওটিপি পাঠানো শুরু করুন
        sendVerificationCode(phone);

        btnVerify.setOnClickListener(v -> {
            String code = etOtpCode.getText().toString().trim();
            if (code.isEmpty() || code.length() < 6) {
                etOtpCode.setError("সঠিক কোড দিন");
            } else {
                verifyCode(code);
            }
        });
    }

    private void sendVerificationCode(String phoneNumber) {
        progressBar.setVisibility(View.VISIBLE);
        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(mAuth)
                        .setPhoneNumber("+88" + phoneNumber) // বাংলাদেশের কোডসহ
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(this)
                        .setCallbacks(mCallbacks)
                        .build();
        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private PhoneAuthProvider.OnVerificationStateChangedCallbacks mCallbacks =
            new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                @Override
                public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                    // কিছু কিছু ফোনে অটোমেটিক ভেরিফাই হয়ে যায়
                    signInWithPhoneAuthCredential(credential);
                }

                @Override
                public void onVerificationFailed(@NonNull FirebaseException e) {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(OtpActivity.this, "ওটিপি পাঠাতে ব্যর্থ: " + e.getMessage(), Toast.LENGTH_LONG).show();
                }

                @Override
                public void onCodeSent(@NonNull String vId, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                    progressBar.setVisibility(View.GONE);
                    verificationId = vId;
                    Toast.makeText(OtpActivity.this, "কোড পাঠানো হয়েছে", Toast.LENGTH_SHORT).show();
                }
            };

    private void verifyCode(String code) {
        progressBar.setVisibility(View.VISIBLE);
        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
        signInWithPhoneAuthCredential(credential);
    }

    private void signInWithPhoneAuthCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // ওটিপি সফল! এখন ডাটাবেসে সেভ করো
                        saveUserData();
                    } else {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(OtpActivity.this, "ভুল ওটিপি কোড", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserData() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users");

        // ডিফল্ট স্ট্যাটাস সেট করা (ম্যানেজার/এজেন্ট/কাস্টমার হলে pending, এডমিন হলে approved)
        String status = "pending";
        if (role.equals("Admin")) status = "approved";

        User user = new User(name, phone, email, dob, role, pass, status);

        ref.child(phone).setValue(user).addOnCompleteListener(task -> {
            progressBar.setVisibility(View.GONE);
            if (task.isSuccessful()) {
                Toast.makeText(this, "রেজিস্ট্রেশন সফল হয়েছে!", Toast.LENGTH_LONG).show();
                // সফল হলে লগইন পেজে বা মেইন পেজে পাঠিয়ে দিন
                Intent intent = new Intent(OtpActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            } else {
                Toast.makeText(this, "ডাটা সেভ করতে সমস্যা হয়েছে", Toast.LENGTH_SHORT).show();
            }
        });
    }
}