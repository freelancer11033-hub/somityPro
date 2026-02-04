package com.pbpro.somitypro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.pbpro.somitypro.fragment.Home_Fragment;
import com.pbpro.somitypro.fragment.Profile_Fragment;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    BottomNavigationView bottomNav;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);

        checkUserStatusFromServer();
        // ১. লগইন চেক
        if (!sessionManager.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // ২. ভিউ ইনিশিয়াল
        bottomNav = findViewById(R.id.bottomNav);

        // ৩. ডিফল্টভাবে 'হোম ফ্র্যাগমেন্ট' লোড করা
        loadFragment(new Home_Fragment());

        // ৪. বটম নেভিগেশন ক্লিক লিসেনার
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new Home_Fragment());


            } else if (id == R.id.nav_profile) {
                loadFragment(new Profile_Fragment()); // প্রোফাইল ফ্র্যাগমেন্ট লোড
            }
            return true;
        });
    }

    // ফ্র্যাগমেন্ট পরিবর্তন করার ফাংশন
    private void loadFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.main_frame, fragment); // main_frame হলো আপনার FrameLayout এর ID
        fragmentTransaction.commit();
    }

    private void checkUserStatusFromServer() {
        String userPhone = sessionManager.getUserDetail(SessionManager.KEY_PHONE);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, AppConfig.BASE_URL + "check_status.php",
                response -> {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");

                        if (status.equals("deleted")) {
                            // যদি সার্ভারে ইউজার না থাকে তবে লগআউট করে দাও
                            Toast.makeText(this, "আপনার একাউন্টটি খুঁজে পাওয়া যায়নি!", Toast.LENGTH_LONG).show();
                            sessionManager.logout();
                            startActivity(new Intent(this, LoginActivity.class));
                            finish();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    // ইন্টারনেট না থাকলে লোকাল ডাটা দিয়ে চলবে
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("phone", userPhone);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(stringRequest);
    }

}