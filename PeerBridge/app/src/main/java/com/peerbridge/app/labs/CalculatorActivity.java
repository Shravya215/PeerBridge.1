package com.peerbridge.app.labs;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.peerbridge.app.R;
import com.peerbridge.app.util.Ui;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Lab Program 2: Simple Calculator built from Button, TextView and EditText controls,
 * supporting addition, subtraction, multiplication and division.
 */
public class CalculatorActivity extends AppCompatActivity {

    private TextView tvResult;
    private EditText etInput;

    private final StringBuilder current = new StringBuilder();
    private Double firstOperand = null;
    private String operator = null;
    private boolean justEvaluated = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);
        Ui.setupToolbar(this, "Simple Calculator");

        tvResult = findViewById(R.id.tvResult);
        etInput = findViewById(R.id.etInput);
        etInput.setShowSoftInputOnFocus(false);

        bindKeys(findViewById(R.id.keypad));
        refresh();
    }

    private void bindKeys(ViewGroup group) {
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof Button) {
                child.setOnClickListener(v -> onKey(((Button) v).getText().toString()));
            } else if (child instanceof ViewGroup) {
                bindKeys((ViewGroup) child);
            }
        }
    }

    private void onKey(String key) {
        switch (key) {
            case "C":
                current.setLength(0);
                firstOperand = null;
                operator = null;
                justEvaluated = false;
                tvResult.setText("0");
                break;
            case "⌫":
                if (current.length() > 0) current.setLength(current.length() - 1);
                break;
            case "+":
            case "−":
            case "×":
            case "÷":
                onOperator(key);
                break;
            case "=":
                onEquals();
                return;
            case "%":
                if (current.length() > 0) setCurrent(parse(current.toString()) / 100);
                break;
            case "±":
                if (current.length() > 0) {
                    if (current.charAt(0) == '-') current.deleteCharAt(0);
                    else current.insert(0, '-');
                }
                break;
            case ".":
                startFreshIfNeeded();
                if (current.indexOf(".") < 0) current.append(current.length() == 0 ? "0." : ".");
                break;
            default:
                startFreshIfNeeded();
                current.append(key);
        }
        refresh();
    }

    private void startFreshIfNeeded() {
        if (justEvaluated) {
            current.setLength(0);
            firstOperand = null;
            justEvaluated = false;
        }
    }

    private void onOperator(String op) {
        justEvaluated = false;
        if (current.length() == 0) {
            if (firstOperand != null) operator = op;
            return;
        }
        double value = parse(current.toString());
        if (firstOperand != null && operator != null) {
            Double result = compute(firstOperand, operator, value);
            if (result == null) {
                showDivideByZero();
                return;
            }
            firstOperand = result;
            tvResult.setText(format(result));
        } else {
            firstOperand = value;
        }
        operator = op;
        current.setLength(0);
    }

    private void onEquals() {
        if (firstOperand == null || operator == null || current.length() == 0) return;
        double second = parse(current.toString());
        String expression = format(firstOperand) + " " + operator + " " + format(second) + " =";
        Double result = compute(firstOperand, operator, second);
        if (result == null) {
            showDivideByZero();
            return;
        }
        tvResult.setText(format(result));
        etInput.setText(expression);
        firstOperand = null;
        operator = null;
        setCurrent(result);
        justEvaluated = true;
    }

    private void showDivideByZero() {
        tvResult.setText("Cannot divide by zero");
        current.setLength(0);
        firstOperand = null;
        operator = null;
        refresh();
    }

    /** @return the result, or null for division by zero */
    private static Double compute(double a, String op, double b) {
        switch (op) {
            case "+":
                return a + b;
            case "−":
                return a - b;
            case "×":
                return a * b;
            case "÷":
                return b == 0 ? null : a / b;
            default:
                return b;
        }
    }

    private void setCurrent(double value) {
        current.setLength(0);
        current.append(format(value));
    }

    private void refresh() {
        String text = operator == null
                ? current.toString()
                : format(firstOperand) + " " + operator + " " + current;
        etInput.setText(text.isEmpty() ? "" : text);
        etInput.setSelection(etInput.getText().length());
    }

    private static double parse(String s) {
        if (s.equals("-") || s.isEmpty()) return 0;
        return Double.parseDouble(s);
    }

    private static String format(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) return "Error";
        BigDecimal bd = BigDecimal.valueOf(value).setScale(8, RoundingMode.HALF_UP).stripTrailingZeros();
        return bd.signum() == 0 ? "0" : bd.toPlainString();
    }
}
