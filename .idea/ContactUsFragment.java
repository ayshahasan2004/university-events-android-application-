package com.example.courseproject.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.courseproject.R;

public class ContactUsFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contact_us, container, false);

        Button btnCall = view.findViewById(R.id.btn_call_us);
        Button btnLocate = view.findViewById(R.id.btn_locate_us);
        Button btnEmail = view.findViewById(R.id.btn_email_us);

        btnCall.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:022982000")); // BZU Number
            startActivity(intent);
        });

        btnLocate.setOnClickListener(v -> {
            Uri gmmIntentUri = Uri.parse("geo:31.9593,35.1834?q=Birzeit+University");
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            startActivity(mapIntent);
        });

        btnEmail.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("mailto:info@birzeit.edu"));
            intent.putExtra(Intent.EXTRA_SUBJECT, "Inquiry from BZU Events App");
            startActivity(intent);
        });

        return view;
    }
}
