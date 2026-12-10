#!/usr/bin/env python3
""Remove duplicate onTrimMemory overload in MainActivity.kt.""
import os

TARGET = "app/src/main/java/rocks/gorjan/gokixp/MainActivity.kt"
DUPLICATE_BLOCK = """
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= android.content.ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            try {
                com.bumptech.glide.Glide.get(this).clearMemory()
            } catch (_: Exception) {
            }
        }
    }
"""

with open(TARGET, "r", encoding="utf-8") as f:
    src = f.read()

assert DUPLICATE_BLOCK in src, "Duplicate onTrimMemory block not found"
src = src.replace(DUPLICATE_BLOCK, "", 1)

with open(TARGET, "w", encoding="utf-8") as f:
    f.write(src)

if os.path.exists("apply_xp_overhaul.py"):
    os.remove("apply_xp_overhaul.py")
print("Removed duplicate onTrimMemory successfully.")
