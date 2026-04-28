package com.example.dailytaskmanager

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private val taskList: MutableList<Task>,
    private val onTaskChecked: (Int, Boolean) -> Unit,
    private val onTaskDeleted: (Int) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val checkTask: CheckBox = itemView.findViewById(R.id.checkTask)
        val textTaskTitle: TextView = itemView.findViewById(R.id.textTaskTitle)
        val textTaskDeadline: TextView = itemView.findViewById(R.id.textTaskDeadline)
        val buttonDelete: ImageButton = itemView.findViewById(R.id.buttonDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)

        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]

        // Matikan listener dulu agar tidak terpanggil saat RecyclerView melakukan refresh
        holder.checkTask.setOnCheckedChangeListener(null)

        holder.textTaskTitle.text = task.title
        holder.textTaskDeadline.text = "Deadline: ${task.deadlineDate} ${task.deadlineTime}"
        holder.checkTask.isChecked = task.isDone

        if (task.isDone) {
            holder.textTaskTitle.paintFlags =
                holder.textTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.textTaskTitle.paintFlags =
                holder.textTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.checkTask.setOnCheckedChangeListener { _, isChecked ->
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                onTaskChecked(currentPosition, isChecked)
            }
        }

        holder.buttonDelete.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition

            if (currentPosition != RecyclerView.NO_POSITION) {
                onTaskDeleted(currentPosition)
            }
        }
    }

    override fun getItemCount(): Int {
        return taskList.size
    }
}