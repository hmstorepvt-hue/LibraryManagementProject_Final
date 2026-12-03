import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// GUI for the Library Management System.
// It uses the Book, Library and FinePolicy classes from LibraryApp.java.
public class LibraryGUI extends JFrame {
    Library library = new Library();

    JTextField idField = new JTextField();
    JTextField titleField = new JTextField();
    JTextField authorField = new JTextField();
    JTextField memberField = new JTextField();
    JTextField overdueField = new JTextField("0");
    JTextField searchField = new JTextField(18);

    DefaultTableModel tableModel;
    JTable bookTable;
    JLabel messageLabel = new JLabel("Enter book details or choose an operation.");

    LibraryGUI() {
        setTitle("Library Management System");
        setSize(900, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTable(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        int loaded = library.loadBooks("books.txt");
        messageLabel.setText(loaded + " sample books loaded from books.txt.");
        refreshTable("");
    }

    JPanel createTopPanel() {
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel fields = new JPanel(new GridLayout(2, 5, 8, 5));
        fields.add(new JLabel("Book ID"));
        fields.add(new JLabel("Title"));
        fields.add(new JLabel("Author"));
        fields.add(new JLabel("Member ID"));
        fields.add(new JLabel("Overdue Days"));
        fields.add(idField);
        fields.add(titleField);
        fields.add(authorField);
        fields.add(memberField);
        fields.add(overdueField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addButton(buttons, "Add Book", () -> addBook());
        addButton(buttons, "Update Book", () -> updateBook());
        addButton(buttons, "Delete Book", () -> deleteBook());
        addButton(buttons, "Issue Book", () -> issueBook());
        addButton(buttons, "Return Book", () -> returnBook());
        addButton(buttons, "Reserve Book", () -> reserveBook());

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
        search.add(new JLabel("Search title/author:"));
        search.add(searchField);
        addButton(search, "Search", () -> searchBooks());
        addButton(search, "Show All", () -> refreshTable(""));
        addButton(search, "Clear Fields", () -> clearFields());

        JPanel lower = new JPanel(new BorderLayout());
        lower.add(buttons, BorderLayout.NORTH);
        lower.add(search, BorderLayout.SOUTH);

        top.add(fields, BorderLayout.NORTH);
        top.add(lower, BorderLayout.CENTER);
        return top;
    }

    JScrollPane createTable() {
        String[] columns = {"Book ID", "Title", "Author", "Status", "Issued To", "Reserved By"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookTable = new JTable(tableModel);
        bookTable.setRowHeight(24);
        return new JScrollPane(bookTable);
    }

    JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 10, 8, 10));
        bottom.add(messageLabel);
        return bottom;
    }

    void addButton(JPanel panel, String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> runAction(action));
        panel.add(button);
    }

    void runAction(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    int readNumber(JTextField field, String fieldName, boolean allowZero) {
        String value = field.getText().trim();
        int number;
        try {
            number = Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }

        if (allowZero && number < 0)
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        if (!allowZero && number <= 0)
            throw new IllegalArgumentException(fieldName + " must be greater than zero.");

        return number;
    }

    String readText(JTextField field, String fieldName) {
        String value = field.getText().trim();
        if (value.isEmpty())
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        return value;
    }

    void addBook() {
        int id = readNumber(idField, "Book ID", false);
        String title = readText(titleField, "Title");
        String author = readText(authorField, "Author");

        if (library.findBook(id) != -1)
            throw new IllegalArgumentException("This Book ID already exists.");

        library.addBook(new Book(id, title, author));
        refreshTable("");
        messageLabel.setText("Book added successfully.");
        clearEntryFields();
    }

    void updateBook() {
        int id = readNumber(idField, "Book ID", false);
        String title = readText(titleField, "Title");
        String author = readText(authorField, "Author");

        if (library.findBook(id) == -1)
            throw new IllegalArgumentException("Book ID not found.");

        library.updateBook(id, title, author);
        refreshTable("");
        messageLabel.setText("Book updated successfully.");
    }

    void deleteBook() {
        int id = readNumber(idField, "Book ID", false);
        int index = library.findBook(id);

        if (index == -1)
            throw new IllegalArgumentException("Book ID not found.");
        if (library.books.get(index).issuedTo != 0 || library.books.get(index).reservedBy != 0)
            throw new IllegalArgumentException("An issued or reserved book cannot be deleted.");

        library.deleteBook(id);
        refreshTable("");
        messageLabel.setText("Book deleted successfully.");
    }

    void searchBooks() {
        String text = readText(searchField, "Search text");
        refreshTable(text);
        messageLabel.setText("Showing search results for: " + text);
    }

    void issueBook() {
        int id = readNumber(idField, "Book ID", false);
        int memberId = readNumber(memberField, "Member ID", false);
        int index = library.findBook(id);

        if (index == -1)
            throw new IllegalArgumentException("Book ID not found.");
        Book book = library.books.get(index);
        if (book.issuedTo != 0)
            throw new IllegalArgumentException("This book is already issued.");
        if (book.reservedBy != 0 && book.reservedBy != memberId)
            throw new IllegalArgumentException("This book is reserved for another member.");

        library.issueBook(id, memberId);
        refreshTable("");
        messageLabel.setText("Book issued to member " + memberId + ".");
    }

    void returnBook() {
        int id = readNumber(idField, "Book ID", false);
        int overdueDays = readNumber(overdueField, "Overdue days", true);
        int index = library.findBook(id);

        if (index == -1 || library.books.get(index).issuedTo == 0)
            throw new IllegalArgumentException("No issued copy found for this Book ID.");

        double fine = library.finePolicy.calculateFine(overdueDays);
        library.returnBook(id, overdueDays);
        refreshTable("");
        messageLabel.setText("Book returned. Fine: Rs. " + fine);
        JOptionPane.showMessageDialog(this, "Book returned. Fine: Rs. " + fine);
    }

    void reserveBook() {
        int id = readNumber(idField, "Book ID", false);
        int memberId = readNumber(memberField, "Member ID", false);
        int index = library.findBook(id);

        if (index == -1)
            throw new IllegalArgumentException("Book ID not found.");
        Book book = library.books.get(index);
        if (book.reservedBy != 0)
            throw new IllegalArgumentException("This book is already reserved.");
        if (book.issuedTo == memberId)
            throw new IllegalArgumentException("You already have this book.");

        library.reserveBook(id, memberId);
        refreshTable("");
        messageLabel.setText("Book reserved for member " + memberId + ".");
    }

    void refreshTable(String searchText) {
        tableModel.setRowCount(0);
        for (int i = 0; i < library.books.size(); i++) {
            Book book = library.books.get(i);
            if (searchText.isEmpty()
                    || book.title.toLowerCase().contains(searchText.toLowerCase())
                    || book.author.toLowerCase().contains(searchText.toLowerCase())) {

                String status;
                if (book.issuedTo != 0) status = "Issued";
                else if (book.reservedBy != 0) status = "Reserved";
                else status = "Available";

                tableModel.addRow(new Object[] {
                        book.id, book.title, book.author, status,
                        book.issuedTo == 0 ? "-" : book.issuedTo,
                        book.reservedBy == 0 ? "-" : book.reservedBy
                });
            }
        }
    }

    void clearEntryFields() {
        idField.setText("");
        titleField.setText("");
        authorField.setText("");
        memberField.setText("");
        overdueField.setText("0");
    }

    void clearFields() {
        clearEntryFields();
        searchField.setText("");
        refreshTable("");
        messageLabel.setText("Fields cleared.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibraryGUI().setVisible(true));
    }
}
