public class Main {
    public static void main(String[] args){

        Library library = new Library();

        LibraryBranch downtown = new LibraryBranch("Downtown");
        LibraryBranch nasrCity = new LibraryBranch("Nasr City");

        library.addBranch(downtown);
        library.addBranch(nasrCity);

        Book book = new Book("abc", "A1");
        Magazine magazine = new Magazine("abc", "B2");
        DVD dvd = new DVD("abc", "C3");


        Reservation reservation;

    }
}
