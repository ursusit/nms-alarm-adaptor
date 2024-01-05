package org.bes.cmp.server.utils;

import com.jcraft.jsch.ChannelSftp;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Jsch会话池
 */
public enum ChannelSftpPool {

    INSTANCE;

    /**
     * SSH会话池，key：user@host:port，value：ChannelSftp对象
     */
    private Map<String, ChannelSftp> cache = new ConcurrentHashMap<>();

    /**
     * 获得一个SSH跳板机会话，重用已经使用的会话
     *
     * @param sshHost 跳板机主机
     * @param sshPort 跳板机端口
     * @param sshUser 跳板机用户名
     * @param sshPass 跳板机密码
     * @return SSH会话
     */
    public ChannelSftp getChannelSftp(String sshHost, int sshPort, String sshUser, String sshPass) {
        final String key = String.format("%s@%s:%s", sshUser, sshHost, sshPort);
        ChannelSftp channelSftp = this.cache.get(key);
        if (null == channelSftp || !channelSftp.isConnected()) {
            try {
                channelSftp = SftpUtil.openSftpChannel(sshHost, sshPort, sshUser, sshPass);
                if (null != channelSftp && channelSftp.isConnected()) {
                    this.cache.put(key, channelSftp);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return channelSftp;
    }


    /**
     * 关闭SSH连接会话
     * <p>
     * 主机，格式为user@host:port
     */
    public void close(String sshHost, int sshPort, String sshUser) {
        final String key = String.format("%s@%s:%s", sshUser, sshHost, sshPort);
        ChannelSftp channelSftp = this.cache.get(key);
        try {
            SftpUtil.closeSession(channelSftp);
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.cache.remove(key);
    }


    /**
     * 移除指定channelSftp
     *
     * @param channelSftp channelSftp会话
     */
    public void remove(ChannelSftp channelSftp) {
        for (Map.Entry<String, ChannelSftp> entry : this.cache.entrySet()) {
            String k = entry.getKey();
            ChannelSftp v = entry.getValue();
            if (channelSftp.equals(v)) {
                this.cache.remove(k);
                break;
            }
        }
    }

    /**
     * 关闭所有SSH连接会话
     */
    public void closeAll() {
        this.cache.forEach((k, v) -> {
            try {
                SftpUtil.closeSession(v);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        this.cache.clear();
    }

}
