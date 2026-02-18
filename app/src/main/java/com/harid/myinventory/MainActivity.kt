package com.harid.myinventory

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var etName: EditText
    private lateinit var etPrice: EditText
    private lateinit var etQty: EditText
    private lateinit var btnAdd: Button
    private lateinit var recyclerView: RecyclerView
    private lateinit var db: DatabaseHelper
    private var adapter: ProductAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = DatabaseHelper(this)

        etName = findViewById(R.id.etName)
        etPrice = findViewById(R.id.etPrice)
        etQty = findViewById(R.id.etQty)
        btnAdd = findViewById(R.id.btnAdd)
        recyclerView = findViewById(R.id.recyclerView)

        recyclerView.layoutManager = LinearLayoutManager(this)
        
        loadData()

        btnAdd.setOnClickListener {
            val name = etName.text.toString()
            val priceStr = etPrice.text.toString()
            val qtyStr = etQty.text.toString()

            if (name.isNotEmpty() && priceStr.isNotEmpty() && qtyStr.isNotEmpty()) {
                val price = priceStr.toInt()
                val qty = qtyStr.toInt()
                
                val success = db.insertData(name, price, qty)
                if (success) {
                    Toast.makeText(this, "เพิ่มสินค้าสำเร็จ", Toast.LENGTH_SHORT).show()
                    clearInputs()
                    loadData()
                } else {
                    Toast.makeText(this, "เกิดข้อผิดพลาดในการเพิ่มสินค้า", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadData() {
        val cursor = db.getAllData()
        if (adapter == null) {
            adapter = ProductAdapter(this, cursor, db)
            recyclerView.adapter = adapter
        } else {
            adapter?.updateCursor(cursor)
        }
    }

    private fun clearInputs() {
        etName.text.clear()
        etPrice.text.clear()
        etQty.text.clear()
    }

    fun showEditDialog(id: String, name: String, price: Int, qty: Int) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_edit_product, null)
        val etEditName = dialogView.findViewById<EditText>(R.id.etEditName)
        val etEditPrice = dialogView.findViewById<EditText>(R.id.etEditPrice)
        val etEditQty = dialogView.findViewById<EditText>(R.id.etEditQty)

        etEditName.setText(name)
        etEditPrice.setText(price.toString())
        etEditQty.setText(qty.toString())

        AlertDialog.Builder(this)
            .setTitle("แก้ไขสินค้า")
            .setView(dialogView)
            .setPositiveButton("บันทึก") { _, _ ->
                val newName = etEditName.text.toString()
                val newPrice = etEditPrice.text.toString().toIntOrNull() ?: price
                val newQty = etEditQty.text.toString().toIntOrNull() ?: qty

                db.updateData(id, newName, newPrice, newQty)
                loadData()
                Toast.makeText(this, "แก้ไขข้อมูลสำเร็จ", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }
}
