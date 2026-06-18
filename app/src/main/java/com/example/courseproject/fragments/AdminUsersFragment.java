package com.example.courseproject.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.courseproject.R;
import com.example.courseproject.database.DatabaseHelper;
import com.example.courseproject.models.User;
import java.util.ArrayList;

public class AdminUsersFragment extends Fragment {

    private RecyclerView recyclerView;
    private DatabaseHelper dbHelper;
    private AdminUsersAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin_users, container, false);
        recyclerView = view.findViewById(R.id.rv_admin_users);
        dbHelper = new DatabaseHelper(requireContext());

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        loadUsers();

        return view;
    }

    private void loadUsers() {
        ArrayList<User> users = dbHelper.getAllUsers();
        adapter = new AdminUsersAdapter(users);
        recyclerView.setAdapter(adapter);
    }

    private class AdminUsersAdapter extends RecyclerView.Adapter<AdminUsersAdapter.ViewHolder> {
        private ArrayList<User> users;

        public AdminUsersAdapter(ArrayList<User> users) {
            this.users = users;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_user, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            User user = users.get(position);
            holder.txtName.setText(user.getFirstName() + " " + user.getLastName());
            holder.txtEmail.setText(user.getEmail());

            holder.btnViewReservations.setOnClickListener(v -> {
                ReservationsFragment fragment = new ReservationsFragment();
                Bundle args = new Bundle();
                args.putString("USER_EMAIL", user.getEmail());
                fragment.setArguments(args);

                requireActivity().getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit();
            });

            if (user.isAdmin()) {
                holder.btnDelete.setVisibility(View.GONE);
            } else {
                holder.btnDelete.setVisibility(View.VISIBLE);
                holder.btnDelete.setOnClickListener(v -> {
                    if (dbHelper.deleteUser(user.getEmail())) {
                        Toast.makeText(requireContext(), "User Deleted", Toast.LENGTH_SHORT).show();
                        users.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, users.size());
                    }
                });
            }
        }

        @Override
        public int getItemCount() {
            return users.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView txtName, txtEmail;
            ImageButton btnDelete, btnViewReservations;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                txtName = itemView.findViewById(R.id.txt_admin_user_name);
                txtEmail = itemView.findViewById(R.id.txt_admin_user_email);
                btnDelete = itemView.findViewById(R.id.btn_delete_user);
                btnViewReservations = itemView.findViewById(R.id.btn_view_reservations);
            }
        }
    }
}