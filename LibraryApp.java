import java.util.Scanner;
import java.util.ArrayList;
import java.io.File;
import java.io.FileNotFoundException;

class Book {
    int id;
    String title, author;
    boolean available = true;
    int issuedTo = 0;
    int reservedBy = 0;

    Book(int id, String title, String author) {
        this.id = id;
        this.title = title;
        this.author = author;
    }

    void display() {
        System.out.println(id + " | " + title + " | " + author + " | "
                + (available ? "Available" : "Not Available"));
    }
}

// OCP: another fine policy can be added by implementing this interface.
interface FinePolicy {
    double calculateFine(int overdueDays);
}

class StandardFine implements FinePolicy {
    public double calculateFine(int overdueDays) {
        return overdueDays * 10;
    }
}

// SRP: this class handles library operations only.
class Library {
    ArrayList<Book> books = new ArrayList<Book>();
    FinePolicy finePolicy = new StandardFine();

    // Loads sample books from a text file when the application starts.
    int loadBooks(String fileName) {
        int loaded = 0;

        try {
            Scanner fileInput = new Scanner(new File(fileName));

            while (fileInput.hasNextLine()) {
                String line = fileInput.nextLine().trim();

                if (line.isEmpty() || line.startsWith("#"))
                    continue;

                String[] data = line.split("\\|");
                if (data.length != 5)
                    continue;

                try {
                    int id = Integer.parseInt(data[0].trim());
                    String title = data[1].trim();
                    String author = data[2].trim();
                    int issuedTo = Integer.parseInt(data[3].trim());
                    int reservedBy = Integer.parseInt(data[4].trim());

                    if (id <= 0 || title.isEmpty() || author.isEmpty()
                            || issuedTo < 0 || reservedBy < 0 || findBook(id) != -1)
                        continue;

                    Book b = new Book(id, title, author);
                    b.issuedTo = issuedTo;
                    b.reservedBy = reservedBy;
                    b.available = (issuedTo == 0 && reservedBy == 0);

                    books.add(b);
                    loaded++;
                } catch (NumberFormatException ex) {
                    // Skip a row if one of its number fields is invalid.
                }
            }

            fileInput.close();
        } catch (FileNotFoundException ex) {
            System.out.println("Dataset file not found: " + fileName);
            System.out.println("Starting with an empty library.");
        }

        return loaded;
    }

    void addBook(Book b) {
        if (findBook(b.id) != -1) {
            System.out.println("Book ID already exists.");
            return;
        }
        books.add(b);
        System.out.println("Book added.");
    }

    void viewBooks() {
        if (books.size() == 0) System.out.println("No books found.");
        for (int i = 0; i < books.size(); i++) books.get(i).display();
    }

    void updateBook(int id, String title, String author) {
        int i = findBook(id);
        if (i == -1) System.out.println("Book not found.");
        else {
            books.get(i).title = title;
            books.get(i).author = author;
            System.out.println("Book updated.");
        }
    }

    void deleteBook(int id) {
        int i = findBook(id);
        if (i == -1) {
            System.out.println("Book not found.");
            return;
        }
        if (books.get(i).issuedTo != 0 || books.get(i).reservedBy != 0) {
            System.out.println("Cannot delete an issued or reserved book.");
            return;
        }
        books.remove(i);
        System.out.println("Book deleted.");
    }

    void searchBook(String text) {
        boolean found = false;
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).title.toLowerCase().contains(text.toLowerCase())
                    || books.get(i).author.toLowerCase().contains(text.toLowerCase())) {
                books.get(i).display();
                found = true;
            }
        }
        if (!found) System.out.println("Book not found.");
    }

    void issueBook(int id, int memberId) {
        int i = findBook(id);
        if (i == -1) System.out.println("Book not found.");
        else if (books.get(i).issuedTo != 0) System.out.println("Book is already issued.");
        else if (books.get(i).reservedBy != 0 && books.get(i).reservedBy != memberId)
            System.out.println("Book is reserved for another member.");
        else {
            books.get(i).issuedTo = memberId;
            books.get(i).reservedBy = 0;
            books.get(i).available = false;
            System.out.println("Book issued successfully.");
        }
    }

    void reserveBook(int id, int memberId) {
        int i = findBook(id);
        if (i == -1) System.out.println("Book not found.");
        else if (books.get(i).reservedBy != 0) System.out.println("Book is already reserved.");
        else if (books.get(i).issuedTo == memberId) System.out.println("You already have this book.");
        else {
            books.get(i).reservedBy = memberId;
            if (books.get(i).issuedTo == 0) books.get(i).available = false;
            System.out.println("Book reserved.");
        }
    }

    void returnBook(int id, int overdueDays) {
        int i = findBook(id);
        if (i == -1 || books.get(i).issuedTo == 0) {
            System.out.println("No issued copy found.");
            return;
        }
        double fine = finePolicy.calculateFine(overdueDays);
        books.get(i).issuedTo = 0;
        if (books.get(i).reservedBy != 0) {
            books.get(i).available = false;
            System.out.println("Book returned and reserved for member " + books.get(i).reservedBy);
        } else {
            books.get(i).available = true;
            System.out.println("Book returned.");
        }
        System.out.println("Fine: Rs. " + fine);
    }

    int findBook(int id) {
        for (int i = 0; i < books.size(); i++)
            if (books.get(i).id == id) return i;
        return -1;
    }
}

public class LibraryApp {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Library lib = new Library();
        int loaded = lib.loadBooks("books.txt");
        System.out.println(loaded + " sample books loaded.");
        int choice;

        do {
            System.out.println("\n--- LIBRARY MANAGEMENT SYSTEM ---");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Update Book");
            System.out.println("4. Delete Book");
            System.out.println("5. Search Book");
            System.out.println("6. Issue Book");
            System.out.println("7. Return Book");
            System.out.println("8. Reserve Book");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Book ID: ");
                    int id = input.nextInt(); input.nextLine();
                    System.out.print("Title: ");
                    String title = input.nextLine();
                    System.out.print("Author: ");
                    String author = input.nextLine();
                    lib.addBook(new Book(id, title, author));
                    break;
                case 2:
                    lib.viewBooks();
                    break;
                case 3:
                    System.out.print("Book ID: ");
                    id = input.nextInt(); input.nextLine();
                    System.out.print("New title: ");
                    title = input.nextLine();
                    System.out.print("New author: ");
                    author = input.nextLine();
                    lib.updateBook(id, title, author);
                    break;
                case 4:
                    System.out.print("Book ID: ");
                    lib.deleteBook(input.nextInt());
                    break;
                case 5:
                    System.out.print("Enter title or author: ");
                    lib.searchBook(input.nextLine());
                    break;
                case 6:
                    System.out.print("Book ID: ");
                    id = input.nextInt();
                    System.out.print("Member ID: ");
                    lib.issueBook(id, input.nextInt());
                    break;
                case 7:
                    System.out.print("Book ID: ");
                    id = input.nextInt();
                    System.out.print("Overdue days (enter 0 if not overdue): ");
                    lib.returnBook(id, input.nextInt());
                    break;
                case 8:
                    System.out.print("Book ID: ");
                    id = input.nextInt();
                    System.out.print("Member ID: ");
                    lib.reserveBook(id, input.nextInt());
                    break;
                case 0:
                    System.out.println("Goodbye.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 0);

        input.close();
    }
}
