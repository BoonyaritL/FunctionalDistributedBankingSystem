package client;

import interfaces.BankInterface;
import server.Account;
import server.Statement;
import functional.Try;

import javax.swing.*;
import java.awt.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;

public class ATMGUI extends JFrame {

    private BankInterface bank;
    private long sessionID = -1;
    private Account currentAccount;

    // Login Components
    private JTextField ipField, portField, userField;
    private JPasswordField passField;

    // Dashboard Components
    private JLabel balanceLabel;
    private JLabel welcomeLabel;

    public ATMGUI() {
        setTitle("Distributed Banking System - ATM");
        setSize(400, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Start with Login Screen
        initLoginScreen();
    }

    private void initLoginScreen() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        JPanel panel = new JPanel(new GridLayout(5, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Server IP:"));
        ipField = new JTextField("localhost");
        panel.add(ipField);

        panel.add(new JLabel("Port:"));
        portField = new JTextField("7777");
        panel.add(portField);

        panel.add(new JLabel("Username:"));
        userField = new JTextField("user1");
        panel.add(userField);

        panel.add(new JLabel("Password:"));
        passField = new JPasswordField("pass1");
        panel.add(passField);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> login());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(loginButton);

        add(new JLabel("ATM Login", SwingConstants.CENTER), BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    private void login() {
        String ip = ipField.getText();
        String user = userField.getText();
        String pass = new String(passField.getPassword());
        
        Try.of(() -> Integer.parseInt(portField.getText()))
           .onFailure(e -> JOptionPane.showMessageDialog(this, "Invalid Port Number"))
           .map(port -> {
               Try.of(() -> {
                    Registry registry = LocateRegistry.getRegistry(ip, port);
                    bank = (BankInterface) registry.lookup("Bank");
                    sessionID = bank.login(user, pass);
                    currentAccount = bank.accountDetails(sessionID);
                    return true;
               })
               .onSuccess(s -> {
                    JOptionPane.showMessageDialog(this, "Login Successful!");
                    initDashboardScreen();
               })
               .onFailure(e -> JOptionPane.showMessageDialog(this, "Login Failed: " + e.getMessage()));
               return null;
           });
    }

    private void initDashboardScreen() {
        getContentPane().removeAll();
        setLayout(new BorderLayout());

        JPanel headerPanel = new JPanel(new GridLayout(3, 1));
        welcomeLabel = new JLabel("Welcome, " + currentAccount.getUserName(), SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        
        balanceLabel = new JLabel("Balance: " + currentAccount.getBalance(), SwingConstants.CENTER);
        balanceLabel.setFont(new Font("Arial", Font.PLAIN, 14));

        JLabel sessionLabel = new JLabel("Session ID: " + sessionID, SwingConstants.CENTER);

        headerPanel.add(welcomeLabel);
        headerPanel.add(balanceLabel);
        headerPanel.add(sessionLabel);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(headerPanel, BorderLayout.NORTH);

        JPanel actionPanel = new JPanel(new GridLayout(5, 1, 10, 10));
        actionPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JButton depositBtn = new JButton("Deposit");
        depositBtn.addActionListener(e -> performDeposit());

        JButton withdrawBtn = new JButton("Withdraw");
        withdrawBtn.addActionListener(e -> performWithdraw());

        JButton inquiryBtn = new JButton("Refresh Balance");
        inquiryBtn.addActionListener(e -> performInquiry());
        
        JButton statementBtn = new JButton("Statement (Last 30 Days)");
        statementBtn.addActionListener(e -> showStatement());

        actionPanel.add(depositBtn);
        actionPanel.add(withdrawBtn);
        actionPanel.add(inquiryBtn);
        actionPanel.add(statementBtn);

        add(actionPanel, BorderLayout.CENTER);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> logout());
        add(logoutBtn, BorderLayout.SOUTH);

        revalidate();
        repaint();
    }

    private void performDeposit() {
        Optional.ofNullable(JOptionPane.showInputDialog(this, "Enter amount to deposit:"))
                .filter(input -> !input.trim().isEmpty())
                .ifPresent(input -> {
                    Try.of(() -> Double.parseDouble(input))
                       .map(amount -> {
                           Try.of(() -> bank.deposit(currentAccount.getAccountNumber(), amount, sessionID))
                              .onSuccess(newBalance -> {
                                  updateAccountView(newBalance);
                                  JOptionPane.showMessageDialog(this, "Deposit Successful!\nNew Balance: " + newBalance);
                              })
                              .onFailure(e -> JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()));
                           return null;
                       })
                       .onFailure(e -> JOptionPane.showMessageDialog(this, "Invalid Amount"));
                });
    }

    private void performWithdraw() {
        Optional.ofNullable(JOptionPane.showInputDialog(this, "Enter amount to withdraw:"))
                .filter(input -> !input.trim().isEmpty())
                .ifPresent(input -> {
                    Try.of(() -> Double.parseDouble(input))
                       .map(amount -> {
                           Try.of(() -> bank.withdraw(currentAccount.getAccountNumber(), amount, sessionID))
                              .onSuccess(newBalance -> {
                                  updateAccountView(newBalance);
                                  JOptionPane.showMessageDialog(this, "Withdraw Successful!\nNew Balance: " + newBalance);
                              })
                              .onFailure(e -> JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()));
                           return null;
                       })
                       .onFailure(e -> JOptionPane.showMessageDialog(this, "Invalid Amount"));
                });
    }

    private void performInquiry() {
        Try.of(() -> bank.inquiry(currentAccount.getAccountNumber(), sessionID))
           .onSuccess(acc -> {
               currentAccount = acc;
               updateAccountView(currentAccount.getBalance());
               JOptionPane.showMessageDialog(this, "Balance Updated.");
           })
           .onFailure(e -> JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()));
    }
    
    private void showStatement() {
         Try.of(() -> {
             SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
             Date sdate = dateFormat.parse("01/01/2000"); 
             Date edate = new Date(); // Now
             return bank.getStatement(currentAccount.getAccountNumber(), sdate, edate, sessionID);
         })
         .onSuccess(s -> {
             StringBuilder sb = new StringBuilder();
             sb.append("Transactions for Account: ").append(currentAccount.getAccountNumber()).append("\n");
             sb.append("--------------------------------------------------\n");
             
             String transactions = s.getTransations().isEmpty() 
                     ? "No transactions found." 
                     : (String) ((List<?>)s.getTransations()).stream()
                         .map(Object::toString)
                         .reduce((t1, t2) -> t1 + "\n" + t2)
                         .orElse("");
             
             sb.append(transactions);
             
             JTextArea ta = new JTextArea(sb.toString(), 15, 40);
             ta.setEditable(false);
             JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Account Statement", JOptionPane.PLAIN_MESSAGE);
         })
         .onFailure(e -> JOptionPane.showMessageDialog(this, "Error getting statement: " + e.getMessage()));
    }

    private void updateAccountView(double balance) {
        currentAccount.setBalance(balance);
        balanceLabel.setText("Balance: " + balance);
    }

    private void logout() {
        sessionID = -1;
        currentAccount = null;
        initLoginScreen();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new ATMGUI().setVisible(true);
        });
    }
}
