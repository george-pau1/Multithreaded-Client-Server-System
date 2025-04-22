package library;
public class Item {
    private String type;
    private String checkedOutBy;

    public Item()
    {
        type = null;
    }

    public Item(String t, String c)
    {
        type = t;
        checkedOutBy = c;
    }

    public String getType(){
        return type; 
    }

    public String getCheckedOutBy()
    {
        return checkedOutBy;
    }

    @Override
    public String toString()
    {
        return "Type: " + type; 
    }
}
