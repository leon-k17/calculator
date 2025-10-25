import javax.swing.*; 
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

// Model class - handles calculation logic
class CalculatorModel {
    double firstOperand;
    double secondOperand;
    private String operator;
    private boolean startNewNumber;
    
    public CalculatorModel() {
        clear();
    }
    
    public void setFirstOperand(double value) {
        this.firstOperand = value;
    }
    
    public void setSecondOperand(double value) {
        this.secondOperand = value;
    }
    
    public void setOperator(String op) {
        this.operator = op;
    }
    
    public String getOperator() {
        return operator;
    }
    
    public boolean isStartNewNumber() {
        return startNewNumber;
    }
    
    public void setStartNewNumber(boolean value) {
        this.startNewNumber = value;
    }
    
    public double calculate() {
        switch(operator) {
            case "+": return firstOperand + secondOperand;
            case "-": return firstOperand - secondOperand;
            case "×": return firstOperand * secondOperand;
            case "÷":
                if(secondOperand == 0) throw new ArithmeticException("Cannot divide by zero");
                return firstOperand / secondOperand;
            case "%": return firstOperand % secondOperand;
            default: return secondOperand;
        }
    }
    
    public void clear() {
        firstOperand = 0;
        secondOperand = 0;
        operator = "";
        startNewNumber = true;
    }
}

// View class - handles UI
class CalculatorView extends JFrame {
    private JTextField display;
    private JLabel expressionLabel;
    private JPanel buttonPanel;
    
    private final Color BG_COLOR = new Color(32, 32, 32);
    private final Color DISPLAY_BG = new Color(45, 45, 45);
    private final Color NUMBER_BG = new Color(60, 60, 60);
    private final Color OPERATOR_BG = new Color(255, 149, 0);
    private final Color SPECIAL_BG = new Color(165, 165, 165);
    private final Color TEXT_COLOR = Color.WHITE;
    
    public CalculatorView() {
        setTitle("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(380, 550);
        setResizable(false);
        setLayout(new BorderLayout(0, 10));
        getContentPane().setBackground(BG_COLOR);
        initializeComponents();
        setLocationRelativeTo(null);
    }
    
    private void initializeComponents() {
        JPanel displayPanel = new JPanel(new BorderLayout(0,5));
        displayPanel.setBackground(DISPLAY_BG);
        displayPanel.setBorder(new EmptyBorder(20,20,20,20));
        
        expressionLabel = new JLabel("");
        expressionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        expressionLabel.setForeground(new Color(180,180,180));
        expressionLabel.setHorizontalAlignment(JLabel.RIGHT);
        displayPanel.add(expressionLabel, BorderLayout.NORTH);
        
        display = new JTextField("0");
        display.setEditable(false);
        display.setFont(new Font("Segoe UI", Font.BOLD, 48));
        display.setHorizontalAlignment(JTextField.RIGHT);
        display.setBackground(DISPLAY_BG);
        display.setForeground(TEXT_COLOR);
        display.setBorder(null);
        displayPanel.add(display, BorderLayout.CENTER);
        
        add(displayPanel, BorderLayout.NORTH);
        
        buttonPanel = new JPanel(new GridLayout(5, 4, 10, 10));
        buttonPanel.setBackground(BG_COLOR);
        buttonPanel.setBorder(new EmptyBorder(0,20,20,20));
        add(buttonPanel, BorderLayout.CENTER);
    }
    
    public JTextField getDisplay() { return display; }
    public JLabel getExpressionLabel() { return expressionLabel; }
    public JPanel getButtonPanel() { return buttonPanel; }
    
    public void updateDisplay(String text) { display.setText(text); }
    public void updateExpression(String text) { expressionLabel.setText(text); }
    
    public Color getNumberBgColor() { return NUMBER_BG; }
    public Color getOperatorBgColor() { return OPERATOR_BG; }
    public Color getSpecialBgColor() { return SPECIAL_BG; }
    public Color getTextColor() { return TEXT_COLOR; }
}

// Custom button
class CalculatorButton extends JButton {
    public CalculatorButton(String text, Color bgColor, Color fgColor) {
        super(text);
        setFont(new Font("Segoe UI", Font.BOLD, 22));
        setBackground(bgColor);
        setForeground(fgColor);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(true);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { setBackground(bgColor.brighter()); }
            @Override
            public void mouseExited(MouseEvent e) { setBackground(bgColor); }
        });
    }
}

// Controller class
class CalculatorController {
    private CalculatorModel model;
    private CalculatorView view;
    
    public CalculatorController(CalculatorModel model, CalculatorView view) {
        this.model = model;
        this.view = view;
        initializeButtons();
    }
    
    private void initializeButtons() {
        String[][] buttonLabels = {
            {"C", "±", "%", "÷"},
            {"7", "8", "9", "×"},
            {"4", "5", "6", "-"},
            {"1", "2", "3", "+"},
            {"⌫", "0", ".", "="}
        };
        
        JPanel panel = view.getButtonPanel();
        for(String[] row : buttonLabels) {
            for(String label : row) {
                Color bgColor;
                Color fgColor = view.getTextColor();
                if(label.matches("[0-9.]")) bgColor = view.getNumberBgColor();
                else if(label.matches("[+\\-×÷%]")) bgColor = view.getOperatorBgColor();
                else { bgColor = view.getSpecialBgColor(); if(!label.equals("=")) fgColor = Color.BLACK; }
                
                CalculatorButton button = new CalculatorButton(label, bgColor, fgColor);
                button.addActionListener(new ButtonClickListener());
                panel.add(button);
            }
        }
    }
    
    private class ButtonClickListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String cmd = e.getActionCommand();
            if(cmd.matches("[0-9]")) handleNumber(cmd);
            else if(cmd.equals(".")) handleDecimal();
            else if(cmd.matches("[+\\-×÷%]")) handleOperator(cmd);
            else if(cmd.equals("=")) handleEquals();
            else if(cmd.equals("C")) handleClear();
            else if(cmd.equals("⌫")) handleBackspace();
            else if(cmd.equals("±")) handleNegate();
        }
        
        private void handleNumber(String num) {
            String current = view.getDisplay().getText();
            if(model.isStartNewNumber()) {
                view.updateDisplay(num);
                model.setStartNewNumber(false);
            } else {
                if(current.equals("0")) view.updateDisplay(num);
                else if(current.length() < 15) view.updateDisplay(current + num);
            }
        }
        
        private void handleDecimal() {
            String current = view.getDisplay().getText();
            if(model.isStartNewNumber()) {
                view.updateDisplay("0.");
                model.setStartNewNumber(false);
            } else if(!current.contains(".") && current.length() < 15) {
                view.updateDisplay(current + ".");
            }
        }
        
        private void handleOperator(String op) {
            double current = Double.parseDouble(view.getDisplay().getText());
            
            if(!model.getOperator().isEmpty() && !model.isStartNewNumber()) {
                model.setSecondOperand(current);
                try {
                    double result = model.calculate();
                    view.updateDisplay(formatResult(result));
                    model.setFirstOperand(result);
                } catch(ArithmeticException ex) {
                    view.updateDisplay("Error");
                    view.updateExpression("");
                    model.clear();
                    return;
                }
            } else if(model.isStartNewNumber()) {
                // Allow operator change without calculation
            } else {
                model.setFirstOperand(current);
            }
            
            model.setOperator(op);
            view.updateExpression(formatResult(model.firstOperand) + " " + op);
            model.setStartNewNumber(true);
        }
        
        private void handleEquals() {
            if(model.getOperator().isEmpty()) return;
            
            double current = Double.parseDouble(view.getDisplay().getText());
            model.setSecondOperand(current);
            
            String expression = formatResult(model.firstOperand) + " " + model.getOperator() + " " + formatResult(current);
            
            try {
                double result = model.calculate();
                view.updateExpression(expression + " =");
                view.updateDisplay(formatResult(result));
                model.setFirstOperand(result);
                model.setOperator("");
                model.setStartNewNumber(true);
            } catch(ArithmeticException ex) {
                view.updateDisplay("Error");
                view.updateExpression("");
                model.clear();
            }
        }
        
        private void handleClear() {
            model.clear();
            view.updateDisplay("0");
            view.updateExpression("");
        }
        
        private void handleBackspace() {
            String current = view.getDisplay().getText();
            if(current.length() > 1) view.updateDisplay(current.substring(0, current.length() - 1));
            else { view.updateDisplay("0"); model.setStartNewNumber(true); }
        }
        
        private void handleNegate() {
            String current = view.getDisplay().getText();
            double value = Double.parseDouble(current);
            value = -value;
            view.updateDisplay(formatResult(value));
            if(model.isStartNewNumber()) model.setFirstOperand(value);
            else model.setSecondOperand(value);
        }
        
        private String formatResult(double result) {
            if(result == (long) result) return String.format("%d", (long) result);
            String formatted = String.format("%.8f", result);
            formatted = formatted.replaceAll("0*$", "").replaceAll("\\.$", "");
            return formatted;
        }
    }
}

// Main class
public class CalculatorApp {
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch(Exception e){ e.printStackTrace(); }
        
        SwingUtilities.invokeLater(() -> {
            CalculatorModel model = new CalculatorModel();
            CalculatorView view = new CalculatorView();
            new CalculatorController(model, view);
            view.setVisible(true);
        });
    }
}
