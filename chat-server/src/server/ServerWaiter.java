package server;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;

public class ServerWaiter extends Thread{
    private final Socket accept;
    public ServerWaiter(Socket accept) {
        this.accept = accept;
    }

    @Override
    public void run() {
        //noinspection InfiniteLoopStatement
        while (true) {
            try {
                DataInputStream dataOutputStream = new DataInputStream(accept.getInputStream());
                int type = dataOutputStream.readInt();
                switch (type) {
                    case 1:
                        //登录消息，接收昵称，更新在线用户列表
                        String nickname = dataOutputStream.readUTF();
                        Server.onlineUsers.put(accept, nickname);
                        updateClientOnlineUsersList();
                        System.out.println(nickname + "已上线");
                        break;
                    case 2:
                        //群聊信息，接收消息内容，发送给所有在线用户
                        String msg = dataOutputStream.readUTF();
                        String name = Server.onlineUsers.get(accept);
                        LocalDateTime now = LocalDateTime.now();
                        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss EEE");
                        String nowTime = formatter.format(now);

                        StringBuilder message = new StringBuilder();
                        String Msg = message.append(name).append(" ").append(nowTime).append("\r\n")
                                .append(msg).append("\r\n").toString();
                        for (Socket socket : Server.onlineUsers.keySet()) {
                            try {
                                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                                //告诉客户端，更新消息（发送识别码2）
                                dos.writeInt(2);
                                //发送消息
                                dos.writeUTF(Msg);
                                dos.flush();
                            } catch (IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                        break;
                }

            } catch (IOException e) {
                //处理下线
                Server.onlineUsers.remove(accept);
                System.out.println(accept.getInetAddress().getHostAddress() + "已下线");
                updateClientOnlineUsersList();
                break;
            }
        }
    }

    private void updateClientOnlineUsersList() {
        //1 获取在线用户列表
        Collection<String> onlineUsers = Server.onlineUsers.values();
        //2 推送到所有在线用户
        for (Socket socket : Server.onlineUsers.keySet()) {
            try {
                DataOutputStream dataOutputStream = new DataOutputStream(socket.getOutputStream());
                //告诉客户端，更新在线用户列表（发送识别码1）
                dataOutputStream.writeInt(1);
                //发送在线用户列表长度
                dataOutputStream.writeInt(onlineUsers.size());
                for (String nickname : onlineUsers){
                    dataOutputStream.writeUTF(nickname);
                }
                dataOutputStream.flush();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
