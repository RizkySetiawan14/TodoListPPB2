package com.example.todolistppb2.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todolistppb2.databinding.ItemListBinding
import com.example.todolistppb2.entity.List

class ListAdapter(
    private val dataset: MutableList<List>,
    private val events: ListItemEvents // Tambahan: Parameter events
) : RecyclerView.Adapter<ListAdapter.CustomViewHolder>() {

    // Tambahan: Interface untuk menangani klik dan hapus
    interface ListItemEvents {
        fun onDelete(item: List)
        fun onEdit(item: List)
    }

    inner class CustomViewHolder(
        val view: ItemListBinding
    ) : RecyclerView.ViewHolder(view.root) {

        fun bindData(data: List) {
            // Mapping data sesuai binding Rizky
            view.judul.text = data.judul
            view.Deskripsi.text = data.ket

            // Tambahan: Logic Delete (Long Click)
            view.root.setOnLongClickListener {
                events.onDelete(item = data)
                true
            }

            // Tambahan: Logic Edit (Click)
            view.root.setOnClickListener {
                events.onEdit(data)
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CustomViewHolder {
        val binding = ItemListBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )

        return CustomViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: CustomViewHolder,
        position: Int
    ) {
        val data = dataset[position]
        holder.bindData(data)
    }

    override fun getItemCount(): Int {
        return dataset.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateDataSet(newData: kotlin.collections.List<List>) {
        dataset.clear()
        dataset.addAll(newData)
        notifyDataSetChanged()
    }
}