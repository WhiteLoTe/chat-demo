package UI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.DataOutputStream;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ChatRoomFrame extends JFrame {
    private List<String> onlineUsers; // 在线用户列表
//    private String nickname;
    private Socket socket;

    // 界面组件
    private JTextArea chatArea; // 聊天消息显示区
    private JTextField inputField; // 消息输入框
    private JButton sendButton; // 发送按钮
    private JList<String> userList; // 在线用户列表
    private DefaultListModel<String> userListModel; // 用户列表数据模型

    public ChatRoomFrame() {
        initUI();
    }
    public ChatRoomFrame(String nickname, Socket socket) {
        this();
        this.setTitle("聊天室 - 当前用户：" + nickname);
        this.socket = socket;
//        this.onlineUsers = new ArrayList<>();

        new ClientReader(socket, this).start();
    }


    // 初始化界面
    private void initUI() {
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        // 主面板：左侧聊天区，右侧用户列表（比例 3:1）
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setDividerLocation(650); // 分割线位置
        mainSplit.setDividerSize(5);
        mainSplit.setOneTouchExpandable(true);

        // 左侧：聊天区域
        JPanel chatPanel = new JPanel(new BorderLayout());
        
        // 聊天消息显示区
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        chatArea.setLineWrap(true); // 自动换行
        chatArea.setWrapStyleWord(true); // 按单词换行
        JScrollPane chatScroll = new JScrollPane(chatArea);
        chatScroll.setBorder(BorderFactory.createTitledBorder("聊天消息"));
        chatPanel.add(chatScroll, BorderLayout.CENTER);

        // 底部输入区域
        JPanel inputPanel = new JPanel(new BorderLayout(10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        inputField = new JTextField();
        inputField.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        inputField.setPreferredSize(new Dimension(0, 40));
        inputField.setBorder(BorderFactory.createCompoundBorder(
                inputField.getBorder(),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        
        sendButton = new JButton("发送");
        sendButton.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        sendButton.setPreferredSize(new Dimension(80, 40));
        sendButton.setBackground(new Color(60, 179, 113));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        chatPanel.add(inputPanel, BorderLayout.SOUTH);

        // 右侧：在线用户列表
        JPanel userPanel = new JPanel(new BorderLayout());
        userListModel = new DefaultListModel<>();
        // 添加在线用户到列表
//        for (String user : onlineUsers) {
//            userListModel.addElement(user);
//        }
        userList = new JList<>(userListModel);
        userList.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        userList.setFixedCellHeight(30); // 每行高度
        userList.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        JScrollPane userScroll = new JScrollPane(userList);
//        userScroll.setBorder(BorderFactory.createTitledBorder("在线用户（" + onlineUsers.size() + "人）"));
        userPanel.add(userScroll, BorderLayout.CENTER);

        // 组装主界面
        mainSplit.setLeftComponent(chatPanel);
        mainSplit.setRightComponent(userPanel);
        getContentPane().add(mainSplit);

        // 绑定发送按钮事件
        sendButton.addActionListener(this::sendMessage);{

        };

        // 回车键发送消息
        inputField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER && !e.isShiftDown()) {
                    sendMessage(null);
                    e.consume(); // 阻止换行
                }
            }
        });

        // 初始欢迎消息
        chatArea.append("欢迎进入聊天室！\n");
    }

    public void updateUserList(List<String> onlineUsers) {
        this.onlineUsers = onlineUsers;
        userListModel.clear();
        for (String user : onlineUsers) {
            userListModel.addElement(user);
        }
    }
    // 模拟发送消息（无网络通信，仅本地显示）
    private void sendMessage(ActionEvent e) {
        String content = inputField.getText().trim();
        if (content.isEmpty()) {
            return;
        }
        // 发送消息
        sendMsgToServer(content);
        // 滚动到最新消息
        chatArea.setCaretPosition(chatArea.getDocument().getLength());

        // 清空输入框
        inputField.setText("");
    }

    private void sendMsgToServer(String content) {
        try {
            DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
            dos.writeInt(2);
            dos.writeUTF(content);
            dos.flush();
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    public static void main(String[] args) {
        // 从登录界面获取的昵称（这里模拟）
        String nickname = "测试用户";
        SwingUtilities.invokeLater(() -> new ChatRoomFrame(nickname,  null).setVisible(true));
    }

    public void setMsgToWin(String message) {
        chatArea.append(message);
    }
}