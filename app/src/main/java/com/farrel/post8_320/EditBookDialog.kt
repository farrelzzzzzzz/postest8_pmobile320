package com.farrel.post8_320

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import com.farrel.post8_320.databinding.DialogEditBookBinding
import com.google.firebase.database.DatabaseReference

class EditBookDialog(
    context: Context,
    private val ref: DatabaseReference,
    private val book: Book
) : Dialog(context) {

    private lateinit var bind: DialogEditBookBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        bind = DialogEditBookBinding.inflate(layoutInflater)
        setContentView(bind.root)

        setCancelable(true)
        window?.setBackgroundDrawableResource(android.R.color.transparent)

        val width = (context.resources.displayMetrics.widthPixels * 0.9).toInt() // 90% layar
        val height = WindowManager.LayoutParams.WRAP_CONTENT
        window?.setLayout(width, height)

        // isi data lama
        bind.etTitle.setText(book.title)
        bind.etDescription.setText(book.desc)
        bind.etDeadline.setText(book.releaseDate)

        // tombol simpan
        bind.btnSave.setOnClickListener {
            saveChanges()
        }

        // tombol batal
        bind.btnCancel.setOnClickListener {
            dismiss()
        }
    }

    private fun saveChanges() {
        val newTitle = bind.etTitle.text.toString()
        val newDesc = bind.etDescription.text.toString()
        val newDate = bind.etDeadline.text.toString()

        if (newTitle.isEmpty()) {
            Toast.makeText(context, "Judul tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        val id = book.id
        if (id == null) {
            Toast.makeText(context, "ID buku tidak ditemukan!", Toast.LENGTH_SHORT).show()
            return
        }

        val updatedBook = Book(
            id = id,
            title = newTitle,
            desc = newDesc,
            releaseDate = newDate,
            isChecked = book.isChecked // checklist tidak berubah
        )

        ref.child(id).setValue(updatedBook)
            .addOnSuccessListener {
                Toast.makeText(context, "Berhasil diperbarui!", Toast.LENGTH_SHORT).show()
                dismiss()
            }
            .addOnFailureListener {
                Toast.makeText(context, "Gagal: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
