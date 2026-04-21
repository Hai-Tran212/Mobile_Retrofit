package com.example.retrofit

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {
    private val TAG = "MainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called")
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        val mainView = findViewById<android.view.View>(R.id.main)
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
                insets
            }
        }

        val listView = findViewById<ListView>(R.id.productListView)
        if (listView == null) {
            Log.e(TAG, "ListView not found in layout!")
            return
        }

        Toast.makeText(this, "Fetching data...", Toast.LENGTH_SHORT).show()
        Log.d(TAG, "Starting network request to fakestoreapi.com...")

        RetrofitClient.instance.getProducts().enqueue(object : Callback<List<Product>> {
            override fun onResponse(call: Call<List<Product>>, response: Response<List<Product>>) {
                Log.d(TAG, "onResponse received. Code: ${response.code()}")
                if (response.isSuccessful) {
                    val products = response.body()
                    Log.d(TAG, "Success! Received ${products?.size ?: 0} products")
                    if (products.isNullOrEmpty()) {
                        Toast.makeText(this@MainActivity, "No products found", Toast.LENGTH_SHORT).show()
                    } else {
                        val productTitles = products.map { it.title }
                        val adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_list_item_1, productTitles)
                        listView.adapter = adapter
                        Toast.makeText(this@MainActivity, "Loaded ${products.size} products", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val errorMsg = "Error: ${response.code()} - ${response.message()}"
                    Log.e(TAG, errorMsg)
                    Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<List<Product>>, t: Throwable) {
                Log.e(TAG, "onFailure: ${t.message}", t)
                Toast.makeText(this@MainActivity, "Network Failure: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}