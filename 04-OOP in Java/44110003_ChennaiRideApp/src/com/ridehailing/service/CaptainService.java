package com.ridehailing.service;
import com.ridehailing.model.common.*;
import com.ridehailing.exception.*;
import java.time.*;
import java.util.*;
import com.ridehailing.model.user.*;
import com.ridehailing.model.vehicle.*;
import com.ridehailing.model.payment.*;
import com.ridehailing.model.ride.*;
import com.ridehailing.time.*;
public final class CaptainService {
    private final List<Captain> users=new ArrayList<>();
    public void register(Captain u){
        users.add(u);
    }
    public List<Captain> all(){
        return List.copyOf(users);
    }
}
