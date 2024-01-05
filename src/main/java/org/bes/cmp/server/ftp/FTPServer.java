package org.bes.cmp.server.ftp;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

public class FTPServer {
    public static void main(String[] args) {
        try {
            // 创建一个 ServerSocket 对象，监听端口 21
            ServerSocket serverSocket = new ServerSocket(21);

            System.out.println("FTP 服务器已启动，正在监听端口 21...");

            // 等待客户端连接
            Socket socket = serverSocket.accept();

            System.out.println("已连接到客户端：" + socket.getInetAddress().getHostAddress());

            // 获取输入流和输出流
            InputStream inputStream = socket.getInputStream();
            OutputStream outputStream = socket.getOutputStream();

            // 与客户端进行命令交互
            while (true) {
                String command = readCommand(inputStream);
                if (command.equals("QUIT")) {
                    break;
                }

                String response;
                if (command.startsWith("GET")) {
                    String fileName = command.substring(4);
                    File file = new File(fileName);
                    if (file.exists()) {
                        // 打开文件并读取内容
                        FileInputStream fileInputStream = new FileInputStream(file);
                        byte[] fileContent = new byte[(int) fileInputStream.available()];
                        fileInputStream.read(fileContent);

                        // 将文件内容发送给客户端
                        response = "200 File exists and ready for download.";
                        outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                        outputStream.write(fileContent);
                        outputStream.flush();
                    } else {
                        response = "404 File not found.";
                    }
                } else {
                    response = "500 Invalid command.";
                }

                // 将响应发送给客户端
                outputStream.write(response.getBytes(StandardCharsets.UTF_8));
                outputStream.flush();
            }

            // 关闭连接
            socket.close();
            serverSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String readCommand(InputStream inputStream) throws IOException {
        StringBuilder command = new StringBuilder();
        int b;
        while ((b = inputStream.read()) != -1) {
            command.append((char) b);
        }
        return command.toString().trim();
    }
}
