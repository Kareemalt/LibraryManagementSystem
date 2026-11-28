import java.util.ArrayList;

public class Library {

    private ArrayList<LibraryBranch> branches = new ArrayList<>();
    private ArrayList<Member> members = new ArrayList<>();

    public void addBranch(LibraryBranch branch){
        branches.add(branch);
    }

    public void registerMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null.");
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

        throw new IllegalArgumentException("Invalid reservation to cancel!");
    }
}

