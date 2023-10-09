package com.tansun.util;

import cn.hutool.core.io.file.FileWriter;
import com.tansun.batch.model.UnitInfo;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FileUtils {

    /**
     * 生成TXT格式文件
     * 
     * @param customerNo
     *            客户号
     * @param list
     *            文件信息
     */
    public static void writeToFile(String customerNo, String filePath, LinkedList<String> list) {
        try {
            // 文件路径不存在创建路径
            File files = new File(filePath);
            if (!files.exists()) {
                files.mkdirs();
            }
            String fileName = customerNo + "_" + DateUtil.format(new Date(), "yyyyMMdd");
            File file = new File(filePath + fileName + ".txt");
            // 创建文件
            file.createNewFile();
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            Iterator<String> it = list.iterator();
            // 元件编码
            while (it.hasNext()) {
                String text = it.next();
                fileOutputStream.write(text.getBytes());
                fileOutputStream.write("\r\n".getBytes());
            }
            fileOutputStream.flush();
            fileOutputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 读取TXT格式文件
     * 
     * @param filePath
     *            文件路径
     * @throws Exception 
     */
    public static LinkedList<String> readFile(String filePath) throws Exception {
        LinkedList<String> list = new LinkedList<>();
        File file = new File(filePath);
        if (file.isFile() && file.exists()) {
            InputStreamReader isr = new InputStreamReader(new FileInputStream(file), "utf-8");
            BufferedReader br = new BufferedReader(isr);
            String text = null;
            while ((text = br.readLine()) != null) {
                list.add(text);
            }
            br.close();
        } else {
            throw new Exception();
        }
        return list;
    }

    /**
     * 按行分割大文件
     * @param sourceFile
     * @param targetDirectoryPath
     * @return
     */
    public static List<File> splitDataToSaveFile(UnitInfo unitInfo, File sourceFile, String targetDirectoryPath) {
        long startTime = System.currentTimeMillis();
        List<File> fileList = new ArrayList<>();
        log.info("开始分割文件");
        File targetFile = new File(targetDirectoryPath);
        if (!sourceFile.exists() || unitInfo.getUnitNo() <= 0 || unitInfo.getShardingNo() <= 0 || unitInfo.getPatitionNo() <= 0 || sourceFile.isDirectory()) {
            return null;
        }
        if (targetFile.exists()) {
            if (!targetFile.isDirectory()) {
                return null;
            }
        } else {
            targetFile.mkdirs();
        }

        try (FileInputStream fileInputStream = new FileInputStream(sourceFile);
             InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream, StandardCharsets.UTF_8);
             BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {
            StringBuilder[] stringBuilder = new StringBuilder[unitInfo.getUnitCount()];
            String lineStr;
            int lineNo = 1, fileNum = 1;

            /**
             * 1. 将700个分区文件放入业务单元 和 灰度单元目录里
             * 2. 文件名为单元名+分片名+分区名+日期
             * 3. 每200万行写入一个批次
             */
            while ((lineStr = bufferedReader.readLine()) != null) {
                long customerNo = Long.valueOf(lineStr.substring(0,12));
                unitInfo.getUnitInfo(customerNo);
                stringBuilder[unitInfo.getUnitNo()].append(lineStr).append("\r\n");
                if (lineNo % unitInfo.getUnitNo() == 0) {
                    File file = new File(targetDirectoryPath + File.separator + unitInfo.getUnitNo() + sourceFile.getName());
                    writeFile(stringBuilder.toString(), file);
                    //清空文本
                    stringBuilder[unitInfo.getUnitNo()].delete(0, stringBuilder[unitInfo.getUnitNo()].length());
                    fileNum++;
                    fileList.add(file);
                }
                lineNo++;
            }
            if ((lineNo - 1) % unitInfo.getUnitNo() != 0) {
                File file = new File(targetDirectoryPath + File.separator + fileNum + sourceFile.getName());
                writeFile(stringBuilder.toString(), file);
                fileList.add(file);
            }
            long endTime = System.currentTimeMillis();
            log.info("分割文件结束，耗时：{}秒", (endTime - startTime) / 1000);
        } catch (Exception e) {
            log.error("分割文件异常", e);
        }
        return fileList;
    }

    //创建目录: targetDirectoryPath/unit_00/sharding_00/patition_00



    private static void writeFile(String text, File file) {
        try (
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                OutputStreamWriter outputStreamWriter = new OutputStreamWriter(fileOutputStream, StandardCharsets.UTF_8);
                BufferedWriter bufferedWriter = new BufferedWriter(outputStreamWriter, 1024)
        ) {
            bufferedWriter.write(text);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void appendFile() throws Exception{
        long startTime = System.currentTimeMillis();
        log.info("文件创建开始");
        long customerNo = 443000153350L;
        String headtext = "500000000000000000000000";
        String pre_card_no = "6226580";
        long tail_card_no = 90012970701731562L;
        String tailtext = "C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商";

        String filePath = "/Users/ruiyang/Downloads/";
        // 文件路径不存在创建路径
        File files = new File(filePath);
        if (!files.exists()) {
            files.mkdirs();
        }
        String fileName = customerNo + "_" + DateUtil.format(new Date(), "yyyyMMdd");
        File file = new File(filePath + fileName + ".txt");
        // 创建文件
        if(!file.exists()){
            file.createNewFile();
        }
        FileWriter fileWriter = FileWriter.create(file);
//        int maxCount = 12000000;
        int maxCount = 120000;
//        int modCount = 1000000;
        int modCount = 100000;
        List<String> list = new ArrayList<>(1000000);
        for (long i = 0; i <= maxCount; i++ ){
            list.add(customerNo ++ + headtext + pre_card_no + tail_card_no++ + tailtext );
            if (i >=modCount && i % modCount == 0) {
                fileWriter.appendLines(list);
                list.clear();
                log.info(i+"");
            }

        }
        long endTime = System.currentTimeMillis();
        log.info("文件创建结束，耗时：{}秒", (endTime - startTime) / 1000);
    }

    public static void main(String[] args) throws Exception{
//         appendFile();
//        long customerNo = 443000153350L;
//        String filePath = "/Users/ruiyang/Downloads/";
//        String fileName = customerNo + "_" + DateUtil.format(new Date(), "yyyyMMdd");
////        String fileName = "test";
//        File file = new File(filePath + fileName + ".txt");
//        // 创建文件
//        if(!file.exists()){
//            file.createNewFile();
//        }
//        String targetPath = "/Users/ruiyang/Downloads/target/";
//        splitDataToSaveFile(6,60, 10, file, targetPath);
////        splitDataToSaveFile(2, file, targetPath);
      System.out.println("123456".substring("123456".length()-4,"123456".length()-2));
      System.out.println("44301071335050000000000000000000000062".substring(0,12));
    }
}
