import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;

public class LoanApplication extends JDialog implements ActionListener
{
    JLabel l1, l2, l3, l4, l5;
    JTextField tfLoanAmount, tfInterestRate, tfTenure, tfEMI;
    JButton btnCalculate, btnApply;

    public LoanApplication(Frame ignoredParent, String ignoredCardNum, List<UserData> ignoredUserDataList) {
        setTitle("Loan Application");
        setSize(400, 350);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        l1 = new JLabel("Apply for Loan");
        l1.setFont(new Font("Arial", Font.BOLD, 18));
        l1.setBounds(120, 10, 200, 30);
        add(l1);

        l2 = new JLabel("Loan Amount:");
        l2.setBounds(50, 60, 120, 25);
        add(l2);

        tfLoanAmount = new JTextField();
        tfLoanAmount.setBounds(180, 60, 150, 25);
        add(tfLoanAmount);

        l3 = new JLabel("Interest Rate (%):");
        l3.setBounds(50, 100, 120, 25);
        add(l3);

        tfInterestRate = new JTextField();
        tfInterestRate.setBounds(180, 100, 150, 25);
        add(tfInterestRate);

        l4 = new JLabel("Tenure (months):");
        l4.setBounds(50, 140, 120, 25);
        add(l4);

        tfTenure = new JTextField();
        tfTenure.setBounds(180, 140, 150, 25);
        add(tfTenure);

        btnCalculate = new JButton("Calculate EMI");
        btnCalculate.setBounds(50, 180, 130, 30);
        btnCalculate.addActionListener(this);
        add(btnCalculate);

        l5 = new JLabel("Monthly EMI:");
        l5.setBounds(50, 220, 120, 25);
        add(l5);

        tfEMI = new JTextField();
        tfEMI.setBounds(180, 220, 150, 25);
        tfEMI.setEditable(false);
        add(tfEMI);

        btnApply = new JButton("Apply Loan");
        btnApply.setBounds(200, 260, 130, 30);
        btnApply.addActionListener(this);
        add(btnApply);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnCalculate) {
            try {
                double principal = Double.parseDouble(tfLoanAmount.getText());
                double annualRate = Double.parseDouble(tfInterestRate.getText());
                int tenure = Integer.parseInt(tfTenure.getText());

                double monthlyRate = annualRate / 12 / 100;
                double emi = (principal * monthlyRate * Math.pow(1 + monthlyRate, tenure)) /
                        (Math.pow(1 + monthlyRate, tenure) - 1);
                tfEMI.setText(String.format("%.2f", emi));
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Please enter valid numbers");
            }
        }

        if (e.getSource() == btnApply) {
            try (FileWriter fw = new FileWriter("loan_applications.txt", true)) {
                fw.write("Loan Applied: " + tfLoanAmount.getText() + " | Rate: " + tfInterestRate.getText() +
                        "% | Tenure: " + tfTenure.getText() + " months | EMI: " + tfEMI.getText() + "\n");
                JOptionPane.showMessageDialog(null, "Loan Application Submitted!");
            } catch (IOException io) {
                JOptionPane.showMessageDialog(null, "Error saving loan data");
            }
        }
    }
    }
    /** public static void main(String[] args) {
        new LoanApplication(((Frame) SignIn.this.getParent()), cardNum, userDataList).setVisible(true);
    }
} **/
