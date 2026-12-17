package com.ridehailing.notification;
import java.util.*;
import com.ridehailing.model.user.User;
public final class NotificationLog {
    private final Map<String,List<String>> messages=new TreeMap<>();
    public void add(User u,String m){
        messages.computeIfAbsent(u.getId(),k->new ArrayList<>()).add(m);
    }
    public List<String> forUser(User u){
        return List.copyOf(messages.getOrDefault(u.getId(),List.of()));
    }
}
