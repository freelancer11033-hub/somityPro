package com.pbpro.somitypro;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class AddBranchActivity extends AppCompatActivity {

    private TextInputEditText etBranchName;
    private Button btnSaveBranch;
    private ListView lvBranches;
    private ArrayList<String> branchList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_branch);

        etBranchName = findViewById(R.id.etBranchName);
        btnSaveBranch = findViewById(R.id.btnSaveBranch);
        lvBranches = findViewById(R.id.lvBranches);

        branchList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, branchList);
        lvBranches.setAdapter(adapter);

        // বিদ্যমান শাখাগুলো লোড করা
        loadBranches();

        btnSaveBranch.setOnClickListener(v -> {
            String name = etBranchName.getText().toString().trim();
            if (!name.isEmpty()) {
                saveBranchToServer(name);
            } else {
                Toast.makeText(this, "শাখার নাম লিখুন", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadBranches() {
        String url = AppConfig.BASE_URL + "get_branches.php";
        StringRequest request = new StringRequest(Request.Method.GET, url, response -> {
            try {
                JSONArray array = new JSONArray(response);
                branchList.clear();
                for (int i = 0; i < array.length(); i++) {
                    branchList.add(array.getString(i));
                }
                adapter.notifyDataSetChanged();
            } catch (JSONException e) { e.printStackTrace(); }
        }, error -> {});
        Volley.newRequestQueue(this).add(request);
    }

    private void saveBranchToServer(String name) {
        String url = AppConfig.BASE_URL + "add_branch.php";
        StringRequest request = new StringRequest(Request.Method.POST, url, response -> {
            try {
                JSONObject obj = new JSONObject(response);
                Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                if (obj.getString("status").equals("success")) {
                    etBranchName.setText("");
                    loadBranches(); // লিস্ট আপডেট
                }
            } catch (JSONException e) { e.printStackTrace(); }
        }, error -> Toast.makeText(this, "সার্ভার ত্রুটি", Toast.LENGTH_SHORT).show()) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> p = new HashMap<>();
                p.put("branch_name", name);
                return p;
            }
        };
        Volley.newRequestQueue(this).add(request);
    }
}