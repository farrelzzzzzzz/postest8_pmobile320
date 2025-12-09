package com.farrel.post8_320

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.farrel.post8_320.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var bookAdapter: BookAdapter
    private lateinit var database: DatabaseReference
    private val dataList = mutableListOf<Book>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Firebase
        database = FirebaseDatabase.getInstance().getReference("books")

        // Adapter
        bookAdapter = BookAdapter(
            dataList,
            onDelete = { deleteBook(it) },
            onClick = { openEdit(it) },
            onCheckToggle = { book, state -> updateCheck(book, state) }
        )

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = bookAdapter

        binding.fabAddBooks.setOnClickListener {
            AddBookDialog(this, database).show()
        }

        loadData()
    }

    private fun loadData() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                dataList.clear()

                if (snapshot.exists()) {
                    for (data in snapshot.children) {
                        val item = data.getValue(Book::class.java)

                        if (item != null) {
                            item.id = data.key
                            dataList.add(item)
                        }
                    }
                }

                bookAdapter.notifyDataSetChanged()
                updateUI()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    private fun updateCheck(book: Book, state: Boolean) {
        database.child(book.id!!).child("isChecked").setValue(state)
    }

    private fun deleteBook(book: Book) {
        database.child(book.id!!).removeValue()
    }

    private fun openEdit(book: Book) {
        EditBookDialog(this, database, book).show()
    }

    private fun updateUI() {
        if (dataList.isEmpty()) {
            binding.rvBooks.visibility = View.GONE
            binding.emptyStateLayout.visibility = View.VISIBLE
        } else {
            binding.rvBooks.visibility = View.VISIBLE
            binding.emptyStateLayout.visibility = View.GONE
        }
    }
}
