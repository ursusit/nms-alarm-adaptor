import socket
import handler
import time


# 客户端代码
class SocketClient:
    def __init__(self, server_ip, server_port):
        self.server_ip = server_ip
        self.server_port = server_port
        # 创建一个 TCP socket
        self.socket = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
        # 连接到服务器
        self.socket.connect((self.server_ip, self.server_port))

    def send_message(self, message):
        self.socket.send(message)

    def close(self):
        self.socket.close()


if __name__ == "__main__":
    # 启动客户端
    client = SocketClient("localhost", 8686)

    # 发送消息
    client.send_message(handler.login_message())

    # 接收服务器的响应数据
    response = client.recv(1024).decode('utf-8')

    # for i in range(10):
    #     client1.send_message(handler.alarm_message())
    #     # 等待一段时间后关闭客户端
    #     time.sleep(5)

    client.close()
