package org.bes.cmp.server.heartbeat;

import com.alibaba.fastjson.util.IOUtils;
import org.bes.cmp.server.apis.AlarmApiAdaptor;
import org.bes.cmp.server.utils.SpringContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.lang.reflect.InvocationTargetException;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class SocketAction implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(SocketAction.class);

    private Map<Long, Socket> clientMap = new ConcurrentHashMap<>();

    public static final long WAIT_TIME = 100;
    //心跳超时时间
    private static final int TIMEOUT = 20 * 1000;
    private Socket m_socket;
    //接收到数据的最新时间
    private long m_lastReceiveTime = System.currentTimeMillis();
    //该线程是否正在运行
    private boolean m_isRuning = false;

    public SocketAction(Socket socket) {
        this.m_socket = socket;
    }

    int i = 1;

    @Override
    public void run() {
        if (m_isRuning) {
            logger.info(">>>线程" + Thread.currentThread().getName() + "启动失败,该线程正在执行");
            return;
        }
        m_isRuning = true;
        m_lastReceiveTime = System.currentTimeMillis();
        BufferedInputStream inputStream = null;
        BufferedOutputStream outputStream = null;
        try {
            clientMap.put(Thread.currentThread().getId(), m_socket);
            inputStream = new BufferedInputStream(m_socket.getInputStream());
            outputStream = new BufferedOutputStream(m_socket.getOutputStream());
            while (m_isRuning) {
                if (inputStream.available() > 0) {
                    byte[] bytes = new byte[inputStream.available()];
                    inputStream.read(bytes);
                    logger.info("接收到客户端数据： " + new String(bytes));
                    try {
                       /* AlarmApiAdaptor alarmApiAdaptor = SpringContextHolder.getBean(AlarmApiAdaptor.class);
                        alarmApiAdaptor.parseMsgAndInvokeApi(bytes);*/
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } else {
                    TimeUnit.MILLISECONDS.sleep(100);
                }
            }
        } catch (Exception e) {
            logger.info("处理客户端信息异常 {}", e.getMessage(), e);
        }
        //关闭资源
        finally {
            logger.info(">>>线程" + Thread.currentThread().getName() + "的连接已断开\n");
            IOUtils.close(inputStream);
            IOUtils.close(outputStream);
            IOUtils.close(m_socket);
            m_isRuning = false;
            overThis();
            clientMap.remove(Thread.currentThread().getId());
        }
    }

    private void overThis() {
        if (m_isRuning) {
            m_isRuning = false;
        }
        if (m_socket != null) {
            IOUtils.close(m_socket);
        }
        logger.info("关闭：" + m_socket.getRemoteSocketAddress());
    }

}