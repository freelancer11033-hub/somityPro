package com.pbpro.somitypro;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.pbpro.somitypro.adapter.MemberAdapter;
import com.pbpro.somitypro.model.Member;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Activity_Pending_Approvals extends AppCompatActivity {

    private RecyclerView rvPendingList;
    private MemberAdapter adapter;
    private List<Member> pendingMembers;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pending_approvals);

        sessionManager = new SessionManager(this);
        rvPendingList = findViewById(R.id.rvPendingList);
        rvPendingList.setLayoutManager(new LinearLayoutManager(this));

        pendingMembers = new ArrayList<>();
        adapter = new MemberAdapter(pendingMembers);
        rvPendingList.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPendingMembers();
    }

    private void loadPendingMembers() {
        final String myRole = sessionManager.getUserDetail(SessionManager.KEY_ROLE);
        final String myPhone = sessionManager.getUserDetail(SessionManager.KEY_PHONE);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, AppConfig.URL_GET_PENDING,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        pendingMembers.clear();
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject object = array.getJSONObject(i);
                            pendingMembers.add(new Member(
                                    object.optString("name", ""),
                                    object.optString("phone", ""),
                                    object.optString("role", ""),
                                    object.optString("status", ""),
                                    object.optString("member_id", ""),
                                    object.optString("nid_number", ""),
                                    object.optString("p_division", ""),
                                    object.optString("p_district", ""),
                                    object.optString("p_upazila", ""),
                                    object.optString("p_village", ""),
                                    object.optString("w_division", ""),
                                    object.optString("w_district", ""),
                                    object.optString("w_upazila", ""),
                                    object.optString("w_area_name", ""),
                                    object.optString("profile_pic", ""),
                                    object.optString("nid_front", ""),
                                    object.optString("nid_back", "")
                            ));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (JSONException e) {
                        Log.e("ERROR", e.getMessage());
                        Toast.makeText(this, "ডাটা লোড করা যায়নি", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "সার্ভার এরর", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("role", myRole);
                params.put("phone", myPhone);
                return params;
            }
        };
        Volley.newRequestQueue(this).add(stringRequest);
    }
}