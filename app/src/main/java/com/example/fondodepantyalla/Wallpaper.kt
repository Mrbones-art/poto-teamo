package com.example.fondodepantyalla

data class Wallpaper(
    val id: String,
    val url: String,
    val title: String,
    val isLocal: Boolean = false
)

val sampleWallpapers = listOf(
    Wallpaper("1", "https://images.unsplash.com/photo-1477346611705-65d1883cee1e?auto=format&fit=crop&q=80&w=1000", "Mountain Peak"),
    Wallpaper("2", "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&q=80&w=1000", "Yosemite Valley"),
    Wallpaper("3", "https://images.unsplash.com/photo-1501785888041-af3ef285b470?auto=format&fit=crop&q=80&w=1000", "Swiss Alps"),
    Wallpaper("4", "https://images.unsplash.com/photo-1500382017468-9049fed747ef?auto=format&fit=crop&q=80&w=1000", "Lush Field"),
    Wallpaper("5", "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?auto=format&fit=crop&q=80&w=1000", "Foggy Forest"),
    Wallpaper("6", "https://images.unsplash.com/photo-1441974231531-c6227db76b6e?auto=format&fit=crop&q=80&w=1000", "Sunlit Woods"),
    Wallpaper("7", "https://images.unsplash.com/photo-1447752875215-b2761acb3c5d?auto=format&fit=crop&q=80&w=1000", "Nature Path"),
    Wallpaper("8", "https://images.unsplash.com/photo-1472214103451-9374bd1c798e?auto=format&fit=crop&q=80&w=1000", "Sunset Valley")
)
