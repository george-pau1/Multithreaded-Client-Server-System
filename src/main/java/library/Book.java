package main.java.library; 
public class Book extends Item{
    private String author;
    private int pages;
    private String summary;

    public Book(String typeStr, String titleStr, String authorStr, int pageAmt, String sum, String checkedString, String imagePath)
    {
        super(typeStr, checkedString, titleStr, imagePath);
        author = authorStr;
        pages = pageAmt; 
        summary = sum;
    }

    public Book() {
        //TODO Auto-generated constructor stub
    }
    
    public String getAuthor() {
        return author;
    }
    
    public int getPages() {
        return pages;
    }
    
    public String getSummary() {
        return summary;
    }
    

    @Override
    public String toString() {
        return "Book {" +
            "type='" + super.getType() + '\'' +
            ", title='" + super.getTitle() + '\'' +
            ", author='" + author + '\'' +
            ", pages=" + pages +
            ", summary='" + summary + '\'' +
            ", checkoutBy='" + super.getCheckedOutBy() + '\'' +
            '}';
    }

}
