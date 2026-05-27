package com.course.util;

import java.util.function.BiConsumer;
import java.util.function.Function;

import com.course.service.TempImageService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ImageUtil {
	public static boolean isImageExtensionValid(String filename) {
	    String lowerName = filename.toLowerCase();
	    return lowerName.endsWith(".jpg") ||
	           lowerName.endsWith(".jpeg")||
	           lowerName.endsWith(".png") ||
	           lowerName.endsWith(".gif") ||
	           lowerName.endsWith(".pdf") ||
	           lowerName.endsWith(".webp");
	}
	
	 /**
     * Cập nhật hình ảnh nếu cần cho bất kỳ entity nào.
     *
     * @param <T>            loại entity (Account, Course, Teacher, ...)
     * @param entity         đối tượng cần cập nhật
     * @param incomingImage  URL hình ảnh mới
     * @param idProvider     hàm cung cấp ID của entity
     * @param urlGetter      hàm lấy URL hiện tại của entity
     * @param urlSetter      hàm set URL mới cho entity
     * @param tempImageService service xử lý ảnh tạm
     * @param s3Util         util để xóa file cũ trên S3
     * @param isPublic		true nếu public, false nếu private
     */
	public static <T> void updateImageIfNeeded(
	        T entity,
	        String incomingImage,
	        Function<T, String> idProvider,
	        Function<T, String> urlGetter,
	        BiConsumer<T, String> urlSetter,
	        TempImageService tempImageService,
	        S3Util s3Util,
	        boolean isPublic
	) {
	    String oldImageKey = urlGetter.apply(entity);

	    boolean shouldUpdateImage;
	    if (incomingImage == null || incomingImage.isBlank()) {
	        shouldUpdateImage = false; // giữ nguyên nếu không có ảnh mới
	    } else if (isPublic) {
	        boolean isPublicUrl = incomingImage.startsWith("https://my-course-image.s3.ap-southeast-1.amazonaws.com/images/public/");
	        shouldUpdateImage = !isPublicUrl;
	    } else {
	        shouldUpdateImage = true; // private URL / presigned luôn confirm
	    }

	    if (shouldUpdateImage) {
	        try {
	            String officialKey = tempImageService.confirmImage(
	                    String.valueOf(idProvider.apply(entity)),
	                    incomingImage,
	                    isPublic ? TempImageService.Visibility.PUBLIC : TempImageService.Visibility.PRIVATE
	            );

	            urlSetter.accept(entity, officialKey);

	            if (oldImageKey != null && !oldImageKey.isEmpty()) {
	                s3Util.deleteFile(oldImageKey);
	                log.info("Đã xóa ảnh cũ trên S3: {}", oldImageKey);
	            }

	        } catch (Exception e) {
	            log.error("Lỗi xử lý ảnh: {}", e.getMessage(), e);
	        }
	    } else {
	        log.info("Giữ nguyên ảnh cũ, không xử lý lại.");
	    }
	}

}