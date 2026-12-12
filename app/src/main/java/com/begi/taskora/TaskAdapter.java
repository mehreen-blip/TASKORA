
package com.begi.taskora;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.ArrayList;

public class TaskAdapter extends BaseAdapter {

    Context context;
    ArrayList<Task> tasks;
    LayoutInflater inflater;

    public interface OnTaskMenuClick {
        void onMenuClick(View view, Task task);
    }

    OnTaskMenuClick listener;

    public TaskAdapter(Context context, ArrayList<Task> tasks,
                       OnTaskMenuClick listener) {
        this.context = context;
        this.tasks = tasks;
        this.listener = listener;
        inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return tasks.size();
    }

    @Override
    public Object getItem(int position) {
        return tasks.get(position);
    }

    @Override
    public long getItemId(int position) {
        return tasks.get(position).id;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View view = convertView;

        if (view == null) {
            view = inflater.inflate(R.layout.item_task, parent, false);
        }

        Task task = tasks.get(position);

        TextView title = view.findViewById(R.id.tvTaskTitle);
        TextView description = view.findViewById(R.id.tvTaskDescription);
        TextView status = view.findViewById(R.id.tvTaskStatus);
        ImageButton menu = view.findViewById(R.id.btnTaskMenu);

        title.setText(task.title);
        description.setText(task.description);
        status.setText(task.status);

        menu.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMenuClick(v, task);
            }
        });
        view.setLongClickable(true);
        return view;
    }
}
