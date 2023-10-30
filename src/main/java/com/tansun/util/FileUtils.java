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
import java.util.Arrays;
import java.util.Date;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class FileUtils {

    /**
     * 生成TXT格式文件
     *
     * @param customerNo 客户号
     * @param list       文件信息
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
     * @param filePath 文件路径
     * @throws Exception
     */
    public static LinkedList<String> readFile(String filePath) throws Exception {
        LinkedList<String> list = new LinkedList<>();
        File file = new File(filePath);
        if (file.isFile() && file.exists()) {
            InputStreamReader isr = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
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
     *
     * @param sourceFile
     * @param targetFilePath
     * @return
     */
    public static List<String> splitDataToSaveFile(UnitInfo unitInfo, File sourceFile, String targetFilePath) {
        long startTime = System.currentTimeMillis();
        List<String> fileList = new ArrayList<>();
        log.info("开始分割文件");
        if (!sourceFile.exists() || unitInfo.getUnitCount() <= 0 || unitInfo.getShardingCount() <= 0 || unitInfo.getPatitionCount() <= 0 || sourceFile.isDirectory()) {
            return null;
        }

        try (
                FileInputStream fileInputStream = new FileInputStream(sourceFile);
                InputStreamReader inputStreamReader = new InputStreamReader(fileInputStream, StandardCharsets.UTF_8);
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader)) {
            StringBuilder[] stringBuilder = Stream.generate(StringBuilder::new)
                    .limit(unitInfo.getUnitCount())
                    .toArray(StringBuilder[]::new);

            /**
             * 1. 将6文件放入target目录
             * 2. 文件名为单元名
             * 3. 每2万行写入一个批次
             */
            String lineStr;
            int modCount = 20000;
            int[] lineNo = new int[unitInfo.getUnitCount()];
            Arrays.fill(lineNo, 1);  // 此时数组中的每个元素的值都是1

            while ((lineStr = bufferedReader.readLine()) != null) {
                long customerNo = Long.valueOf(lineStr.substring(0, 12));
                unitInfo = unitInfo.getUnitInfo(customerNo);
                int stringArrayNo = unitInfo.getUnitNo()-1;
                stringBuilder[stringArrayNo].append(lineStr).append("\r\n");
                if (lineNo[stringArrayNo] % modCount == 0) {
                    File file = new File(targetFilePath + File.separator + unitInfo.getUnitNo());
                    writeFile(stringBuilder[stringArrayNo].toString(), file);
                    //清空文本
                    stringBuilder[stringArrayNo].delete(0, stringBuilder[stringArrayNo].length());
                    fileList.add(file.getName());
                }
                lineNo[stringArrayNo]++;
            }
            for (int i = 0; i < unitInfo.getUnitCount(); i++) {
                int unitNo = i+1;
                if ((lineNo[i] - 1) % modCount != 0) {
                    File file = new File(targetFilePath + File.separator + unitNo);
                    writeFile(stringBuilder[i].toString(), file);
                    fileList.add(file.getName());
                }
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
        FileWriter fileWriter = FileWriter.create(file);
        fileWriter.append(text);
    }

    public static void appendFile(File file) throws Exception {
        long startTime = System.currentTimeMillis();
        log.info("文件创建开始");
        long customerNo = 443000153350L;
        String headtext = "500000000000000000000000";
        String pre_card_no = "6226580";
        long tail_card_no = 90012970701731562L;
        String tailtext = "C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商C0000000000000012347322C0000000000000012347322C00000000000000123473220000000000000012347322光大供应商";

        FileWriter fileWriter = FileWriter.create(file);
//        int maxCount = 12000000;
        int maxCount = 12000000;
//        int modCount = 1000000;
        int modCount = 100000;
        List<String> list = new ArrayList<>(modCount);
        for (long i = 0; i <= maxCount; i++) {
            list.add(customerNo++ + headtext + pre_card_no + tail_card_no++ + tailtext);
            if (i >= modCount && i % modCount == 0) {
                fileWriter.appendLines(list);
                list.clear();
                log.info(i + "");
            }

        }
        long endTime = System.currentTimeMillis();
        log.info("文件创建结束，耗时：{}秒", (endTime - startTime) / 1000);
    }

    private static File getFile(String filePath, String fileName) throws IOException {
        // 文件路径不存在创建路径
        File files = new File(filePath);
        if (!files.exists()) {
            files.mkdirs();
        }

        File file = new File(filePath + fileName + ".txt");
        // 创建文件
        if (file.exists()) {
            file.delete();
        }
        file.createNewFile();
        return file;
    }

    public static void main(String[] args) throws Exception {
        long customerNo = 443000153350L;
        String filePath = "/Users/ruiyang/Downloads/";
        String fileName = customerNo + "_" + DateUtil.format(new Date(), "yyyyMMdd");
        String targetPath = filePath + "target/";

        File file = getFile(filePath, fileName);
        //创建文件
        appendFile(file);

        int unitNo = 6;
        int shardingNo = 60;
        int patitionNo = 10;

        //按行拆分
        splitDataToSaveFile(new UnitInfo(unitNo, shardingNo, patitionNo), file, targetPath);

//        log.info("123456".substring("123456".length() - 4, "123456".length() - 2));
//        log.info("44301071335050000000000000000000000062".substring(0, 12));
    }
}
