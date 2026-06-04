"""Batch add EdgeToEdgeHelper.enable(this) to all remaining Activities."""
import os
import re

BASE_DIR = r"d:\02_project_my\02_android_demo\ApiDemos\app\src\main\java\com\example\android\apis"

# Classes that already have EdgeToEdgeHelper (don't modify)
ALREADY_DONE = {
    'GraphicsActivity', 'Controls1', 'ControlsMaterialLight',
    'HelloWorld', 'TranslucentBarsActivity', 'ApiDemos',
}

# Skip these (base classes that we adapted, or special cases)
SKIP = set()

# Files that should NOT be modified (special cases)
SKIP_FILES = {
    'CameraPreview.java',  # Uses FLAG_FULLSCREEN, special case
}

processed = 0
skipped = 0
errors = 0

def needs_import(content):
    """Check if file needs the EdgeToEdgeHelper import."""
    return 'EdgeToEdgeHelper' not in content

def add_import(content, package):
    """Add EdgeToEdgeHelper import if needed."""
    if 'EdgeToEdgeHelper' in content:
        return content
    
    # Find the last import line
    import_pattern = re.compile(r'^import\s+', re.MULTILINE)
    imports = list(import_pattern.finditer(content))
    
    if not imports:
        return content
    
    last_import = imports[-1]
    insert_pos = last_import.end()
    
    # Calculate the appropriate import path
    if package == 'com.example.android.apis':
        # Same package, no import needed
        return content
    
    import_line = '\nimport com.example.android.apis.EdgeToEdgeHelper;'
    return content[:insert_pos] + import_line + content[insert_pos:]

def process_file(filepath):
    global processed, skipped, errors
    
    filename = os.path.basename(filepath)
    if filename in SKIP_FILES:
        skipped += 1
        return
    
    with open(filepath, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Skip if already has EdgeToEdgeHelper
    if 'EdgeToEdgeHelper' in content:
        skipped += 1
        return
    
    # Skip if not an Activity
    if not re.search(r'extends\s+(Activity|ListActivity|PreferenceActivity)\b', content):
        skipped += 1
        return
    
    # Extract package
    pkg_match = re.search(r'package\s+([\w.]+);', content)
    package = pkg_match.group(1) if pkg_match else ''
    
    # Find the class name
    class_match = re.search(r'class\s+(\w+)\s+extends\s+(Activity|ListActivity|PreferenceActivity)', content)
    if not class_match:
        skipped += 1
        return
    
    class_name = class_match.group(1)
    
    # Skip base classes we already adapted
    if class_name in ALREADY_DONE:
        skipped += 1
        return
    
    modified = False
    new_content = content
    
    # Strategy 1: Find setContentView(R.layout.xxx) or setContentView(view) and add after
    # Pattern: setContentView(...) followed by optional newline/whitespace then }
    lines = content.split('\n')
    
    # Find onCreate method
    in_onCreate = False
    brace_count = 0
    set_content_view_line = -1
    
    for i, line in enumerate(lines):
        stripped = line.strip()
        
        # Detect onCreate method
        if 'void onCreate' in stripped or 'onCreate(' in stripped:
            in_onCreate = True
            brace_count = 0
            continue
        
        if in_onCreate:
            # Count braces to track method body
            brace_count += stripped.count('{') - stripped.count('}')
            
            # Find setContentView
            if 'setContentView' in stripped:
                set_content_view_line = i
                # Find the end of this statement (semicolon)
                if ';' not in stripped:
                    # Multi-line, look ahead
                    for j in range(i + 1, min(i + 5, len(lines))):
                        if ';' in lines[j]:
                            set_content_view_line = j
                            break
                
                # Insert EdgeToEdgeHelper after the setContentView line
                indent = len(line) - len(line.lstrip())
                indent_str = ' ' * indent if indent > 0 else '        '
                
                insert_line = f'{indent_str}// Enable edge-to-edge: content draws behind system bars'
                insert_line2 = f'{indent_str}EdgeToEdgeHelper.enable(this);'
                
                insert_idx = set_content_view_line + 1
                lines.insert(insert_idx, '')
                lines.insert(insert_idx + 1, insert_line2)
                lines.insert(insert_idx + 1, insert_line)
                
                modified = True
                break
            
            # If we exit onCreate method body, stop
            if brace_count <= 0 and set_content_view_line >= 0:
                break
    
    if not modified:
        # Strategy 2: For ListActivity or no setContentView, add after super.onCreate()
        lines = content.split('\n')
        in_onCreate = False
        brace_count = 0
        
        for i, line in enumerate(lines):
            stripped = line.strip()
            
            if 'void onCreate' in stripped or 'onCreate(' in stripped:
                in_onCreate = True
                brace_count = 0
                continue
            
            if in_onCreate:
                brace_count += stripped.count('{') - stripped.count('}')
                
                if 'super.onCreate' in stripped and ';' in stripped:
                    indent = len(line) - len(line.lstrip())
                    indent_str = ' ' * indent if indent > 0 else '        '
                    
                    insert_line = f'{indent_str}// Enable edge-to-edge: content draws behind system bars'
                    insert_line2 = f'{indent_str}EdgeToEdgeHelper.enable(this);'
                    
                    lines.insert(i + 1, insert_line2)
                    lines.insert(i + 1, insert_line)
                    lines.insert(i + 1, '')
                    modified = True
                    break
        
        if modified:
            new_content = '\n'.join(lines)
    else:
        new_content = '\n'.join(lines)
    
    if not modified:
        skipped += 1
        return
    
    # Add import if needed
    new_content = add_import(new_content, package)
    
    with open(filepath, 'w', encoding='utf-8') as f:
        f.write(new_content)
    
    processed += 1
    short_path = filepath.replace(BASE_DIR, '')
    print(f"  [{class_name}] {short_path}")

# Walk through all directories
for root, dirs, files in os.walk(BASE_DIR):
    for file in files:
        if file.endswith('.java') and not file.endswith('EdgeToEdgeHelper.java'):
            filepath = os.path.join(root, file)
            process_file(filepath)

print(f"\n=== Summary ===")
print(f"Processed (added EdgeToEdge): {processed}")
print(f"Skipped (already done / base class): {skipped}")
print(f"Errors: {errors}")
