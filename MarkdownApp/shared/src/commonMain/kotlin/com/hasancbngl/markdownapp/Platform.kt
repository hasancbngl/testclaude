package com.hasancbngl.markdownapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
