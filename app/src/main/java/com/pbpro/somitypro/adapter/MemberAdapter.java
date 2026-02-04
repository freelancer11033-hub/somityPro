package com.pbpro.somitypro.adapter;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.pbpro.somitypro.MemberDetailActivity;
import com.pbpro.somitypro.R;
import com.pbpro.somitypro.model.Member;
import java.util.List;

public class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.MemberViewHolder> {

    private List<Member> memberList;

    public MemberAdapter(List<Member> memberList) {
        this.memberList = memberList;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        Member member = memberList.get(position);
        holder.txtName.setText(member.getName());
        holder.txtPhone.setText(member.getPhone());

        // আইটেম ক্লিক করলে ডিটেইল পেজে পাঠানো
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), MemberDetailActivity.class);
            intent.putExtra("member_data", member); // পুরো মেম্বার অবজেক্ট পাঠানো হচ্ছে
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() { return memberList.size(); }

    static class MemberViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtPhone;
        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtName);
            txtPhone = itemView.findViewById(R.id.txtPhone);
        }
    }
}