package com.suthi.productmanagement2

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.suthi.productmanagement2.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var dbHelper: ProductDbHelper
    private lateinit var productAdapter: ProductAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "จัดการสินค้า"

        dbHelper = ProductDbHelper(this)

        binding.recyclerViewProducts.layoutManager = LinearLayoutManager(this)
        productAdapter = ProductAdapter(
            emptyList(),
            onItemClick = { product -> showProductDetail(product) },
            onEditClick = { product -> editProduct(product) },
            onDeleteClick = { product -> deleteProduct(product) }
        )
        binding.recyclerViewProducts.adapter = productAdapter

        binding.fabAddProduct.setOnClickListener {
            openAddProductActivity()
        }

        loadProducts()
    }
    private fun openAddProductActivity() {
        val intent = Intent(this, AddEditProductActivity::class.java)
        startActivityForResult(intent, REQUEST_ADD_PRODUCT)
    }
    private fun loadProducts() {
        val products = dbHelper.getAllProducts()
        productAdapter.updateProducts(products)

        if (products.isEmpty()) {
        }
    }
    private fun showProductDetail(product: Product) {
        val intent = Intent(this, ProductDetailActivity::class.java)
        intent.putExtra("product_id", product.id)
        startActivity(intent)
    }
    private fun editProduct(product: Product) {
        val intent = Intent(this, AddEditProductActivity::class.java)
        intent.putExtra("product_id", product.id) // ส่ง ID ไปเพื่อบอกว่าเป็นการแก้ไข
        startActivityForResult(intent, REQUEST_EDIT_PRODUCT)
    }
    private fun deleteProduct(product: Product) {
        android.app.AlertDialog.Builder(this)
            .setTitle("ลบสินค้า")
            .setMessage("คุณแน่ใจว่าต้องการลบ ${product.name}?")
            .setPositiveButton("ลบ") { dialog, which ->
                dbHelper.deleteProduct(product.id)
                loadProducts()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    // รับค่าผลลัพธ์กลับมาจากหน้า Add/Edit Activity เพื่อรีเฟรชหน้าจอ
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            if (requestCode == REQUEST_ADD_PRODUCT || requestCode == REQUEST_EDIT_PRODUCT) {
                loadProducts() // โหลดข้อมูลใหม่เมื่อมีการเพิ่มหรือแก้ไขสำเร็จ
            }
        }
    }

    companion object {
        const val REQUEST_ADD_PRODUCT = 1
        const val REQUEST_EDIT_PRODUCT = 2
    }
}