import java.util.*;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.*;
import javax.swing.*;

public class Calculator {
    int boardWidth = 360 ;
    int boardHeight = 540;

    Color customLightGray = new Color(212, 212 , 210);
    Color customDarkGray = new Color(80, 80 , 80);
    Color customBlack = new Color(28,28,28);
    Color customOrange = new Color(255, 149 , 0);

    String[] buttonValues = {
        "AC" , "+/-", "%", "÷",
        "7", "8","9","x",
        "4","5","6","-",
        "1","2","3","+",
        "0",".","√","="
    };

    String[] rightSymbols = { "÷", "x", "-", "+", "="};
    String[] topSymbols = { "AC" , "+/-", "%"};

    JFrame frame = new JFrame("Calculator");
    JLabel displayLabel = new JLabel();
    JPanel displayPanel= new JPanel();
    JPanel buttonsPanel = new JPanel();
    JLabel historyLabel = new JLabel();

    // store operands/operators as strings for easy display
    String A = null;          // left operand (stored as string)
    String operator = null;   // "+", "-", "x", "÷"
    String B = null;          // right operand (temporary)

    public Calculator(){
       // ---- Display Labels ----
       historyLabel.setBackground(customBlack);
       historyLabel.setForeground(Color.LIGHT_GRAY);
       historyLabel.setFont(new Font("Arial", Font.PLAIN, 22));
       historyLabel.setHorizontalAlignment(JLabel.RIGHT);
       historyLabel.setOpaque(true);
       historyLabel.setText(""); // initially empty

       displayLabel.setBackground(customBlack);
       displayLabel.setForeground(Color.WHITE);
       displayLabel.setFont(new Font("Arial", Font.BOLD, 48));
       displayLabel.setHorizontalAlignment(JLabel.RIGHT);
       displayLabel.setOpaque(true);
       displayLabel.setText("0");

       // Panel to hold both history + display
       displayPanel.setLayout(new GridLayout(2, 1));
       displayPanel.add(historyLabel);
       displayPanel.add(displayLabel);

       // build frame
       frame.setSize(boardWidth,boardHeight);
       frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
       frame.setLocationRelativeTo(null);
       frame.setResizable(false);
       frame.setLayout(new BorderLayout());
       frame.add(displayPanel, BorderLayout.NORTH);

       // ---- Buttons ----
       buttonsPanel.setLayout(new GridLayout(5,4,6,6));
       buttonsPanel.setBackground(customBlack);
       buttonsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
       frame.add(buttonsPanel, BorderLayout.CENTER);

       // create buttons
       for (int i = 0; i < buttonValues.length; i++) {
           String val = buttonValues[i];
           JButton btn = new JButton(val);
           btn.setFont(new Font("Arial", Font.PLAIN, 30));
           btn.setFocusable(false);

           if (Arrays.asList(topSymbols).contains(val)) {
               btn.setBackground(customLightGray);
               btn.setForeground(customBlack);
           } else if (Arrays.asList(rightSymbols).contains(val)) {
               btn.setBackground(customOrange);
               btn.setForeground(Color.white);
           } else {
               btn.setBackground(customDarkGray);
               btn.setForeground(Color.white);
           }

           btn.addActionListener(new ActionListener() {
               public void actionPerformed(ActionEvent e) {
                   String clicked = ((JButton)e.getSource()).getText();
                   handleClick(clicked);
               }
           });

           buttonsPanel.add(btn);
       }

       frame.setVisible(true); // show UI after building
    }

    // central click handler
    private void handleClick(String clicked) {
        // TOP SYMBOLS
        if (Arrays.asList(topSymbols).contains(clicked)) {
            if (clicked.equals("AC")) {
                clearAll();
            } else if (clicked.equals("+/-")) {
                // negate current display
                try {
                    double cur = Double.parseDouble(displayLabel.getText());
                    cur = -cur;
                    displayLabel.setText(removeZeroDecimal(cur));
                    // update history if operator present
                    if (operator != null && A != null) historyLabel.setText(A + " " + operator + " " + displayLabel.getText());
                } catch (NumberFormatException ex) {
                    displayLabel.setText("0");
                }
            } else if (clicked.equals("%")) {
                try {
                    double cur = Double.parseDouble(displayLabel.getText());
                    cur = cur / 100.0;
                    displayLabel.setText(removeZeroDecimal(cur));
                    if (operator != null && A != null) historyLabel.setText(A + " " + operator + " " + displayLabel.getText());
                } catch (NumberFormatException ex) {
                    displayLabel.setText("0");
                }
            }
            return;
        }

        // RIGHT SYMBOLS (operators and equals)
        if (Arrays.asList(rightSymbols).contains(clicked)) {
            if (clicked.equals("=")) {
                if (operator != null && A != null) {
                    B = displayLabel.getText();
                    Double numA = tryParse(A);
                    Double numB = tryParse(B);
                    if (numA == null || numB == null) {
                        displayLabel.setText("Error");
                        historyLabel.setText("");
                        operator = null; A = null; B = null;
                        return;
                    }
                    double result = applyOp(numA, numB, operator);
                    String out = removeZeroDecimal(result);
                    historyLabel.setText(A + " " + operator + " " + B + " =");
                    displayLabel.setText(out);

                    // prepare for next input: keep result visible, clear operator so next operator treats result as A
                    A = out;
                    operator = null;
                    B = null;
                }
            } else {
                // operator clicked (+, -, x, ÷)
                // If user already had a pending operator and typed a B, compute it first (chaining)
                if (operator == null) {
                    // no pending op, store current displayed number as A
                    A = displayLabel.getText();
                } else {
                    // apply previous operator with current display as B
                    B = displayLabel.getText();
                    Double numA = tryParse(A);
                    Double numB = tryParse(B);
                    if (numA == null || numB == null) {
                        displayLabel.setText("Error");
                        historyLabel.setText("");
                        operator = null; A = null; B = null;
                        return;
                    }
                    double tmp = applyOp(numA, numB, operator);
                    A = removeZeroDecimal(tmp);
                    displayLabel.setText(A);
                }
                // set new operator and prepare for entering B
                operator = clicked;
                historyLabel.setText(A + " " + operator);
                displayLabel.setText("0");
            }
            return;
        }

        // OTHER KEYS: digits, ".", "√"
        if (clicked.equals(".")) {
            if (!displayLabel.getText().contains(".")) {
                displayLabel.setText(displayLabel.getText() + ".");
            }
            // update history if in middle of expression
            if (operator != null && A != null) historyLabel.setText(A + " " + operator + " " + displayLabel.getText());
            return;
        }

        if (clicked.equals("√")) {
            try {
                double cur = Double.parseDouble(displayLabel.getText());
                if (cur < 0) {
                    displayLabel.setText("Error");
                    historyLabel.setText("");
                    operator = null; A = null; B = null;
                } else {
                    double out = Math.sqrt(cur);
                    displayLabel.setText(removeZeroDecimal(out));
                    if (operator != null && A != null) historyLabel.setText(A + " " + operator + " " + displayLabel.getText());
                }
            } catch (NumberFormatException ex) {
                displayLabel.setText("0");
            }
            return;
        }

        // digits
        if ("0123456789".contains(clicked)) {
            if (displayLabel.getText().equals("0")) {
                displayLabel.setText(clicked);
            } else {
                displayLabel.setText(displayLabel.getText() + clicked);
            }
            if (operator != null && A != null) historyLabel.setText(A + " " + operator + " " + displayLabel.getText());
            return;
        }
    }

    // helper: parse string to double safely
    private Double tryParse(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return null;
        }
    }

    private double applyOp(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "x": case "X": return a * b;
            case "÷":
                if (b == 0) return Double.NaN; // handled by removeZeroDecimal
                return a / b;
            default: return b;
        }
    }

    void clearAll(){
        A = null;
        operator = null;
        B = null;
        displayLabel.setText("0");
        historyLabel.setText("");
    }

    String removeZeroDecimal(double numDisplay) {
        if (Double.isInfinite(numDisplay) || Double.isNaN(numDisplay)) return "Error";
        if (numDisplay % 1 == 0) {
            return Integer.toString((int) numDisplay);
        }
        // trim trailing zeros from double string
        String s = Double.toString(numDisplay);
        if (s.contains("E")) return s; // scientific
        // remove trailing zeros
        while (s.contains(".") && (s.endsWith("0"))) s = s.substring(0, s.length() - 1);
        if (s.endsWith(".")) s = s.substring(0, s.length() - 1);
        return s;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Calculator());
    }
}
