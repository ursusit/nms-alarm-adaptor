package org.bes.cmp.server.heartbeat;

import org.bes.cmp.server.dto.MsgDataDTO;
import org.bes.cmp.server.enums.RequestTypeEnum;
import org.bes.cmp.server.exception.protocol.ProtocolException;
import org.bes.cmp.server.utils.MsgHandleUtil;

import java.io.BufferedInputStream;
import java.io.OutputStream;
import java.io.Serializable;
import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static org.bes.cmp.server.enums.ProtocolErrorEnum.MESSAGE_MISSING_MSG_TYPE;

public class Client {

    public static void main(String[] args) {
        String serverIp = "0.0.0.0";
        int port = 31232;
        Client client = new Client(serverIp, port);
        client.start();
    }

    private String serverIp;
    private int port;
    private Socket socket;
    private boolean running = false; //连接状态
    private int count = 0;

    private long lastSendTime; //最后一次发送数据的时间

    public Client(String serverIp, int port) {
        this.serverIp = serverIp;
        this.port = port;
    }

    public void start() {
        if (running) {
            return;
        }
        try {
            socket = new Socket(serverIp, port);
            System.out.println("本地端口：" + socket.getLocalPort());
            lastSendTime = System.currentTimeMillis();
            running = true;
            reqLoginAlarm();
            new Thread(new ReceiveWatchDog()).start();    //接受消息的线程，处理消息
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // NMS发给OMC的登录请求消息（下行）
    public void reqLoginAlarm() {
        String body = "reqLoginAlarm;user=nms_client1;key=qw#$@;type=msg";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REQ_LOGIN_ALARM.getCode(), body);
        Client.this.sendObject(bytes);
    }

    /*// NMS发给OMC的文件方式同步告警请求消息（下行）
    public void reqSyncAlarmFile(MsgDataDTO msgDataDTO) {
        String body = "reqId=" + reqId++ + ";startTime=2014-11-27 10:00:00;endTime=2024-11-27 10:30:00;syncSource =0";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REQ_SYNC_ALARM_MSG.getCode(), body);
        Client.this.sendObject(bytes);
    }*/

    public void stop() {
        if (running) running = false;
    }


    public void sendObject(byte[] obj) {
        OutputStream oos = null;
        try {
            if (!socket.isOutputShutdown()) {
                oos = socket.getOutputStream();
                oos.write(obj);
                //System.out.println("第" + count++ + "发送：\t" + new String(obj));
                oos.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    class clientHeartBeat implements Runnable {
        private byte[] bytes;

        public clientHeartBeat(byte[] bytes) {
            this.bytes = bytes;
        }

        long checkDelay = 60 * 1000;

        public void run() {
            while (running) {
                try {
                    Client.this.sendObject(bytes);
                    Thread.sleep(checkDelay);
                } catch (Exception e) {
                    e.printStackTrace();
                    Client.this.stop();
                }
            }
        }
    }

    class ReceiveWatchDog implements Runnable {
        public void run() {
            try {
                InputStream in = socket.getInputStream();
                while (running) {
                    if (in.available() > 0) {
                        BufferedInputStream inputStream = new BufferedInputStream(in);
                        byte[] msgData = new byte[inputStream.available()];
                        inputStream.read(msgData);
                        parseMsgAndInvokeApi(msgData);
                    } else {
                        //Thread.sleep(10);
                    }
                    checkAndSendBeat();
                }
            } catch (Exception e) {
                e.printStackTrace();
                Client.this.stop();
            }
        }

    }


    public void parseMsgAndInvokeApi(byte[] msgData) throws IOException, InterruptedException {
        List<MsgDataDTO> result = MsgHandleUtil.parseMessage(msgData);
        for (MsgDataDTO msgDataDTO : result) {
            if (Objects.isNull(msgDataDTO) || Objects.isNull(msgDataDTO.getMsgType())) {
                throw new ProtocolException(MESSAGE_MISSING_MSG_TYPE);
            }
            handleMsg(msgDataDTO);
        }
    }


    public class KeepAlive implements Serializable {

        private static final long serialVersionUID = -2813120366138988480L;

        @Override
        public String toString() {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS").format(new Date()) + "\t维持连接包";
        }

    }


    private void handleMsg(MsgDataDTO msgDataDTO) throws IOException, InterruptedException {
        if (RequestTypeEnum.ACK_LOGIN_ALARM.getCode() == msgDataDTO.getMsgType()) { // 登录的回复
            // 如果登录失败就退出线程了
            if (msgDataDTO.getMsgBody().contains("fail")) {
                System.out.println("登录失败！失败信息为：" + msgDataDTO.getMsgBody());
                running = false;
                return;
            }
            System.out.println("登录成功！");
            reqSyncAlarmFile();
        } else if (RequestTypeEnum.REAL_TIME_ALARM.getCode() == msgDataDTO.getMsgType()) { // 实时告警
            System.out.println("实时告警消息为：" + msgDataDTO.getMsgBody());
            lastSendTime = new Date().getTime();
            // 发现告警序号不连续，发送消息同步请求
            reqSyncAlarmMsg();
        } else if (RequestTypeEnum.ACK_SYNC_ALARM_MSG.getCode() == msgDataDTO.getMsgType()) {
            System.out.println("消息同步响应：" + msgDataDTO.getMsgBody());
        } else if (RequestTypeEnum.ACK_HEART_BEAT.getCode() == msgDataDTO.getMsgType()) {
            lastSendTime = new Date().getTime();
            System.out.println("心跳响应：" + msgDataDTO.getMsgBody());
        } else if (RequestTypeEnum.ACK_SYNC_ALARM_FILE.getCode() == msgDataDTO.getMsgType()) {
            System.out.println("响应文件同步请求：" + msgDataDTO.getMsgBody());
        } else if (RequestTypeEnum.ACK_SYNC_ALARM_FILE_RESULT.getCode() == msgDataDTO.getMsgType()) {
            System.out.println("响应文件同步请求结果：" + msgDataDTO.getMsgBody());
        }
    }

    private void reqHeartBeat() throws IOException {
        String body = "reqHeartBeat;reqId=33";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REQ_HEART_BEAT.getCode(), body);
        sendObject(bytes);
    }

    private void reqSyncAlarmMsg() throws IOException {
        String body = "reqSyncAlarmMsg;reqId=33;alarmSeq=3";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REQ_SYNC_ALARM_MSG.getCode(), body);
        sendObject(bytes);
    }


    private void reqSyncAlarmFile() throws IOException {
        String body = "reqSyncAlarmFile;reqId=33;startTime=2014-11-27 10:00:00;endTime=2014-11-27 10:30:00;syncSource=0";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.REQ_SYNC_ALARM_FILE.getCode(), body);
        sendObject(bytes);
    }

    private void closeConnAlarm() throws IOException {
        String body = "closeConnAlarm";
        byte[] bytes = MsgHandleUtil.buildMsg(RequestTypeEnum.CLOSE_CONN_ALARM.getCode(), body);
        sendObject(bytes);
    }


    private void checkAndSendBeat() throws IOException, InterruptedException {
        if (System.currentTimeMillis() - lastSendTime > 10000) {
            reqHeartBeat();
            Thread.sleep(30000);
        }

        //closeConnAlarm();
    }

}