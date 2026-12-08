package com.example.energycoach.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.example.energycoach.R;
import com.example.energycoach.activities.LoginActivity;
import com.example.energycoach.databinding.FragmentProfileBinding;
import com.example.energycoach.entities.User;
import com.example.energycoach.utils.DateHelper;
import com.example.energycoach.utils.ValidationUtils;
import com.example.energycoach.viewmodels.AuthViewModel;

import java.util.Locale;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private AuthViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);

        viewModel.getCurrentUser().observe(getViewLifecycleOwner(), this::showUser);

        viewModel.getProfileResult().observe(getViewLifecycleOwner(), result -> {
            if (result == null) {
                return;
            }
            binding.buttonSave.setEnabled(true);
            viewModel.clearProfileResult();
            if (result.isSuccess()) {
                Toast.makeText(requireContext(), R.string.msg_profile_updated,
                        Toast.LENGTH_SHORT).show();
            } else {
                binding.inputLayoutProfileEmail.setError(result.getMessage());
            }
        });

        viewModel.loadCurrentUser();

        binding.buttonSave.setOnClickListener(v -> saveProfile());

        binding.buttonSettings.setOnClickListener(v ->
                NavHostFragment.findNavController(ProfileFragment.this)
                        .navigate(R.id.action_profile_to_settings));

        binding.buttonLogout.setOnClickListener(v -> logout());
    }

    private void showUser(User user) {
        if (user == null) {
            return;
        }
        String name = user.getName();
        String initial = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.getDefault());

        binding.textAvatar.setText(initial);
        binding.textProfileName.setText(name);
        binding.textProfileEmail.setText(user.getEmail());
        binding.textProfileCreated.setText(getString(R.string.profile_member_since,
                DateHelper.formatDate(user.getCreatedAt())));

        binding.editProfileName.setText(name);
        binding.editProfileEmail.setText(user.getEmail());
    }

    private void saveProfile() {
        binding.inputLayoutProfileName.setError(null);
        binding.inputLayoutProfileEmail.setError(null);

        String name = binding.editProfileName.getText() == null
                ? "" : binding.editProfileName.getText().toString();
        String email = binding.editProfileEmail.getText() == null
                ? "" : binding.editProfileEmail.getText().toString().trim();

        boolean valid = true;
        if (!ValidationUtils.isValidName(name)) {
            binding.inputLayoutProfileName.setError(getString(R.string.error_name_invalid));
            valid = false;
        }
        if (!ValidationUtils.isValidEmail(email)) {
            binding.inputLayoutProfileEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        }
        if (!valid) {
            return;
        }

        binding.buttonSave.setEnabled(false);
        viewModel.updateProfile(name, email);
    }

    private void logout() {
        viewModel.logout();
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}