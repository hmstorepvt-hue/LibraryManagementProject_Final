LIBRARY MANAGEMENT SYSTEM - FINAL VERSION

FILES:
1. LibraryApp.java  - Backend classes and library operations.
2. LibraryGUI.java  - Simple Java Swing graphical interface.
3. books.txt        - Sample dataset loaded when the application starts.

HOW TO RUN:
1. Keep all three files in the same folder.
2. Open a terminal in that folder.
3. Compile:
   javac LibraryApp.java LibraryGUI.java
4. Start the graphical application:
   java LibraryGUI

DATA STRUCTURE:
The application stores books in an ArrayList<Book>. ArrayList is Java's
resizable list and is similar to vector in C++. It grows when books are
added, so there is no fixed book limit in the program.

DATASET FORMAT:
Each line in books.txt uses this format:
BookID|Title|Author|IssuedToMemberID|ReservedByMemberID

Use 0 for IssuedToMemberID or ReservedByMemberID when the book has no such status.
Lines beginning with # are comments and are ignored.

SAMPLE DATA:
- 9 books are available.
- 2 books are already issued (member IDs 101 and 103).
- 1 book is reserved (member ID 102).

The application reads books.txt when it starts. Changes made during a session
are held in memory and are not saved back to books.txt. To restore the sample
data, close and restart the application.

VALIDATION:
- Book ID and Member ID must be positive whole numbers.
- Title and Author cannot be empty.
- Overdue days must be zero or a positive whole number.
- Duplicate book IDs are not loaded or accepted.
