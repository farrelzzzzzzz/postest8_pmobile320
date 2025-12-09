package com.farrel.post8_320

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DatabaseReference
import com.farrel.post8_320.databinding.ItemBookBinding

class BookAdapter(
    private var list: MutableList<Book>,
    private val onDelete: (Book) -> Unit,
    private val onClick: (Book) -> Unit,
    private val onCheckToggle: (Book, Boolean) -> Unit
) : RecyclerView.Adapter<BookAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemBookBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBookBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]
        val b = holder.binding

        b.tvTitle.text = item.title
        b.tvDesc.text = item.desc
        b.tvDate.text = item.releaseDate

        // Set icon checklist sesuai status
        if (item.isChecked) {
            b.imgCheck.setImageResource(R.drawable.baseline_check_box_24)
        } else {
            b.imgCheck.setImageResource(R.drawable.baseline_check_box_outline_blank_24)
        }

        // Toggle ketika dipencet
        b.imgCheck.setOnClickListener {
            val newState = !item.isChecked
            item.isChecked = newState                // update state lokal
            onCheckToggle(item, newState)            // update Firebase

            // Sort list: unchecked tetap di atas, checked ke bawah
            list.sortWith(compareBy { it.isChecked })
            notifyDataSetChanged()
        }


        b.btnDelete.setOnClickListener {
            onDelete(item)
        }

        // Card klik → edit
        b.root.setOnClickListener {
            onClick(item)
        }
    }

    fun updateList(newList: List<Book>) {
        list = newList.toMutableList()
        notifyDataSetChanged()
    }
}
