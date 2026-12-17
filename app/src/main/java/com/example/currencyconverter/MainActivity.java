package com.example.currencyconverter;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import androidx.appcompat.app.AppCompatActivity;


public class MainActivity extends AppCompatActivity {
    EditText amountInput;
    Spinner currencySpinner;
    Button convertButton;
    Button clearButton;
    TextView resultText;
    TextView rateText;
    String[] currencies = {"USD", "EUR", "GBP", "JPY", "INR", "GHS"};
    double exchangeRate;
    double convertedAmount;
    double rate;
    double amount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        amountInput = findViewById(R.id.amountInput);
        currencySpinner = findViewById(R.id.currencySpinner);
        convertButton = findViewById(R.id.convertButton);
        clearButton = findViewById(R.id.clearButton);
        resultText = findViewById(R.id.resultText);
        rateText = findViewById(R.id.rateText);
        convertButton.setOnClickListener(v -> {
            amount = Double.parseDouble(amountInput.getText().toString());
            String selectedCurrency = currencySpinner.getSelectedItem().toString();
            fetchExchangeRate(selectedCurrency, amount);
            if (currencySpinner.getSelectedItemPosition() == 0) {
                Toast.makeText(MainActivity.this, "Invalid currency", Toast.LENGTH_SHORT).show();
            }
            else {
                convertedAmount = amount * exchangeRate;
                rate = 1 / exchangeRate;
                resultText.setText("Converted Amount: " + convertedAmount);
                rateText.setText("Exchange Rate: " + rate);
            }
            resultText.setText("Converted Amount: " + convertedAmount);
            rateText.setText("Exchange Rate: " + rate);
            amountInput.setText("");
            currencySpinner.setSelection(0);
            resultText.setText("");
            rateText.setText("");
        });
        clearButton.setOnClickListener(v -> {
            amountInput.setText("");
            currencySpinner.setSelection(0);
            resultText.setText("");
            rateText.setText("");
        });
    }
    private double getExchangeRate(String currency) {
        switch (currency) {
            case "USD":
                return 1.0;

            case "EUR":
                return 0.;

            case "GBP":
                return 0.;

            case "JPY":
                return 0.;

            case "INR":
                return 0.;

            case "GHS":
                return 0.;

            default:
                return 0.;
        }
    }
    private void fetchExchangeRate( String currency, double amount) {
        new Thread(() -> {
            try {
                URL url = new URL("https://api.exchangerate-api.com/v4/latest/" + currency);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                JSONObject jsonResponse = new JSONObject(response.toString());
                JSONObject rates = jsonResponse.getJSONObject("rates");
                double rate = rates.getDouble(currency);
                runOnUiThread(() -> {
                    convertedAmount = amount * rate;
                    resultText.setText("Converted Amount: " + convertedAmount);
                    rateText.setText("Exchange Rate: " + rate);
                });
                connection.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        }
    }
