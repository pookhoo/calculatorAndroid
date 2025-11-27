package com.example.calculator;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView resultTextView;
    private TextView operationTextView;

    private String currentNumber = "";
    private String firstOperand = "";
    private String operator = "";
    private boolean isNewOperation = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resultTextView = findViewById(R.id.resultTextView);
        operationTextView = findViewById(R.id.operationTextView);

        // Инициализация кнопок цифр
        int[] numberButtonIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        };

        for (int id : numberButtonIds) {
            findViewById(id).setOnClickListener(this);
        }

        // Инициализация кнопок операций
        int[] operatorButtonIds = {
                R.id.btnAdd, R.id.btnSubtract, R.id.btnMultiply, R.id.btnDivide,
                R.id.btnEquals, R.id.btnClear, R.id.btnDelete, R.id.btnDot,
                R.id.btnPercent, R.id.btnPlusMinus
        };

        for (int id : operatorButtonIds) {
            findViewById(id).setOnClickListener(this);
        }
    }

    @Override
    public void onClick(View view) {
        MaterialButton button = (MaterialButton) view;
        String buttonText = button.getText().toString();

        int id = view.getId();

        if (id == R.id.btnClear) {
            clear();
        } else if (id == R.id.btnDelete) {
            delete();
        } else if (id == R.id.btnDot) {
            addDecimalPoint();
        } else if (id == R.id.btnPlusMinus) {
            toggleSign();
        } else if (id == R.id.btnPercent) {
            calculatePercent();
        } else if (id == R.id.btnAdd || id == R.id.btnSubtract ||
                id == R.id.btnMultiply || id == R.id.btnDivide) {
            setOperator(buttonText);
        } else if (id == R.id.btnEquals) {
            calculate();
        } else {
            // Нажата цифра
            appendNumber(buttonText);
        }
    }

    private void appendNumber(String number) {
        if (isNewOperation) {
            currentNumber = number;
            isNewOperation = false;
        } else {
            // Ограничение на количество цифр
            if (currentNumber.length() < 15) {
                currentNumber += number;
            }
        }
        updateDisplay();
    }

    private void addDecimalPoint() {
        if (isNewOperation) {
            currentNumber = "0.";
            isNewOperation = false;
        } else if (!currentNumber.contains(".")) {
            if (currentNumber.isEmpty()) {
                currentNumber = "0.";
            } else {
                currentNumber += ".";
            }
        }
        updateDisplay();
    }

    private void setOperator(String op) {
        if (!currentNumber.isEmpty()) {
            if (!firstOperand.isEmpty() && !operator.isEmpty()) {
                calculate();
            }
            firstOperand = currentNumber;
            operator = op;
            operationTextView.setText(formatNumber(firstOperand) + " " + operator);
            currentNumber = "";
            isNewOperation = true;
        } else if (!firstOperand.isEmpty()) {
            operator = op;
            operationTextView.setText(formatNumber(firstOperand) + " " + operator);
        }
    }

    private void calculate() {
        if (firstOperand.isEmpty() || currentNumber.isEmpty() || operator.isEmpty()) {
            return;
        }

        double num1 = Double.parseDouble(firstOperand);
        double num2 = Double.parseDouble(currentNumber);
        double result = 0;

        switch (operator) {
            case "+":
                result = num1 + num2;
                break;
            case "-":
                result = num1 - num2;
                break;
            case "×":
                result = num1 * num2;
                break;
            case "÷":
                if (num2 == 0) {
                    resultTextView.setText("Ошибка");
                    operationTextView.setText("");
                    clear();
                    return;
                }
                result = num1 / num2;
                break;
        }

        operationTextView.setText(formatNumber(firstOperand) + " " + operator + " " + formatNumber(currentNumber) + " =");
        currentNumber = formatResult(result);
        resultTextView.setText(formatNumber(currentNumber));

        firstOperand = "";
        operator = "";
        isNewOperation = true;
    }

    private void clear() {
        currentNumber = "";
        firstOperand = "";
        operator = "";
        isNewOperation = true;
        resultTextView.setText("0");
        operationTextView.setText("");
    }

    private void delete() {
        if (!currentNumber.isEmpty() && !isNewOperation) {
            currentNumber = currentNumber.substring(0, currentNumber.length() - 1);
            if (currentNumber.isEmpty()) {
                currentNumber = "";
                resultTextView.setText("0");
            } else {
                updateDisplay();
            }
        }
    }

    private void toggleSign() {
        if (!currentNumber.isEmpty() && !currentNumber.equals("0")) {
            if (currentNumber.startsWith("-")) {
                currentNumber = currentNumber.substring(1);
            } else {
                currentNumber = "-" + currentNumber;
            }
            updateDisplay();
        }
    }

    private void calculatePercent() {
        if (!currentNumber.isEmpty()) {
            double number = Double.parseDouble(currentNumber);
            if (!firstOperand.isEmpty()) {
                // Процент от первого операнда
                double first = Double.parseDouble(firstOperand);
                number = first * (number / 100);
            } else {
                // Просто деление на 100
                number = number / 100;
            }
            currentNumber = formatResult(number);
            updateDisplay();
        }
    }

    private void updateDisplay() {
        if (currentNumber.isEmpty()) {
            resultTextView.setText("0");
        } else {
            resultTextView.setText(formatNumber(currentNumber));
        }
    }

    private String formatResult(double result) {
        if (result == (long) result) {
            return String.valueOf((long) result);
        } else {
            // Ограничиваем количество знаков после запятой
            String formatted = String.format("%.10f", result);
            // Убираем лишние нули в конце
            formatted = formatted.replaceAll("0+$", "").replaceAll("\\.$", "");
            return formatted;
        }
    }

    private String formatNumber(String number) {
        if (number.isEmpty()) return "0";

        try {
            // Проверяем, есть ли десятичная точка
            if (number.contains(".")) {
                String[] parts = number.split("\\.");
                String integerPart = parts[0];
                String decimalPart = parts.length > 1 ? parts[1] : "";

                // Форматируем целую часть с разделителями тысяч
                boolean isNegative = integerPart.startsWith("-");
                if (isNegative) {
                    integerPart = integerPart.substring(1);
                }

                StringBuilder formatted = new StringBuilder();
                int count = 0;
                for (int i = integerPart.length() - 1; i >= 0; i--) {
                    if (count > 0 && count % 3 == 0) {
                        formatted.insert(0, " ");
                    }
                    formatted.insert(0, integerPart.charAt(i));
                    count++;
                }

                String result = formatted.toString();
                if (isNegative) {
                    result = "-" + result;
                }

                return result + "." + decimalPart;
            } else {
                boolean isNegative = number.startsWith("-");
                String absNumber = isNegative ? number.substring(1) : number;

                StringBuilder formatted = new StringBuilder();
                int count = 0;
                for (int i = absNumber.length() - 1; i >= 0; i--) {
                    if (count > 0 && count % 3 == 0) {
                        formatted.insert(0, " ");
                    }
                    formatted.insert(0, absNumber.charAt(i));
                    count++;
                }

                if (isNegative) {
                    formatted.insert(0, "-");
                }

                return formatted.toString();
            }
        } catch (Exception e) {
            return number;
        }
    }
}