// =============================================================================
// RULE ID   : cr-java-0111
// RULE NAME : Clock/Time Dependencies
// CATEGORY  : Runtime
// DESCRIPTION: Application relies on server-local timezone settings, system clock,
//              or uses java.util.Timer for scheduled operations without considering
//              distributed cloud environments. In cloud deployments across multiple
//              regions or containers, timezone inconsistencies and local timer
//              dependencies cause scheduling failures and time-related logic errors.
// =============================================================================
package com.legacy.Runtime;

import java.util.*;
import java.text.SimpleDateFormat;
import java.time.*;

public class ClockTimeDependencies {

    // VIOLATION cr-java-0111: new Date() uses JVM default timezone — varies across cloud regions
    public String getCurrentTimestamp() {
        // VIOLATION cr-java-0111: Date.toString() includes JVM local timezone
        return new Date().toString();
    }

    // VIOLATION cr-java-0111: Calendar.getInstance() picks up JVM default timezone
    public boolean isBusinessHours() {
        Calendar cal = Calendar.getInstance(); // VIOLATION cr-java-0111: locale + timezone from JVM
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int day  = cal.get(Calendar.DAY_OF_WEEK);
        return day != Calendar.SATURDAY && day != Calendar.SUNDAY
                && hour >= 8 && hour < 18;
    }

    // VIOLATION cr-java-0111: SimpleDateFormat without explicit timezone
    public String formatOrderDate(Date orderDate) {
        // VIOLATION cr-java-0111: No timezone specified — output varies by pod's JVM locale
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(orderDate);
    }

    // VIOLATION cr-java-0111: LocalDateTime.now() uses system default timezone
    public LocalDateTime getLocalNow() {
        // VIOLATION cr-java-0111: LocalDateTime.now() — timezone-ambiguous in multi-region cloud
        return LocalDateTime.now();
    }

    // VIOLATION cr-java-0111: java.util.Timer for scheduled tasks — per-JVM, not distributed
    private static final Timer MAINTENANCE_TIMER = new Timer("MaintenanceTimer", true);

    public void scheduleMaintenance() {
        // VIOLATION cr-java-0111: Timer runs on each pod independently — job runs N times
        MAINTENANCE_TIMER.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                System.out.println("Maintenance running at: " + new Date()); // VIOLATION cr-java-0111
            }
        }, 0, 60_000L);
    }

    // VIOLATION cr-java-0111: Date comparison using local midnight boundary
    public boolean isSameDay(Date a, Date b) {
        Calendar calA = Calendar.getInstance(); // VIOLATION cr-java-0111: default timezone
        Calendar calB = Calendar.getInstance();
        calA.setTime(a); calB.setTime(b);
        return calA.get(Calendar.YEAR)         == calB.get(Calendar.YEAR)
                && calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR);
    }

    // VIOLATION cr-java-0111: System.currentTimeMillis used for date boundary logic
    public boolean isWithinMaintenanceWindow() {
        // VIOLATION cr-java-0111: Local hour derived from wall-clock — differs per cloud region
        Calendar now = Calendar.getInstance();
        return now.get(Calendar.HOUR_OF_DAY) >= 2
                && now.get(Calendar.HOUR_OF_DAY) < 4;
    }

    // VIOLATION cr-java-0111: Date arithmetic assuming local timezone daylight saving
    public Date addBusinessDays(Date startDate, int days) {
        Calendar cal = Calendar.getInstance(); // VIOLATION cr-java-0111: DST rules vary by JVM tz
        cal.setTime(startDate);
        int added = 0;
        while (added < days) {
            cal.add(Calendar.DAY_OF_MONTH, 1);
            int dow = cal.get(Calendar.DAY_OF_WEEK);
            if (dow != Calendar.SATURDAY && dow != Calendar.SUNDAY) added++;
        }
        return cal.getTime();
    }
}
