package com.pbpro.somitypro;



import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

public class Collection_Activity extends AppCompatActivity {

    EditText etSearchCustomer, etCollectionAmount;
    TextView tvCollName, tvCollLoanInfo, tvCollPending;
    CardView cardCustomerSummary;
    Button btnConfirmCollection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_collection);

        etSearchCustomer = findViewById(R.id.etSearchCustomer);
        etCollectionAmount = findViewById(R.id.etCollectionAmount);
        tvCollName = findViewById(R.id.tvCollName);
        tvCollLoanInfo = findViewById(R.id.tvCollLoanInfo);
        tvCollPending = findViewById(R.id.tvCollPending);
        cardCustomerSummary = findViewById(R.id.cardCustomerSummary);
        btnConfirmCollection = findViewById(R.id.btnConfirmCollection);

        // শুরুতে কার্ডটি হাইড করে রাখি
        cardCustomerSummary.setVisibility(View.GONE);

        // সার্চ লজিক (বাস্তবে ডাটাবেস থেকে আসবে)
        findViewById(android.R.id.content).setOnClickListener(v -> {
            // এখানে সার্চ আইকনে ক্লিক করলে ডাটা দেখাবে
            tvCollName.setText("নাম: করিম মিয়া");
            tvCollLoanInfo.setText("চলমান ঋণ: ৫০০০০ টাকা");
            tvCollPending.setText("বাকি কিস্তি: ৫টি");
            cardCustomerSummary.setVisibility(View.VISIBLE);
        });

        btnConfirmCollection.setOnClickListener(v -> {
            String amount = etCollectionAmount.getText().toString();
            if (!amount.isEmpty()) {
                Toast.makeText(this, amount + " টাকা জমা নেওয়া হয়েছে", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "পরিমাণ লিখুন", Toast.LENGTH_SHORT).show();
            }
        });
    }
}