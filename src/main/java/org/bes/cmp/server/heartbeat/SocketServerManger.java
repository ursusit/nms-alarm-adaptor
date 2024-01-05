package org.bes.cmp.server.heartbeat;

import org.bes.cmp.server.utils.SpringContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class SocketServerManger {

    private static final Logger logger = LoggerFactory.getLogger(SocketServerManger.class);

    private static final int PORT = 9090;
    private ScheduledExecutorService executorService;
    private long intervalMillis;
    private volatile boolean running = false;

    private ScheduledExecutorService socketExecutor = Executors.newScheduledThreadPool((Runtime.getRuntime().availableProcessors()) / 2 > 0 ? (Runtime.getRuntime().availableProcessors()) / 2 : 1);

    public SocketServerManger(long intervalMillis) {
        // 创建一个单线程的 ScheduledExecutorService
        this.executorService = Executors.newScheduledThreadPool(1);
        this.intervalMillis = intervalMillis;
    }

    public void start() {
       /* Runnable heartbeatTask = () -> {
            // 发送心跳的逻辑
            if (running) {
                return;
            }
            running = true;
            connWatch();
        };*/

        // 每隔 intervalMillis 毫秒执行一次心跳任务
        //executorService.scheduleAtFixedRate(heartbeatTask, 0, intervalMillis, TimeUnit.MILLISECONDS);
        running = true;
        connWatch();

    }

    public void connWatch() {
        ServerSocket serverSocket = null;
        if (serverSocket == null || serverSocket.isClosed()) {
            try {
                serverSocket = new ServerSocket();
                serverSocket.setReuseAddress(true);
                serverSocket.bind(new InetSocketAddress("", 31233));
                logger.info("#####################服务器已启动，等待客户端连接#########################");
            } catch (IOException e) {
                running = false;
                e.printStackTrace();
            }
            while (running) {
                try {
                    // 等待客户端连接
                    Socket socket = serverSocket.accept();
                    //SendMessageUtil.clients.put(socket.getInetAddress().getHostAddress(), socket);
                    logger.info("客户端已连接：" + socket.getInetAddress().getHostAddress());
                    // 启动一个新线程来处理客户端连接
                    SocketAction action = new SocketAction(socket);
                    socketExecutor.execute(action);
                } catch (IOException e) {
                    logger.error("服务器异常：{}", e.getMessage(), e);
                    e.printStackTrace();
                }
            }
        }
    }

    public void stop() {
        running = false;
        executorService.shutdown();
    }


    public static void main(String[] args) {

        // 示例：每隔 1000 毫秒发送一次心跳
        SocketServerManger socketServerManger = new SocketServerManger(2000);
        socketServerManger.start();

        try {
            // 让程序运行一段时间，以便观察心跳发送
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }


}
