package com.ridehailing.notification;
import com.ridehailing.model.user.User;
public final class SmsNotifier implements Notifier {
    private final NotificationLog log;
    public SmsNotifier(NotificationLog l){
        log=l;
    }
    public void notify(User u,RideEvent e,String m){
        log.add(u,"SmsNotifier "+e+" "+m);
    }
    public boolean handles(RideEvent e){
        return switch(e){
            case CAPTAIN_ASSIGNED,RIDE_COMPLETED,PAYMENT_SUCCESS,PAYMENT_FAILED,RIDE_CANCELLED->true;
            default->false;
        }
        ;
    }
}
