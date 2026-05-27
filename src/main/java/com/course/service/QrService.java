package com.course.service;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class QrService {

    @Value("${seepay.bank}")
    private String bankAccount;

    /**
     * Tạo QR token trên server và tải ảnh QR từ URL bên ngoài
     * @param orderId
     * @param amount
     * @return Base64 String của QR image
     */

    @Async
    public CompletableFuture<String>  createQr(String description, int amount) {
        try {

            // redisService.setWithTTL(token, qrData, 5, TimeUnit.MINUTES);

            // URL QR từ Sepay
            String qrUrl = "https://qr.sepay.vn/img?acc=" + bankAccount 
                           + "&bank=MBBank&amount=" + amount 
                           + "&des=" + description 
                           + "&template=TEMPLATE&download=DOWNLOAD";

            // Tải ảnh từ URL và chuyển sang Base64
            URL url = new URI(qrUrl).toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            
            try (InputStream in = connection.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }

                byte[] imageBytes = out.toByteArray();
                return CompletableFuture.completedFuture(Base64.getEncoder().encodeToString(imageBytes));
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }


        /**
     * Tạo QR token trên server và tải ảnh QR từ URL bên ngoài
     * @param description
     * @param accountBank
     * @param amount
     * @return Base64 String của QR image
     */
    @Async
    public CompletableFuture<String> createQr(String description,String bankName, String accountBank,  double amount) {
        try {

            // redisService.setWithTTL(token, qrData, 5, TimeUnit.MINUTES);

            // URL QR từ Sepay
            String qrUrl = "https://qr.sepay.vn/img?acc=" + accountBank 
                           + "&bank=" + bankName
                           + "&amount=" + amount
                           + "&des=" + description 
                           + "&template=TEMPLATE&download=DOWNLOAD";

            // Tải ảnh từ URL và chuyển sang Base64
            URL url = new URI(qrUrl).toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);

            
            try (InputStream in = connection.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {

                byte[] buffer = new byte[1024];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }

                byte[] imageBytes = out.toByteArray();
                return CompletableFuture.completedFuture(Base64.getEncoder().encodeToString(imageBytes));
            }

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
