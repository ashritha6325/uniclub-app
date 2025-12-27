package com.saveetha.clubeventmanagement

data class ClubData(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val membersCount: Int = 0,
    val iconRes: Int = 0, // drawable resource or URL if you use images
    val category: String = ""
)
