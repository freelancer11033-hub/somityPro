package com.pbpro.somitypro;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.pbpro.somitypro.model.Member;
import com.squareup.picasso.Picasso;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MemberDetailActivity extends AppCompatActivity {

    private ImageView imgProfile, imgNidFront, imgNidBack;
    private TextView tvName, tvPhone, tvPAddress, tvMemberId, tvNid;
    private LinearLayout layoutAssignWork;
    private AutoCompleteTextView autoWDiv, autoWDist, autoBranch; // ড্রপডাউনগুলো
    private Button btnApprove, btnReject;
    private Member member;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_member_detail);

        sessionManager = new SessionManager(this);
        initViews();

        member = (Member) getIntent().getSerializableExtra("member_data");
        if (member != null) {
            displayData();
            // ডাটাবেস থেকে ড্রপডাউনগুলো লোড করা
            loadLocationData("divisions", "", autoWDiv);
            loadBranchList();
        }

        btnApprove.setOnClickListener(v -> showApproveConfirmDialog());
        btnReject.setOnClickListener(v -> showRejectReasonDialog());
    }

    private void initViews() {
        imgProfile = findViewById(R.id.imgDetailProfile);
        imgNidFront = findViewById(R.id.imgNidFront);
        imgNidBack = findViewById(R.id.imgNidBack);
        tvName = findViewById(R.id.tvDetailName);
        tvPhone = findViewById(R.id.tvDetailPhone);
        tvNid = findViewById(R.id.tvDetailNid);
        tvPAddress = findViewById(R.id.tvDetailPersonalAddress);
        tvMemberId = findViewById(R.id.tvDetailMemberId);
        layoutAssignWork = findViewById(R.id.layoutAssignWork);

        // আইডি নিশ্চিত করুন (এগুলো অবশ্যই AutoCompleteTextView হতে হবে)
        autoWDiv = findViewById(R.id.w_assignDivision);
        autoWDist = findViewById(R.id.w_assignDistrict);
        autoBranch = findViewById(R.id.w_assignBranchName);

        btnApprove = findViewById(R.id.btnApprove);
        btnReject = findViewById(R.id.btnReject);
    }

    private void loadLocationData(String type, String parent, AutoCompleteTextView target) {
        String url = AppConfig.BASE_URL + "get_locations.php?type=" + type + "&parent=" + android.net.Uri.encode(parent);
        StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONArray array = new JSONArray(response);
                ArrayList<String> items = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) items.add(array.getJSONObject(i).getString("name"));

                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, items);
                target.setAdapter(adapter);

                // বিভাগ সিলেক্ট করলে জেলা লোড হবে
                if (type.equals("divisions")) {
                    target.setOnItemClickListener((p, v, pos, id) -> loadLocationData("districts", items.get(pos), autoWDist));
                }
            } catch (JSONException e) { e.printStackTrace(); }
        }, error -> {});
        Volley.newRequestQueue(this).add(request);
    }

    private void loadBranchList() {
        String url = AppConfig.BASE_URL + "get_branches.php";
        StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONArray array = new JSONArray(response);
                ArrayList<String> branches = new ArrayList<>();
                for (int i = 0; i < array.length(); i++) branches.add(array.getString(i));

                ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, branches);
                autoBranch.setAdapter(adapter);
            } catch (JSONException e) { e.printStackTrace(); }
        }, error -> {});
        Volley.newRequestQueue(this).add(request);
    }

    private void displayData() {
        tvName.setText(member.getName());
        tvPhone.setText("ফোন: " + member.getPhone());
        tvMemberId.setText("আইডি: " + member.getMemberId());
        tvNid.setText("NID: " + member.getNidNumber());
        tvPAddress.setText("স্থায়ী ঠিকানা: " + member.getP_Village() + ", " + member.getP_District());

        Picasso.get().load(AppConfig.BASE_URL + member.getProfilePic()).placeholder(R.drawable.image_placeholder).into(imgProfile);
        Picasso.get().load(AppConfig.BASE_URL + member.getNidFront()).into(imgNidFront);
        Picasso.get().load(AppConfig.BASE_URL + member.getNidBack()).into(imgNidBack);

        String myRole = sessionManager.getUserDetail(SessionManager.KEY_ROLE);
        if (myRole.equalsIgnoreCase("Admin") || myRole.equalsIgnoreCase("Manager")) {
            layoutAssignWork.setVisibility(View.VISIBLE);
        }
    }

    private void showApproveConfirmDialog() {
        new AlertDialog.Builder(this)
                .setTitle("অনুমোদন")
                .setMessage("আপনি কি এই সদস্যকে এরিয়া বরাদ্দ দিয়ে অনুমোদন করতে চান?")
                .setPositiveButton("হ্যাঁ", (dialog, which) -> processAction("approve", ""))
                .setNegativeButton("না", null)
                .show();
    }

    private void showRejectReasonDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_reject_reason, null);
        EditText etReason = view.findViewById(R.id.etRejectReason);
        new AlertDialog.Builder(this)
                .setTitle("বাতিল করার কারণ")
                .setView(view)
                .setPositiveButton("ডিলিট করুন", (dialog, which) -> processAction("reject", etReason.getText().toString()))
                .setNegativeButton("ফিরে যান", null)
                .show();
    }

    private void processAction(String action, String reason) {
        String url = AppConfig.URL_APPROVE_USER;
        StringRequest request = new StringRequest(Request.Method.POST, url,
                response -> {
                    Toast.makeText(this, "সফল হয়েছে", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> Toast.makeText(this, "সার্ভার ত্রুটি!", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("phone", member.getPhone());
                p.put("action", action);
                p.put("reason", reason);
                p.put("role", sessionManager.getUserDetail(SessionManager.KEY_ROLE));
                p.put("w_division", autoWDiv.getText().toString());
                p.put("w_district", autoWDist.getText().toString());
                p.put("branch_name", autoBranch.getText().toString());
                return p;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }
}