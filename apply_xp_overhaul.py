import os
p = 'app/src/main/java/rocks/gorjan/gokixp/MainActivity.kt'
lines = open(p, encoding='utf-8').readlines()
start = next(i for i, l in enumerate(lines) if 'Glide.get(this).clearMemory()' in l) - 4
assert 'override fun onTrimMemory' in lines[start]
del lines[start:start + 10]
open(p, 'w', encoding='utf-8').writelines(lines)
os.remove('apply_xp_overhaul.py')
print('OK')
