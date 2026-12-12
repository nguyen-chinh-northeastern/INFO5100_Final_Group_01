import os
from docx import Document
from docx.shared import Pt

def merge_java_to_word(source_dir, output_filename):
    # Initialize a new Word document
    doc = Document()
    
    # Walk through the directory and its subdirectories
    for root, dirs, files in os.walk(source_dir):
        # Sort files alphabetically for a clean, predictable order
        for file in sorted(files):
            if file.endswith(".java"):
                file_path = os.path.join(root, file)
                
                # Add the file name (or relative path) as a Heading
                relative_path = os.path.relpath(file_path, source_dir)
                doc.add_heading(relative_path, level=1)
                
                # Read the Java file content
                with open(file_path, 'r', encoding='utf-8', errors='replace') as java_file:
                    code_content = java_file.read()
                
                # Add the code to a paragraph and apply a monospaced font
                p = doc.add_paragraph()
                run = p.add_run(code_content)
                run.font.name = 'Consolas'
                run.font.size = Pt(9.5)
                
                # Add a page break so the next file starts on a fresh page
                doc.add_page_break()

    # Save the final Word document
    doc.save(output_filename)
    print(f"Successfully merged Java files into '{output_filename}'")

if __name__ == "__main__":
    # Path to your folder containing .java files
    TARGET_DIRECTORY = r"C:\Users\rmacc\OneDrive\Desktop\INFO5100_Final_Group_01"
    OUTPUT_DOC = "Merged_Java_Code_Main.docx"
    
    merge_java_to_word(TARGET_DIRECTORY, OUTPUT_DOC)
