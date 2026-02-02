package com.hammerpulse.bidding.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
public class RedisService {
    @Autowired
    private RedisTemplate<String,String> redisTemplate;

    public String get(String key){
        try{
           return redisTemplate.opsForValue().get(key);
        }catch(Exception e){
            log.error("Error while trying to fetch value for key "+key+" "+e);
            return null;
        }
    }

    public void set(String key, String val){
        try{
            redisTemplate.opsForValue().set(key,val);
        }catch (Exception ex){
            log.error("Error while trying to add val to "+key+" "+ex);
        }
    }

    public void remove(String key){
        try{
            redisTemplate.delete(key);
        }catch(Exception e){
            log.error("Error occurred while deleting key "+e);
        }

    }
}
