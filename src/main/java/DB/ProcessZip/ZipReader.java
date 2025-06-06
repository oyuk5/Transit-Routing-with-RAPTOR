package DB.ProcessZip;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipReader {
    private static final int BUFFER_SIZE = 4096;

    public void processZipEntries(ZipInputStream zis, GTFSTableProcessor processor) throws IOException, SQLException {
        Map<String, byte[]> fileContents = new HashMap<>();
        
        ZipEntry entry;
        while ((entry = zis.getNextEntry()) != null) {
            if (entry.getName().endsWith(".txt")) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buffer = new byte[BUFFER_SIZE];
                int len;
                while ((len = zis.read(buffer)) > 0) {
                    baos.write(buffer, 0, len);
                }
                fileContents.put(entry.getName(), baos.toByteArray());
            }
        }
        
        ExecutorService executor = Executors.newFixedThreadPool(fileContents.size());
        List<Future<?>> futures = new ArrayList<>();
        
        for (Map.Entry<String, byte[]> fileEntry : fileContents.entrySet()) {
            String fileName = fileEntry.getKey();
            byte[] content = fileEntry.getValue();
            
            Future<?> future = executor.submit(() -> {
                try {
                    ByteArrayInputStream bais = new ByteArrayInputStream(content);
                    BufferedReader reader = new BufferedReader(new InputStreamReader(bais, StandardCharsets.UTF_8));
                    processor.process(fileName, reader);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            futures.add(future);
        }
        
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                throw new SQLException("Error processing files", e);
            }
        }
        
        executor.shutdown();
    }

    private BufferedReader createBufferedReader(ZipInputStream zis) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] buffer = new byte[BUFFER_SIZE];
        int len;
        while ((len = zis.read(buffer)) > 0) {
            baos.write(buffer, 0, len);
        }
        
        ByteArrayInputStream bais = new ByteArrayInputStream(baos.toByteArray());
        return new BufferedReader(new InputStreamReader(bais, StandardCharsets.UTF_8));
    }
}