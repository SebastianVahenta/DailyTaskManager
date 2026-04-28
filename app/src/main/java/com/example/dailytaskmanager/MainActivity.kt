package com.example.dailytaskmanager

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var editTaskTitle: EditText
    private lateinit var buttonPickDate: Button
    private lateinit var buttonPickTime: Button
    private lateinit var buttonAddTask: Button
    private lateinit var buttonSortDeadline: Button
    private lateinit var buttonSortStatus: Button
    private lateinit var textSelectedDeadline: TextView
    private lateinit var recyclerTask: RecyclerView

    private val taskList = mutableListOf<Task>()
    private lateinit var taskAdapter: TaskAdapter

    private var selectedDate = ""
    private var selectedTime = ""
    private var taskIdCounter = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupRecyclerView()
        setupButtonActions()
    }

    private fun initViews() {
        editTaskTitle = findViewById(R.id.editTaskTitle)
        buttonPickDate = findViewById(R.id.buttonPickDate)
        buttonPickTime = findViewById(R.id.buttonPickTime)
        buttonAddTask = findViewById(R.id.buttonAddTask)
        buttonSortDeadline = findViewById(R.id.buttonSortDeadline)
        buttonSortStatus = findViewById(R.id.buttonSortStatus)
        textSelectedDeadline = findViewById(R.id.textSelectedDeadline)
        recyclerTask = findViewById(R.id.recyclerTask)
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            taskList,
            onTaskChecked = { position, isChecked ->
                if (position >= 0 && position < taskList.size) {
                    taskList[position].isDone = isChecked
                    taskAdapter.notifyItemChanged(position)
                }
            },
            onTaskDeleted = { position ->
                if (position >= 0 && position < taskList.size) {
                    taskList.removeAt(position)
                    taskAdapter.notifyItemRemoved(position)
                    Toast.makeText(this, "Tugas berhasil dihapus", Toast.LENGTH_SHORT).show()
                }
            }
        )

        recyclerTask.layoutManager = LinearLayoutManager(this)
        recyclerTask.adapter = taskAdapter
    }

    private fun setupButtonActions() {
        buttonPickDate.setOnClickListener {
            showDatePicker()
        }

        buttonPickTime.setOnClickListener {
            showTimePicker()
        }

        buttonAddTask.setOnClickListener {
            addTask()
        }

        buttonSortDeadline.setOnClickListener {
            sortByDeadline()
        }

        buttonSortStatus.setOnClickListener {
            sortByStatus()
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                selectedDate = String.format(
                    "%02d/%02d/%04d",
                    selectedDay,
                    selectedMonth + 1,
                    selectedYear
                )
                updateDeadlineText()
            },
            year,
            month,
            day
        )

        datePickerDialog.show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()

        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val timePickerDialog = TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute)
                updateDeadlineText()
            },
            hour,
            minute,
            true
        )

        timePickerDialog.show()
    }

    private fun updateDeadlineText() {
        if (selectedDate.isNotEmpty() && selectedTime.isNotEmpty()) {
            textSelectedDeadline.text = "Deadline: $selectedDate $selectedTime"
        } else if (selectedDate.isNotEmpty()) {
            textSelectedDeadline.text = "Tanggal: $selectedDate"
        } else if (selectedTime.isNotEmpty()) {
            textSelectedDeadline.text = "Jam: $selectedTime"
        }
    }

    private fun addTask() {
        val title = editTaskTitle.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(this, "Nama tugas tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Tanggal deadline belum dipilih", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedTime.isEmpty()) {
            Toast.makeText(this, "Jam deadline belum dipilih", Toast.LENGTH_SHORT).show()
            return
        }

        val newTask = Task(
            id = taskIdCounter,
            title = title,
            deadlineDate = selectedDate,
            deadlineTime = selectedTime,
            isDone = false
        )

        taskList.add(newTask)
        taskAdapter.notifyItemInserted(taskList.size - 1)

        taskIdCounter++
        editTaskTitle.text.clear()
        selectedDate = ""
        selectedTime = ""
        textSelectedDeadline.text = "Deadline belum dipilih"

        Toast.makeText(this, "Tugas berhasil ditambahkan", Toast.LENGTH_SHORT).show()
    }

    private fun sortByDeadline() {
        taskList.sortWith(compareBy<Task> { convertDateForSorting(it.deadlineDate) }.thenBy { it.deadlineTime })
        taskAdapter.notifyDataSetChanged()

        Toast.makeText(this, "Diurutkan berdasarkan deadline", Toast.LENGTH_SHORT).show()
    }

    private fun sortByStatus() {
        taskList.sortBy { it.isDone }
        taskAdapter.notifyDataSetChanged()

        Toast.makeText(this, "Diurutkan berdasarkan status", Toast.LENGTH_SHORT).show()
    }

    private fun convertDateForSorting(date: String): String {
        val parts = date.split("/")

        if (parts.size != 3) {
            return date
        }

        val day = parts[0]
        val month = parts[1]
        val year = parts[2]

        return "$year$month$day"
    }
}