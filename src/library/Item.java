package library;
public class Item {
    private String type;
    private String title;
    private String checkedOutBy;

    private String imagePath;


    

    public Item()
    {
        type = null;
    }

    public Item(String t, String c, String n, String i )
    {
        type = t;
        checkedOutBy = c;
        title= n;
        this.imagePath = i;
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

    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String path) {
        this.imagePath = path;
    }

    @Override
    public String toString()
    {
        return "Type: " + type; 
    }
}
