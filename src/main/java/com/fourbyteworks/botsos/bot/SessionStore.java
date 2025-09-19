package com.fourbyteworks.botsos.bot;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

@Component
public class SessionStore {
  private final ConcurrentHashMap<String, BotSession> map = new ConcurrentHashMap<>();

  public BotSession getOrCreate(String phone){
    return map.computeIfAbsent(phone, BotSession::new);
  }

  public void save(BotSession s){
    map.put(s.getPhone(), s);
  }

  public void clear(String phone){
    map.remove(phone);
  }
}