package com.abkhaz.type.keyboard.free;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextRestTime, editTextEnergyGained;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textEfficiencyResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextRestTime = findViewById(R.id.editTextRestTime);
        editTextEnergyGained = findViewById(R.id.editTextEnergyGained);
        btnCalculate = findViewById(R.id.btnCalculateEfficiency);
        btnCopy = findViewById(R.id.btnCopyEfficiency);
        btnShare = findViewById(R.id.btnShareEfficiency);
        btnReset = findViewById(R.id.btnResetEfficiency);
        resultCard = findViewById(R.id.resultCardRestEfficiency);
        textEfficiencyResult = findViewById(R.id.textEfficiencyResult);

        resultCard.setVisibility(View.VISIBLE);
        textEfficiencyResult.setText("Your efficiency % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateEfficiency();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateEfficiency() {
        String restStr = editTextRestTime.getText().toString().trim();
        String energyStr = editTextEnergyGained.getText().toString().trim();

        if (restStr.isEmpty() || energyStr.isEmpty()) {
            Toast.makeText(this, "Enter both rest time and energy gained.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int restTime = Integer.parseInt(restStr);
            int energy = Integer.parseInt(energyStr);

            if (restTime < 0 || energy < 0) {
                resultText = "Values must be non-negative.";
            } else if (restTime == 0 && energy == 0) {
                resultText = "Enter at least some rest or energy!";
            } else if (restTime == 0) {
                resultText = "Rest time cannot be zero.";
            } else {
                double efficiency = ((double) energy / restTime) * 100;
                String level;
                if (efficiency >= 100) {
                    level = "EXCELLENT EFFICIENCY";
                } else if (efficiency >= 60) {
                    level = "GOOD EFFICIENCY";
                } else {
                    level = "LOW EFFICIENCY";
                }
                resultText = "Efficiency: " + String.format("%.2f", efficiency) + " %\n" + level +
                        "\nRest: " + restTime + " min\nEnergy gained: " + energy + " pts";
            }
            textEfficiencyResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("RestEfficiency Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextRestTime.setText("");
        editTextEnergyGained.setText("");
        resultText = "";
        textEfficiencyResult.setText("Your efficiency % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}