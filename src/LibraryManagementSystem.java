import java.util.ArrayList;
import java.util.Scanner;

class InvalidGenreException extends Exception{

    public InvalidGenreException(String message){
        super(message);
    }
}
class BookNotFoundException extends Exception{

    public BookNotFoundException(String message){
        super(message);
    }
}
enum Genre{
    FICTION("Fictional Story"),
    NON_FICTION("Non-fictional Story"),
    SCIENCE("Scientific Content"),
    HISTORY("History Events"),
    TECHNOLOGY("Technology Related");

    private final String description;

    Genre(String description) {
        this.description= description;
    }

    public String getDescription(){
        return description;
    }

    public static Genre validateGenre(String genre) throws InvalidGenreException{
        try{
            return Genre.valueOf(genre.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidGenreException("Invalid Genre: " + genre + ". Valid Genres: FICTION,NON_FICTION,SCIENCE,HISTORY,TECHNOLOGY");
        }
    }
}

interface Borrowable{
    void borrowBook() throws BookNotFoundException;
    void returnBook() throws BookNotFoundException;
}


abstract class Book{

    private final Integer bookId;

    private final String title;

    private final String author;

    private final Genre genre;

    private Boolean isBorrowed;

    private static Integer bookIdCounter = 1000;

    public Book(String title,String author, Genre genre) {
        this.bookId = bookIdCounter++;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.isBorrowed = false;

    }

    public Integer getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public Boolean getIsBorrowed() {
        return isBorrowed;
    }

    public void setIsBorrowed(Boolean isBorrowed) {
        this.isBorrowed = isBorrowed;
    }

    public void displayBook(){
        String sb = "Book ID: " + bookId +
                ", Title: " + title +
                ", Author: " + author +
                ", Genre: " + genre +
                " -  " + genre.getDescription() +
                ", Status: " + (isBorrowed ? "Borrowed" : "Available");
        System.out.println(sb);
    }
}
class PhysicalBook extends Book implements Borrowable{
    public PhysicalBook(String title, String author, Genre genre) {
        super(title, author, genre);
    }

    public void borrowBook() throws BookNotFoundException{
        if(!getIsBorrowed()) {
            setIsBorrowed(true);
            System.out.println(getTitle()+ " has been borrowed");
        }else{
            throw new BookNotFoundException(getTitle()+" is already borrowed");
        }
    }
    public void returnBook() throws BookNotFoundException{
        if(getIsBorrowed()) {
            setIsBorrowed(false);
            System.out.println(getTitle()+ " has been return");
        }else{
            throw new BookNotFoundException(getTitle()+" was not borrowed.");
        }
    }
}

class EBook extends Book implements Borrowable {
    public EBook(String title, String author, Genre genre) {
        super(title, author, genre);
    }

    public void borrowBook(){
        System.out.println(getTitle()+ "(E-Book) has been downloaded.");
    }

    public void returnBook(){
        System.out.println(getTitle()+ "(E-Book) does not need to be returned.");
    }
}

class Library {
    private final ArrayList<Book> books = new ArrayList<>();

    private final ArrayList<String> activityLog = new ArrayList<>();

    public void addBook(Book book) {
        books.add(book);
        activityLog.add("Added Book: " + book.getTitle() + "(ID: " + book.getBookId() + ")");
        System.out.println("Book added successfully.");
    }

    public void displayBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available in the library.");
        } else {
            for (Book book : books) {
                book.displayBook();
            }
        }
    }

    public void borrowBook(Integer bookId) throws BookNotFoundException {
        for (Book book : books) {
            if (book.getBookId().equals(bookId)) {
                if (book instanceof Borrowable) {
                    ((Borrowable) book).borrowBook();
                    activityLog.add("Borrow Book ID: " + bookId);
                    return;
                }
            }
        }
        throw new BookNotFoundException("Book with ID " + bookId +"not found.");
    }

    public void returnBook(Integer bookId) throws BookNotFoundException {
        for (Book book : books) {
            if (book.getBookId().equals(bookId)) {
                if (book instanceof Borrowable) {
                    ((Borrowable) book).returnBook();
                    activityLog.add("Returned Book ID: " + bookId);
                    return;
                }
            }
        }
        throw new BookNotFoundException("Book with ID " + bookId +"not found.");
    }

    public void displayActivityLog() {
    if(activityLog.isEmpty()) {
        System.out.println("No activities recorded. ");
    }else{
        System.out.println("/nLibrary Activity Log: ");
        for(String log : activityLog) {
            System.out.println(log);
        }
    }
  }
}

public class LibraryManagementSystem {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Library library = new Library();

        while(true){
            System.out.println("/nLibrary Management System");
            System.out.println("1. Add physical Book");
            System.out.println("2. Add E-Book");
            System.out.println("3. Display Books");
            System.out.println("4. Borrow a Book");
            System.out.println("5. Return a Book");
            System.out.println("6. view Activity Log");
            System.out.println("7.Exist");
            System.out.println("Enter choice: ");
            int choice = Integer.parseInt(scanner.nextLine());

            try{
                switch(choice) {
                    case 1:
                        System.out.println("Enter book title: ");
                        String title = scanner.nextLine();
                        System.out.println("Enter author name: ");
                        String author = scanner.nextLine();
                        System.out.println("Enter genre: ");
                        Genre genre = Genre.validateGenre(scanner.nextLine());
                        library.addBook(new PhysicalBook(title,author,genre));
                        break;


                    case 2:
                        System.out.println("Enter book title: ");
                        String eTitle = scanner.nextLine();
                        System.out.println("Enter author name: ");
                        String eAuthor = scanner.nextLine();
                        System.out.println("Enter genre: ");
                        Genre eGenre = Genre.validateGenre(scanner.nextLine());
                        library.addBook(new EBook(eTitle,eAuthor,eGenre));
                        break;


                    case 3:
                        library.displayBooks();
                        break;

                    case 4:
                        System.out.println("enter Book ID to borrow: ");
                        library.borrowBook(Integer.parseInt(scanner.nextLine()));
                        break;

                    case 5:
                        System.out.println("enter Book ID to return: ");
                        library.returnBook(Integer.parseInt(scanner.nextLine()));
                        break;

                    case 6:
                        library.displayActivityLog();

                    case 7:
                        System.out.println("Exiting Library System.");
                        scanner.close();
                        System.exit(0);

                    default:
                        System.out.println("Invalid choice! Try again");

                }

            } catch (InvalidGenreException | BookNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }

        }
    }
}

