package org.bes.cmp.server.utils;

import com.alibaba.fastjson.util.IOUtils;
import com.jcraft.jsch.ChannelSftp;
import lombok.extern.slf4j.Slf4j;
import org.bes.cmp.server.conf.SftpConfig;
import org.bes.cmp.server.constant.AlarmConstant;
import org.bes.cmp.server.constant.ResourseConstant;
import org.bes.cmp.server.dto.AlarmDataDTO;
import org.bes.cmp.server.dto.ResourseDataDTO;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
//@Component
//public class CsvUtil implements InitializingBean {
public class CsvUtil {

//    @Autowired
//    private SftpConfig sftpConfig;

    public static void main(String[] args) {
        ArrayList<ResourseDataDTO> resourseDatas = getData();
        LinkedList arrayList = poJoToArray(resourseDatas);
        arrayList.addFirst(ResourseDataDTO.getHeader());
        String projectRoot = System.getProperty("user.dir");
        String fileName = buildFileName(resourseDatas);
        String filePath = projectRoot.concat(File.separator).concat(ResourseConstant.ResourseFileConstant.Resourse_FILE_BASE_DIR).concat(File.separator).concat(fileName);
        createFile(filePath);
        writeData(arrayList, filePath);
        String remoteFile = null;
        try {
//            remoteFile = sftpConfig.getBaseDir().concat(File.separator).concat(fileName);
//            ChannelSftp channelSftp = SftpUtil.getChannelSftp(sftpConfig.getAddress(), sftpConfig.getPort(), sftpConfig.getUser(), sftpConfig.getPassword());
//            SftpUtil.upload(channelSftp, filePath, remoteFile);
        } catch (Exception e) {
            log.error("将日志文件上传到sftp上时发生异常 {} ,{}", e.getMessage(), e);
        }
        System.out.println(filePath);
    }


    public static ArrayList<ResourseDataDTO> getData() {
        ArrayList<ResourseDataDTO> resourseDatas = new ArrayList<>();
        ResourseDataDTO resourseDataDTO = new ResourseDataDTO();
        resourseDataDTO.setCluster("setCluster");
        resourseDataDTO.setApplication_name("setApplication_name");
        resourseDataDTO.setContainer_ip("setContainer_ip");
        resourseDataDTO.setContainer_name("setContainer_name");
        resourseDataDTO.setContainer_port(4322);
        resourseDataDTO.setCreate_by("setCreate_by");
        resourseDataDTO.setCreate_time(LocalDateTime.now());
        resourseDataDTO.setDescription("setDescription");
        resourseDataDTO.setUpdate_time(LocalDateTime.now());
        resourseDataDTO.setUpdate_by("setUpdate_by");
        resourseDatas.add(resourseDataDTO);

        ResourseDataDTO resourseDataDTO1 = new ResourseDataDTO();
        resourseDataDTO1.setCluster("111");
        resourseDataDTO1.setApplication_name("222");
        resourseDataDTO1.setContainer_ip("333");
        resourseDataDTO1.setContainer_name("444");
        resourseDataDTO1.setContainer_port(555);
        resourseDataDTO1.setCreate_by("666");
        resourseDataDTO1.setCreate_time(LocalDateTime.now());
        resourseDataDTO1.setDescription("777");
        resourseDataDTO1.setUpdate_time(LocalDateTime.now());
        resourseDataDTO1.setUpdate_by("888");
        resourseDatas.add(resourseDataDTO1);
        resourseDatas.add(resourseDataDTO);
        resourseDatas.add(resourseDataDTO1);
        return resourseDatas;
    }

    public static LinkedList poJoToArray(ArrayList<ResourseDataDTO> resourseDatas) {
        LinkedList<String[]> arrayList = new LinkedList<>();
        for (ResourseDataDTO resourseData : resourseDatas) {
            arrayList.add(resourseData.toArray());
        }
        return arrayList;
    }

    public static void createFile(String filePath) {
        File file = new File(filePath);
        if (file.exists()) {
            file.delete();
        }
        String parent = file.getParent();
        File dir = new File(parent);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private static String buildFileName(List<ResourseDataDTO> resourseDatas) {
        // todo fileName 命名规则  ??
        return "test" + System.nanoTime() + ".csv";
    }

    public static void writeData(List<String[]> data, String filePath) {
        if (data == null || data.size() == 0 || !StringUtils.hasLength(filePath)) {
            return;
        }
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
            writer.write("\uFEFF"); // 添加BOM头部，防止中文乱码
            for (String[] row : data) {
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) {
                        writer.write(",");
                    }
                    writer.write(row[i]);
                }
                writer.write(System.lineSeparator());
            }
            IOUtils.close(writer);
        } catch (IOException e) {
            log.error("将数据写为csv时异常{} ,{}", e.getMessage(), e);
        }
    }


}
