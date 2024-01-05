package org.bes.cmp.server.utils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * 获取项目classpath路径的方法：
 * 1 File path = new File(ResourceUtils.getURL("classpath:").getPath());
 * 2 必须保证文件存在
 * ClassPathResource classPathResource = new ClassPathResource("/tmp/map.json");
 * <p>
 * 获取项目根目录： String projectRoot = System.getProperty("user.dir");
 */
public class JsonUtil {

    public static void createJsonFile(Object obj, String path, String fileName) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        File file = buildFileRealPath(path, fileName);
        objectMapper.writeValue(file, obj);
    }

    public static void createJsonFile(Object obj, String filePath) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        File file = new File(filePath);
        if (file.exists()) {
            file.delete();
        }
        String parent = file.getParent();
        File dir = new File(parent);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        objectMapper.writeValue(file, obj);
    }

    public static <T> T readJsonFile(String path, String fileName, Class<T> tClass) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS, true);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        String realPath = path.concat(File.separator).concat(fileName);
        File file = new File(realPath);
        T t = null;
        FileInputStream inputStream = null;
        try {
            inputStream = new FileInputStream(file);
            t = objectMapper.readValue(inputStream, tClass);
        } catch (Exception e) {
            throw e;
        } finally {
            inputStream.close();
        }
        return t;
    }

    public static <T> T readJsonFile(String filePath, Class<T> tClass) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.configure(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS, true);
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        File file = new File(filePath);
        T t = null;
        FileInputStream inputStream = null;
        try {
            inputStream = new FileInputStream(file);
            t = objectMapper.readValue(inputStream, tClass);
        } catch (Exception e) {
            throw e;
        } finally {
            inputStream.close();
        }
        return t;
    }

    private static File buildFileRealPath(String path, String fileName) {
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String realPath = path.concat(File.separator).concat(fileName);
        File file = new File(realPath);
        if (file.exists()) {
            file.delete();
        }
        return file;
    }

}
