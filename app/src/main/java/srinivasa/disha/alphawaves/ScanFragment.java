package srinivasa.disha.alphawaves;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import srinivasa.disha.alphawaves.data.ReceiptDatabase;
import srinivasa.disha.alphawaves.data.ReceiptEntity;

public class ScanFragment extends Fragment {

    private ImageView imageView;
    private TextView resultTextView;
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_scan, container, false);

        Button selectImageButton = view.findViewById(R.id.selectImageButton);
        imageView = view.findViewById(R.id.imageView);
        resultTextView = view.findViewById(R.id.resultTextView);

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        imageView.setImageURI(imageUri);

                        try {
                            Bitmap bitmap;
                            if (Build.VERSION.SDK_INT >= 28) {
                                bitmap = ImageDecoder.decodeBitmap(ImageDecoder.createSource(requireContext().getContentResolver(), imageUri));
                            } else {
                                bitmap = MediaStore.Images.Media.getBitmap(requireContext().getContentResolver(), imageUri);
                            }
                            runTextRecognition(bitmap);
                        } catch (IOException e) {
                            e.printStackTrace();
                            resultTextView.setText("Image load failed: " + e.getMessage());
                        }
                    }
                });

        selectImageButton.setOnClickListener(v -> openGallery());

        return view;
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void runTextRecognition(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        recognizer.process(image)
                .addOnSuccessListener(this::processText)
                .addOnFailureListener(e -> resultTextView.setText("Text recognition failed: " + e.getMessage()));
    }

    private void processText(Text visionText) {
        String[] rawLines = visionText.getText().split("\n");
        List<String> lines = new ArrayList<>();

        // Step 1: Skip noisy lines 1, 3, 4
        for (int i = 0; i < rawLines.length; i++) {
            //if (i == 0 || i == 2 || i == 3) continue;
            String cleaned = rawLines[i].trim();
            if (!cleaned.isEmpty()) lines.add(cleaned);
        }

        // Step 2: Split items and summary
        int total = lines.size();
        List<String> itemLines = lines.subList(0, Math.max(0, total - 6));
        List<String> summaryLines = lines.subList(Math.max(0, total - 3), total);

        // Step 3: Format for display
        int n = itemLines.size() / 2;
        StringBuilder result = new StringBuilder("Scan Results\n\n");
        for (int i = 3; i < n; i++) {
            String left = itemLines.get(i);
            String right = (i + n < itemLines.size()) ? itemLines.get(i + n) : "";
            int totalWidth = 50;
            String format = "%-" + (totalWidth - right.length()) + "s%s\n";
            result.append(String.format(format, left, right));
        }

        result.append("\nSummary\n\n");
        for (String summary : summaryLines) {
            result.append(summary).append("\n");
        }

        resultTextView.setText(result.toString().trim());

        // Step 4: Save to Room (in background thread)
        String itemSection = String.join("\n", itemLines);
        String summarySection = String.join("\n", summaryLines);
        String currentDate = java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());

        ReceiptEntity receipt = new ReceiptEntity(currentDate, itemSection, summarySection);
        new Thread(() -> {
            ReceiptDatabase.getInstance(requireContext().getApplicationContext())
                    .receiptDao()
                    .insert(receipt);
        }).start();
    }
}
