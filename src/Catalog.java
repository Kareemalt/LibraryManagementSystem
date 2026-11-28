import java.util.ArrayList;

//This is delegation :D :3 :P

public class Catalog <T extends LibraryItem>{

    private ArrayList<T> items = new ArrayList<>();

    public void addItem(T item){

        if(item == null){
            throw new IllegalArgumentException("Item can not be null!");
        }
        if(findById(item.getId()) != null){
            throw new IllegalArgumentException("Item can not be a duplicate!");
        }

        items.add(item);
    }

    public void removeItem(T item){

        if(item == null){
            throw new IllegalArgumentException("Item can not be null!");
        }

        items.remove(item);
    }

    public void removeItem(int id){
        items.remove(findById(id));
    }

    public T findById(int id){

        for(T item : items){
            if(id == item.getId()){
                return item;
            }
        }
        return null;
    }

    public ArrayList<T> getItems(){
        return new ArrayList<>(items); //something was done here
    }
}
