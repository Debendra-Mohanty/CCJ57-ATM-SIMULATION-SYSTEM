import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

class TMoney extends JDialog {
    private JTextField accNo, moneyT;
    private JButton transButton, cancelButton;
    private List<UserData> userDataList;
    private String cardNum;
    private Validate v;

    /**
     * Constructor to initialize the Change PIN dialog.
     *
     * @param owner        The owner frame of the dialog.
     * @param cardNum      The card number of the user.
     * @param userDataList The list of user data.
     */
    public TMoney(Frame owner, String cardNum, List<UserData> userDataList) {

        super(owner, "Transfer Money", true);
        setIconImage(new ImageIcon("src/icon.png").getImage());
        this.cardNum = cardNum;
        this.userDataList = userDataList;
        v = new Validate();

        setLayout(new GridLayout(4, 2, 10, 10));
        accNo = new JTextField();
        moneyT = new JTextField();
        transButton = new JButton("Transfer Money");
        cancelButton = new JButton("Cancel");

        add(new JLabel("Enter Receiver's Amount Number:"));
        add(accNo);
        add(new JLabel("Enter Money:"));
        add(moneyT);
        add(transButton);
        add(cancelButton);

        // Action listener for the change button
        transButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String receiverAcc = accNo.getText().trim();
                String transferAmt = moneyT.getText().trim();

                if (!v.isAccountNumber(receiverAcc)) {
                    JOptionPane.showMessageDialog(null, "Please enter a valid account number format.");
                    return;
                }

                if (!UserData.exitsAccNo(receiverAcc)) {
                    JOptionPane.showMessageDialog(null, "Receiver account does not exist.");
                    return;
                }

                if (!v.isAmount(transferAmt)) {
                    JOptionPane.showMessageDialog(null, "Please enter a valid amount.");
                    return;
                }

                double myOldBal = Double.parseDouble(UserData.getData(cardNum, 5, userDataList));
                double reqAmount = Double.parseDouble(transferAmt);
                String rCard = UserData.getData(receiverAcc, userDataList);
                double reOldBal = Double.parseDouble(UserData.getData(rCard, 5, userDataList));
                double d = myOldBal - reqAmount;

                if (d < 1000) {
                    JOptionPane.showMessageDialog(null, "You must maintain at least ₹1000 in your account.");
                    return;
                }


                // Update balances
                UserData.setData(cardNum, 5, String.valueOf(myOldBal - reqAmount), userDataList);
                UserData.setData(rCard, 5, String.valueOf(reOldBal + reqAmount), userDataList);

                // Optionally log transaction to file
                try (BufferedWriter writer = new BufferedWriter(new FileWriter("transactions.txt", true))) {
                    writer.write("Transferred ₹" + reqAmount + " from " + cardNum + " to " + receiverAcc);
                    writer.newLine();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }

                JOptionPane.showMessageDialog(null, "₹" + reqAmount + " successfully transferred to Account: " + receiverAcc);
                dispose();


            }
        });


        // Action listener for the cancel button
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose(); // Close the dialog
            }
        });

        pack();
        setLocationRelativeTo(null);
    }
    private void recordTransaction(String accNumS,double amountS,String accNumR,double amountR ) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("records.txt", true))) {
            writer.write("Account Number: " + accNumS + "  TO  " + accNumR +"\n");
            writer.write(  "Transfer" +" Time: " + java.time.LocalDateTime.now() + "\n");
            writer.write( "Transferred"+" Amount: " + amountS + " ₹\n\n");
            writer.write("Account Number: " + accNumR + "  FROM  " + accNumS +"\n");
            writer.write(  "Received" +" Time: " + java.time.LocalDateTime.now() + "\n");
            writer.write( "Received"+" Amount: " + amountR + " ₹\n\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
