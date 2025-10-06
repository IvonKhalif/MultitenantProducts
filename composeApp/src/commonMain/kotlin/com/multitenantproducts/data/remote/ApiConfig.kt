package com.multitenantproducts.data.remote

/**
 * API Configuration
 * Contains base URL and user ID for API requests
 */
object ApiConfig {
    const val BASE_URL = "https://multitenant-apis-production.up.railway.app"
    
    const val USER_ID = "cmg1scnlm0008apatcalg2ce3"
    
    // API Endpoints
    fun getAllProductsUrl() = "/products/$USER_ID"
    fun getProductUrl(productId: Int) = "/products/$USER_ID/$productId"
    fun createProductUrl() = "/products/$USER_ID"
    fun updateProductUrl(productId: Int) = "/products/$USER_ID/$productId"
    fun deleteProductUrl(productId: Int) = "/products/$USER_ID/$productId"
}
