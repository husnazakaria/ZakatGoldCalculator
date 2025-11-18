package com.example.zakatgoldcalculator;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {

    EditText edtWeight, edtValue;
    RadioButton radioKeep, radioWear;
    Button btnCalculate, btnReset;
    TextView txtgoldMinusX, txtZakatPayable, txtTotalZakat;
    String goldType = ""; // will be manually controlled
    RadioButton selectedRadio = null; // track selected radio

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.my_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Zakat Gold Calculator");
        }

        // Bind views
        edtWeight = findViewById(R.id.edtWeight);
        edtValue = findViewById(R.id.edtValue);
        radioKeep = findViewById(R.id.radioKeep);
        radioWear = findViewById(R.id.radioWear);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnReset = findViewById(R.id.btnReset);
        txtgoldMinusX = findViewById(R.id.txtgoldMinusX);
        txtZakatPayable = findViewById(R.id.txtZakatPayable);
        txtTotalZakat = findViewById(R.id.txtTotalZakat);

        // Default state: Keep selected
        radioKeep.setChecked(true);
        selectedRadio = radioKeep;
        goldType = "Keep";

        // Toggle-able radio buttons
        radioKeep.setOnClickListener(v -> {
            if (selectedRadio == radioKeep) {
                radioKeep.setChecked(false);
                selectedRadio = null;
                goldType = "";
            } else {
                radioKeep.setChecked(true);
                radioWear.setChecked(false);
                selectedRadio = radioKeep;
                goldType = "Keep";
            }
        });

        radioWear.setOnClickListener(v -> {
            if (selectedRadio == radioWear) {
                radioWear.setChecked(false);
                selectedRadio = null;
                goldType = "";
            } else {
                radioWear.setChecked(true);
                radioKeep.setChecked(false);
                selectedRadio = radioWear;
                goldType = "Wear";
            }
        });

        // Buttons
        btnCalculate.setOnClickListener(v -> calculateZakat());
        btnReset.setOnClickListener(v -> clearFields());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menuAbout) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        } else if (id == R.id.menuShare) {
            String appUrl = "https://play.google.com/store/apps/details?id=" + getPackageName();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Check out this app!");
            shareIntent.putExtra(Intent.EXTRA_TEXT, "Download the Zakat Gold Calculator: " + appUrl);
            startActivity(Intent.createChooser(shareIntent, "Share via"));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }


    private void calculateZakat() {

        String weightStr = edtWeight.getText().toString().trim();
        String valueStr = edtValue.getText().toString().trim();

        if (TextUtils.isEmpty(weightStr)) {
            edtWeight.setError("Please enter gold weight");
            return;
        }

        if (TextUtils.isEmpty(valueStr)) {
            edtValue.setError("Please enter gold value per gram");
            return;
        }

        if (goldType.isEmpty()) {
            Toast.makeText(this, "Please select a gold type", Toast.LENGTH_SHORT).show();
            return;
        }

        double weight = Double.parseDouble(weightStr);
        double value = Double.parseDouble(valueStr);

        // Threshold X
        double x = goldType.equals("Keep") ? 85 : 200;

        // Calculations
        double goldMinusX = weight - x;
        if (goldMinusX < 0) goldMinusX = 0;

        double zakatPayable = goldMinusX * value;
        double totalZakat = zakatPayable * 0.025;

        // Output results
        txtgoldMinusX.setText(String.format("Gold Weight Minus X: %.2f g", goldMinusX));
        txtZakatPayable.setText(String.format("Zakat Payable: RM %.2f", zakatPayable));
        txtTotalZakat.setText(String.format("Total Zakat: RM %.2f", totalZakat));
    }

    private void clearFields() {
        edtWeight.setText("");
        edtValue.setText("");

        radioKeep.setChecked(true);
        radioWear.setChecked(false);
        selectedRadio = radioKeep;
        goldType = "Keep";

        txtgoldMinusX.setText(R.string.GoldMinusX);
        txtZakatPayable.setText(R.string.ZakatPayable);
        txtTotalZakat.setText(R.string.TotalZakat);
    }
}
