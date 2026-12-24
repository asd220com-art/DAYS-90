package com.alaatech.days90

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : Activity() {

    private lateinit var container: LinearLayout
    private val habits = mutableListOf<Habit>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                100
            )
        }

        habits.addAll(HabitStore.load(this))
        showScreen()
    }

    private fun showScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 30, 24, 24)
            setBackgroundColor(0xFF101827.toInt())
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }

        val title = TextView(this).apply {
            text = "90 DAYS"
            textSize = 30f
            gravity = Gravity.CENTER
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 15, 0, 25)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "رحلتك نحو نسخة أفضل من نفسك"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(0xFFB8C5D8.toInt())
        }
        root.addView(subtitle)

        val addButton = Button(this).apply {
            text = "＋ إضافة عادة جديدة"
            setOnClickListener { addHabit() }
        }
        root.addView(addButton)

        val scroll = ScrollView(this)
        container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }
        scroll.addView(container)
        root.addView(
            scroll,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(root)
        refreshHabits()
    }

    private fun refreshHabits() {
        container.removeAllViews()

        if (habits.isEmpty()) {
            val empty = TextView(this).apply {
                text = "ابدأ رحلتك بإضافة أول عادة 🌱"
                textSize = 18f
                gravity = Gravity.CENTER
                setTextColor(0xFFFFFFFF.toInt())
                setPadding(10, 60, 10, 60)
            }
            container.addView(empty)
        }

        habits.forEach { habit ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(20, 18, 20, 18)
                setBackgroundColor(0xFF1E2B40.toInt())
            }

            val name = TextView(this).apply {
                text = habit.name
                textSize = 20f
                setTextColor(0xFFFFFFFF.toInt())
            }
            card.addView(name)

            val done = CheckBox(this).apply {
                text = "أنجزت العادة اليوم"
                isChecked = habit.completed
                setTextColor(0xFFFFFFFF.toInt())
                setOnCheckedChangeListener { _, checked ->
                    habit.completed = checked
                    save()
                }
            }
            card.addView(done)

            val reminder = CheckBox(this).apply {
                text = "تفعيل التذكير"
                isChecked = habit.reminderEnabled
                setTextColor(0xFFFFFFFF.toInt())
                setOnCheckedChangeListener { _, checked ->
                    habit.reminderEnabled = checked
                    if (checked) {
                        ReminderScheduler.schedule(this@MainActivity, habit)
                    } else {
                        ReminderScheduler.cancel(this@MainActivity, habit.id)
                    }
                    save()
                }
            }
            card.addView(reminder)

            val timeButton = Button(this).apply {
                text = String.format(
                    "وقت التذكير: %02d:%02d",
                    habit.reminderHour,
                    habit.reminderMinute
                )
                setOnClickListener {
                    TimePickerDialog(
                        this@MainActivity,
                        { _, hour, minute ->
                            habit.reminderHour = hour
                            habit.reminderMinute = minute
                            if (habit.reminderEnabled) {
                                ReminderScheduler.schedule(this@MainActivity, habit)
                            }
                            save()
                            refreshHabits()
                        },
                        habit.reminderHour,
                        habit.reminderMinute,
                        true
                    ).show()
                }
            }
            card.addView(timeButton)

            val daysButton = Button(this).apply {
                text = "اختيار أيام التذكير"
                setOnClickListener { chooseDays(habit) }
            }
            card.addView(daysButton)

            val editButton = Button(this).apply {
                text = "تعديل اسم العادة"
                setOnClickListener { editHabit(habit) }
            }
            card.addView(editButton)

            val deleteButton = Button(this).apply {
                text = "حذف العادة"
                setOnClickListener { deleteHabit(habit) }
            }
            card.addView(deleteButton)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 15, 0, 15)
            container.addView(card, params)
        }
    }

    private fun addHabit() {
        val input = EditText(this).apply {
            hint = "اسم العادة"
        }

        AlertDialog.Builder(this)
            .setTitle("إضافة عادة")
            .setView(input)
            .setPositiveButton("إضافة") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    val id = (habits.maxOfOrNull { it.id } ?: 0) + 1
                    habits.add(Habit(id, name))
                    save()
                    refreshHabits()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun editHabit(habit: Habit) {
        val input = EditText(this).apply {
            setText(habit.name)
        }

        AlertDialog.Builder(this)
            .setTitle("تعديل العادة")
            .setView(input)
            .setPositiveButton("حفظ") { _, _ ->
                val name = input.text.toString().trim()
                if (name.isNotEmpty()) {
                    habit.name = name
                    save()
                    refreshHabits()
                }
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun deleteHabit(habit: Habit) {
        AlertDialog.Builder(this)
            .setTitle("حذف العادة")
            .setMessage("هل تريد حذف ${habit.name}؟")
            .setPositiveButton("حذف") { _, _ ->
                ReminderScheduler.cancel(this, habit.id)
                habits.remove(habit)
                save()
                refreshHabits()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun chooseDays(habit: Habit) {
        val labels = arrayOf(
            "الأحد", "الإثنين", "الثلاثاء", "الأربعاء",
            "الخميس", "الجمعة", "السبت"
        )

        val selected = BooleanArray(7) { index ->
            (index + 1) in habit.reminderDays
        }

        AlertDialog.Builder(this)
            .setTitle("أيام التذكير")
            .setMultiChoiceItems(labels, selected) { _, which, checked ->
                selected[which] = checked
            }
            .setPositiveButton("حفظ") { _, _ ->
                habit.reminderDays = selected.indices
                    .filter { selected[it] }
                    .map { it + 1 }
                    .toSet()

                if (habit.reminderEnabled) {
                    ReminderScheduler.schedule(this, habit)
                }
                save()
                refreshHabits()
            }
            .setNegativeButton("إلغاء", null)
            .show()
    }

    private fun save() {
        HabitStore.save(this, habits)
    }
}
