package com.example.se28;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class MainActivity extends Activity {

  TextView tx;
  LocalDateTime today;
  SharedPreferences sharedPref;
  DateTimeFormatter customFormatter;
  String CHANNEL_ID;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_main);
    tx = findViewById(R.id.tx);
    today = LocalDateTime.now();
    customFormatter = DateTimeFormatter.ofPattern("MMM dd,yyyy hh:mm a");
    String s = today.format(customFormatter);
    sharedPref = getSharedPreferences("com.example.se28.PREFERENCE_FILE_KEY_S_E28",
        Context.MODE_PRIVATE);
    // saveData(s);
  //  tx.setText(readData());
    CHANNEL_ID = getPackageName() + "S_E28";
    createNotificationChannel();
    showNotification();
    // tx.append(fetchTime());
  }

  public void showNotification() {
    NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_launcher_foreground).setContentTitle("from •-> "+readData())
        .setContentText(fetchTime())
        .setPriority(NotificationCompat.PRIORITY_DEFAULT).setAutoCancel(true);

    NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
    if (ActivityCompat.checkSelfPermission(this,
        Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
      notificationManager.notify(1, builder.build());
    }
  }

  public void saveData(String s) {
    SharedPreferences activityPref = getPreferences(Context.MODE_PRIVATE);

    SharedPreferences.Editor editor = sharedPref.edit();
    editor.putString("s_e28", s);
    editor.apply();
    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
  }

  public String readData() {
    if (sharedPref != null) {
      String s = sharedPref.getString("s_e28", "No Date Specified");
      return s;
    } else
      return null;
  }

  public String fetchTime() {
    LocalDateTime cur, prev;
    String s = readData();
    cur = LocalDateTime.now();
    cur.format(customFormatter);
    prev = LocalDateTime.parse(s, customFormatter);
    long days = ChronoUnit.DAYS.between(prev, cur);
    long hours = ChronoUnit.HOURS.between(prev, cur);
    long minutes = ChronoUnit.MINUTES.between(prev, cur);
    if (hours > 24)
      hours = hours % 24;
    if (minutes > 60) {
      minutes = minutes % 60;
    }
    return days + "D" + hours + "H" + minutes + "M";
  }

  public void createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      CharSequence name = "General Notifications";
      String description = "Channel for general app alerts";

      int importance = NotificationManager.IMPORTANCE_DEFAULT;

      NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
      channel.setDescription(description);

      NotificationManager notificationManager = getSystemService(NotificationManager.class);
      if (notificationManager != null) {
        notificationManager.createNotificationChannel(channel);
      }
    }
  }
}
