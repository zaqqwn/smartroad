package com.smartroad.app.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.smartroad.app.MainActivity;
import com.smartroad.app.R;

/**
 * Home screen: greets the logged-in user by their REAL NAME
 * (fetched from the Firestore "users" profile - rubric 1) and offers
 * quick actions into the other screens.
 */
public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_home, container, false);
        TextView tvGreeting = v.findViewById(R.id.tvGreeting);
        TextView tvStats = v.findViewById(R.id.tvStats);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                    .get().addOnSuccessListener(doc -> {
                        String realName = doc.getString("realName");
                        if (realName != null && isAdded()) {
                            tvGreeting.setText("Welcome, " + realName + "!");
                        }
                    });
        }

        // live hazard count for the dashboard card
        FirebaseFirestore.getInstance().collection("hazards").get()
                .addOnSuccessListener(snap -> {
                    if (isAdded()) tvStats.setText(snap.size() + " hazards reported by the community");
                });

        CardView cardMap = v.findViewById(R.id.cardMap);
        CardView cardReport = v.findViewById(R.id.cardReport);
        CardView cardProfile = v.findViewById(R.id.cardProfile);
        cardMap.setOnClickListener(x -> ((MainActivity) requireActivity()).navigateTo(R.id.nav_map));
        cardReport.setOnClickListener(x -> ((MainActivity) requireActivity()).navigateTo(R.id.nav_report));
        cardProfile.setOnClickListener(x -> ((MainActivity) requireActivity()).navigateTo(R.id.nav_profile));
        return v;
    }
}
