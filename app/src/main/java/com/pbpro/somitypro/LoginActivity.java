package com.pbpro.somitypro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etPhone, etPassword;
    private Button btnLogin;
    private TextView tvGoToRegister;
    private ProgressBar progressBar;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // ভিউ ইনিশিয়াল
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvGoToRegister = findViewById(R.id.tvGoToRegister); // আপনার XML এর আইডি অনুযায়ী
        progressBar = new ProgressBar(this); // প্রগ্রেস বার প্রয়োজন হলে XML এ যোগ করে এখানে চিনিয়ে দিন

        sessionManager = new SessionManager(this);

        // যদি অলরেডি লগইন থাকে তবে সরাসরি মেইন পেজে পাঠিয়ে দাও
        if (sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }

        tvGoToRegister.setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));

        btnLogin.setOnClickListener(v -> {
            String phone = etPhone.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (!phone.isEmpty() && !pass.isEmpty()) {
                loginUser(phone, pass);
            } else {
                Toast.makeText(this, "সবগুলো ঘর পূরণ করুন", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loginUser(String phone, String pass) {
        // Volley রিকোয়েস্ট
        StringRequest stringRequest = new StringRequest(Request.Method.POST, AppConfig.URL_LOGIN,
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");

                        if (status.equals("success")) {
                            // সার্ভার থেকে আসা তথ্য
                            String name = jsonObject.getString("name");
                            String role = jsonObject.getString("role");
                            String userPhone = jsonObject.getString("phone");

                            // সেশন সেভ করা (যাতে বারবার লগইন না লাগে)
                            sessionManager.createSession(name, userPhone, role, "approved");

                            Toast.makeText(LoginActivity.this, "লগইন সফল", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(LoginActivity.this, MainActivity.class));
                            finish();
                        } else {
                            String message = jsonObject.getString("message");
                            Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(LoginActivity.this, "সার্ভার ডাটা প্রসেসিং সমস্যা", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(LoginActivity.this, "ইন্টারনেট বা সার্ভার সমস্যা: " + error.getMessage(), Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("phone", phone);
                params.put("password", pass);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(stringRequest);
    }
}