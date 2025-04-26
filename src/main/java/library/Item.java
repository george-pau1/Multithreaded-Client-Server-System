package main.java.library;

import java.util.ArrayList;

public class Item {
    private String type;
    private String title;
    private String checkedOutBy;
    private String imagePath;
    private ArrayList<Integer> reviews;

    public Item() {
        type = null;
        initializeReviews();
    }

    public Item(String t, String c, String n, String i, ArrayList<Integer> reviews) {
        type = t;
        checkedOutBy = c;
        title = n;
        imagePath = i;
        if (reviews == null) {
            initializeReviews();
        } else {
            this.reviews = reviews;
        }
    }

    public Item(String t, String c, String n, String i) {
        type = t;
        checkedOutBy = c;
        title = n;
        imagePath = i;
        initializeReviews();
    }

    private void initializeReviews() {
        reviews = new ArrayList<>(); 
    }

    public String getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getCheckedOutBy() {
        return checkedOutBy;
    }

    public void setCheckedOutBy(String sender) {
        this.checkedOutBy = sender;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String path) {
        this.imagePath = path;
    }

    public ArrayList<Integer> getReviews() {
        return this.reviews;
    }

    public void addReview(String stars) {
        if (reviews == null) {
            initializeReviews();
        }
        reviews.add(Integer.parseInt(stars));
    }

    @Override
    public String toString() {
        return "Type: " + type;
    }
}
