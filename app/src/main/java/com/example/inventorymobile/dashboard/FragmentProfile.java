package com.example.inventorymobile.dashboard;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.inventorymobile.R;
import com.example.inventorymobile.customer.CustomerApiService;
import com.example.inventorymobile.customer.Model.CustomerResponse;
import com.example.inventorymobile.transaksi.History.HistoryTransaksiActivity;
import com.example.inventorymobile.user.EditUserActivity;
import com.example.inventorymobile.utils.SessionManager;
import com.example.inventorymobile.auth.LoginActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class FragmentProfile extends Fragment {
    private TextView tvName, tvEmail, tvRole;
    private MaterialButton btnLogout;
    private SessionManager sessionManager;
    private static final int EDIT_PROFILE_REQUEST_CODE = 100;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        sessionManager = new SessionManager(requireContext());

        initializeViews(view);
        setUserData();
        setupClickListeners();

        return view;
    }

    private void initializeViews(View view) {
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);
        tvRole = view.findViewById(R.id.tvRole);
        btnLogout = view.findViewById(R.id.btnLogout);

        // Initialize other clickable views
        view.findViewById(R.id.btnEditProfile).setOnClickListener(v -> handleEditProfile());
        view.findViewById(R.id.btnChangePassword).setOnClickListener(v -> handleChangePassword());
        view.findViewById(R.id.btnSettings).setOnClickListener(v -> handleSettings());
        view.findViewById(R.id.btnTransactionHistory).setOnClickListener(v -> handleTransactionHistory()); // Tambahkan ini
    }

    private void setUserData() {
        tvName.setText(sessionManager.getUserName());
        tvEmail.setText(sessionManager.getUserEmail());

        String role = sessionManager.getUserRole();
        if (role != null) {
            String formattedRole = role.substring(0, 1).toUpperCase() + role.substring(1).toLowerCase();
            tvRole.setText(formattedRole);
        }
    }

    private void setupClickListeners() {
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_PROFILE_REQUEST_CODE && resultCode == Activity.RESULT_OK) {
             loadUserData();
        }
    }

    private void loadUserData() {
        // Show loading if needed
        CustomerApiService.getCustomerByEmail(requireContext(),
                sessionManager.getUserEmail(),
                new CustomerApiService.CustomerApiCallback() {
                    @Override
                    public void onSuccess(CustomerResponse.Result customer) {
                        requireActivity().runOnUiThread(() -> {
                            tvName.setText(customer.getCustomerName());
                            tvEmail.setText(customer.getEmail());
                            String role = sessionManager.getUserRole();
                            if (role != null) {
                                String formattedRole = role.substring(0, 1).toUpperCase() +
                                        role.substring(1).toLowerCase();
                                tvRole.setText(formattedRole);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        requireActivity().runOnUiThread(() ->
                                Toast.makeText(requireContext(),
                                        "Error memuat data: " + message,
                                        Toast.LENGTH_SHORT).show()
                        );
                    }
        });
    }


    private void showLogoutConfirmation() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> performLogout())
                .setNegativeButton("No", null)
                .show();
    }

    private void performLogout() {
        sessionManager.clearSession();

        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void handleEditProfile() {
        Intent intent = new Intent(requireContext(), EditUserActivity.class);
        startActivityForResult(intent, EDIT_PROFILE_REQUEST_CODE);
    }

    private void handleTransactionHistory() {
        try {
            Intent intent = new Intent(requireContext(), HistoryTransaksiActivity.class);
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Terjadi kesalahan saat membuka riwayat transaksi",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void handleChangePassword() {
        // TODO: Implement change password
        Toast.makeText(requireContext(), "Change Password clicked", Toast.LENGTH_SHORT).show();
    }

    private void handleSettings() {
        // TODO: Implement settings
        Toast.makeText(requireContext(), "Settings clicked", Toast.LENGTH_SHORT).show();
    }
}