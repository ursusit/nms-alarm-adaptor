package org.bes.cmp.server.dto;

import lombok.Builder;
import lombok.Data;
import org.bes.cmp.server.exception.api.ApiException;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

import static org.bes.cmp.server.enums.ApiErrorEnum.MISSING_RED_METHOD;

@Builder
@Data
public class ResMsgDTO {

    /**
     * 请求方法
     */
    private String reqMethod;
    /**
     * 结果： succ 表示成功；fail 表示失败。
     */
    private ResultEnum result;

    /**
     * 失败原因
     */
    private String resDesc;

    /**
     * 请求ID
     */
    private String reqId;

    /**
     * 文件方式同步文件信息，多个文件用逗号隔开
     */
    private List<String> files;


    public static enum ResultEnum {
        SUCC("succ"),
        FAIL("fail");
        private String desc;

        ResultEnum(String desc) {
            this.desc = desc;
        }

        public String getDesc() {
            return desc;
        }
    }

    public String toBodyString() {
        StringBuilder sb = new StringBuilder();
        if (!StringUtils.hasLength(this.getReqMethod())) {
            throw new ApiException(MISSING_RED_METHOD);
        }
        sb.append(reqMethod).append(";");
        if (StringUtils.hasLength(reqId)) {
            sb.append("reqId=").append(reqId).append(";");
        }
        if (!CollectionUtils.isEmpty(files)) {
            String fileNames = files.stream().collect(Collectors.joining(","));
            sb.append("filename=").append(fileNames).append(";");

        }
        sb.append("result=").append(result.getDesc()).append(";");
        sb.append("resDesc=").append(resDesc);

        return sb.toString();
    }
}
