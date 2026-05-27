package com.course.service;


import java.io.IOException;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.course.response.CccdResponse;

@Service
public class FptOcrService {
	
	@Value("${fpt.ai.api-key}")
    private String fptApiKey;

    @Value("${fpt.ai.id-card-url}")
    private String fptApiUrl;
    
	public CccdResponse scanCccd(
	        MultipartFile front,
	        MultipartFile back
	    ) {

	        try {
	            RestTemplate restTemplate = new RestTemplate();

	            HttpHeaders headers = new HttpHeaders();
	            headers.set("api-key", fptApiKey);
	            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

	            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
	            body.add("image", convert(front));
	            body.add("image", convert(back));

	            HttpEntity<?> request =
	                new HttpEntity<>(body, headers);

	            ResponseEntity<Map> response =
	                restTemplate.postForEntity(
	                	fptApiUrl, request, Map.class
	                );

	            return parseResult(response.getBody());

	        } catch (Exception e) {
	            throw new RuntimeException("OCR CCCD failed", e);
	        }
	    }

	    private HttpEntity<Resource> convert(MultipartFile file)
	        throws IOException {

	        ByteArrayResource resource =
	            new ByteArrayResource(file.getBytes()) {
	                @Override
	                public String getFilename() {
	                    return file.getOriginalFilename();
	                }
	            };

	        HttpHeaders headers = new HttpHeaders();
	        headers.setContentDispositionFormData(
	            "image", file.getOriginalFilename()
	        );

	        return new HttpEntity<>(resource, headers);
	    }
	    
	    private CccdResponse parseResult(Map body) {

	        Map data = (Map) ((List) body.get("data")).get(0);

	        return new CccdResponse(
	            (String) data.get("name"),
	            (String) data.get("id"),
	            (String) data.get("dob"),
	            (String) data.get("sex"),
	            (String) data.get("address")
	        );
	    }
}
