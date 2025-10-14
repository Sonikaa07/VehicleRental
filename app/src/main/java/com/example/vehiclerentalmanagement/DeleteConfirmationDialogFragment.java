package com.example.vehiclerentalmanagement;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.example.vehiclerentalmanagement.R;

public class DeleteConfirmationDialogFragment extends DialogFragment {

    private static final String ARG_VEHICLE = "vehicle";
    private DeleteConfirmationListener listener;
    private Vehicle vehicleToDelete;

    public interface DeleteConfirmationListener {
        void onDeletionConfirmed(Vehicle vehicle);
    }

    public static DeleteConfirmationDialogFragment newInstance(Vehicle vehicle) {
        DeleteConfirmationDialogFragment fragment = new DeleteConfirmationDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_VEHICLE, vehicle);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            vehicleToDelete = (Vehicle) getArguments().getSerializable(ARG_VEHICLE);
        }
    }

    public void setListener(DeleteConfirmationListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.dialog_delete_confirmation, null);
        builder.setView(view);

        TextView tvMessage = view.findViewById(R.id.tv_delete_message);
        Button btnConfirm = view.findViewById(R.id.btn_confirm_delete);
        Button btnCancel = view.findViewById(R.id.btn_cancel_delete);

        tvMessage.setText(getString(R.string.delete_confirmation_message, vehicleToDelete.getName()));

        btnConfirm.setOnClickListener(v -> {
            if (listener != null) listener.onDeletionConfirmed(vehicleToDelete);
            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());

        return builder.create();
    }
}
