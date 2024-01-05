package org.bes.cmp.server.utils;

import com.jcraft.jsch.Channel;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSch;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;
import org.springframework.util.Assert;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/**
 * sftp工具类，包含以下功能：
 * 获取sftp链接
 * 关闭sftp链接
 * 下载文件
 * 上传文件
 * 删除文件
 * 查找文件
 * 更多功能自行拓展
 */
public class SftpUtil {

    public static void main(String[] args) {
        try {
            ChannelSftp root = getChannelSftp("192.168.1.100", 22, "sftpuser", "123456");
            upload(root,"H:\\CODEALL\\gitee\\nms-alarm-adaptor\\pom.xml","/root/pom.xml");
            download(root,"/root/pom.xml","H:\\pom.xml");
            deleteFile(root, "/root/pom.xml");
            ChannelSftp root1 = getChannelSftp("192.168.223.129", 22, "root", "123456");
            boolean equals = root1.equals(root);
            closeSession(root);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获得一个SSH跳板机会话，重用已经使用的会话
     *
     * @param sshHost 跳板机主机
     * @param sshPort 跳板机端口
     * @param sshUser 跳板机用户名
     * @param sshPass 跳板机密码
     * @return SSH会话
     */
    public static ChannelSftp getChannelSftp(String sshHost, int sshPort, String sshUser, String sshPass) {
        return ChannelSftpPool.INSTANCE.getChannelSftp(sshHost, sshPort, sshUser, sshPass);
    }

    /**
     * 获取一个sftp链接
     *
     * @param host     sftp服务器ip
     * @param port     端口
     * @param username 用户名
     * @param password 密码
     * @return 返回ChannelSftp
     * @throws Exception 获取通道时的异常
     */
    public static ChannelSftp openSftpChannel(String host, Integer port, String username, String password) throws Exception {
        Assert.hasLength(host, "SSH Host must be not empty!");
        Assert.isTrue(port > 0, "SSH port must be > 0");
        Session session;
        Channel channel = null;
        JSch jSch = new JSch();
        try {
            session = jSch.getSession(username, host, port);
            session.setPassword(password);

            // 配置链接的属性
            Properties properties = new Properties();
            properties.setProperty("StrictHostKeyChecking", "no");
            session.setConfig(properties);

            // 进行sftp链接
            session.connect();

            // 获取通信通道
            channel = session.openChannel("sftp");
            channel.connect();
        } catch (JSchException e) {
            e.printStackTrace();
            throw e;
        }
        return (ChannelSftp) channel;
    }

    /**
     * 上传文件
     *
     * @param channelSftp sftp通道
     * @param localFile   本地文件
     * @param remoteFile  远程文件
     */
    public static void upload(ChannelSftp channelSftp, String localFile, String remoteFile) {
        InputStream inputStream = null;
        try {
            inputStream = new FileInputStream(localFile);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        try {
            channelSftp.put(inputStream, remoteFile);
        } catch (SftpException e) {
            e.printStackTrace();
        }
    }

    /**
     * 从sftp服务器上下载文件
     *
     * @param channelSftp sftp通道
     * @param remoteFile  远程文件
     * @param localFile   本地文件
     */
    public static void download(ChannelSftp channelSftp, String remoteFile, String localFile) {
        OutputStream outputStream = null;
        try {
            outputStream = new FileOutputStream(localFile);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        }

        try {
            channelSftp.get(remoteFile, outputStream);
        } catch (SftpException e) {
            e.printStackTrace();
        }
    }

    /**
     * 删除文件
     *
     * @param channelSftp sftp通道
     * @param remoteFile  远程文件
     */
    public static void deleteFile(ChannelSftp channelSftp, String remoteFile) throws Exception {
        try {
            channelSftp.rm(remoteFile);
        } catch (SftpException e) {
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * 关闭sftp链接
     *
     * @param channelSftp sftp通道
     * @throws Exception 关闭session的异常
     */
    public static void closeSession(ChannelSftp channelSftp) throws Exception {
        if (channelSftp == null) {
            return;
        }
        Session session = null;
        try {
            session = channelSftp.getSession();
        } catch (JSchException e) {
            e.printStackTrace();
            throw e;
        } finally {
            if (session != null && session.isConnected()) {
                session.disconnect();
            }
        }
        ChannelSftpPool.INSTANCE.remove(channelSftp);
    }

    /**
     * 关闭SSH连接会话
     *
     *  key 主机，格式为user@host:port
     */
    public static void close(String sshHost, int sshPort, String sshUser) {
        ChannelSftpPool.INSTANCE.close(sshHost, sshPort, sshUser);
    }

    /**
     * 关闭所有SSH连接会话
     */
    public static void closeAll() {
        ChannelSftpPool.INSTANCE.closeAll();
    }
}
