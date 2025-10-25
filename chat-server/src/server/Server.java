package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

public class Server {
    /*定义一个Map集合容器，保存所有在线用户，
     *键：Socket对象，值：用户名名称
     */
    public static final Map<Socket, String> onlineUsers = new HashMap<>();
    public static void main(String[] args) {
        System.out.println("服务端启动...");

        try {
            //1.创建服务端Socket对象,注册端口
            ServerSocket serverSocket = new ServerSocket(Integer.parseInt(Constant.SERVER_Port));
            //2. 监听客户端连接,返回Socket对象
            while (true) {
                Socket socket = serverSocket.accept();
                new ServerWaiter(socket).start();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
