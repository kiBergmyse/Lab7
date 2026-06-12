package common.collection;

import java.io.Serializable;

public class Person implements Serializable{
    private String name; //Поле не может быть null, Строка не может быть пустой
    private java.time.LocalDate birthday; //Поле может быть null
    private Color eyeColor; //Поле может быть null
    private Color hairColor; //Поле может быть null
    private Country nationality; //Поле может быть null

    public Person(String name, java.time.LocalDate birthday, Color eyeColor, Color hairColor, Country nationality) {
        this.name = name;
        this.birthday = birthday;
        this.eyeColor = eyeColor;
        this.hairColor = hairColor;
        this.nationality = nationality;
    }

    public boolean isValid() {
        if (birthday != null && birthday.isAfter(java.time.LocalDate.now())) {
            System.out.println("Ошибка: Дата рождения оператора " + name + " не может быть в будущем.");
            return false;
        }
        if (name == null || name.isEmpty()) return false;
        
        return true;}


    public void setName(String name) {
        this.name = name;
    }

    public void setBirthday(java.time.LocalDate birthday) {
        this.birthday = birthday;
    }

    public void setEyeColor(Color eyeColor) {
        this.eyeColor = eyeColor;
    }

    public void setHairColor(Color hairColor) {
        this.hairColor = hairColor;
    }

    public void setNationality(Country nationality) {
        this.nationality = nationality;
    }


    public String getName() {
        return name;
    }

    public java.time.LocalDate getBirthday() {
        return birthday;
    }

    public Color getEyeColor() {
        return eyeColor;
    }

    public Color getHairColor() {
        return hairColor;
    }

    public Country getNationality() {
        return nationality;
    }

    @Override
    public String toString() {
        return "Name: " + name + "; birthday:" + birthday + "; Nationality: " + nationality + "; Eye Color: " + eyeColor + "; Hair Color: "+ hairColor;
    }
}
