package com.example.myapplication

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.database.FirebaseDatabase

data class EntryItem(val text1: String = "", val text2: String = "")

class EntryAdapter(context: Context, entries: List<EntryItem>) :
    ArrayAdapter<EntryItem>(context, R.layout.row_entry, entries) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context).inflate(R.layout.row_entry, parent, false)
        val entry = getItem(position)
        val txtText1 = view.findViewById<TextView>(R.id.txtText1)
        val txtText2 = view.findViewById<TextView>(R.id.txtText2)
        txtText1.text = entry?.text1 ?: ""
        txtText2.text = entry?.text2 ?: ""
        return view
    }
}

class MainActivity : ComponentActivity() {

    private lateinit var editText1: EditText
    private lateinit var editText2: EditText
    private lateinit var btnSubmit: Button
    private lateinit var btnView: Button
    private lateinit var listView: ListView

    private val databaseUrl = "https://my-application2-258e4-default-rtdb.firebaseio.com/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editText1 = findViewById(R.id.editText1)
        editText2 = findViewById(R.id.editText2)
        btnSubmit = findViewById(R.id.btnSubmit)
        btnView = findViewById(R.id.btnView)
        listView = findViewById(R.id.listView)

        val databaseRef = FirebaseDatabase.getInstance(databaseUrl).getReference("entries")

        btnSubmit.setOnClickListener {
            val t1 = editText1.text.toString().trim()
            val t2 = editText2.text.toString().trim()

            if (t1.isEmpty() || t2.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val entryId = databaseRef.push().key ?: return@setOnClickListener
            val entryMap = mapOf("text1" to t1, "text2" to t2)

            databaseRef.child(entryId).setValue(entryMap)
                .addOnSuccessListener {
                    Toast.makeText(this, "Saved successfully", Toast.LENGTH_SHORT).show()
                    editText1.text.clear()
                    editText2.text.clear()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }

        btnView.setOnClickListener {
            databaseRef.get().addOnSuccessListener { snapshot ->
                val displayList = mutableListOf<EntryItem>()
                if (snapshot.exists()) {
                    for (child in snapshot.children) {
                        val t1 = child.child("text1").getValue(String::class.java) ?: ""
                        val t2 = child.child("text2").getValue(String::class.java) ?: ""
                        displayList.add(EntryItem(t1, t2))
                    }
                }

                if (displayList.isEmpty()) {
                    listView.adapter = null
                    Toast.makeText(this, "No records found", Toast.LENGTH_SHORT).show()
                } else {
                    val adapter = EntryAdapter(this, displayList)
                    listView.adapter = adapter
                }
            }.addOnFailureListener { e ->
                Toast.makeText(this, "Error loading records: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
