package library;
public class Item {
    private String type;

    public Item()
    {
        type = null;
    }

    public Item(String t)
    {
        type = t;
    }

    public String getType(){
        return type; 
    }

    @Override
    public String toString()
    {
        return "Type: " + type; 
    }
}
