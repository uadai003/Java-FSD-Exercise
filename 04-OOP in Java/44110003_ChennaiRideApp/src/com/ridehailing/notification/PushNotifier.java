package com.ridehailing.notification;
import com.ridehailing.model.user.User;
public final class PushNotifier implements Notifier {
    private final NotificationLog log;
    public PushNotifier(NotificationLog l){
        log=l;
    }
    public void notify(User u,RideEvent e,String m){
        log.add(u,"PushNotifier "+e+" "+m);
    }
}
