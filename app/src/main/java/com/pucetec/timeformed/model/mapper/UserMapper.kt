package com.pucetec.timeformed.model.mapper

import com.pucetec.timeformed.model.domain.User
import com.pucetec.timeformed.model.dto.UserResponse

object UserMapper {
    fun fromResponse(response: UserResponse): User {
        return User(
            id = response.id,
            name = response.name,
            email = response.email,
            age = response.age
        )
    }
}
