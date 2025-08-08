package com.pucetec.timeformed.repository

import com.pucetec.timeformed.model.domain.User
import com.pucetec.timeformed.model.dto.UserRequest
import com.pucetec.timeformed.model.mapper.UserMapper
import com.pucetec.timeformed.network.ApiClient

class UserRepository {

    private val api = ApiClient.apiService

    // Para login
    suspend fun getAllUsers(): List<User> {
        val responseList = api.getAllUsers()
        return responseList.map { UserMapper.fromResponse(it) }
    }

    // Para registro
    suspend fun registerUser(request: UserRequest): User {
        val response = api.registerUser(request)
        return UserMapper.fromResponse(response)
    }
}
