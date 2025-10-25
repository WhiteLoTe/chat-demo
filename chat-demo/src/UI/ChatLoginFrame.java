package UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.Socket;

public class ChatLoginFrame extends JFrame {
    private final JTextField nicknameField;
    private final JButton loginButton;
    private Socket socket;

    public ChatLoginFrame() {
        super("聊天室登录");
        setSize(450, 350); // 适当增大窗口
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // 居中
        setResizable(false);

        // 使用垂直箱式布局，更灵活控制组件间距
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(50, 30, 50, 30)); // 外间距

        // 标题
        JLabel titleLabel = new JLabel("聊天室登录");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 26));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // 水平居中
        mainPanel.add(titleLabel);

        // 标题下方的空白间距（关键：增加标题与输入框的距离）
        mainPanel.add(Box.createVerticalStrut(40));

        // 输入框区域
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel nicknameLabel = new JLabel("请输入昵称：");
        nicknameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));

        // 输入框设置足够大的尺寸
        nicknameField = new JTextField(18);
        nicknameField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        nicknameField.setPreferredSize(new Dimension(220, 40)); // 高度40确保足够点击区域
        nicknameField.setMinimumSize(new Dimension(220, 40));

        inputPanel.add(nicknameLabel);
        inputPanel.add(nicknameField);
        inputPanel.setAlignmentX(Component.CENTER_ALIGNMENT); // 输入区水平居中
        mainPanel.add(inputPanel);

        // 输入框与按钮的空白间距（关键：增加输入框下方的距离）
        mainPanel.add(Box.createVerticalStrut(30));

        // 登录按钮
        loginButton = new JButton("登录");
        loginButton.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        loginButton.setPreferredSize(new Dimension(180, 45));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        // 按钮样式优化
        loginButton.setBackground(new Color(60, 179, 113));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        mainPanel.add(loginButton);

        // 添加登录事件
        loginButton.addActionListener((ActionEvent e) -> {
            String nickname = nicknameField.getText().trim();
            if (nickname.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入昵称", "提示", JOptionPane.WARNING_MESSAGE);
            } else {
                try {
                    login(nickname);
                    dispose(); // 关闭登录窗口
                    JOptionPane.showMessageDialog(this, "欢迎 " + nickname + " 进入聊天室！", "成功", JOptionPane.INFORMATION_MESSAGE);
                    SwingUtilities.invokeLater(() -> new ChatRoomFrame(nickname, socket).setVisible(true));
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "服务器连接失败", "错误", JOptionPane.ERROR_MESSAGE);
                    throw new RuntimeException(ex);
                }
            }
        });

        // 支持回车键登录
        nicknameField.addActionListener(e -> loginButton.doClick());

        add(mainPanel);
    }

    private void login(String nickname) throws IOException {

        socket = new Socket("127.0.0.1", Integer.parseInt(Constant.SERVER_Port));
        DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
        dos.writeInt(1);
        dos.writeUTF(nickname);
        dos.flush();


    }

    public static void main(String[] args) {
        // 确保在EDT线程中运行
        SwingUtilities.invokeLater(() -> {
            new ChatLoginFrame().setVisible(true);
        });
    }
}