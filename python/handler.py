import json
import struct
import time
import operator

def pack_alarm_message(start_flag, message_type, timestamp, message_body):
    # 将 JSON 消息体转换为字节流
    message_body_bytes = json.dumps(message_body)

    # 构造消息头
    message_header = struct.pack('HBIH', start_flag, message_type, timestamp, len(message_body_bytes))

    # 将消息头和消息体拼接成一个字节流
    message_header += message_body_bytes.encode('utf-8')

    return message_header


def unpack_message(message):
    # 解析消息
    start_flag, message_type, timestamp, message_length = struct.unpack('HBIH', message[:10])

    if start_flag != 0xFFFF:
        return {
            'code': 100,
            'message': '解析失败：开始标志不正确'
        }
    if message_type > 255:
        return {
            'code': 100,
            'message': '解析失败：消息类型超出范围'
        }
    if message_length > 65535:
        return {
            'code': 100,
            'message': '解析失败：消息体长度超出范围'
        }
    if len(message) < 10 + message_length:
        return {
            'code': 100,
            'message': '解析失败：消息体长度不正确'
        }
    else:

        # 解析消息体数据
        message_body = message[10:10 + message_length].decode('utf-8')
        print("message: %s" % {
            'start_flag': start_flag,
            'message_type': message_type,
            'timestamp': timestamp,
            'message_length': message_length,
            'message_body': message_body
        })
        return {
            'code': 100,
            'message': {
                'start_flag': start_flag,
                'message_type': message_type,
                'timestamp': timestamp,
                'message_length': message_length,
                'message_body': message_body
            }
        }

    if message_type == 0 and operator.contains(message_body, 'realTimeAlarm'):
        print()
    elif message_type == 1 and operator.contains(message_body, 'reqLoginAlarm'):
        parse_login_message(message_body)
    elif message_type == 2 and operator.contains(message_body, 'ackLoginAlarm'):
        print()
    elif message_type == 3 and operator.contains(message_body, 'reqSyncAlarmMsg'):
        parse_sync_alarm_message(message_body)
    elif message_type == 4 and operator.contains(message_body, 'ackSyncAlarmMsg'):
        print()
    elif message_type == 5 and operator.contains(message_body, 'reqSyncAlarmFile'):
        parse_sync_file_message(message_body)
    elif message_type == 6 and operator.contains(message_body, 'ackSyncAlarmFile'):
        print()
    elif message_type == 7 and operator.contains(message_body, 'ackSyncAlarmFileResult'):
        print()
    elif message_type == 8 and operator.contains(message_body, 'reqHeartBeat'):
        parse_heartbeat_message(message_body)
    elif message_type == 9 and operator.contains(message_body, 'ackHeartBeat'):
        print()
    elif message_type == 10 and operator.contains(message_body, 'closeConnAlarm'):
        print()
    else:
        print("There is no such message type %s" % message_type)

    return {
        'start_flag': start_flag,
        'message_type': message_type,
        'timestamp': timestamp,
        'message_length': message_length,
        'message_body': message_body
    }


def parse_login_message(message):
    # 使用分号和等号进行分割字符串
    msg_type, user, key, type = message.split(';', 3)

    # 使用冒号进行分割获取 user、key 和 type 的值
    user_value, key_value, type_value = user.split('='), key.split('='), type.split('=')
    return {
        'msg_type': msg_type,
        'user': user_value[1],
        'key': key_value[1],
        'type': type_value[1]
    }


def parse_sync_alarm_message(message):
    # 使用分号和等号进行分割字符串
    msg_type, req_id, alarm_seq = message.split(';', 2)

    # 使用冒号进行分割获取 req_id和alarm_seq的值
    req_id_value, alarm_seq_value = req_id.split('='), alarm_seq.split('=')
    return {
        'msg_type': msg_type,
        'req_id': req_id_value[1],
        'alarm_seq': alarm_seq_value[1]
    }


def parse_sync_file_message(message):
    # 使用分号和等号进行分割字符串
    msg_type, req_id, start_time, end_time, sync_source = message.split(';', 4)

    # 使用冒号进行分割获取 req_id和alarm_seq的值
    req_id_value, start_time_value, end_time_value, sync_source_value = req_id.split('='), start_time.split('='), end_time.split('='), sync_source.split('=')
    return {
        'msg_type': msg_type,
        'req_id': req_id_value[1],
        'start_time': start_time_value[1],
        'end_time': end_time_value[1],
        'sync_source': sync_source_value[1]
    }


def parse_heartbeat_message(message):
    # 使用分号和等号进行分割字符串
    msg_type, req_id = message.split(';', 1)

    # 使用冒号进行分割获取 req_id和alarm_seq的值
    req_id_value = req_id.split('=')
    return {
        'msg_type': msg_type,
        'req_id': req_id_value[1]
    }


def unpack_alarm_message(message):
    # 解析消息
    start_flag, message_type, timestamp, message_length = struct.unpack('HBIH', message[:10])

    if start_flag != 0xFFFF:
        return "解析失败：开始标志不正确"
    if message_type > 255:
        return "解析失败：消息类型超出范围"
    if message_length > 65535:
        return "解析失败：消息体长度超出范围"
    if len(message) < 10 + message_length:
        return "解析失败：消息体长度不正确"
    # 解析 JSON 格式的消息体数据
    message_body = message[10:10 + message_length]

    try:
        message_body = json.loads(message_body.decode('utf-8'))
    except ValueError as e:
        return "解析失败：消息体数据不是有效的 JSON 格式"
    return {
        'start_flag': start_flag,
        'message_type': message_type,
        'timestamp': timestamp,
        'message_length': message_length,
        'message_body': message_body
    }


def bytes_to_json(data, length):
    # 从字节流中截取后 length 个字节
    message = data[-length:]

    # 将message转换为 JSON
    json_data = json.loads(message.decode('utf-8'))
    return json_data


def login_message():
    start_flag = 0xFFFF
    message_type = 0
    timestamp = int(time.time())
    message_body = 'reqLoginAlarm;user=yiy;key=qw#$@;type=msg'


def alarm_message():
    # 示例调用
    start_flag = 0xFFFF
    message_type = 0
    timestamp = int(time.time())
    message_body = {
        'alarmSeq': 2,
        'alarmTitle': 'admission-hook-56b7ffbbc6-7bskb,17a2772335125670',
        'alarmStatus': 1,
        'alarmType': 'FailedScheduling',
        'origSeverity': 4,
        'eventTime': '2023-12-20 14:43:22',
        'alarmId': '4cbc8c7d-2fb5-4d98-a8e2-35ad2bc116b2',
        'specificProblemID': '',
        'snecifirprohlem': 'FailedScheduling',
        'neUID': '待确定',
        'neName': '待确定',
        'neTvpe': '待确定',
        'obiectuID': '待确定',
        'objectName': '待确定',
        'objectType': '待确定',
        'locationInfo': '待确定',
        'addInfo': '0/1 nodes are available: 1 node(s) had untolerated tain {node.kubernetes.io/not-read:}'
    }

    return pack_alarm_message(start_flag, message_type, timestamp, message_body)


if __name__ == "__main__":
    print("-------------pack message-------------")
    pack_msg = alarm_message()
    print(pack_msg)

    print("-------------unpack message-------------")
    unpack_msg = unpack_alarm_message(pack_msg)
    print(unpack_msg)

    print("-------------parse login message-------------")
    print(parse_login_message("reqLoginAlarm;user=yiy;key=qw#$@;type=msg"))

    print("-------------parse login message-------------")
    print(parse_sync_alarm_message("reqSyncAlarmMsg;reqId=33;alarmSeq=10"))
