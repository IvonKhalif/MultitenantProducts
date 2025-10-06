package com.multitenantproducts.data.remote

import com.multitenantproducts.data.remote.dto.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

class ApiService(private val client: HttpClient) {

    suspend fun getAllProducts(
        page: Int = 1,
        limit: Int = 100
    ): Result<ProductsResponse> {
        return try {
            val response = client.get("${ApiConfig.BASE_URL}${ApiConfig.getAllProductsUrl()}") {
                parameter("page", page)
                parameter("limit", limit)
            }
            
            if (response.status.isSuccess()) {
                Result.success(response.body<ProductsResponse>())
            } else {
                Result.failure(Exception("HTTP ${response.status.value}: ${response.bodyAsText()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getProduct(productId: Int): Result<ProductDto> {
        return try {
            val response = client.get("${ApiConfig.BASE_URL}${ApiConfig.getProductUrl(productId)}")
            
            if (response.status.isSuccess()) {
                Result.success(response.body<ProductDto>())
            } else {
                Result.failure(Exception("HTTP ${response.status.value}: ${response.bodyAsText()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createProduct(request: CreateProductRequest): Result<ProductDto> {
        return try {
            val response = client.post("${ApiConfig.BASE_URL}${ApiConfig.createProductUrl()}") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            if (response.status.isSuccess()) {
                Result.success(response.body<ProductDto>())
            } else {
                Result.failure(Exception("HTTP ${response.status.value}: ${response.bodyAsText()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProduct(productId: Int, request: UpdateProductRequest): Result<ProductDto> {
        return try {
            val response = client.put("${ApiConfig.BASE_URL}${ApiConfig.updateProductUrl(productId)}") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            
            if (response.status.isSuccess()) {
                Result.success(response.body<ProductDto>())
            } else {
                Result.failure(Exception("HTTP ${response.status.value}: ${response.bodyAsText()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: Int): Result<Unit> {
        return try {
            val response = client.delete("${ApiConfig.BASE_URL}${ApiConfig.deleteProductUrl(productId)}")
            
            if (response.status.isSuccess()) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("HTTP ${response.status.value}: ${response.bodyAsText()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
