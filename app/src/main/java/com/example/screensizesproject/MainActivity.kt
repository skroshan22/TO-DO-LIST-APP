package com.example.screensizesproject

import android.app.DatePickerDialog
import android.content.DialogInterface
import android.graphics.pdf.models.ListItem
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.File
import java.util.Calendar

class MainActivity : AppCompatActivity() {
    lateinit var item : EditText
    lateinit var addButton : Button
    lateinit var itemListView : ListView
    lateinit var editTimeValue : EditText


    var itemArrayList = ArrayList<String>()
    var fileHelper = FileHelperClass()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        item = findViewById(R.id.editText)
        addButton = findViewById(R.id.button)
        itemListView = findViewById(R.id.listView)
        editTimeValue = findViewById(R.id.editTextTime)

        itemArrayList = fileHelper.readData(this)

        var arrayAdapter = ArrayAdapter(this,android.R.layout.simple_list_item_1,android.R.id.text1,itemArrayList)

        itemListView.adapter = arrayAdapter


        addButton.setOnClickListener {
            var itemText : String = item.text.toString()

            var time = editTimeValue.text.toString()

            if (itemText == "" && time == ""){
                Toast.makeText(this@MainActivity,"Please enter valid time and todo value", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            var timeAddedValue = "$itemText: Complete By : $time"

            itemArrayList.add(timeAddedValue)
            item.setText(" ")
            editTimeValue.setText(" ")
            fileHelper.writeData(itemArrayList,applicationContext)
            arrayAdapter.notifyDataSetChanged()
        }

        editTimeValue.setOnClickListener {

            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog =
                DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedDate = "${selectedDay}/${selectedMonth + 1}/${selectedYear}"
                    editTimeValue.setText(selectedDate)
                }, year, month, day)

            datePickerDialog.show()

        }

        itemListView.setOnItemClickListener { parent, view, position, id ->
            val options = arrayOf("Edit", "Delete")
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Choose an action")
            builder.setItems(options) { dialog, which ->
                when (which) {
                    0 -> { // Edit
                        val currentItem = itemArrayList[position]
                        val parts = currentItem.split(": Complete By :")
                        val currentTask = parts[0].trim()
                        val currentTime = if (parts.size > 1) parts[1].trim() else ""

                        val editDialogView = layoutInflater.inflate(R.layout.edit_dialog_layout, null)
                        val editTask = editDialogView.findViewById<EditText>(R.id.editTask)
                        val editTime = editDialogView.findViewById<EditText>(R.id.editTime)

                        editTask.setText(currentTask)
                        editTime.setText(currentTime)

                        AlertDialog.Builder(this)
                            .setTitle("Edit Task")
                            .setView(editDialogView)
                            .setPositiveButton("Save") { _, _ ->
                                val newTask = editTask.text.toString()
                                val newTime = editTime.text.toString()
                                val updatedItem = "$newTask: Complete By : $newTime"
                                itemArrayList[position] = updatedItem
                                arrayAdapter.notifyDataSetChanged()
                                fileHelper.writeData(itemArrayList, applicationContext)
                            }
                            .setNegativeButton("Cancel", null)
                            .show()
                    }
                    1 -> { // Delete
                        itemArrayList.removeAt(position)
                        arrayAdapter.notifyDataSetChanged()
                        fileHelper.writeData(itemArrayList, applicationContext)
                    }
                }
            }
            builder.show()


        }
    }
}