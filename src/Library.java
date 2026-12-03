import java.util.ArrayList;

public class Library {

    private ArrayList<LibraryBranch> branches = new ArrayList<>();
    private ArrayList<Member> members = new ArrayList<>();

    public void addBranch(LibraryBranch branch){

        if(branch == null){
            throw new IllegalArgumentException("A branch can't be null!");
        }

        if(branches.contains(branch)){
            throw new IllegalArgumentException("Branch is already in library.");
        }

        branches.add(branch);
    }

    public void registerMember(Member member) {

        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
        }

        if(members.contains(member)){
            throw new IllegalArgumentException("Member is already registered.");
        }

        members.add(member);
    }

    private boolean isItemInLibrary(LibraryItem item) {

        for (LibraryBranch branch : branches) {
            if (branch.getItems().contains(item)) {
                return true;
            }
        }

        return false;
    }

    public void addItemToBranch(LibraryBranch branch, LibraryItem item) {

        if (branch == null || item == null) {
            throw new IllegalArgumentException("Branch or item can't be null.");
        }

        if (!branches.contains(branch)) {
            throw new IllegalArgumentException("Branch does not belong to this library.");
        }

        if (isItemInLibrary(item)) {
            throw new IllegalArgumentException("Item already belongs to a branch.");
        }

        branch.addItem(item);
    }

    public Reservation reserve(Member member, Reservable thingToReserve) {

        if (member == null || thingToReserve == null) {
            throw new IllegalArgumentException("Member or resource cannot be null.");
        }

        if (!members.contains(member)) {
            throw new IllegalStateException("Member is not registered in library.");
        }

       if(thingToReserve instanceof LibraryItem) {

           LibraryItem item = (LibraryItem) thingToReserve;

           if (!isItemInLibrary(item)) {
               throw new IllegalArgumentException("Item does not belong to this branch.");
           }

           if (!item.isAvailable()) {
               throw new IllegalStateException("The item is unavailable!");
           }

           if (member.getBorrowingHistory().getActiveLoanCount() >= member.getBorrowingLimit()) {
               throw new IllegalStateException("This member has reached the borrowing limit");
           }

           Reservation reservation = new Reservation(member, item);
           Loan loan = new Loan(member, item);

           item.reserve(reservation);
           member.getBorrowingHistory().addLoan(loan);
           item.markBorrowed();

           return reservation;
       }
       else if(thingToReserve instanceof StudyRoom){

           StudyRoom room = (StudyRoom) thingToReserve;

           Reservation reservation = new Reservation(member, room);
           room.reserve(reservation);

           return reservation;
       }

        throw new IllegalArgumentException("Invalid thing to reserve!");
    }
    
    public void cancelReservation(Reservation reservation){

        if (reservation == null) {
            throw new IllegalArgumentException("Reservation cannot be null.");
        }

        Reservable thingToReserve = reservation.getThingToReserve();
        Member member = reservation.getMember();

        if(reservation.getThingToReserve() instanceof LibraryItem){
            LibraryItem item = (LibraryItem) thingToReserve;

            if(!item.getReservations().contains(reservation)){
                throw new IllegalArgumentException("Reservation not found.");
            }

            Loan matchingLoan = null;

            for(Loan loan : member.getBorrowingHistory().getActiveLoans()){

                if(loan.getItem() == item){
                    matchingLoan = loan;
                    break;
                }
            }

            if(matchingLoan == null){
                throw new IllegalArgumentException("No active loans were found for this item.");
            }

            item.cancelReservation(reservation);
            matchingLoan.returnItem();
            item.markReturned();
        }
        else if(reservation.getThingToReserve() instanceof StudyRoom){
            StudyRoom room = (StudyRoom) thingToReserve;
            room.cancelReservation(reservation);
        }
        else{
            throw new IllegalArgumentException("Invalid reservation to cancel!");
        }

    }

    public double returnItem(Loan loan){

        if(loan == null){
            throw new IllegalArgumentException("The loan can not be null!");
        }

        Member member = loan.getMember();

        if(!members.contains(member)){
            throw new IllegalArgumentException("Member is not registered in the library!");
        }

        if (!member.getBorrowingHistory().getLoans().contains(loan)) {
            throw new IllegalArgumentException("This loan does not belong to the member's borrowing history!");
        }

        if(loan.isReturned()){
            throw new IllegalArgumentException("The item has already been returned.");
        }

        LibraryItem item = loan.getItem();

        for (Reservation reservation : item.getReservations()) {
            if (reservation.getMember() == member &&
                    reservation.getThingToReserve() == item) {

                item.cancelReservation(reservation);
                break;
            }
        }

        loan.returnItem();
        loan.getItem().markReturned();

        return loan.calculateLateFee();
    }

    public void transferItem(LibraryBranch source, LibraryBranch destination, int itemId){

        if(source == null || destination == null){
            throw new IllegalArgumentException("Branches can not be null!");
        }

        LibraryItem item = source.findItemById(itemId);

        if(destination == source){
            throw new IllegalStateException("Item is already in the branch.");
        }

        if(!branches.contains(destination) || !branches.contains(source)){
            throw new IllegalArgumentException("One of the branches is not registered in the library.");
        }

        if(item == null){
            throw new IllegalArgumentException("The item does not exist in the source branch.");
        }

        if(!item.isAvailable()){
            throw new IllegalStateException("The item is currently borrowed, it can't be transferred");
        }

        source.removeItem(item);
        destination.addItem(item);
    }

    public ArrayList<Loan> getOverdueLoans() {
        ArrayList<Loan> overdueLoans = new ArrayList<>();

        for (Member member : members) {
            for (Loan loan : member.getBorrowingHistory().getLoans()) {
                if (loan.isOverdue()) {
                    overdueLoans.add(loan);
                }
            }
        }

        return overdueLoans;
    }
}

