package com.pbpro.somitypro.fragment;


import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.pbpro.somitypro.LoginActivity;
import com.pbpro.somitypro.R;
import com.pbpro.somitypro.SessionManager;

public class Profile_Fragment extends Fragment {

    private TextView tvName, tvPhone, tvRole;
    private Button btnLogout;
    private SessionManager sessionManager;

    public Profile_Fragment() { }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(getContext());

        tvName = view.findViewById(R.id.tvProfileName);
        tvPhone = view.findViewById(R.id.tvProfilePhone);
        tvRole = view.findViewById(R.id.tvProfileRole);
        btnLogout = view.findViewById(R.id.btnLogout);

        // সেশন থেকে ডাটা লোড করা
        String name = sessionManager.getUserDetail(SessionManager.KEY_NAME);
        String phone = sessionManager.getUserDetail(SessionManager.KEY_PHONE);
        String role = sessionManager.getUserDetail(SessionManager.KEY_ROLE);

        tvName.setText(name);
        tvPhone.setText(phone);
        tvRole.setText("পদবি: " + role);

        // লগআউট ক্লিক লিসেনার
        btnLogout.setOnClickListener(v -> {
            sessionManager.logout(); // সব ডাটা ক্লিয়ার করবে
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }
}