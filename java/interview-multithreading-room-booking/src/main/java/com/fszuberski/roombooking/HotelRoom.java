package com.fszuberski.roombooking;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

public class HotelRoom {

    private final AtomicReference<Map<UUID, Stay>> stays;

    public HotelRoom() {
        this.stays = new AtomicReference<>(new HashMap<>()) ;
    }

    public Decision book(UUID id, Stay stay) {
        if (stay == null) {
            return Decision.DECLINED;
        }

        while (true) {
            var before = stays.get();
            for (var existingStay : before.values()) {
                if (isConflicting(stay, existingStay)) {
                    return Decision.DECLINED;
                }
            }

            var after = new HashMap<>(before);
            after.put(id, stay);

            if (stays.compareAndSet(before, after)) {
                return Decision.ACCEPTED;
            }
        }
    }

    public Decision move(UUID id, Stay stay) {
        if (id == null) {
            return Decision.DECLINED;
        }

        if (stay == null) {
            return Decision.DECLINED;
        }

        while (true) {
            var before = stays.get();
            if (!before.containsKey(id)) {
                return Decision.DECLINED;
            }

            var after = new HashMap<>(before);
            after.remove(id);

            for (var existingStay : after.values()) {
                if (isConflicting(stay, existingStay)) {
                    return Decision.DECLINED;
                }
            }

            after.put(id, stay);
            if (stays.compareAndSet(before, after)) {
                return Decision.ACCEPTED;
            }
        }
    }

    public Decision cancel(UUID id) {
        while (true) {
            var before = stays.get();
            if (!before.containsKey(id)) {
                return Decision.DECLINED;
            }

            var after = new HashMap<>(before);
            after.remove(id);

            if (stays.compareAndSet(before, after)) {
                return Decision.ACCEPTED;
            }
        }
    }


    // OK
    // stay1.in             stay1.out
    //                                  stay2.in            stay2.out

    // stay1.in             stay1.out
    //              stay2.in            stay2.out
    //  (and vice-versa)

    // stay1.in                             stay1.out
    //          stay2.in            stay2.out
    //  (and vice-versa)
    private boolean isConflicting(Stay stay1, Stay stay2) {
        return stay1.in().isBefore(stay2.out()) && stay2.in().isBefore(stay1.out());
    }

}
