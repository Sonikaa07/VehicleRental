package com.example.vehiclerentalmanagement;

import android.content.Context;
import android.net.Uri;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import java.util.Map;

public class CloudinaryManager {

    // Interface to handle success or failure callbacks
    public interface CloudinaryUploadCallback {
        void onSuccess(String imageUrl);
        void onFailure(Exception e);
    }

    // Call this once to initialize the SDK with your credentials
    public static void init(Context context, String cloudName, String apiKey, String apiSecret) {
        try {
            MediaManager.init(context, Map.of(
                    "cloud_name", cloudName,
                    "api_key", apiKey,
                    "api_secret", apiSecret
            ));
        } catch (IllegalStateException e) {
            // This exception is thrown if MediaManager is already initialized.
            // It's safe to ignore in this case.
        }
    }

    // Method to upload an image from a URI
    public static void uploadImage(Uri imageUri, String uploadPreset, final CloudinaryUploadCallback callback) {
        MediaManager.get().upload(imageUri)
                .unsigned(uploadPreset) // Use the "unsigned" preset you created on your Cloudinary dashboard
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {
                        // Optional: You can log the start of the upload here
                    }

                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {
                        // Optional: You can show upload progress to the user
                    }

                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        // On success, get the secure URL of the uploaded image
                        String secureUrl = (String) resultData.get("secure_url");
                        if (secureUrl != null) {
                            callback.onSuccess(secureUrl);
                        } else {
                            callback.onFailure(new Exception("Could not retrieve URL from Cloudinary response."));
                        }
                    }

                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        // On failure, pass the error message back via the callback
                        callback.onFailure(new Exception("Cloudinary upload error: " + error.getDescription()));
                    }

                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {
                        // Optional: Handle if the upload is rescheduled
                    }
                })
                .dispatch(); // This starts the upload process in the background
    }
}