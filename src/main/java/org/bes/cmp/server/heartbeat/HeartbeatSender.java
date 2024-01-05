package org.bes.cmp.server.heartbeat;

import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class HeartbeatSender {

    private static final int PORT = 8080;
    private ScheduledExecutorService executorService;
    private long intervalMillis;

    public HeartbeatSender(long intervalMillis) {
        // 创建一个单线程的 ScheduledExecutorService
        this.executorService = Executors.newScheduledThreadPool(1);
        this.intervalMillis = intervalMillis;
    }

    public void start() {
        Runnable heartbeatTask = () -> {
            // 发送心跳的逻辑
            System.out.println("发送心跳");
        };

        // 每隔 intervalMillis 毫秒执行一次心跳任务
        executorService.scheduleAtFixedRate(heartbeatTask, 0, intervalMillis, TimeUnit.MILLISECONDS);
    }

    public void stop() {
        executorService.shutdown();
    }

    public void send() throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("服务器已启动，等待客户端连接...");

        while (true) {
            try {
                // 等待客户端连接
                Socket socket = serverSocket.accept();
                System.out.println("客户端已连接：" + socket.getInetAddress().getHostAddress());

                // 启动一个新线程来处理客户端连接
                new Thread(() -> {
                    try {
                        // 获取输入和输出流
                        DataOutputStream output = new DataOutputStream(socket.getOutputStream());

                        // 发送心跳包
                        while (true) {
                            String heartbeat = "Heartbeat";
                            output.writeUTF(heartbeat);
                            output.flush();

                            // 等待一段时间后再次发送心跳包
                            try {
                                TimeUnit.MILLISECONDS.sleep(1000);
                            } catch (InterruptedException e) {
                                e.printStackTrace();
                            }
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    } finally {
                        // 关闭连接
                        try {
                            socket.close();
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }

                    }
                }).start();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        // 示例：每隔 1000 毫秒发送一次心跳
        HeartbeatSender heartbeatSender = new HeartbeatSender(1000);
        heartbeatSender.start();

        try {
            // 让程序运行一段时间，以便观察心跳发送
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        heartbeatSender.stop();
    }
}
