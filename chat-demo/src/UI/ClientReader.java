package UI;

import javax.swing.*;
import java.awt.*;
import java.io.DataInputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class ClientReader extends Thread{
    private final Socket accept;
    private final ChatRoomFrame chatRoomFrame;
    DataInputStream dis;
    public ClientReader(Socket accept, ChatRoomFrame chatRoomFrame) {
        this.accept = accept;
        this.chatRoomFrame = chatRoomFrame;
    }

    @Override
    public void run() {
        //noinspection InfiniteLoopStatement
        while (true) {
            try {
                dis = new DataInputStream(accept.getInputStream());
                int type = dis.readInt();
                switch (type) {
                    case 1:
                        //登录消息，接收昵称，更新在线用户列表
                        updateClientOnlineUsersList();
                        break;
                    case 2:
                        //接收消息，显示到聊天区域
                        getMessageToWin();

                        break;
                }

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void getMessageToWin() {
        try {
            String message = dis.readUTF();
            chatRoomFrame.setMsgToWin(message);
        }catch (Exception e){
            throw new RuntimeException(e);
        }
    }

    private void updateClientOnlineUsersList() {
        try {
            List<String> onlineUsersNames = new ArrayList<>();
            //读取收到的在线用户人数
            int onlineUsersCount = dis.readInt();
            for (int i = 0; i < onlineUsersCount; i++){
                String nickname = dis.readUTF();
                onlineUsersNames.add(nickname);

            }
            //刷新在线用户列表
            chatRoomFrame.updateUserList(onlineUsersNames);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
