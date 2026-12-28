package com.example.lab15

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView

class MyCursorAdapter(
    private val db: Db,
    private val records: MutableList<Record>
) : RecyclerView.Adapter<MyCursorAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val text: TextView = itemView.findViewById(R.id.textViewListItem)
        val butdel: Button = itemView.findViewById(R.id.deleteButton)
        val butedit: Button = itemView.findViewById(R.id.editButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item, parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int = records.size

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        holder.text.text = records[position].name

        // ---------- DELETE ----------
        holder.butdel.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val record = records[pos]
            db.delete(record.id)
            records.removeAt(pos)
            notifyItemRemoved(pos)
            notifyItemRangeChanged(pos, records.size - pos)
            Toast.makeText(
                holder.itemView.context, "row deleted from the db id=${record.id}",
                Toast.LENGTH_LONG
            ).show()
        }

        // ---------- UPDATE ----------
        holder.butedit.setOnClickListener {
            val pos = holder.bindingAdapterPosition
            if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
            val record = records[pos]
            val context = holder.itemView.context

            val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog, null)
            val edit2 = dialogView.findViewById<EditText>(R.id.editTextChangeDBRecord)
            edit2.setText(record.name)

            val dialog = AlertDialog.Builder(context)
            dialog.setMessage("Enter new value:")
            dialog.setTitle("Changing the item")
            dialog.setView(dialogView)
            dialog.setNeutralButton("OK") { dialogInterface, _ ->
                val newName = edit2.text.toString()
                db.update(record.id, newName)
                record.name = newName
                notifyItemChanged(pos)
                Toast.makeText(context, "row edited, id=${record.id}", Toast.LENGTH_LONG).show()
                dialogInterface.dismiss()
            }
            dialog.setIcon(R.mipmap.ic_launcher_round)
            dialog.create().show()
        }
    }

    // ---------- INSERT: новая запись в конец списка ----------
    fun addRecord(record: Record) {
        records.add(record)
        notifyItemInserted(records.size - 1)
    }
}