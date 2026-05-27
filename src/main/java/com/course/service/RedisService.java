package com.course.service;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class RedisService {
	private final StringRedisTemplate redisTemplate;
	private final ObjectMapper objectMapper = new ObjectMapper();

	public RedisService(StringRedisTemplate redisTemplate) {
		this.redisTemplate = redisTemplate;
	}

	// Store data with a custom TTL
	public void setTokenWithTTL(String key, String value, long ttl, TimeUnit timeUnit) {
		redisTemplate.opsForValue().set(key, value, ttl, timeUnit);
	}

	// check if token exists in the database
	public boolean hasToken(String token) {
	    try {
	        return Boolean.TRUE.equals(redisTemplate.hasKey(token));
	    } catch (Exception e) {
	        System.err.println("Redis connection failed inside hasToken: " + e.getMessage());
	        return false; 
	    }
	}

	  // Hàm đa năng, nhận mọi loại value
    public <T> void setWithTTL(String key, T value, long ttl, TimeUnit timeUnit) {
        try {
            String json = objectMapper.writeValueAsString(value);
            redisTemplate.opsForValue().set(key, json, ttl, timeUnit);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Cannot convert value to JSON", e);
        }
    }


	public Map<String, Object> getAsMap(String key) {
		try {
			String json = redisTemplate.opsForValue().get(key);
			if (json == null) return null;

			// Sử dụng đúng method với TypeReference
			return objectMapper.readValue(json, new TypeReference<Map<String, Object>>() {});
		} catch (Exception e) {
			throw new RuntimeException("Cannot parse JSON from Redis to Map", e);
		}
	}

	public void deleteToken(String key){
		redisTemplate.delete(key);
	}
}
