import java.util.ArrayList;

//delegates everything to catalog

public class LibraryBranch {

    private final String branchName;
    private final Catalog<LibraryItem> catalog;

    LibraryBranch(String branchName){

        if(branchName == null || branchName.isBlank()){
            throw new IllegalArgumentException("Branch name can not be empty.");
        }

        this.branchName = branchName;
        this.catalog = new Catalog<>();
    }

    public String getBranchName() {
        return branchName;
    }

    public void addItem(LibraryItem item) {
        catalog.addItem(item);
    }

    public void removeItem(LibraryItem item) {
        catalog.removeItem(item);
    }

    public void removeItem(int id) {
        catalog.removeItem(id);
    }

    public LibraryItem findItemById(int id){
        return catalog.findById(id);
    }

    public void updateItemDetails(int id, String newTitle, String newShelfLocation) {

        LibraryItem item = catalog.findById(id);

        if(item == null){
            throw new IllegalArgumentException("There is no item with this id");
        }

        item.setTitle(newTitle);
        item.setShelfLocation(newShelfLocation);
    }

    public ArrayList<LibraryItem> getItems() {
        return catalog.getItems();
    }
}
