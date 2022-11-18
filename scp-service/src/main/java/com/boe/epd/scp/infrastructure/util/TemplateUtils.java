package com.boe.epd.scp.infrastructure.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.io.FileUtils;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 模板转化
 *
 * @author: caoxuhao
 * @Date: 2022/1/14 13:34
 */
public class TemplateUtils {

    private static final Integer BlOCK_PREVIEW_TYPE = 1;
    private static final Integer BlOCK_BEAN_TYPE = 2;

    /**
     * 将list模板参数转蓝牙设备实际要发送的参数格式
     *
     * @return
     */
    public static String convertParams2StringBlocks(List<String> templateParams) {
        StringBuilder sb = new StringBuilder("[\"\"");

        if (!CollectionUtils.isEmpty(templateParams)) {
            for (int i = 0; i < templateParams.size(); i++) {
                String param = templateParams.get(i);
                sb.append(",").append("\"").append(param).append("\"");
            }
        }

        sb.append("]");
        return sb.toString();
    }

    public static List<String> convertStringBlocks2Params(String stringBlocks) {
        List<String> templateParams = new ArrayList<>();

        //去除[和]
        stringBlocks = stringBlocks.substring(1, stringBlocks.length() - 1);
        //去除"
        stringBlocks = stringBlocks.replaceAll("\"", "");
        if (stringBlocks.length() > 0) {
            //去除第一个,
            stringBlocks = stringBlocks.substring(1, stringBlocks.length());
            String[] split = stringBlocks.split(",");

            templateParams = Arrays.stream(split).collect(Collectors.toList());
        }

        return templateParams;
    }

    public static String common2UserBlock(String blocks, String adminBeanPath, String userBeanPath) throws IOException {
        JSONArray jsonArray = JSON.parseArray(blocks);
        for (Object o : jsonArray) {
            JSONObject object = (JSONObject) o;
            if (object.getIntValue("type") == BlOCK_PREVIEW_TYPE) {
                String previewPath = object.getString("previewImage");
                String previewImage = adminBeanPath + previewPath;
                String uid = UUID.randomUUID().toString().replace("-", "");
                String fileType = previewPath.substring(previewPath.lastIndexOf("."));
                String newPreviewPath = uid + fileType;
                String userPreviewImage = userBeanPath + newPreviewPath;
                FileUtils.copyFile(new File(previewImage), new File(userPreviewImage));
                object.put("previewImage", newPreviewPath);
            } else if (object.getIntValue("type") == BlOCK_BEAN_TYPE) {
                String beanPath = object.getString("url");
                String beanImage = adminBeanPath + beanPath;
                String uid = UUID.randomUUID().toString().replace("-", "");
                String fileType = beanPath.substring(beanPath.lastIndexOf("."));
                String newBeanPath = uid + fileType;
                String userBeanImage = userBeanPath + newBeanPath;
                FileUtils.copyFile(new File(beanImage), new File(userBeanImage));
                object.put("url", newBeanPath);
            }
        }
        return jsonArray.toString();
    }

}
