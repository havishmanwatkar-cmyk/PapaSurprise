
package com.papasurprise;

import android.Manifest;
import android.app.*;
import android.os.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.view.*;
import android.widget.*;
import java.util.Calendar;

public class MainActivity extends Activity {

    private Calendar selected = Calendar.getInstance();
    private TextView chosen;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(30, 50, 30, 30);
        layout.setGravity(Gravity.CENTER);

        TextView title = new TextView(this);
        title.setText("OPERATION SURESH");
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("CLASSIFIED BIRTHDAY SURPRISE");
        subtitle.setTextSize(15);
        subtitle.setGravity(Gravity.CENTER);

        chosen = new TextView(this);
        chosen.setText("No alert scheduled yet.");
        chosen.setTextSize(16);
        chosen.setPadding(0, 30, 0, 30);

        Button choose = new Button(this);
        choose.setText("Choose date & time");
        choose.setOnClickListener(v -> chooseDate());

        Button schedule = new Button(this);
        schedule.setText("Schedule secret alert");
        schedule.setOnClickListener(v -> scheduleAlert());

        layout.addView(title);
        layout.addView(subtitle);
        layout.addView(chosen);
        layout.addView(choose);
        layout.addView(schedule);

        setContentView(layout);
    }

    private void chooseDate() {
        Calendar now = Calendar.getInstance();

        new DatePickerDialog(this, (view, year, month, day) -> {
            selected.set(Calendar.YEAR, year);
            selected.set(Calendar.MONTH, month);
            selected.set(Calendar.DAY_OF_MONTH, day);

            new TimePickerDialog(this, (timeView, hour, minute) -> {
                selected.set(Calendar.HOUR_OF_DAY, hour);
                selected.set(Calendar.MINUTE, minute);
                selected.set(Calendar.SECOND, 0);
                selected.set(Calendar.MILLISECOND, 0);
                chosen.setText("Alert time: " + selected.getTime());
            }, now.get(Calendar.HOUR_OF_DAY),
               now.get(Calendar.MINUTE), false).show();

        }, now.get(Calendar.YEAR),
           now.get(Calendar.MONTH),
           now.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void scheduleAlert() {
        if (selected.getTimeInMillis() <= System.currentTimeMillis()) {
            Toast.makeText(this, "Choose a future time!", Toast.LENGTH_LONG).show();
            return;
        }

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                new String[]{Manifest.permission.POST_NOTIFICATIONS}, 10);
            return;
        }

        AlarmManager alarm = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (alarm == null) {
            Toast.makeText(this, "Alarm service unavailable.", Toast.LENGTH_LONG).show();
            return;
        }

        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pending = PendingIntent.getBroadcast(
            this, 100, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarm.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            selected.getTimeInMillis(),
            pending
        );

        Toast.makeText(this, "Secret alert scheduled!", Toast.LENGTH_LONG).show();
    }
}
