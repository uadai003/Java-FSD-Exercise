package com.ridehailing.notification;
import com.ridehailing.model.user.User;
public interface Notifier {
    void notify(User u,RideEvent e,String m);
    default boolean handles(RideEvent e){
        return true;
    }
}
