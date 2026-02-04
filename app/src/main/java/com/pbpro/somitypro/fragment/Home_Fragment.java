package com.pbpro.somitypro.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.pbpro.somitypro.Activity_Pending_Approvals;
import com.pbpro.somitypro.AppConfig;
import com.pbpro.somitypro.Collection_Activity;
import com.pbpro.somitypro.R;
import com.pbpro.somitypro.SessionManager;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Home_Fragment extends Fragment {

    private TextView tvHomeName, tvHomeRole, statTotalDisbursed, statTotalSavings, statTotalDue;
    private TextView tvCustLoanRemaining, tvCustNextInstallment;
    private LinearLayout layoutSummary;
    private CardView cardCustomerLoanInfo, cardBranches, cardAllManagers, cardApproval, cardCollection, cardReports;
    private SessionManager sessionManager;

    public Home_Fragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        sessionManager = new SessionManager(getContext());
        initViews(view);

        String name = sessionManager.getUserDetail(SessionManager.KEY_NAME);
        String role = sessionManager.getUserDetail(SessionManager.KEY_ROLE);
        String phone = sessionManager.getUserDetail(SessionManager.KEY_PHONE);

        tvHomeName.setText("স্বাগতম, " + name);
        tvHomeRole.setText("পদবি: " + role);

        // রোল অনুযায়ী বাটন ও কার্ড কন্ট্রোল
        setupUIByRole(role);

        // সার্ভার থেকে পরিসংখ্যান (Stats) লোড করা
        fetchSummaryStats(role, phone);

        return view;
    }

    private void initViews(View v) {
        tvHomeName = v.findViewById(R.id.tvHomeName);
        tvHomeRole = v.findViewById(R.id.tvHomeRole);
        statTotalDisbursed = v.findViewById(R.id.statTotalDisbursed);
        statTotalSavings = v.findViewById(R.id.statTotalSavings);
        statTotalDue = v.findViewById(R.id.statTotalDue);
        layoutSummary = v.findViewById(R.id.layoutSummary);
        cardCustomerLoanInfo = v.findViewById(R.id.cardCustomerLoanInfo);
        tvCustLoanRemaining = v.findViewById(R.id.tvCustLoanRemaining);
        tvCustNextInstallment = v.findViewById(R.id.tvCustNextInstallment);

        cardBranches = v.findViewById(R.id.cardBranches);
        cardAllManagers = v.findViewById(R.id.cardAllManagers);
        cardApproval = v.findViewById(R.id.cardApproval);
        cardCollection = v.findViewById(R.id.cardCollection);
        cardReports = v.findViewById(R.id.cardReports);
    }

    private void setupUIByRole(String role) {
        if (role == null) return;

        // ডিফল্টভাবে সব বন্ধ
        layoutSummary.setVisibility(View.GONE);
        cardCustomerLoanInfo.setVisibility(View.GONE);
        cardBranches.setVisibility(View.GONE);
        cardAllManagers.setVisibility(View.GONE);
        cardApproval.setVisibility(View.GONE);
        cardCollection.setVisibility(View.GONE);
        cardReports.setVisibility(View.GONE);

        if (role.equalsIgnoreCase("Admin")) {
            layoutSummary.setVisibility(View.VISIBLE);
            cardBranches.setVisibility(View.VISIBLE);
            cardAllManagers.setVisibility(View.VISIBLE);
            cardApproval.setVisibility(View.VISIBLE);
            cardReports.setVisibility(View.VISIBLE);
        } else if (role.equalsIgnoreCase("Manager")) {
            layoutSummary.setVisibility(View.VISIBLE);
            cardApproval.setVisibility(View.VISIBLE);
            cardReports.setVisibility(View.VISIBLE);
        } else if (role.equalsIgnoreCase("Agent")) {
            layoutSummary.setVisibility(View.VISIBLE);
            cardCollection.setVisibility(View.VISIBLE);
            cardApproval.setVisibility(View.VISIBLE);
        } else if (role.equalsIgnoreCase("Customer")) {
            cardCustomerLoanInfo.setVisibility(View.VISIBLE);
        }

        // বাটন ক্লিক লিসেনার
        cardApproval.setOnClickListener(v -> startActivity(new Intent(getActivity(), Activity_Pending_Approvals.class)));
        cardCollection.setOnClickListener(v -> startActivity(new Intent(getActivity(), Collection_Activity.class)));
    }

    private void fetchSummaryStats(String role, String phone) {
        // এই এপিআই-টি আমরা এখন তৈরি করব
        String url = AppConfig.BASE_URL + "get_dashboard_stats.php";
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        statTotalDisbursed.setText("৳ " + obj.optString("total_disbursed", "0.00"));
                        statTotalSavings.setText("৳ " + obj.optString("total_savings", "0.00"));
                        statTotalDue.setText("৳ " + obj.optString("total_due", "0.00"));

                        if (role.equalsIgnoreCase("Customer")) {
                            tvCustLoanRemaining.setText("বাকি আছে: ৳ " + obj.optString("loan_remaining", "0.00"));
                            tvCustNextInstallment.setText("পরবর্তী কিস্তি: " + obj.optString("next_installment", "নেই"));
                        }
                    } catch (JSONException e) { e.printStackTrace(); }
                }, error -> {}) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("role", role);
                p.put("phone", phone);
                return p;
            }
        };
        Volley.newRequestQueue(getContext()).add(request);
    }
}