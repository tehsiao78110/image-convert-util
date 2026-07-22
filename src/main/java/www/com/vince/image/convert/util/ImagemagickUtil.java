package www.com.vince.image.convert.util;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.text.MessageFormat;


@Component
public class ImagemagickUtil {


    public void convertToIco(String source) {
        File directory = new File(source);
        traverseDirectory(directory);
    }

    /**
     * 遍歷路徑下的所有檔案
     *
     * @param dir
     */
    public void traverseDirectory(File dir) {
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        // 遞迴遍歷子目錄
                        traverseDirectory(file);
                    } else if (isImageFile(file)) {
                        convertByImagemagick(file);
                    } else {
                        System.out.println("忽略非圖片文件：" + file.getName());
                    }
                }
            }
        } else {
            System.out.println(dir.getAbsolutePath() + "不是一個目錄");
        }
    }

    private void convertByImagemagick(File file) {
        try {
            System.out.println(System.getenv("PATH"));
            String command = MessageFormat.format("magick {0} -resize 256x256 {1}",
                    file.getAbsolutePath(),
                    getIcoName(file));

            // 执行命令
            Process process = Runtime.getRuntime().exec(command);

            // 读取命令执行的输出
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }

            // 等待命令执行完成
            int exitCode = process.waitFor();
            System.out.println("Process exited with code: " + exitCode);
        } catch (Exception e) {
            throw new RuntimeException("imagemagick 指令錯誤", e);
        }
    }

    private String getIcoName(File file) {
        String fileName = file.getName();
        // 查找最后一个点的位置
        int lastDotIndex = fileName.lastIndexOf('.');

        // 提取不包括扩展名的文件名
        String baseName;
        if (lastDotIndex > 0 && lastDotIndex < fileName.length() - 1) {
            baseName = fileName.substring(0, lastDotIndex);
        } else {
            // 如果没有点，说明没有扩展名
            baseName = fileName;
        }

        String filePath = file.getAbsolutePath();
        int lastSlashIndex = filePath.lastIndexOf("\\png");
        if (lastSlashIndex == -1)
            throw new RuntimeException("路徑中找不到png資料夾：" + filePath);

        String basePath = filePath.substring(0, lastSlashIndex).concat("\\ico");
        var tempFile = new File(basePath);
        tempFile.mkdir();

        // 打印结果
        return basePath.concat("\\").concat(baseName).concat(".ico");
    }

    private boolean isImageFile(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }

        // 取得副檔名，忽略大小寫
        String fileName = file.getName().toLowerCase();
        return fileName.endsWith(".png") || fileName.endsWith(".jpg") || fileName.endsWith(".jpeg");
    }

}
