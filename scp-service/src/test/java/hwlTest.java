import com.boe.epd.scp.image.engine.util.ZipImageUtils;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class hwlTest {
    public static byte[] readFileToBytes(String filePath) throws IOException {
        return Files.readAllBytes(Paths.get(filePath));
    }

    public static void writeBytesToFile(byte[] data, String targetPath) throws IOException {
        Files.write(Paths.get(targetPath), data, StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
    }

    @Test
     public void test() throws IOException {
        byte[]  bytes = readFileToBytes("E:\\test\\ota\\test1\\7811121274dd.bin");
        byte[]  bytes1 =  ZipImageUtils.getZipImage(bytes, 9600);
        writeBytesToFile(bytes1,"E:\\test\\ota\\test1\\7811121274dd_2.bin");
    }
}
