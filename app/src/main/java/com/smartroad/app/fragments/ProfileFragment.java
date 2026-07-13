package com.smartroad.app.fragments;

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

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartroad.app.LoginActivity;
import com.smartroad.app.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Rubric 1: profile details screen - real name, username, email,
 * member-since date and the user's total number of reports.
 */
public class ProfileFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_profile, container, false);
        TextView tvRealName = v.findViewById(R.id.tvRealName);
        TextView tvUsername = v.findViewById(R.id.tvUsername);
        TextView tvEmail = v.findViewById(R.id.tvEmail);
        TextView tvMemberSince = v.findViewById(R.id.tvMemberSince);
        TextView tvReportCount = v.findViewById(R.id.tvReportCount);
        Button btnLogout = v.findViewById(R.id.btnLogout);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            tvEmail.setText(user.getEmail());
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("users").document(user.getUid()).get()
                    .addOnSuccessListener(doc -> {
                        if (!isAdded()) return;
                        tvRealName.setText(doc.getString("realName"));
                        tvUsername.setText("@" + doc.getString("username"));
                        Long created = doc.getLong("createdAt");
                        if (created != null) {
                            String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                                    .format(new Date(created));
                            tvMemberSince.setText("Member since " + date);
                        }
                    });
            db.collection("hazards").whereEqualTo("userId", user.getUid()).get()
                    .addOnSuccessListener(snap -> {
                        if (isAdded()) tvReportCount.setText(String.valueOf(snap.size()));
                    });
        }

        btnLogout.setOnClickListener(x -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(requireContext(), LoginActivity.class));
            requireActivity().finishAffinity();
        });
        return v;
    }
}
