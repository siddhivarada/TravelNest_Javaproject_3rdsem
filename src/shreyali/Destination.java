package shreyali;

import java.io.Serializable;

public class Destination implements Serializable {
    private static final long serialVersionUID = 1L;

    private String name;
    private String location;
    private String description;
    private String category;
    private String imagePath;

    public Destination(String name, String location, String description, String category, String imagePath) {
        this.name = name;
        this.location = location;
        this.description = description;
        this.category = category;
        this.imagePath = imagePath;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getImagePath() {
        return imagePath;
    }

    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }

    @Override
    public String toString() {
        return name + " - " + location;
    }
}
