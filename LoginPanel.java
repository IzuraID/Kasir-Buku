import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    private KasirGramedia mainFrame;

    public LoginPanel(KasirGramedia mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout());
        
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Login Sistem"));

        JTextField txtUser = new JTextField(15);
        JPasswordField txtPass = new JPasswordField(15);
        JButton btnLogin = new JButton("Login");

        form.add(new JLabel("Username:"));
        form.add(txtUser);
        form.add(new JLabel("Password:"));
        form.add(txtPass);
        form.add(new JLabel(""));
        form.add(btnLogin);

        btnLogin.addActionListener(e -> {
            String u = txtUser.getText();
            String p = new String(txtPass.getPassword());
            boolean found = false;
            for(User user : Database.listUser) {
                if(user.username.equals(u) && user.password.equals(p)) {
                    Database.currentUser = user;
                    Database.catatLogin(user);
                    found = true;
                    txtUser.setText("");
                    txtPass.setText("");
                    mainFrame.onLoginSuccess();
                    break;
                }
            }
            if(!found) JOptionPane.showMessageDialog(this, "Username atau Password salah!");
        });

        add(form);
    }
}
