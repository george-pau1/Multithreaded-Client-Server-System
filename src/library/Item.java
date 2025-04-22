package library;
public class Item {
    private String type;
    private String title;
    private String checkedOutBy;

    public Item()
    {
        type = null;
    }

    public Item(String t, String c, String n)
    {
        type = t;
        checkedOutBy = c;
        title= n;
    }

    public String getType(){
        return type; 
    }

    public String getTitle(){
        return title; 
    }

    public String getCheckedOutBy()
    {
        return checkedOutBy;
    }
    public void setCheckedOutBy(String sender) {
        // TODO Auto-generated method stub
        this.checkedOutBy = sender;
    }

    @Override
    public String toString()
    {
        return "Type: " + type; 
    }
}
