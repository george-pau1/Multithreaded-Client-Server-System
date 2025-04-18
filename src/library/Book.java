package library; 
public class Book extends Item{
    
    private String title;
    private String author;
    private int pages;
    private String summary;
    private String checkoutBy;

    public Book(String typeStr, String titleStr, String authorStr, int pageAmt, String sum, String checkedString)
    {
        super(typeStr);
        title = titleStr;
        author = authorStr;
        pages = pageAmt; 
        summary = sum; 
        checkoutBy = checkedString; 
    }

    public Book() {
        //TODO Auto-generated constructor stub
    }

    public String getTitle() {
        return title;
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
    
    public String getCheckoutBy() {
        return checkoutBy;
    }
    

    @Override
    public String toString() {
        return "Book {" +
            "type='" + super.getType() + '\'' +
            ", title='" + title + '\'' +
            ", author='" + author + '\'' +
            ", pages=" + pages +
            ", summary='" + summary + '\'' +
            ", checkoutBy='" + checkoutBy + '\'' +
            '}';
    }

}
