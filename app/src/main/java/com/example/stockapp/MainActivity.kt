package com.example.stockapp

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stockapp.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var adapter: ProductAdapter
    private var productList: List<Product> = ArrayList()
    private var fullProductList: List<Product> = ArrayList() // Copy of full list for filtering

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        databaseHelper = DatabaseHelper(this)

        setupRecyclerView()
        loadProducts()
        setupSearch()

        binding.btnAdd.setOnClickListener {
            // Scale Animation
            it.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100).withEndAction {
                it.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start()
                addProduct()
            }.start()
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filter(text: String) {
        val filteredList = ArrayList<Product>()
        for (item in fullProductList) {
            if (item.name.lowercase().contains(text.lowercase())) {
                filteredList.add(item)
            }
        }
        productList = filteredList
        adapter.updateList(productList)
    }

    private fun addProduct() {
        val name = binding.etName.text.toString()
        val quantityStr = binding.etQuantity.text.toString()

        if (name.isNotEmpty() && quantityStr.isNotEmpty()) {
            val quantity = quantityStr.toInt()
            val product = Product(name = name, quantity = quantity)
            val id = databaseHelper.insert(product)

            if (id > 0) {
                Toast.makeText(this, "Produit ajouté", Toast.LENGTH_SHORT).show()
                binding.etName.text?.clear()
                binding.etQuantity.text?.clear()
                loadProducts()
            } else {
                Toast.makeText(this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupRecyclerView() {
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ProductAdapter(productList,
            onEditClick = { product -> showUpdateDialog(product) }
        )
        binding.recyclerView.adapter = adapter

        // Swipe to Delete
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.adapterPosition
                val productToDelete = adapter.getItemAt(position)
                
                // Temporarily delete from list logic? 
                // Better: Delete from DB, then show Undo.
                deleteProductWithUndo(productToDelete)
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                // Draw Red background and Trash icon
                val itemView = viewHolder.itemView
                val background = ColorDrawable(Color.RED)
                val icon = ContextCompat.getDrawable(this@MainActivity, android.R.drawable.ic_menu_delete)!!
                // Set bounds
                background.setBounds(itemView.right + dX.toInt(), itemView.top, itemView.right, itemView.bottom)
                
                val iconMargin = (itemView.height - icon.intrinsicHeight) / 2
                val iconTop = itemView.top + (itemView.height - icon.intrinsicHeight) / 2
                val iconBottom = iconTop + icon.intrinsicHeight
                val iconLeft = itemView.right - iconMargin - icon.intrinsicWidth
                val iconRight = itemView.right - iconMargin
                
                icon.setBounds(iconLeft, iconTop, iconRight, iconBottom)

                background.draw(c)
                icon.draw(c)
                
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }
        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.recyclerView)
    }

    private fun deleteProductWithUndo(product: Product) {
        databaseHelper.delete(product.id)
        loadProducts() // Refresh list

        Snackbar.make(binding.recyclerView, "${product.name} supprimé", Snackbar.LENGTH_LONG)
            .setAction("Annuler") {
                databaseHelper.insert(product) // Re-insert with same details (ID handles itself mostly or DB auto-increment so it gets new ID but same data)
                // Note: If you want exact ID restore, you need logic for that, but simply re-adding is usually expected for "Undo" in simple apps.
                loadProducts()
            }
            .show()
    }

    private fun loadProducts() {
        fullProductList = databaseHelper.getAll()
        productList = fullProductList
        // If we have search text, re-filter
        val searchText = binding.etSearch.text.toString()
        if (searchText.isNotEmpty()){
            filter(searchText)
        } else {
            adapter.updateList(productList)
        }
        binding.recyclerView.scheduleLayoutAnimation()
    }

    private fun showUpdateDialog(product: Product) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_update_product, null)
        val etUpdateName = dialogView.findViewById<TextInputEditText>(R.id.etUpdateName)
        val etUpdateQuantity = dialogView.findViewById<TextInputEditText>(R.id.etUpdateQuantity)

        etUpdateName.setText(product.name)
        etUpdateQuantity.setText(product.quantity.toString())

        AlertDialog.Builder(this)
            .setTitle("Modifier Produit")
            .setView(dialogView)
            .setPositiveButton("Mettre à jour") { dialog, _ ->
                val newName = etUpdateName.text.toString()
                val newQuantityStr = etUpdateQuantity.text.toString()

                if (newName.isNotEmpty() && newQuantityStr.isNotEmpty()) {
                    val newQuantity = newQuantityStr.toInt()
                    val updatedProduct = product.copy(name = newName, quantity = newQuantity)
                    val rows = databaseHelper.update(updatedProduct)
                    if (rows > 0) {
                        Toast.makeText(this, "Produit mis à jour", Toast.LENGTH_SHORT).show()
                        loadProducts()
                    } else {
                        Toast.makeText(this, "Erreur mise à jour", Toast.LENGTH_SHORT).show()
                    }
                }
                dialog.dismiss()
            }
            .setNegativeButton("Annuler") { dialog, _ ->
                dialog.dismiss()
            }
            .create()
            .show()
    }
}
