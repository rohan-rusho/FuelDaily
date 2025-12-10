package marathibanner.sgtool.com.sam;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextKmPerDay, editTextMileage, editTextFuelRate;
    private AppCompatButton btnCalc, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textFuelDailyResult;
    private String resultText = "";

    DecimalFormat format = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextKmPerDay = findViewById(R.id.editTextKmPerDay);
        editTextMileage = findViewById(R.id.editTextMileage);
        editTextFuelRate = findViewById(R.id.editTextFuelRate);
        btnCalc = findViewById(R.id.btnCalculateFuelDaily);
        btnCopy = findViewById(R.id.btnCopyFuelDaily);
        btnShare = findViewById(R.id.btnShareFuelDaily);
        btnReset = findViewById(R.id.btnResetFuelDaily);
        resultCard = findViewById(R.id.resultCardFuelDaily);
        textFuelDailyResult = findViewById(R.id.textFuelDailyResult);

        resultCard.setVisibility(View.VISIBLE);
        textFuelDailyResult.setText("Daily fuel expense will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalc.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateFuelDaily();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateFuelDaily() {
        String kmStr = editTextKmPerDay.getText().toString().trim();
        String mileageStr = editTextMileage.getText().toString().trim();
        String fuelRateStr = editTextFuelRate.getText().toString().trim();

        if (kmStr.isEmpty() || mileageStr.isEmpty() || fuelRateStr.isEmpty()) {
            Toast.makeText(this, "Enter KM/day, mileage, and fuel rate.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            double kmPerDay = Double.parseDouble(kmStr);
            double mileage = Double.parseDouble(mileageStr);
            double fuelRate = Double.parseDouble(fuelRateStr);

            if (kmPerDay < 0 || mileage <= 0 || fuelRate < 0) {
                Toast.makeText(this, "Mileage must be positive; KM and rate non-negative.", Toast.LENGTH_SHORT).show();
                return;
            }

            double litersUsed = kmPerDay / mileage;
            double dailyCost = litersUsed * fuelRate;
            resultText = "Daily fuel expense: " + format.format(dailyCost);
            textFuelDailyResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("FuelDaily Result", resultText);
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
        editTextKmPerDay.setText("");
        editTextMileage.setText("");
        editTextFuelRate.setText("");
        resultText = "";
        textFuelDailyResult.setText("Daily fuel expense will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}