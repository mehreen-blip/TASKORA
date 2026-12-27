
package com.begi.taskora;

import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.PopupMenu;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.ContextMenu.ContextMenuInfo;
import android.widget.AdapterView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import android.view.ContextMenu;
import android.view.Menu;
import android.widget.AdapterView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;

public class DashboardActivity extends AppCompatActivity {

    TextView tvUserName;
    ListView listTasks;
    DrawerLayout drawerLayout;
    Toolbar toolbar;
    NavigationView navigationView;
    TabLayout tabLayout;

    DatabaseHelper databaseHelper;
    String userEmail;

    ArrayList<Task> allTasks = new ArrayList<>();
    ArrayList<Task> displayedTasks = new ArrayList<>();
    TaskAdapter adapter;

    String currentFilter = "All";
    Task selectedContextTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        databaseHelper = new DatabaseHelper(this);
        userEmail = getIntent().getStringExtra("email");

        tvUserName = findViewById(R.id.tvUserName);
        listTasks = findViewById(R.id.listTasks);
        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        navigationView = findViewById(R.id.navigationView);
        tabLayout = findViewById(R.id.tabLayout);

        String name = databaseHelper.getUserName(userEmail);
        tvUserName.setText("Hello, " + name + "!");

        setSupportActionBar(toolbar);

        toolbar.setNavigationOnClickListener(v ->
                drawerLayout.openDrawer(navigationView));

        // Set up tabs
        tabLayout.removeAllTabs();
        tabLayout.addTab(tabLayout.newTab().setText("All Tasks"));
        tabLayout.addTab(tabLayout.newTab().setText("Pending"));
        tabLayout.addTab(tabLayout.newTab().setText("Completed"));

        adapter = new TaskAdapter(this, displayedTasks,
                (view, task) -> showTaskPopup(view, task));

        listTasks.setAdapter(adapter);
        registerForContextMenu(listTasks);
        tabLayout.addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {
                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        if (tab.getPosition() == 0) {
                            currentFilter = "All";
                        } else if (tab.getPosition() == 1) {
                            currentFilter = "Pending";
                        } else {
                            currentFilter = "Completed";
                        }
                        filterTasks();
                    }

                    @Override
                    public void onTabUnselected(TabLayout.Tab tab) {
                    }

                    @Override
                    public void onTabReselected(TabLayout.Tab tab) {
                    }
                });

        findViewById(R.id.btnAddTask).setOnClickListener(v -> showAddTaskDialog());

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_dashboard) {
                drawerLayout.closeDrawers();
            } else if (id == R.id.nav_tasks) {
                tabLayout.getTabAt(0).select();
                drawerLayout.closeDrawers();
            } else if (id == R.id.nav_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                intent.putExtra("email", userEmail);
                startActivity(intent);
                drawerLayout.closeDrawers();

            } else if (id == R.id.nav_logout) {
                new SessionManager(this).logout();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                        Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            return true;
        });

        loadTasks();
    }

    private void showAddTaskDialog() {

        EditText inputTitle = new EditText(this);
        inputTitle.setHint("Task title");

        EditText inputDescription = new EditText(this);
        inputDescription.setHint("Task description");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 10, 40, 10);

        layout.addView(inputTitle);
        layout.addView(inputDescription);

        new AlertDialog.Builder(this)
                .setTitle("Create New Task")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String title = inputTitle.getText().toString().trim();
                    String description =
                            inputDescription.getText().toString().trim();

                    if (title.isEmpty()) {
                        Toast.makeText(this, "Enter a task title",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean saved = databaseHelper.addTask(
                            userEmail, title, description);

                    if (saved) {
                        Toast.makeText(this, "Task saved!",
                                Toast.LENGTH_SHORT).show();
                        loadTasks();
                    } else {
                        Toast.makeText(this, "Could not save task",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadTasks() {

        allTasks.clear();

        Cursor cursor = databaseHelper.getTasks(userEmail);

        if (cursor != null) {
            while (cursor.moveToNext()) {

                int id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id"));

                String title = cursor.getString(
                        cursor.getColumnIndexOrThrow("title"));

                String description = cursor.getString(
                        cursor.getColumnIndexOrThrow("description"));

                String status = cursor.getString(
                        cursor.getColumnIndexOrThrow("status"));

                allTasks.add(new Task(id, title, description, status));
            }

            cursor.close();
        }

        filterTasks();
    }

    private void filterTasks() {

        displayedTasks.clear();

        for (Task task : allTasks) {
            if (currentFilter.equals("All") ||
                    task.status.equalsIgnoreCase(currentFilter)) {
                displayedTasks.add(task);
            }
        }

        adapter.notifyDataSetChanged();
    }

    private void showTaskPopup(View view, Task task) {

        PopupMenu popup = new PopupMenu(this, view);

        if (task.status.equalsIgnoreCase("Pending")) {
            popup.getMenu().add("Mark as Completed");
        }

        popup.getMenu().add("Delete Task");

        popup.setOnMenuItemClickListener(item -> {

            if (item.getTitle().equals("Mark as Completed")) {

                databaseHelper.completeTask(task.id);
                Toast.makeText(this, "Task completed!",
                        Toast.LENGTH_SHORT).show();

            } else if (item.getTitle().equals("Delete Task")) {

                databaseHelper.deleteTask(task.id);
                Toast.makeText(this, "Task deleted!",
                        Toast.LENGTH_SHORT).show();
            }

            loadTasks();
            return true;
        });

        popup.show();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (databaseHelper != null && userEmail != null) {
            loadTasks();
        }
    }



    @Override
    public boolean onContextItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            databaseHelper.completeTask(selectedContextTask.id);
            Toast.makeText(this, "Task completed!", Toast.LENGTH_SHORT).show();
            loadTasks();
            return true;
        }

        if (item.getItemId() == 2) {
            databaseHelper.deleteTask(selectedContextTask.id);
            Toast.makeText(this, "Task deleted!", Toast.LENGTH_SHORT).show();
            loadTasks();
            return true;
        }

        return super.onContextItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }



    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);

        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) menuInfo;

        selectedContextTask = displayedTasks.get(info.position);

        menu.setHeaderTitle(selectedContextTask.title);

        if (selectedContextTask.status.equalsIgnoreCase("Pending")) {
            menu.add(0, 1, 0, "Mark as Completed");
        }

        menu.add(0, 2, 1, "Delete Task");
    }



    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_sync) {

            TaskSyncHelper.syncTasks(
                    this, databaseHelper, userEmail);

            return true;
        }
        if (id == R.id.action_refresh) {
            loadTasks();
            Toast.makeText(this, "Tasks refreshed!", Toast.LENGTH_SHORT).show();
            return true;
        }

        if (id == R.id.action_profile) {
            Intent intent = new Intent(this, ProfileActivity.class);
            intent.putExtra("email", userEmail);
            startActivity(intent);
            return true;
        }
        if (id == R.id.action_browser) {
            Intent intent = new Intent(this, WebViewActivity.class);
            startActivity(intent);
            return true;
        }
        if (id == R.id.action_logout) {
            new SessionManager(this).logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
