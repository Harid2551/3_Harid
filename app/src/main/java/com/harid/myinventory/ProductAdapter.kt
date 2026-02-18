package com.harid.myinventory

import android.content.Context
import android.database.Cursor
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProductAdapter(
    private val context: Context,
    private var cursor: Cursor,
    private val dbHelper: DatabaseHelper
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvPriceQty: TextView = itemView.findViewById(R.id.tvPriceQty)
        val btnEdit: Button = itemView.findViewById(R.id.btnEdit)
        val btnDelete: Button = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        if (!cursor.moveToPosition(position)) return

        val id = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID))
        val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME))
        val price = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRICE))
        val qty = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_QTY))

        holder.tvName.text = name
        holder.tvPriceQty.text = "ราคา: $price | จำนวน: $qty"

        holder.btnDelete.setOnClickListener {
            dbHelper.deleteData(id)
            updateCursor(dbHelper.getAllData())
        }

        holder.btnEdit.setOnClickListener {
            // Callback to Activity to show edit dialog
            if (context is MainActivity) {
                context.showEditDialog(id, name, price, qty)
            }
        }
    }

    override fun getItemCount(): Int {
        return cursor.count
    }

    fun updateCursor(newCursor: Cursor) {
        cursor.close()
        cursor = newCursor
        notifyDataSetChanged()
    }
}
