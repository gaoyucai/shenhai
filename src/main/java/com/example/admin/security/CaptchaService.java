package com.example.admin.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CaptchaService {
    private static class Item { int answer; long expireAt; }
    private final Map<String, Item> store = new ConcurrentHashMap<>();
    private final long ttlMillis;
    public CaptchaService(@Value("${app.auth.captcha-ttl-seconds:120}") long ttlSeconds){ this.ttlMillis = ttlSeconds * 1000L; }

    public static class Captcha { public String id; public String question; }

    public Captcha generate(){
        int a = (int)(Math.random()*9)+1; int b = (int)(Math.random()*9)+1; int op = (int)(Math.random()*3);
        int ans; String q;
        if (op==0){ ans=a+b; q=a+" + "+b+" = ?"; }
        else if (op==1){ ans=a*b; q=a+" × "+b+" = ?"; }
        else { ans=Math.max(a,b)-Math.min(a,b); q=Math.max(a,b)+" - "+Math.min(a,b)+" = ?"; }
        String id = UUID.randomUUID().toString();
        Item it = new Item(); it.answer=ans; it.expireAt = Instant.now().toEpochMilli() + ttlMillis;
        store.put(id, it);
        Captcha c = new Captcha(); c.id=id; c.question=q; return c;
    }

    public boolean validate(String id, Integer answer){
        if (id==null || answer==null) return false;
        Item it = store.remove(id);
        if (it==null) return false;
        if (Instant.now().toEpochMilli() > it.expireAt) return false;
        return it.answer == answer;
    }
}

