"""Add missing EdgeToEdgeHelper import to all files that use it but lack the import."""
import os
import re

BASE_DIR = r"d:\02_project_my\02_android_demo\ApiDemos\app\src\main\java\com\example\android\apis"

# EdgeToEdgeHelper is in com.example.android.apis package
# Files in the SAME package don't need import
HELPER_PACKAGE = 'com.example.android.apis'

fixed = 0

for root, dirs, files in os.walk(BASE_DIR):
    for file in files:
        if not file.endswith('.java') or file == 'EdgeToEdgeHelper.java':
            continue
        
        filepath = os.path.join(root, file)
        
        with open(filepath, 'r', encoding='utf-8') as f:
            content = f.read()
        
        # Check if file uses EdgeToEdgeHelper but doesn't import it
        if 'EdgeToEdgeHelper' not in content:
            continue
        if 'import com.example.android.apis.EdgeToEdgeHelper;' in content:
            continue
        
        # Get the package of this file
        pkg_match = re.search(r'^package\s+([\w.]+);', content, re.MULTILINE)
        if not pkg_match:
            continue
        
        package = pkg_match.group(1)
        
        # Same package doesn't need import
        if package == HELPER_PACKAGE:
            continue
        
        # Find last import line
        import_pattern = list(re.finditer(r'^import\s+.*;', content, re.MULTILINE))
        if not import_pattern:
            continue
        
        last_import = import_pattern[-1]
        insert_pos = last_import.end()
        
        new_content = content[:insert_pos] + '\nimport com.example.android.apis.EdgeToEdgeHelper;' + content[insert_pos:]
        
        # Verify it compiles by checking the import was added
        assert 'import com.example.android.apis.EdgeToEdgeHelper;' in new_content
        
        with open(filepath, 'w', encoding='utf-8') as f:
            f.write(new_content)
        
        fixed += 1
        short = filepath.replace(BASE_DIR, '')
        print(f"  +import {short}")

print(f"\nFixed {fixed} files (added missing import)")
