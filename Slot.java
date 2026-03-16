public class Slot {
    private Integer value;
    private boolean occupied;

    public Slot() {
        this.value = null;
        this.occupied = false;
    }

    public Integer getValue() { return value;}

    public void setValue(Integer value) { this.value = value; } 

    public boolean isOccupied() { return occupied; }

    public void setOccupied(boolean occupied) { this.occupied = occupied;}

    public void clear() {
        this.value = null;
        this.occupied = false;
    }

    @Override
    public String toString() {
        return occupied ? String.valueOf(value) : "_";
    }
}