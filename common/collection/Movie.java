package common.collection;
import java.io.Serializable;

public class Movie implements Comparable<Movie>, Serializable{
    private long id; //Значение поля должно быть больше 0, Значение этого поля должно быть уникальным, Значение этого поля должно генерироваться автоматически
    private String name; //Поле не может быть null, Строка не может быть пустой
    private Coordinates coordinates; //Поле не может быть null
    private java.time.LocalDateTime creationDate; //Поле не может быть null, Значение этого поля должно генерироваться автоматически
    private long oscarsCount; //Значение поля должно быть больше 0
    private float budget; //Значение поля должно быть больше 0
    private String tagline; //Строка не может быть пустой, Поле может быть nullя
    private MovieGenre genre; //Поле не может быть null
    private Person operator; //Поле не может быть null
    private String ownerLogin; 



    public Movie(long id, String name, Coordinates coordinates, java.time.LocalDateTime creationDate, long oscarsCount, float budget, String tagline, MovieGenre genre, Person operator){
        this.id = id;
        this.name = name;
        this.coordinates = coordinates;
        this.creationDate = creationDate;
        this.oscarsCount = oscarsCount;
        this.budget = budget;
        this.tagline = tagline;
        this.genre = genre;
        this.operator = operator;
    }

    public boolean isValid() {
        if (id <= 0) return false;
        
        if (name == null || name.isEmpty()) {
            System.out.println("Ошибка: некорректное название фильма.");
            return false;
        }
        if (coordinates == null || !coordinates.isValid()) {
            System.out.println("ошибка при загрузке координат");
            return false;
        }
        if (creationDate == null || creationDate.isAfter(java.time.LocalDateTime.now())) {
            System.out.println("ошибка при загрузке даты");
            return false;
        }
        if (oscarsCount <= 0) {
            System.out.println("ошибка при загрузке оскаров");
            return false;
        }
        if (tagline != null && tagline.trim().isEmpty()) {
            System.out.println("ошибка при загрузке слогона");
            return false; 
        }
        if (budget <= 0) {
            System.out.println("ошибка при загрузке бюджета");
            return false;
        }
        if (operator == null || !operator.isValid()) {
            System.out.println("ошибка при загрузке оператора");
            return false;
        }
        return true;
    }

    public void setOwnerLogin(String login){
        this.ownerLogin = login;
    }

    public String getOwnerLogin(){
        return ownerLogin;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    public void setCreationDate(java.time.LocalDateTime creationDate) {
        this.creationDate = creationDate;
    }

    public void setOscarsCount(long oscarsCount) {
        this.oscarsCount = oscarsCount;
    }

    public void setBudget(float budget) {
        this.budget = budget;
    }

    public void setTagline(String tagline) {
        this.tagline = tagline;
    }

    public void setGenre(MovieGenre genre) {
        this.genre = genre;
    }

    public void setOperator(Person operator) {
        this.operator = operator;
    }


    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public java.time.LocalDateTime getCreationDate() {
        return creationDate;
    }

    public long getOscarsCount() {
        return oscarsCount;
    }

    public float getBudget() {
        return budget;
    }

    public String getTagline() {
        return tagline;
    }

    public MovieGenre getGenre() {
        return genre;
    }

    public Person getOperator() {
        return operator;
    }

    @Override
    public int compareTo(Movie other) {
        return Float.compare(this.budget, other.budget);
    }

    @Override
    public String toString() {
        return String.format(
            "ID:%d; Name: %s; Genre: %s; oscarsCount: %s; Budget: %.2f; Tagline: %s; Coordinates: [%s]; Operator: {%s}",
            id, name, genre, oscarsCount, budget, tagline, coordinates.toString(), operator.toString());
    }
}
