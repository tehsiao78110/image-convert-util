package www.com.vince.image.convert.util;


public class ImageConvertApplication {
    private static String source = "C:\\Data\\Image\\Icon";

    public static void main(String[] args) {
        System.out.println("轉換程式開始");
        var imagemagickUtil = new ImagemagickUtil();
        imagemagickUtil.convertToIco(source);
        System.out.println("轉換程式結束");
    }

}
