package com.begi.taskora;

import android.content.Context;
import android.database.Cursor;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskSyncHelper {

    public static void syncTasks(Context context,
                                 DatabaseHelper db,
                                 String email) {

        ExecutorService executor = Executors.newSingleThreadExecutor();

        executor.execute(() -> {

            int success = 0;
            Cursor cursor = db.getTasks(email);

            try {
                while (cursor != null && cursor.moveToNext()) {

                    int synced = cursor.getInt(
                            cursor.getColumnIndexOrThrow("is_synced"));

                    if (synced == 1) continue;

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id"));

                    String title = cursor.getString(
                            cursor.getColumnIndexOrThrow("title"));

                    String description = cursor.getString(
                            cursor.getColumnIndexOrThrow("description"));

                    String status = cursor.getString(
                            cursor.getColumnIndexOrThrow("status"));

                    URL url = new URL(
                            "https://jsonplaceholder.typicode.com/posts");

                    HttpURLConnection connection =
                            (HttpURLConnection) url.openConnection();

                    connection.setRequestMethod("POST");
                    connection.setRequestProperty(
                            "Content-Type", "application/json");
                    connection.setDoOutput(true);
                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(10000);

                    JSONObject json = new JSONObject();
                    json.put("title", title);
                    json.put("body", description);
                    json.put("status", status);
                    json.put("userId", 1);

                    byte[] data = json.toString().getBytes(
                            StandardCharsets.UTF_8);

                    try (OutputStream os = connection.getOutputStream()) {
                        os.write(data);
                    }

                    int responseCode = connection.getResponseCode();
                    connection.disconnect();

                    if (responseCode == 201) {
                        db.markTaskSynced(id);
                        success++;
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();

            } finally {
                if (cursor != null) cursor.close();
            }

            int finalSuccess = success;

            new android.os.Handler(
                    android.os.Looper.getMainLooper()).post(() -> {

                Toast.makeText(context,
                        finalSuccess + " task(s) synced successfully",
                        Toast.LENGTH_LONG).show();
            });

            executor.shutdown();
        });
    }
}
