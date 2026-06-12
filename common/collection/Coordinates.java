package common.collection;

import java.io.Serializable;

public class Coordinates implements Serializable {
    private double x; //Значение поля должно быть больше -306
    private Float y; //Поле не может быть null
    
    public Coordinates(double x, Float y){
        this.x = x;
        this.y = y;
    }

    public boolean isValid() {
        return y != null && x > -306;
    }


    public void setX(double x) { 
        this.x = x;
    }

    public void setY(Float y) {
        this.y = y;
    }
    
    
    public double getX() {
        return x;
    }

    public Float getY() {
        return y;
    }

    @Override
    public String toString() {
        return "X:" + x + "; Y:" + y;
    }
}
